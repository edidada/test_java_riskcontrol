package com.riskcontrol.graph;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class GraphCommunity implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;

    private List<String> members;

    private Double density;

    private Double modularity;

    private String leader;

    private Long createdAt;
}
