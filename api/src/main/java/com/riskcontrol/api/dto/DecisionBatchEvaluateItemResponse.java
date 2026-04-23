package com.riskcontrol.api.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class DecisionBatchEvaluateItemResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private String requestId;

    private String decisionId;

    private String decision;

    private String riskLevel;

    private double totalScore;

    private List<String> actions = new ArrayList<String>();

    private String reasonSummary;

    private int costMs;
}
