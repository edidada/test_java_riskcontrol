package com.riskcontrol.decision.repository;

import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.DecisionOutcome;
import com.riskcontrol.decision.model.FeatureSnapshot;
import com.riskcontrol.decision.model.ModelDecision;
import com.riskcontrol.decision.model.RuleHit;

import java.util.List;
import java.util.Optional;

public interface DecisionRepository {

    Optional<DecisionOutcome> findByPartnerRequest(String tenantId, String partnerCode, String sceneCode, String partnerRequestId);

    Optional<DecisionOutcome> findByRequestId(String requestId);

    void save(DecisionCommand command,
              FeatureSnapshot featureSnapshot,
              List<RuleHit> ruleHits,
              List<ModelDecision> modelResults,
              DecisionOutcome outcome);
}
