# Python 风控服务去演示化改造方案（模型训练 / 图计算 / CEP）

- 日期：2026-12-20
- 范围：`server/riskcontrol/` 下的模型训练（`fraud_detection.py`、`ml_classifier.py`、`feature_engineering.py`）、图计算（`graph_analytics.py`）、CEP（`cep_engine.py`），以及训练入口、测试与 CI。
- 目标：消除运行时随机合成训练、写死图计算/CEP 结果等演示逻辑，改为**可训练、可加载、可验证、结果由输入真实计算**的实现；补齐 Python 单元测试并接入 GitHub Actions，使 CI 编译与运行测试全部通过。

## 一、改造前的问题清单

| 模块 | 文件 | 现状问题 |
|---|---|---|
| 特征 | `feature_engineering.py` | 使用 Python `hash()` 生成设备风险与"用户位置"，进程重启后数值漂移；`location_change` 无地理含义；特征名与模型输入维度不一致，`velocity` 恒为 0 |
| 欺诈模型 | `fraud_detection.py` | 启动时用 `np.random` 生成 10 维数据训练；推理特征与训练数据无对应关系；IF/LOF/OCSVM 与 AE 的分数方向为"越正常分越高"，却被当作欺诈概率判 `>0.5`；TF→PyTorch→sklearn 优先级导致 PyTorch 实际不生效；`save_models/load_models` 从未调用 |
| 分类模型 | `ml_classifier.py` | 启动时随机合成数据训练；特征名与列错位；XGBoost 解释仅有全局重要性 |
| 图计算 | `graph_analytics.py` | `detect_communities`、`detect_anomalies`、`calculate_centrality`、`link_prediction` 全部返回写死结果，`build_graph` 建完不用 |
| CEP | `cep_engine.py` | 仅按字符串包含判断条件（`AND` 直接置 True）；进程内 buffer 的 `time_window/min_count/events` 字段均未生效 |
| 服务装配 | `app_factory.py` / `routes.py` | 启动即训练；`/health` 恒返回 UP；Graph 共享实例存在并发状态竞争 |
| 依赖与测试 | `requirements.txt` / CI | 同时装 TensorFlow+PyTorch；`server/` 无测试；CI 只跑 Maven |

## 二、目标设计

### 1. 特征工程（`feature_schema.py` + `feature_engineering.py`）
- 固定 10 维特征及顺序，训练与推理共用 `FEATURE_NAMES`：
  `amount_zscore, amount_percentile, frequency_ratio, is_night, is_emulator, location_change, device_risk, hour, day_of_week, velocity`
- 删除 `hash()`：
  - `device_risk` 优先取入参 `device_risk`（0-1）；否则按可解释规则：模拟器 0.9、无设备 0.6、正常设备 0.2；
  - `location_change` 用入参经纬度与 `last_latitude/last_longitude`（或 `home_latitude/home_longitude`）计算**真实 Haversine 距离（km）**，无基准点则为 0。
- `extract_feature_vector()` 严格按 `FEATURE_NAMES` 输出 `(1, 10)` 矩阵，两侧一致。

### 2. 欺诈检测模型（`fraud_detection.py` + `training.py`）
- **离线训练，运行只加载**：`train.py` 产出 `models/fraud_detection.joblib` + `models/autoencoder_torch.pth` + `models/manifest.json`；服务启动 `load_models()`，产物缺失时进入 `DEGRADED` 规则兜底，不在运行时训练。
- **PyTorch 为默认自编码器后端**：移除 TensorFlow 分支与依赖；torch 不可用时回退 sklearn `MLPRegressor`，并在响应中标注 `backend`。
- **统一风险分方向**：约定 `risk ∈ [0,1]`，越大越危险。
  - IF/LOF/OCSVM：`risk_raw = -decision_function(x)`，用训练集 1%/99% 分位做 min-max 归一化并 clip；
  - PyTorch AE：风险 = 重构误差 / 训练集 99.5% 分位误差，clip 到 [0,1]；
  - 等权融合 4 个风险分，阈值取训练集正常样本融合分的 99% 分位（不低于 0.5）。
- **训练数据**：`train.py --data <csv>` 支持真实脱敏 CSV；无数据时 `--bootstrap` 用带固定种子、含明确欺诈模式（大额/夜间/模拟器/高频/异地）的引导数据集，仅用于冷启动与 CI，不作为生产效果依据。
- 模型产物带版本、特征版本、阈值、训练时间与基础统计；`torch.load(..., weights_only=True, map_location="cpu")`。

### 3. 可解释分类器（`ml_classifier.py`）
- 默认逻辑回归（监管友好、可解释），可选 XGBoost；同样由 `train.py` 训练产出 `models/classifier.joblib`，运行时加载，缺失时规则兜底。
- 逻辑回归解释为**样本级线性贡献** `coef * x_scaled`；XGBoost 无 shap 时用 `feature_importances_ * x` 近似并标明方法。

### 4. 图计算（`graph_analytics.py`）
纯 Python 真实实现，每次请求独立实例，避免共享状态：
- 社区发现：无向图标签传播 + 真实模块度 Q 计算；输出每个社区成员、规模、内部密度、模块度、核心节点（内部度排序）。
- 异常检测：
  - `CIRCULAR_TRANSACTION`：DFS 查找长度 2–5 的有向环；
  - `STRUCTURING`：同一节点出现多笔金额落在 [45000, 50000) 的边；
  - `HUB_LAYERING`：出入度均 ≥ 3 的过账节点（分层/中转特征）；
  - `SHELL_COMPANY`：节点特征标记 `is_shell=true` 或 `transaction_count=0` 的空壳特征。
