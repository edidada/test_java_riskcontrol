import numpy as np
import pytest

from riskcontrol.fraud_detection import torch_available
from riskcontrol.training import train_all


@pytest.fixture(scope="session")
def trained_models(tmp_path_factory):
    """Train artifacts once per test session with the deterministic bootstrap dataset."""
    models_dir = tmp_path_factory.mktemp("models")
    backend = "torch" if torch_available() else "sklearn"
    train_all(
        output_dir=str(models_dir),
        bootstrap=True,
        rows=400,
        seed=7,
        backend=backend,
        epochs=10,
    )
    return models_dir


NORMAL_TX = {
    "transaction_id": "TX-NORMAL-1",
    "amount": 3200.0,
    "frequency": 1,
    "velocity": 1,
    "timestamp": 1780300800000,  # 2026-06-01 08:00 UTC
    "device_id": "device-safe-001",
    "device_risk": 0.15,
    "is_emulator": 0,
    "latitude": 31.23,
    "longitude": 121.47,
    "last_latitude": 31.23,
    "last_longitude": 121.47,
}

FRAUD_TX = {
    "transaction_id": "TX-FRAUD-1",
    "amount": 180000.0,
    "frequency": 45,
    "velocity": 60,
    "timestamp": 1780279200000,  # 2026-06-01 02:00 UTC
    "device_id": "emulator-0001",
    "device_risk": 0.95,
    "is_emulator": 1,
    "latitude": 39.90,
    "longitude": 116.40,
    "last_latitude": 31.23,
    "last_longitude": 121.47,
}


@pytest.fixture
def normal_tx():
    return dict(NORMAL_TX)


@pytest.fixture
def fraud_tx():
    return dict(FRAUD_TX)


def assert_no_nan(vector):
    assert np.all(np.isfinite(vector))