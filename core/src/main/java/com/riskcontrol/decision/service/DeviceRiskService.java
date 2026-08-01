package com.riskcontrol.decision.service;

import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.DeviceRiskAssessment;

public interface DeviceRiskService {

    DeviceRiskAssessment assess(DecisionCommand command);
}
