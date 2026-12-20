"""Fraud detection ensemble with offline-trained artifacts and PyTorch autoencoder.

Design notes
------------
* The service never trains at import/startup time. ``train.py`` builds the
  artifacts under ``models/`` and :class:`FraudDetectionModel` only loads them.
* All risk scores follow one convention: ``risk ∈ [0, 1]``, **higher = more
  risky**. Unsupervised anomaly models output ``-decision_function`` (lower
  decision_function means more anomalous); the autoencoder outputs the
  reconstruction error. Both are normalised by bounds stored at training time.
* PyTorch is the default autoencoder backend. If torch is unavailable the
  trainer falls back to scikit-learn ``MLPRegressor`` and records that in the
  artifact.
"""

import json
import logging
import os
import time
from datetime import datetime, timezone

import joblib
import numpy as np
from sklearn.ensemble import IsolationForest
from sklearn.neighbors import LocalOutlierFactor
from sklearn.neural_network import MLPRegressor
from sklearn.preprocessing import StandardScaler
from sklearn.svm import OneClassSVM

from .feature_engineering import FeatureEngineering
from .feature_schema import FEATURE_NAMES, FEATURE_VERSION

logger = logging.getLogger(__name__)

ARTIFACT_FILE = "fraud_detection.joblib"
TORCH_WEIGHTS_FILE = "autoencoder_torch.pth"
MANIFEST_FILE = "manifest.json"
ENSEMBLE_WEIGHTS = {
    "isolation_forest": 0.25,
    "local_outlier_factor": 0.25,
    "one_class_svm": 0.25,
    "autoencoder": 0.25,
}
AE_HIDDEN_DIMS = (64, 32, 16)
DEFAULT_EPOCHS = 40
DEFAULT_BATCH_SIZE = 32
DECISION_THRESHOLD_FLOOR = 0.5


def torch_available():
    try:
        import torch  # noqa: F401

        return True
    except Exception:  # pragma: no cover - environment dependent
        return False


if torch_available():
    import torch
    import torch.nn as nn
    from torch.utils.data import DataLoader, TensorDataset

    class AutoencoderPyTorch(nn.Module):
        """Symmetric MLP autoencoder (input_dim -> 64 -> 32 -> 16 -> 32 -> 64 -> input_dim)."""

        def __init__(self, input_dim=len(FEATURE_NAMES)):
            super(AutoencoderPyTorch, self).__init__()
            h1, h2, h3 = AE_HIDDEN_DIMS
            self.encoder = nn.Sequential(
                nn.Linear(input_dim, h1),
                nn.ReLU(),
                nn.Linear(h1, h2),
                nn.ReLU(),
                nn.Linear(h2, h3),
                nn.ReLU(),
            )
            self.decoder = nn.Sequential(
                nn.Linear(h3, h2),
                nn.ReLU(),
                nn.Linear(h2, h1),
                nn.ReLU(),
                nn.Linear(h1, input_dim),
            )

        def forward(self, x):
            return self.decoder(self.encoder(x))

else:  # pragma: no cover - environment dependent
    torch = None
    nn = None
    DataLoader = None
    TensorDataset = None
    AutoencoderPyTorch = None


def _sigmoid_free_clip(value, low, high):
    span = high - low
    if span <= 1e-9:
        return 0.0
    return float(min(max((value - low) / span, 0.0), 1.0))


