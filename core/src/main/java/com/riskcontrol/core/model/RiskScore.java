package com.riskcontrol.core.model;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class RiskScore implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String userId;

    private String orderId;

    private String transactionId;

    private Integer totalScore;

    private Integer fraudScore;

    private Integer moneyLaunderingScore;

    private Integer sanctionsScore;

    private Integer reputationScore;

    private Integer behaviorScore;

    private Integer anomalyScore;

    private Integer correlationScore;

    private Integer deviceScore;

    private Integer locationScore;

    private Integer transactionScore;

    private Integer networkScore;

    private String level;

    private String reason;

    private Date scoreTime;

    private String modelVersion;

    private String featureVersion;

    private String ruleVersion;

    private String environment;

    private String tenantId;

    private String sessionId;

    private String ipAddress;

    private String userAgent;

    private String deviceFingerprint;

    private String location2;

    private String geoDistance;

    private String timeDiff;

    private String riskFactors;

    private String mitigationActions;

    private String alertId;

    private String auditId;

    private String reportId;

    private String nextAction;

    private String reviewer;

    private Date reviewTime;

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
}
