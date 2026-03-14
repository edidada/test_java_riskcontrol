package com.riskcontrol.core.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class RiskRule implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String ruleCode;

    private String ruleName;

    private Integer ruleType;

    private Integer riskType;

    private Integer riskLevel;

    private Integer priority;

    private String condition;

    private String action;

    private Integer threshold;

    private String description;

    private Integer status;

    private String createdBy;

    private String updatedBy;

    private java.util.Date createTime;

    private java.util.Date updateTime;

    private java.util.Map<String, Object> config;

    private java.util.List<String> tags;

    private java.util.List<String> excludeRules;
}
