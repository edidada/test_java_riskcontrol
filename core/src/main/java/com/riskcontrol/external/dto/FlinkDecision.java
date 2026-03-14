package com.riskcontrol.external.dto;

import lombok.Data;

import java.util.List;

@Data
public class FlinkDecision {
    private String eventId;
    private String decision;
    private String pattern;
    private List<String> matchedRules;
    private Double riskScore;
    private Long analyzeTime;
}
