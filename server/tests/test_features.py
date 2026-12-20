from riskcontrol.feature_engineering import FeatureEngineering
from riskcontrol.feature_schema import FEATURE_NAMES


def test_feature_vector_shape_and_order():
    engine = FeatureEngineering()
    vector = engine.extract_feature_vector({"amount": 1000, "frequency": 2, "timestamp": 1780300800000})
    assert vector.shape == (1, len(FEATURE_NAMES))
    features = engine.extract_transaction_features({"amount": 1000, "frequency": 2, "timestamp": 1780300800000})
    for name in FEATURE_NAMES:
        assert name in features


def test_features_are_deterministic_and_ignore_process_hash():
    engine = FeatureEngineering()
    tx = {
        "amount": 25000,
        "frequency": 12,
        "velocity": 8,
        "timestamp": 1780300800000,
        "device_id": "device-abc",
        "device_risk": 0.4,
        "latitude": 31.23,
        "longitude": 121.47,
        "last_latitude": 30.00,
        "last_longitude": 120.00,
    }
    first = engine.extract_transaction_features(tx)
    second = engine.extract_transaction_features(tx)
    assert first == second
    assert "hash" not in str(engine.extract_feature_vector(tx).tolist())


def test_location_change_uses_real_distance():
    engine = FeatureEngineering()
    near = engine.extract_transaction_features({
        "latitude": 31.23, "longitude": 121.47, "last_latitude": 31.23, "last_longitude": 121.47,
    })
    far = engine.extract_transaction_features({
        "latitude": 39.90, "longitude": 116.40, "last_latitude": 31.23, "last_longitude": 121.47,
    })
    assert near["location_change"] == 0.0
    assert 1000 < far["location_change"] < 1200  # Shanghai -> Beijing ~1060 km
    none_baseline = engine.extract_transaction_features({"latitude": 31.23, "longitude": 121.47})
    assert none_baseline["location_change"] == 0.0


def test_device_and_time_features():
    engine = FeatureEngineering()
    emulator = engine.extract_transaction_features({"device_id": "emulator-1", "timestamp": 1780286400000})
    assert emulator["is_emulator"] == 1.0
    assert emulator["device_risk"] == 0.9

    explicit = engine.extract_transaction_features({"device_id": "device-1", "device_risk": 0.7, "is_emulator": 0})
    assert explicit["device_risk"] == 0.7
    assert explicit["is_emulator"] == 0.0

    night = engine.extract_transaction_features({"timestamp": 1780279200000})  # 02:00 UTC
    assert night["is_night"] == 1.0
    day = engine.extract_transaction_features({"timestamp": 1780300800000})  # 08:00 UTC
    assert day["is_night"] == 0.0