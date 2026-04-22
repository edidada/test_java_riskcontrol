package com.riskcontrol.api.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CaseLogResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private String caseId;

    private String action;

    private String operatorId;

    private String fromStatus;

    private String toStatus;

    private String comment;

    private LocalDateTime createTime;
}
