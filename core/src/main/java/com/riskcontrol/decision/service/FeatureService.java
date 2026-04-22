package com.riskcontrol.decision.service;

import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.FeatureSnapshot;

public interface FeatureService {

    FeatureSnapshot buildSnapshot(DecisionCommand command);
}
