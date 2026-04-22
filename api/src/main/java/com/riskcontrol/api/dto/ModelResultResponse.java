package com.riskcontrol.api.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class ModelResultResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private String modelCode;

    private String modelVersion;

    private double score;

    private double probability;

    private String decisionSuggestion;
}
