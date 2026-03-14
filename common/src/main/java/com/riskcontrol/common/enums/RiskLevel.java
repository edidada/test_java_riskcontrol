package com.riskcontrol.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RiskLevel {

    CRITICAL("critical", "严重风险"),
    HIGH("high", "高风险"),
    MEDIUM("medium", "中风险"),
    LOW("low", "低风险"),
    MINIMAL("minimal", "最小风险"),
    UNKNOWN("unknown", "未知风险");

    private final String code;
    private final String description;
}