- 中心度：度中心性、接近中心性（BFS）、Brandes 介数中心性（节点数 ≤ 300 精确计算，超出回退度中心性近似）、特征向量中心性（幂迭代）。
- 链接预测：共同邻居 + Adamic-Adar 分数，输出 top-K 候选及理由。
- 空图安全返回空结果。

### 5. CEP（`cep_engine.py`）
按实体键（`user_id/account_id/device_id/entity_id`，缺省 `global`）维护带锁的滑动事件窗口（默认 1 小时，最多 500 条），按时间戳裁剪，真实匹配 5 条模式：
| 模式 | 规则 | 动作 / 级别 |
|---|---|---|
| `rapid_transaction` | 60 秒内 ≥3 笔交易 | ALERT / HIGH |
| `increasing_amount` | 最近连续 3 笔金额逐笔 > 前一笔 × 1.5 | REVIEW / MEDIUM |
| `regular_interval` | ≥5 笔交易且相邻间隔均 < 300 秒 | ALERT / HIGH |
| `night_big_transaction` | 金额 > 50000 且发生在 0–6 点 | BLOCK / CRITICAL |
| `cross_border_rush` | 300 秒内 ≥3 笔跨境事件 | REVIEW / HIGH |

输出包含命中模式的证据（笔数、时间窗、间隔、金额序列等）。

### 6. 服务装配与健康检查
- `RiskServiceContainer(models_dir)` 从环境变量 `RISKCONTROL_MODELS_DIR`（默认 `models`）加载产物；`/health` 返回真实状态：`UP`（模型已加载）、`DEGRADED`（规则兜底）及模型版本/后端。
- 图分析每次请求新建实例；Python 侧路由增加基础请求校验与统一错误响应（不泄露异常细节）。

### 7. 测试与 CI
- 新增 `server/tests/`（pytest）：特征确定性、训练产物与打分方向、分类器可解释、图算法（社区/环/结构/中心性/链接预测）、CEP 五类模式、路由接口。
- GitHub Actions 新增 Python job：安装 CPU 版 torch 与依赖 → `pytest` → `train.py --bootstrap` 生成产物 → 启动 Flask 应用 `test_client` 调 `/health` 验证。

## 三、验收标准
1. 服务启动不再训练模型；模型产物缺失时返回 `DEGRADED` 而不是随机模型。
2. 自编码器默认运行在 PyTorch 后端（CI 镜像安装 CPU torch）。
3. 对同一组构造输入，欺诈交易风险分显著高于正常交易；特征两次计算结果一致。
4. 图接口输出随输入网络变化：构造的环、社区、过账节点、空壳节点均能被识别，中心性/链接预测有真实数值。
5. CEP 对构造的时间序列能命中对应模式，稀疏事件不误报。
6. `pytest` 全部通过；GitHub Actions 的 Maven job 与 Python job 均为绿色。

## 四、实施顺序
1. 本方案文档（本文件）。
2. 特征 schema 与特征工程去随机化。
3. 训练入口 `train.py` + 欺诈模型/分类器改造（离线训练、加载、方向修正）。
4. 图计算与 CEP 真实实现。
5. 装配、路由、健康检查、requirements/Dockerfile 更新。
6. 测试与 CI，本地验证后提交推送。

## 五、实施与验证结果
- 新增/改写文件：
  - `server/riskcontrol/feature_schema.py`（新增，统一 10 维特征契约）
  - `server/riskcontrol/feature_engineering.py`（去 `hash()`、真实 Haversine 位移、统一特征向量）
  - `server/riskcontrol/fraud_detection.py`（离线产物加载、PyTorch 自编码器、风险分方向统一、归一化与阈值标定、缺失产物 `/health=DEGRADED` 规则兜底）
  - `server/riskcontrol/ml_classifier.py`（离线训练逻辑回归/XGBoost、样本级线性贡献解释、降级模式）
  - `server/riskcontrol/training.py`（新增，offline pipeline + bootstrap/CSV 数据装载）
  - `server/train.py`（新增，训练 CLI：`--data` 或 `--bootstrap`）
  - `server/riskcontrol/graph_analytics.py`（真实标签传播社区发现与模块度、DFS 环检测、拆单/过账/空壳识别、度/接近/介数/特征向量中心性、Adamic-Adar 链接预测）
  - `server/riskcontrol/cep_engine.py`（按实体加锁的滑动窗口、5 条真实模式匹配）
  - `server/riskcontrol/app_factory.py`、`routes.py`（真实健康检查、每请求独立图实例、统一错误响应）
  - `server/tests/`（5 个测试文件 + conftest，共 33 个用例）
  - `server/Dockerfile`、`requirements.txt`、`pytest.ini`（移除 TensorFlow、CPU torch、构建期离线训练产物）
  - `.github/workflows/maven.yml`（新增 `python-service` job：pytest + 训练 + Flask 冒烟）
- 本地验证：
  - `python -m pytest -q`：**33 passed**（PyTorch 2.x CPU 环境，自编码器走 torch 后端）；
  - `python train.py --output <tmp> --bootstrap --rows 400 --backend torch`：产物生成成功，`/health` 返回 `UP`、`backend=torch`，构造欺诈交易预测 `fraud_probability=1.0`、`is_fraud=True`。