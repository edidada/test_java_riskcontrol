package com.riskcontrol.api.controller;

import com.riskcontrol.common.response.BaseResponse;
import com.riskcontrol.core.model.RiskContext;
import com.riskcontrol.core.model.DecisionResult;
import com.riskcontrol.core.service.RiskDecisionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/risk")
public class RiskController {

    @Autowired
    private RiskDecisionService riskDecisionService;

    @PostMapping("/decision")
    public BaseResponse<DecisionResult> makeDecision(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecision(context);
        return BaseResponse.success("决策成功", result);
    }

    @PostMapping("/decision/rules")
    public BaseResponse<DecisionResult> makeDecisionWithRules(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithRules(context);
        return BaseResponse.success("规则决策成功", result);
    }

    @PostMapping("/decision/model")
    public BaseResponse<DecisionResult> makeDecisionWithModel(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithModel(context);
        return BaseResponse.success("模型决策成功", result);
    }

    @PostMapping("/decision/hybrid")
    public BaseResponse<DecisionResult> makeDecisionWithHybrid(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithHybrid(context);
        return BaseResponse.success("混合决策成功", result);
    }

    @PostMapping("/decision/manual")
    public BaseResponse<DecisionResult> makeDecisionWithManualReview(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithManualReview(context);
        return BaseResponse.success("人工审核成功", result);
    }

    @PostMapping("/decision/semi-automatic")
    public BaseResponse<DecisionResult> makeDecisionWithSemiAutomatic(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithSemiAutomatic(context);
        return BaseResponse.success("半自动决策成功", result);
    }

    @PostMapping("/decision/machine-learning")
    public BaseResponse<DecisionResult> makeDecisionWithMachineLearning(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithMachineLearning(context);
        return BaseResponse.success("机器学习决策成功", result);
    }

    @PostMapping("/decision/statistical")
    public BaseResponse<DecisionResult> makeDecisionWithStatistical(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithStatistical(context);
        return BaseResponse.success("统计决策成功", result);
    }

    @PostMapping("/decision/behavior")
    public BaseResponse<DecisionResult> makeDecisionWithBehavior(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithBehavior(context);
        return BaseResponse.success("行为决策成功", result);
    }

    @PostMapping("/decision/anomaly-detection")
    public BaseResponse<DecisionResult> makeDecisionWithAnomalyDetection(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithAnomalyDetection(context);
        return BaseResponse.success("异常检测决策成功", result);
    }

    @PostMapping("/decision/correlation")
    public BaseResponse<DecisionResult> makeDecisionWithCorrelation(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithCorrelation(context);
        return BaseResponse.success("关联决策成功", result);
    }

    @PostMapping("/decision/geolocation")
    public BaseResponse<DecisionResult> makeDecisionWithGeolocation(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithGeolocation(context);
        return BaseResponse.success("地理位置决策成功", result);
    }

    @PostMapping("/decision/frequency")
    public BaseResponse<DecisionResult> makeDecisionWithFrequency(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithFrequency(context);
        return BaseResponse.success("频率决策成功", result);
    }

    @PostMapping("/decision/threshold")
    public BaseResponse<DecisionResult> makeDecisionWithThreshold(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithThreshold(context);
        return BaseResponse.success("阈值决策成功", result);
    }

    @PostMapping("/decision/blacklist")
    public BaseResponse<DecisionResult> makeDecisionWithBlacklist(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithBlacklist(context);
        return BaseResponse.success("黑名单决策成功", result);
    }

    @PostMapping("/decision/whitelist")
    public BaseResponse<DecisionResult> makeDecisionWithWhitelist(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithWhitelist(context);
        return BaseResponse.success("白名单决策成功", result);
    }

    @PostMapping("/decision/score")
    public BaseResponse<DecisionResult> makeDecisionWithScore(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithScore(context);
        return BaseResponse.success("评分决策成功", result);
    }

    @PostMapping("/decision/rule-engine")
    public BaseResponse<DecisionResult> makeDecisionWithRuleEngine(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithRuleEngine(context);
        return BaseResponse.success("规则引擎决策成功", result);
    }

    @PostMapping("/decision/model-engine")
    public BaseResponse<DecisionResult> makeDecisionWithModelEngine(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithModelEngine(context);
        return BaseResponse.success("模型引擎决策成功", result);
    }

    @PostMapping("/decision/feature-engine")
    public BaseResponse<DecisionResult> makeDecisionWithFeatureEngine(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithFeatureEngine(context);
        return BaseResponse.success("特征引擎决策成功", result);
    }

    @PostMapping("/decision/decision-engine")
    public BaseResponse<DecisionResult> makeDecisionWithDecisionEngine(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithDecisionEngine(context);
        return BaseResponse.success("决策引擎决策成功", result);
    }

    @PostMapping("/decision/monitor-engine")
    public BaseResponse<DecisionResult> makeDecisionWithMonitorEngine(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithMonitorEngine(context);
        return BaseResponse.success("监控引擎决策成功", result);
    }

    @PostMapping("/decision/alert-engine")
    public BaseResponse<DecisionResult> makeDecisionWithAlertEngine(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithAlertEngine(context);
        return BaseResponse.success("告警引擎决策成功", result);
    }

    @PostMapping("/decision/audit-engine")
    public BaseResponse<DecisionResult> makeDecisionWithAuditEngine(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithAuditEngine(context);
        return BaseResponse.success("审计引擎决策成功", result);
    }

    @PostMapping("/decision/report-engine")
    public BaseResponse<DecisionResult> makeDecisionWithReportEngine(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithReportEngine(context);
        return BaseResponse.success("报表引擎决策成功", result);
    }

    @PostMapping("/decision/config-engine")
    public BaseResponse<DecisionResult> makeDecisionWithConfigEngine(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithConfigEngine(context);
        return BaseResponse.success("配置引擎决策成功", result);
    }

    @PostMapping("/decision/metric-engine")
    public BaseResponse<DecisionResult> makeDecisionWithMetricEngine(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithMetricEngine(context);
        return BaseResponse.success("指标引擎决策成功", result);
    }

    @PostMapping("/decision/decision-engine-v2")
    public BaseResponse<DecisionResult> makeDecisionWithDecisionEngineV2(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithDecisionEngineV2(context);
        return BaseResponse.success("决策引擎V2成功", result);
    }

    @PostMapping("/decision/trace-engine")
    public BaseResponse<DecisionResult> makeDecisionWithTraceEngine(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithTraceEngine(context);
        return BaseResponse.success("追踪引擎决策成功", result);
    }

    @PostMapping("/decision/context-engine")
    public BaseResponse<DecisionResult> makeDecisionWithContextEngine(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithContextEngine(context);
        return BaseResponse.success("上下文引擎决策成功", result);
    }

    @PostMapping("/decision/event-engine")
    public BaseResponse<DecisionResult> makeDecisionWithEventEngine(@RequestBody RiskContext context) {
        DecisionResult result = riskDecisionService.makeDecisionWithEventEngine(context);
        return BaseResponse.success("事件引擎决策成功", result);
    }
}
