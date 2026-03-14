package com.riskcontrol.ml;

import lombok.Data;

import java.io.Serializable;

@Data
public class Prediction implements Serializable {

    private static final long serialVersionUID = 1L;

    private String label;

    private Double score;

    private java.util.Map<String, Double> probabilities;

    private Long predictTime;

    private String modelVersion;
}
