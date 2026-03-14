package com.riskcontrol.external;

import com.riskcontrol.external.dto.*;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Slf4j
@Component
public class ExternalRiskEngineClient {

    private final RestTemplate restTemplate;

    private final String nebulaserverUrl;

    private final String pythonServerUrl;

    public ExternalRiskEngineClient() {
        this.restTemplate = new RestTemplate();
        this.nebulaserverUrl = "http://localhost:8081";
        this.pythonServerUrl = "http://localhost:5000";
    }

    public NebulaDecision callNebulaEngine(NebulaEvent event) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<NebulaEvent> request = new HttpEntity<>(event, headers);

            ResponseEntity<NebulaDecision> response = restTemplate.postForEntity(
                    nebulaserverUrl + "/api/nebula/evaluate",
                    request,
                    NebulaDecision.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                log.info("Nebula engine response: eventId={}, decision={}, score={}",
                        response.getBody().getEventId(), response.getBody().getDecision(), response.getBody().getScore());
                return response.getBody();
            }
        } catch (Exception e) {
            log.error("Failed to call Nebula engine: {}", e.getMessage());
        }

        return null;
    }

    public PythonPrediction callPythonModel(PythonRequest request) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<PythonRequest> requestEntity = new HttpEntity<>(request, headers);

            ResponseEntity<PythonPrediction> response = restTemplate.postForEntity(
                    pythonServerUrl + "/api/predict",
                    requestEntity,
                    PythonPrediction.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                log.info("Python model response: label={}, score={}",
                        response.getBody().getLabel(), response.getBody().getScore());
                return response.getBody();
            }
        } catch (Exception e) {
            log.error("Failed to call Python model: {}", e.getMessage());
        }

        return null;
    }

    public PythonScore callPythonScoring(PythonScoringRequest request) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<PythonScoringRequest> requestEntity = new HttpEntity<>(request, headers);

            ResponseEntity<PythonScore> response = restTemplate.postForEntity(
                    pythonServerUrl + "/api/score",
                    requestEntity,
                    PythonScore.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                log.info("Python scoring response: totalScore={}, level={}",
                        response.getBody().getTotalScore(), response.getBody().getLevel());
                return response.getBody();
            }
        } catch (Exception e) {
            log.error("Failed to call Python scoring: {}", e.getMessage());
        }

        return null;
    }

    public PythonGraphResult callPythonGraph(PythonGraphRequest request) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<PythonGraphRequest> requestEntity = new HttpEntity<>(request, headers);

            ResponseEntity<PythonGraphResult> response = restTemplate.postForEntity(
                    pythonServerUrl + "/api/graph",
                    requestEntity,
                    PythonGraphResult.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                log.info("Python graph response: communities={}, anomalies={}",
                        response.getBody().getCommunities().size(), response.getBody().getAnomalies().size());
                return response.getBody();
            }
        } catch (Exception e) {
            log.error("Failed to call Python graph: {}", e.getMessage());
        }

        return null;
    }

    public FlinkDecision callFlinkCEP(FlinkEvent event) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<FlinkEvent> request = new HttpEntity<>(event, headers);

            ResponseEntity<FlinkDecision> response = restTemplate.postForEntity(
                    nebulaserverUrl + "/api/flink/cep",
                    request,
                    FlinkDecision.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                log.info("Flink CEP response: eventId={}, decision={}, pattern={}",
                        response.getBody().getEventId(), response.getBody().getDecision(), response.getBody().getPattern());
                return response.getBody();
            }
        } catch (Exception e) {
            log.error("Failed to call Flink CEP: {}", e.getMessage());
        }

        return null;
    }

    @Data
    public static class NebulaDecision {
        private String eventId;
        private String decision;
        private String reason;
        private Integer score;
        private List<String> triggeredRules;
        private List<String> actions;
        private Long executeTime;
    }

    @Data
    public static class NebulaEvent {
        private String eventId;
        private String userId;
        private String orderId;
        private Map<String, Object> variables;
        private Long timestamp;
    }

    @Data
    public static class PythonRequest {
        private String userId;
        private String orderId;
        private List<Double> features;
        private String modelVersion;
    }

    @Data
    public static class PythonPrediction {
        private String label;
        private Double score;
        private Map<String, Double> probabilities;
        private Long predictTime;
        private String modelVersion;
    }

    @Data
    public static class PythonScoringRequest {
        private String userId;
        private String orderId;
        private Double amount;
        private String ipAddress;
        private String deviceInfo;
        private Integer transactionFrequency;
        private Double latitude;
        private Double longitude;
    }

    @Data
    public static class PythonScore {
        private Integer totalScore;
        private String level;
        private String reason;
        private Map<String, Integer> scores;
        private Long calculateTime;
    }

    @Data
    public static class PythonGraphRequest {
        private String userId;
        private List<String> relatedUsers;
        private List<GraphEdge> edges;
        private Integer minCommunitySize;
        private Double minDensity;
    }

    @Data
    public static class GraphEdge {
        private String from;
        private String to;
        private Double weight;
    }

    @Data
    public static class PythonGraphResult {
        private List<Community> communities;
        private List<Anomaly> anomalies;
        private Long analyzeTime;
    }

    @Data
    public static class Community {
        private String id;
        private List<String> members;
        private Double density;
        private Double modularity;
    }

    @Data
    public static class Anomaly {
        private String id;
        private String type;
        private String nodeId;
        private String description;
        private Double score;
    }

    @Data
    public static class FlinkEvent {
        private String eventId;
        private String userId;
        private String orderId;
        private String eventType;
        private Double amount;
        private Long timestamp;
        private Map<String, String> metadata;
    }

    @Data
    public static class FlinkDecision {
        private String eventId;
        private String decision;
        private String pattern;
        private List<String> matchedRules;
        private Double riskScore;
        private Long analyzeTime;
    }
}
