package com.riskcontrol.decision.service.impl;

import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.DeviceRiskAssessment;
import com.riskcontrol.decision.model.FeatureSnapshot;
import com.riskcontrol.decision.service.DeviceRiskService;
import com.riskcontrol.decision.service.FeatureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Service
public class HeuristicFeatureService implements FeatureService {

    private final DeviceRiskService deviceRiskService;

    public HeuristicFeatureService() {
        this(new DeviceRiskServiceImpl("LOCAL", ""));
    }

    @Autowired
    public HeuristicFeatureService(DeviceRiskService deviceRiskService) {
        this.deviceRiskService = deviceRiskService;
    }

    @Override
    public FeatureSnapshot buildSnapshot(DecisionCommand command) {
        FeatureSnapshot snapshot = new FeatureSnapshot();
        snapshot.setFeatureVersion("online-v1");

        BigDecimal amount = command.getAmount() == null ? BigDecimal.ZERO : command.getAmount();
        OffsetDateTime occurTime = command.getOccurTime() == null ? OffsetDateTime.now() : command.getOccurTime();
        boolean isNight = occurTime.getHour() < 6 || occurTime.getHour() >= 22;
        boolean hasDevice = command.getDeviceId() != null && !command.getDeviceId().trim().isEmpty();
        boolean riskyIp = isRiskyIp(command.getIp(), command.getExt());
        DeviceRiskAssessment deviceRisk = deviceRiskService.assess(command);

        snapshot.getFeatures().put("amount", amount);
        snapshot.getFeatures().put("isNight", isNight);
        snapshot.getFeatures().put("hasDevice", hasDevice);
        snapshot.getFeatures().put("riskyIp", riskyIp);
        snapshot.getFeatures().put("amountBucket", classifyAmount(amount));
        snapshot.getFeatures().put("sceneCode", command.getSceneCode());
        snapshot.getFeatures().put("deviceRiskScore", deviceRisk.getRiskScore());
        snapshot.getFeatures().put("deviceTrustScore", deviceRisk.getTrustScore());
        snapshot.getFeatures().put("deviceRiskProvider", deviceRisk.getProvider());
        snapshot.getFeatures().put("deviceRiskStatus", deviceRisk.getStatus());
        snapshot.getFeatures().put("deviceProfile", deviceRisk.getProfile());

        return snapshot;
    }

    private boolean isRiskyIp(String ip, java.util.Map<String, Object> ext) {
        if (ext != null && Boolean.TRUE.equals(ext.get("riskIp"))) {
            return true;
        }
        return ip != null && (ip.startsWith("203.") || ip.startsWith("198.51."));
    }

    private String classifyAmount(BigDecimal amount) {
        if (amount.compareTo(new BigDecimal("100000")) >= 0) {
            return "LARGE";
        }
        if (amount.compareTo(new BigDecimal("20000")) >= 0) {
            return "MEDIUM";
        }
        return "SMALL";
    }
}
