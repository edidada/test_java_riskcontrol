"""Shared feature schema so training and online inference use the same vector.

FEATURE_NAMES order is the contract between:
- ``FeatureEngineering.extract_feature_vector`` (inference)
- ``training.py`` (model fitting)
- saved model artifacts (feature order is stored alongside the model)
"""

FEATURE_VERSION = "features-v2"

# Order matters: models are trained on vectors produced in this order.
FEATURE_NAMES = [
    "amount_zscore",
    "amount_percentile",
    "frequency_ratio",
    "is_night",
    "is_emulator",
    "location_change",
    "device_risk",
    "hour",
    "day_of_week",
    "velocity",
]

FEATURE_DEFAULTS = {
    "amount_zscore": 0.0,
    "amount_percentile": 0.0,
    "frequency_ratio": 0.0,
    "is_night": 0.0,
    "is_emulator": 0.0,
    "location_change": 0.0,
    "device_risk": 0.2,
    "hour": 12.0,
    "day_of_week": 0.0,
    "velocity": 0.0,
}