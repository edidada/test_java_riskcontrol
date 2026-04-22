package com.riskcontrol.ops.model;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class FeedbackQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private String requestId;

    private String caseId;

    private String labelType;

    private String source;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private int pageNo = 1;

    private int pageSize = 20;
}
