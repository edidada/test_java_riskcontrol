package com.riskcontrol.external.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class NebulaEvent {
    private String eventId;
    private String userId;
    private String orderId;
    private Map<String, Object> variables;
    private Long timestamp;
}
