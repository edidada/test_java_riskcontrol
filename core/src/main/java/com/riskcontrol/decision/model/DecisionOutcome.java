package com.riskcontrol.decision.model;

import com.riskcontrol.common.enums.RiskLevel;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class DecisionOutcome implements Serializable {

    private static final long serialVersionUID = 1L;

    private String requestId;

    private String traceId;

    private String decisionId;

    private String tenantId;

    private String sceneCode;

    private String decision;

    private RiskLevel riskLevel;

    private double totalScore;

    private List<String> actions = new ArrayList<>();

    private List<RuleHit> hitRules = new ArrayList<>();

    private List<ModelDecision> modelResults = new ArrayList<>();

    private String policyVersion;

    private String reasonSummary;

    private int costMs;
}
