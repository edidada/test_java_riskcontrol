package com.riskcontrol.graph.impl;

import com.riskcontrol.graph.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class SimpleGraphAlgorithm implements GraphAlgorithm {

    private final Map<String, GraphNode> nodes = new ConcurrentHashMap<>();

    private final Map<String, GraphEdge> edges = new ConcurrentHashMap<>();

    private final Map<String, List<String>> adjacencyList = new ConcurrentHashMap<>();

    @Override
    public List<String> detectCommunity(String nodeId, int maxDepth) {
        List<String> community = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();

        queue.offer(nodeId);
        visited.add(nodeId);

        int depth = 0;
        while (!queue.isEmpty() && depth < maxDepth) {
            int size = queue.size();
            for (int i = 0; i < size; i++) {
                String current = queue.poll();
                community.add(current);

                List<String> neighbors = adjacencyList.getOrDefault(current, new ArrayList<>());
                for (String neighbor : neighbors) {
                    if (!visited.contains(neighbor)) {
                        visited.add(neighbor);
                        queue.offer(neighbor);
                    }
                }
            }
            depth++;
        }

        return community;
    }

    @Override
    public List<String> detectSuspiciousCommunity(int minSize, double minDensity) {
        List<String> suspiciousNodes = new ArrayList<>();

        for (String nodeId : nodes.keySet()) {
            List<String> neighbors = adjacencyList.getOrDefault(nodeId, new ArrayList<>());
            double density = calculateDensity(neighbors);

            if (neighbors.size() >= minSize && density >= minDensity) {
                suspiciousNodes.add(nodeId);
            }
        }

        return suspiciousNodes;
    }

    @Override
    public List<String> findPath(String from, String to, int maxDepth) {
        List<String> path = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Queue<PathNode> queue = new LinkedList<>();

        queue.offer(new PathNode(from, Arrays.asList(from)));
        visited.add(from);

        while (!queue.isEmpty()) {
            PathNode current = queue.poll();

            if (current.node.equals(to)) {
                return current.path;
            }

            if (current.path.size() > maxDepth) {
                continue;
            }

            List<String> neighbors = adjacencyList.getOrDefault(current.node, new ArrayList<>());
            for (String neighbor : neighbors) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    List<String> newPath = new ArrayList<>(current.path);
                    newPath.add(neighbor);
                    queue.offer(new PathNode(neighbor, newPath));
                }
            }
        }

        return path;
    }

    @Override
    public List<String> findShortestPath(String from, String to) {
        return findPath(from, to, Integer.MAX_VALUE);
    }

    @Override
    public List<String> findNeighbors(String nodeId, int depth) {
        List<String> neighbors = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();

        queue.offer(nodeId);
        visited.add(nodeId);

        int currentDepth = 0;
        while (!queue.isEmpty() && currentDepth < depth) {
            int size = queue.size();
            for (int i = 0; i < size; i++) {
                String current = queue.poll();
                if (!current.equals(nodeId)) {
                    neighbors.add(current);
                }

                List<String> nextNeighbors = adjacencyList.getOrDefault(current, new ArrayList<>());
                for (String neighbor : nextNeighbors) {
                    if (!visited.contains(neighbor)) {
                        visited.add(neighbor);
                        queue.offer(neighbor);
                    }
                }
            }
            currentDepth++;
        }

        return neighbors;
    }

    @Override
    public double calculateCentrality(String nodeId) {
        List<String> neighbors = adjacencyList.getOrDefault(nodeId, new ArrayList<>());
        int degree = neighbors.size();

        double centrality = degree / (double) (nodes.size() - 1);
        return Math.round(centrality * 100.0) / 100.0;
    }

    @Override
    public double calculateClusterCoefficient(String nodeId) {
        List<String> neighbors = adjacencyList.getOrDefault(nodeId, new ArrayList<>());
        int degree = neighbors.size();

        if (degree < 2) {
            return 0.0;
        }

        int actualTriangles = 0;
        int possibleTriangles = degree * (degree - 1) / 2;

        for (int i = 0; i < neighbors.size(); i++) {
            for (int j = i + 1; j < neighbors.size(); j++) {
                String n1 = neighbors.get(i);
                String n2 = neighbors.get(j);
                if (isConnected(n1, n2)) {
                    actualTriangles++;
                }
            }
        }

        return possibleTriangles > 0 ? (double) actualTriangles / possibleTriangles : 0.0;
    }

    @Override
    public List<GraphCommunity> detectCommunities() {
        List<GraphCommunity> communities = new ArrayList<>();
        Set<String> visited = new HashSet<>();

        for (String nodeId : nodes.keySet()) {
            if (!visited.contains(nodeId)) {
                List<String> community = detectCommunity(nodeId, 3);
                visited.addAll(community);

                if (community.size() >= 2) {
                    GraphCommunity gc = new GraphCommunity();
                    gc.setId(UUID.randomUUID().toString());
                    gc.setMembers(community);
                    gc.setDensity(calculateDensity(community));
                    communities.add(gc);
                }
            }
        }

        return communities;
    }

    @Override
    public List<GraphAnomaly> detectAnomalies() {
        List<GraphAnomaly> anomalies = new ArrayList<>();

        for (String nodeId : nodes.keySet()) {
            double centrality = calculateCentrality(nodeId);
            double clusterCoefficient = calculateClusterCoefficient(nodeId);

            if (centrality > 0.5 || clusterCoefficient > 0.8) {
                GraphAnomaly anomaly = new GraphAnomaly();
                anomaly.setId(UUID.randomUUID().toString());
                anomaly.setType("HIGH_CENTRALITY");
                anomaly.setNodeId(nodeId);
                anomaly.setDescription("Node has high centrality: " + centrality);
                anomaly.setScore(centrality);
                anomaly.setDetectedAt(System.currentTimeMillis());
                anomalies.add(anomaly);
            }

            if (clusterCoefficient > 0.9) {
                GraphAnomaly anomaly = new GraphAnomaly();
                anomaly.setId(UUID.randomUUID().toString());
                anomaly.setType("HIGH_CLUSTERING");
                anomaly.setNodeId(nodeId);
                anomaly.setDescription("Node has high clustering coefficient: " + clusterCoefficient);
                anomaly.setScore(clusterCoefficient);
                anomaly.setDetectedAt(System.currentTimeMillis());
                anomalies.add(anomaly);
            }
        }

        return anomalies;
    }

    @Override
    public void addNode(GraphNode node) {
        if (node == null || node.getId() == null) {
            return;
        }

        nodes.put(node.getId(), node);
        adjacencyList.putIfAbsent(node.getId(), new ArrayList<>());

        log.info("Node added: id={}, type={}", node.getId(), node.getType());
    }

    @Override
    public void addEdge(GraphEdge edge) {
        if (edge == null || edge.getFrom() == null || edge.getTo() == null) {
            return;
        }

        edges.put(edge.getId(), edge);

        adjacencyList.computeIfAbsent(edge.getFrom(), k -> new ArrayList<>()).add(edge.getTo());
        adjacencyList.computeIfAbsent(edge.getTo(), k -> new ArrayList<>()).add(edge.getFrom());

        log.info("Edge added: from={}, to={}", edge.getFrom(), edge.getTo());
    }

    @Override
    public void removeNode(String id) {
        nodes.remove(id);
        adjacencyList.remove(id);

        for (List<String> neighbors : adjacencyList.values()) {
            neighbors.remove(id);
        }

        edges.entrySet().removeIf(entry -> entry.getValue().getFrom().equals(id) || entry.getValue().getTo().equals(id));

        log.info("Node removed: id={}", id);
    }

    @Override
    public void removeEdge(String id) {
        GraphEdge edge = edges.remove(id);
        if (edge != null) {
            List<String> fromNeighbors = adjacencyList.get(edge.getFrom());
            List<String> toNeighbors = adjacencyList.get(edge.getTo());

            if (fromNeighbors != null) {
                fromNeighbors.remove(edge.getTo());
            }
            if (toNeighbors != null) {
                toNeighbors.remove(edge.getFrom());
            }

            log.info("Edge removed: id={}", id);
        }
    }

    @Override
    public GraphNode getNode(String id) {
        return nodes.get(id);
    }

    @Override
    public GraphEdge getEdge(String id) {
        return edges.get(id);
    }

    @Override
    public List<GraphNode> getAllNodes() {
        return new ArrayList<>(nodes.values());
    }

    @Override
    public List<GraphEdge> getAllEdges() {
        return new ArrayList<>(edges.values());
    }

    @Override
    public int getNodeCount() {
        return nodes.size();
    }

    @Override
    public int getEdgeCount() {
        return edges.size();
    }

    private double calculateDensity(List<String> community) {
        if (community.size() < 2) {
            return 0.0;
        }

        int actualEdges = 0;
        for (String node : community) {
            List<String> neighbors = adjacencyList.getOrDefault(node, new ArrayList<>());
            for (String other : community) {
                if (!node.equals(other) && neighbors.contains(other)) {
                    actualEdges++;
                }
            }
        }

        int possibleEdges = community.size() * (community.size() - 1) / 2;
        return possibleEdges > 0 ? (double) actualEdges / possibleEdges : 0.0;
    }

    private boolean isConnected(String node1, String node2) {
        List<String> neighbors1 = adjacencyList.getOrDefault(node1, new ArrayList<>());
        List<String> neighbors2 = adjacencyList.getOrDefault(node2, new ArrayList<>());
        return neighbors1.contains(node2) || neighbors2.contains(node1);
    }

    private static class PathNode {
        String node;
        List<String> path;

        PathNode(String node, List<String> path) {
            this.node = node;
            this.path = path;
        }
    }
}
