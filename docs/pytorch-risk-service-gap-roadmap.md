# PyTorch 风控服务对标工业界顶尖水平的差距分析与演进计划

- 分析对象：`server/`（Python Flask 风控推理服务，含 PyTorch 自编码器）
- 关键文件：`app.py`、`riskcontrol/app_factory.py`、`routes.py`、`feature_engineering.py`、`fraud_detection.py`、`ml_classifier.py`、`risk_scoring.py`、`graph_analytics.py`、`cep_engine.py`、`nebula_engine.py`、`Dockerfile`、`requirements.txt`、`k8s/riskcontrol-server-deployment.yaml`
- 结论：**当前属于「结构完整、可演示的 POC 原型」**，与工业界顶尖风控 AI 服务（头部支付/银行/反欺诈厂商的生产系统）在**模型有效性、特征体系、工程化与 MLOps、安全性、可观测性、测试交付**六个维度存在系统性差距。按 5 分制自评约 **1.5 / 5**。
- 最优先事项：先修**模型打分方向疑似反转**、**合成数据训练**、**PyTorch 分支被 TensorFlow 抢占**这三个“正确性”问题，再谈架构升级。

---

## 一、现状画像

### 1. 服务结构
```
Flask 路由 (routes.py)
  └── RiskServiceContainer（app_factory.py，进程内全局单例）
        ├── FraudDetectionModel   ← 无监督集成：IsolationForest / LOF / OneClassSVM / Autoencoder(TF→PyTorch→sklearn)
        ├── InterpretableClassifier ← XGBoost / LogisticRegression（随机合成数据）
        ├── RiskScoringModel      ← 硬编码评分卡 + PD 公式
        ├── GraphAnalytics        ← 图社区/异常/中心性/链接预测（写死结果）
        ├── CEPEngine             ← 进程内事件缓冲 + 5 条模式
        └── NebulaRiskEngine      ← 7 条硬编码规则
```
- 接口：`/api/nebula/evaluate`、`/api/python/predict`、`/api/python/score`、`/api/python/classify`、`/api/python/graph`、`/api/flink/cep`、`/health`
- 运行：`gunicorn -w 4 -b 0.0.0.0:8080 app:app`（Dockerfile:39），镜像同时安装 `tensorflow==2.13.0` 与 `torch==2.0.1`（requirements.txt:7-8）

### 2. PyTorch 实际使用情况
- 唯一的 PyTorch 代码在 `fraud_detection.py`：`AutoencoderPyTorch`（10→64→32→16→32→64→10 的全连接自编码器），50 epoch、batch 32、Adam、MSELoss（`fraud_detection.py:131-212`）。
- **但优先级是 TensorFlow → PyTorch → sklearn**（`fraud_detection.py:101-126`）。只要 TensorFlow 可导入，PyTorch 分支和 `.pth` 模型永远不会被使用（当前 requirements 两个都装，实际跑的是 TensorFlow）。
- 模型保存/加载 `save_models()` / `load_models()`（`fraud_detection.py:410-489`）**从未被启动流程调用**，服务每次启动都会重新训练。

---

## 二、正确性问题（P0，先修这些）

