package com.riskcontrol.rules.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class RuleMatchResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private Boolean matched;

    private String ruleCode;

    private String ruleName;

    private Integer score;

    private String matchDetails;

    private Long matchTime;

    private String matchEngine;
}
