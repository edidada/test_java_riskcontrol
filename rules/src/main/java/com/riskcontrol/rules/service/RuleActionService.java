package com.riskcontrol.rules.service;

import java.util.List;

public interface RuleActionService {

    void executeAction(String actionCode, Object data);

    void executeActions(List<String> actionCodes, Object data);

    void executeActionsWithRetry(List<String> actionCodes, Object data, int retryCount);

    void executeActionsAsync(List<String> actionCodes, Object data);

    void executeActionsBatch(List<String> actionCodes, List<Object> dataList);

    void executeActionsWithFallback(List<String> actionCodes, Object data, String fallbackAction);

    void executeActionsWithTimeout(List<String> actionCodes, Object data, long timeout);

    void executeActionsWithCondition(List<String> actionCodes, Object data, String condition);

    void executeActionsWithTransaction(List<String> actionCodes, Object data);

    void executeActionsWithAudit(List<String> actionCodes, Object data);
}