| 编号 | 问题 | 证据 | 影响 |
|---|---|---|---|
| C-1 | **异常分数方向疑似反转** | `fraud_detection.py:282-364`：`IsolationForest/LOF/OneClassSVM.decision_function` 越低越异常，被 `(score - (-0.5))/1` 归一到 [0,1] 后“越异常分越低”；AE 重构误差越大越异常，却算成 `1 - err/10`（`fraud_detection.py:357-358`），同样“越异常分越低”。而 `ensemble_score > 0.5` 被判为欺诈（`:253-260`） | 离群样本得分反而低，正常样本得分高，整体判别方向可能颠倒 |
| C-2 | **训练数据与推理特征不对应** | `fraud_detection.py:62-79`：直接 `np.random` 生成 10 维数据并硬编码均值/方差；`_get_feature_vector`（`:221-240`）再按 10 个固定名字从特征字典取值。两侧的特征含义、尺度并无真实对应关系 | 模型学到的“分布”与线上输入无关，分数无业务含义 |
| C-3 | **特征工程含随机性/无意义特征** | `feature_engineering.py:64` `hash(device_id) % 10 / 10`，`:80-81` 用 `hash(user_id) % 1000 / 100` 当作“用户常驻位置”算 `location_change`。Python `hash()` 默认按进程随机加盐（除非固定 `PYTHONHASHSEED`） | 同设备/同用户重启后特征值漂移；`location_change` 无地理意义 |
| C-4 | **特征名与维度错位** | `feature_engineering.py` 实际输出 15 个特征（amount_log、amount_zscore、amount_percentile、frequency_log、frequency_ratio、hour、day_of_week、is_weekend、is_night、is_rush_hour、device_risk、is_emulator、lat、lon、location_change）；`fraud_detection._get_feature_vector` 只取其中 10 个名字，且 `velocity` 根本不存在（恒为 0），`lat/lon/amount_log/is_weekend/is_rush_hour/frequency_log` 被丢弃 | 一半特征恒为 0 或缺失，模型输入失真 |
| C-5 | **解释型分类器同样是演示逻辑** | `ml_classifier.py:47-77`：1200 正常 + 200 欺诈均为随机合成；`feature_names = sorted(feats.keys())`（15 个）与 10 列随机特征机械截断对应；XGBoost 解释用全局 `feature_importances_` 乘输入值，不是样本级 SHAP | 不符合“可解释满足监管”的目标 |
| C-6 | **模型评估完全缺失** | 无训练/验证/测试划分，无 AUC/KS/召回率、无阈值选择依据，`model_version` 写死 `"sklearn_v1.0"` | 无法证明模型有效，更无法上线 |
| C-7 | **图计算与 CEP 是空壳** | `graph_analytics.py:36-99` `detect_communities`/`detect_anomalies` 返回写死的 3 个社区与固定异常；`build_graph` 建完未被使用。`cep_engine.py` 用进程内 dict 缓冲，`gunicorn -w 4` 下 4 个 worker 状态不共享、无持久化、无水位/乱序处理 | 接口能返回结果，但与输入无关，不能用于生产 |

---

## 三、与工业界顶尖水平的差距对照

> 对标基准：头部支付机构与反欺诈厂商的生产级风控 AI 服务的共性做法（实时特征平台 + 规则/模型/图/大模型多引擎 + 模型全生命周期治理 + 可解释与合规审计 + 毫秒级高可用服务）。

### 1. 模型与算法
| 维度 | 当前实现 | 工业界顶尖做法 | 差距 |
|---|---|---|---|
| 训练数据 | 运行时随机合成 | 实时/离线特征平台供数，标签来自案件审核回流，样本按时间切分，处理样本不平衡与拒绝推断 | 极大 |
| 模型体系 | 3 个经典无监督 + 1 个 AE + 演示 LR/XGB | 监督（XGB/LightGBM/DNN 序列）+ 无监督（AE/孤立森林）+ 图（GNN/团伙）+ 大模型（多模态审核/智能体），按场景融合 | 极大 |
| 自编码器 | 3 层 MLP，10 维输入，无正则/早停/验证 | 变分自编码器/Transformer 序列模型，特征标准化，按重构误差分位数定阈值，生产用 TorchScript/ONNX 导出 | 大 |
| 打分校准 | 硬编码归一化区间 `(-0.5,0.5)`、`max_error=10` | 用验证集做分数校准（Platt/Isotonic），统一映射为可比的欺诈概率/风险分 | 大 |
| 可解释性 | LR 系数 / XGB 全局重要性 | 样本级 SHAP、特征归因落库、拒贷原因可回放，满足监管解释要求 | 大 |
| 阈值与策略 | 代码写死 0.5/0.85/0.6 | 策略配置中心按租户/场景/客群配置，支持冠军-挑战者与灰度 | 大 |
| 监控与迭代 | 无 | PSI/KS 漂移监控、效果日报、自动再训练触发、标签回流闭环 | 极大 |

### 2. 特征与数据
| 维度 | 当前 | 工业界 | 差距 |
|---|---|---|---|
| 特征来源 | 单请求内即时计算 + 随机 hash | 特征平台（Feast/自研）+ Redis 实时特征 + Flink 窗口聚合（近 5 分钟/1 小时/1 天交易次数、金额、设备/IP 关联） | 极大 |
| 线上线下一致性 | 无（训练数据与推理特征无关） | 同一份特征定义，离线回填与在线服务共用，point-in-time 防特征穿越 | 极大 |
| 数据质量 | 无校验 | Schema 校验、缺失/异常值处理、特征血缘、特征覆盖率监控 | 大 |

