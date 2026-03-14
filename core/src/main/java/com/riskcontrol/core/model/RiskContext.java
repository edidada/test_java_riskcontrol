package com.riskcontrol.core.model;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

@Data
public class RiskContext implements Serializable {

    private static final long serialVersionUID = 1L;

    private String traceId;

    private String requestId;

    private String userId;

    private String orderId;

    private String transactionId;

    private String eventType;

    private Date eventTime;

    private Map<String, Object> attributes;

    private Map<String, Object> userInfos;

    private Map<String, Object> transactionInfos;

    private Map<String, Object> deviceInfos;

    private Map<String, Object> locationInfos;

    private Map<String, Object> behaviorInfos;

    private Map<String, Object> riskScores;

    private Map<String, Object> ruleResults;

    private Map<String, Object> modelResults;

    private Map<String, Object> features;

    private String decision;

    private String decisionReason;

    private Integer decisionScore;

    private String decisionSource;

    private Date decisionTime;

    private String status;

    private String errorCode;

    private String errorMessage;

    private Long executionTime;

    public RiskContext() {
        this.eventTime = new Date();
        this.decisionTime = new Date();
        this.status = "pending";
        this.decision = "pending";
    }

    public RiskContext putAttribute(String key, Object value) {
        if (this.attributes == null) {
            this.attributes = new java.util.HashMap<>();
        }
        this.attributes.put(key, value);
        return this;
    }

    public RiskContext putUserInfo(String key, Object value) {
        if (this.userInfos == null) {
            this.userInfos = new java.util.HashMap<>();
        }
        this.userInfos.put(key, value);
        return this;
    }

    public RiskContext putTransactionInfo(String key, Object value) {
        if (this.transactionInfos == null) {
            this.transactionInfos = new java.util.HashMap<>();
        }
        this.transactionInfos.put(key, value);
        return this;
    }

    public RiskContext putDeviceInfo(String key, Object value) {
        if (this.deviceInfos == null) {
            this.deviceInfos = new java.util.HashMap<>();
        }
        this.deviceInfos.put(key, value);
        return this;
    }

    public RiskContext putLocationInfo(String key, Object value) {
        if (this.locationInfos == null) {
            this.locationInfos = new java.util.HashMap<>();
        }
        this.locationInfos.put(key, value);
        return this;
    }

    public RiskContext putBehaviorInfo(String key, Object value) {
        if (this.behaviorInfos == null) {
            this.behaviorInfos = new java.util.HashMap<>();
        }
        this.behaviorInfos.put(key, value);
        return this;
    }

    public RiskContext putRiskScore(String key, Object value) {
        if (this.riskScores == null) {
            this.riskScores = new java.util.HashMap<>();
        }
        this.riskScores.put(key, value);
        return this;
    }

    public RiskContext putRuleResult(String key, Object value) {
        if (this.ruleResults == null) {
            this.ruleResults = new java.util.HashMap<>();
        }
        this.ruleResults.put(key, value);
        return this;
    }

    public RiskContext putModelResult(String key, Object value) {
        if (this.modelResults == null) {
            this.modelResults = new java.util.HashMap<>();
        }
        this.modelResults.put(key, value);
        return this;
    }

    public RiskContext putFeature(String key, Object value) {
        if (this.features == null) {
            this.features = new java.util.HashMap<>();
        }
        this.features.put(key, value);
        return this;
    }

    public Object getAttribute(String key) {
        return this.attributes != null ? this.attributes.get(key) : null;
    }

    public Object getUserInfo(String key) {
        return this.userInfos != null ? this.userInfos.get(key) : null;
    }

    public Object getTransactionInfo(String key) {
        return this.transactionInfos != null ? this.transactionInfos.get(key) : null;
    }

    public Object getDeviceInfo(String key) {
        return this.deviceInfos != null ? this.deviceInfos.get(key) : null;
    }

    public Object getLocationInfo(String key) {
        return this.locationInfos != null ? this.locationInfos.get(key) : null;
    }

    public Object getBehaviorInfo(String key) {
        return this.behaviorInfos != null ? this.behaviorInfos.get(key) : null;
    }

    public Object getRiskScore(String key) {
        return this.riskScores != null ? this.riskScores.get(key) : null;
    }

    public Object getRuleResult(String key) {
        return this.ruleResults != null ? this.ruleResults.get(key) : null;
    }

    public Object getModelResult(String key) {
        return this.modelResults != null ? this.modelResults.get(key) : null;
    }

    public Object getFeature(String key) {
        return this.features != null ? this.features.get(key) : null;
    }

    public void startTimer() {
        this.executionTime = System.currentTimeMillis();
    }

    public void stopTimer() {
        if (this.executionTime != null) {
            this.executionTime = System.currentTimeMillis() - this.executionTime;
        }
    }

    public long getExecutionTime() {
        return this.executionTime != null ? this.executionTime : 0;
    }
}
