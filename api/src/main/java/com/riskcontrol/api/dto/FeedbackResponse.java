package com.riskcontrol.api.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class FeedbackResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private String feedbackId;

    private String requestId;

    private String caseId;

    private String labelType;

    private String labelValue;

    private String source;

    private LocalDateTime feedbackTime;

    private LocalDateTime createTime;
}
