package com.riskcontrol.graph;

import lombok.Data;

import java.io.Serializable;

@Data
public class GraphEdge implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;

    private String from;

    private String to;

    private String type;

    private java.util.Map<String, Object> properties;

    private Double weight;
}
