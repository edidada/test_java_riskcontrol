package com.riskcontrol.graph;

import lombok.Data;

import java.io.Serializable;

@Data
public class GraphAnomaly implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;

    private String type;

    private String nodeId;

    private String description;

    private Double score;

    private Long detectedAt;
}
