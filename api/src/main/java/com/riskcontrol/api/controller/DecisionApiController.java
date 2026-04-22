package com.riskcontrol.api.controller;

import com.riskcontrol.api.dto.DecisionEvaluateRequest;
import com.riskcontrol.api.dto.DecisionEvaluateResponse;
import com.riskcontrol.api.dto.DecisionLocationRequest;
import com.riskcontrol.api.dto.ModelResultResponse;
import com.riskcontrol.api.dto.RuleHitResponse;
import com.riskcontrol.common.response.BaseResponse;
import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.DecisionLocation;
import com.riskcontrol.decision.model.DecisionOutcome;
import com.riskcontrol.decision.model.ModelDecision;
import com.riskcontrol.decision.model.RuleHit;
import com.riskcontrol.decision.service.DecisionOrchestratorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/decisions")
public class DecisionApiController {

    private final DecisionOrchestratorService decisionOrchestratorService;

    public DecisionApiController(DecisionOrchestratorService decisionOrchestratorService) {
        this.decisionOrchestratorService = decisionOrchestratorService;
    }

    @PostMapping("/evaluate")
    public BaseResponse<DecisionEvaluateResponse> evaluate(
            @RequestHeader(value = "X-Request-Id", required = false) String requestId,
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody DecisionEvaluateRequest request) {
        DecisionCommand command = toCommand(request, requestId, idempotencyKey);
        DecisionOutcome outcome = decisionOrchestratorService.evaluate(command);
        BaseResponse<DecisionEvaluateResponse> response = BaseResponse.success("决策成功", toResponse(outcome));
        response.setRequestId(outcome.getRequestId());
        return response;
    }

    @GetMapping("/{requestId}")
    public BaseResponse<DecisionEvaluateResponse> query(@PathVariable String requestId) {
        Optional<DecisionOutcome> outcome = decisionOrchestratorService.getByRequestId(requestId);
        if (!outcome.isPresent()) {
            BaseResponse<DecisionEvaluateResponse> response = BaseResponse.fail(404, "decision not found");
            response.setRequestId(requestId);
            return response;
        }

        BaseResponse<DecisionEvaluateResponse> response = BaseResponse.success("查询成功", toResponse(outcome.get()));
        response.setRequestId(requestId);
        return response;
    }

    private DecisionCommand toCommand(DecisionEvaluateRequest request, String requestId, String idempotencyKey) {
        DecisionCommand command = new DecisionCommand();
        command.setRequestId(requestId);
        command.setIdempotencyKey(idempotencyKey);
        command.setTenantId(request.getTenantId());
        command.setPartnerCode(request.getPartnerCode());
        command.setPartnerRequestId(request.getPartnerRequestId());
        command.setSceneCode(request.getSceneCode());
        command.setProductCode(request.getProductCode());
        command.setEventType(request.getEventType());
        command.setSubjectType(request.getSubjectType());
        command.setSubjectId(request.getSubjectId());
        command.setAccountId(request.getAccountId());
        command.setOrderId(request.getOrderId());
        command.setTransactionId(request.getTransactionId());
        command.setAmount(request.getAmount());
        command.setCurrency(request.getCurrency());
        command.setIp(request.getIp());
        command.setDeviceId(request.getDeviceId());
        command.setLocation(toLocation(request.getLocation()));
        if (request.getOccurTime() != null && !request.getOccurTime().trim().isEmpty()) {
            command.setOccurTime(OffsetDateTime.parse(request.getOccurTime()));
        }
        command.setExt(request.getExt());
        return command;
    }

    private DecisionLocation toLocation(DecisionLocationRequest request) {
        if (request == null) {
            return null;
        }
        DecisionLocation location = new DecisionLocation();
        location.setCountry(request.getCountry());
        location.setProvince(request.getProvince());
        location.setCity(request.getCity());
        location.setLatitude(request.getLatitude());
        location.setLongitude(request.getLongitude());
        return location;
    }

    private DecisionEvaluateResponse toResponse(DecisionOutcome outcome) {
        DecisionEvaluateResponse response = new DecisionEvaluateResponse();
        response.setRequestId(outcome.getRequestId());
        response.setTraceId(outcome.getTraceId());
        response.setDecisionId(outcome.getDecisionId());
        response.setDecision(outcome.getDecision());
        response.setRiskLevel(outcome.getRiskLevel().name());
        response.setTotalScore(outcome.getTotalScore());
        response.setActions(outcome.getActions());
        response.setPolicyVersion(outcome.getPolicyVersion());
        response.setReasonSummary(outcome.getReasonSummary());
        response.setCostMs(outcome.getCostMs());

        for (RuleHit ruleHit : outcome.getHitRules()) {
            RuleHitResponse item = new RuleHitResponse();
            item.setRuleCode(ruleHit.getRuleCode());
            item.setRuleName(ruleHit.getRuleName());
            item.setScore(ruleHit.getScore());
            item.setActionCode(ruleHit.getActionCode());
            response.getHitRules().add(item);
        }

        for (ModelDecision modelDecision : outcome.getModelResults()) {
            ModelResultResponse item = new ModelResultResponse();
            item.setModelCode(modelDecision.getModelCode());
            item.setModelVersion(modelDecision.getModelVersion());
            item.setScore(modelDecision.getScore());
            item.setProbability(modelDecision.getProbability());
            item.setDecisionSuggestion(modelDecision.getDecisionSuggestion());
            response.getModelResults().add(item);
        }

        return response;
    }
}
