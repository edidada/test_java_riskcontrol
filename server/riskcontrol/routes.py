import logging
import time

from flask import jsonify, request

logger = logging.getLogger(__name__)


def register_routes(app, services):
    @app.route('/api/nebula/evaluate', methods=['POST'])
    def evaluate_nebula():
        """Nebula风控引擎评估"""
        try:
            event = request.get_json()
            if not event:
                return jsonify({"error": "Invalid request body"}), 400

            logger.info("Nebula evaluation request: %s", event.get("event_id", "unknown"))
            result = services.nebula_engine.evaluate(event)

            return jsonify(result), 200

        except Exception as e:
            logger.error("Nebula evaluation error: %s", str(e))
            return jsonify({"error": str(e)}), 500

    @app.route('/api/python/predict', methods=['POST'])
    def predict_fraud():
        """欺诈检测预测"""
        try:
            data = request.get_json()
            if not data:
                return jsonify({"error": "Invalid request body"}), 400

            logger.info("Fraud prediction request: %s", data.get("transaction_id", "unknown"))
            result = services.fraud_model.predict(data)

            return jsonify(result), 200

        except Exception as e:
            logger.error("Fraud prediction error: %s", str(e))
            return jsonify({"error": str(e)}), 500

    @app.route('/api/python/score', methods=['POST'])
    def calculate_score():
        """风险评分"""
        try:
            data = request.get_json()
            if not data:
                return jsonify({"error": "Invalid request body"}), 400

            user_data = data.get("user_data", {})
            transaction_data = data.get("transaction_data", {})

            logger.info("Risk scoring request: user=%s", user_data.get("user_id", "unknown"))
            result = services.risk_scoring.calculate_score(user_data, transaction_data)

            return jsonify(result), 200

        except Exception as e:
            logger.error("Risk scoring error: %s", str(e))
            return jsonify({"error": str(e)}), 500

    @app.route('/api/python/classify', methods=['POST'])
    def classify_supervised():
        """可解释监督学习分类"""
        try:
            data = request.get_json()
            if not data:
                return jsonify({"error": "Invalid request body"}), 400

            logger.info("Interpretable classify request: %s", data.get("transaction_id", "unknown"))
            result = services.ml_classifier.predict(data)

            return jsonify(result), 200

        except Exception as e:
            logger.error("Interpretable classify error: %s", str(e))
            return jsonify({"error": str(e)}), 500

    @app.route('/api/python/graph', methods=['POST'])
    def analyze_graph():
        """图计算分析"""
        try:
            data = request.get_json()
            if not data:
                return jsonify({"error": "Invalid request body"}), 400

            analysis_type = data.get("analysis_type", "communities")

            logger.info("Graph analysis request: type=%s", analysis_type)

            if analysis_type == "communities":
                services.graph_analytics.build_graph(data.get("network", {}))
                result = services.graph_analytics.detect_communities()
            elif analysis_type == "anomalies":
                result = services.graph_analytics.detect_anomalies()
            elif analysis_type == "centrality":
                result = services.graph_analytics.calculate_centrality()
            elif analysis_type == "link_prediction":
                result = services.graph_analytics.link_prediction(data.get("node_id", ""))
            else:
                return jsonify({"error": "Unknown analysis type"}), 400

            return jsonify(result), 200

        except Exception as e:
            logger.error("Graph analysis error: %s", str(e))
            return jsonify({"error": str(e)}), 500

    @app.route('/api/flink/cep', methods=['POST'])
    def process_cep():
        """Flink CEP复杂事件处理"""
        try:
            event = request.get_json()
            if not event:
                return jsonify({"error": "Invalid request body"}), 400

            logger.info("CEP processing request: %s", event.get("event_id", "unknown"))
            result = services.cep_engine.process_event(event)

            return jsonify(result), 200

        except Exception as e:
            logger.error("CEP processing error: %s", str(e))
            return jsonify({"error": str(e)}), 500

    @app.route('/health', methods=['GET'])
    def health():
        """健康检查"""
        return jsonify({
            "status": "UP",
            "service": "risk-control-ai-server",
            "version": "1.0.0",
            "components": {
                "fraud_detection": "UP",
                "risk_scoring": "UP",
                "graph_analytics": "UP",
                "cep_engine": "UP",
                "nebula_engine": "UP"
            },
            "timestamp": int(time.time() * 1000)
        }), 200