def train_fraud_model(
    feature_matrix,
    labels=None,
    models_dir="models",
    backend="torch",
    seed=42,
    epochs=DEFAULT_EPOCHS,
    model_version=None,
):
    """Fit the unsupervised fraud ensemble and save artifacts.

    :param feature_matrix: array-like of shape (n_samples, len(FEATURE_NAMES))
        produced by ``FeatureEngineering.extract_feature_vector``.
    :param labels: optional 0/1 array. Unsupervised models are fitted on the
        normal rows only when labels are provided.
    """
    X = np.asarray(feature_matrix, dtype=np.float64)
    if X.ndim != 2 or X.shape[1] != len(FEATURE_NAMES):
        raise ValueError("feature_matrix must have shape (n, %d)" % len(FEATURE_NAMES))
    if X.shape[0] < 20:
        raise ValueError("need at least 20 samples to train the fraud model")

    y = None if labels is None else np.asarray(labels).astype(int)
    fit_mask = np.ones(X.shape[0], dtype=bool) if y is None else (y == 0)
    if fit_mask.sum() < 10:
        fit_mask = np.ones(X.shape[0], dtype=bool)

    os.makedirs(models_dir, exist_ok=True)
    scaler = StandardScaler().fit(X[fit_mask])
    X_fit = scaler.transform(X[fit_mask])
    X_all = scaler.transform(X)

    isolation_forest = IsolationForest(
        n_estimators=100, contamination=0.05, max_samples=min(256, X_fit.shape[0]), random_state=seed, n_jobs=-1
    ).fit(X_fit)
    lof = LocalOutlierFactor(n_neighbors=min(20, max(2, X_fit.shape[0] - 1)), contamination=0.05, novelty=True, n_jobs=-1).fit(X_fit)
    ocsvm = OneClassSVM(kernel="rbf", nu=0.05, gamma="scale").fit(X_fit)

    score_bounds = {
        "isolation_forest": _risk_bounds(-isolation_forest.decision_function(X_fit)),
        "local_outlier_factor": _risk_bounds(-lof.decision_function(X_fit)),
        "one_class_svm": _risk_bounds(-ocsvm.decision_function(X_fit)),
    }

    ae_backend = backend
    sklearn_ae = None
    torch_state_path = os.path.join(models_dir, TORCH_WEIGHTS_FILE)
    torch_model = None
    if ae_backend == "torch" and not torch_available():
        logger.warning("PyTorch backend requested but torch is not installed; falling back to sklearn MLPRegressor")
        ae_backend = "sklearn"

    if ae_backend == "torch":
        torch.manual_seed(seed)
        torch_model = AutoencoderPyTorch(input_dim=X.shape[1])
        optimizer = torch.optim.Adam(torch_model.parameters(), lr=0.001)
        criterion = torch.nn.MSELoss()
        tensor = torch.FloatTensor(X_fit)
        generator = torch.Generator().manual_seed(seed)
        loader = DataLoader(
            TensorDataset(tensor, tensor),
            batch_size=min(DEFAULT_BATCH_SIZE, X_fit.shape[0]),
            shuffle=True,
            generator=generator,
        )
        torch_model.train()
        for _ in range(epochs):
            for batch_x, batch_y in loader:
                optimizer.zero_grad()
                loss = criterion(torch_model(batch_x), batch_y)
                loss.backward()
                optimizer.step()
        errors = _torch_reconstruction_errors(torch_model, X_fit)
        torch.save(torch_model.state_dict(), torch_state_path)
    else:
        sklearn_ae = MLPRegressor(
            hidden_layer_sizes=(64, 32, 16, 32, 64),
            activation="relu",
            solver="adam",
            max_iter=300,
            random_state=seed,
        ).fit(X_fit, X_fit)
        reconstructed = sklearn_ae.predict(X_fit)
        errors = np.mean((X_fit - reconstructed) ** 2, axis=1)
        ae_backend = "sklearn"

    ae_error_bound_high = float(np.quantile(errors, 0.995))
    ae_error_bound_low = float(np.quantile(errors, 0.5))
    if ae_error_bound_high - ae_error_bound_low <= 1e-9:
        ae_error_bound_high = ae_error_bound_low + 1e-9
    score_bounds["autoencoder"] = [ae_error_bound_low, ae_error_bound_high]

    artifact = {
        "artifact_type": "fraud_detection",
        "feature_names": list(FEATURE_NAMES),
        "feature_version": FEATURE_VERSION,
        "model_version": model_version or "fraud-ensemble-v2",
        "trained_at": datetime.now(timezone.utc).isoformat(),
        "seed": seed,
        "ae_backend": ae_backend,
        "ae_torch_weights": TORCH_WEIGHTS_FILE if ae_backend == "torch" else None,
        "ae_hidden_dims": list(AE_HIDDEN_DIMS),
        "scaler": scaler,
        "isolation_forest": isolation_forest,
        "local_outlier_factor": lof,
        "one_class_svm": ocsvm,
        "sklearn_autoencoder": sklearn_ae,
        "score_bounds": score_bounds,
        "ensemble_weights": dict(ENSEMBLE_WEIGHTS),
        "training_samples": int(X.shape[0]),
        "training_fit_samples": int(fit_mask.sum()),
    }

    model = FraudDetectionModel(models_dir=models_dir, backend=ae_backend, auto_load=False)
    model._apply_artifact(artifact)
    model.is_trained = True
    model.status = "SUCCESS"
    if torch_model is not None:
        model.torch_model = AutoencoderPyTorch(input_dim=X.shape[1])
        model.torch_model.load_state_dict(torch.load(torch_state_path, map_location="cpu", weights_only=True))
        model.torch_model.eval()

    train_scores = model.score_matrix(X[fit_mask])
    threshold = max(DECISION_THRESHOLD_FLOOR, float(min(0.95, np.quantile(train_scores, 0.99))))
    artifact["threshold"] = threshold
    artifact["training_risk_summary"] = {
        "mean": float(np.mean(train_scores)),
        "p50": float(np.median(train_scores)),
        "p99": float(np.quantile(train_scores, 0.99)),
        "max": float(np.max(train_scores)),
    }
    joblib.dump(artifact, os.path.join(models_dir, ARTIFACT_FILE))
    model.threshold = threshold
    _update_manifest(models_dir, model, artifact)
    logger.info(
        "Trained fraud model version=%s backend=%s samples=%s threshold=%.4f",
        artifact["model_version"], ae_backend, X.shape[0], threshold,
    )
    return model


