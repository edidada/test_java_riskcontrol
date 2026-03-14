package com.riskcontrol.algorithms.impl;

import com.riskcontrol.algorithms.Feature;
import com.riskcontrol.algorithms.RiskScoreResult;
import com.riskcontrol.algorithms.RiskScoringAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class SimpleRiskScoringAlgorithm implements RiskScoringAlgorithm {

    @Override
    public RiskScoreResult calculateScore(String userId, String orderId, Object data) {
        long startTime = System.currentTimeMillis();

        RiskScoreResult result = new RiskScoreResult();
        result.setUserId(userId);
        result.setOrderId(orderId);

        double fraudScore = calculateFraudScore(userId, orderId, data);
        double moneyLaunderingScore = calculateMoneyLaunderingScore(userId, orderId, data);
        double sanctionsScore = calculateSanctionsScore(userId, orderId, data);
        double reputationScore = calculateReputationScore(userId, orderId, data);
        double behaviorScore = calculateBehaviorScore(userId, orderId, data);
        double anomalyScore = calculateAnomalyScore(userId, orderId, data);
        double correlationScore = calculateCorrelationScore(userId, orderId, data);

        result.setFraudScore((int) fraudScore);
        result.setMoneyLaunderingScore((int) moneyLaunderingScore);
        result.setSanctionsScore((int) sanctionsScore);
        result.setReputationScore((int) reputationScore);
        result.setBehaviorScore((int) behaviorScore);
        result.setAnomalyScore((int) anomalyScore);
        result.setCorrelationScore((int) correlationScore);

        int totalScore = (int) (fraudScore * 0.3 + moneyLaunderingScore * 0.2 + sanctionsScore * 0.15 +
                reputationScore * 0.1 + behaviorScore * 0.1 + anomalyScore * 0.1 + correlationScore * 0.05);

        result.setTotalScore(totalScore);
        result.setLevel(calculateRiskLevel(totalScore));

        List<String> reasons = generateRiskReasons(result);
        result.setReason(String.join("; ", reasons));

        result.setCalculateTime(System.currentTimeMillis() - startTime);

        return result;
    }

    @Override
    public RiskScoreResult calculateScoreWithFeatures(String userId, String orderId, List<Feature> features) {
        long startTime = System.currentTimeMillis();

        RiskScoreResult result = new RiskScoreResult();
        result.setUserId(userId);
        result.setOrderId(orderId);

        double fraudScore = calculateScoreFromFeatures(features, "fraud");
        double moneyLaunderingScore = calculateScoreFromFeatures(features, "money_laundering");
        double sanctionsScore = calculateScoreFromFeatures(features, "sanctions");
        double reputationScore = calculateScoreFromFeatures(features, "reputation");
        double behaviorScore = calculateScoreFromFeatures(features, "behavior");
        double anomalyScore = calculateScoreFromFeatures(features, "anomaly");
        double correlationScore = calculateScoreFromFeatures(features, "correlation");

        result.setFraudScore((int) fraudScore);
        result.setMoneyLaunderingScore((int) moneyLaunderingScore);
        result.setSanctionsScore((int) sanctionsScore);
        result.setReputationScore((int) reputationScore);
        result.setBehaviorScore((int) behaviorScore);
        result.setAnomalyScore((int) anomalyScore);
        result.setCorrelationScore((int) correlationScore);

        int totalScore = (int) (fraudScore * 0.3 + moneyLaunderingScore * 0.2 + sanctionsScore * 0.15 +
                reputationScore * 0.1 + behaviorScore * 0.1 + anomalyScore * 0.1 + correlationScore * 0.05);

        result.setTotalScore(totalScore);
        result.setLevel(calculateRiskLevel(totalScore));

        List<String> reasons = generateRiskReasons(result);
        result.setReason(String.join("; ", reasons));

        result.setCalculateTime(System.currentTimeMillis() - startTime);

        return result;
    }

    @Override
    public double calculateFraudScore(String userId, String orderId, Object data) {
        return evaluateRisk(data, "fraud", 100);
    }

    @Override
    public double calculateMoneyLaunderingScore(String userId, String orderId, Object data) {
        return evaluateRisk(data, "money_laundering", 80);
    }

    @Override
    public double calculateSanctionsScore(String userId, String orderId, Object data) {
        return evaluateRisk(data, "sanctions", 90);
    }

    @Override
    public double calculateReputationScore(String userId, String orderId, Object data) {
        return evaluateRisk(data, "reputation", 70);
    }

    @Override
    public double calculateBehaviorScore(String userId, String orderId, Object data) {
        return evaluateRisk(data, "behavior", 60);
    }

    @Override
    public double calculateAnomalyScore(String userId, String orderId, Object data) {
        return evaluateRisk(data, "anomaly", 85);
    }

    @Override
    public double calculateCorrelationScore(String userId, String orderId, Object data) {
        return evaluateRisk(data, "correlation", 75);
    }

    @Override
    public String calculateRiskLevel(Integer totalScore) {
        if (totalScore >= 80) {
            return "CRITICAL";
        } else if (totalScore >= 60) {
            return "HIGH";
        } else if (totalScore >= 40) {
            return "MEDIUM";
        } else if (totalScore >= 20) {
            return "LOW";
        } else {
            return "MINIMAL";
        }
    }

    @Override
    public List<String> generateRiskReasons(RiskScoreResult result) {
        List<String> reasons = new ArrayList<>();

        if (result.getFraudScore() > 50) {
            reasons.add("High fraud risk detected");
        }
        if (result.getMoneyLaunderingScore() > 50) {
            reasons.add("Potential money laundering activity");
        }
        if (result.getSanctionsScore() > 50) {
            reasons.add("Sanctions list match");
        }
        if (result.getReputationScore() > 50) {
            reasons.add("Poor reputation score");
        }
        if (result.getBehaviorScore() > 50) {
            reasons.add("Abnormal behavior pattern");
        }
        if (result.getAnomalyScore() > 50) {
            reasons.add("Anomalous transaction pattern");
        }
        if (result.getCorrelationScore() > 50) {
            reasons.add("Suspicious correlation detected");
        }

        return reasons;
    }

    private double evaluateRisk(Object data, String riskType, int maxScore) {
        if (data == null) {
            return 0;
        }

        try {
            if (data instanceof java.util.Map) {
                java.util.Map<?, ?> map = (java.util.Map<?, ?>) data;
                Object value = map.get(riskType + "_score");
                if (value instanceof Number) {
                    return ((Number) value).doubleValue() / 100.0 * maxScore;
                }

                Object amount = map.get("amount");
                if (amount instanceof Number) {
                    double amountValue = ((Number) amount).doubleValue();
                    if (riskType.equals("fraud")) {
                        if (amountValue > 10000) return 80;
                        if (amountValue > 5000) return 50;
                        if (amountValue > 1000) return 20;
                    }
                    if (riskType.equals("money_laundering")) {
                        if (amountValue > 50000) return 90;
                        if (amountValue > 20000) return 60;
                        if (amountValue > 5000) return 30;
                    }
                }

                Object frequency = map.get("frequency");
                if (frequency instanceof Number) {
                    int freq = ((Number) frequency).intValue();
                    if (riskType.equals("behavior")) {
                        if (freq > 10) return 80;
                        if (freq > 5) return 50;
                        if (freq > 2) return 20;
                    }
                }

                Object hour = map.get("hour");
                if (hour instanceof Number) {
                    int h = ((Number) hour).intValue();
                    if (riskType.equals("anomaly")) {
                        if (h < 6 || h > 22) return 70;
                        if (h < 8 || h > 20) return 40;
                    }
                }

                Object region = map.get("region");
                if (region instanceof String) {
                    if (riskType.equals("sanctions")) {
                        if ("high_risk".equals(region)) return 90;
                        if ("medium_risk".equals(region)) return 50;
                    }
                }

                Object deviceRisk = map.get("deviceRisk");
                if (deviceRisk instanceof Number) {
                    if (riskType.equals("fraud")) {
                        int risk = ((Number) deviceRisk).intValue();
                        if (risk > 8) return 90;
                        if (risk > 5) return 60;
                        if (risk > 2) return 30;
                    }
                }

                Object networkType = map.get("networkType");
                if (networkType instanceof String) {
                    if (riskType.equals("anomaly")) {
                        if ("vpn".equals(networkType) || "proxy".equals(networkType)) return 70;
                        if ("public_wifi".equals(networkType)) return 50;
                    }
                }

                Object creditScore = map.get("creditScore");
                if (creditScore instanceof Number) {
                    if (riskType.equals("reputation")) {
                        int score = ((Number) creditScore).intValue();
                        if (score < 300) return 90;
                        if (score < 600) return 60;
                        if (score < 800) return 30;
                    }
                }

                Object totalScore = map.get("totalScore");
                if (totalScore instanceof Number) {
                    if (riskType.equals("correlation")) {
                        int score = ((Number) totalScore).intValue();
                        if (score > 80) return 90;
                        if (score > 50) return 60;
                        if (score > 20) return 30;
                    }
                }
            }
        } catch (Exception e) {
            log.error("Risk evaluation error: riskType={}, error={}", riskType, e.getMessage(), e);
        }

        return 0;
    }

    private double calculateScoreFromFeatures(List<Feature> features, String riskType) {
        double score = 0;

        for (Feature feature : features) {
            if (feature.getName().contains(riskType)) {
                Double weight = feature.getWeight() != null ? feature.getWeight() : 1.0;
                score += weight;
            }
        }

        return Math.min(score, 100);
    }
}
