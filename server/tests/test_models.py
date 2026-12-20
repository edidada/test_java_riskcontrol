import os

from riskcontrol.fraud_detection import (
    ARTIFACT_FILE,
    TORCH_WEIGHTS_FILE,
    FraudDetectionModel,
)
from riskcontrol.ml_classifier import CLASSIFIER_ARTIFACT, InterpretableClassifier


def test_artifacts_exist(trained_models):
    assert (trained_models / ARTIFACT_FILE).exists()
    assert (trained_models / CLASSIFIER_ARTIFACT).exists()
    assert (trained_models / "manifest.json").exists()


def test_fraud_model_loads_and_scores_higher_for_fraud(trained_models, normal_tx, fraud_tx):
    model = FraudDetectionModel(models_dir=str(trained_models))
    assert model.is_trained is True
    assert model.status == "SUCCESS"

    normal = model.predict(normal_tx)
    fraud = model.predict(fraud_tx)

    assert normal["status"] == "SUCCESS"
    assert fraud["status"] == "SUCCESS"
    assert 0.0 <= normal["fraud_probability"] <= 1.0
    assert 0.0 <= fraud["fraud_probability"] <= 1.0
    assert fraud["fraud_probability"] > normal["fraud_probability"] + 0.15
    assert fraud["fraud_probability"] >= fraud["threshold"]
    assert set(fraud["model_scores"]) == {
        "isolation_forest", "local_outlier_factor", "one_class_svm", "autoencoder",
    }
    assert all(0.0 <= score <= 1.0 for score in fraud["model_scores"].values())
    assert fraud["model_version"] != "rules-fallback"


def test_fraud_model_pyTorch_backend_when_available(trained_models, monkeypatch):
    from riskcontrol.fraud_detection import torch_available

    model = FraudDetectionModel(models_dir=str(trained_models))
    if torch_available():
        assert model.ae_backend == "torch"
        assert (trained_models / TORCH_WEIGHTS_FILE).exists()
        assert model.torch_model is not None
    else:  # pragma: no cover
        assert model.ae_backend == "sklearn"


def test_reloaded_model_matches_training_model(trained_models, fraud_tx):
    first = FraudDetectionModel(models_dir=str(trained_models)).predict(fraud_tx)
    second = FraudDetectionModel(models_dir=str(trained_models)).predict(fraud_tx)
    assert first["fraud_probability"] == second["fraud_probability"]
    assert first["model_scores"] == second["model_scores"]


def test_degraded_mode_without_artifact(tmp_path, fraud_tx):
    model = FraudDetectionModel(models_dir=str(tmp_path))
    assert model.is_trained is False
    assert model.status == "DEGRADED"
    result = model.predict(fraud_tx)
    assert result["status"] == "DEGRADED"
    assert result["model_version"] == "rules-fallback"
    assert 0.0 <= result["fraud_probability"] <= 1.0


def test_interpretable_classifier_predicts_and_explains(trained_models, normal_tx, fraud_tx):
    classifier = InterpretableClassifier(models_dir=str(trained_models))
    assert classifier.is_trained is True

    normal = classifier.predict(normal_tx)
    fraud = classifier.predict(fraud_tx)

    assert normal["probability"] < fraud["probability"]
    assert fraud["model"] in ("LOGISTIC_REGRESSION", "XGBOOST")
    assert fraud["explanation"]["method"] in ("linear_coefficients", "feature_importance_approx")
    assert len(fraud["explanation"]["top_features"]) == 5
    assert len(fraud["explanation"]["global_importance"]) == 10
    top = fraud["explanation"]["top_features"][0]
    assert set(top) == {"name", "contribution"}


def test_interpretable_classifier_degraded(tmp_path, fraud_tx):
    classifier = InterpretableClassifier(models_dir=str(tmp_path))
    assert classifier.is_trained is False
    result = classifier.predict(fraud_tx)
    assert result["status"] == "DEGRADED"
    assert result["model"] == "RULES_FALLBACK"


def test_training_csv_roundtrip(tmp_path, trained_models):
    import csv

    from riskcontrol.feature_schema import FEATURE_NAMES
    from riskcontrol.training import load_dataset_from_csv

    csv_path = tmp_path / "features.csv"
    with open(csv_path, "w", encoding="utf-8", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=list(FEATURE_NAMES) + ["label"])
        writer.writeheader()
        for label in (0, 1):
            for _ in range(3):
                row = {name: 0.1 for name in FEATURE_NAMES}
                row["label"] = label
                writer.writerow(row)
    X, y = load_dataset_from_csv(str(csv_path))
    assert X.shape == (6, len(FEATURE_NAMES))
    assert list(y) == [0, 0, 0, 1, 1, 1]
    assert os.path.getsize(csv_path) > 0