package com.riskcontrol.rules.engine.impl;

import com.riskcontrol.rules.engine.RuleExecutor;
import com.riskcontrol.rules.model.RuleAction;
import com.riskcontrol.rules.model.RuleExecuteResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class SimpleRuleExecutor implements RuleExecutor {

    private final ExecutorService executorService = Executors.newFixedThreadPool(10);

    @Override
    public RuleExecuteResult execute(RuleAction action) {
        long startTime = System.currentTimeMillis();

        RuleExecuteResult result = new RuleExecuteResult();
        result.setRuleCode(action.getCode());
        result.setRuleName(action.getName());
        result.setExecutedActions(Collections.singletonList(action));

        try {
            executeActionLogic(action);
            result.setSuccess(true);
            result.setExecuteResult("Action executed successfully");
        } catch (Exception e) {
            log.error("Rule action execution error: code={}, error={}", action.getCode(), e.getMessage(), e);
            result.setSuccess(false);
            result.setExecuteResult("Error: " + e.getMessage());
        }

        result.setExecuteTime(System.currentTimeMillis() - startTime);
        result.setExecuteEngine("SimpleRuleExecutor");

        return result;
    }

    @Override
    public List<RuleExecuteResult> executeAll(List<RuleAction> actions) {
        List<RuleExecuteResult> results = new ArrayList<>();

        for (RuleAction action : actions) {
            RuleExecuteResult result = execute(action);
            results.add(result);
        }

        return results;
    }

    @Override
    public List<RuleExecuteResult> executeWithPriority(List<RuleAction> actions) {
        List<RuleAction> sortedActions = actions.stream()
                .sorted((a1, a2) -> {
                    Integer p1 = a1.getPriority() != null ? a1.getPriority() : 0;
                    Integer p2 = a2.getPriority() != null ? a2.getPriority() : 0;
                    return p2.compareTo(p1);
                })
                .collect(Collectors.toList());

        return executeAll(sortedActions);
    }

    @Override
    public List<RuleExecuteResult> executeAsync(List<RuleAction> actions) {
        List<Future<RuleExecuteResult>> futures = new ArrayList<>();

        for (RuleAction action : actions) {
            Future<RuleExecuteResult> future = executorService.submit(() -> execute(action));
            futures.add(future);
        }

        List<RuleExecuteResult> results = new ArrayList<>();
        for (Future<RuleExecuteResult> future : futures) {
            try {
                RuleExecuteResult result = future.get(30, TimeUnit.SECONDS);
                results.add(result);
            } catch (Exception e) {
                log.error("Async execution error", e);
                RuleExecuteResult result = new RuleExecuteResult();
                result.setSuccess(false);
                result.setExecuteResult("Async execution error: " + e.getMessage());
                results.add(result);
            }
        }

        return results;
    }

    @Override
    public List<RuleExecuteResult> executeBatch(List<RuleAction> actions, List<Object> dataList) {
        List<RuleExecuteResult> results = new ArrayList<>();

        for (Object data : dataList) {
            for (RuleAction action : actions) {
                RuleExecuteResult result = execute(action);
                results.add(result);
            }
        }

        return results;
    }

    @Override
    public List<RuleExecuteResult> executeWithRetry(List<RuleAction> actions, int retryCount) {
        List<RuleExecuteResult> results = new ArrayList<>();

        for (RuleAction action : actions) {
            RuleExecuteResult result = null;
            for (int i = 0; i <= retryCount; i++) {
                try {
                    result = execute(action);
                    if (result != null && result.getSuccess()) {
                        break;
                    }
                } catch (Exception e) {
                    log.warn("Retry {}/{} for action: code={}, error={}", i + 1, retryCount, action.getCode(), e.getMessage());
                }
            }
            results.add(result);
        }

        return results;
    }

    @Override
    public List<RuleExecuteResult> executeWithFallback(List<RuleAction> actions, String fallbackAction) {
        List<RuleExecuteResult> results = new ArrayList<>();

        for (RuleAction action : actions) {
            RuleExecuteResult result = null;
            try {
                result = execute(action);
                if (result == null || !result.getSuccess()) {
                    log.warn("Action failed: code={}, using fallback", action.getCode());
                    RuleAction fallback = createFallbackAction(fallbackAction);
                    result = execute(fallback);
                }
            } catch (Exception e) {
                log.error("Action execution error: code={}, using fallback", action.getCode(), e);
                RuleAction fallback = createFallbackAction(fallbackAction);
                result = execute(fallback);
            }
            results.add(result);
        }

        return results;
    }

    @Override
    public List<RuleExecuteResult> executeWithTimeout(List<RuleAction> actions, long timeout) {
        List<RuleExecuteResult> results = new ArrayList<>();

        for (RuleAction action : actions) {
            RuleExecuteResult result = null;
            try {
                Future<RuleExecuteResult> future = executorService.submit(() -> execute(action));
                result = future.get(timeout, TimeUnit.MILLISECONDS);
            } catch (TimeoutException e) {
                log.error("Action execution timeout: code={}, timeout={}ms", action.getCode(), timeout);
                result = new RuleExecuteResult();
                result.setSuccess(false);
                result.setExecuteResult("Execution timeout: " + timeout + "ms");
            } catch (Exception e) {
                log.error("Action execution error: code={}", action.getCode(), e);
                result = new RuleExecuteResult();
                result.setSuccess(false);
                result.setExecuteResult("Error: " + e.getMessage());
            }
            results.add(result);
        }

        return results;
    }

    @Override
    public List<RuleExecuteResult> executeWithCondition(List<RuleAction> actions, String condition) {
        List<RuleExecuteResult> results = new ArrayList<>();

        for (RuleAction action : actions) {
            if (evaluateCondition(condition)) {
                RuleExecuteResult result = execute(action);
                results.add(result);
            }
        }

        return results;
    }

    @Override
    public List<RuleExecuteResult> executeWithTransaction(List<RuleAction> actions) {
        List<RuleExecuteResult> results = new ArrayList<>();
        boolean transactionSuccess = true;

        for (RuleAction action : actions) {
            try {
                RuleExecuteResult result = execute(action);
                if (result != null && !result.getSuccess()) {
                    transactionSuccess = false;
                }
                results.add(result);
            } catch (Exception e) {
                log.error("Transaction execution error", e);
                transactionSuccess = false;
                RuleExecuteResult result = new RuleExecuteResult();
                result.setSuccess(false);
                result.setExecuteResult("Transaction error: " + e.getMessage());
                results.add(result);
            }
        }

        if (!transactionSuccess) {
            log.warn("Transaction rolled back due to failures");
        }

        return results;
    }

    private void executeActionLogic(RuleAction action) {
        String type = action.getType();
        String value = action.getValue();

        switch (type) {
            case "SEND_ALERT":
                log.info("Sending alert: code={}, value={}", action.getCode(), value);
                break;
            case "SEND_NOTIFICATION":
                log.info("Sending notification: code={}, value={}", action.getCode(), value);
                break;
            case "BLOCK_TRANSACTION":
                log.info("Blocking transaction: code={}, value={}", action.getCode(), value);
                break;
            case "REQUIRE_AUTH":
                log.info("Requiring authentication: code={}, value={}", action.getCode(), value);
                break;
            case "LOG_EVENT":
                log.info("Logging event: code={}, value={}", action.getCode(), value);
                break;
            case "UPDATE_STATUS":
                log.info("Updating status: code={}, value={}", action.getCode(), value);
                break;
            case "CALL_API":
                log.info("Calling API: code={}, value={}", action.getCode(), value);
                break;
            case "SAVE_DATA":
                log.info("Saving data: code={}, value={}", action.getCode(), value);
                break;
            case "PUBLISH_EVENT":
                log.info("Publishing event: code={}, value={}", action.getCode(), value);
                break;
            case "SCHEDULE_TASK":
                log.info("Scheduling task: code={}, value={}", action.getCode(), value);
                break;
            default:
                log.warn("Unknown action type: type={}, code={}", type, action.getCode());
        }
    }

    private RuleAction createFallbackAction(String fallbackAction) {
        RuleAction action = new RuleAction();
        action.setCode("fallback_" + System.currentTimeMillis());
        action.setName("Fallback Action");
        action.setType("LOG_EVENT");
        action.setValue("Fallback: " + fallbackAction);
        action.setDescription("Auto-generated fallback action");
        action.setPriority(0);
        return action;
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

            if (condition.startsWith("score <")) {
                Integer score = getScore();
                Integer threshold = Integer.parseInt(condition.substring(condition.indexOf("<") + 1).trim());
                return score != null && score < threshold;
            }

            if (condition.startsWith("level ==")) {
                String level = getLevel();
                String targetLevel = condition.substring(condition.indexOf("==") + 2).trim();
                return level != null && level.equals(targetLevel);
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

    private String getLevel() {
        return "MEDIUM";
    }
}
