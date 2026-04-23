package com.riskcontrol.application;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:riskcontrol_ops;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.filters=",
        "spring.datasource.validation-query=SELECT 1",
        "spring.sql.init.mode=always",
        "spring.sql.init.schema-locations=classpath:schema_v2.sql"
})
@AutoConfigureMockMvc
@RunWith(SpringRunner.class)
public class RiskOpsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void should_create_alert_case_and_feedback_flow() throws Exception {
        String payload = "{"
                + "\"tenantId\":\"tenant-b\","
                + "\"partnerCode\":\"partner-b\","
                + "\"partnerRequestId\":\"req-2001\","
                + "\"sceneCode\":\"PAYMENT_PRE\","
                + "\"productCode\":\"AGG_PAY\","
                + "\"eventType\":\"PAYMENT\","
                + "\"subjectType\":\"USER\","
                + "\"subjectId\":\"user-2001\","
                + "\"accountId\":\"acc-2001\","
                + "\"orderId\":\"order-2001\","
                + "\"transactionId\":\"txn-2001\","
                + "\"amount\":88000.00,"
                + "\"currency\":\"CNY\","
                + "\"ip\":\"198.51.100.10\","
                + "\"deviceId\":\"\","
                + "\"occurTime\":\"2026-04-23T01:00:00+08:00\","
                + "\"ext\":{\"riskIp\":true}"
                + "}";

        MvcResult decisionResult = mockMvc.perform(post("/api/v1/decisions/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Request-Id", "REQ-OPS-001")
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.decision").value("BLOCK"))
                .andReturn();

        JSONObject decisionJson = JSON.parseObject(decisionResult.getResponse().getContentAsString());
        String requestId = decisionJson.getJSONObject("data").getString("requestId");
        Assert.assertNotNull(requestId);

        MvcResult alertResult = mockMvc.perform(get("/api/v1/alerts").param("requestId", requestId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.data[0].alertStatus").value("NEW"))
                .andReturn();

        JSONObject alertJson = JSON.parseObject(alertResult.getResponse().getContentAsString());
        String alertId = alertJson.getJSONObject("data").getJSONArray("data").getJSONObject(0).getString("alertId");
        Assert.assertNotNull(alertId);

        MvcResult caseResult = mockMvc.perform(get("/api/v1/cases").param("requestId", requestId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.data[0].caseStatus").value("NEW"))
                .andReturn();

        JSONObject caseJson = JSON.parseObject(caseResult.getResponse().getContentAsString());
        String caseId = caseJson.getJSONObject("data").getJSONArray("data").getJSONObject(0).getString("caseId");
        Assert.assertNotNull(caseId);

        String assignPayload = "{"
                + "\"assignee\":\"reviewer-1\","
                + "\"operatorId\":\"manager-1\","
                + "\"comment\":\"assign for manual review\""
                + "}";

        mockMvc.perform(post("/api/v1/cases/{caseId}/assign", caseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(assignPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.caseStatus").value("ASSIGNED"))
                .andExpect(jsonPath("$.data.assignee").value("reviewer-1"));

        String reviewPayload = "{"
                + "\"operatorId\":\"reviewer-1\","
                + "\"reviewResult\":\"CONFIRMED_FRAUD\","
                + "\"reviewComment\":\"confirmed by analyst\","
                + "\"labelType\":\"FRAUD\","
                + "\"labelValue\":\"POSITIVE\""
                + "}";

        mockMvc.perform(post("/api/v1/cases/{caseId}/review", caseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reviewPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.caseStatus").value("REVIEWED"))
                .andExpect(jsonPath("$.data.logs").isArray());

        mockMvc.perform(get("/api/v1/alerts/{alertId}", alertId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.alertStatus").value("HANDLED"));

        String feedbackPayload = "{"
                + "\"requestId\":\"" + requestId + "\","
                + "\"caseId\":\"" + caseId + "\","
                + "\"labelType\":\"FRAUD\","
                + "\"labelValue\":\"CONFIRMED\","
                + "\"source\":\"PARTNER_CALLBACK\","
                + "\"feedbackTime\":\"2026-04-23T02:00:00+08:00\""
                + "}";

        mockMvc.perform(post("/api/v1/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(feedbackPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.source").value("PARTNER_CALLBACK"));

        mockMvc.perform(get("/api/v1/feedback").param("caseId", caseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(2))
                .andExpect(jsonPath("$.data.data[0].caseId").value(caseId));
    }
}
