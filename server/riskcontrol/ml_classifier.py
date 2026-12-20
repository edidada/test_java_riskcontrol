"""Supervised interpretable classifier for risk decisions (offline trained).

Default model is logistic regression (regulatory friendly). XGBoost is optional
and only used when explicitly requested at training time and installed.
Both are trained by ``train.py`` and loaded from ``models/classifier.joblib``;
no synthetic training happens at request time.
"""

import logging
import os
import time

import joblib
import numpy as np
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import roc_auc_score
from sklearn.preprocessing import StandardScaler

from .feature_engineering import FeatureEngineering
from .feature_schema import FEATURE_NAMES, FEATURE_VERSION

logger = logging.getLogger(__name__)

CLASSIFIER_ARTIFACT = "classifier.joblib"


class InterpretableClassifier:
    """Loads a trained classifier artifact and explains each prediction."""

    def __init__(self, models_dir=None, feature_engineering=None):
        self.models_dir = models_dir or os.getenv("RISKCONTROL_MODELS_DIR", "models")
        self.feature_engineering = feature_engineering or FeatureEngineering()
        self.feature_names = list(FEATURE_NAMES)
        self.model_type = "rules_fallback"
        self.model_version = "rules-fallback"
        self.threshold = 0.5
        self.scaler = None
        self.model = None
        self.is_trained = False
        self.status = "DEGRADED"
        self.load_error = None
        self.load_models()

    def load_models(self):
        path = os.path.join(self.models_dir, CLASSIFIER_ARTIFACT)
        if not os.path.exists(path):
            logger.warning("Classifier artifact not found at %s; running in DEGRADED rules mode", path)
            return False
        try:
            artifact = joblib.load(path)
            if artifact.get("feature_names") != self.feature_names:
                raise ValueError("artifact feature schema mismatch")
            self.scaler = artifact["scaler"]
            self.model = artifact["model"]
            self.model_type = artifact.get("model_type", "logistic_regression")
            self.model_version = artifact.get("model_version", "classifier-v2")
            self.threshold = float(artifact.get("threshold", 0.5))
            self.is_trained = True
            self.status = "SUCCESS"
            self.load_error = None
            logger.info("Loaded classifier version=%s type=%s", self.model_version, self.model_type)
            return True
        except Exception as exc:
            self.is_trained = False
            self.status = "DEGRADED"
            self.load_error = "%s: %s" % (type(exc).__name__, exc)
            logger.error("Failed to load classifier: %s", self.load_error)
            return False

    def predict(self, data):
        data = data or {}
        features = self.feature_engineering.extract_transaction_features(data)
        vector = self.feature_engineering.extract_feature_vector(data)

        if not self.is_trained:
            probability = self._rule_probability(features)
            return self._response(
                data, probability, "RULES_FALLBACK",
                {
                    "method": "rules",
                    "top_features": [],
                    "global_importance": [],
                },
                status="DEGRADED",
            )

        X_scaled = self.scaler.transform(vector)
        if hasattr(self.model, "predict_proba"):
            probability = float(self.model.predict_proba(X_scaled)[0][1])
        else:  # pragma: no cover - defensive
            probability = float(self.model.predict(X_scaled)[0])

        explanation = self._explain(X_scaled, vector)
        return self._response(data, probability, self.model_type.upper(), explanation, status=self.status)

    def _response(self, data, probability, model_name, explanation, status):
        return {
            "transaction_id": data.get("transaction_id", ""),
            "is_fraud": bool(probability >= self.threshold),
            "probability": round(float(probability), 4),
            "threshold": round(self.threshold, 4),
            "model": model_name,
            "model_version": self.model_version,
            "status": status,
            "explanation": explanation,
            "timestamp": int(time.time() * 1000),
        }

    def _explain(self, X_scaled, x_raw):
        if self.model_type == "xgboost":
            importances = np.asarray(getattr(self.model, "feature_importances_", np.zeros(X_scaled.shape[1])), dtype=float)
            contributions = importances * x_raw.flatten()
            global_importance = [
                {"name": self.feature_names[i], "weight": float(importances[i])}
                for i in range(len(self.feature_names))
            ]
            method = "feature_importance_approx"
        else:
            coef = np.asarray(self.model.coef_[0], dtype=float)
            contributions = coef * X_scaled.flatten()
            global_importance = [
                {"name": self.feature_names[i], "weight": float(coef[i])}
                for i in range(len(self.feature_names))
            ]
            method = "linear_coefficients"

        order = np.argsort(-np.abs(contributions))[:5]
        top_features = [
            {"name": self.feature_names[int(i)], "contribution": round(float(contributions[int(i)]), 6)}
            for i in order
        ]
        return {"method": method, "top_features": top_features, "global_importance": global_importance}

    def _rule_probability(self, features):
        risk = 0.1
        risk += min(max(float(features.get("amount_percentile", 0.0)), 0.0), 1.0) * 0.35
        risk += 0.15 if features.get("is_night") else 0.0
        risk += 0.2 if features.get("is_emulator") else 0.0
        risk += min(max(float(features.get("location_change", 0.0)), 0.0) / 500.0, 1.0) * 0.2
        risk += min(max(float(features.get("frequency_ratio", 0.0)), 0.0), 1.0) * 0.15
        risk += min(max(float(features.get("device_risk", 0.2)) - 0.2, 0.0), 1.0) * 0.2
        risk += min(max(float(features.get("velocity", 0.0)), 0.0), 1.0) * 0.15
        return float(min(risk, 1.0))


