package com.riskcontrol.rules.engine;

import com.riskcontrol.rules.model.RuleAction;
import com.riskcontrol.rules.model.RuleExecuteResult;

import java.util.List;

public interface RuleExecutor {

    RuleExecuteResult execute(RuleAction action);

    List<RuleExecuteResult> executeAll(List<RuleAction> actions);

    List<RuleExecuteResult> executeWithPriority(List<RuleAction> actions);

    List<RuleExecuteResult> executeAsync(List<RuleAction> actions);

    List<RuleExecuteResult> executeBatch(List<RuleAction> actions, List<Object> dataList);

    List<RuleExecuteResult> executeWithRetry(List<RuleAction> actions, int retryCount);

    List<RuleExecuteResult> executeWithFallback(List<RuleAction> actions, String fallbackAction);

    List<RuleExecuteResult> executeWithTimeout(List<RuleAction> actions, long timeout);

    List<RuleExecuteResult> executeWithCondition(List<RuleAction> actions, String condition);

    List<RuleExecuteResult> executeWithTransaction(List<RuleAction> actions);
}
