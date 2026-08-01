package com.riskcontrol.decision.service.impl;

import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.DeviceRiskAssessment;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

public class DeviceRiskServiceImplTest {

    @Test
    public void should_score_risky_device_and_behavior_locally() {
        DeviceRiskServiceImpl service = new DeviceRiskServiceImpl("LOCAL", "");
        DeviceRiskAssessment assessment = service.assess(command(true, true, 40, 4, 80, 3));

        Assert.assertEquals("LOCAL", assessment.getProvider());
        Assert.assertEquals("SUCCESS", assessment.getStatus());
        Assert.assertTrue(assessment.getRiskScore() >= 90D);
        Assert.assertTrue(assessment.getTrustScore() <= 10D);
    }

    @Test
    public void should_use_http_provider_response() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        server.expect(requestTo("http://device-risk.test/score"))
                .andExpect(method(org.springframework.http.HttpMethod.POST))
                .andRespond(withSuccess("{\"riskScore\":82,\"trustScore\":18,\"deviceLabel\":\"EMULATOR\"}", MediaType.APPLICATION_JSON));
        DeviceRiskServiceImpl service = new DeviceRiskServiceImpl(restTemplate, "HTTP", "http://device-risk.test/score");

        DeviceRiskAssessment assessment = service.assess(command(false, false, 100, 0, 0, 0));

        server.verify();
        Assert.assertEquals("HTTP", assessment.getProvider());
        Assert.assertEquals("SUCCESS", assessment.getStatus());
        Assert.assertEquals(82D, assessment.getRiskScore(), 0.001D);
        Assert.assertEquals("EMULATOR", assessment.getProfile().get("deviceLabel"));
    }

    @Test
    public void should_degrade_to_local_score_when_http_provider_fails() {
        DeviceRiskServiceImpl service = new DeviceRiskServiceImpl(new RestTemplate(), "HTTP", "http://127.0.0.1:1/unavailable");
        DeviceRiskAssessment assessment = service.assess(command(false, true, 100, 0, 0, 0));

        Assert.assertEquals("LOCAL_FALLBACK", assessment.getProvider());
        Assert.assertEquals("DEGRADED", assessment.getStatus());
        Assert.assertTrue(assessment.getRiskScore() >= 40D);
    }

    private DecisionCommand command(boolean rooted, boolean emulator, int integrityScore, int failedAttempts,
                                    int clickIntervalMs, int copyPasteCount) {
        DecisionCommand command = new DecisionCommand();
        command.setTenantId("tenant-a");
        command.setSubjectId("user-device-001");
        command.setDeviceId("device-device-001");
        Map<String, Object> deviceProfile = new HashMap<String, Object>();
        deviceProfile.put("rooted", rooted);
        deviceProfile.put("emulator", emulator);
        deviceProfile.put("integrityScore", integrityScore);
        Map<String, Object> behavior = new HashMap<String, Object>();
        behavior.put("failedAttempts", failedAttempts);
        behavior.put("clickIntervalMs", clickIntervalMs);
        behavior.put("copyPasteCount", copyPasteCount);
        command.getExt().put("deviceProfile", deviceProfile);
        command.getExt().put("behavior", behavior);
        return command;
    }
}
