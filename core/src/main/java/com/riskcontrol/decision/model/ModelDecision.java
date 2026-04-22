package com.riskcontrol.decision.model;

import lombok.Data;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@Data
public class ModelDecision implements Serializable {

    private static final long serialVersionUID = 1L;

    private String modelCode;

    private String modelVersion;

    private double score;

    private double probability;

    private String decisionSuggestion;

    private Map<String, Object> explanation = new HashMap<>();

    private int latencyMs;

    private String status;
}
