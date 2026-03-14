package com.riskcontrol.rules.action;

import com.riskcontrol.rules.model.RuleAction;

public interface RuleActionHandler {

    void handle(RuleAction action);

    void handleWithRetry(RuleAction action, int retryCount);

    void handleAsync(RuleAction action);

    void handleBatch(java.util.List<RuleAction> actions);

    void handleWithFallback(RuleAction action, RuleAction fallback);

    void handleWithTimeout(RuleAction action, long timeout);

    void handleWithCondition(RuleAction action, String condition);

    void handleWithTransaction(RuleAction action);

    boolean supports(String type);
}
