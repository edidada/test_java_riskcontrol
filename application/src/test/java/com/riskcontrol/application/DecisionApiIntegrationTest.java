package com.riskcontrol.application;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:riskcontrol;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.filters=",
        "spring.datasource.validation-query=SELECT 1",
        "spring.sql.init.mode=always",
        "spring.sql.init.schema-locations=classpath:schema_v2.sql"
})
@AutoConfigureMockMvc
public class DecisionApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void should_evaluate_and_query_decision() throws Exception {
        String payload = "{"
                + "\"tenantId\":\"tenant-a\","
                + "\"partnerCode\":\"partner-a\","
                + "\"partnerRequestId\":\"req-1001\","
                + "\"sceneCode\":\"PAYMENT_PRE\","
                + "\"productCode\":\"AGG_PAY\","
                + "\"eventType\":\"PAYMENT\","
                + "\"subjectType\":\"USER\","
                + "\"subjectId\":\"user-1001\","
                + "\"accountId\":\"acc-1001\","
                + "\"orderId\":\"order-1001\","
                + "\"transactionId\":\"txn-1001\","
                + "\"amount\":120000.00,"
                + "\"currency\":\"CNY\","
                + "\"ip\":\"203.0.113.8\","
                + "\"deviceId\":\"\","
                + "\"occurTime\":\"2026-04-23T23:45:00+08:00\","
                + "\"ext\":{\"riskIp\":true}"
                + "}";

        MvcResult evaluateResult = mockMvc.perform(post("/api/v1/decisions/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Request-Id", "REQ-HEADER-001")
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.decision").value("BLOCK"))
                .andExpect(jsonPath("$.data.riskLevel").exists())
                .andExpect(jsonPath("$.data.hitRules").isArray())
                .andReturn();

        JSONObject response = JSON.parseObject(evaluateResult.getResponse().getContentAsString());
        String requestId = response.getJSONObject("data").getString("requestId");
        Assertions.assertNotNull(requestId);

        mockMvc.perform(get("/api/v1/decisions/{requestId}", requestId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId").value(requestId))
                .andExpect(jsonPath("$.data.decision").value("BLOCK"));

        MvcResult secondEvaluate = mockMvc.perform(post("/api/v1/decisions/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andReturn();

        JSONObject secondResponse = JSON.parseObject(secondEvaluate.getResponse().getContentAsString());
        Assertions.assertEquals(requestId, secondResponse.getJSONObject("data").getString("requestId"));
    }
}
