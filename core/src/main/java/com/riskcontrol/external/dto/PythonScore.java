package com.riskcontrol.external.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class PythonScore {
    private Integer totalScore;
    private String level;
    private String reason;
    private Map<String, Integer> scores;
    private Long calculateTime;
}
