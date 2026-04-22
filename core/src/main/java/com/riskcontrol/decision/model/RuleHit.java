package com.riskcontrol.decision.model;

import lombok.Data;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@Data
public class RuleHit implements Serializable {

    private static final long serialVersionUID = 1L;

    private String ruleCode;

    private String ruleName;

    private boolean hit;

    private double score;

    private int priority;

    private String actionCode;

    private Map<String, Object> hitDetail = new HashMap<>();
}
