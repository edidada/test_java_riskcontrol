package com.riskcontrol.algorithms;

import java.util.List;

public interface RiskScoringAlgorithm {

    RiskScoreResult calculateScore(String userId, String orderId, Object data);

    RiskScoreResult calculateScoreWithFeatures(String userId, String orderId, List<Feature> features);

    double calculateFraudScore(String userId, String orderId, Object data);

    double calculateMoneyLaunderingScore(String userId, String orderId, Object data);

    double calculateSanctionsScore(String userId, String orderId, Object data);

    double calculateReputationScore(String userId, String orderId, Object data);

    double calculateBehaviorScore(String userId, String orderId, Object data);

    double calculateAnomalyScore(String userId, String orderId, Object data);

    double calculateCorrelationScore(String userId, String orderId, Object data);

    String calculateRiskLevel(Integer totalScore);

    List<String> generateRiskReasons(RiskScoreResult result);
}
