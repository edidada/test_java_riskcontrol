import logging
import time
from typing import List, Dict

import numpy as np
from sklearn.linear_model import LogisticRegression
from sklearn.preprocessing import StandardScaler

from .feature_engineering import FeatureEngineering

logger = logging.getLogger(__name__)

try:
    from xgboost import XGBClassifier  # type: ignore

    HAS_XGBOOST = True
except Exception:  # noqa: E722
    HAS_XGBOOST = False


class InterpretableClassifier:
    def __init__(self):
        self.feature_engineering = FeatureEngineering()
        self.feature_names: List[str] = []
        self.threshold = 0.5
        self.model_type = "xgboost" if HAS_XGBOOST else "logistic_regression"
        self.scaler = StandardScaler()
        self.model = self._init_model()
        self._prepare_training_data()
        self._fit()

    def _init_model(self):
        if self.model_type == "xgboost":
            return XGBClassifier(
                n_estimators=80,
                max_depth=4,
                learning_rate=0.1,
                subsample=0.8,
                colsample_bytree=0.8,
                reg_lambda=1.0,
                objective="binary:logistic",
                eval_metric="logloss",
                verbosity=0,
            )
        return LogisticRegression(max_iter=200, solver="liblinear")

    def _prepare_training_data(self):
        np.random.seed(7)
        normal = np.random.randn(1200, 10)
        normal = normal * np.array([1000, 50, 10, 100, 5, 0.5, 24, 0.3, 1000, 0.8]) + \
                 np.array([5000, 25, 5, 50, 2, 0.3, 12, 0.2, 500, 0.4])

        fraud = np.random.randn(200, 10)
        fraud = fraud * np.array([5000, 80, 15, 200, 10, 0.8, 3, 0.7, 3000, 0.9]) + \
                np.array([80000, 40, 8, 150, 8, 0.7, 2, 0.6, 2000, 0.8])

        X = np.vstack([normal, fraud])
        y = np.concatenate([np.zeros(normal.shape[0]), np.ones(fraud.shape[0])])

        txn = {
            "amount": 10000,
            "frequency": 3,
            "timestamp": int(time.time() * 1000),
            "device_id": "android_001",
            "latitude": 31.2,
            "longitude": 121.5,
            "user_id": "user_seed",
        }
        feats = self.feature_engineering.extract_transaction_features(txn)
        ordered = sorted(list(feats.keys()))
        self.feature_names = ordered + [f"f{i}" for i in range(max(0, X.shape[1] - len(ordered)))]

        if self.model_type == "logistic_regression":
            self.X_train = self.scaler.fit_transform(X)
        else:
            self.X_train = X
        self.y_train = y

    def _fit(self):
        self.model.fit(self.X_train, self.y_train)
        logger.info("Interpretable classifier trained with %s", self.model_type)

    def _get_feature_vector(self, data: Dict) -> np.ndarray:
        feats = self.feature_engineering.extract_transaction_features(data)
        ordered = [feats.get(name, 0.0) for name in sorted(feats.keys())]
        if len(ordered) < 10:
            ordered += [0.0] * (10 - len(ordered))
        else:
            ordered = ordered[:10]
        X = np.array(ordered, dtype=float).reshape(1, -1)
        if self.model_type == "logistic_regression":
            X = self.scaler.transform(X)
        return X

    def _explain_lr(self, X: np.ndarray) -> Dict:
        coef = self.model.coef_[0]
        contrib = (coef * X.flatten()).tolist()
        pairs = list(zip(self.feature_names[: len(coef)], contrib))
        top = sorted(pairs, key=lambda x: abs(x[1]), reverse=True)[:5]
        global_imp = [{"name": self.feature_names[i], "weight": float(coef[i])} for i in range(len(coef))]
        return {
            "method": "coefficients",
            "top_features": [{"name": n, "contribution": float(v)} for n, v in top],
            "global_importance": global_imp,
        }

    def _explain_xgb(self, X: np.ndarray) -> Dict:
        try:
            imp = self.model.feature_importances_.tolist()
        except Exception:  # noqa: E722
            imp = [0.0] * X.shape[1]
        contrib = (X.flatten() * np.array(imp)).tolist()
        pairs = list(zip(self.feature_names[: len(imp)], contrib))
        top = sorted(pairs, key=lambda x: abs(x[1]), reverse=True)[:5]
        global_imp = [{"name": self.feature_names[i], "weight": float(imp[i])} for i in range(len(imp))]
        return {
            "method": "feature_importance",
            "top_features": [{"name": n, "contribution": float(v)} for n, v in top],
            "global_importance": global_imp,
        }

    def predict(self, data: Dict) -> Dict:
        X = self._get_feature_vector(data)
        if hasattr(self.model, "predict_proba"):
            proba = float(self.model.predict_proba(X)[0][1])
        else:
            pred = self.model.predict(X)
            proba = float(pred[0])
        is_fraud = proba >= self.threshold
        if self.model_type == "logistic_regression":
            explanation = self._explain_lr(X)
        else:
            explanation = self._explain_xgb(X)
        return {
            "transaction_id": data.get("transaction_id", ""),
            "is_fraud": bool(is_fraud),
            "probability": proba,
            "model": self.model_type.upper(),
            "explanation": explanation,
            "timestamp": int(time.time() * 1000),
        }

