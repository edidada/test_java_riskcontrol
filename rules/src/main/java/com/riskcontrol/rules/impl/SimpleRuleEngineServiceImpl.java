package com.riskcontrol.rules.impl;

import com.riskcontrol.rules.model.Rule;
import com.riskcontrol.rules.model.RuleAction;
import com.riskcontrol.rules.model.RuleExecuteResult;
import com.riskcontrol.rules.model.RuleMatchResult;
import com.riskcontrol.rules.service.RuleEngineService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SimpleRuleEngineServiceImpl implements RuleEngineService {

    private final Map<String, Rule> ruleCache = new ConcurrentHashMap<>();

    private final Map<String, List<Rule>> rulesByType = new ConcurrentHashMap<>();

    @Override
    public void addRule(Rule rule) {
        if (rule == null || rule.getCode() == null) {
            log.warn("Rule code cannot be null");
            return;
        }

        ruleCache.put(rule.getCode(), rule);

        rulesByType.computeIfAbsent(rule.getType(), k -> new ArrayList<>()).add(rule);

        log.info("Rule added: code={}, name={}, type={}", rule.getCode(), rule.getName(), rule.getType());
    }

    @Override
    public void removeRule(String code) {
        Rule rule = ruleCache.remove(code);
        if (rule != null) {
            rulesByType.computeIfPresent(rule.getType(), (k, v) -> {
                v.remove(rule);
                return v.isEmpty() ? null : v;
            });
            log.info("Rule removed: code={}", code);
        }
    }

    @Override
    public void updateRule(Rule rule) {
        if (rule == null || rule.getCode() == null) {
            log.warn("Rule code cannot be null");
            return;
        }

        Rule existingRule = ruleCache.get(rule.getCode());
        if (existingRule != null) {
            rulesByType.computeIfPresent(existingRule.getType(), (k, v) -> {
                v.remove(existingRule);
                return v;
            });
        }

        ruleCache.put(rule.getCode(), rule);
        rulesByType.computeIfAbsent(rule.getType(), k -> new ArrayList<>()).add(rule);

        log.info("Rule updated: code={}, name={}, type={}", rule.getCode(), rule.getName(), rule.getType());
    }

    @Override
    public Rule getRule(String code) {
        return ruleCache.get(code);
    }

    @Override
    public List<Rule> getAllRules() {
        return new ArrayList<>(ruleCache.values());
    }

    @Override
    public List<Rule> getRulesByType(String type) {
        return rulesByType.getOrDefault(type, new ArrayList<>());
    }

    @Override
    public List<Rule> getRulesByStatus(Integer status) {
        return ruleCache.values().stream()
                .filter(rule -> rule.getStatus().equals(status))
                .collect(Collectors.toList());
    }

    @Override
    public List<RuleMatchResult> matchRules(List<Rule> rules, Object data) {
        List<RuleMatchResult> results = new ArrayList<>();

        for (Rule rule : rules) {
            RuleMatchResult result = matchRule(rule, data);
            results.add(result);
        }

        return results;
    }

    private RuleMatchResult matchRule(Rule rule, Object data) {
        long startTime = System.currentTimeMillis();

        RuleMatchResult result = new RuleMatchResult();
        result.setRuleCode(rule.getCode());
        result.setRuleName(rule.getName());
        result.setScore(rule.getScore());

        try {
            boolean matched = evaluateExpression(rule.getExpression(), data);
            result.setMatched(matched);
            result.setMatchDetails("Expression: " + rule.getExpression() + ", Matched: " + matched);
        } catch (Exception e) {
            log.error("Rule match error: code={}, error={}", rule.getCode(), e.getMessage(), e);
            result.setMatched(false);
            result.setMatchDetails("Error: " + e.getMessage());
        }

        result.setMatchTime(System.currentTimeMillis() - startTime);
        result.setMatchEngine("SimpleRuleEngine");

        return result;
    }

    private boolean evaluateExpression(String expression, Object data) {
        if (expression == null || expression.trim().isEmpty()) {
            return false;
        }

        try {
            expression = expression.trim();

            if (expression.startsWith("amount >")) {
                Double amount = getAmount(data);
                Double threshold = Double.parseDouble(expression.substring(expression.indexOf(">") + 1).trim());
                return amount != null && amount > threshold;
            }

            if (expression.startsWith("amount <")) {
                Double amount = getAmount(data);
                Double threshold = Double.parseDouble(expression.substring(expression.indexOf("<") + 1).trim());
                return amount != null && amount < threshold;
            }

            if (expression.startsWith("frequency >")) {
                Integer frequency = getFrequency(data);
                Integer threshold = Integer.parseInt(expression.substring(expression.indexOf(">") + 1).trim());
                return frequency != null && frequency > threshold;
            }

            if (expression.startsWith("frequency <")) {
                Integer frequency = getFrequency(data);
                Integer threshold = Integer.parseInt(expression.substring(expression.indexOf("<") + 1).trim());
                return frequency != null && frequency < threshold;
            }

            if (expression.startsWith("time between")) {
                Integer hour = getHour(data);
                String[] parts = expression.substring(expression.indexOf("between") + 7).trim().split("and");
                int start = Integer.parseInt(parts[0].trim());
                int end = Integer.parseInt(parts[1].trim());
                return hour != null && hour >= start && hour <= end;
            }

            if (expression.startsWith("hour not between")) {
                Integer hour = getHour(data);
                String[] parts = expression.substring(expression.indexOf("between") + 7).trim().split("and");
                int start = Integer.parseInt(parts[0].trim());
                int end = Integer.parseInt(parts[1].trim());
                return hour != null && (hour < start || hour > end);
            }

            if (expression.startsWith("riskLevel ==")) {
                String riskLevel = getRiskLevel(data);
                String targetLevel = expression.substring(expression.indexOf("==") + 2).trim();
                return riskLevel != null && riskLevel.equals(targetLevel);
            }

            if (expression.startsWith("region ==")) {
                String region = getRegion(data);
                String targetRegion = expression.substring(expression.indexOf("==") + 2).trim();
                return region != null && region.equals(targetRegion);
            }

            if (expression.startsWith("deviceRisk >")) {
                Integer deviceRisk = getDeviceRisk(data);
                Integer threshold = Integer.parseInt(expression.substring(expression.indexOf(">") + 1).trim());
                return deviceRisk != null && deviceRisk > threshold;
            }

            if (expression.startsWith("networkType ==")) {
                String networkType = getNetworkType(data);
                String targetNetworkType = expression.substring(expression.indexOf("==") + 2).trim();
                return networkType != null && networkType.equals(targetNetworkType);
            }

            if (expression.startsWith("behaviorScore >")) {
                Integer behaviorScore = getBehaviorScore(data);
                Integer threshold = Integer.parseInt(expression.substring(expression.indexOf(">") + 1).trim());
                return behaviorScore != null && behaviorScore > threshold;
            }

            if (expression.startsWith("relationCount >")) {
                Integer relationCount = getRelationCount(data);
                Integer threshold = Integer.parseInt(expression.substring(expression.indexOf(">") + 1).trim());
                return relationCount != null && relationCount > threshold;
            }

            if (expression.startsWith("creditScore >")) {
                Integer creditScore = getCreditScore(data);
                Integer threshold = Integer.parseInt(expression.substring(expression.indexOf(">") + 1).trim());
                return creditScore != null && creditScore > threshold;
            }

            if (expression.startsWith("totalScore >")) {
                Integer totalScore = getTotalScore(data);
                Integer threshold = Integer.parseInt(expression.substring(expression.indexOf(">") + 1).trim());
                return totalScore != null && totalScore > threshold;
            }

            return false;
        } catch (Exception e) {
            log.error("Expression evaluation error: expression={}, error={}", expression, e.getMessage(), e);
            return false;
        }
    }

    private Double getAmount(Object data) {
        if (data instanceof Map) {
            Object amount = ((Map<?, ?>) data).get("amount");
            return amount instanceof Number ? ((Number) amount).doubleValue() : null;
        }
        return null;
    }

    private Integer getFrequency(Object data) {
        if (data instanceof Map) {
            Object frequency = ((Map<?, ?>) data).get("frequency");
            return frequency instanceof Number ? ((Number) frequency).intValue() : null;
        }
        return null;
    }

    private Integer getHour(Object data) {
        if (data instanceof Map) {
            Object hour = ((Map<?, ?>) data).get("hour");
            return hour instanceof Number ? ((Number) hour).intValue() : null;
        }
        return null;
    }

    private String getRiskLevel(Object data) {
        if (data instanceof Map) {
            return (String) ((Map<?, ?>) data).get("riskLevel");
        }
        return null;
    }

    private String getRegion(Object data) {
        if (data instanceof Map) {
            return (String) ((Map<?, ?>) data).get("region");
        }
        return null;
    }

    private Integer getDeviceRisk(Object data) {
        if (data instanceof Map) {
            Object deviceRisk = ((Map<?, ?>) data).get("deviceRisk");
            return deviceRisk instanceof Number ? ((Number) deviceRisk).intValue() : null;
        }
        return null;
    }

    private String getNetworkType(Object data) {
        if (data instanceof Map) {
            return (String) ((Map<?, ?>) data).get("networkType");
        }
        return null;
    }

    private Integer getBehaviorScore(Object data) {
        if (data instanceof Map) {
            Object behaviorScore = ((Map<?, ?>) data).get("behaviorScore");
            return behaviorScore instanceof Number ? ((Number) behaviorScore).intValue() : null;
        }
        return null;
    }

    private Integer getRelationCount(Object data) {
        if (data instanceof Map) {
            Object relationCount = ((Map<?, ?>) data).get("relationCount");
            return relationCount instanceof Number ? ((Number) relationCount).intValue() : null;
        }
        return null;
    }

    private Integer getCreditScore(Object data) {
        if (data instanceof Map) {
            Object creditScore = ((Map<?, ?>) data).get("creditScore");
            return creditScore instanceof Number ? ((Number) creditScore).intValue() : null;
        }
        return null;
    }

    private Integer getTotalScore(Object data) {
        if (data instanceof Map) {
            Object totalScore = ((Map<?, ?>) data).get("totalScore");
            return totalScore instanceof Number ? ((Number) totalScore).intValue() : null;
        }
        return null;
    }

    @Override
    public List<RuleExecuteResult> executeRules(List<RuleAction> actions) {
        List<RuleExecuteResult> results = new ArrayList<>();

        for (RuleAction action : actions) {
            RuleExecuteResult result = executeAction(action);
            results.add(result);
        }

        return results;
    }

    @Override
    public List<RuleExecuteResult> executeRulesWithPriority(List<RuleAction> actions) {
        List<RuleAction> sortedActions = actions.stream()
                .sorted(Comparator.comparingInt(RuleAction::getPriority).reversed())
                .collect(Collectors.toList());

        return executeRules(sortedActions);
    }

    private RuleExecuteResult executeAction(RuleAction action) {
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
        result.setExecuteEngine("SimpleRuleEngine");

        return result;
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

    @Override
    public List<Rule> loadRulesFromDatabase() {
        log.info("Loading rules from database");
        return new ArrayList<>();
    }

    @Override
    public void saveRulesToDatabase(List<Rule> rules) {
        log.info("Saving {} rules to database", rules.size());
    }

    @Override
    public void clearRules() {
        ruleCache.clear();
        rulesByType.clear();
        log.info("All rules cleared");
    }

    @Override
    public int getRuleCount() {
        return ruleCache.size();
    }

    @Override
    public List<String> getRuleTypes() {
        return new ArrayList<>(rulesByType.keySet());
    }

    @Override
    public List<String> getRuleCodes() {
        return new ArrayList<>(ruleCache.keySet());
    }
}
