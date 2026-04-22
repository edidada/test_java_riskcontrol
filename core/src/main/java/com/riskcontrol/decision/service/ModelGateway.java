package com.riskcontrol.decision.service;

import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.FeatureSnapshot;
import com.riskcontrol.decision.model.ModelDecision;

import java.util.List;

public interface ModelGateway {

    List<ModelDecision> evaluate(DecisionCommand command, FeatureSnapshot featureSnapshot);
}
