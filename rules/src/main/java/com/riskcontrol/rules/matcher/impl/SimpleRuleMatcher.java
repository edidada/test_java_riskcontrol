package com.riskcontrol.rules.matcher.impl;

import com.riskcontrol.rules.matcher.RuleMatcher;
import com.riskcontrol.rules.model.Rule;
import com.riskcontrol.rules.model.RuleMatchResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Slf4j
@Component
public class SimpleRuleMatcher implements RuleMatcher {

    @Override
    public RuleMatchResult match(Rule rule, Object data) {
        long startTime = System.currentTimeMillis();

        RuleMatchResult result = new RuleMatchResult();
        result.setRuleCode(rule.getCode());
        result.setRuleName(rule.getName());
        result.setScore(rule.getScore());

        try {
            boolean matched = evaluateRule(rule, data);
            result.setMatched(matched);
            result.setMatchDetails("Rule: " + rule.getName() + ", Expression: " + rule.getExpression() + ", Matched: " + matched);
        } catch (Exception e) {
            log.error("Rule match error: code={}, error={}", rule.getCode(), e.getMessage(), e);
            result.setMatched(false);
            result.setMatchDetails("Error: " + e.getMessage());
        }

        result.setMatchTime(System.currentTimeMillis() - startTime);
        result.setMatchEngine("SimpleRuleMatcher");

        return result;
    }

    @Override
    public List<RuleMatchResult> matchAll(List<Rule> rules, Object data) {
        List<RuleMatchResult> results = new ArrayList<>();

        for (Rule rule : rules) {
            RuleMatchResult result = match(rule, data);
            results.add(result);
        }

        return results;
    }

    @Override
    public List<Rule> filterMatchedRules(List<Rule> rules, Object data) {
        List<Rule> matchedRules = new ArrayList<>();

        for (Rule rule : rules) {
            if (evaluateRule(rule, data)) {
                matchedRules.add(rule);
            }
        }

        return matchedRules;
    }

    @Override
    public List<Rule> filterUnmatchedRules(List<Rule> rules, Object data) {
        List<Rule> unmatchedRules = new ArrayList<>();

        for (Rule rule : rules) {
            if (!evaluateRule(rule, data)) {
                unmatchedRules.add(rule);
            }
        }

        return unmatchedRules;
    }

    @Override
    public boolean matchExactly(Rule rule, Object data) {
        if (rule.getExpression() == null) {
            return false;
        }

        String expression = rule.getExpression().trim();

        if (expression.startsWith("==")) {
            String value = expression.substring(2).trim();
            return data != null && data.toString().equals(value);
        }

        return false;
    }

    @Override
    public boolean matchFuzzy(Rule rule, Object data) {
        if (rule.getExpression() == null) {
            return false;
        }

        String expression = rule.getExpression().trim();

        if (expression.startsWith("like ")) {
            String pattern = expression.substring(5).trim();
            return data != null && Pattern.matches(pattern, data.toString());
        }

        if (expression.startsWith("regex ")) {
            String regex = expression.substring(6).trim();
            return data != null && Pattern.matches(regex, data.toString());
        }

        return false;
    }

    @Override
    public boolean matchRange(Rule rule, Object data) {
        if (rule.getExpression() == null || !(data instanceof Number)) {
            return false;
        }

        String expression = rule.getExpression().trim();

        if (expression.startsWith(">")) {
            Double threshold = parseNumber(expression.substring(1).trim());
            return ((Number) data).doubleValue() > threshold;
        }

        if (expression.startsWith("<")) {
            Double threshold = parseNumber(expression.substring(1).trim());
            return ((Number) data).doubleValue() < threshold;
        }

        if (expression.startsWith(">=")) {
            Double threshold = parseNumber(expression.substring(2).trim());
            return ((Number) data).doubleValue() >= threshold;
        }

        if (expression.startsWith("<=")) {
            Double threshold = parseNumber(expression.substring(2).trim());
            return ((Number) data).doubleValue() <= threshold;
        }

        if (expression.contains("to")) {
            String[] parts = expression.split("to");
            if (parts.length == 2) {
                Double min = parseNumber(parts[0].trim());
                Double max = parseNumber(parts[1].trim());
                Double value = ((Number) data).doubleValue();
                return value >= min && value <= max;
            }
        }

        return false;
    }

