package com.riskcontrol.external.dto;

import lombok.Data;

import java.util.List;

@Data
public class PythonGraphResult {
    private List<Community> communities;
    private List<Anomaly> anomalies;
    private Long analyzeTime;
}
