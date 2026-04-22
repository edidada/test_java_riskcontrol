package com.riskcontrol.decision.service;

import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.DecisionOutcome;

import java.util.Optional;

public interface DecisionOrchestratorService {

    DecisionOutcome evaluate(DecisionCommand command);

    Optional<DecisionOutcome> getByRequestId(String requestId);
}
