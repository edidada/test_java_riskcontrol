package com.riskcontrol.decision.service.impl;

import com.riskcontrol.common.enums.RiskLevel;
import com.riskcontrol.common.util.IdUtils;
import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.DecisionOutcome;
import com.riskcontrol.decision.model.FeatureSnapshot;
import com.riskcontrol.decision.model.ModelDecision;
import com.riskcontrol.decision.model.RuleHit;
import com.riskcontrol.decision.repository.DecisionRepository;
import com.riskcontrol.decision.service.DecisionOrchestratorService;
import com.riskcontrol.decision.service.DecisionAuditService;
import com.riskcontrol.decision.service.DecisionPostProcessService;
import com.riskcontrol.decision.service.FeatureService;
import com.riskcontrol.decision.service.ModelGateway;
import com.riskcontrol.decision.service.RuleEngine;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class DecisionOrchestratorServiceImpl implements DecisionOrchestratorService {

    private final DecisionRepository decisionRepository;
    private final FeatureService featureService;
    private final RuleEngine ruleEngine;
    private final ModelGateway modelGateway;
    private final DecisionPostProcessService decisionPostProcessService;
    private final DecisionAuditService decisionAuditService;

    // Note 4: Redisson distributed lock. Optional so unit tests / offline runs work without Redis.
    @Autowired(required = false)
    private RedissonClient redissonClient;

    public DecisionOrchestratorServiceImpl(DecisionRepository decisionRepository,
                                           FeatureService featureService,
                                           RuleEngine ruleEngine,
                                           ModelGateway modelGateway) {
        this(decisionRepository, featureService, ruleEngine, modelGateway, new DecisionPostProcessService() {
            @Override
            public void handleDecision(DecisionCommand command, DecisionOutcome outcome) {
            }
        }, new DecisionAuditService() {
            @Override
            public void recordDecisionCreated(DecisionCommand command, DecisionOutcome outcome) {
            }
        });
    }

    @Autowired
    public DecisionOrchestratorServiceImpl(DecisionRepository decisionRepository,
                                           FeatureService featureService,
                                           RuleEngine ruleEngine,
                                           ModelGateway modelGateway,
                                           DecisionPostProcessService decisionPostProcessService,
                                           DecisionAuditService decisionAuditService) {
        this.decisionRepository = decisionRepository;
        this.featureService = featureService;
        this.ruleEngine = ruleEngine;
        this.modelGateway = modelGateway;
        this.decisionPostProcessService = decisionPostProcessService;
        this.decisionAuditService = decisionAuditService;
    }

    @Override
    @Transactional
    public DecisionOutcome evaluate(DecisionCommand command) {
        validate(command);

        // Note 4: serialize concurrent evaluations that share the same partner request id
        // so a duplicate request cannot pass the idempotency check and double-save.
        String lockKey = "rc:eval:"
                + command.getTenantId() + ":"
                + command.getPartnerCode() + ":"
                + command.getSceneCode() + ":"
                + command.getPartnerRequestId();

        RLock lock = redissonClient == null ? null : redissonClient.getLock(lockKey);
        boolean locked = false;
        if (lock != null) {
            try {
                locked = lock.tryLock(3, 30, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                locked = false;
            }
        }
        try {
            Optional<DecisionOutcome> existing = decisionRepository.findByPartnerRequest(
                    command.getTenantId(),
                    command.getPartnerCode(),
                    command.getSceneCode(),
                    command.getPartnerRequestId()
            );
            if (existing.isPresent()) {
                return existing.get();
            }

            long start = System.currentTimeMillis();
            FeatureSnapshot featureSnapshot = featureService.buildSnapshot(command);
            List<RuleHit> ruleHits = ruleEngine.evaluate(command, featureSnapshot);
            List<ModelDecision> modelResults = modelGateway.evaluate(command, featureSnapshot);
            DecisionOutcome outcome = decide(command, ruleHits, modelResults);
            outcome.setCostMs((int) (System.currentTimeMillis() - start));

            decisionRepository.save(command, featureSnapshot, ruleHits, modelResults, outcome);
            decisionAuditService.recordDecisionCreated(command, outcome);
            decisionPostProcessService.handleDecision(command, outcome);
            return outcome;
        } finally {
            if (locked && lock != null) {
                try {
                    lock.unlock();
                } catch (IllegalStateException ignore) {
                    // lock already released
                }
            }
        }
    }

    @Override
    public Optional<DecisionOutcome> getByRequestId(String requestId) {
        return decisionRepository.findByRequestId(requestId);
    }

    private void validate(DecisionCommand command) {
        if (isBlank(command.getTenantId()) ||
                isBlank(command.getPartnerCode()) ||
                isBlank(command.getPartnerRequestId()) ||
                isBlank(command.getSceneCode()) ||
                isBlank(command.getSubjectId())) {
            throw new IllegalArgumentException("tenantId, partnerCode, partnerRequestId, sceneCode, subjectId are required");
        }

        if (command.getAmount() == null || command.getAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("amount must be greater than or equal to zero");
        }

        if (isBlank(command.getRequestId())) {
            command.setRequestId(IdUtils.generateId("RC"));
        }
        if (isBlank(command.getTraceId())) {
            command.setTraceId(IdUtils.generateTraceId());
        }
        if (command.getOccurTime() == null) {
            command.setOccurTime(OffsetDateTime.now());
        }
    }

    private DecisionOutcome decide(DecisionCommand command, List<RuleHit> ruleHits, List<ModelDecision> modelResults) {
        DecisionOutcome outcome = new DecisionOutcome();
        outcome.setRequestId(command.getRequestId());
        outcome.setTraceId(command.getTraceId());
        outcome.setDecisionId(IdUtils.generateId("DEC"));
        outcome.setTenantId(command.getTenantId());
        outcome.setSceneCode(command.getSceneCode());
        outcome.setPolicyVersion(command.getSceneCode() + "-20260423-01");
        outcome.setHitRules(ruleHits);
        outcome.setModelResults(modelResults);

        double ruleScore = 0D;
        boolean blockRuleHit = false;
        for (RuleHit ruleHit : ruleHits) {
            ruleScore += ruleHit.getScore();
            if ("BLOCK".equals(ruleHit.getActionCode())) {
                blockRuleHit = true;
            }
        }

        double modelProbability = modelResults.isEmpty() ? 0D : modelResults.get(0).getProbability();
        double totalScore = Math.min(100D, ruleScore + modelProbability * 40D);
        outcome.setTotalScore(totalScore);

        List<String> actions = new ArrayList<String>();
        if (blockRuleHit) {
            outcome.setDecision("BLOCK");
            outcome.setRiskLevel(totalScore >= 85D ? RiskLevel.CRITICAL : RiskLevel.HIGH);
            actions.add("CREATE_ALERT");
            actions.add("CREATE_CASE");
            actions.add("FREEZE_ACCOUNT");
            outcome.setReasonSummary("Blocking rules triggered");
        } else if (ruleScore >= 40D || modelProbability >= 0.70D) {
            outcome.setDecision("REVIEW");
            outcome.setRiskLevel(totalScore >= 70D ? RiskLevel.HIGH : RiskLevel.MEDIUM);
            actions.add("CREATE_ALERT");
            actions.add("CREATE_CASE");
            actions.add("REQUIRE_OTP");
            outcome.setReasonSummary("Manual review required by risk strategy");
        } else {
            outcome.setDecision("PASS");
            outcome.setRiskLevel(totalScore >= 20D ? RiskLevel.LOW : RiskLevel.MINIMAL);
            actions.add("ALLOW");
            outcome.setReasonSummary("No blocking signals found");
        }

        outcome.setActions(actions);
        return outcome;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
