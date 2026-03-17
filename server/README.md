# 风控HTTP服务 (Python)

## 概述

该服务提供风控核心HTTP接口，覆盖规则评估、欺诈检测、评分卡、图计算与CEP事件处理。代码按模块拆分，便于扩展与运维，适合作为工业级风控服务的骨架实现。

## 模块划分

```
server/
├── app.py
└── riskcontrol/
    ├── __init__.py
    ├── app_factory.py
    ├── routes.py
    ├── feature_engineering.py
    ├── fraud_detection.py
    ├── ml_classifier.py
    ├── risk_scoring.py
    ├── graph_analytics.py
    ├── cep_engine.py
    └── nebula_engine.py
```

- `app.py`：服务入口，读取环境变量并启动HTTP服务
- `riskcontrol/app_factory.py`：应用工厂与依赖注入容器
- `riskcontrol/routes.py`：HTTP路由与请求处理
- `riskcontrol/feature_engineering.py`：特征工程
- `riskcontrol/fraud_detection.py`：欺诈检测模型与推理
- `riskcontrol/ml_classifier.py`：可解释监督学习（优先逻辑回归或XGBoost）
- `riskcontrol/risk_scoring.py`：评分卡模型
- `riskcontrol/graph_analytics.py`：图计算分析
- `riskcontrol/cep_engine.py`：复杂事件处理引擎
- `riskcontrol/nebula_engine.py`：规则评估引擎

## 快速开始

```bash
cd server
pip install -r requirements.txt
python app.py
```

服务默认监听 `http://localhost:5000`。

## 配置

支持以下环境变量：

- `RISKCONTROL_HOST`：监听地址，默认 `0.0.0.0`
- `RISKCONTROL_PORT`：监听端口，默认 `5000`
- `RISKCONTROL_DEBUG`：是否开启调试，默认 `false`
- `RISKCONTROL_LOG_LEVEL`：日志级别，默认 `INFO`

示例：

```bash
set RISKCONTROL_PORT=5001
set RISKCONTROL_DEBUG=true
python app.py
```

## API接口

所有请求体均为JSON，时间戳为毫秒。

### POST /api/nebula/evaluate

规则引擎评估。

请求示例：

```json
{
  "event_id": "evt_001",
  "user_id": "user_001",
  "order_id": "order_001",
  "amount": 60000,
  "daily_amount": 150000,
  "hourly_count": 8,
  "location_count": 1,
  "time_gap": 120,
  "is_new_device": false,
  "is_risk_ip": false,
  "account_age": 72,
  "timestamp": 1709800000000
}
```

响应示例：

```json
{
  "event_id": "evt_001",
  "user_id": "user_001",
  "order_id": "order_001",
  "decision": "REVIEW",
  "score": 30,
  "triggered_rules": [
    {
      "rule_id": "R003",
      "rule_name": "高频交易",
      "rule_code": "HIGH_FREQUENCY",
      "condition": "hourly_count > 20",
      "action": "REVIEW",
      "priority": 3
    }
  ],
  "actions": ["REVIEW"],
  "rule_count": 1,
  "timestamp": 1709800000000
}
```

### POST /api/python/predict

欺诈检测（集成多模型）。输入字段来自交易信息与设备信息。

请求示例：

```json
{
  "transaction_id": "txn_001",
  "user_id": "user_001",
  "amount": 12000,
  "frequency": 6,
  "timestamp": 1709800000000,
  "device_id": "android_abc",
  "latitude": 31.23,
  "longitude": 121.47
}
```

响应示例：

```json
{
  "transaction_id": "txn_001",
  "is_fraud": false,
  "fraud_probability": 0.2145,
  "risk_level": "LOW",
  "model_scores": {
    "isolation_forest": 0.25,
    "local_outlier_factor": 0.22,
    "one_class_svm": 0.21,
    "autoencoder": 0.18
  },
  "recommendation": "ALLOW",
  "timestamp": 1709800000000
}
```

### POST /api/python/classify

监督学习分类（优先逻辑回归或XGBoost），返回可解释结果。

请求示例：

```json
{
  "transaction_id": "txn_001",
  "user_id": "user_001",
  "amount": 12000,
  "frequency": 6,
  "timestamp": 1709800000000,
  "device_id": "android_abc",
  "latitude": 31.23,
  "longitude": 121.47
}
```

响应示例：

```json
{
  "transaction_id": "txn_001",
  "is_fraud": false,
  "probability": 0.2145,
  "model": "LOGISTIC_REGRESSION",
  "explanation": {
    "method": "coefficients",
    "top_features": [
      {"name": "amount_log", "contribution": 0.12}
    ],
    "global_importance": [
      {"name": "amount_log", "weight": 0.35}
    ]
  },
  "timestamp": 1709800000000
}
```

### POST /api/python/score

评分卡模型评估。

请求示例：

```json
{
  "user_data": {
    "user_id": "user_001",
    "age": 28,
    "credit_score": 720,
    "monthly_income": 12000
  },
  "transaction_data": {
    "transaction_id": "txn_001",
    "amount": 30000,
    "daily_frequency": 5,
    "device_risk": 0.2,
    "location_change": 12,
    "timestamp": 1709800000000
  }
}
```

响应示例：

```json
{
  "user_id": "user_001",
  "transaction_id": "txn_001",
  "total_score": 650,
  "risk_level": "MEDIUM",
  "pd_score": 26.8941,
  "recommendation": "MANUAL_REVIEW",
  "timestamp": 1709800000000
}
```

### POST /api/python/graph

图计算分析，支持 `communities`、`anomalies`、`centrality`、`link_prediction`。

请求示例（社区检测）：

```json
{
  "analysis_type": "communities",
  "network": {
    "nodes": [
      {"id": "user_001", "features": {"risk": 0.2}},
      {"id": "user_002", "features": {"risk": 0.8}}
    ],
    "edges": [
      {"from": "user_001", "to": "user_002", "weight": 0.9}
    ]
  }
}
```

请求示例（链接预测）：

```json
{
  "analysis_type": "link_prediction",
  "node_id": "user_001"
}
```

### POST /api/flink/cep

复杂事件处理。

请求示例：

```json
{
  "event_id": "evt_1001",
  "event_type": "transaction",
  "amount": 80000,
  "timestamp": 1709800000000
}
```

### GET /health

通用健康检查。

## 错误响应

```json
{
  "error": "Invalid request body"
}
```

## 生产部署

推荐使用 Gunicorn 运行：

```bash
cd server
gunicorn -w 2 -b 0.0.0.0:5000 app:app
```

## Demo：拉取公开数据并调用分类接口

```bash
cd server
pip install -r requirements.txt
python app.py   # 终端A：启动服务
```

在另一个终端运行：

```bash
cd server
python demo_classify.py --csv server/data/taxi_fare_sample.csv --count 10 --host localhost --port 5000
```

说明：
- 脚本读取本仓库中的 server/data/taxi_fare_sample.csv（来自公开出租车费用样本结构），映射 `fare_amount`→`amount`、`passenger_count`→`frequency`，并调用 POST /api/python/classify
- 输出每条交易的 is_fraud、probability、model 与解释的 top_features，便于在本机快速查看实际效果；你也可以将该 CSV 替换为更大的公开数据镜像进行验证
