import logging
import os

from riskcontrol import create_app

app = create_app()
logger = logging.getLogger(__name__)


def _parse_bool(value):
    if value is None:
        return False
    return value.strip().lower() in ("1", "true", "yes", "y", "on")


if __name__ == '__main__':
    host = os.getenv("RISKCONTROL_HOST", "0.0.0.0")
    port = int(os.getenv("RISKCONTROL_PORT", "5000"))
    debug = _parse_bool(os.getenv("RISKCONTROL_DEBUG", "false"))

    logger.info("=" * 60)
    logger.info("Starting AI-Powered Risk Control Server")
    logger.info("=" * 60)
    logger.info("API Endpoints:")
    logger.info("  POST /api/nebula/evaluate  - Nebula风控引擎")
    logger.info("  POST /api/python/predict   - 欺诈检测(机器学习)")
    logger.info("  POST /api/python/score     - 风险评分卡")
    logger.info("  POST /api/python/graph     - 图计算分析")
    logger.info("  POST /api/flink/cep        - CEP复杂事件处理")
    logger.info("  GET  /health              - 健康检查")
    logger.info("=" * 60)
    logger.info("Server starting on http://%s:%s", host, port)

    app.run(host=host, port=port, debug=debug)
