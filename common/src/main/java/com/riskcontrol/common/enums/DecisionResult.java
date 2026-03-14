package com.riskcontrol.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum DecisionResult {

    APPROVED("approved", "通过"),
    REJECTED("rejected", "拒绝"),
    MANUAL_REVIEW("manual_review", "人工审核"),
    FRAUD_SUSPECTED("fraud_suspected", "疑似欺诈"),
    HIGH_RISK("high_risk", "高风险"),
    MEDIUM_RISK("medium_risk", "中风险"),
    LOW_RISK("low_risk", "低风险"),
    ESCALATED("escalated", "升级"),
    FLAGGED("flagged", "标记"),
    MONITORED("monitored", "监控"),
    APPROVED_WITH_CONDITIONS("approved_with_conditions", "有条件通过"),
    REJECTED_WITH_CONDITIONS("rejected_with_conditions", "有条件拒绝"),
    PENDING("pending", "待处理"),
    CANCELLED("cancelled", "已取消"),
    EXPIRED("expired", "已过期"),
    VERIFIED("verified", "已验证"),
    UNVERIFIED("unverified", "未验证");

    private final String code;
    private final String description;
}
