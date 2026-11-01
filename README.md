# 工业级风控系统
AML：反洗钱
KYC：了解你的客户（客户尽职调查）
CDD：客户尽职调查
UBO：实际受益人
SAR：可疑交易报告（上报人行）

## 项目简介

这是一个基于Java Spring框架实现的工业级风控系统，包含以下核心功能：

- **规则引擎**：支持灵活的规则配置和执行
- **风险评分**：多维度风险评分模型
- **决策引擎**：基于规则和评分的决策逻辑
- **告警管理**：实时风险告警
- **审核流程**：支持人工审核和申诉
- **报告生成**：自动生成风控报告

## 项目结构

```
test_java_riskcontrol/
├── common/              # 公共模块
│   └── src/
│       └── main/
│           └── java/
│               └── com/
│                   └── riskcontrol/
│                       └── common/
│                           ├── enums/          # 枚举类
│                           └── exception/      # 异常类
│                           └── util/           # 工具类
├── core/                # 核心模块
│   └── src/
│       └── main/
│           └── java/
│               └── com/
│                   └── riskcontrol/
│                       └── core/
│                           ├── model/          # 数据模型
│                           ├── service/        # 核心服务
│                           └── mapper/         # 数据访问层
├── rules/               # 规则引擎模块
│   └── src/
│       └── main/
│           └── java/
│               └── com/
│                   └── riskcontrol/
│                       └── rules/
│                           ├── service/        # 规则引擎服务
│                           └── engine/         # 规则引擎实现
├── api/                 # API模块
│   └── src/
│       └── main/
│           └── java/
│               └── com/
│                   └── riskcontrol/
│                       └── api/
│                           ├── controller/     # REST控制器
│                           └── dto/            # 数据传输对象
├── payment-app/         # 支付应用模块
│   └── src/
│       └── main/
│           └── java/
│               └── com/
│                   └── riskcontrol/
│                       └── payment/
├── aggregation-payment/ # 聚合支付模块
│   └── src/
│       └── main/
│           └── java/
│               └── com/
│                   └── riskcontrol/
│                       └── aggregation/
├── application/         # 主应用模块
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/
│           │       └── riskcontrol/
│           │           └── application/
│           │               ├── config/         # 配置类
│           │               └── RiskControlApplication.java
│           └── resources/
│               ├── application.properties      # 应用配置
│               ├── logback.xml                 # 日志配置
│               └── schema.sql                  # 数据库初始化脚本
└── pom.xml              # 父POM
```

## 技术栈

- **Spring Framework 4.3.30.RELEASE**
- **MyBatis 3.5.13**
- **Druid 1.2.17** (数据库连接池)
- **Lombok 1.18.34**
- **Fastjson2 2.0.43**
- **Hutool 5.8.22**
- **Guava 32.1.2**
- **Logback 1.2.12**

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 5.7+
- Redis (可选)

### 2. 数据库初始化

```bash
mysql -u root -p < application/src/main/resources/schema.sql
```

### 3. 配置应用

编辑 `application/src/main/resources/application.properties`：

```properties
# 数据库配置
spring.datasource.url=jdbc:mysql://localhost:3306/riskcontrol?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_password

# 服务器配置
server.port=8080
```

### 4. 编译项目

```bash
mvn clean install -DskipTests
```

### 5. 运行应用

```bash
cd application
mvn tomcat7:run
```

或直接运行：

```bash
java -jar application/target/riskcontrol-application.war
```

## API接口

### 风控评分接口

```
POST /api/risk/score
```

**请求参数：**
```json
{
  "userId": "user123",
  "orderId": "order123",
  "transactionId": "txn123",
  "amount": 10000,
  "ipAddress": "192.168.1.1"
}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "totalScore": 75,
    "level": "MEDIUM",
    "reason": "大额交易"
  }
}
```

### 风控决策接口

```
POST /api/risk/decision
```

**请求参数：**
```json
{
  "userId": "user123",
  "orderId": "order123",
  "score": 75
}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "decision": "REVIEW",
    "actions": ["SEND_ALERT", "REQUIRE_AUTH"]
  }
}
```

### 获取风控规则

```
GET /api/risk/rules
```

### 创建风控告警

```
POST /api/risk/alert
```

## 核心功能

### 1. 规则引擎

支持多种规则类型：

- **金额规则**：基于交易金额的规则
- **频率规则**：基于交易频率的规则
- **时间规则**：基于交易时间的规则
- **位置规则**：基于地理位置的规则
- **设备规则**：基于设备信息的规则

### 2. 风险评分

多维度风险评分模型：

- 欺诈评分
- 洗钱评分
- 制裁评分
- 信誉评分
- 行为评分
- 异常评分
- 关联评分
- 设备评分
- 位置评分
- 交易评分
- 网络评分

### 3. 决策引擎

基于规则和评分的决策逻辑：

- **通过**：风险等级为LOW
- **审核**：风险等级为MEDIUM
- **拒绝**：风险等级为HIGH
- **冻结**：风险等级为CRITICAL

### 4. 告警管理

实时风险告警：

- 告警级别：LOW, MEDIUM, HIGH, CRITICAL
- 告警状态：NEW, HANDLED, ESCALATED
- 告警类型：交易告警、设备告警、位置告警等

### 5. 审核流程

支持人工审核和申诉：

- 审核状态：PENDING, APPROVED, REJECTED
- 申诉状态：PENDING, REVIEWED, APPEALED
- 反馈类型：审核反馈、申诉反馈

