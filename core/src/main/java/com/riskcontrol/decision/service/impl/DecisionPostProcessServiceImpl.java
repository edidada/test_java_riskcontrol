package com.riskcontrol.decision.service.impl;

import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.DecisionOutcome;
import com.riskcontrol.decision.service.DecisionPostProcessService;
import com.riskcontrol.ops.service.RiskOpsService;
import org.springframework.stereotype.Service;

@Service
public class DecisionPostProcessServiceImpl implements DecisionPostProcessService {

    private final RiskOpsService riskOpsService;

    public DecisionPostProcessServiceImpl(RiskOpsService riskOpsService) {
        this.riskOpsService = riskOpsService;
    }

    @Override
    public void handleDecision(DecisionCommand command, DecisionOutcome outcome) {
        riskOpsService.createPostDecisionArtifacts(command, outcome);
    }
}
