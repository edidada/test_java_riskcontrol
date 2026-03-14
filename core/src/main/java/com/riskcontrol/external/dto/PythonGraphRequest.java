package com.riskcontrol.external.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class PythonGraphRequest {
    private String userId;
    private List<String> relatedUsers;
    private List<GraphEdge> edges;
    private Integer minCommunitySize;
    private Double minDensity;
}
