package com.riskcontrol.ops.model;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class AlertQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private String requestId;

    private String tenantId;

    private String sceneCode;

    private String alertLevel;

    private String alertStatus;

    private String subjectId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private int pageNo = 1;

    private int pageSize = 20;
}
