package com.riskcontrol.ops.model;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CaseQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private String requestId;

    private String alertId;

    private String tenantId;

    private String caseStatus;

    private String assignee;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private int pageNo = 1;

    private int pageSize = 20;
}