### 3. 工程架构与性能
| 维度 | 当前 | 工业界 | 差距 |
|---|---|---|---|
| Web 框架 | Flask 同步路由 | FastAPI + uvicorn（异步）或 Java/Go 网关 + Python 推理服务分离 | 中 |
| 推理运行时 | 每 worker 启动时训练 TF/Torch 模型 | 模型离线训练 → 注册中心 → 启动只加载产物；ONNX Runtime / TorchScript / Triton 推理，支持批处理、GPU 可选 | 极大 |
| 启动与内存 | 4 个 gunicorn worker 各自 `RiskServiceContainer()` 初始化并训练，TF + Torch 双框架镜像 >2GB | 单框架、多阶段构建、精简镜像，模型权重挂载/对象存储拉取 | 大 |
| 并发与延迟 | 无并发压测数据，无超时/批处理/缓存 | P99 毫秒级，同步推理 + 特征缓存 + 熔断降级 + 限流；K8s HPA | 大 |
| 可用性 | `/health` 恒返回 UP，组件状态写死 | 真实依赖探活（模型已加载、DB/Redis 可用），就绪与存活分离 | 中 |
| 幂等/状态 | 无状态但 CEP/图状态在进程内 | 状态外置到 Redis/Flink/图数据库，服务水平扩展 | 大 |

### 4. 安全与合规
| 维度 | 当前 | 工业界 | 差距 |
|---|---|---|---|
| 鉴权 | 无任何鉴权，内网谁都能调 | mTLS/HMAC 签名 + 租户隔离 + 最小权限 | 极大 |
| 输入校验 | 仅判断 body 非空 | Pydantic/JSON Schema 全字段校验、长度与范围限制、请求体大小限制 | 大 |
| 错误处理 | 所有异常返回 `{"error": str(e)}` 500 | 统一错误码，内部堆栈只进日志，不对外泄露 | 中 |
| 配置安全 | `RISKCONTROL_DEBUG` 可打开 Werkzeug 调试器 | 生产禁止 debug，配置中心管理 | 中 |
| 模型/产物安全 | `joblib.load`、`torch.load` 无 `weights_only`/`map_location`（`fraud_detection.py:438,478`） | 产物签名校验、来源可信、安全加载 | 中 |
| 审计与隐私 | 日志记录明文交易/用户字段，无脱敏、无审计留痕 | PII 脱敏、访问审计、模型决策证据固化、隐私计算（联邦/MPC） | 极大 |
| 模型治理 | 无模型卡、无变更记录 | 模型注册审批、上线前评审、回滚预案、监管报送材料 | 极大 |

### 5. 可观测性与运维
| 维度 | 当前 | 工业界 | 差距 |
|---|---|---|---|
| 指标 | 无（只有 logging.basicConfig） | Prometheus：QPS、延迟分位、错误率、模型分分布、规则命中率、告警量 | 大 |
| 日志 | 纯文本行日志，含敏感字段 | 结构化 JSON、traceId 贯通、采样与脱敏 | 中 |
| 链路追踪 | 无 | OpenTelemetry/分布式追踪 | 大 |
| 告警 | 无 | 延迟/错误/漂移/特征缺失多级告警 | 大 |

### 6. 测试与交付
| 维度 | 当前 | 工业界 | 差距 |
|---|---|---|---|
| 单元测试 | `server/` 下无任何测试 | pytest 覆盖特征、模型、路由、边界 | 极大 |
| 集成/回归 | 无 | 固定脱敏数据集回归 + 模型效果门禁 | 极大 |
| 压测 | 无 | 上线前压测报告（吞吐、P99、内存） | 大 |
| CI/CD | GitHub Actions 只跑 `mvn package`，未覆盖 Python | Python lint + pytest + 镜像构建 + 漏洞扫描（Trivy） | 大 |
| 部署 | 单 Deployment，4 worker | 灰度/蓝绿、金丝雀、模型版本与镜像版本解耦 | 大 |

---

## 四、自评打分（1-5）

| 维度 | 得分 | 说明 |
|---|---|---|
| 模型有效性 | 1.5 | 合成数据、分数方向存疑、无评估 |
| 特征体系 | 1.0 | 无特征平台，训练与推理不对应 |
| 工程架构 | 2.0 | 模块划分清晰，但运行时与扩展性不足 |
| MLOps | 1.0 | 无注册、无流水线、无监控 |
| 安全合规 | 1.0 | 无鉴权、错误泄露、明文日志 |
| 可观测性 | 1.0 | 仅文本日志，health 是假的 |
| 测试与交付 | 1.0 | Python 无测试，CI 不覆盖 |
| 综合 | **约 1.5** | POC / 演示级，距离生产级有明显鸿沟 |

