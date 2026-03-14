package com.riskcontrol.core.model;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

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

    private Map<String, Object> decisionDetails;

    private List<String> rulesTriggered;

    private List<String> rulesFailed;

    private Date decisionTime;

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
