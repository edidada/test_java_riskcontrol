package com.riskcontrol.decision.service.impl;

import com.riskcontrol.decision.model.DecisionCreatedEvent;
import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.DecisionOutcome;
import com.riskcontrol.decision.service.DecisionPostProcessService;
import com.riskcontrol.ops.service.RiskOpsService;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Post-decision processing.
 *
 * Note 3: instead of creating alerts/cases synchronously inside the decision transaction,
 * we publish a DecisionCreatedEvent to RocketMQ. A consumer (in the application module)
 * performs the asynchronous work. If MQ is unavailable, we fall back to the synchronous
 * path so alerts/cases are never lost.
 */
@Service
public class DecisionPostProcessServiceImpl implements DecisionPostProcessService {

    private static final Logger log = LoggerFactory.getLogger(DecisionPostProcessServiceImpl.class);
    private static final String TOPIC = "riskcontrol-decision-event";

    private final RiskOpsService riskOpsService;

    @Autowired(required = false)
    private RocketMQTemplate rocketMQTemplate;

    public DecisionPostProcessServiceImpl(RiskOpsService riskOpsService) {
        this.riskOpsService = riskOpsService;
    }

    @Override
    public void handleDecision(DecisionCommand command, DecisionOutcome outcome) {
        DecisionCreatedEvent event = toEvent(command, outcome);

        if (rocketMQTemplate == null) {
            riskOpsService.createPostDecisionArtifacts(command, outcome);
            return;
        }

        try {
            rocketMQTemplate.asyncSend(TOPIC, event, new SendCallback() {
                @Override
                public void onSuccess(SendResult sendResult) {
                    log.debug("decision event sent requestId={} msgId={}", outcome.getRequestId(), sendResult.getMsgId());
                }

                @Override
                public void onException(Throwable e) {
                    log.error("async send decision event failed, fallback to sync, requestId={}", outcome.getRequestId(), e);
                    try {
                        riskOpsService.createPostDecisionArtifacts(command, outcome);
                    } catch (Exception ex) {
                        log.error("sync fallback createPostDecisionArtifacts failed, requestId={}", outcome.getRequestId(), ex);
                    }
                }
            });
        } catch (Throwable t) {
            log.error("send decision event transport error, fallback to sync, requestId={}", outcome.getRequestId(), t);
            riskOpsService.createPostDecisionArtifacts(command, outcome);
        }
    }

    private DecisionCreatedEvent toEvent(DecisionCommand command, DecisionOutcome outcome) {
        DecisionCreatedEvent event = new DecisionCreatedEvent();
        event.setRequestId(outcome.getRequestId());
        event.setDecisionId(outcome.getDecisionId());
        event.setTenantId(outcome.getTenantId());
        event.setSceneCode(outcome.getSceneCode());
        event.setPartnerCode(command.getPartnerCode());
        event.setPartnerRequestId(command.getPartnerRequestId());
        event.setSubjectId(command.getSubjectId());
        event.setDecision(outcome.getDecision());
        event.setRiskLevel(outcome.getRiskLevel() == null ? null : outcome.getRiskLevel().name());
        event.setActions(outcome.getActions());
        event.setReasonSummary(outcome.getReasonSummary());
        event.setOccurTime(command.getOccurTime() == null ? null : command.getOccurTime().toString());
        return event;
    }
}
