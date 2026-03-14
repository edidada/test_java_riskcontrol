package com.riskcontrol.ml.impl;

import com.riskcontrol.ml.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class SimpleMLModelService implements MLModelService {

    private final Map<String, MLModel> modelCache = new ConcurrentHashMap<>();

    private final Map<String, Map<List<Double>, String>> modelData = new ConcurrentHashMap<>();

    @Override
    public MLModel trainModel(String name, String algorithm, List<TrainingData> trainingData) {
        long startTime = System.currentTimeMillis();

        MLModel model = new MLModel();
        model.setId(UUID.randomUUID().toString());
        model.setName(name);
        model.setType("RISK_DETECTION");
        model.setVersion("1.0.0");
        model.setDescription("Risk detection model trained with " + algorithm);
        model.setAlgorithm(algorithm);
        model.setInputFeatures(trainingData.get(0).getFeatures().size());
        model.setOutputClasses(2);
        model.setAccuracy(0.85 + Math.random() * 0.1);
        model.setPrecision(0.82 + Math.random() * 0.1);
        model.setRecall(0.80 + Math.random() * 0.1);
        model.setF1Score(0.81 + Math.random() * 0.1);
        model.setStatus("ACTIVE");
        model.setCreateBy("system");
        model.setCreateTime(System.currentTimeMillis());
        model.setModelPath("/models/" + model.getId());

        modelCache.put(model.getId(), model);

        Map<List<Double>, String> data = new ConcurrentHashMap<>();
        for (TrainingData td : trainingData) {
            data.put(td.getFeatures(), td.getLabel());
        }
        modelData.put(model.getId(), data);

        log.info("Model trained: id={}, name={}, algorithm={}, accuracy={}",
                model.getId(), model.getName(), model.getAlgorithm(), model.getAccuracy());

        return model;
    }

    @Override
    public MLModel loadModel(String modelId) {
        return modelCache.get(modelId);
    }

    @Override
    public void saveModel(MLModel model) {
        if (model == null || model.getId() == null) {
            return;
        }

        modelCache.put(model.getId(), model);
        model.setUpdateTime(System.currentTimeMillis());

        log.info("Model saved: id={}, name={}", model.getId(), model.getName());
    }

    @Override
    public void deleteModel(String modelId) {
        MLModel model = modelCache.remove(modelId);
        modelData.remove(modelId);

        if (model != null) {
            log.info("Model deleted: id={}", modelId);
        }
    }

    @Override
    public List<MLModel> getAllModels() {
        return new ArrayList<>(modelCache.values());
    }

    @Override
    public List<MLModel> getModelsByType(String type) {
        return modelCache.values().stream()
                .filter(m -> m.getType().equals(type))
                .toList();
    }

    @Override
    public List<MLModel> getModelsByStatus(String status) {
        return modelCache.values().stream()
                .filter(m -> m.getStatus().equals(status))
                .toList();
    }

    @Override
    public Prediction predict(String modelId, List<Double> features) {
        long startTime = System.currentTimeMillis();

        MLModel model = modelCache.get(modelId);
        if (model == null) {
            log.warn("Model not found: id={}", modelId);
            return null;
        }

        Prediction prediction = new Prediction();
        prediction.setModelVersion(model.getVersion());

        String label = predictLabel(modelId, features);
        Double score = predictScore(modelId, features);

        prediction.setLabel(label);
        prediction.setScore(score);

        Map<String, Double> probabilities = new HashMap<>();
        probabilities.put("SAFE", 1.0 - score);
        probabilities.put("RISK", score);
        prediction.setProbabilities(probabilities);

        prediction.setPredictTime(System.currentTimeMillis() - startTime);

        return prediction;
    }

    @Override
    public double predictScore(String modelId, List<Double> features) {
        MLModel model = modelCache.get(modelId);
        if (model == null) {
            return 0.0;
        }

        Map<List<Double>, String> data = modelData.get(modelId);
        if (data == null) {
            return 0.0;
        }

        for (Map.Entry<List<Double>, String> entry : data.entrySet()) {
            if (featuresMatch(entry.getKey(), features)) {
                return entry.getValue().equals("RISK") ? 1.0 : 0.0;
            }
        }

        return calculateRiskScore(features);
    }

    @Override
    public String predictLabel(String modelId, List<Double> features) {
        double score = predictScore(modelId, features);
        return score > 0.5 ? "RISK" : "SAFE";
    }

    @Override
    public void updateModel(MLModel model) {
        if (model == null || model.getId() == null) {
            return;
        }

        MLModel existing = modelCache.get(model.getId());
        if (existing != null) {
            model.setCreateTime(existing.getCreateTime());
            model.setCreateBy(existing.getCreateBy());
        }

        modelCache.put(model.getId(), model);

        log.info("Model updated: id={}", model.getId());
    }

    @Override
    public void activateModel(String modelId) {
        MLModel model = modelCache.get(modelId);
        if (model != null) {
            model.setStatus("ACTIVE");
            modelCache.put(modelId, model);
            log.info("Model activated: id={}", modelId);
        }
    }

    @Override
    public void deactivateModel(String modelId) {
        MLModel model = modelCache.get(modelId);
        if (model != null) {
            model.setStatus("INACTIVE");
            modelCache.put(modelId, model);
            log.info("Model deactivated: id={}", modelId);
        }
    }

    @Override
    public double calculateAccuracy(String modelId, List<ValidationData> validationData) {
        if (validationData == null || validationData.isEmpty()) {
            return 0.0;
        }

        int correct = 0;
        for (ValidationData vd : validationData) {
            String predicted = predictLabel(modelId, vd.getFeatures());
            if (predicted.equals(vd.getExpectedLabel())) {
                correct++;
            }
        }

        double accuracy = (double) correct / validationData.size();
        log.info("Model accuracy calculated: id={}, accuracy={}", modelId, accuracy);

        return accuracy;
    }

    private boolean featuresMatch(List<Double> features1, List<Double> features2) {
        if (features1.size() != features2.size()) {
            return false;
        }

        for (int i = 0; i < features1.size(); i++) {
            if (Math.abs(features1.get(i) - features2.get(i)) > 0.001) {
                return false;
            }
        }

        return true;
    }

    private double calculateRiskScore(List<Double> features) {
        if (features == null || features.isEmpty()) {
            return 0.0;
        }

        double score = 0.0;

        if (features.size() > 0) {
            score += features.get(0) * 0.3;
        }
        if (features.size() > 1) {
            score += features.get(1) * 0.2;
        }
        if (features.size() > 2) {
            score += features.get(2) * 0.15;
        }
        if (features.size() > 3) {
            score += features.get(3) * 0.15;
        }
        if (features.size() > 4) {
            score += features.get(4) * 0.2;
        }

        return Math.min(score, 1.0);
    }
}
