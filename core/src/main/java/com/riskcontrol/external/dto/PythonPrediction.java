package com.riskcontrol.external.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class PythonPrediction {
    private String label;
    private Double score;
    private Map<String, Double> probabilities;
    private Long predictTime;
    private String modelVersion;
}
