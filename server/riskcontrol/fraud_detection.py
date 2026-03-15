import logging
import os
import time

import joblib
import numpy as np
from sklearn.ensemble import IsolationForest
from sklearn.neighbors import LocalOutlierFactor
from sklearn.preprocessing import StandardScaler
from sklearn.svm import OneClassSVM

from .feature_engineering import FeatureEngineering

logger = logging.getLogger(__name__)


class FraudDetectionModel:
    """基于真实机器学习的欺诈检测模型"""

    def __init__(self):
        self.feature_engineering = FeatureEngineering()
        self.threshold = 0.5
        self.scaler = StandardScaler()
        self.is_trained = False
        self._init_models()
        self._prepare_training_data()

    def _init_models(self):
        """初始化真实的机器学习模型"""
        self.isolation_forest = IsolationForest(
            n_estimators=100,
            contamination=0.1,
            max_samples=256,
            random_state=42,
            n_jobs=-1
        )

        self.local_outlier_factor = LocalOutlierFactor(
            n_neighbors=20,
            contamination=0.1,
            novelty=True,
            n_jobs=-1
        )

        self.one_class_svm = OneClassSVM(
            kernel='rbf',
            nu=0.1,
            gamma='scale'
        )

        self.autoencoder = None

        self.models = {
            "isolation_forest": "IsolationForest",
            "local_outlier_factor": "LocalOutlierFactor",
            "one_class_svm": "OneClassSVM",
            "autoencoder": "Autoencoder"
        }

        logger.info("Initialized real ML models: IsolationForest, LOF, OneClassSVM, Autoencoder")

    def _prepare_training_data(self):
        """准备训练数据 - 生成合成训练数据集"""
        np.random.seed(42)
        n_normal = 1000
        n_anomaly = 100

        normal_data = np.random.randn(n_normal, 10)
        normal_data = normal_data * np.array([1000, 50, 10, 100, 5, 0.5, 24, 0.3, 1000, 0.8]) + \
                      np.array([5000, 25, 5, 50, 2, 0.3, 12, 0.2, 500, 0.4])

        anomaly_data = np.random.randn(n_anomaly, 10)
        anomaly_data = anomaly_data * np.array([5000, 80, 15, 200, 10, 0.8, 3, 0.7, 3000, 0.9]) + \
                       np.array([80000, 40, 8, 150, 8, 0.7, 2, 0.6, 2000, 0.8])

        self.X_train = np.vstack([normal_data, anomaly_data])
        self.y_train = np.concatenate([np.zeros(n_normal), np.ones(n_anomaly)])

        self.X_train_scaled = self.scaler.fit_transform(self.X_train)

        try:
            self.isolation_forest.fit(self.X_train_scaled)
            self.local_outlier_factor.fit(self.X_train_scaled)
            self.one_class_svm.fit(self.X_train_scaled)

            self._init_autoencoder_model()
            self._train_autoencoder()

            self.is_trained = True
            logger.info("All ML models trained successfully")
        except Exception as e:
            logger.warning("Model training encountered issue: %s, using fallback", e)

    def _init_autoencoder_model(self):
        """初始化深度学习自编码器模型 (TensorFlow/PyTorch)"""
        self.keras_model = None
        self.torch_model = None
        self.use_keras = False
        self.use_torch = False

        try:
            from tensorflow import keras
            from tensorflow.keras import layers

            encoding_dim = 16

            input_layer = keras.Input(shape=(10,))
            encoded = layers.Dense(64, activation='relu')(input_layer)
            encoded = layers.Dense(32, activation='relu')(encoded)
            encoded = layers.Dense(encoding_dim, activation='relu')(encoded)

            decoded = layers.Dense(32, activation='relu')(encoded)
            decoded = layers.Dense(64, activation='relu')(decoded)
            decoded = layers.Dense(10, activation='linear')(decoded)

            autoencoder = keras.Model(input_layer, decoded)
            autoencoder.compile(optimizer='adam', loss='mse')

            self.keras_model = autoencoder
            self.use_keras = True
            logger.info("TensorFlow Keras Autoencoder initialized")

        except ImportError:
            logger.warning("TensorFlow not available")

        if not self.use_keras:
            try:
                import torch.nn as nn
                import torch.optim as optim

                class AutoencoderPyTorch(nn.Module):
                    def __init__(self, input_dim=10):
                        super(AutoencoderPyTorch, self).__init__()
                        self.encoder = nn.Sequential(
                            nn.Linear(input_dim, 64),
                            nn.ReLU(),
                            nn.Linear(64, 32),
                            nn.ReLU(),
                            nn.Linear(32, 16),
                            nn.ReLU()
                        )
                        self.decoder = nn.Sequential(
                            nn.Linear(16, 32),
                            nn.ReLU(),
                            nn.Linear(32, 64),
                            nn.ReLU(),
                            nn.Linear(64, input_dim)
                        )

                    def forward(self, x):
                        encoded = self.encoder(x)
                        decoded = self.decoder(encoded)
                        return decoded

                self.torch_model = AutoencoderPyTorch(input_dim=10)
                self.torch_optimizer = optim.Adam(self.torch_model.parameters(), lr=0.001)
                self.torch_criterion = nn.MSELoss()
                self.use_torch = True
                logger.info("PyTorch Autoencoder initialized")

            except ImportError:
                logger.warning("PyTorch not available")

        if not self.use_keras and not self.use_torch:
            from sklearn.neural_network import MLPRegressor
            self.autoencoder = MLPRegressor(
                hidden_layer_sizes=(64, 32, 16, 32, 64),
                activation='relu',
                solver='adam',
                max_iter=200,
                random_state=42,
                early_stopping=True,
                validation_fraction=0.1
            )
            logger.info("Fallback to sklearn MLPRegressor")

    def _train_autoencoder(self):
        """训练自编码器"""
        if self.use_keras and self.keras_model is not None:
            try:
                self.keras_model.fit(
                    self.X_train_scaled, self.X_train_scaled,
                    epochs=50,
                    batch_size=32,
                    validation_split=0.1,
                    verbose=0
                )
                logger.info("TensorFlow Autoencoder trained successfully")
            except Exception as e:
                logger.warning("TensorFlow training failed: %s", e)

        elif self.use_torch and self.torch_model is not None:
            try:
                import torch
                from torch.utils.data import DataLoader, TensorDataset

                X_tensor = torch.FloatTensor(self.X_train_scaled)
                dataset = TensorDataset(X_tensor, X_tensor)
                dataloader = DataLoader(dataset, batch_size=32, shuffle=True)

                self.torch_model.train()
                for _ in range(50):
                    for batch_x, batch_y in dataloader:
                        self.torch_optimizer.zero_grad()
                        outputs = self.torch_model(batch_x)
                        loss = self.torch_criterion(outputs, batch_y)
                        loss.backward()
                        self.torch_optimizer.step()

                logger.info("PyTorch Autoencoder trained successfully")
            except Exception as e:
                logger.warning("PyTorch training failed: %s", e)

        elif self.autoencoder is not None:
            try:
                self.autoencoder.fit(self.X_train_scaled, self.X_train_scaled)
                logger.info("sklearn Autoencoder trained successfully")
            except Exception as e:
                logger.warning("sklearn training failed: %s", e)

    def _get_feature_vector(self, features):
        """将特征字典转换为模型输入向量"""
        feature_names = [
            'amount_percentile', 'frequency_ratio', 'is_night',
            'is_emulator', 'location_change', 'device_risk',
            'velocity', 'hour', 'day_of_week', 'amount_zscore'
        ]

        feature_vector = []
        for name in feature_names:
            value = features.get(name, 0)
            if isinstance(value, (int, float)):
                feature_vector.append(value)
            else:
                feature_vector.append(0)

        while len(feature_vector) < 10:
            feature_vector.append(0)

        return np.array(feature_vector[:10]).reshape(1, -1)

    def predict(self, transaction_data):
        """预测交易是否为欺诈"""
        logger.info("Running fraud detection on transaction: %s", transaction_data.get("transaction_id", "unknown"))

        features = self.feature_engineering.extract_transaction_features(transaction_data)

        iso_forest_score = self._isolation_forest_predict(features)
        lof_score = self._lof_predict(features)
        svm_score = self._one_class_svm_predict(features)
        ae_score = self._autoencoder_predict(features)

        ensemble_score = (
            iso_forest_score * 0.25 +
            lof_score * 0.25 +
            svm_score * 0.25 +
            ae_score * 0.25
        )

        is_fraud = ensemble_score > self.threshold

        result = {
            "transaction_id": transaction_data.get("transaction_id", ""),
            "is_fraud": is_fraud,
            "fraud_probability": round(ensemble_score, 4),
            "risk_level": self._get_risk_level(ensemble_score),
            "model_scores": {
                "isolation_forest": round(iso_forest_score, 4),
                "local_outlier_factor": round(lof_score, 4),
                "one_class_svm": round(svm_score, 4),
                "autoencoder": round(ae_score, 4)
            },
            "features": features,
            "recommendation": "BLOCK" if is_fraud else "ALLOW",
            "model_version": "sklearn_v1.0",
            "timestamp": int(time.time() * 1000)
        }

        logger.info("Fraud detection result: %s, score: %s", result["is_fraud"], ensemble_score)
        return result

    def _isolation_forest_predict(self, features):
        """Isolation Forest真实预测"""
        try:
            X = self._get_feature_vector(features)
            X_scaled = self.scaler.transform(X)

            anomaly_score = self.isolation_forest.decision_function(X_scaled)

            normalized_score = (anomaly_score - (-0.5)) / (0.5 - (-0.5))
            normalized_score = np.clip(normalized_score, 0, 1)

            return float(normalized_score)
        except Exception as e:
            logger.warning("IsolationForest prediction failed: %s", e)
            return self._fallback_score(features, 'isolation_forest')

    def _lof_predict(self, features):
        """LOF真实预测"""
        try:
            X = self._get_feature_vector(features)
            X_scaled = self.scaler.transform(X)

            anomaly_score = self.local_outlier_factor.decision_function(X_scaled)

            normalized_score = (anomaly_score - (-2)) / (2 - (-2))
            normalized_score = np.clip(normalized_score, 0, 1)

            return float(normalized_score)
        except Exception as e:
            logger.warning("LOF prediction failed: %s", e)
            return self._fallback_score(features, 'lof')

    def _one_class_svm_predict(self, features):
        """One-Class SVM真实预测"""
        try:
            X = self._get_feature_vector(features)
            X_scaled = self.scaler.transform(X)

            anomaly_score = self.one_class_svm.decision_function(X_scaled)

            normalized_score = (anomaly_score - (-1)) / (1 - (-1))
            normalized_score = np.clip(normalized_score, 0, 1)

            return float(normalized_score)
        except Exception as e:
            logger.warning("OneClassSVM prediction failed: %s", e)
            return self._fallback_score(features, 'svm')

    def _autoencoder_predict(self, features):
        """Autoencoder真实预测 - 支持TensorFlow/PyTorch"""
        try:
            X = self._get_feature_vector(features)
            X_scaled = self.scaler.transform(X)

            reconstruction_error = 0.0

            if self.use_keras and self.keras_model is not None:
                X_reconstructed = self.keras_model.predict(X_scaled, verbose=0)
                reconstruction_error = np.mean((X_scaled - X_reconstructed) ** 2)

            elif self.use_torch and self.torch_model is not None:
                import torch
                self.torch_model.eval()
                with torch.no_grad():
                    X_tensor = torch.FloatTensor(X_scaled)
                    X_reconstructed = self.torch_model(X_tensor).numpy()
                    reconstruction_error = np.mean((X_scaled - X_reconstructed) ** 2)

            elif self.autoencoder is not None:
                X_reconstructed = self.autoencoder.predict(X_scaled)
                reconstruction_error = np.mean((X_scaled - X_reconstructed) ** 2)

            else:
                return self._fallback_score(features, 'autoencoder')

            max_error = 10.0
            anomaly_score = 1 - min(reconstruction_error / max_error, 1)

            return float(anomaly_score)

        except Exception as e:
            logger.warning("Autoencoder prediction failed: %s", e)
            return self._fallback_score(features, 'autoencoder')

    def _fallback_score(self, features, model_name):
        """备用评分方法 - 基于规则"""
        anomaly_score = 0.0

        amount = features.get("amount_percentile", 0)
        if amount > 0.8:
            anomaly_score += 0.3
        elif amount > 0.6:
            anomaly_score += 0.15

        if features.get("is_night", 0) == 1:
            anomaly_score += 0.2

        if features.get("is_emulator", 0) == 1:
            anomaly_score += 0.4

        frequency = features.get("frequency_ratio", 0)
        if frequency > 0.5:
            anomaly_score += 0.3

        location_change = features.get("location_change", 0)
        if location_change > 50:
            anomaly_score += 0.25

        device_risk = features.get("device_risk", 0)
        if device_risk > 0.7:
            anomaly_score += 0.2

        velocity = features.get("velocity", 0)
        if velocity > 0.8:
            anomaly_score += 0.2

        return min(anomaly_score, 1.0)

    def _get_risk_level(self, score):
        """获取风险等级"""
        if score >= 0.8:
            return "CRITICAL"
        elif score >= 0.6:
            return "HIGH"
        elif score >= 0.4:
            return "MEDIUM"
        return "LOW"

    def save_models(self, path="models/"):
        """保存训练好的模型"""
        os.makedirs(path, exist_ok=True)
        try:
            joblib.dump(self.isolation_forest, f"{path}isolation_forest.pkl")
            joblib.dump(self.local_outlier_factor, f"{path}lof.pkl")
            joblib.dump(self.one_class_svm, f"{path}ocsvm.pkl")
            joblib.dump(self.scaler, f"{path}scaler.pkl")

            if self.use_keras and self.keras_model is not None:
                self.keras_model.save(f"{path}autoencoder_keras.h5")
                logger.info("Keras model saved to %sautoencoder_keras.h5", path)

            if self.use_torch and self.torch_model is not None:
                import torch
                torch.save(self.torch_model.state_dict(), f"{path}autoencoder_torch.pth")
                logger.info("PyTorch model saved to %sautoencoder_torch.pth", path)

            if self.autoencoder is not None:
                joblib.dump(self.autoencoder, f"{path}autoencoder.pkl")

            logger.info("All models saved to %s", path)
        except Exception as e:
            logger.error("Failed to save models: %s", e)

    def load_models(self, path="models/"):
        """加载预训练的模型"""
        try:
            self.isolation_forest = joblib.load(f"{path}isolation_forest.pkl")
            self.local_outlier_factor = joblib.load(f"{path}lof.pkl")
            self.one_class_svm = joblib.load(f"{path}ocsvm.pkl")
            self.scaler = joblib.load(f"{path}scaler.pkl")

            if os.path.exists(f"{path}autoencoder_keras.h5"):
                from tensorflow import keras
                self.keras_model = keras.models.load_model(f"{path}autoencoder_keras.h5")
                self.use_keras = True
                logger.info("Keras model loaded from %sautoencoder_keras.h5", path)

            elif os.path.exists(f"{path}autoencoder_torch.pth"):
                import torch
                import torch.nn as nn

                class AutoencoderPyTorch(nn.Module):
                    def __init__(self, input_dim=10):
                        super(AutoencoderPyTorch, self).__init__()
                        self.encoder = nn.Sequential(
                            nn.Linear(input_dim, 64),
                            nn.ReLU(),
                            nn.Linear(64, 32),
                            nn.ReLU(),
                            nn.Linear(32, 16),
                            nn.ReLU()
                        )
                        self.decoder = nn.Sequential(
                            nn.Linear(16, 32),
                            nn.ReLU(),
                            nn.Linear(32, 64),
                            nn.ReLU(),
                            nn.Linear(64, input_dim)
                        )

                    def forward(self, x):
                        encoded = self.encoder(x)
                        decoded = self.decoder(encoded)
                        return decoded

                self.torch_model = AutoencoderPyTorch(input_dim=10)
                self.torch_model.load_state_dict(torch.load(f"{path}autoencoder_torch.pth"))
                self.use_torch = True
                logger.info("PyTorch model loaded from %sautoencoder_torch.pth", path)

            elif os.path.exists(f"{path}autoencoder.pkl"):
                self.autoencoder = joblib.load(f"{path}autoencoder.pkl")
                logger.info("sklearn model loaded from %sautoencoder.pkl", path)

            self.is_trained = True
            logger.info("All models loaded from %s", path)
        except Exception as e:
            logger.error("Failed to load models: %s", e)
