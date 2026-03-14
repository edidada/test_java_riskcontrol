package com.riskcontrol.integrations.impl;

import com.riskcontrol.integrations.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
public class SimpleNebulaEngine implements NebulaEngine {

    private final List<NebulaRule> rules = new ArrayList<>();

    private final Map<String, NebulaRule> ruleCache = new HashMap<>();

    @Override
    public NebulaDecision evaluate(NebulaEvent event) {
        long startTime = System.currentTimeMillis();
        NebulaDecision decision = new NebulaDecision();
        decision.setEventId(event.getEventId());
        decision.setDecision("PASS");
        decision.setReason("No rules triggered");
        decision.setScore(0);

        List<String> triggeredRules = new ArrayList<>();
        List<String> actions = new ArrayList<>();

        for (NebulaRule rule : getActiveRules()) {
            if (evaluateRule(rule, event)) {
                triggeredRules.add(rule.getCode());
                actions.addAll(parseActions(rule.getAction()));
                decision.setScore(decision.getScore() + rule.getPriority());
            }
        }

        if (!triggeredRules.isEmpty()) {
            decision.setDecision("BLOCK");
            decision.setReason("Rules triggered: " + String.join(", ", triggeredRules));
        }

        decision.setTriggeredRules(triggeredRules);
        decision.setActions(actions);
        decision.setExecuteTime(System.currentTimeMillis() - startTime);

        return decision;
    }

    @Override
    public void loadRules(List<NebulaRule> rules) {
        if (rules == null) {
            return;
        }

        this.rules.clear();
        this.ruleCache.clear();

        for (NebulaRule rule : rules) {
            addRule(rule);
        }

        log.info("Rules loaded: count={}", this.rules.size());
    }

    @Override
    public void addRule(NebulaRule rule) {
        if (rule == null || rule.getCode() == null) {
            return;
        }

        rules.add(rule);
        ruleCache.put(rule.getCode(), rule);

        log.info("Rule added: code={}, name={}", rule.getCode(), rule.getName());
    }

    @Override
    public void removeRule(String code) {
        rules.removeIf(rule -> rule.getCode().equals(code));
        ruleCache.remove(code);

        log.info("Rule removed: code={}", code);
    }

    @Override
    public void updateRule(NebulaRule rule) {
        if (rule == null || rule.getCode() == null) {
            return;
        }

        removeRule(rule.getCode());
        addRule(rule);

        log.info("Rule updated: code={}", rule.getCode());
    }

    public NebulaRule getRule(String code) {
        return ruleCache.get(code);
    }

    @Override
    public List<NebulaRule> getAllRules() {
        return new ArrayList<>(rules);
    }

    @Override
    public List<NebulaRule> getRulesByType(String type) {
        return rules.stream()
                .filter(rule -> type.equals(rule.getType()))
                .toList();
    }

    @Override
    public List<NebulaRule> getActiveRules() {
        return rules.stream()
                .filter(rule -> "ACTIVE".equals(rule.getStatus()))
                .toList();
    }

    @Override
    public int getRuleCount() {
        return rules.size();
    }

    @Override
    public void clearRules() {
        rules.clear();
        ruleCache.clear();

        log.info("All rules cleared");
    }

    public boolean evaluateRule(NebulaRule rule, NebulaEvent event) {
        if (rule == null || rule.getCondition() == null || event == null) {
            return false;
        }

        String condition = rule.getCondition();
        String[] conditions = condition.split("&&");

        for (String singleCondition : conditions) {
            if (!evaluateSingleCondition(singleCondition.trim(), event)) {
                return false;
            }
        }

        return true;
    }

    private boolean evaluateSingleCondition(String condition, NebulaEvent event) {
        if (condition == null || condition.isEmpty()) {
            return true;
        }

        String[] parts = condition.split(" ");
        if (parts.length < 3) {
            return false;
        }

        String key = parts[0];
        String operator = parts[1];
        String value = parts[2];

        Double eventValue = getEventValue(event, key, Double.class);
        Double conditionValue = parseDouble(value);

        if (eventValue == null || conditionValue == null) {
            return false;
        }

        switch (operator) {
            case ">":
                return eventValue > conditionValue;
            case "<":
                return eventValue < conditionValue;
            case ">=":
                return eventValue >= conditionValue;
            case "<=":
                return eventValue <= conditionValue;
            case "==":
                return Math.abs(eventValue - conditionValue) < 0.001;
            case "!=":
                return Math.abs(eventValue - conditionValue) >= 0.001;
            default:
                return false;
        }
    }

    private Double getEventValue(NebulaEvent event, String key, Class<Double> type) {
        if (event.getVariables() != null) {
            for (NebulaVariable variable : event.getVariables()) {
                if (variable.getName().equals(key)) {
                    try {
                        return Double.parseDouble(variable.getValue());
                    } catch (NumberFormatException e) {
                        return null;
                    }
                }
            }
        }
        return null;
    }

    private Integer getEventIntegerValue(NebulaEvent event, String key) {
        if (event.getVariables() != null) {
            for (NebulaVariable variable : event.getVariables()) {
                if (variable.getName().equals(key)) {
                    try {
                        return Integer.parseInt(variable.getValue());
                    } catch (NumberFormatException e) {
                        return null;
                    }
                }
            }
        }
        return null;
    }

    private String getEventStringValue(NebulaEvent event, String key) {
        if (event.getVariables() != null) {
            for (NebulaVariable variable : event.getVariables()) {
                if (variable.getName().equals(key)) {
                    return variable.getValue();
                }
            }
        }
        return null;
    }

    private Double parseDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private List<String> parseActions(String actionStr) {
        if (actionStr == null || actionStr.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String[] actions = actionStr.split(",");
        return Arrays.asList(actions);
    }
}
