package com.riskcontrol.rules.action.impl;

import com.riskcontrol.rules.action.RuleActionHandler;
import com.riskcontrol.rules.model.RuleAction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class RequireAuthActionHandler implements RuleActionHandler {

    private final ExecutorService executorService = Executors.newFixedThreadPool(5);

    @Override
    public void handle(RuleAction action) {
        log.info("Handling require auth action: code={}, value={}", action.getCode(), action.getValue());
    }

    @Override
    public void handleWithRetry(RuleAction action, int retryCount) {
        for (int i = 0; i <= retryCount; i++) {
            try {
                handle(action);
                return;
            } catch (Exception e) {
                log.warn("Retry {}/{} for require auth action: code={}, error={}", i + 1, retryCount, action.getCode(), e.getMessage());
            }
        }
    }

    @Override
    public void handleAsync(RuleAction action) {
        executorService.submit(() -> handle(action));
    }

    @Override
    public void handleBatch(java.util.List<RuleAction> actions) {
        for (RuleAction action : actions) {
            handle(action);
        }
    }

    @Override
    public void handleWithFallback(RuleAction action, RuleAction fallback) {
        try {
            handle(action);
        } catch (Exception e) {
            log.warn("Require auth action failed: code={}, using fallback", action.getCode(), e);
            handle(fallback);
        }
    }

    @Override
    public void handleWithTimeout(RuleAction action, long timeout) {
        try {
            executorService.submit(() -> handle(action)).get(timeout, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            log.error("Require auth action timeout: code={}, timeout={}ms", action.getCode(), timeout, e);
        }
    }

    @Override
    public void handleWithCondition(RuleAction action, String condition) {
        if (evaluateCondition(condition)) {
            handle(action);
        }
    }

    @Override
    public void handleWithTransaction(RuleAction action) {
        try {
            handle(action);
        } catch (Exception e) {
            log.error("Require auth action transaction error: code={}", action.getCode(), e);
        }
    }

    @Override
    public boolean supports(String type) {
        return "REQUIRE_AUTH".equals(type);
    }

    private boolean evaluateCondition(String condition) {
        if (condition == null || condition.trim().isEmpty()) {
            return true;
        }

        try {
            if (condition.startsWith("score >")) {
                Integer score = getScore();
                Integer threshold = Integer.parseInt(condition.substring(condition.indexOf(">") + 1).trim());
                return score != null && score > threshold;
            }

            return true;
        } catch (Exception e) {
            log.error("Condition evaluation error: condition={}, error={}", condition, e.getMessage(), e);
            return false;
        }
    }

    private Integer getScore() {
        return 100;
    }
}
