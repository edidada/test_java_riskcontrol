package com.riskcontrol.external.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class PythonScoringRequest {
    private String userId;
    private String orderId;
    private Double amount;
    private String ipAddress;
    private String deviceInfo;
    private Integer transactionFrequency;
    private Double latitude;
    private Double longitude;
}
