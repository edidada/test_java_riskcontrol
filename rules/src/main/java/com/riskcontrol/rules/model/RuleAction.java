package com.riskcontrol.rules.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class RuleAction implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String ruleId;

    private String actionType;

    private String actionValue;

    private String actionExpression;

    private Integer actionPriority;

    private String actionDescription;

    private Integer actionStatus;

    private String createdBy;

    private String updatedBy;

    private java.util.Date createTime;

    private java.util.Date updateTime;

    private java.util.Map<String, Object> actionConfig;

    private java.util.List<String> actionTags;

    private java.util.List<String> actionExclusions;

    private java.util.List<String> actionDependencies;

    private java.util.List<String> actionIncludes;

    private java.util.List<String> actionExemptions;

    private java.util.List<String> actionOverrides;

    private java.util.List<String> actionConditions;

    private java.util.List<String> actionActions;

    private java.util.List<String> actionRules;

    private java.util.List<String> actionScores;

    private java.util.List<String> actionFeatures;

    private java.util.List<String> actionModels;

    private java.util.List<String> actionEngines;

    private java.util.List<String> actionMonitors;

    private java.util.List<String> actionAlerts;

    private java.util.List<String> actionAudits;

    private java.util.List<String> actionReports;

    private java.util.List<String> actionConfigs;

    private java.util.List<String> actionMetrics;

    private java.util.List<String> actionDecisions;

    private java.util.List<String> actionTraces;

    private java.util.List<String> actionContexts;

    private java.util.List<String> actionEvents;

    private java.util.List<String> actionRuleEngines;

    private java.util.List<String> actionScoreEngines;

    private java.util.List<String> actionModelEngines;

    private java.util.List<String> actionFeatureEngines;

    private java.util.List<String> actionDecisionEngines;

    private java.util.List<String> actionMonitorEngines;

    private java.util.List<String> actionAlertEngines;

    private java.util.List<String> actionAuditEngines;

    private java.util.List<String> actionReportEngines;

    private java.util.List<String> actionConfigEngines;

    private java.util.List<String> actionMetricEngines;

    private java.util.List<String> actionDecisionEngineV2s;

    private java.util.List<String> actionTraceEngines;

    private java.util.List<String> actionContextEngines;

    private java.util.List<String> actionEventEngines;
}
