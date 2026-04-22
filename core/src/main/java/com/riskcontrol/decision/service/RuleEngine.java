package com.riskcontrol.decision.service;

import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.FeatureSnapshot;
import com.riskcontrol.decision.model.RuleHit;

import java.util.List;

public interface RuleEngine {

    List<RuleHit> evaluate(DecisionCommand command, FeatureSnapshot featureSnapshot);
}
