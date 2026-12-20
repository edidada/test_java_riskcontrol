import logging
import time

from flask import jsonify, request

from .graph_analytics import GraphAnalytics

logger = logging.getLogger(__name__)


def register_routes(app, services):
    def json_body():
        data = request.get_json(silent=True)
        return data if isinstance(data, dict) else None

    @app.route('/api/nebula/evaluate', methods=['POST'])
    def evaluate_nebula():
        """Nebula 风控规则引擎评估"""
        try:
            event = json_body()
            if event is None:
                return jsonify({"error": "Invalid request body"}), 400
            logger.info("Nebula evaluation request: %s", event.get("event_id", "unknown"))
            return jsonify(services.nebula_engine.evaluate(event)), 200
        except Exception:
            logger.exception("Nebula evaluation error")
            return jsonify({"error": "internal error"}), 500

    @app.route('/api/python/predict', methods=['POST'])
    def predict_fraud():
        """无监督集成欺诈检测（模型产物加载，缺失时规则兜底）"""
        try:
            data = json_body()
            if data is None:
                return jsonify({"error": "Invalid request body"}), 400
            logger.info("Fraud prediction request: %s", data.get("transaction_id", "unknown"))
            return jsonify(services.fraud_model.predict(data)), 200
        except Exception:
            logger.exception("Fraud prediction error")
            return jsonify({"error": "internal error"}), 500

    @app.route('/api/python/score', methods=['POST'])
    def calculate_score():
        """风险评分卡"""
        try:
            data = json_body()
            if data is None:
                return jsonify({"error": "Invalid request body"}), 400
            user_data = data.get("user_data") if isinstance(data.get("user_data"), dict) else {}
            transaction_data = data.get("transaction_data") if isinstance(data.get("transaction_data"), dict) else {}
            logger.info("Risk scoring request: user=%s", user_data.get("user_id", "unknown"))
            return jsonify(services.risk_scoring.calculate_score(user_data, transaction_data)), 200
        except Exception:
            logger.exception("Risk scoring error")
            return jsonify({"error": "internal error"}), 500

    @app.route('/api/python/classify', methods=['POST'])
    def classify_supervised():
        """可解释监督分类（离线训练产物 + 样本级贡献解释）"""
        try:
            data = json_body()
            if data is None:
                return jsonify({"error": "Invalid request body"}), 400
            logger.info("Interpretable classify request: %s", data.get("transaction_id", "unknown"))
            return jsonify(services.ml_classifier.predict(data)), 200
        except Exception:
            logger.exception("Interpretable classify error")
            return jsonify({"error": "internal error"}), 500

    @app.route('/api/python/graph', methods=['POST'])
    def analyze_graph():
        """图计算分析：每次请求独立构图并实时计算"""
        try:
            data = json_body()
            if data is None:
                return jsonify({"error": "Invalid request body"}), 400
            analysis_type = data.get("analysis_type", "communities")
            network = data.get("network")
            logger.info("Graph analysis request: type=%s", analysis_type)

            analytics = GraphAnalytics()
            if isinstance(network, dict):
                analytics.build_graph(network)

            if analysis_type == "communities":
                result = analytics.detect_communities()
            elif analysis_type == "anomalies":
                result = analytics.detect_anomalies()
            elif analysis_type == "centrality":
                result = analytics.calculate_centrality()
            elif analysis_type == "link_prediction":
                result = analytics.link_prediction(data.get("node_id", ""))
            else:
                return jsonify({"error": "Unknown analysis type"}), 400
            return jsonify(result), 200
        except ValueError as exc:
            logger.warning("Graph analysis validation error: %s", exc)
            return jsonify({"error": "invalid network payload"}), 400
        except Exception:
            logger.exception("Graph analysis error")
            return jsonify({"error": "internal error"}), 500

    @app.route('/api/flink/cep', methods=['POST'])
    def process_cep():
        """CEP 滑动窗口事件模式匹配"""
        try:
            event = json_body()
            if event is None:
                return jsonify({"error": "Invalid request body"}), 400
            logger.info("CEP processing request: %s", event.get("event_id", "unknown"))
            return jsonify(services.cep_engine.process_event(event)), 200
        except Exception:
            logger.exception("CEP processing error")
            return jsonify({"error": "internal error"}), 500

    @app.route('/health', methods=['GET'])
    def health():
        """健康检查：反映真实模型加载状态"""
        info = services.health()
        payload = {
            "service": "risk-control-ai-server",
            "version": "2.0.0",
            "components": info["components"],
            "models_dir": info["models_dir"],
            "status": info["status"],
            "timestamp": int(time.time() * 1000),
        }
        return jsonify(payload), 200