# server 实现整理
是pom.xml parent多模块项目，server是python代码，现在需要加上优先选择逻辑回归或XGBoost，确保模型可解释以满足监管要求。请补充代码
当前选择：优先使用 XGBoost（已加入 requirements），不可用时回退逻辑回归；联系与区别：LR 线性可解释、训练快、稳健；XGBoost 非线性表现更强、鲁棒性好、可输出特征重要性；合规优先 LR，性能/非线性需求强时选 XGBoost；
新增接口 POST /api/python/classify，入参：transaction_id、user_id、amount、frequency、timestamp、device_id、latitude、longitude；出参：is_fraud、probability、model、explanation{method, top_features, global_importance}、timestamp。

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

## 风控系统编程模型

风控系统的编程模型通常可抽象为“数据接入 → 特征与规则 → 模型推理 → 决策编排 → 反馈闭环”的流水线。

1. 数据接入与校验：接收交易、用户、设备、网络与行为数据，进行字段校验与归一化。
2. 特征工程：将原始数据转化为可计算的特征向量与衍生指标，对应 `feature_engineering.py`。
3. 规则评估：执行可解释、可审计的规则策略，输出触发规则与动作，对应 `nebula_engine.py`。
4. 机器学习推理：组合多模型进行异常评分，对应 `fraud_detection.py`。
5. 评分卡评估：对用户画像与交易行为进行加权评分，对应 `risk_scoring.py`。
6. 关系与图分析：识别团伙与异常结构，对应 `graph_analytics.py`。
7. CEP 模式识别：对事件流进行模式检测与预警，对应 `cep_engine.py`。
8. 决策编排与输出：综合评分、规则与模型结果输出决策，并写入日志与监控，对应 `routes.py`。
9. 反馈闭环：将审核结果、拒绝/通过结果回流到特征与模型，不断迭代策略。

## 历史沿革

1. 早期阶段：以黑白名单、固定阈值规则为主，追求快速拦截与可解释性。
2. 评分卡阶段：引入统计模型与分值体系，形成稳定、可控的风险分层。
3. 机器学习阶段：以监督/非监督模型提升识别率，开始使用多模型融合。
4. 实时化阶段：从批处理走向流式实时评估，引入 CEP 与在线特征计算。
5. 关系网络阶段：图计算用于团伙欺诈与关联交易识别。
6. 合规与可解释阶段：监管驱动下强调解释性、可追溯性与审计证据。

## 输入数据

- 用户与账户：`user_id`、账户年龄、实名状态、历史风险标记、KYC/KYB 状态。
- 交易与订单：`order_id`、`transaction_id`、金额、币种、渠道、时间戳、商品/商户信息。
- 设备与网络：`device_id`、设备指纹、IP、代理/VPN、UA、设备风险标签。
- 位置与地理：经纬度、IP 归属地、地址一致性、跨境位置变化。
- 行为与会话：点击流、页面停留、下单路径、频次与速度指标。
- 历史聚合：日累计金额、小时交易频次、近期失败率、拒付率。
- 关系网络：交易网络节点/边、共同设备/地址/账户关联。
- 事件流：`event_id`、`event_type`、窗口内事件序列与统计。
- 外部数据：黑名单、制裁名单、第三方信用与反欺诈共享数据。

接口最小字段映射说明：`/api/nebula/evaluate` 需要规则评估字段；`/api/python/predict` 需要交易与设备/位置字段；`/api/python/score` 需要用户画像与交易字段；`/api/python/graph` 需要网络结构；`/api/flink/cep` 需要事件流字段。

## 输出数据

- 决策结果：`PASS`/`REVIEW`/`BLOCK` 等动作与建议。
- 风险分值：综合风险分、模型概率、评分卡分与 PD。
- 触发规则：规则编号、触发原因、优先级、建议动作。
- 解释与证据：关键特征、异常点、图计算结果或 CEP 模式命中信息。
- 告警与审计：告警级别、审计日志、处理链路与时间戳。

## 应用领域

