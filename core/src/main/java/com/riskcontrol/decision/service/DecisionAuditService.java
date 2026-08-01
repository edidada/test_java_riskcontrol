package com.riskcontrol.decision.service;

import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.DecisionOutcome;

public interface DecisionAuditService {

    void recordDecisionCreated(DecisionCommand command, DecisionOutcome outcome);
}
