package com.riskcontrol.decision.service.impl;

import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.FeatureSnapshot;
import com.riskcontrol.decision.model.ModelDecision;
import com.riskcontrol.decision.service.ModelGateway;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Service
public class HeuristicModelGateway implements ModelGateway {

    @Override
    public List<ModelDecision> evaluate(DecisionCommand command, FeatureSnapshot featureSnapshot) {
        long start = System.currentTimeMillis();

        BigDecimal amount = command.getAmount() == null ? BigDecimal.ZERO : command.getAmount();
        boolean isNight = Boolean.TRUE.equals(featureSnapshot.getFeatures().get("isNight"));
        boolean hasDevice = Boolean.TRUE.equals(featureSnapshot.getFeatures().get("hasDevice"));
        boolean riskyIp = Boolean.TRUE.equals(featureSnapshot.getFeatures().get("riskyIp"));

        double probability = 0.12;
        probability += Math.min(amount.doubleValue() / 100000D, 0.45D);
        if (isNight) {
            probability += 0.15D;
        }
        if (!hasDevice) {
            probability += 0.10D;
        }
        if (riskyIp) {
            probability += 0.20D;
        }
        probability = Math.min(probability, 0.99D);

        ModelDecision modelDecision = new ModelDecision();
        modelDecision.setModelCode("INTERNAL_HEURISTIC");
        modelDecision.setModelVersion("1.0.0");
        modelDecision.setScore(probability * 100D);
        modelDecision.setProbability(probability);
        modelDecision.setDecisionSuggestion(probability >= 0.85D ? "REJECT" : probability >= 0.60D ? "REVIEW" : "PASS");
        modelDecision.getExplanation().put("amountWeight", Math.min(amount.doubleValue() / 100000D, 0.45D));
        modelDecision.getExplanation().put("nightBoost", isNight ? 0.15D : 0D);
        modelDecision.getExplanation().put("devicePenalty", !hasDevice ? 0.10D : 0D);
        modelDecision.getExplanation().put("ipPenalty", riskyIp ? 0.20D : 0D);
        modelDecision.setLatencyMs((int) (System.currentTimeMillis() - start));
        modelDecision.setStatus("SUCCESS");

        return Collections.singletonList(modelDecision);
    }
}
