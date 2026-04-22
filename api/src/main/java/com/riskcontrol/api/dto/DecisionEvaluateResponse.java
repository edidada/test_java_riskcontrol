package com.riskcontrol.api.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class DecisionEvaluateResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private String requestId;

    private String traceId;

    private String decisionId;

    private String decision;

    private String riskLevel;

    private double totalScore;

    private List<String> actions = new ArrayList<String>();

    private List<RuleHitResponse> hitRules = new ArrayList<RuleHitResponse>();

    private List<ModelResultResponse> modelResults = new ArrayList<ModelResultResponse>();

    private String policyVersion;

    private String reasonSummary;

    private int costMs;
}
