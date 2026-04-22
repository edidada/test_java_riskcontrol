package com.riskcontrol.api.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class CaseCreateRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private String requestId;

    private String alertId;

    private String tenantId;

    private String caseType;

    private String priority;

    private String assignee;

    private String operatorId;

    private String comment;
}
