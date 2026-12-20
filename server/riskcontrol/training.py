"""Offline training pipeline for the Python risk service.

Usage::

    python train.py --output models --bootstrap --rows 800 --backend torch

Real data is preferred::

    python train.py --output models --data path/to/transactions.csv

The CSV may either contain the 10 feature columns defined in
``riskcontrol.feature_schema.FEATURE_NAMES`` plus a ``label`` column, or raw
transaction columns (amount / frequency / timestamp / device_id / latitude /
longitude / location_change ...) plus a ``label`` column; raw rows are mapped
through ``FeatureEngineering.extract_feature_vector`` exactly like online
requests.
"""

import csv
import logging
import os
from datetime import datetime, timedelta, timezone

import numpy as np

from .feature_engineering import FeatureEngineering
from .feature_schema import FEATURE_NAMES, FEATURE_VERSION
from .fraud_detection import train_fraud_model
from .ml_classifier import train_interpretable_classifier

logger = logging.getLogger(__name__)

LABEL_COLUMNS = ("label", "is_fraud", "y")
BASE_LAT = 31.23
BASE_LON = 121.47


def _timestamp_ms(days_offset, hour, minute=0):
    base = datetime(2026, 1, 1, tzinfo=timezone.utc) + timedelta(days=int(days_offset), hours=int(hour), minutes=int(minute))
    return int(base.timestamp() * 1000)


def _offset_coordinates(lat_delta, lon_delta):
    return BASE_LAT + lat_delta, BASE_LON + lon_delta


def generate_bootstrap_dataset(n_samples=800, seed=42, fraud_ratio=0.15):
    """Deterministic cold-start dataset used for CI and local bootstrap only.

    Normal rows: small/medium amounts, daytime, normal device, minor location
    movement. Fraud rows: large amounts, night hours, emulator/high-risk
    devices, high frequency/velocity and distant locations. All rows go through
    the same ``FeatureEngineering.extract_feature_vector`` used at inference.
    """
    rng = np.random.RandomState(seed)
    feature_engineering = FeatureEngineering()
    n_fraud = max(1, int(n_samples * fraud_ratio))
    n_normal = max(1, n_samples - n_fraud)

    rows = []
    labels = []

    for _ in range(n_normal):
        amount = float(np.clip(rng.lognormal(mean=8.2, sigma=0.8), 10.0, 90_000.0))
        frequency = int(rng.poisson(3))
        hour = int(rng.choice(range(7, 23)))
        day = int(rng.randint(0, 60))
        lat_delta, lon_delta = rng.uniform(-0.03, 0.03), rng.uniform(-0.03, 0.03)
        lat, lon = _offset_coordinates(lat_delta, lon_delta)
        rows.append({
            "transaction_id": "BOOT-N-%05d" % len(rows),
            "amount": round(amount, 2),
            "frequency": frequency,
            "velocity": max(1, frequency + int(rng.poisson(1))),
            "timestamp": _timestamp_ms(day, hour, int(rng.randint(0, 60))),
            "device_id": "device-%06d" % int(rng.randint(0, 999999)),
            "device_risk": round(float(rng.uniform(0.1, 0.3)), 4),
            "is_emulator": 0,
            "latitude": round(lat, 5),
            "longitude": round(lon, 5),
            "last_latitude": BASE_LAT,
            "last_longitude": BASE_LON,
        })
        labels.append(0)

    for _ in range(n_fraud):
        amount = float(np.clip(rng.lognormal(mean=11.1, sigma=0.5), 30_000.0, 300_000.0))
        frequency = int(rng.randint(10, 60))
        hour = int(rng.choice([22, 23, 0, 1, 2, 3, 4, 5])) if rng.rand() < 0.75 else int(rng.randint(0, 23))
        day = int(rng.randint(0, 60))
        emulator = rng.rand() < 0.7
        lat_delta, lon_delta = rng.uniform(-8.0, 8.0), rng.uniform(-8.0, 8.0)
        lat, lon = _offset_coordinates(lat_delta, lon_delta)
        rows.append({
            "transaction_id": "BOOT-F-%05d" % len(rows),
            "amount": round(amount, 2),
            "frequency": frequency,
            "velocity": int(rng.randint(12, 80)),
            "timestamp": _timestamp_ms(day, hour, int(rng.randint(0, 60))),
            "device_id": ("emulator-%04d" if emulator else "device-%06d") % int(rng.randint(0, 9999)),
            "device_risk": round(float(rng.uniform(0.85, 0.99) if emulator else rng.uniform(0.45, 0.7)), 4),
            "is_emulator": 1 if emulator else 0,
            "latitude": round(lat, 5),
            "longitude": round(lon, 5),
            "last_latitude": BASE_LAT,
            "last_longitude": BASE_LON,
        })
        labels.append(1)

    X = np.vstack([feature_engineering.extract_feature_vector(row) for row in rows])
    y = np.asarray(labels, dtype=int)
    return X, y, rows


