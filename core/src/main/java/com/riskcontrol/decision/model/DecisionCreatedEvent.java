package com.riskcontrol.decision.model;

import java.io.Serializable;
import java.util.List;

/**
 * Event payload published to RocketMQ after a decision is created (Note 3).
 * Lives in the core module so both the producer (core) and the consumer (application)
 * can depend on it without creating a circular dependency.
 */
public class DecisionCreatedEvent implements Serializable {

    private String requestId;
    private String decisionId;
    private String tenantId;
    private String sceneCode;
    private String partnerCode;
    private String partnerRequestId;
    private String subjectId;
    private String decision;
    private String riskLevel;
    private List<String> actions;
    private String reasonSummary;
    private String occurTime;

    public String getRequestId() { return requestId; }
    public void setRequestId(String v) { this.requestId = v; }
    public String getDecisionId() { return decisionId; }
    public void setDecisionId(String v) { this.decisionId = v; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String v) { this.tenantId = v; }
    public String getSceneCode() { return sceneCode; }
    public void setSceneCode(String v) { this.sceneCode = v; }
    public String getPartnerCode() { return partnerCode; }
    public void setPartnerCode(String v) { this.partnerCode = v; }
    public String getPartnerRequestId() { return partnerRequestId; }
    public void setPartnerRequestId(String v) { this.partnerRequestId = v; }
    public String getSubjectId() { return subjectId; }
    public void setSubjectId(String v) { this.subjectId = v; }
    public String getDecision() { return decision; }
    public void setDecision(String v) { this.decision = v; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String v) { this.riskLevel = v; }
    public List<String> getActions() { return actions; }
    public void setActions(List<String> v) { this.actions = v; }
    public String getReasonSummary() { return reasonSummary; }
    public void setReasonSummary(String v) { this.reasonSummary = v; }
    public String getOccurTime() { return occurTime; }
    public void setOccurTime(String v) { this.occurTime = v; }
}
