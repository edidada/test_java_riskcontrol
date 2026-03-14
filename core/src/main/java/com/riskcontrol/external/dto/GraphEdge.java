package com.riskcontrol.external.dto;

import lombok.Data;

@Data
public class GraphEdge {
    private String from;
    private String to;
    private Double weight;
}
