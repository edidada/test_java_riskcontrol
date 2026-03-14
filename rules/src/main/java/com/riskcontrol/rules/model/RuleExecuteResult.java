package com.riskcontrol.rules.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class RuleExecuteResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private Boolean success;

    private String ruleCode;

    private String ruleName;

    private List<RuleAction> executedActions;

    private String executeResult;

    private Long executeTime;

    private String executeEngine;
}
