package com.riskcontrol.external.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class FlinkEvent {
    private String eventId;
    private String userId;
    private String orderId;
    private String eventType;
    private Double amount;
    private Long timestamp;
    private Map<String, String> metadata;
}