def load_dataset_from_csv(path):
    """Load a labelled CSV and return (feature_matrix, labels)."""
    feature_engineering = FeatureEngineering()
    vectors = []
    labels = []
    with open(path, "r", encoding="utf-8-sig", newline="") as handle:
        reader = csv.DictReader(handle)
        if reader.fieldnames is None:
            raise ValueError("CSV file is empty")
        feature_mode = all(name in reader.fieldnames for name in FEATURE_NAMES)
        label_column = next((c for c in LABEL_COLUMNS if c in reader.fieldnames), None)
        if label_column is None:
            raise ValueError("CSV must contain a label column (label / is_fraud / y)")
        for row in reader:
            label = int(float(row[label_column]))
            if feature_mode:
                vector = [float(row[name] or 0.0) for name in FEATURE_NAMES]
                vectors.append(vector)
            else:
                vectors.append(feature_engineering.extract_feature_vector(row).flatten().tolist())
            labels.append(label)
    if not vectors:
        raise ValueError("CSV contains no data rows")
    return np.asarray(vectors, dtype=np.float64), np.asarray(labels, dtype=int)


def train_all(
    output_dir="models",
    data_csv=None,
    bootstrap=True,
    rows=800,
    seed=42,
    backend="torch",
    classifier_type="logistic_regression",
    model_version=None,
    epochs=40,
):
    os.makedirs(output_dir, exist_ok=True)
    if data_csv:
        X, y = load_dataset_from_csv(data_csv)
        source = "csv:%s" % data_csv
    elif bootstrap:
        X, y, _ = generate_bootstrap_dataset(n_samples=rows, seed=seed)
        source = "bootstrap(seed=%d,rows=%d)" % (seed, rows)
    else:
        raise ValueError("provide --data or --bootstrap")

    logger.info("Training on %s samples=%s positive=%s features=%s", source, X.shape[0], int(y.sum()), X.shape[1])
    fraud_model = train_fraud_model(
        X,
        labels=y,
        models_dir=output_dir,
        backend=backend,
        seed=seed,
        epochs=epochs,
        model_version=(model_version + "-fraud") if model_version else None,
    )
    classifier = train_interpretable_classifier(
        X,
        y,
        models_dir=output_dir,
        model_type=classifier_type,
        seed=seed,
        model_version=(model_version + "-classifier") if model_version else None,
    )

    _write_manifest(output_dir, source, X.shape[0], fraud_model, classifier)
    return {"fraud_model": fraud_model, "classifier": classifier, "dataset": source, "samples": int(X.shape[0])}


def _write_manifest(output_dir, source, samples, fraud_model, classifier):
    import json

    path = os.path.join(output_dir, "manifest.json")
    manifest = {}
    if os.path.exists(path):
        try:
            with open(path, "r", encoding="utf-8") as handle:
                manifest = json.load(handle)
        except (OSError, ValueError):
            manifest = {}
    manifest["dataset"] = {"source": source, "samples": samples, "feature_version": FEATURE_VERSION}
    manifest["fraud_detection"] = {
        "model_version": fraud_model.model_version,
        "backend": fraud_model.ae_backend,
        "threshold": fraud_model.threshold,
    }
    manifest["interpretable_classifier"] = {
        "model_version": classifier.model_version,
        "model_type": classifier.model_type,
    }
    with open(path, "w", encoding="utf-8") as handle:
        json.dump(manifest, handle, ensure_ascii=False, indent=2)