package com.riskcontrol.decision.service.impl;

import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.FeatureSnapshot;
import com.riskcontrol.decision.model.RiskListMatch;
import com.riskcontrol.decision.model.RuleHit;
import com.riskcontrol.decision.service.RiskListService;
import com.riskcontrol.decision.service.RuleEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class StaticRuleEngine implements RuleEngine {

    private final RiskListService riskListService;

    public StaticRuleEngine() {
        this(command -> java.util.Collections.<RiskListMatch>emptyList());
    }

    @Autowired
    public StaticRuleEngine(RiskListService riskListService) {
        this.riskListService = riskListService;
    }

    @Override
    public List<RuleHit> evaluate(DecisionCommand command, FeatureSnapshot featureSnapshot) {
        List<RuleHit> hits = new ArrayList<>();
        BigDecimal amount = command.getAmount() == null ? BigDecimal.ZERO : command.getAmount();
        boolean isNight = Boolean.TRUE.equals(featureSnapshot.getFeatures().get("isNight"));
        boolean hasDevice = Boolean.TRUE.equals(featureSnapshot.getFeatures().get("hasDevice"));
        boolean riskyIp = Boolean.TRUE.equals(featureSnapshot.getFeatures().get("riskyIp"));
        double deviceRiskScore = numberValue(featureSnapshot.getFeatures().get("deviceRiskScore"));
        List<RiskListMatch> blacklistMatches = riskListService.findActiveBlacklistMatches(command);
        boolean blacklistHit = !blacklistMatches.isEmpty() ||
                (command.getExt() != null && Boolean.TRUE.equals(command.getExt().get("blacklistHit")));

        if (blacklistHit) {
            RuleHit hit = createHit("BLACKLIST_HIT", "黑名单命中", 100D, 1, "BLOCK", "subjectId", command.getSubjectId());
            if (!blacklistMatches.isEmpty()) {
                RiskListMatch match = blacklistMatches.get(0);
                hit.getHitDetail().put("listSubjectType", match.getSubjectType());
                hit.getHitDetail().put("listSubjectValue", match.getSubjectValue());
                hit.getHitDetail().put("listReason", match.getReason());
            }
            hits.add(hit);
        }

        if (amount.compareTo(new BigDecimal("100000")) >= 0) {
            hits.add(createHit("LARGE_AMOUNT_BLOCK", "超大额交易", 60D, 2, "BLOCK", "amount", amount));
        }

        if (isNight && amount.compareTo(new BigDecimal("20000")) >= 0) {
            hits.add(createHit("NIGHT_LARGE_REVIEW", "夜间大额交易", 25D, 3, "REVIEW", "hour", command.getOccurTime() == null ? null : command.getOccurTime().getHour()));
        }

        if (!hasDevice) {
            hits.add(createHit("MISSING_DEVICE", "缺少设备标识", 15D, 4, "REVIEW", "deviceId", command.getDeviceId()));
        }

        if (riskyIp) {
            hits.add(createHit("RISK_IP", "风险IP命中", 30D, 2, "BLOCK", "ip", command.getIp()));
        }

        if (deviceRiskScore >= 90D) {
            hits.add(createHit("DEVICE_CRITICAL_RISK", "设备高危命中", 60D, 2, "BLOCK", "deviceRiskScore", deviceRiskScore));
        } else if (deviceRiskScore >= 70D) {
            hits.add(createHit("DEVICE_HIGH_RISK", "设备风险过高", 30D, 3, "REVIEW", "deviceRiskScore", deviceRiskScore));
        }

        return hits;
    }

    private RuleHit createHit(String code, String name, double score, int priority, String action, String key, Object value) {
        RuleHit hit = new RuleHit();
        hit.setRuleCode(code);
        hit.setRuleName(name);
        hit.setHit(true);
        hit.setScore(score);
        hit.setPriority(priority);
        hit.setActionCode(action);
        hit.getHitDetail().put(key, value);
        return hit;
    }

    private double numberValue(Object value) {
        return value instanceof Number ? ((Number) value).doubleValue() : 0D;
    }
}
