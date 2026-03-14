package com.riskcontrol.rules.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class RuleCondition implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String ruleId;

    private String conditionType;

    private String conditionOperator;

    private String conditionValue;

    private String conditionExpression;

    private Integer conditionPriority;

    private String conditionDescription;

    private Integer conditionStatus;

    private String createdBy;

    private String updatedBy;

    private java.util.Date createTime;

    private java.util.Date updateTime;

    private java.util.Map<String, Object> conditionConfig;

    private java.util.List<String> conditionTags;

    private java.util.List<String> conditionExclusions;

    private java.util.List<String> conditionDependencies;

    private java.util.List<String> conditionIncludes;

    private java.util.List<String> conditionExemptions;

    private java.util.List<String> conditionOverrides;

    private java.util.List<String> conditionConditions;

    private java.util.List<String> conditionActions;

    private java.util.List<String> conditionRules;

    private java.util.List<String> conditionScores;

    private java.util.List<String> conditionFeatures;

    private java.util.List<String> conditionModels;

    private java.util.List<String> conditionEngines;

    private java.util.List<String> conditionMonitors;

    private java.util.List<String> conditionAlerts;

    private java.util.List<String> conditionAudits;

    private java.util.List<String> conditionReports;

    private java.util.List<String> conditionConfigs;

    private java.util.List<String> conditionMetrics;

    private java.util.List<String> conditionDecisions;

    private java.util.List<String> conditionTraces;

    private java.util.List<String> conditionContexts;

    private java.util.List<String> conditionEvents;

    private java.util.List<String> conditionRuleEngines;

    private java.util.List<String> conditionScoreEngines;

    private java.util.List<String> conditionModelEngines;

    private java.util.List<String> conditionFeatureEngines;

    private java.util.List<String> conditionDecisionEngines;

    private java.util.List<String> conditionMonitorEngines;

    private java.util.List<String> conditionAlertEngines;

    private java.util.List<String> conditionAuditEngines;

    private java.util.List<String> conditionReportEngines;

    private java.util.List<String> conditionConfigEngines;

    private java.util.List<String> conditionMetricEngines;

    private java.util.List<String> conditionDecisionEngineV2s;

    private java.util.List<String> conditionTraceEngines;

    private java.util.List<String> conditionContextEngines;

    private java.util.List<String> conditionEventEngines;
}
