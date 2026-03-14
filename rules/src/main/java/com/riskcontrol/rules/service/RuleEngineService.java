package com.riskcontrol.rules.service;

import com.riskcontrol.rules.model.Rule;
import com.riskcontrol.rules.model.RuleAction;
import com.riskcontrol.rules.model.RuleExecuteResult;
import com.riskcontrol.rules.model.RuleMatchResult;

import java.util.List;

public interface RuleEngineService {

    void addRule(Rule rule);

    void removeRule(String code);

    void updateRule(Rule rule);

    Rule getRule(String code);

    List<Rule> getAllRules();

    List<Rule> getRulesByType(String type);

    List<Rule> getRulesByStatus(Integer status);

    List<RuleMatchResult> matchRules(List<Rule> rules, Object data);

    List<RuleExecuteResult> executeRules(List<RuleAction> actions);

    List<RuleExecuteResult> executeRulesWithPriority(List<RuleAction> actions);

    List<Rule> loadRulesFromDatabase();

    void saveRulesToDatabase(List<Rule> rules);

    void clearRules();

    int getRuleCount();

    List<String> getRuleTypes();

    List<String> getRuleCodes();
}
