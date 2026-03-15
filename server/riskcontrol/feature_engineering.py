import math
from datetime import datetime


class FeatureEngineering:
    """特征工程模块"""

    def __init__(self):
        self.feature_weights = {
            "amount": 0.15,
            "frequency": 0.12,
            "time": 0.10,
            "device": 0.08,
            "location": 0.10,
            "network": 0.15,
            "behavior": 0.15,
            "history": 0.15
        }

    def extract_transaction_features(self, transaction_data):
        """提取交易特征"""
        features = {}

        amount = transaction_data.get("amount", 0)
        features["amount_log"] = math.log1p(amount)
        features["amount_zscore"] = (amount - 10000) / 50000
        features["amount_percentile"] = min(amount / 100000, 1.0)

        frequency = transaction_data.get("frequency", 0)
        features["frequency_log"] = math.log1p(frequency)
        features["frequency_ratio"] = frequency / 100

        time_features = self._extract_time_features(transaction_data.get("timestamp", 0))
        features.update(time_features)

        device_features = self._extract_device_features(transaction_data.get("device_id", ""))
        features.update(device_features)

        location_features = self._extract_location_features(
            transaction_data.get("latitude", 0),
            transaction_data.get("longitude", 0),
            transaction_data.get("user_id", "")
        )
        features.update(location_features)

        return features

    def _extract_time_features(self, timestamp):
        """提取时间特征"""
        features = {}
        dt = datetime.fromtimestamp(timestamp / 1000) if timestamp else datetime.now()

        features["hour"] = dt.hour
        features["day_of_week"] = dt.weekday()
        features["is_weekend"] = 1 if dt.weekday() >= 5 else 0
        features["is_night"] = 1 if dt.hour >= 22 or dt.hour <= 6 else 0
        features["is_rush_hour"] = 1 if dt.hour in [9, 10, 11, 12, 17, 18, 19] else 0

        return features

    def _extract_device_features(self, device_id):
        """提取设备特征"""
        features = {}
        features["device_risk"] = hash(device_id) % 10 / 10

        if device_id.startswith("emulator"):
            features["is_emulator"] = 1
        else:
            features["is_emulator"] = 0

        return features

    def _extract_location_features(self, lat, lon, user_id):
        """提取位置特征"""
        features = {}

        features["lat"] = lat
        features["lon"] = lon

        user_loc_hash = hash(user_id) % 1000
        features["location_change"] = abs(lat - user_loc_hash / 100) + abs(lon - user_loc_hash / 100)

        return features

    def calculate_feature_importance(self, features):
        """计算特征重要性"""
        importance = {}
        total = sum(self.feature_weights.values())

        for feature_name, weight in self.feature_weights.items():
            importance[feature_name] = weight / total

        return importance
