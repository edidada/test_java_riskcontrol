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
@RunWith(SpringRunner.class)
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
        Assert.assertNotNull(requestId);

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
        Assert.assertEquals(requestId, secondResponse.getJSONObject("data").getString("requestId"));
    }

    @Test
    public void should_batch_evaluate_and_expose_meta_interfaces() throws Exception {
        String payload = "{"
                + "\"items\":["
                + "{"
                + "\"tenantId\":\"tenant-a\","
                + "\"partnerCode\":\"partner-a\","
                + "\"partnerRequestId\":\"req-batch-1001\","
                + "\"sceneCode\":\"PAYMENT_PRE\","
                + "\"productCode\":\"AGG_PAY\","
                + "\"eventType\":\"PAYMENT\","
                + "\"subjectType\":\"USER\","
                + "\"subjectId\":\"user-batch-1001\","
                + "\"accountId\":\"acc-batch-1001\","
                + "\"orderId\":\"order-batch-1001\","
                + "\"transactionId\":\"txn-batch-1001\","
                + "\"amount\":2000.00,"
                + "\"currency\":\"CNY\","
                + "\"ip\":\"10.0.0.1\","
                + "\"deviceId\":\"device-batch-1\","
                + "\"occurTime\":\"2026-04-23T10:00:00+08:00\""
                + "},"
                + "{"
                + "\"tenantId\":\"tenant-a\","
                + "\"partnerCode\":\"partner-a\","
                + "\"partnerRequestId\":\"req-batch-1002\","
                + "\"sceneCode\":\"PAYMENT_PRE\","
                + "\"productCode\":\"AGG_PAY\","
                + "\"eventType\":\"PAYMENT\","
                + "\"subjectType\":\"USER\","
                + "\"subjectId\":\"user-batch-1002\","
                + "\"accountId\":\"acc-batch-1002\","
                + "\"orderId\":\"order-batch-1002\","
                + "\"transactionId\":\"txn-batch-1002\","
                + "\"amount\":120000.00,"
                + "\"currency\":\"CNY\","
                + "\"ip\":\"198.51.100.77\","
                + "\"deviceId\":\"\","
                + "\"occurTime\":\"2026-04-23T23:30:00+08:00\","
                + "\"ext\":{\"riskIp\":true}"
                + "}"
                + "]"
                + "}";

        mockMvc.perform(post("/api/v1/decisions/batch-evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalCount").value(2))
                .andExpect(jsonPath("$.data.passCount").value(1))
                .andExpect(jsonPath("$.data.blockCount").value(1))
                .andExpect(jsonPath("$.data.results[0].decision").value("PASS"))
                .andExpect(jsonPath("$.data.results[1].decision").value("BLOCK"));

        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("UP"))
                .andExpect(jsonPath("$.data.service").value("riskcontrol-application"));

        mockMvc.perform(get("/api/v1/meta/scenes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].sceneCode").value("PAYMENT_PRE"))
                .andExpect(jsonPath("$.data[4].sceneCode").value("AML_LARGE_TRANSACTION"));
    }

    @Test
    public void should_return_bad_request_for_invalid_batch() throws Exception {
        mockMvc.perform(post("/api/v1/decisions/batch-evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("batch items are required"));
    }
}
