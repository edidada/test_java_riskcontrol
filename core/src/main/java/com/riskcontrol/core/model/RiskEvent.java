package com.riskcontrol.core.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class RiskEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String eventId;

    private String eventType;

    private String eventSource;

    private String eventLevel;

    private String eventStatus;

    private String eventDescription;

    private java.util.Map<String, Object> eventContent;

    private java.util.Date eventTime;

    private java.util.Date createTime;

    private java.util.Date updateTime;

    private String createdBy;

    private String updatedBy;

    private String traceId;

    private String requestId;

    private String userId;

    private String orderId;

    private String transactionId;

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

    private String eventStatus2;

    private String eventResult2;

    private String eventComment2;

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
}
