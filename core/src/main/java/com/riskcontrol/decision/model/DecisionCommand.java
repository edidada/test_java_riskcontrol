package com.riskcontrol.decision.model;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

@Data
public class DecisionCommand implements Serializable {

    private static final long serialVersionUID = 1L;

    private String requestId;

    private String traceId;

    private String idempotencyKey;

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

    private DecisionLocation location;

    private OffsetDateTime occurTime;

    private Map<String, Object> ext = new HashMap<>();
}
