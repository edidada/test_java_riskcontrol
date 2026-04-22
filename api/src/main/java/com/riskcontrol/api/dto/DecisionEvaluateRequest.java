package com.riskcontrol.api.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Data
public class DecisionEvaluateRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private String tenantId;

    private String partnerCode;

    private String partnerRequestId;

    private String sceneCode;

    private String productCode;

    private String eventType;

    private String subjectType;

    private String subjectId;

    private String accountId;

    private String orderId;

    private String transactionId;

    private BigDecimal amount;

    private String currency;

    private String ip;

    private String deviceId;

    private DecisionLocationRequest location;

    private String occurTime;

    private Map<String, Object> ext = new HashMap<String, Object>();
}