## 扩展开发

### 添加新规则

1. 在 `rules` 模块中创建新的规则类
2. 实现 `RuleEngineService` 接口
3. 在数据库中配置规则

### 添加新评分维度

1. 在 `core` 模块中创建新的评分模型
2. 实现 `RiskScoreService` 接口
3. 在数据库中配置评分规则

### 添加新API接口

1. 在 `api` 模块中创建新的Controller
2. 实现业务逻辑
3. 添加DTO类

## 注意事项

1. 本项目为示例项目，实际生产环境需要进行安全加固
2. 建议使用Redis缓存频繁访问的数据
3. 建议使用消息队列处理异步任务
4. 建议使用分布式锁处理并发问题
5. 建议定期备份风控数据

## 风控系统集成说明

### TH-Nebula星云风控系统集成

本项目集成了TH-Nebula开源风控系统，提供了强大的规则评估能力：

**核心组件：**
- **NebulaRule**：规则模型，包含规则ID、名称、编码、类型、条件、动作、优先级等属性
- **NebulaEvent**：事件模型，包含事件ID、用户ID、交易ID、变量列表等
- **NebulaDecision**：决策模型，包含决策结果（PASS/BLOCK）、原因、分数、触发规则列表、执行动作等
- **SimpleNebulaEngine**：规则引擎实现，支持规则加载、评估、决策等完整流程

**主要功能：**
- 支持条件表达式解析（>、<、>=、<=、==、!=）
- 支持多条件组合（AND逻辑）
- 支持规则优先级和动作执行
- 支持规则的增删改查操作
- 支持规则激活/停用状态管理
- 提供规则评估性能监控（执行时间统计）

**使用场景：**
- 大额交易检测
- 异常行为识别
- 高风险用户识别
- 洗钱行为检测
- 制裁名单匹配

### 机器学习风控模型集成

本项目集成了机器学习风控模型，提供了智能风险预测能力：

**核心组件：**
- **MLModel**：机器学习模型模型，包含模型ID、名称、类型、版本、算法、准确率、精确率、召回率、F1分数等
- **TrainingData**：训练数据模型，包含特征向量、标签、权重等
- **ValidationData**：验证数据模型，包含特征向量、期望标签、实际标签、正确性、置信度等
- **Prediction**：预测结果模型，包含标签、分数、概率分布、预测时间、模型版本等
- **MLModelService**：模型服务接口，定义了模型训练、加载、保存、删除、预测等方法
- **SimpleMLModelService**：模型服务实现，提供完整的模型生命周期管理

**主要功能：**
- 支持模型训练（基于特征向量和标签）
- 支持模型加载和保存
- 支持模型激活/停用
- 支持模型删除
- 支持单次预测（predict）
- 支持分数预测（predictScore）
- 支持标签预测（predictLabel）
- 支持模型准确率计算
- 提供模型版本管理

**使用场景：**
- 欺诈行为预测
- 洗钱行为预测
- 高风险用户识别
- 异常交易检测
- 关联关系预测

### 风控算法模块

本项目实现了完整的风控算法模块，提供多维度风险评分能力：

**核心组件：**
- **Feature**：特征模型，包含特征名称、值、权重等
- **RiskScoreResult**：风险评分结果模型，包含用户ID、订单ID、总分、各维度分数、风险等级、原因、模型版本、计算时间等
- **RiskScoringAlgorithm**：风险评分算法接口，定义了评分计算方法
- **SimpleRiskScoringAlgorithm**：风险评分算法实现，提供多维度风险评分
- **ExampleRiskAlgorithms**：示例算法类，提供大额交易、高频交易、可疑区域等场景的示例

**主要功能：**
- 支持多维度风险评分（欺诈、洗钱、制裁、声誉、行为、异常、关联）
- 支持特征权重配置
- 支持自定义评分规则
- 支持风险等级计算（LOW、MEDIUM、HIGH、CRITICAL）
- 支持原因生成
- 支持评分性能监控（计算时间统计）

**使用场景：**
- 大额交易风险评分
- 高频交易风险评分
- 可疑区域交易风险评分
- 多维度综合风险评分

### 图计算风控

本项目集成了图计算风控能力，提供关系网络分析能力：

**核心组件：**
- **GraphNode**：图节点模型，包含节点ID、类型、属性等
- **GraphEdge**：图边模型，包含边ID、起点、终点、权重等
- **GraphCommunity**：图社区模型，包含社区ID、成员列表、密度、模块度等
- **GraphAnomaly**：图异常模型，包含异常ID、类型、节点ID、描述、分数、检测时间等
- **GraphAlgorithm**：图算法接口，定义了社区检测、异常检测、路径查找等方法
- **SimpleGraphAlgorithm**：图算法实现，提供完整的图计算功能

**主要功能：**
- 支持社区检测（基于深度优先搜索）
- 支持可疑社区检测（基于最小大小和密度）
- 支持路径查找（支持最大深度限制）
- 支持最短路径查找
- 支持邻居节点查找
- 支持中心性计算
- 支持聚类系数计算
- 支持图节点和边的增删改查
- 支持图异常检测（高中心性、高聚类系数）

**使用场景：**
- 识别风险社区（高密度关系网络）
- 检测异常节点（高中心性、高聚类）
- 分析交易关系网络
- 识别关联欺诈网络
- 检测洗钱资金流向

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