---

## 五、演进计划

### 阶段 0：正确性与安全基线（1–2 周，必须先做）
目标：模型“算得对”，服务“不被随便调”。

1. 修正异常分数方向：统一约定 `riskScore ∈ [0,1]`，越大越危险。无监督模型用 `-decision_function` 并基于验证集分位数归一化；AE 用重构误差正向映射（误差越大分越高），阈值取验证集 99% 分位。
2. 显式模型后端：新增 `RISKCONTROL_AE_BACKEND=torch|keras|sklearn`，默认 `torch`；拆分 requirements（`requirements-torch.txt`），去掉 TensorFlow 以缩小镜像。
3. 停止启动时训练：训练脚本 `train.py` 离线产出 `models/autoencoder_torch.pth`（保存 `state_dict` + 特征 schema + 阈值 + 版本号），服务启动只 `load`；`torch.load(..., map_location="cpu", weights_only=True)`。
4. 统一特征定义：抽 `feature_schema.py` 声明特征名、顺序、类型、默认值，训练和推理共用；删除 `hash()` 特征，改为显式设备风险分、真实经纬度距离。
5. 路由加固：Pydantic/voluptuous 校验请求体；`app.run` 禁止 debug；全局异常处理器不返回 `str(e)`；加 `X-API-Key`/HMAC 鉴权（与 Java 侧签名方案对齐）和简单限流。
6. 补 pytest：特征工程、模型输出范围、接口 200/400/401/500，接入 CI。

### 阶段 1：可解释、可评估（2–4 周）
目标：模型效果“可量化、可解释、可复现”。

1. 引入脱敏真实数据集（如 Kaggle IEEE-CIS、Lending Club）建立离线评估：时间切分、PR-AUC、AUC、KS、召回率@FPR=0.1%、阈值曲线。
2. 落地 SHAP：树模型 `TreeExplainer`，深度模型 `DeepExplainer`/`GradientExplainer`，输出 top-k 特征贡献并随决策落库。
3. 概率校准：Isotonic/Platt，统一各子模型输出到同一风险概率尺度再融合（当前 0.25 等权融合无依据，改为可学习权重或规则）。
4. 模型与数据版本化：引入 MLflow（或本地 registry 目录 + manifest.json）记录模型版本、训练数据 hash、评估指标、阈值、上线时间；响应中的 `model_version` 从 manifest 读取。
5. 阈值/权重配置化：`config/strategy.yaml` 或配置中心，支持按场景与租户覆盖，输出 `policy_version`。
6. 补模型卡：`docs/model-card-*.md`（用途、数据、指标、局限、适用场景）。

### 阶段 2：服务化与高性能（1–2 月）
目标：达到可上生产的延迟、并发与可观测性。

1. 框架：Flask → FastAPI（异步、自动 OpenAPI、Pydantic 校验），保留 gunicorn + uvicorn worker；推理服务与业务网关解耦。
2. 推理优化：模型导出 TorchScript/ONNX，使用 ONNX Runtime 或 TorchServe/Triton；支持微批（5–10ms 窗口）；特征向量化与缓存（Redis）。
3. 弹性：超时、重试、熔断、降级（模型不可用时回退规则评分并标记 `DEGRADED`）；K8s HPA + PDB；readiness 检查模型已加载。
4. 可观测：Prometheus 指标（QPS、P50/P95/P99、错误率、模型分分布、规则命中、降级次数）、结构化 JSON 日志、traceId 贯穿 Java ↔ Python。
5. 压测与 SLO：目标单实例 P99 < 50ms、峰值 QPS 按业务定（如 500–1000），内存 < 1.5GB；输出压测报告。
6. CI/CD：GitHub Actions 增加 Python lint（ruff）+ pytest + coverage + Docker 构建 + Trivy 扫描；镜像 tag 与 git sha 绑定。

### 阶段 3：图、序列与大模型（2–3 月）
目标：补齐团伙欺诈、行为序列与大模型能力，做到“有真实计算”。

