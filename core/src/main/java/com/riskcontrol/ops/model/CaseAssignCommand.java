package com.riskcontrol.ops.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class CaseAssignCommand implements Serializable {

    private static final long serialVersionUID = 1L;

    private String caseId;

    private String assignee;

    private String operatorId;

    private String comment;
}
