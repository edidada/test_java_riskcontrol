package com.riskcontrol.api.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class CaseReviewRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private String operatorId;

    private String reviewResult;

    private String reviewComment;

    private String labelType;

    private String labelValue;
}
