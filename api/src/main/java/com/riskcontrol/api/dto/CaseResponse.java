package com.riskcontrol.api.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class CaseResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private String caseId;

    private String requestId;

    private String alertId;

    private String tenantId;

    private String caseType;

    private String caseStatus;

    private String priority;

    private String assignee;

    private LocalDateTime slaDeadline;

    private String reviewResult;

    private String reviewComment;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private List<CaseLogResponse> logs = new ArrayList<CaseLogResponse>();
}
