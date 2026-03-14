package com.riskcontrol.rules.matcher;

import com.riskcontrol.rules.model.Rule;
import com.riskcontrol.rules.model.RuleMatchResult;

import java.util.List;

public interface RuleMatcher {

    RuleMatchResult match(Rule rule, Object data);

    List<RuleMatchResult> matchAll(List<Rule> rules, Object data);

    List<Rule> filterMatchedRules(List<Rule> rules, Object data);

    List<Rule> filterUnmatchedRules(List<Rule> rules, Object data);

    boolean matchExactly(Rule rule, Object data);

    boolean matchFuzzy(Rule rule, Object data);

    boolean matchRange(Rule rule, Object data);

    boolean matchTimeRange(Rule rule, Object data);

    boolean matchComposite(Rule rule, Object data);
}
