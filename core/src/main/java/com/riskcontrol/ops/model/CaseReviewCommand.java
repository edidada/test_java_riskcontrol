package com.riskcontrol.ops.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class CaseReviewCommand implements Serializable {

    private static final long serialVersionUID = 1L;

    private String caseId;

    private String operatorId;

    private String reviewResult;

    private String reviewComment;

    private String labelType;

    private String labelValue;
}
