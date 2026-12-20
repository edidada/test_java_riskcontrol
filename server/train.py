#!/usr/bin/env python3
"""Offline training entry point for the risk-control AI service.

Examples::

    # Cold start / CI: deterministic bootstrap dataset (not for production tuning)
    python train.py --output models --bootstrap --rows 800 --backend torch

    # Real data
    python train.py --output models --data data/transactions.csv --backend torch
"""

import argparse
import logging
import os
import sys

from riskcontrol.app_factory import configure_logging
from riskcontrol.training import train_all

logger = logging.getLogger(__name__)


def parse_args(argv=None):
    parser = argparse.ArgumentParser(description="Train risk-control Python models")
    parser.add_argument("--output", default=os.getenv("RISKCONTROL_MODELS_DIR", "models"), help="artifact output directory")
    parser.add_argument("--data", default=None, help="labelled CSV path (real data preferred)")
    parser.add_argument("--bootstrap", action="store_true", help="use deterministic bootstrap dataset when --data is absent")
    parser.add_argument("--rows", type=int, default=800, help="bootstrap sample count")
    parser.add_argument("--seed", type=int, default=42)
    parser.add_argument("--backend", choices=["torch", "sklearn"], default="torch", help="autoencoder backend")
    parser.add_argument("--classifier", choices=["logistic_regression", "xgboost"], default="logistic_regression")
    parser.add_argument("--epochs", type=int, default=40)
    parser.add_argument("--model-version", default=None)
    return parser.parse_args(argv)


def main(argv=None):
    configure_logging()
    args = parse_args(argv)
    if not args.data and not args.bootstrap:
        args.bootstrap = True
    result = train_all(
        output_dir=args.output,
        data_csv=args.data,
        bootstrap=args.bootstrap,
        rows=args.rows,
        seed=args.seed,
        backend=args.backend,
        classifier_type=args.classifier,
        model_version=args.model_version,
        epochs=args.epochs,
    )
    logger.info(
        "Training complete: dataset=%s samples=%s fraud_version=%s classifier=%s",
        result["dataset"], result["samples"],
        result["fraud_model"].model_version, result["classifier"].model_version,
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())