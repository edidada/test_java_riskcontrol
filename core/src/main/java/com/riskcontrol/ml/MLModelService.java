package com.riskcontrol.ml;

import java.util.List;

public interface MLModelService {

    MLModel trainModel(String name, String algorithm, List<TrainingData> trainingData);

    MLModel loadModel(String modelId);

    void saveModel(MLModel model);

    void deleteModel(String modelId);

    List<MLModel> getAllModels();

    List<MLModel> getModelsByType(String type);

    List<MLModel> getModelsByStatus(String status);

    Prediction predict(String modelId, List<Double> features);

    double predictScore(String modelId, List<Double> features);

    String predictLabel(String modelId, List<Double> features);

    void updateModel(MLModel model);

    void activateModel(String modelId);

    void deactivateModel(String modelId);

    double calculateAccuracy(String modelId, List<ValidationData> validationData);
}
