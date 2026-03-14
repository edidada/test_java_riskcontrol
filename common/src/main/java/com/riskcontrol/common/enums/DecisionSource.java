package com.riskcontrol.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum DecisionSource {

    API("api", "API调用"),
    WEB("web", "网页端"),
    MOBILE("mobile", "移动端"),
    APP("app", "应用端"),
    BATCH("batch", "批量处理"),
    SCHEDULED("scheduled", "定时任务"),
    MANUAL("manual", "人工操作"),
    AUTOMATIC("automatic", "自动处理"),
    REALTIME("realtime", "实时处理"),
    STREAM("stream", "流处理"),
    EVENT("event", "事件驱动"),
    RULE("rule", "规则引擎"),
    MODEL("model", "模型引擎"),
    FEATURE("feature", "特征引擎"),
    DECISION("decision", "决策引擎"),
    MONITOR("monitor", "监控引擎"),
    ALERT("alert", "告警引擎"),
    AUDIT("audit", "审计引擎"),
    REPORT("report", "报表引擎"),
    CONFIG("config", "配置引擎"),
    METRIC("metric", "指标引擎"),
    TRACE("trace", "追踪引擎"),
    CONTEXT("context", "上下文引擎");

    private final String code;
    private final String description;
}
