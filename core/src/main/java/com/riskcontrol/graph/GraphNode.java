package com.riskcontrol.graph;

import lombok.Data;

import java.io.Serializable;

@Data
public class GraphNode implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;

    private String type;

    private String label;

    private java.util.Map<String, Object> properties;

    private Double weight;

    private Integer degree;
}
