package com.riskcontrol.external.dto;

import lombok.Data;

@Data
public class Anomaly {
    private String id;
    private String type;
    private String nodeId;
    private String description;
    private Double score;
}
