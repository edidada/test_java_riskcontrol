package com.riskcontrol.core.service;

import com.riskcontrol.core.model.RiskContext;
import com.riskcontrol.core.model.RiskScore;

public interface RiskScoreService {

    RiskScore calculateRiskScore(RiskContext context);

    RiskScore calculateRiskScoreWithRules(RiskContext context);

    RiskScore calculateRiskScoreWithModel(RiskContext context);

    RiskScore calculateRiskScoreWithHybrid(RiskContext context);

    RiskScore calculateRiskScoreWithBehavior(RiskContext context);

    RiskScore calculateRiskScoreWithAnomalyDetection(RiskContext context);

    RiskScore calculateRiskScoreWithCorrelation(RiskContext context);

    RiskScore calculateRiskScoreWithGeolocation(RiskContext context);

    RiskScore calculateRiskScoreWithFrequency(RiskContext context);

    RiskScore calculateRiskScoreWithThreshold(RiskContext context);

    RiskScore calculateRiskScoreWithBlacklist(RiskContext context);

    RiskScore calculateRiskScoreWithWhitelist(RiskContext context);

    RiskScore calculateRiskScoreWithDevice(RiskContext context);

    RiskScore calculateRiskScoreWithTransaction(RiskContext context);

    RiskScore calculateRiskScoreWithNetwork(RiskContext context);

    RiskScore calculateRiskScoreWithPattern(RiskContext context);

    RiskScore calculateRiskScoreWithVelocity(RiskContext context);

    RiskScore calculateRiskScoreWithVolume(RiskContext context);

    RiskScore calculateRiskScoreWithFrequency2(RiskContext context);

    RiskScore calculateRiskScoreWithRecency(RiskContext context);

    RiskScore calculateRiskScoreWithConsistency(RiskContext context);

    RiskScore calculateRiskScoreWithCompleteness(RiskContext context);

    RiskScore calculateRiskScoreWithAccuracy(RiskContext context);

    RiskScore calculateRiskScoreWithValidity(RiskContext context);

    RiskScore calculateRiskScoreWithAuthenticity(RiskContext context);

    RiskScore calculateRiskScoreWithIntegrity(RiskContext context);

    RiskScore calculateRiskScoreWithReliability(RiskContext context);

    RiskScore calculateRiskScoreWithStability(RiskContext context);

    RiskScore calculateRiskScoreWithVolatility(RiskContext context);

    RiskScore calculateRiskScoreWithTrend(RiskContext context);

    RiskScore calculateRiskScoreWithSeasonality(RiskContext context);

    RiskScore calculateRiskScoreWithCyclicality(RiskContext context);

    RiskScore calculateRiskScoreWithRandomness(RiskContext context);

    RiskScore calculateRiskScoreWithPredictability(RiskContext context);

    RiskScore calculateRiskScoreWithExplainability(RiskContext context);

    RiskScore calculateRiskScoreWithInterpretability(RiskContext context);

    RiskScore calculateRiskScoreWithTransparency(RiskContext context);

    RiskScore calculateRiskScoreWithFairness(RiskContext context);

    RiskScore calculateRiskScoreWithBias(RiskContext context);

    RiskScore calculateRiskScoreWithDiscrimination(RiskContext context);

    RiskScore calculateRiskScoreWithEquity(RiskContext context);

    RiskScore calculateRiskScoreWithJustice(RiskContext context);

    RiskScore calculateRiskScoreWithEthics(RiskContext context);

    RiskScore calculateRiskScoreWithCompliance(RiskContext context);

    RiskScore calculateRiskScoreWithRegulatory(RiskContext context);

    RiskScore calculateRiskScoreWithLegal(RiskContext context);

    RiskScore calculateRiskScoreWithPolicy(RiskContext context);

    RiskScore calculateRiskScoreWithProcedure(RiskContext context);

    RiskScore calculateRiskScoreWithProcess(RiskContext context);

    RiskScore calculateRiskScoreWithWorkflow(RiskContext context);

