package com.riskcontrol.api.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class RuleHitResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private String ruleCode;

    private String ruleName;

    private double score;

    private String actionCode;
}
