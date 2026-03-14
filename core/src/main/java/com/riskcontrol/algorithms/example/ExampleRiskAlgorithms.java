package com.riskcontrol.algorithms.example;

import com.riskcontrol.algorithms.Feature;
import com.riskcontrol.algorithms.RiskScoreResult;
import com.riskcontrol.algorithms.RiskScoringAlgorithm;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class ExampleRiskAlgorithms {

    private final RiskScoringAlgorithm riskScoringAlgorithm;

    public ExampleRiskAlgorithms(RiskScoringAlgorithm riskScoringAlgorithm) {
        this.riskScoringAlgorithm = riskScoringAlgorithm;
    }

    public RiskScoreResult createExampleLargeAmountRiskScore() {
        System.out.println("Creating example large amount risk score");

        Feature fraudFeature = new Feature();
        fraudFeature.setName("fraud_score");
        fraudFeature.setValue("85");
        fraudFeature.setWeight(0.3);

        Feature anomalyFeature = new Feature();
        anomalyFeature.setName("anomaly_score");
        anomalyFeature.setValue("70");
        anomalyFeature.setWeight(0.1);

        Feature behaviorFeature = new Feature();
        behaviorFeature.setName("behavior_score");
        behaviorFeature.setValue("60");
        behaviorFeature.setWeight(0.1);

        List<Feature> features = Arrays.asList(fraudFeature, anomalyFeature, behaviorFeature);

        return riskScoringAlgorithm.calculateScoreWithFeatures("user_001", "order_001", features);
    }

    public RiskScoreResult createExampleHighFrequencyRiskScore() {
        System.out.println("Creating example high frequency risk score");

        Feature fraudFeature = new Feature();
        fraudFeature.setName("fraud_score");
        fraudFeature.setValue("50");
        fraudFeature.setWeight(0.3);

        Feature behaviorFeature = new Feature();
        behaviorFeature.setName("behavior_score");
        behaviorFeature.setValue("80");
        behaviorFeature.setWeight(0.1);

        Feature anomalyFeature = new Feature();
        anomalyFeature.setName("anomaly_score");
        anomalyFeature.setValue("75");
        anomalyFeature.setWeight(0.1);

        List<Feature> features = Arrays.asList(fraudFeature, behaviorFeature, anomalyFeature);

        return riskScoringAlgorithm.calculateScoreWithFeatures("user_002", "order_002", features);
    }

    public RiskScoreResult createExampleSuspiciousRegionRiskScore() {
        System.out.println("Creating example suspicious region risk score");

        Feature fraudFeature = new Feature();
        fraudFeature.setName("fraud_score");
        fraudFeature.setValue("60");
        fraudFeature.setWeight(0.3);

        Feature sanctionsFeature = new Feature();
        sanctionsFeature.setName("sanctions_score");
        sanctionsFeature.setValue("85");
        sanctionsFeature.setWeight(0.15);

        Feature correlationFeature = new Feature();
        correlationFeature.setName("correlation_score");
        correlationFeature.setValue("70");
        correlationFeature.setWeight(0.05);

        List<Feature> features = Arrays.asList(fraudFeature, sanctionsFeature, correlationFeature);

        return riskScoringAlgorithm.calculateScoreWithFeatures("user_003", "order_003", features);
    }

    public void demonstrateRiskScoring() {
        System.out.println("=== Demonstrating Risk Scoring Algorithms ===");

        RiskScoreResult result1 = createExampleLargeAmountRiskScore();
        System.out.println("Large Amount Risk Score: " + result1.getTotalScore());
        System.out.println("Risk Level: " + result1.getLevel());
        System.out.println("Reasons: " + result1.getReason());

        RiskScoreResult result2 = createExampleHighFrequencyRiskScore();
        System.out.println("High Frequency Risk Score: " + result2.getTotalScore());
        System.out.println("Risk Level: " + result2.getLevel());
        System.out.println("Reasons: " + result2.getReason());

        RiskScoreResult result3 = createExampleSuspiciousRegionRiskScore();
        System.out.println("Suspicious Region Risk Score: " + result3.getTotalScore());
        System.out.println("Risk Level: " + result3.getLevel());
        System.out.println("Reasons: " + result3.getReason());

        System.out.println("=== Risk Scoring Demo Complete ===");
    }
}
