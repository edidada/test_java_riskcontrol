import logging
import os

from flask import Flask

from .cep_engine import CEPEngine
from .fraud_detection import FraudDetectionModel
from .graph_analytics import GraphAnalytics
from .ml_classifier import InterpretableClassifier
from .nebula_engine import NebulaRiskEngine
from .risk_scoring import RiskScoringModel
from .routes import register_routes

DEFAULT_LOG_FORMAT = "%(asctime)s - %(name)s - %(levelname)s - %(message)s"


def _resolve_log_level():
    level_name = os.getenv("RISKCONTROL_LOG_LEVEL", "INFO").upper()
    return getattr(logging, level_name, logging.INFO)


def configure_logging():
    logging.basicConfig(level=_resolve_log_level(), format=DEFAULT_LOG_FORMAT)


class RiskServiceContainer:
    """Holds model/rule services. Models are loaded from artifacts; no training here."""

    def __init__(self, models_dir=None):
        self.models_dir = models_dir or os.getenv("RISKCONTROL_MODELS_DIR", "models")
        self.fraud_model = FraudDetectionModel(models_dir=self.models_dir)
        self.risk_scoring = RiskScoringModel()
        self.ml_classifier = InterpretableClassifier(models_dir=self.models_dir)
        self.cep_engine = CEPEngine()
        self.nebula_engine = NebulaRiskEngine()

    def health(self):
        models_ready = bool(self.fraud_model.is_trained and self.ml_classifier.is_trained)
        return {
            "status": "UP" if models_ready else "DEGRADED",
            "models_dir": self.models_dir,
            "components": {
                "fraud_detection": {
                    "status": self.fraud_model.status,
                    "model_version": self.fraud_model.model_version,
                    "backend": self.fraud_model.ae_backend or "rules-fallback",
                },
                "interpretable_classifier": {
                    "status": self.ml_classifier.status,
                    "model_version": self.ml_classifier.model_version,
                    "model_type": self.ml_classifier.model_type,
                },
                "risk_scoring": {"status": "UP"},
                "graph_analytics": {"status": "UP"},
                "cep_engine": {"status": "UP"},
                "nebula_engine": {"status": "UP"},
            },
        }


def create_app(models_dir=None):
    configure_logging()
    app = Flask(__name__)
    services = RiskServiceContainer(models_dir=models_dir)
    app.config["RISK_SERVICES"] = services
    register_routes(app, services)
    return app