def _risk_bounds(raw_risk_scores, low_quantile=0.5, high_quantile=0.99):
    """Normalise so a median normal sample maps to 0 and the extreme tail maps to 1."""
    low = float(np.quantile(raw_risk_scores, low_quantile))
    high = float(np.quantile(raw_risk_scores, high_quantile))
    if high - low <= 1e-6:
        low = float(np.min(raw_risk_scores))
        high = float(np.max(raw_risk_scores)) + 1e-6
    return [low, high]


def _torch_reconstruction_errors(model, X_scaled):
    with torch.no_grad():
        tensor = torch.FloatTensor(X_scaled)
        reconstructed = model(tensor).numpy()
    return np.mean((X_scaled - reconstructed) ** 2, axis=1)


def _update_manifest(models_dir, model, artifact):
    path = os.path.join(models_dir, MANIFEST_FILE)
    manifest = {}
    if os.path.exists(path):
        try:
            with open(path, "r", encoding="utf-8") as handle:
                manifest = json.load(handle)
        except (OSError, ValueError):
            manifest = {}
    manifest["fraud_detection"] = {
        "model_version": artifact["model_version"],
        "feature_version": artifact["feature_version"],
        "backend": artifact["ae_backend"],
        "threshold": model.threshold,
        "trained_at": artifact["trained_at"],
        "training_samples": artifact["training_samples"],
    }
    with open(path, "w", encoding="utf-8") as handle:
        json.dump(manifest, handle, ensure_ascii=False, indent=2)


