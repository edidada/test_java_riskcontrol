"""Deterministic feature engineering for transaction risk scoring.

All features are derived purely from the request payload: no Python ``hash()``
(which is salted per process) and no process-local state. Training and online
inference both call :meth:`extract_feature_vector`, which guarantees the model
sees the exact same feature order and semantics.
"""

import math
from datetime import datetime, timezone

import numpy as np

from .feature_schema import FEATURE_DEFAULTS, FEATURE_NAMES, FEATURE_VERSION

EARTH_RADIUS_KM = 6371.0
_AMOUNT_REFERENCE_MEAN = 10000.0
_AMOUNT_REFERENCE_STD = 50000.0
_AMOUNT_CAP = 100000.0
_FREQUENCY_CAP = 100.0
_VELOCITY_CAP = 20.0


class FeatureEngineering:
    """Extract the model feature vector and auxiliary features from a transaction."""

    feature_version = FEATURE_VERSION

    def __init__(self):
        self.feature_names = list(FEATURE_NAMES)

    def extract_transaction_features(self, transaction_data):
        """Extract a feature dictionary from a transaction payload.

        Supported keys: ``amount``, ``frequency``, ``velocity``, ``timestamp``
        (epoch millis), ``device_id``, ``device_risk``, ``is_emulator``,
        ``latitude``/``longitude`` and optionally ``last_latitude`` /
        ``last_longitude`` (or ``home_latitude``/``home_longitude``) used to
        compute the real distance moved.
        """
        data = transaction_data or {}

        amount = self._to_float(data.get("amount"), 0.0)
        features = {}

        features["amount_log"] = math.log1p(max(amount, 0.0))
        features["amount_zscore"] = (amount - _AMOUNT_REFERENCE_MEAN) / _AMOUNT_REFERENCE_STD
        features["amount_percentile"] = min(max(amount, 0.0) / _AMOUNT_CAP, 1.0)

        frequency = self._to_float(data.get("frequency"), 0.0)
        features["frequency_log"] = math.log1p(max(frequency, 0.0))
        features["frequency_ratio"] = min(max(frequency, 0.0) / _FREQUENCY_CAP, 1.0)

        velocity = self._to_float(data.get("velocity"), frequency)
        features["velocity"] = min(max(velocity, 0.0) / _VELOCITY_CAP, 1.0)

        features.update(self._extract_time_features(data.get("timestamp")))

        device_id = str(data.get("device_id") or "")
        features.update(self._extract_device_features(device_id, data))

        features.update(self._extract_location_features(data))

        return features

    def extract_feature_vector(self, transaction_data):
        """Return the model input matrix in ``FEATURE_NAMES`` order."""
        features = self.extract_transaction_features(transaction_data)
        vector = [self._to_float(features.get(name), FEATURE_DEFAULTS[name]) for name in FEATURE_NAMES]
        return np.asarray([vector], dtype=np.float64)

    def calculate_feature_importance(self, features=None):
        """Static importance hints (kept for API compatibility; not a model output)."""
        weights = {
            "amount": 0.15,
            "frequency": 0.12,
            "time": 0.10,
            "device": 0.08,
            "location": 0.10,
            "network": 0.15,
            "behavior": 0.15,
            "history": 0.15,
        }
        total = sum(weights.values())
        return {name: weight / total for name, weight in weights.items()}

    def _extract_time_features(self, timestamp):
        dt = self._parse_timestamp(timestamp)
        return {
            "hour": float(dt.hour),
            "day_of_week": float(dt.weekday()),
            "is_weekend": 1.0 if dt.weekday() >= 5 else 0.0,
            "is_night": 1.0 if (dt.hour >= 22 or dt.hour < 6) else 0.0,
            "is_rush_hour": 1.0 if dt.hour in (9, 10, 11, 12, 17, 18, 19) else 0.0,
        }

    def _extract_device_features(self, device_id, data):
        lowered = device_id.strip().lower()
        emulator = data.get("is_emulator")
        if emulator is None:
            emulator = 1 if lowered.startswith(("emulator", "simulator")) else 0
        is_emulator = 1.0 if self._truthy(emulator) else 0.0

        if data.get("device_risk") is not None:
            device_risk = min(max(self._to_float(data.get("device_risk"), 0.2), 0.0), 1.0)
        elif is_emulator:
            device_risk = 0.9
        elif not device_id.strip():
            device_risk = 0.6
        else:
            device_risk = 0.2

        return {"device_risk": device_risk, "is_emulator": is_emulator}

    def _extract_location_features(self, data):
        lat = data.get("latitude")
        lon = data.get("longitude")
        prev_lat = data.get("last_latitude", data.get("home_latitude"))
        prev_lon = data.get("last_longitude", data.get("home_longitude"))

        location_change = 0.0
        if None not in (lat, lon, prev_lat, prev_lon):
            location_change = self._haversine_km(
                self._to_float(prev_lat, 0.0),
                self._to_float(prev_lon, 0.0),
                self._to_float(lat, 0.0),
                self._to_float(lon, 0.0),
            )

        return {
            "lat": self._to_float(lat, 0.0),
            "lon": self._to_float(lon, 0.0),
            "location_change": location_change,
        }

    @staticmethod
    def _haversine_km(lat1, lon1, lat2, lon2):
        phi1, phi2 = math.radians(lat1), math.radians(lat2)
        d_phi = math.radians(lat2 - lat1)
        d_lambda = math.radians(lon2 - lon1)
        a = math.sin(d_phi / 2) ** 2 + math.cos(phi1) * math.cos(phi2) * math.sin(d_lambda / 2) ** 2
        return 2 * EARTH_RADIUS_KM * math.asin(min(1.0, math.sqrt(a)))

    @staticmethod
    def _parse_timestamp(timestamp):
        if timestamp in (None, "", 0):
            return datetime.now(timezone.utc)
        try:
            value = float(timestamp)
        except (TypeError, ValueError):
            return datetime.now(timezone.utc)
        # Timestamps are epoch milliseconds; be defensive about epoch seconds.
        seconds = value / 1000.0 if value > 1e11 else value
        return datetime.fromtimestamp(seconds, tz=timezone.utc)

    @staticmethod
    def _truthy(value):
        if isinstance(value, str):
            return value.strip().lower() in ("1", "true", "yes", "y", "on")
        return bool(value)

    @staticmethod
    def _to_float(value, default=0.0):
        if value is None:
            return float(default)
        try:
            number = float(value)
        except (TypeError, ValueError):
            return float(default)
        if math.isnan(number) or math.isinf(number):
            return float(default)
        return number