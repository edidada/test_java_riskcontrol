package com.riskcontrol.integrations;

import java.util.List;

public interface NebulaEngine {

    NebulaDecision evaluate(NebulaEvent event);

    void loadRules(List<NebulaRule> rules);

    void addRule(NebulaRule rule);

    void removeRule(String code);

    void updateRule(NebulaRule rule);

    List<NebulaRule> getAllRules();

    List<NebulaRule> getRulesByType(String type);

    List<NebulaRule> getActiveRules();

    int getRuleCount();

    void clearRules();
}
