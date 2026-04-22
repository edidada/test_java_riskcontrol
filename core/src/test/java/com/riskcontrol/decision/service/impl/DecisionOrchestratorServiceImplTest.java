package com.riskcontrol.decision.service.impl;

import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.DecisionOutcome;
import com.riskcontrol.decision.model.FeatureSnapshot;
import com.riskcontrol.decision.model.ModelDecision;
import com.riskcontrol.decision.model.RuleHit;
import com.riskcontrol.decision.repository.DecisionRepository;
import com.riskcontrol.decision.service.DecisionOrchestratorService;
import com.riskcontrol.decision.service.FeatureService;
import com.riskcontrol.decision.service.ModelGateway;
import com.riskcontrol.decision.service.RuleEngine;
import org.junit.Assert;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DecisionOrchestratorServiceImplTest {

    @Test
    public void should_block_for_large_blacklist_transaction() {
        DecisionOrchestratorService service = new DecisionOrchestratorServiceImpl(
                new InMemoryDecisionRepository(),
                new HeuristicFeatureService(),
                new StaticRuleEngine(),
                new HeuristicModelGateway()
        );

        DecisionCommand command = buildCommand();
        command.setAmount(new BigDecimal("150000"));
        command.getExt().put("blacklistHit", true);

        DecisionOutcome outcome = service.evaluate(command);

        Assert.assertEquals("BLOCK", outcome.getDecision());
        Assert.assertTrue(outcome.getActions().contains("FREEZE_ACCOUNT"));
        Assert.assertTrue(outcome.getHitRules().size() >= 2);
    }

    @Test
    public void should_return_same_result_for_same_partner_request() {
        DecisionOrchestratorService service = new DecisionOrchestratorServiceImpl(
                new InMemoryDecisionRepository(),
                new HeuristicFeatureService(),
                new StaticRuleEngine(),
                new HeuristicModelGateway()
        );

        DecisionCommand first = buildCommand();
        DecisionCommand second = buildCommand();

        DecisionOutcome firstOutcome = service.evaluate(first);
        DecisionOutcome secondOutcome = service.evaluate(second);

        Assert.assertEquals(firstOutcome.getRequestId(), secondOutcome.getRequestId());
        Assert.assertEquals(firstOutcome.getDecisionId(), secondOutcome.getDecisionId());
    }

    private DecisionCommand buildCommand() {
        DecisionCommand command = new DecisionCommand();
        command.setTenantId("tenant-a");
        command.setPartnerCode("partner-a");
        command.setPartnerRequestId("req-001");
        command.setSceneCode("PAYMENT_PRE");
        command.setSubjectType("USER");
        command.setSubjectId("user-001");
        command.setAmount(new BigDecimal("8888"));
        command.setCurrency("CNY");
        command.setIp("203.0.113.10");
        command.setDeviceId("device-001");
        command.setOccurTime(OffsetDateTime.parse("2026-04-23T23:30:00+08:00"));
        command.setExt(new HashMap<String, Object>());
        return command;
    }

    private static class InMemoryDecisionRepository implements DecisionRepository {

        private final Map<String, DecisionOutcome> byRequestId = new HashMap<String, DecisionOutcome>();
        private final Map<String, String> byPartnerKey = new HashMap<String, String>();

        @Override
        public Optional<DecisionOutcome> findByPartnerRequest(String tenantId, String partnerCode, String sceneCode, String partnerRequestId) {
            String requestId = byPartnerKey.get(key(tenantId, partnerCode, sceneCode, partnerRequestId));
            if (requestId == null) {
                return Optional.empty();
            }
            return Optional.ofNullable(byRequestId.get(requestId));
        }

        @Override
        public Optional<DecisionOutcome> findByRequestId(String requestId) {
            return Optional.ofNullable(byRequestId.get(requestId));
        }

        @Override
        public void save(DecisionCommand command, FeatureSnapshot featureSnapshot, List<RuleHit> ruleHits, List<ModelDecision> modelResults, DecisionOutcome outcome) {
            byRequestId.put(outcome.getRequestId(), outcome);
            byPartnerKey.put(key(command.getTenantId(), command.getPartnerCode(), command.getSceneCode(), command.getPartnerRequestId()), outcome.getRequestId());
        }

        private String key(String tenantId, String partnerCode, String sceneCode, String partnerRequestId) {
            return tenantId + "|" + partnerCode + "|" + sceneCode + "|" + partnerRequestId;
        }
    }
}
