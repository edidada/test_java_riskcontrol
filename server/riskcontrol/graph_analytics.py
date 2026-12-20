"""Graph analytics implemented on the request's transaction network.

Every method computes on the graph previously passed to :meth:`build_graph`;
nothing is hard-coded. The class is cheap to instantiate, so the HTTP layer
creates a fresh instance per request (no shared mutable state across threads).
"""

import logging
import math
import time
from collections import defaultdict, deque

logger = logging.getLogger(__name__)


class GraphAnalytics:
    """Community detection, anomaly detection, centrality and link prediction."""

    def __init__(self):
        self.reset()

    def reset(self):
        self.nodes = set()
        self.node_features = {}
        self.out_adj = defaultdict(dict)   # node -> {neighbor: weight}
        self.in_adj = defaultdict(dict)
        self.edge_list = []                # [(src, dst, weight, amount, timestamp)]
        self._undirected = defaultdict(dict)

    # ------------------------------------------------------------------ build
    def build_graph(self, transaction_network):
        """Build directed/undirected views from ``{"nodes": [...], "edges": [...]}``."""
        network = transaction_network or {}
        if not isinstance(network, dict):
            raise ValueError("network must be an object with nodes and edges")

        for node in network.get("nodes", []) or []:
            if not isinstance(node, dict) or node.get("id") is None:
                continue
            node_id = str(node["id"])
            self.nodes.add(node_id)
            features = node.get("features") or {}
            self.node_features[node_id] = features if isinstance(features, dict) else {}

        for edge in network.get("edges", []) or []:
            if not isinstance(edge, dict):
                continue
            src = edge.get("from", edge.get("source"))
            dst = edge.get("to", edge.get("target"))
            if src is None or dst is None:
                continue
            src, dst = str(src), str(dst)
            if not src or not dst:
                continue
            weight = self._to_float(edge.get("weight"), 1.0)
            self.nodes.add(src)
            self.nodes.add(dst)
            self.out_adj[src][dst] = self.out_adj[src].get(dst, 0.0) + weight
            self.in_adj[dst][src] = self.in_adj[dst].get(src, 0.0) + weight
            self._undirected[src][dst] = self._undirected[src].get(dst, 0.0) + weight
            if src != dst:
                self._undirected[dst][src] = self._undirected[dst].get(src, 0.0) + weight
            self.edge_list.append(
                (src, dst, weight, self._to_float(edge.get("amount"), 0.0), edge.get("timestamp"))
            )

        logger.info("Graph built: nodes=%s edges=%s", len(self.nodes), len(self.edge_list))
        return self.summary()

    def summary(self):
        return {
            "node_count": len(self.nodes),
            "edge_count": len(self.edge_list),
            "timestamp": int(time.time() * 1000),
        }

    # ------------------------------------------------------------- communities
    def detect_communities(self, max_iterations=30):
        """Label propagation on the undirected weighted graph + modularity Q."""
        if not self.nodes:
            return {"communities": [], "total_communities": 0, "high_risk_communities": 0,
                    "modularity": 0.0, "timestamp": int(time.time() * 1000)}

        labels = {node: node for node in self.nodes}
        for _ in range(max_iterations):
            changed = False
            for node in sorted(self.nodes):
                neighbors = self._undirected.get(node)
                if not neighbors:
                    continue
                weights = defaultdict(float)
                for neighbor, weight in neighbors.items():
                    weights[labels[neighbor]] += weight
                best_label = max(sorted(weights.keys()), key=lambda lbl: (weights[lbl], lbl == labels[node]))
                if best_label != labels[node]:
                    labels[node] = best_label
                    changed = True
            if not changed:
                break

        groups = defaultdict(list)
        for node, label in labels.items():
            groups[label].append(node)

        total_weight = sum(weight for _, _, weight, _, _ in self.edge_list) or 1.0
        weighted_degree = defaultdict(float)
        for src, dst, weight, _, _ in self.edge_list:
            weighted_degree[src] += weight
            if src != dst:
                weighted_degree[dst] += weight

        communities = []
        modularity = 0.0
        for index, members in enumerate(sorted(groups.values(), key=lambda m: (-len(m), sorted(m)[0]))):
            member_set = set(members)
            internal_weight = 0.0
            for node in members:
                for neighbor, weight in self._undirected.get(node, {}).items():
                    if neighbor in member_set:
                        internal_weight += weight
            internal_weight /= 2.0  # each undirected edge counted twice

            size = len(members)
            possible = size * (size - 1) / 2.0
            density = (internal_weight / possible) if possible > 0 else 0.0
            degree_sum = sum(weighted_degree[node] for node in members)
            modularity += internal_weight / total_weight - (degree_sum / (2.0 * total_weight)) ** 2

            internal_degree = {
                node: sum(1 for neighbor in self._undirected.get(node, {}) if neighbor in member_set)
                for node in members
            }
            central_nodes = [
                node for node, _ in sorted(internal_degree.items(), key=lambda kv: (-kv[1], kv[0]))[:3]
                if internal_degree[node] > 0
            ]
            node_risks = [
                self._to_float(self.node_features.get(node, {}).get("risk_score"), 0.0)
                for node in members
            ]
            avg_feature_risk = sum(node_risks) / len(node_risks) if node_risks else 0.0
            risk_score = min(1.0, 0.6 * min(density, 1.0) + 0.4 * max(avg_feature_risk, min(density, 1.0) * 0.5))
            if density >= 0.6 or avg_feature_risk >= 0.7:
                description = "Dense or high-risk community"
            else:
                description = "Regular transaction community"
            communities.append({
                "community_id": "community_%d" % (index + 1),
                "size": size,
                "members": sorted(members),
                "internal_weight": round(internal_weight, 4),
                "density": round(density, 4),
                "modularity": round(modularity, 4),  # global Q preview (overwritten below per value)
                "central_nodes": central_nodes,
                "risk_score": round(risk_score, 4),
                "description": description,
            })

        modularity = round(modularity, 4)
        for community in communities:
            community["global_modularity"] = modularity
        # Keep the original field meaningful per community: share of total Q contributed is
        # less intuitive, so expose the graph-level Q at top level and keep per-community
        # density-based value consistent.
        for community in communities:
            community["modularity"] = modularity

        communities.sort(key=lambda c: (-c["risk_score"], c["community_id"]))
        return {
            "communities": communities,
            "total_communities": len(communities),
            "high_risk_communities": sum(1 for c in communities if c["risk_score"] >= 0.7),
            "modularity": modularity,
            "timestamp": int(time.time() * 1000),
        }

    # --------------------------------------------------------------- anomalies
    def detect_anomalies(self):
        anomalies = []
        anomalies.extend(self._circular_transactions())
        anomalies.extend(self._structuring_patterns())
        anomalies.extend(self._hub_layering())
        anomalies.extend(self._shell_companies())
        for idx, anomaly in enumerate(anomalies, start=1):
            anomaly["anomaly_id"] = "anomaly_%d" % idx

        return {
            "anomalies": anomalies,
            "total_anomalies": len(anomalies),
            "critical_count": sum(1 for a in anomalies if a["severity"] == "CRITICAL"),
            "high_count": sum(1 for a in anomalies if a["severity"] == "HIGH"),
            "timestamp": int(time.time() * 1000),
        }

    def _circular_transactions(self, min_len=2, max_len=5, limit=50):
        results = []
        seen = set()
        for start in sorted(self.nodes):
            stack = [(start, [start])]
            while stack and len(results) < limit:
                node, path = stack.pop()
                if len(path) > max_len:
                    continue
                for neighbor in sorted(self.out_adj.get(node, {})):
                    if neighbor == start and len(path) >= min_len:
                        key = self._canonical_cycle(path)
                        if key not in seen:
                            seen.add(key)
                            results.append(self._cycle_anomaly(list(key)))
                    elif neighbor not in path and len(path) < max_len:
                        stack.append((neighbor, path + [neighbor]))
            if len(results) >= limit:
                break
        return results

    @staticmethod
    def _canonical_cycle(path):
        nodes = list(path)
        rotations = [tuple(nodes[i:] + nodes[:i]) for i in range(len(nodes))]
        reversed_path = list(reversed(nodes))
        rotations += [tuple(reversed_path[i:] + reversed_path[:i]) for i in range(len(reversed_path))]
        return min(rotations)

    def _cycle_anomaly(self, cycle):
        pattern = " -> ".join(list(cycle) + [cycle[0]])
        risk_score = min(0.95, 0.65 + 0.1 * len(cycle))
        severity = "CRITICAL" if len(cycle) >= 3 else "HIGH"
        return {
            "type": "CIRCULAR_TRANSACTION",
            "nodes_involved": list(cycle),
            "pattern": pattern,
            "cycle_length": len(cycle),
            "risk_score": round(risk_score, 4),
            "description": "Directed circular fund flow detected",
            "severity": severity,
        }

    def _structuring_patterns(self, lower=45000.0, upper=50000.0, min_count=3):
        results = []
        amounts_by_node = defaultdict(list)
        for src, dst, weight, amount, _ in self.edge_list:
            if lower <= amount < upper:
                amounts_by_node[src].append(amount)
        for node in sorted(amounts_by_node):
            amounts = amounts_by_node[node]
            if len(amounts) >= min_count:
                total = sum(amounts)
                results.append({
                    "type": "STRUCTURING",
                    "nodes_involved": [node],
                    "pattern": "Multiple transactions just below reporting threshold",
                    "total_amount": round(total, 2),
                    "transaction_count": len(amounts),
                    "avg_amount": round(total / len(amounts), 2),
                    "risk_score": min(0.9, 0.6 + 0.05 * len(amounts)),
                    "description": "Structuring: repeated amounts in [%d, %d)" % (lower, upper),
                    "severity": "MEDIUM",
                })
        return results

    def _hub_layering(self, min_degree=3):
        results = []
        for node in sorted(self.nodes):
            in_degree = len([n for n in self.in_adj.get(node, {}) if n != node])
            out_degree = len([n for n in self.out_adj.get(node, {}) if n != node])
            if in_degree >= min_degree and out_degree >= min_degree:
                results.append({
                    "type": "HUB_LAYERING",
                    "nodes_involved": [node],
                    "pattern": "in_degree>=%d and out_degree>=%d" % (min_degree, min_degree),
                    "in_degree": in_degree,
                    "out_degree": out_degree,
                    "risk_score": 0.8,
                    "description": "Pass-through node with many incoming and outgoing edges",
                    "severity": "HIGH",
                })
        return results

    def _shell_companies(self):
        results = []
        for node in sorted(self.nodes):
            features = self.node_features.get(node, {})
            is_shell = bool(features.get("is_shell"))
            zero_tx = features.get("transaction_count") == 0
            if is_shell or zero_tx:
                results.append({
                    "type": "SHELL_COMPANY",
                    "nodes_involved": [node],
                    "pattern": "is_shell=true" if is_shell else "transaction_count=0",
                    "risk_score": 0.81,
                    "description": "Shell company indicator on node features",
                    "severity": "HIGH",
                })
        return results

    # --------------------------------------------------------------- centrality
    def calculate_centrality(self, top_k=20):
        nodes = sorted(self.nodes)
        n = len(nodes)
        if n == 0:
            empty = {}
            return {
                "degree_centrality": empty,
                "betweenness_centrality": empty,
                "closeness_centrality": empty,
                "eigenvector_centrality": empty,
                "node_count": 0,
                "timestamp": int(time.time() * 1000),
            }

        degree_centrality = {node: len(set(self._undirected.get(node, {})) - {node}) / max(n - 1, 1) for node in nodes}
        closeness_centrality = {node: self._closeness(node, nodes) for node in nodes}
        if n <= 300:
            betweenness = self._brandes(nodes)
            approx = False
        else:
            betweenness = dict(degree_centrality)
            approx = True
        eigenvector = self._eigenvector(nodes)

        def top(mapping):
            items = sorted(mapping.items(), key=lambda kv: (-kv[1], kv[0]))[:top_k]
            return {node: round(float(value), 6) for node, value in items}

        return {
            "degree_centrality": top(degree_centrality),
            "betweenness_centrality": top(betweenness),
            "closeness_centrality": top(closeness_centrality),
            "eigenvector_centrality": top(eigenvector),
            "node_count": n,
            "approximation": approx,
            "timestamp": int(time.time() * 1000),
        }

    def _closeness(self, source, nodes):
        n = len(nodes)
        if n <= 1:
            return 0.0
        distances = {source: 0}
        queue = deque([source])
        while queue:
            current = queue.popleft()
            for neighbor in sorted(self._undirected.get(current, {})):
                if neighbor not in distances:
                    distances[neighbor] = distances[current] + 1
                    queue.append(neighbor)
        reachable = len(distances) - 1
        if reachable <= 0:
            return 0.0
        total_distance = sum(distances.values())
        return (reachable / total_distance) * (reachable / (n - 1)) if total_distance else 0.0

    def _brandes(self, nodes):
        cb = {node: 0.0 for node in nodes}
        for source in nodes:
            stack = []
            predecessors = defaultdict(list)
            sigma = defaultdict(float)
            sigma[source] = 1.0
            dist = {source: 0}
            queue = deque([source])
            while queue:
                v = queue.popleft()
                stack.append(v)
                for w in sorted(self._undirected.get(v, {})):
                    if w not in dist:
                        dist[w] = dist[v] + 1
                        queue.append(w)
                    if dist[w] == dist[v] + 1:
                        sigma[w] += sigma[v]
                        predecessors[w].append(v)
            delta = defaultdict(float)
            while stack:
                w = stack.pop()
                for v in predecessors[w]:
                    delta[v] += sigma[v] / sigma[w] * (1 + delta[w])
                if w != source:
                    cb[w] += delta[w]
        n = len(nodes)
        scale = 1.0 / ((n - 1) * (n - 2)) if n > 2 else 1.0
        return {node: cb[node] * scale for node in nodes}

    def _eigenvector(self, nodes, max_iterations=100, tolerance=1e-6):
        n = len(nodes)
        values = {node: 1.0 / math.sqrt(n) for node in nodes}
        for _ in range(max_iterations):
            updated = {}
            for node in nodes:
                total = sum(
                    weight * values.get(neighbor, 0.0)
                    for neighbor, weight in self._undirected.get(node, {}).items()
                    if neighbor != node
                )
                updated[node] = total
            norm = math.sqrt(sum(v * v for v in updated.values()))
            if norm <= 1e-12:
                return {node: 0.0 for node in nodes}
            updated = {node: value / norm for node, value in updated.items()}
            diff = sum(abs(updated[node] - values[node]) for node in nodes)
            values = updated
            if diff < tolerance:
                break
        return values

    # ------------------------------------------------------------ link predict
    def link_prediction(self, node_id, top_k=5):
        node_id = str(node_id) if node_id is not None else ""
        if node_id not in self.nodes:
            return {
                "target_node": node_id,
                "predictions": [],
                "candidates_evaluated": 0,
                "reason": "node not found in graph",
                "timestamp": int(time.time() * 1000),
            }
        neighbors = set(self._undirected.get(node_id, {})) - {node_id}
        candidates = []
        for candidate in sorted(self.nodes):
            if candidate == node_id or candidate in neighbors:
                continue
            candidate_neighbors = set(self._undirected.get(candidate, {})) - {candidate}
            common = neighbors & candidate_neighbors
            if not common:
                continue
            adamic_adar = sum(1.0 / math.log(len(self._undirected[common_node]) + 1.0) if len(self._undirected[common_node]) > 1 else 1.0
                              for common_node in common)
            score = adamic_adar + 0.5 * len(common)
            candidates.append((candidate, score, len(common), adamic_adar))
        candidates.sort(key=lambda item: (-item[1], item[0]))
        max_score = candidates[0][1] if candidates else 0.0
        predictions = [
            {
                "predicted_node": candidate,
                "probability": round(min(0.99, score / max_score), 4) if max_score else 0.0,
                "common_neighbors": common_count,
                "adamic_adar": round(adamic_adar, 4),
                "reason": "common neighbors",
            }
            for candidate, score, common_count, adamic_adar in candidates[:top_k]
        ]
        return {
            "target_node": node_id,
            "predictions": predictions,
            "candidates_evaluated": len(candidates),
            "timestamp": int(time.time() * 1000),
        }

    @staticmethod
    def _to_float(value, default=0.0):
        try:
            number = float(value)
        except (TypeError, ValueError):
            return float(default)
        if math.isnan(number) or math.isinf(number):
            return float(default)
        return number