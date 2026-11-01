package com.riskcontrol.application.mq;

import com.riskcontrol.common.enums.RiskLevel;
import com.riskcontrol.decision.model.DecisionCreatedEvent;
import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.DecisionOutcome;
import com.riskcontrol.ops.service.RiskOpsService;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

/**
 * Note 3: consumes decision-created events and materialises the asynchronous
 * post-decision artifacts (alerts / cases). The handler is idempotent: the
 * underlying repository guards against duplicate alerts/cases per request id,
 * so at-least-once delivery from RocketMQ is safe.
 */
@Component
@RocketMQMessageListener(topic = "riskcontrol-decision-event", consumerGroup = "riskcontrol-consumer-group")
public class DecisionEventConsumer implements RocketMQListener<DecisionCreatedEvent> {

    private static final Logger log = LoggerFactory.getLogger(DecisionEventConsumer.class);

    @Autowired
    private RiskOpsService riskOpsService;

    @Override
    public void onMessage(DecisionCreatedEvent event) {
        log.info("received decision event requestId={} decision={}", event.getRequestId(), event.getDecision());
        try {
            DecisionCommand command = new DecisionCommand();
            command.setTenantId(event.getTenantId());
            command.setSceneCode(event.getSceneCode());
            command.setSubjectId(event.getSubjectId());
            if (event.getOccurTime() != null && !event.getOccurTime().isEmpty()) {
                command.setOccurTime(OffsetDateTime.parse(event.getOccurTime()));
            }

            DecisionOutcome outcome = new DecisionOutcome();
            outcome.setRequestId(event.getRequestId());
            outcome.setDecisionId(event.getDecisionId());
            outcome.setTenantId(event.getTenantId());
            outcome.setSceneCode(event.getSceneCode());
            outcome.setDecision(event.getDecision());
            if (event.getRiskLevel() != null) {
                outcome.setRiskLevel(RiskLevel.valueOf(event.getRiskLevel()));
            }
            outcome.setActions(event.getActions());
            outcome.setReasonSummary(event.getReasonSummary());

            riskOpsService.createPostDecisionArtifacts(command, outcome);
        } catch (Exception e) {
            log.error("failed to process decision event requestId={}", event.getRequestId(), e);
            throw e; // let RocketMQ retry
        }
    }
}
