package com.riskcontrol.decision.service.impl;

import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.DeviceRiskAssessment;
import com.riskcontrol.decision.service.DeviceRiskService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Service
public class DeviceRiskServiceImpl implements DeviceRiskService {

    private final RestTemplate restTemplate;
    private final String provider;
    private final String endpoint;

    @Autowired
    public DeviceRiskServiceImpl(@Value("${risk.device.provider:LOCAL}") String provider,
                                 @Value("${risk.device.http.endpoint:}") String endpoint) {
        this(new RestTemplate(), provider, endpoint);
    }

    DeviceRiskServiceImpl(RestTemplate restTemplate, String provider, String endpoint) {
        this.restTemplate = restTemplate;
        this.provider = provider;
        this.endpoint = endpoint;
    }

    @Override
    public DeviceRiskAssessment assess(DecisionCommand command) {
        if ("HTTP".equalsIgnoreCase(provider) && hasText(endpoint)) {
            try {
                return callRemoteProvider(command);
            } catch (RuntimeException ex) {
                DeviceRiskAssessment fallback = localAssessment(command);
                fallback.setProvider("LOCAL_FALLBACK");
                fallback.setStatus("DEGRADED");
                fallback.getProfile().put("providerError", ex.getClass().getSimpleName());
                return fallback;
            }
        }
        return localAssessment(command);
    }

    private DeviceRiskAssessment callRemoteProvider(DecisionCommand command) {
        Map<String, Object> payload = new HashMap<String, Object>();
        payload.put("tenantId", command.getTenantId());
        payload.put("subjectId", command.getSubjectId());
        payload.put("deviceId", command.getDeviceId());
        payload.put("ip", command.getIp());
        payload.put("deviceProfile", mapValue(command.getExt(), "deviceProfile"));
        payload.put("behavior", mapValue(command.getExt(), "behavior"));

        ResponseEntity<Map> response = restTemplate.exchange(endpoint, HttpMethod.POST, new HttpEntity<Map<String, Object>>(payload), Map.class);
        Map body = response.getBody();
        if (body == null || body.get("riskScore") == null) {
            throw new IllegalStateException("device risk provider returned no riskScore");
        }

        DeviceRiskAssessment assessment = new DeviceRiskAssessment();
        assessment.setRiskScore(numberValue(body.get("riskScore")));
        assessment.setTrustScore(body.get("trustScore") == null ? 100D - assessment.getRiskScore() : numberValue(body.get("trustScore")));
        assessment.setProvider("HTTP");
        assessment.setStatus("SUCCESS");
        Map<String, Object> profile = new HashMap<String, Object>();
        for (Object key : body.keySet()) {
            profile.put(String.valueOf(key), body.get(key));
        }
        assessment.setProfile(profile);
        return assessment;
    }

    private DeviceRiskAssessment localAssessment(DecisionCommand command) {
        Map<String, Object> deviceProfile = mapValue(command.getExt(), "deviceProfile");
        Map<String, Object> behavior = mapValue(command.getExt(), "behavior");
        double riskScore = hasText(command.getDeviceId()) ? 5D : 35D;
        if (booleanValue(deviceProfile.get("rooted"))) {
            riskScore += 35D;
        }
        if (booleanValue(deviceProfile.get("emulator"))) {
            riskScore += 40D;
        }
        if (numberValue(deviceProfile.get("integrityScore")) > 0D && numberValue(deviceProfile.get("integrityScore")) < 60D) {
            riskScore += 20D;
        }
        if (numberValue(behavior.get("failedAttempts")) >= 3D) {
            riskScore += 20D;
        }
        if (numberValue(behavior.get("clickIntervalMs")) > 0D && numberValue(behavior.get("clickIntervalMs")) < 150D) {
            riskScore += 20D;
        }
        if (numberValue(behavior.get("copyPasteCount")) >= 3D) {
            riskScore += 10D;
        }
        riskScore = Math.min(100D, riskScore);

        DeviceRiskAssessment assessment = new DeviceRiskAssessment();
        assessment.setRiskScore(riskScore);
        assessment.setTrustScore(100D - riskScore);
        assessment.setProvider("LOCAL");
        assessment.setStatus("SUCCESS");
        assessment.getProfile().put("deviceType", deviceProfile.get("deviceType"));
        assessment.getProfile().put("sdkVersion", deviceProfile.get("sdkVersion"));
        assessment.getProfile().put("rooted", booleanValue(deviceProfile.get("rooted")));
        assessment.getProfile().put("emulator", booleanValue(deviceProfile.get("emulator")));
        assessment.getProfile().put("integrityScore", numberValue(deviceProfile.get("integrityScore")));
        assessment.getProfile().put("failedAttempts", numberValue(behavior.get("failedAttempts")));
        assessment.getProfile().put("clickIntervalMs", numberValue(behavior.get("clickIntervalMs")));
        assessment.getProfile().put("copyPasteCount", numberValue(behavior.get("copyPasteCount")));
        return assessment;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> mapValue(Map<String, Object> ext, String key) {
        if (ext == null || !(ext.get(key) instanceof Map)) {
            return Collections.emptyMap();
        }
        return (Map<String, Object>) ext.get(key);
    }

    private boolean booleanValue(Object value) {
        return value instanceof Boolean && (Boolean) value;
    }

    private double numberValue(Object value) {
        return value instanceof Number ? ((Number) value).doubleValue() : 0D;
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