def train_interpretable_classifier(
    feature_matrix,
    labels,
    models_dir="models",
    model_type="logistic_regression",
    seed=42,
    model_version=None,
    test_ratio=0.2,
):
    """Fit a supervised classifier on extracted features and save the artifact."""
    X = np.asarray(feature_matrix, dtype=np.float64)
    y = np.asarray(labels).astype(int)
    if X.ndim != 2 or X.shape[1] != len(FEATURE_NAMES):
        raise ValueError("feature_matrix must have shape (n, %d)" % len(FEATURE_NAMES))
    if X.shape[0] != y.shape[0]:
        raise ValueError("feature_matrix and labels length mismatch")
    if len(np.unique(y)) < 2:
        raise ValueError("labels must contain both classes")

    os.makedirs(models_dir, exist_ok=True)
    scaler = StandardScaler().fit(X)
    X_scaled = scaler.transform(X)

    if model_type == "xgboost":
        from xgboost import XGBClassifier

        model = XGBClassifier(
            n_estimators=80,
            max_depth=4,
            learning_rate=0.1,
            subsample=0.8,
            colsample_bytree=0.8,
            reg_lambda=1.0,
            objective="binary:logistic",
            eval_metric="logloss",
            random_state=seed,
            verbosity=0,
        )
    else:
        model_type = "logistic_regression"
        model = LogisticRegression(max_iter=500, solver="liblinear", random_state=seed)

    # Deterministic, stratified-ish holdout for reporting metrics.
    rng = np.random.RandomState(seed)
    order = rng.permutation(X.shape[0])
    split = max(1, int(X.shape[0] * (1 - test_ratio)))
    if X.shape[0] >= 50:
        train_idx, test_idx = order[:split], order[split:]
    else:
        train_idx, test_idx = order, order

    model.fit(X_scaled[train_idx], y[train_idx])
    metrics = {}
    try:
        probe = X_scaled[test_idx]
        if len(np.unique(y[train_idx])) >= 2:
            proba = model.predict_proba(probe)[:, 1]
            metrics["holdout_auc"] = float(roc_auc_score(y[test_idx], proba)) if len(np.unique(y[test_idx])) >= 2 else None
            metrics["holdout_accuracy"] = float(np.mean((proba >= 0.5).astype(int) == y[test_idx]))
    except Exception as exc:  # metrics are informational only
        logger.warning("Failed to compute classifier metrics: %s", exc)

    # Refit on all rows so the shipped model uses every labelled sample.
    model.fit(X_scaled, y)

    artifact = {
        "artifact_type": "interpretable_classifier",
        "feature_names": list(FEATURE_NAMES),
        "feature_version": FEATURE_VERSION,
        "model_type": model_type,
        "model_version": model_version or ("classifier-%s-v2" % model_type),
        "threshold": 0.5,
        "scaler": scaler,
        "model": model,
        "metrics": metrics,
        "training_samples": int(X.shape[0]),
    }
    joblib.dump(artifact, os.path.join(models_dir, CLASSIFIER_ARTIFACT))
    classifier = InterpretableClassifier(models_dir=models_dir)
    logger.info("Trained classifier version=%s metrics=%s", artifact["model_version"], metrics)
    return classifier