    RiskScore calculateRiskScoreWithOperation(RiskContext context);

    RiskScore calculateRiskScoreWithMaintenance(RiskContext context);

    RiskScore calculateRiskScoreWithSupport(RiskContext context);

    RiskScore calculateRiskScoreWithService(RiskContext context);

    RiskScore calculateRiskScoreWithQuality(RiskContext context);

    RiskScore calculateRiskScoreWithPerformance(RiskContext context);

    RiskScore calculateRiskScoreWithEfficiency(RiskContext context);

    RiskScore calculateRiskScoreWithEffectiveness(RiskContext context);

    RiskScore calculateRiskScoreWithUtility(RiskContext context);

    RiskScore calculateRiskScoreWithUsability(RiskContext context);

    RiskScore calculateRiskScoreWithAccessibility(RiskContext context);

    RiskScore calculateRiskScoreWithCompatibility(RiskContext context);

    RiskScore calculateRiskScoreWithInteroperability(RiskContext context);

    RiskScore calculateRiskScoreWithPortability(RiskContext context);

    RiskScore calculateRiskScoreWithReplaceability(RiskContext context);

    RiskScore calculateRiskScoreWithInstallability(RiskContext context);

    RiskScore calculateRiskScoreWithUninstallability(RiskContext context);

    RiskScore calculateRiskScoreWithUpgradeability(RiskContext context);

    RiskScore calculateRiskScoreWithMaintainability(RiskContext context);

    RiskScore calculateRiskScoreWithTestability(RiskContext context);

    RiskScore calculateRiskScoreWithDebuggability(RiskContext context);

    RiskScore calculateRiskScoreWithDiagnosability(RiskContext context);

    RiskScore calculateRiskScoreWithRecoverability(RiskContext context);

    RiskScore calculateRiskScoreWithResiliency(RiskContext context);

    RiskScore calculateRiskScoreWithRobustness(RiskContext context);

    RiskScore calculateRiskScoreWithFaultTolerance(RiskContext context);

    RiskScore calculateRiskScoreWithErrorHandling(RiskContext context);

    RiskScore calculateRiskScoreWithExceptionHandling(RiskContext context);

    RiskScore calculateRiskScoreWithLogging(RiskContext context);

    RiskScore calculateRiskScoreWithMonitoring(RiskContext context);

    RiskScore calculateRiskScoreWithAlerting(RiskContext context);

    RiskScore calculateRiskScoreWithReporting(RiskContext context);

    RiskScore calculateRiskScoreWithAnalytics(RiskContext context);

    RiskScore calculateRiskScoreWithReporting2(RiskContext context);

    RiskScore calculateRiskScoreWithAnalytics2(RiskContext context);

    RiskScore calculateRiskScoreWithReporting3(RiskContext context);

    RiskScore calculateRiskScoreWithAnalytics3(RiskContext context);

    RiskScore calculateRiskScoreWithReporting4(RiskContext context);

    RiskScore calculateRiskScoreWithAnalytics4(RiskContext context);

    RiskScore calculateRiskScoreWithReporting5(RiskContext context);

    RiskScore calculateRiskScoreWithAnalytics5(RiskContext context);

    RiskScore calculateRiskScoreWithReporting6(RiskContext context);

    RiskScore calculateRiskScoreWithAnalytics6(RiskContext context);

    RiskScore calculateRiskScoreWithReporting7(RiskContext context);

    RiskScore calculateRiskScoreWithAnalytics7(RiskContext context);

    RiskScore calculateRiskScoreWithReporting8(RiskContext context);

    RiskScore calculateRiskScoreWithAnalytics8(RiskContext context);

    RiskScore calculateRiskScoreWithReporting9(RiskContext context);

    RiskScore calculateRiskScoreWithAnalytics9(RiskContext context);

    RiskScore calculateRiskScoreWithReporting10(RiskContext context);

    RiskScore calculateRiskScoreWithAnalytics10(RiskContext context);
}
