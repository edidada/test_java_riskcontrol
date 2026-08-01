package com.riskcontrol.decision.service;

import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.RiskListMatch;

import java.util.List;

public interface RiskListService {

    List<RiskListMatch> findActiveBlacklistMatches(DecisionCommand command);
}
