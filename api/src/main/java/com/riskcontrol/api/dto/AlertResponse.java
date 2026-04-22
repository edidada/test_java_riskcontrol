package com.riskcontrol.api.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class AlertResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private String alertId;

    private String requestId;

    private String tenantId;

    private String sceneCode;

    private String alertType;

    private String alertLevel;

    private String subjectId;

    private String finalDecision;

    private String alertStatus;

    private String title;

    private String content;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
