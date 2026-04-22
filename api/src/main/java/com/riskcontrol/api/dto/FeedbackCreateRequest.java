package com.riskcontrol.api.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class FeedbackCreateRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private String requestId;

    private String caseId;

    private String labelType;

    private String labelValue;

    private String source;

    private String feedbackTime;
}
