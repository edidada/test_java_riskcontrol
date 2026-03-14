package com.riskcontrol.external.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class NebulaDecision {
    private String eventId;
    private String decision;
    private String reason;
    private Integer score;
    private List<String> triggeredRules;
    private List<String> actions;
    private Long executeTime;
}
