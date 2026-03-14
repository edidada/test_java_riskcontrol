package com.riskcontrol.external.dto;

import lombok.Data;

import java.util.List;

@Data
public class Community {
    private String id;
    private List<String> members;
    private Double density;
    private Double modularity;
}
