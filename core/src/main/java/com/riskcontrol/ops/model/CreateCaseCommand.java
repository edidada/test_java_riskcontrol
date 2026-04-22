package com.riskcontrol.ops.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class CreateCaseCommand implements Serializable {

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