    @Override
    public boolean matchTimeRange(Rule rule, Object data) {
        if (rule.getExpression() == null || !(data instanceof Number)) {
            return false;
        }

        String expression = rule.getExpression().trim();

        if (expression.startsWith("between")) {
            String[] parts = expression.substring(7).trim().split("and");
            if (parts.length == 2) {
                int min = Integer.parseInt(parts[0].trim());
                int max = Integer.parseInt(parts[1].trim());
                int value = ((Number) data).intValue();
                return value >= min && value <= max;
            }
        }

        if (expression.startsWith("not between")) {
            String[] parts = expression.substring(11).trim().split("and");
            if (parts.length == 2) {
                int min = Integer.parseInt(parts[0].trim());
                int max = Integer.parseInt(parts[1].trim());
                int value = ((Number) data).intValue();
                return value < min || value > max;
            }
        }

        return false;
    }

    @Override
    public boolean matchComposite(Rule rule, Object data) {
        if (rule.getExpression() == null) {
            return false;
        }

        String expression = rule.getExpression().trim();

        if (expression.contains("&&")) {
            String[] parts = expression.split("&&");
            for (String part : parts) {
                Rule tempRule = new Rule();
                tempRule.setExpression(part.trim());
                if (!evaluateRule(tempRule, data)) {
                    return false;
                }
            }
            return true;
        }

        if (expression.contains("||")) {
            String[] parts = expression.split("\\|\\|");
            for (String part : parts) {
                Rule tempRule = new Rule();
                tempRule.setExpression(part.trim());
                if (evaluateRule(tempRule, data)) {
                    return true;
                }
            }
            return false;
        }

        return evaluateRule(rule, data);
    }

    private boolean evaluateRule(Rule rule, Object data) {
        if (rule.getExpression() == null) {
            return false;
        }

        String expression = rule.getExpression().trim();

        try {
            if (expression.startsWith("amount >")) {
                Double amount = getAmount(data);
                Double threshold = parseNumber(expression.substring(expression.indexOf(">") + 1).trim());
                return amount != null && amount > threshold;
            }

            if (expression.startsWith("amount <")) {
                Double amount = getAmount(data);
                Double threshold = parseNumber(expression.substring(expression.indexOf("<") + 1).trim());
                return amount != null && amount < threshold;
            }

            if (expression.startsWith("frequency >")) {
                Integer frequency = getFrequency(data);
                Integer threshold = parseInteger(expression.substring(expression.indexOf(">") + 1).trim());
                return frequency != null && frequency > threshold;
            }

            if (expression.startsWith("frequency <")) {
                Integer frequency = getFrequency(data);
                Integer threshold = parseInteger(expression.substring(expression.indexOf("<") + 1).trim());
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
                String riskLevel = (String) getDataValue(data, "riskLevel");
                String targetLevel = expression.substring(expression.indexOf("==") + 2).trim();
                return riskLevel != null && riskLevel.equals(targetLevel);
            }

            if (expression.startsWith("region ==")) {
                String region = (String) getDataValue(data, "region");
                String targetRegion = expression.substring(expression.indexOf("==") + 2).trim();
                return region != null && region.equals(targetRegion);
            }

            if (expression.startsWith("deviceRisk >")) {
                Integer deviceRisk = getDeviceRisk(data);
                Integer threshold = parseInteger(expression.substring(expression.indexOf(">") + 1).trim());
                return deviceRisk != null && deviceRisk > threshold;
            }

            if (expression.startsWith("networkType ==")) {
                String networkType = (String) getDataValue(data, "networkType");
                String targetNetworkType = expression.substring(expression.indexOf("==") + 2).trim();
                return networkType != null && networkType.equals(targetNetworkType);
            }

            if (expression.startsWith("behaviorScore >")) {
                Integer behaviorScore = getBehaviorScore(data);
                Integer threshold = parseInteger(expression.substring(expression.indexOf(">") + 1).trim());
                return behaviorScore != null && behaviorScore > threshold;
            }

            if (expression.startsWith("relationCount >")) {
                Integer relationCount = getRelationCount(data);
                Integer threshold = parseInteger(expression.substring(expression.indexOf(">") + 1).trim());
                return relationCount != null && relationCount > threshold;
            }

            if (expression.startsWith("creditScore >")) {
                Integer creditScore = getCreditScore(data);
                Integer threshold = parseInteger(expression.substring(expression.indexOf(">") + 1).trim());
                return creditScore != null && creditScore > threshold;
            }

            if (expression.startsWith("totalScore >")) {
                Integer totalScore = getTotalScore(data);
                Integer threshold = parseInteger(expression.substring(expression.indexOf(">") + 1).trim());
                return totalScore != null && totalScore > threshold;
            }

            return false;
        } catch (Exception e) {
            log.error("Rule evaluation error: expression={}, error={}", expression, e.getMessage(), e);
            return false;
        }
    }

