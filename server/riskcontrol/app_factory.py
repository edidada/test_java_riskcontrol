import logging
import os

from flask import Flask

from .cep_engine import CEPEngine
from .fraud_detection import FraudDetectionModel
from .graph_analytics import GraphAnalytics
from .nebula_engine import NebulaRiskEngine
from .risk_scoring import RiskScoringModel
from .ml_classifier import InterpretableClassifier
from .routes import register_routes

DEFAULT_LOG_FORMAT = "%(asctime)s - %(name)s - %(levelname)s - %(message)s"


def _resolve_log_level():
    level_name = os.getenv("RISKCONTROL_LOG_LEVEL", "INFO").upper()
    return getattr(logging, level_name, logging.INFO)


def configure_logging():
    logging.basicConfig(level=_resolve_log_level(), format=DEFAULT_LOG_FORMAT)


class RiskServiceContainer:
    def __init__(self):
        self.fraud_model = FraudDetectionModel()
        self.risk_scoring = RiskScoringModel()
        self.ml_classifier = InterpretableClassifier()
        self.graph_analytics = GraphAnalytics()
        self.cep_engine = CEPEngine()
        self.nebula_engine = NebulaRiskEngine()


def create_app():
    configure_logging()
    app = Flask(__name__)
    services = RiskServiceContainer()
    register_routes(app, services)
    return app
