package com.riskcontrol.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RuleType {

    BLACKLIST("blacklist", "黑名单规则"),
    WHITELIST("whitelist", "白名单规则"),
    THRESHOLD("threshold", "阈值规则"),
    FREQUENCY("frequency", "频率规则"),
    GELOCATION("geolocation", "地理位置规则"),
    BEHAVIOR("behavior", "行为规则"),
    ANOMALY_DETECTION("anomaly_detection", "异常检测规则"),
    CORRELATION("correlation", "关联规则"),
    MACHINE_LEARNING("machine_learning", "机器学习规则"),
    STATISTICAL("statistical", "统计规则"),
    SCORE("score", "评分规则"),
    DECISION_TREE("decision_tree", "决策树规则"),
    NEURAL_NETWORK("neural_network", "神经网络规则"),
    RANDOM_FOREST("random_forest", "随机森林规则"),
    BOOSTING("boosting", "提升规则"),
    CLUSTERING("clustering", "聚类规则"),
    CLASSIFICATION("classification", "分类规则"),
    REGRESSION("regression", "回归规则"),
    TIME_SERIES("time_series", "时间序列规则"),
    SEQUENCE("sequence", "序列规则"),
    ASSOCIATION("association", "关联规则");

    private final String code;
    private final String description;
}