    private Double getAmount(Object data) {
        if (data instanceof java.util.Map) {
            Object amount = ((java.util.Map<?, ?>) data).get("amount");
            return amount instanceof Number ? ((Number) amount).doubleValue() : null;
        }
        return null;
    }

    private Integer getFrequency(Object data) {
        if (data instanceof java.util.Map) {
            Object frequency = ((java.util.Map<?, ?>) data).get("frequency");
            return frequency instanceof Number ? ((Number) frequency).intValue() : null;
        }
        return null;
    }

    private Integer getHour(Object data) {
        if (data instanceof java.util.Map) {
            Object hour = ((java.util.Map<?, ?>) data).get("hour");
            return hour instanceof Number ? ((Number) hour).intValue() : null;
        }
        return null;
    }

    private Integer getDeviceRisk(Object data) {
        if (data instanceof java.util.Map) {
            Object deviceRisk = ((java.util.Map<?, ?>) data).get("deviceRisk");
            return deviceRisk instanceof Number ? ((Number) deviceRisk).intValue() : null;
        }
        return null;
    }

    private Integer getBehaviorScore(Object data) {
        if (data instanceof java.util.Map) {
            Object behaviorScore = ((java.util.Map<?, ?>) data).get("behaviorScore");
            return behaviorScore instanceof Number ? ((Number) behaviorScore).intValue() : null;
        }
        return null;
    }

    private Integer getRelationCount(Object data) {
        if (data instanceof java.util.Map) {
            Object relationCount = ((java.util.Map<?, ?>) data).get("relationCount");
            return relationCount instanceof Number ? ((Number) relationCount).intValue() : null;
        }
        return null;
    }

    private Integer getCreditScore(Object data) {
        if (data instanceof java.util.Map) {
            Object creditScore = ((java.util.Map<?, ?>) data).get("creditScore");
            return creditScore instanceof Number ? ((Number) creditScore).intValue() : null;
        }
        return null;
    }

    private Integer getTotalScore(Object data) {
        if (data instanceof java.util.Map) {
            Object totalScore = ((java.util.Map<?, ?>) data).get("totalScore");
            return totalScore instanceof Number ? ((Number) totalScore).intValue() : null;
        }
        return null;
    }

    private Object getDataValue(Object data, String key) {
        if (data instanceof java.util.Map) {
            return ((java.util.Map<?, ?>) data).get(key);
        }
        return null;
    }

    private Double parseNumber(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private Integer parseInteger(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
