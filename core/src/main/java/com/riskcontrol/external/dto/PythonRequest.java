package com.riskcontrol.external.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class PythonRequest {
    private String userId;
    private String orderId;
    private List<Double> features;
    private String modelVersion;
}