### 电子商务

典型场景包含账户接管、优惠券与补贴套利、虚假交易、退货欺诈与刷单。风控需要结合用户画像、设备指纹、地址一致性、行为路径与历史履约数据，输出拦截、延迟发货或人工审核策略。

### 移动支付

移动端风险集中在设备安全（Root/Jailbreak）、SIM 卡更换、设备绑定异常、近场支付盗刷与高频小额试探。需要加强设备指纹、地理位置、通信网络与账户绑定关系的联动评估。

### 网络支付

网络支付常见风险包含 CNP 盗刷、卡片测试、拒付、渠道套利与恶意退款。常用手段包括 BIN 国别比对、3DS 挑战策略、交易速度限制与订单一致性核验。

### 国际购汇与兑汇

跨境领域需重点关注 AML/CFT 与制裁合规，风险点包括可疑拆分、资金回流、异常换汇频次、国家/地区高风险属性与资金来源不明。建议将账户画像、交易路径、地理与名单筛查结果结合，输出分层审核与留痕审计。

## 问题与回复整理

1. 阅读 `PROJECT_STRUCTURE.md` 与 `README.md`，理解多模块 Java 风控系统与接口说明。
2. 完善父 `pom.xml`，统一依赖版本与插件配置，保证多模块可编译与版本一致。
3. 将 `server` 目录下 Python 风控服务模块化，拆分为特征工程、规则引擎、评分卡、图计算、CEP 等组件，并保留原有 HTTP 行为。
4. 更新 `server/README.md`，补充模块结构、环境变量、接口示例与生产部署方式。
5. 新增并完善 `my.md`，汇总 server 实现、编程模型、历史沿革、输入输出与应用场景。

## 软件供应商整理

以下为供应商类型与对接要点的整理模板，便于补充具体供应商名称与合作信息。

| 供应商类型 | 典型能力 | 在本项目对接点 | 关键指标 | 备注 |
| --- | --- | --- | --- | --- |
| 规则引擎/决策引擎 | 可解释规则、策略编排、灰度与回溯 | `/api/nebula/evaluate` | 规则命中率、策略延迟、可审计性 | 适配规则 DSL |
| 反欺诈模型服务 | 机器学习评分、模型更新与监控 | `/api/python/predict` | AUC、误报率、实时延迟 | 模型版本治理 |
| 评分卡/信用评估 | 评分卡体系、PD/评级输出 | `/api/python/score` | 评分稳定性、分层分布 | 支持合规解释 |
| 图计算/团伙识别 | 关系网络、社区与异常检测 | `/api/python/graph` | 召回率、团伙发现率 | 图数据质量 |
| CEP/实时风控 | 事件流规则、模式识别 | `/api/flink/cep` | 命中率、处理延迟 | 规则更新效率 |
| 设备指纹与风控数据 | 设备识别、风险标签 | `/api/python/predict` | 覆盖率、误判率 | 合规隐私 |
| 名单与合规数据 | 制裁名单、黑名单、反洗钱 | `/api/nebula/evaluate` | 更新频率、覆盖度 | 监管要求 |
| 身份认证/KYC | 实名校验、活体检测 | 输入数据层 | 通过率、拒绝率 | 合规审计 |
| 支付网关风控 | 交易通道级风控策略 | 交易接入层 | 拒付率、拦截率 | 通道差异化 |
| 日志与监控平台 | 审计日志、告警与指标 | `/health` 与日志链路 | 可观测性、可追溯性 | 安全合规 |

## 供应商评估维度

- 合规与监管匹配度
- 实时性与可用性（SLA）
- 可解释性与可审计性
- 接口稳定性与扩展性
- 模型/规则迭代速度与治理能力
- 数据安全与隐私保护机制
- 成本与计费模式透明度

## 供应商信息模板

```
供应商名称：
供应商类型：
对接模块/接口：
核心能力：
交付与部署方式：
SLA/可用性：
合规与资质：
费用与计费模式：
接入风险与依赖：
```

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
