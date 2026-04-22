package com.riskcontrol.decision.service;

import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.DecisionOutcome;

public interface DecisionPostProcessService {

    void handleDecision(DecisionCommand command, DecisionOutcome outcome);
}
