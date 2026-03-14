package com.riskcontrol.graph;

import java.util.List;

public interface GraphAlgorithm {

    List<String> detectCommunity(String nodeId, int maxDepth);

    List<String> detectSuspiciousCommunity(int minSize, double minDensity);

    List<String> findPath(String from, String to, int maxDepth);

    List<String> findShortestPath(String from, String to);

    List<String> findNeighbors(String nodeId, int depth);

    double calculateCentrality(String nodeId);

    double calculateClusterCoefficient(String nodeId);

    List<GraphCommunity> detectCommunities();

    List<GraphAnomaly> detectAnomalies();

    void addNode(GraphNode node);

    void addEdge(GraphEdge edge);

    void removeNode(String id);

    void removeEdge(String id);

    GraphNode getNode(String id);

    GraphEdge getEdge(String id);

    List<GraphNode> getAllNodes();

    List<GraphEdge> getAllEdges();

    int getNodeCount();

    int getEdgeCount();
}
