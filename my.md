# server 实现整理

本文档整理 `server` 文件夹下的实现内容，描述模块结构、核心能力、HTTP 接口与运行方式，方便快速理解与二次开发。

## 目录结构

```
server/
├── app.py
├── requirements.txt
└── riskcontrol/
    ├── __init__.py
    ├── app_factory.py
    ├── routes.py
    ├── feature_engineering.py
    ├── fraud_detection.py
    ├── risk_scoring.py
    ├── graph_analytics.py
    ├── cep_engine.py
    └── nebula_engine.py
```

## 模块职责

- `app.py`：服务入口，读取环境变量启动 Flask；只负责启动与基础日志输出。
- `riskcontrol/app_factory.py`：应用工厂与依赖容器，统一初始化风控能力模块并注册路由。
- `riskcontrol/routes.py`：HTTP 路由层，进行请求校验、日志记录与服务编排。
- `riskcontrol/feature_engineering.py`：交易特征工程，负责时间、设备、位置、金额等特征抽取。
- `riskcontrol/fraud_detection.py`：欺诈检测模型，集成 IsolationForest、LOF、OneClassSVM 与自编码器（TF/PyTorch/Sklearn 回退）。
- `riskcontrol/risk_scoring.py`：评分卡模型，依据用户画像与交易行为生成评分与风险等级。
- `riskcontrol/graph_analytics.py`：图计算分析，提供社区发现、异常检测、中心性与链接预测。
- `riskcontrol/cep_engine.py`：CEP 规则与事件匹配，支持时间窗口与条件规则。
- `riskcontrol/nebula_engine.py`：Nebula 风控规则引擎，支持多维度规则评估与决策。

## 关键能力

1. **规则评估**
   - Nebula 规则引擎支持金额、频率、时间、位置、设备、IP、账户等规则。
   - 规则触发后生成决策与动作集合。

2. **欺诈检测**
   - 以特征工程为输入，组合多模型进行异常评分。
   - 支持模型保存与加载，具备降级回退策略。

3. **评分卡**
   - 以年龄、信用分、收入、交易金额/频率等维度加权评分。
   - 输出风险等级、PD 与处理建议。

4. **图计算**
   - 社区检测、异常检测、中心性指标、链接预测。
   - 适用于关系网络风控场景。

5. **CEP 复杂事件处理**
   - 事件模式识别，如短时高频、夜间大额、跨境突增等。

## HTTP 接口

所有请求体为 JSON，时间戳为毫秒。

- `POST /api/nebula/evaluate`：规则引擎评估
- `POST /api/python/predict`：欺诈检测预测
- `POST /api/python/score`：评分卡评估
- `POST /api/python/graph`：图计算分析（`communities`/`anomalies`/`centrality`/`link_prediction`）
- `POST /api/flink/cep`：CEP 事件处理
- `GET /health`：健康检查

## 运行方式

```bash
cd server
pip install -r requirements.txt
python app.py
```

默认监听 `http://localhost:5000`。

## 环境变量

- `RISKCONTROL_HOST`：监听地址，默认 `0.0.0.0`
- `RISKCONTROL_PORT`：监听端口，默认 `5000`
- `RISKCONTROL_DEBUG`：调试开关，默认 `false`
- `RISKCONTROL_LOG_LEVEL`：日志级别，默认 `INFO`

示例：

```bash
set RISKCONTROL_PORT=5001
set RISKCONTROL_DEBUG=true
python app.py
```

## 生产建议

使用 Gunicorn：

```bash
cd server
gunicorn -w 2 -b 0.0.0.0:5000 app:app
```

## 备注

- `requirements.txt` 中包含 Flask、NumPy、Scikit-learn、TensorFlow、PyTorch 等依赖。
- 当前实现侧重工业级结构化组织与可扩展性，规则与模型可按业务场景继续扩展。