class FraudDetectionModel:
    """Loads a trained artifact and scores transactions; degrades to rules if missing."""

    def __init__(self, models_dir=None, backend="torch", feature_engineering=None, auto_load=True):
        self.models_dir = models_dir or os.getenv("RISKCONTROL_MODELS_DIR", "models")
        self.backend = backend
        self.feature_engineering = feature_engineering or FeatureEngineering()
        self.feature_names = list(FEATURE_NAMES)
        self.is_trained = False
        self.status = "DEGRADED"
        self.model_version = "rules-fallback"
        self.threshold = DECISION_THRESHOLD_FLOOR
        self.scaler = None
        self.isolation_forest = None
        self.local_outlier_factor = None
        self.one_class_svm = None
        self.sklearn_autoencoder = None
        self.torch_model = None
        self.ae_backend = None
        self.score_bounds = {}
        self.load_error = None
        if auto_load:
            self.load_models(self.models_dir)

    # ------------------------------------------------------------------ loading
    def load_models(self, models_dir=None):
        path = os.path.join(models_dir or self.models_dir, ARTIFACT_FILE)
        if not os.path.exists(path):
            self.load_error = "artifact not found: %s" % path
            logger.warning("Fraud model artifact not found at %s; running in DEGRADED rules mode", path)
            return False
        try:
            artifact = joblib.load(path)
            if artifact.get("feature_names") != self.feature_names:
                raise ValueError("artifact feature schema mismatch")
            self._apply_artifact(artifact)
            if artifact.get("ae_backend") == "torch":
                weights_path = os.path.join(models_dir or self.models_dir, artifact["ae_torch_weights"])
                self.torch_model = AutoencoderPyTorch(input_dim=len(self.feature_names))
                state = torch.load(weights_path, map_location="cpu", weights_only=True)
                self.torch_model.load_state_dict(state)
                self.torch_model.eval()
            self.is_trained = True
            self.status = "SUCCESS"
            self.load_error = None
            logger.info(
                "Loaded fraud model version=%s backend=%s threshold=%.4f",
                self.model_version, self.ae_backend, self.threshold,
            )
            return True
        except Exception as exc:  # keep service alive in degraded mode
            self.is_trained = False
            self.status = "DEGRADED"
            self.load_error = "%s: %s" % (type(exc).__name__, exc)
            logger.error("Failed to load fraud model: %s", self.load_error)
            return False

    def _apply_artifact(self, artifact):
        self.scaler = artifact["scaler"]
        self.isolation_forest = artifact["isolation_forest"]
        self.local_outlier_factor = artifact["local_outlier_factor"]
        self.one_class_svm = artifact["one_class_svm"]
        self.sklearn_autoencoder = artifact.get("sklearn_autoencoder")
        self.torch_model = None
        self.ae_backend = artifact.get("ae_backend", "sklearn")
        self.score_bounds = artifact.get("score_bounds", {})
        self.threshold = float(artifact.get("threshold", DECISION_THRESHOLD_FLOOR))
        self.model_version = artifact.get("model_version", "fraud-ensemble-v2")

    # ---------------------------------------------------------------- inference
    def score_matrix(self, X_matrix):
        """Return the fused risk score per row of an already extracted feature matrix."""
        X = np.asarray(X_matrix, dtype=np.float64)
        if not self.is_trained:
            return np.array([self._rule_risk_from_vector(row) for row in X])
        X_scaled = self.scaler.transform(X)
        scores = {
            "isolation_forest": self._normalised(
                -self.isolation_forest.decision_function(X_scaled), "isolation_forest"
            ),
            "local_outlier_factor": self._normalised(
                -self.local_outlier_factor.decision_function(X_scaled), "local_outlier_factor"
            ),
            "one_class_svm": self._normalised(
                -self.one_class_svm.decision_function(X_scaled), "one_class_svm"
            ),
            "autoencoder": self._autoencoder_risk(X_scaled),
        }
        fused = sum(scores[name] * ENSEMBLE_WEIGHTS[name] for name in ENSEMBLE_WEIGHTS)
        return np.clip(fused, 0.0, 1.0)

    def predict(self, transaction_data):
        data = transaction_data or {}
        transaction_id = data.get("transaction_id", "")
        features = self.feature_engineering.extract_transaction_features(data)
        vector = self.feature_engineering.extract_feature_vector(data)
        features["feature_version"] = FEATURE_VERSION

        if not self.is_trained:
            risk = float(self.score_matrix(vector)[0])
            return self._build_response(
                transaction_id,
                risk,
                {"rules_fallback": round(risk, 4)},
                features,
                status="DEGRADED",
                backend="rules",
            )

        X_scaled = self.scaler.transform(vector)
        sub_scores = {
            "isolation_forest": float(self._normalised(-self.isolation_forest.decision_function(X_scaled), "isolation_forest")[0]),
            "local_outlier_factor": float(self._normalised(-self.local_outlier_factor.decision_function(X_scaled), "local_outlier_factor")[0]),
            "one_class_svm": float(self._normalised(-self.one_class_svm.decision_function(X_scaled), "one_class_svm")[0]),
            "autoencoder": float(self._autoencoder_risk(X_scaled)[0]),
        }
        ensemble_score = float(
            sum(sub_scores[name] * ENSEMBLE_WEIGHTS[name] for name in ENSEMBLE_WEIGHTS)
        )
        ensemble_score = min(max(ensemble_score, 0.0), 1.0)
        return self._build_response(
            transaction_id,
            ensemble_score,
            {name: round(value, 4) for name, value in sub_scores.items()},
            features,
            status=self.status,
            backend=self.ae_backend,
        )

    def _build_response(self, transaction_id, ensemble_score, model_scores, features, status, backend):
        is_fraud = bool(ensemble_score >= self.threshold)
        return {
            "transaction_id": transaction_id,
            "is_fraud": is_fraud,
            "fraud_probability": round(ensemble_score, 4),
            "risk_level": self._get_risk_level(ensemble_score),
            "threshold": round(self.threshold, 4),
            "model_scores": model_scores,
            "features": features,
            "recommendation": "BLOCK" if is_fraud else "ALLOW",
            "model_version": self.model_version,
            "backend": backend,
            "status": status,
            "timestamp": int(time.time() * 1000),
        }

    def _normalised(self, raw_scores, name):
        bounds = self.score_bounds.get(name, [0.0, 1.0])
        low, high = float(bounds[0]), float(bounds[1])
        values = np.asarray(raw_scores, dtype=np.float64)
        span = high - low
        if span <= 1e-9:
            return np.zeros_like(values)
        return np.clip((values - low) / span, 0.0, 1.0)

    def _autoencoder_risk(self, X_scaled):
        if self.ae_backend == "torch" and self.torch_model is not None:
            with torch.no_grad():
                reconstructed = self.torch_model(torch.FloatTensor(X_scaled)).numpy()
            errors = np.mean((X_scaled - reconstructed) ** 2, axis=1)
        elif self.sklearn_autoencoder is not None:
            reconstructed = self.sklearn_autoencoder.predict(X_scaled)
            errors = np.mean((X_scaled - reconstructed) ** 2, axis=1)
        else:
            return np.zeros(X_scaled.shape[0])
        bound_low = float(self.score_bounds.get("autoencoder", [0.0, 1.0])[0])
        bound_high = float(self.score_bounds.get("autoencoder", [0.0, 1.0])[1])
        span = max(bound_high - bound_low, 1e-9)
        return np.clip((errors - bound_low) / span, 0.0, 1.0)

    def _rule_risk_from_vector(self, vector):
        """Deterministic rule fallback used when no artifact is available."""
        amount_zscore = float(vector[0])
        amount_percentile = float(vector[1])
        frequency_ratio = float(vector[2])
        is_night = float(vector[3])
        is_emulator = float(vector[4])
        location_change = float(vector[5])
        device_risk = float(vector[6])
        velocity = float(vector[9])
        risk = 0.1
        risk += min(max(amount_percentile, 0.0), 1.0) * 0.35
        risk += min(max(amount_zscore, 0.0) / 2.0, 1.0) * 0.15
        risk += min(max(frequency_ratio, 0.0), 1.0) * 0.15
        risk += 0.05 if is_night else 0.0
        risk += 0.2 if is_emulator else 0.0
        risk += min(max(location_change, 0.0) / 500.0, 1.0) * 0.2
        risk += min(max(device_risk - 0.2, 0.0), 1.0) * 0.2
        risk += min(max(velocity, 0.0), 1.0) * 0.15
        return float(min(risk, 1.0))

    @staticmethod
    def _get_risk_level(score):
        if score >= 0.8:
            return "CRITICAL"
        if score >= 0.6:
            return "HIGH"
        if score >= 0.4:
            return "MEDIUM"
        return "LOW"