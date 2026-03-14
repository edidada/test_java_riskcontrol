package com.riskcontrol.core.service;

import com.riskcontrol.core.model.RiskContext;
import com.riskcontrol.core.model.DecisionResult;

public interface RiskDecisionService {

    DecisionResult makeDecision(RiskContext context);

    DecisionResult makeDecisionWithRules(RiskContext context);

    DecisionResult makeDecisionWithModel(RiskContext context);

    DecisionResult makeDecisionWithHybrid(RiskContext context);

    DecisionResult makeDecisionWithManualReview(RiskContext context);

    DecisionResult makeDecisionWithSemiAutomatic(RiskContext context);

    DecisionResult makeDecisionWithMachineLearning(RiskContext context);

    DecisionResult makeDecisionWithStatistical(RiskContext context);

    DecisionResult makeDecisionWithBehavior(RiskContext context);

    DecisionResult makeDecisionWithAnomalyDetection(RiskContext context);

    DecisionResult makeDecisionWithCorrelation(RiskContext context);

    DecisionResult makeDecisionWithGeolocation(RiskContext context);

    DecisionResult makeDecisionWithFrequency(RiskContext context);

    DecisionResult makeDecisionWithThreshold(RiskContext context);

    DecisionResult makeDecisionWithBlacklist(RiskContext context);

    DecisionResult makeDecisionWithWhitelist(RiskContext context);

    DecisionResult makeDecisionWithScore(RiskContext context);

    DecisionResult makeDecisionWithRuleEngine(RiskContext context);

    DecisionResult makeDecisionWithModelEngine(RiskContext context);

    DecisionResult makeDecisionWithFeatureEngine(RiskContext context);

    DecisionResult makeDecisionWithDecisionEngine(RiskContext context);

    DecisionResult makeDecisionWithMonitorEngine(RiskContext context);

    DecisionResult makeDecisionWithAlertEngine(RiskContext context);

    DecisionResult makeDecisionWithAuditEngine(RiskContext context);

    DecisionResult makeDecisionWithReportEngine(RiskContext context);

    DecisionResult makeDecisionWithConfigEngine(RiskContext context);

    DecisionResult makeDecisionWithMetricEngine(RiskContext context);

    DecisionResult makeDecisionWithDecisionEngineV2(RiskContext context);

    DecisionResult makeDecisionWithTraceEngine(RiskContext context);

    DecisionResult makeDecisionWithContextEngine(RiskContext context);

    DecisionResult makeDecisionWithEventEngine(RiskContext context);

    DecisionResult makeDecisionWithRuleEngineEngine(RiskContext context);

    DecisionResult makeDecisionWithScoreEngineEngine(RiskContext context);

    DecisionResult makeDecisionWithModelEngineEngine(RiskContext context);

    DecisionResult makeDecisionWithFeatureEngineEngine(RiskContext context);

    DecisionResult makeDecisionWithDecisionEngineEngine(RiskContext context);

    DecisionResult makeDecisionWithMonitorEngineEngine(RiskContext context);

    DecisionResult makeDecisionWithAlertEngineEngine(RiskContext context);

    DecisionResult makeDecisionWithAuditEngineEngine(RiskContext context);

    DecisionResult makeDecisionWithReportEngineEngine(RiskContext context);

    DecisionResult makeDecisionWithConfigEngineEngine(RiskContext context);

    DecisionResult makeDecisionWithMetricEngineEngine(RiskContext context);

    DecisionResult makeDecisionWithDecisionEngineV2Engine(RiskContext context);

    DecisionResult makeDecisionWithTraceEngineEngine(RiskContext context);

    DecisionResult makeDecisionWithContextEngineEngine(RiskContext context);

    DecisionResult makeDecisionWithEventEngineEngine(RiskContext context);
}