1. 图：`graph_analytics.py` 接入 NebulaGraph/Neo4j 或按需引入 DGL/PyG 训练 GraphSAGE/RGCN；实现真实的社区发现（Louvain）、环路检测、中心性；图特征接入风控决策。
2. 序列：基于用户行为序列训练 LSTM/Transformer（PyTorch），识别盗号、养号、批量注册等模式，与自编码器、树模型融合。
3. 多模态/大模型：证件与页面篡改检测（视觉模型）、合同/材料审核与案件摘要（RAG + 规则校验），参考翼支付 RiskMNM/RiskAgent 思路但按自身数据量裁剪。
4. 特征平台：引入 Feast 或轻量自研特征服务，保证离线训练与在线推理同一份特征定义，支持 point-in-time 回填。
5. 实验平台：冠军-挑战者、影子流量、A/B 分流，指标按策略版本对比。

### 阶段 4：治理与体系化（持续）
1. 模型风险管理：模型分级、上线评审、定期回测、下线机制；模型卡与决策日志满足审计。
2. 漂移监控与自迭代：PSI/KS 监控特征与分数分布，超阈值告警；标签回流 → 自动重训 → 评估门禁 → 人工审批上线。
3. 隐私与合规：PII 分级脱敏、密钥管理、联邦学习/隐私计算（跨机构联合建模）、等保/监管报送材料。
4. 安全加固：mTLS、WAF、依赖漏洞扫描、渗透测试、最小权限 RBAC。

---

## 六、量化目标（SLO / KPI）

| 指标 | 当前 | 阶段 2 目标 | 阶段 3 目标 |
|---|---|---|---|
| 推理 P99 延迟 | 未测（Flask 同步） | < 50 ms | < 30 ms |
| 单实例吞吐 | 未测 | ≥ 500 QPS | ≥ 1000 QPS |
| 服务可用性 | 无 SLA | 99.9% | 99.95% |
| 模型离线 AUC / KS | 无 | AUC ≥ 0.80 / KS ≥ 0.25 | AUC ≥ 0.85 / KS ≥ 0.30 |
| 特征 PSI | 无监控 | 日监控，PSI < 0.1 | 实时监控 + 自动告警 |
| 单元测试覆盖率 | 0 | ≥ 70%（核心模块） | ≥ 80% |
| 可解释输出 | 全局重要性 | 样本级 SHAP top-5 落库 | 全链路解释证据可回放 |

---

## 七、立即可以做的 10 个改动（quick wins）

1. `fraud_detection.py:357-358`：修正自编码器分数方向（`anomaly_score = min(error / threshold, 1.0)`），并同步修正 IF/LOF/OCSVM 的归一化方向。
2. `fraud_detection.py:100-126`：增加后端环境变量，默认走 PyTorch，删除/隔离 TensorFlow 分支。
3. `app_factory.py:26-33`：启动时只加载模型产物，不训练；产物不存在时快速失败并暴露在 readiness。
4. `feature_engineering.py:64,80-81`：移除 `hash()` 特征，替换为可复现的设备风险分与真实地理距离（需用户常驻位置数据）。
5. `fraud_detection.py:221-240`：特征名与顺序改为从 `feature_schema.py` 读取，与训练一致。
6. `routes.py`：统一异常处理，不返回 `str(e)`；增加请求体校验与鉴权。
7. `server/Dockerfile:23-24`：拆分 torch 专属 requirements，去掉 tensorflow，减小镜像。
8. `app_factory.py` + `/health`：返回真实组件状态（模型是否加载、版本、后端类型）。
9. 新增 `server/tests/`：特征、模型输出范围、接口鉴权/校验用例，并接入 `.github/workflows`。
10. 新增 `serving/manifest.json`（模型版本、特征 schema、阈值、训练时间）随镜像发布。

---

## 八、总结

当前 PyTorch 风控服务的**代码组织是清晰的**（特征、模型、评分、图、CEP、规则分模块），但**内核是演示级**：数据是合成的、训练与推理特征不对应、异常分数方向存疑、图与 CEP 为静态假数据、PyTorch 分支实际未启用、没有评估与测试、没有鉴权与监控。工业界顶尖水平的本质差异不在“用了什么框架”，而在**数据与标签闭环、特征一致性、模型可验证与可解释、工程高可用与全链路治理**。

建议按「**阶段 0 修正正确性 → 阶段 1 评估与可解释 → 阶段 2 服务化与可观测 → 阶段 3 图/序列/大模型 → 阶段 4 治理体系**」推进，每个阶段都设定可验收的指标（见第六节），避免在错误的基础上做大做强。