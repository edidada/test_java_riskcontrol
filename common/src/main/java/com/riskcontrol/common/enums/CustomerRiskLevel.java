package com.riskcontrol.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CustomerRiskLevel {

    LOW("low", "低风险", 1),
    MEDIUM_LOW("medium_low", "中低风险", 2),
    MEDIUM("medium", "中风险", 3),
    MEDIUM_HIGH("medium_high", "中高风险", 4),
    HIGH("high", "高风险", 5);

    private final String code;
    private final String description;
    private final int level;
}
