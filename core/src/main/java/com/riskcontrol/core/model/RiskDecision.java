package com.riskcontrol.core.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class RiskDecision implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String traceId;

    private String requestId;

    private String userId;

    private String orderId;

    private String transactionId;

    private Integer decisionResult;

    private String decisionDesc;

    private Integer decisionScore;

    private String decisionLevel;

    private String decisionReason;

    private String decisionSource;

    private java.util.Map<String, Object> decisionDetails;

    private java.util.List<String> rulesTriggered;

    private java.util.List<String> rulesFailed;

    private java.util.Date decisionTime;

    private Long executionTime;

    private String modelVersion;

    private String featureVersion;

    private String ruleVersion;

    private String environment;

    private String tenantId;

    private String sessionId;

    private String ipAddress;

    private String userAgent;

    private String deviceFingerprint;

    private String location;

    private String geoDistance;

    private String timeDiff;

    private String behaviorScore;

    private String anomalyScore;

    private String correlationScore;

    private String fraudScore;

    private String moneyLaunderingScore;

    private String sanctionsScore;

    private String reputationScore;

    private String riskFactors;

    private String mitigationActions;

    private String alertId;

    private String auditId;

    private String reportId;

    private String nextAction;

    private String reviewer;

    private java.util.Date reviewTime;

    private String reviewResult;

    private String reviewComment;

    private String appealId;

    private String appealStatus;

    private String appealResult;

    private String appealComment;

    private String feedbackId;

    private String feedbackType;

    private String feedbackResult;

    private String feedbackComment;

    private String auditStatus;

    private String auditResult;

    private String auditComment;

    private String reportStatus;

    private String reportResult;

    private String reportComment;

    private String alertStatus;

    private String alertResult;

    private String alertComment;

    private String monitorStatus;

    private String monitorResult;

    private String monitorComment;

    private String metricStatus;

    private String metricResult;

    private String metricComment;

    private String configStatus;

    private String configResult;

    private String configComment;

    private String engineStatus;

    private String engineResult;

    private String engineComment;

    private String traceStatus;

    private String traceResult;

    private String traceComment;

    private String contextStatus;

    private String contextResult;

    private String contextComment;

    private String eventStatus;

    private String eventResult;

    private String eventComment;

    private String ruleEngineStatus;

    private String ruleEngineResult;

    private String ruleEngineComment;

    private String scoreEngineStatus;

    private String scoreEngineResult;

    private String scoreEngineComment;

    private String modelEngineStatus;

    private String modelEngineResult;

    private String modelEngineComment;

    private String featureEngineStatus;

    private String featureEngineResult;

    private String featureEngineComment;

    private String decisionEngineStatus;

    private String decisionEngineResult;

    private String decisionEngineComment;

    private String monitorEngineStatus;

    private String monitorEngineResult;

    private String monitorEngineComment;

    private String alertEngineStatus;

    private String alertEngineResult;

    private String alertEngineComment;

    private String auditEngineStatus;

    private String auditEngineResult;

    private String auditEngineComment;

    private String reportEngineStatus;

    private String reportEngineResult;

    private String reportEngineComment;

    private String configEngineStatus;

    private String configEngineResult;

    private String configEngineComment;

    private String metricEngineStatus;

    private String metricEngineResult;

    private String metricEngineComment;

    private String decisionEngineV2Status;

    private String decisionEngineV2Result;

    private String decisionEngineV2Comment;

    private String traceEngineStatus;

    private String traceEngineResult;

    private String traceEngineComment;

    private String contextEngineStatus;

    private String contextEngineResult;

    private String contextEngineComment;

    private String eventEngineStatus;

    private String eventEngineResult;

    private String eventEngineComment;

    private String ruleEngineStatus2;

    private String ruleEngineResult2;

    private String ruleEngineComment2;

    private String scoreEngineStatus2;

    private String scoreEngineResult2;

    private String scoreEngineComment2;

    private String modelEngineStatus2;

    private String modelEngineResult2;

    private String modelEngineComment2;

    private String featureEngineStatus2;

    private String featureEngineResult2;

    private String featureEngineComment2;

    private String decisionEngineStatus2;

    private String decisionEngineResult2;

    private String decisionEngineComment2;

    private String monitorEngineStatus2;

    private String monitorEngineResult2;

    private String monitorEngineComment2;

    private String alertEngineStatus2;

    private String alertEngineResult2;

    private String alertEngineComment2;

    private String auditEngineStatus2;

    private String auditEngineResult2;

    private String auditEngineComment2;

    private String reportEngineStatus2;

    private String reportEngineResult2;

    private String reportEngineComment2;

    private String configEngineStatus2;

    private String configEngineResult2;

    private String configEngineComment2;

    private String metricEngineStatus2;

    private String metricEngineResult2;

    private String metricEngineComment2;

    private String decisionEngineV2Status2;

    private String decisionEngineV2Result2;

    private String decisionEngineV2Comment2;

    private String traceEngineStatus2;

    private String traceEngineResult2;

    private String traceEngineComment2;

    private String contextEngineStatus2;

    private String contextEngineResult2;

    private String contextEngineComment2;

    private String eventEngineStatus2;

    private String eventEngineResult2;

    private String eventEngineComment2;

    private String ruleEngineStatus3;

    private String ruleEngineResult3;

    private String ruleEngineComment3;

    private String scoreEngineStatus3;

    private String scoreEngineResult3;

    private String scoreEngineComment3;

    private String modelEngineStatus3;

    private String modelEngineResult3;

    private String modelEngineComment3;

    private String featureEngineStatus3;

    private String featureEngineResult3;

    private String featureEngineComment3;

    private String decisionEngineStatus3;

    private String decisionEngineResult3;

    private String decisionEngineComment3;

    private String monitorEngineStatus3;

    private String monitorEngineResult3;

    private String monitorEngineComment3;

    private String alertEngineStatus3;

    private String alertEngineResult3;

    private String alertEngineComment3;

    private String auditEngineStatus3;

    private String auditEngineResult3;

    private String auditEngineComment3;

    private String reportEngineStatus3;

    private String reportEngineResult3;

    private String reportEngineComment3;

    private String configEngineStatus3;

    private String configEngineResult3;

    private String configEngineComment3;

    private String metricEngineStatus3;

    private String metricEngineResult3;

    private String metricEngineComment3;

    private String decisionEngineV2Status3;

    private String decisionEngineV2Result3;

    private String decisionEngineV2Comment3;

    private String traceEngineStatus3;

    private String traceEngineResult3;

    private String traceEngineComment3;

    private String contextEngineStatus3;

    private String contextEngineResult3;

    private String contextEngineComment3;

    private String eventEngineStatus3;

    private String eventEngineResult3;

    private String eventEngineComment3;

    private String ruleEngineStatus4;

    private String ruleEngineResult4;

    private String ruleEngineComment4;

    private String scoreEngineStatus4;

    private String scoreEngineResult4;

    private String scoreEngineComment4;

    private String modelEngineStatus4;

    private String modelEngineResult4;

    private String modelEngineComment4;

    private String featureEngineStatus4;

    private String featureEngineResult4;

    private String featureEngineComment4;

    private String decisionEngineStatus4;

    private String decisionEngineResult4;

    private String decisionEngineComment4;

    private String monitorEngineStatus4;

    private String monitorEngineResult4;

    private String monitorEngineComment4;

    private String alertEngineStatus4;

    private String alertEngineResult4;

    private String alertEngineComment4;

    private String auditEngineStatus4;

    private String auditEngineResult4;

    private String auditEngineComment4;

    private String reportEngineStatus4;

    private String reportEngineResult4;

    private String reportEngineComment4;

    private String configEngineStatus4;

    private String configEngineResult4;

    private String configEngineComment4;

    private String metricEngineStatus4;

    private String metricEngineResult4;

    private String metricEngineComment4;

    private String decisionEngineV2Status4;

    private String decisionEngineV2Result4;

    private String decisionEngineV2Comment4;

    private String traceEngineStatus4;

    private String traceEngineResult4;

    private String traceEngineComment4;

    private String contextEngineStatus4;

    private String contextEngineResult4;

    private String contextEngineComment4;

    private String eventEngineStatus4;

    private String eventEngineResult4;

    private String eventEngineComment4;

    private String ruleEngineStatus5;

    private String ruleEngineResult5;

    private String ruleEngineComment5;

    private String scoreEngineStatus5;

    private String scoreEngineResult5;

    private String scoreEngineComment5;

    private String modelEngineStatus5;

    private String modelEngineResult5;

    private String modelEngineComment5;

    private String featureEngineStatus5;

    private String featureEngineResult5;

    private String featureEngineComment5;

    private String decisionEngineStatus5;

    private String decisionEngineResult5;

    private String decisionEngineComment5;

    private String monitorEngineStatus5;

    private String monitorEngineResult5;

    private String monitorEngineComment5;

    private String alertEngineStatus5;

    private String alertEngineResult5;

    private String alertEngineComment5;

    private String auditEngineStatus5;

    private String auditEngineResult5;

    private String auditEngineComment5;

    private String reportEngineStatus5;

    private String reportEngineResult5;

    private String reportEngineComment5;

    private String configEngineStatus5;

    private String configEngineResult5;

    private String configEngineComment5;

    private String metricEngineStatus5;

    private String metricEngineResult5;

    private String metricEngineComment5;

    private String decisionEngineV2Status5;

    private String decisionEngineV2Result5;

    private String decisionEngineV2Comment5;

    private String traceEngineStatus5;

    private String traceEngineResult5;

    private String traceEngineComment5;

    private String contextEngineStatus5;

    private String contextEngineResult5;

    private String contextEngineComment5;

    private String eventEngineStatus5;

    private String eventEngineResult5;

    private String eventEngineComment5;

    private String ruleEngineStatus6;

    private String ruleEngineResult6;

    private String ruleEngineComment6;

    private String scoreEngineStatus6;

    private String scoreEngineResult6;

    private String scoreEngineComment6;

    private String modelEngineStatus6;

    private String modelEngineResult6;

    private String modelEngineComment6;

    private String featureEngineStatus6;

    private String featureEngineResult6;

    private String featureEngineComment6;

    private String decisionEngineStatus6;

    private String decisionEngineResult6;

    private String decisionEngineComment6;

    private String monitorEngineStatus6;

    private String monitorEngineResult6;

    private String monitorEngineComment6;

    private String alertEngineStatus6;

    private String alertEngineResult6;

    private String alertEngineComment6;

    private String auditEngineStatus6;

    private String auditEngineResult6;

    private String auditEngineComment6;

    private String reportEngineStatus6;

    private String reportEngineResult6;

    private String reportEngineComment6;

    private String configEngineStatus6;

    private String configEngineResult6;

    private String configEngineComment6;

    private String metricEngineStatus6;

    private String metricEngineResult6;

    private String metricEngineComment6;

    private String decisionEngineV2Status6;

    private String decisionEngineV2Result6;

    private String decisionEngineV2Comment6;

    private String traceEngineStatus6;

    private String traceEngineResult6;

    private String traceEngineComment6;

    private String contextEngineStatus6;

    private String contextEngineResult6;

    private String contextEngineComment6;

    private String eventEngineStatus6;

    private String eventEngineResult6;

    private String eventEngineComment6;

    private String ruleEngineStatus7;

    private String ruleEngineResult7;

    private String ruleEngineComment7;

    private String scoreEngineStatus7;

    private String scoreEngineResult7;

    private String scoreEngineComment7;

    private String modelEngineStatus7;

    private String modelEngineResult7;

    private String modelEngineComment7;

    private String featureEngineStatus7;

    private String featureEngineResult7;

    private String featureEngineComment7;

    private String decisionEngineStatus7;

    private String decisionEngineResult7;

    private String decisionEngineComment7;

    private String monitorEngineStatus7;

    private String monitorEngineResult7;

    private String monitorEngineComment7;

    private String alertEngineStatus7;

    private String alertEngineResult7;

    private String alertEngineComment7;

    private String auditEngineStatus7;

    private String auditEngineResult7;

    private String auditEngineComment7;

    private String reportEngineStatus7;

    private String reportEngineResult7;

    private String reportEngineComment7;

    private String configEngineStatus7;

    private String configEngineResult7;

    private String configEngineComment7;

    private String metricEngineStatus7;

    private String metricEngineResult7;

    private String metricEngineComment7;

    private String decisionEngineV2Status7;

    private String decisionEngineV2Result7;

    private String decisionEngineV2Comment7;

    private String traceEngineStatus7;

    private String traceEngineResult7;

    private String traceEngineComment7;

    private String contextEngineStatus7;

    private String contextEngineResult7;

    private String contextEngineComment7;

    private String eventEngineStatus7;

    private String eventEngineResult7;

    private String eventEngineComment7;

    private String ruleEngineStatus8;

    private String ruleEngineResult8;

    private String ruleEngineComment8;

    private String scoreEngineStatus8;

    private String scoreEngineResult8;

    private String scoreEngineComment8;

    private String modelEngineStatus8;

    private String modelEngineResult8;

    private String modelEngineComment8;

    private String featureEngineStatus8;

    private String featureEngineResult8;

    private String featureEngineComment8;

    private String decisionEngineStatus8;

    private String decisionEngineResult8;

    private String decisionEngineComment8;

    private String monitorEngineStatus8;

    private String monitorEngineResult8;

    private String monitorEngineComment8;

    private String alertEngineStatus8;

    private String alertEngineResult8;

    private String alertEngineComment8;

    private String auditEngineStatus8;

    private String auditEngineResult8;

    private String auditEngineComment8;

    private String reportEngineStatus8;

    private String reportEngineResult8;

    private String reportEngineComment8;

    private String configEngineStatus8;

    private String configEngineResult8;

    private String configEngineComment8;

    private String metricEngineStatus8;

    private String metricEngineResult8;

    private String metricEngineComment8;

    private String decisionEngineV2Status8;

    private String decisionEngineV2Result8;

    private String decisionEngineV2Comment8;

    private String traceEngineStatus8;

    private String traceEngineResult8;

    private String traceEngineComment8;

    private String contextEngineStatus8;

    private String contextEngineResult8;

    private String contextEngineComment8;

    private String eventEngineStatus8;

    private String eventEngineResult8;

    private String eventEngineComment8;

    private String ruleEngineStatus9;

    private String ruleEngineResult9;

    private String ruleEngineComment9;

    private String scoreEngineStatus9;

    private String scoreEngineResult9;

    private String scoreEngineComment9;

    private String modelEngineStatus9;

    private String modelEngineResult9;

    private String modelEngineComment9;

    private String featureEngineStatus9;

    private String featureEngineResult9;

    private String featureEngineComment9;

    private String decisionEngineStatus9;

    private String decisionEngineResult9;

    private String decisionEngineComment9;

    private String monitorEngineStatus9;

    private String monitorEngineResult9;

    private String monitorEngineComment9;

    private String alertEngineStatus9;

    private String alertEngineResult9;

    private String alertEngineComment9;

    private String auditEngineStatus9;

    private String auditEngineResult9;

    private String auditEngineComment9;

    private String reportEngineStatus9;

    private String reportEngineResult9;

    private String reportEngineComment9;

    private String configEngineStatus9;

    private String configEngineResult9;

    private String configEngineComment9;

    private String metricEngineStatus9;

    private String metricEngineResult9;

    private String metricEngineComment9;

    private String decisionEngineV2Status9;

    private String decisionEngineV2Result9;

    private String decisionEngineV2Comment9;

    private String traceEngineStatus9;

    private String traceEngineResult9;

    private String traceEngineComment9;

    private String contextEngineStatus9;

    private String contextEngineResult9;

    private String contextEngineComment9;

    private String eventEngineStatus9;

    private String eventEngineResult9;

    private String eventEngineComment9;

    private String ruleEngineStatus10;

    private String ruleEngineResult10;

    private String ruleEngineComment10;

    private String scoreEngineStatus10;

    private String scoreEngineResult10;

    private String scoreEngineComment10;

    private String modelEngineStatus10;

    private String modelEngineResult10;

    private String modelEngineComment10;

    private String featureEngineStatus10;

    private String featureEngineResult10;

    private String featureEngineComment10;

    private String decisionEngineStatus10;

    private String decisionEngineResult10;

    private String decisionEngineComment10;

    private String monitorEngineStatus10;

    private String monitorEngineResult10;

    private String monitorEngineComment10;

    private String alertEngineStatus10;

    private String alertEngineResult10;

    private String alertEngineComment10;

    private String auditEngineStatus10;

    private String auditEngineResult10;

    private String auditEngineComment10;

    private String reportEngineStatus10;

    private String reportEngineResult10;

    private String reportEngineComment10;

    private String configEngineStatus10;

    private String configEngineResult10;

    private String configEngineComment10;

    private String metricEngineStatus10;

    private String metricEngineResult10;

    private String metricEngineComment10;

    private String decisionEngineV2Status10;

    private String decisionEngineV2Result10;

    private String decisionEngineV2Comment10;

    private String traceEngineStatus10;

    private String traceEngineResult10;

    private String traceEngineComment10;

    private String contextEngineStatus10;

    private String contextEngineResult10;

    private String contextEngineComment10;

    private String eventEngineStatus10;

    private String eventEngineResult10;

    private String eventEngineComment10;
}
