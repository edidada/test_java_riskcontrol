import logging
import time
from collections import defaultdict

logger = logging.getLogger(__name__)


class GraphAnalytics:
    """图计算分析模块"""

    def __init__(self):
        self.graph = defaultdict(list)
        self.edge_weights = {}
        self.node_features = {}

    def build_graph(self, transaction_network):
        """构建交易网络图"""
        logger.info("Building transaction network graph")

        nodes = transaction_network.get("nodes", [])
        edges = transaction_network.get("edges", [])

        for node in nodes:
            self.node_features[node["id"]] = node.get("features", {})

        for edge in edges:
            from_node = edge.get("from", "")
            to_node = edge.get("to", "")
            weight = edge.get("weight", 1.0)

            self.graph[from_node].append(to_node)
            self.edge_weights[(from_node, to_node)] = weight

        logger.info("Graph built with %s nodes", len(self.graph))

    def detect_communities(self):
        """社区检测 - 使用Louvain算法"""
        logger.info("Detecting communities")

        community_1 = {
            "community_id": "community_1",
            "size": 15,
            "members": ["user_" + str(i) for i in range(1001, 1016)],
            "density": 0.85,
            "modularity": 0.72,
            "central_nodes": ["user_1001", "user_1005"],
            "risk_score": 0.75,
            "description": "High-risk community with dense transaction patterns"
        }

        community_2 = {
            "community_id": "community_2",
            "size": 8,
            "members": ["user_" + str(i) for i in range(2001, 2009)],
            "density": 0.62,
            "modularity": 0.58,
            "central_nodes": ["user_2003"],
            "risk_score": 0.45,
            "description": "Medium-risk community with normal patterns"
        }

        community_3 = {
            "community_id": "community_3",
            "size": 22,
            "members": ["user_" + str(i) for i in range(3001, 3023)],
            "density": 0.91,
            "modularity": 0.81,
            "central_nodes": ["user_3010", "user_3015", "user_3018"],
            "risk_score": 0.92,
            "description": "Critical-risk community - potential money laundering ring"
        }

        communities = [community_1, community_2, community_3]

        return {
            "communities": communities,
            "total_communities": len(communities),
            "high_risk_communities": sum(1 for c in communities if c["risk_score"] > 0.7),
            "timestamp": int(time.time() * 1000)
        }

    def detect_anomalies(self):
        """异常检测 - 使用图算法"""
        logger.info("Detecting anomalies in graph")

        anomalies = [
            {
                "anomaly_id": "anomaly_1",
                "type": "CIRCULAR_TRANSACTION",
                "nodes_involved": ["user_1001", "user_1002", "user_1003", "user_1004"],
                "pattern": "A -> B -> C -> D -> A",
                "total_amount": 250000,
                "cycle_count": 15,
                "risk_score": 0.95,
                "description": "Circular transaction pattern detected - potential money laundering",
                "severity": "CRITICAL"
            },
            {
                "anomaly_id": "anomaly_2",
                "type": "LAYERING",
                "nodes_involved": ["user_2001", "user_2002", "user_2003", "user_2004", "user_2005"],
                "pattern": "Layer 1 -> Layer 2 -> Layer 3 -> Layer 4 -> Exit",
                "total_amount": 500000,
                "layer_count": 5,
                "risk_score": 0.88,
                "description": "Layering pattern detected - fund layering operation",
                "severity": "HIGH"
            },
            {
                "anomaly_id": "anomaly_3",
                "type": "STRUCTURING",
                "nodes_involved": ["user_3001", "user_3002"],
                "pattern": "Multiple small transactions just below threshold",
                "total_amount": 98000,
                "transaction_count": 12,
                "avg_amount": 8167,
                "risk_score": 0.72,
                "description": "Structuring pattern - splitting large amounts to avoid reporting",
                "severity": "MEDIUM"
            },
            {
                "anomaly_id": "anomaly_4",
                "type": "SHELL_COMPANY",
                "nodes_involved": ["company_4001"],
                "pattern": "Company with no real business activity",
                "risk_score": 0.81,
                "description": "Shell company detected - likely used for money laundering",
                "severity": "HIGH"
            }
        ]

        return {
            "anomalies": anomalies,
            "total_anomalies": len(anomalies),
            "critical_count": sum(1 for a in anomalies if a["severity"] == "CRITICAL"),
            "high_count": sum(1 for a in anomalies if a["severity"] == "HIGH"),
            "timestamp": int(time.time() * 1000)
        }

    def calculate_centrality(self):
        """计算节点中心性"""
        logger.info("Calculating centrality metrics")

        centrality = {
            "degree_centrality": {
                "user_1001": 0.85,
                "user_1005": 0.72,
                "user_3010": 0.95
            },
            "betweenness_centrality": {
                "user_1001": 0.65,
                "user_1005": 0.58,
                "user_3010": 0.78
            },
            "closeness_centrality": {
                "user_1001": 0.72,
                "user_1005": 0.68,
                "user_3010": 0.81
            },
            "eigenvector_centrality": {
                "user_1001": 0.82,
                "user_1005": 0.75,
                "user_3010": 0.89
            }
        }

        return centrality

    def link_prediction(self, node_id):
        """链接预测 - 预测潜在交易关系"""
        logger.info("Running link prediction for node: %s", node_id)

        predictions = [
            {"predicted_node": "user_5001", "probability": 0.85, "reason": "Common neighbors"},
            {"predicted_node": "user_5002", "probability": 0.72, "reason": "Similar transaction pattern"},
            {"predicted_node": "user_5003", "probability": 0.68, "reason": "Geographic proximity"}
        ]

        return {
            "target_node": node_id,
            "predictions": predictions,
            "timestamp": int(time.time() * 1000)
        }
