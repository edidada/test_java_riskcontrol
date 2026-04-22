package com.riskcontrol.ops.model;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CreateFeedbackCommand implements Serializable {

    private static final long serialVersionUID = 1L;

    private String requestId;

    private String caseId;

    private String labelType;

    private String labelValue;

    private String source;

    private LocalDateTime feedbackTime;
}
