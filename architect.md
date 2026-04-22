# 工业级风控系统架构设计

## 1. 文档目标

本文档基于当前仓库的 `summary.md`、`README.md`、`PROJECT_STRUCTURE.md`、`SECURITIES_RISK_CONTROL_README.md` 等本地文档，重新给出一版面向生产的工业级风控系统设计方案，重点解决以下问题：

- Java 作为统一对外服务入口，而不是只提供控制器骨架
- 在线风控、证券风控、AML、告警、人工审核形成统一闭环
- 规则、模型、名单、特征、决策、审计全部可追溯、可版本化
- 支持第三方系统通过稳定的 Java HTTP API 接入
- 数据库设计围绕“请求、决策、命中明细、告警、案件、反馈、AML”展开

本文档覆盖：

- 目标架构
- 模块重构建议
- 详细设计
- 数据库表结构设计
- Java HTTP API 设计

---

## 2. 设计原则

### 2.1 核心原则

1. **Java 统一外部接口**
   所有第三方系统只调用 Java 服务，Python 模型服务、图分析服务仅作为内部依赖，不直接对外暴露。

2. **模块化单体优先，服务化演进**
   当前仓库仍适合先落为“模块化单体 + 事件驱动”，而不是一开始拆成大量微服务。这样能降低事务复杂度、缩短建设周期，同时保留未来拆分空间。

3. **实时决策与异步闭环分离**
   在线决策链路必须低延迟；告警、案件、报送、统计、回流训练等采用异步处理。

4. **规则优先、模型增强、决策编排**
   规则负责强约束和可解释性，模型负责补充识别率，最终由统一决策引擎做结果编排。

5. **可审计、可回放、可版本化**
   每次决策必须记录请求快照、规则版本、模型版本、特征快照、命中明细、动作结果。

6. **多租户、多渠道、幂等**
   支持多个合作方、多个业务产品线、多个渠道统一接入；所有核心接口必须具备幂等能力。

### 2.2 非功能目标

- 在线单笔决策 RT：P95 < 150ms，P99 < 300ms
- 可用性：>= 99.9%
- 幂等去重：同一 `partner_request_id + tenant_id` 只处理一次
- 全链路追踪：请求、规则、模型、动作、异步事件全链路可查询
- 横向扩展：无状态 API 节点可扩容
- 安全合规：鉴权、签名、审计、脱敏、最小权限、监管留痕

---

## 3. 当前系统问题总结

根据 `summary.md`，当前代码存在以下结构性问题：

- Java 虽已能启动 Spring Boot，但核心风控服务仍未形成真正可用的业务链路
- `RiskDecisionServiceImpl`、`RiskScoreServiceImpl` 仍然是占位实现
- 证券/AML 有部分可用逻辑，但主要基于内存结构，缺少持久化和闭环
- Python 服务可运行，但不宜直接作为第三方外部入口
- 外部系统接入、规则、模型、告警、案件、反馈之间没有统一数据主线
- 当前数据库脚本字段过多且结构失衡，缺少围绕真正业务闭环的层次化设计

因此，新架构的重点不是继续堆接口，而是建立清晰的风控主线：

**接入 -> 上下文组装 -> 特征计算 -> 规则执行 -> 模型推理 -> 决策编排 -> 动作执行 -> 告警/案件 -> 反馈回流**

---

## 4. 目标总体架构

## 4.1 架构选型

建议采用：

- **架构风格**：模块化单体（Modular Monolith）+ 事件驱动（Outbox + MQ）
- **对外入口**：Java Spring Boot
- **核心存储**：MySQL 8.0
- **缓存**：Redis
- **消息总线**：Kafka 或 RocketMQ
- **检索分析**：Elasticsearch / OpenSearch（可选）
- **模型服务**：Python 内部服务，Java 通过 Model Gateway 调用
- **监控链路**：Prometheus + Grafana + Loki/ELK + OpenTelemetry

## 4.2 总体分层

```mermaid
flowchart LR
    A[第三方系统/柜台系统/支付系统] --> B[Java HTTP API]
    B --> C[接入层 Access Layer]
    C --> D[风控编排层 Orchestrator]
    D --> E[特征服务 Feature Service]
    D --> F[规则引擎 Rule Engine]
    D --> G[模型网关 Model Gateway]
    D --> H[决策引擎 Decision Engine]
    H --> I[动作引擎 Action Engine]
    I --> J[告警中心 Alert Center]
    I --> K[案件中心 Case Center]
    I --> L[AML 子系统]
    D --> M[(MySQL)]
    D --> N[(Redis)]
    D --> O[Outbox/Event Bus]
    O --> J
    O --> K
    O --> L
    O --> P[报表/统计/训练回流]
    G --> Q[Python Model Service]
```

## 4.3 关键判断

### 为什么不直接让 Python 对外

- 外部接入、鉴权、幂等、审计、名单、案件、规则、人工审核通常由 Java 平台统一承接更稳定
- 模型服务应该是内部能力，而不是外部平台入口
- 监管和企业接入更偏好稳定的统一 API、版本治理、审计链路

### 为什么先模块化单体

- 当前代码和仓库结构已经是单仓多模块
- 风控决策链路天然有强事务一致性要求
- 先统一内聚，后续再按边界拆服务，风险最小

---

## 5. 推荐模块重构

## 5.1 模块划分

建议将现有模块重构为如下逻辑边界：

### `boot-app`

职责：

- Spring Boot 启动
- 配置装配
- 组件扫描
- 中间件接入
- 健康检查、指标暴露

### `common-kernel`

职责：

- 通用枚举
- 响应模型
- 异常体系
- Trace/RequestId/Idempotency 工具
- 脱敏、签名、时间、JSON 工具

### `domain-risk`

职责：

- 风控主领域模型
- 风控请求、决策、命中、动作、告警、案件、反馈等领域对象

### `domain-securities`

职责：

- 证券交易、账户、持仓、资金流水
- 证券风控策略模型

### `domain-aml`

职责：

- AML 客户评级
- 大额交易
- 可疑交易
- 名单筛查
- AML 报送记录

### `engine-feature`

职责：

- 在线特征计算
- 外部聚合特征读取
- 特征快照落库

### `engine-rule`

职责：

- 规则定义、规则版本、规则编译、规则执行
- 决策表、规则组、规则集、灰度发布

### `engine-model`

职责：

- Java 侧模型调用网关
- 统一封装 Python/外部模型服务
- 模型版本、超时、熔断、降级、回退

### `engine-decision`

职责：

- 统一决策编排
- 规则分、模型分、策略优先级融合
- 输出 PASS/REVIEW/REJECT/BLOCK/FREEZE

### `application-service`

职责：

- 用例编排
- 接入请求转领域命令
- 调用 feature/rule/model/decision/action

### `infrastructure-persistence`

职责：

- MyBatis Mapper
- Repository 实现
- 数据对象 DO
- Outbox 落库

### `infrastructure-integration`

职责：

- 柜台系统、账户系统、名单系统、模型服务、消息总线等适配器

### `interfaces-http`

职责：

- Java HTTP Controller
- DTO/VO
- 接口鉴权、幂等、签名校验

### `interfaces-job`

职责：

- 定时任务
- 规则生效
- 模型版本切换
- 案件 SLA 超时扫描

### `interfaces-message`

职责：

- MQ 消费者
- 异步动作处理
- 告警、案件、报表、训练反馈订阅

---

## 6. 核心业务域设计

## 6.1 风控统一主线

统一使用 `RiskDecisionRequest` 作为在线风控入口抽象，核心字段包括：

- `tenantId`
- `partnerCode`
- `channelCode`
- `sceneCode`
- `productCode`
- `partnerRequestId`
- `eventType`
- `subjectType`
- `subjectId`
- `accountId`
- `deviceId`
- `ip`
- `location`
- `amount`
- `currency`
- `occurTime`
- `ext`

### 场景类型

- 支付前置风控
- 提现风控
- 登录/注册风控
- 证券交易风控
- AML 大额交易识别
- AML 可疑交易识别
- 人工审核复核

## 6.2 决策结果标准化

统一决策结果枚举：

- `PASS`
- `REVIEW`
- `REJECT`
- `BLOCK`
- `FREEZE`

统一返回结构包含：

- 风险等级
- 决策动作
- 风险分
- 命中规则列表
- 模型结果列表
- 建议动作
- 决策流水号
- 规则版本/模型版本/策略版本

## 6.3 动作类型

- `ALLOW`
- `DENY`
- `HOLD`
- `REQUIRE_OTP`
- `REQUIRE_FACE_VERIFY`
- `CREATE_ALERT`
- `CREATE_CASE`
- `REPORT_AML`
- `FREEZE_ACCOUNT`
- `LIMIT_TRADING`

---

## 7. 详细设计

## 7.1 在线决策链路

### 处理步骤

1. API 网关接收请求，校验签名、租户、渠道、权限
2. 幂等校验，若重复则返回历史结果
3. 落请求主记录 `rc_decision_request`
4. 构造 `RiskContext`
5. 读取缓存和外部系统，补齐画像、历史统计、名单、设备、地理信息
6. 生成在线特征并落 `rc_feature_snapshot`
7. 执行规则引擎，生成规则命中明细
8. 调用模型网关，获取模型评分和解释
9. 决策引擎按策略编排输出最终结果
10. 落 `rc_decision_result`、`rc_rule_hit_detail`、`rc_model_result`
11. 根据动作同步返回结果，同时写出 outbox
12. 异步消费 outbox，创建告警、案件、报送、通知

### 链路要求

- 同步链路只做最必要动作
- 所有耗时外部调用必须有超时和降级
- 模型调用失败不能直接拖垮主链路
- 必须支持规则-only 降级模式

## 7.2 规则引擎设计

### 规则层次

- 策略集 `Policy Set`
- 策略版本 `Policy Version`
- 规则组 `Rule Group`
- 规则定义 `Rule Definition`
- 规则版本 `Rule Version`
- 动作模板 `Action Template`

### 规则分类

- 金额类
- 频率类
- 时间类
- 地域类
- 设备类
- 网络类
- 名单类
- 证券交易类
- AML 类
- 组合策略类

### 能力要求

- 支持灰度发布
- 支持启停和回滚
- 支持表达式校验
- 支持规则优先级
- 支持场景隔离
- 支持租户隔离

## 7.3 模型网关设计

### 目标

将 Python / 外部模型服务全部收敛到 Java 内部统一调用接口。

### 功能

- 模型注册
- 模型版本管理
- 模型路由
- 超时控制
- 熔断降级
- 模型结果标准化
- 解释性字段透传

### 标准模型结果

- `modelCode`
- `modelVersion`
- `score`
- `probability`
- `riskLevel`
- `decisionSuggestion`
- `explanation`
- `latencyMs`

## 7.4 决策引擎设计

### 输入

- 请求上下文
- 规则命中结果
- 模型结果
- 名单命中
- 历史反馈

### 输出

- 最终决策
- 综合风险分
- 触发原因
- 动作清单
- 审计信息

### 编排策略

- 黑名单/监管强规则最高优先级
- 规则拒绝可直接覆盖模型放行
- 模型高风险 + 中等级规则命中可进入人工审核
- 白名单只在低风险场景下生效，不覆盖强监管约束

## 7.5 告警与案件设计

### 告警中心

负责：

- 实时告警生成
- 告警聚合
- 重复告警压缩
- 告警升级

### 案件中心

负责：

- 人工审核案件创建
- 审核分派
- 审核流转
- 审核结论记录
- 反馈回流

### 案件流转状态

- `CREATED`
- `PENDING_ASSIGN`
- `PENDING_REVIEW`
- `IN_REVIEW`
- `APPROVED`
- `REJECTED`
- `ESCALATED`
- `CLOSED`

## 7.6 AML 专项设计

AML 子系统独立管理以下能力：

- 客户风险评级
- 大额交易识别
- 可疑交易识别
- 名单筛查
- AML 报送记录

识别结果同样纳入统一告警和案件中心，但保留 AML 专属表和报送链路。

## 7.7 幂等、审计、回放

### 幂等

幂等键建议：

- `tenant_id + partner_code + scene_code + partner_request_id`

### 审计

每次请求都记录：

- 原始报文
- 请求头
- 解析结果
- 决策结果
- 规则版本
- 模型版本
- 操作人/系统

### 回放

支持基于历史请求记录对某次请求进行离线重算，用于：

- 问题排查
- 规则回溯
- 模型效果评估

---

## 8. 部署设计

## 8.1 生产部署建议

- `riskcontrol-api`：无状态 API 节点，至少 2 台
- `riskcontrol-worker`：异步任务/消息消费节点，至少 2 台
- `mysql`：主从或 MGR
- `redis`：哨兵或集群
- `mq`：Kafka/RocketMQ 集群
- `python-model-service`：内部服务，多副本

## 8.2 配置中心

建议接入：

- Nacos / Apollo / Spring Cloud Config

配置类型：

- 数据源配置
- MQ 配置
- 模型网关配置
- 规则开关
- 限流阈值
- 黑白名单缓存 TTL

## 8.3 可观测性

核心指标：

- 请求量、成功率、拒绝率、人工审核率
- 规则命中率
- 模型调用耗时、失败率
- 告警量、案件量、SLA 超时量
- AML 报送量

日志分类：

- 接入日志
- 决策日志
- 动作日志
- 错误日志
- 审计日志

---

## 9. 数据库设计

## 9.1 设计原则

- 数据库：MySQL 8.0
- 字符集：`utf8mb4`
- 主键：`BIGINT` 或 `VARCHAR(64)` 雪花 ID
- 时间字段统一：`create_time`、`update_time`
- 多租户字段统一：`tenant_id`
- 核心请求表、决策表、命中表保留 `request_id`
- 高频查询字段单独建索引
- 大表按月归档或按 `create_time` 分区

## 9.2 数据库划分建议

建议逻辑上分为三类库：

### `risk_core`

存放：

- 请求、决策、规则、模型、命中、特征、动作、幂等、Outbox

### `risk_ops`

存放：

- 告警、案件、审核、反馈、操作日志

### `risk_aml`

存放：

- AML 客户评级、大额交易、可疑交易、AML 报送

---

## 10. 核心表结构设计

以下为推荐核心表结构。字段命名采用 `snake_case`。

## 10.1 租户与接入

### `rc_tenant`

用途：租户主表。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| tenant_id | varchar(64) UK | 租户编码 |
| tenant_name | varchar(128) | 租户名称 |
| status | tinyint | 0停用 1启用 |
| contact_name | varchar(64) | 联系人 |
| contact_phone | varchar(32) | 联系方式 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

### `rc_partner_app`

用途：第三方调用方配置。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| tenant_id | varchar(64) IDX | 租户编码 |
| partner_code | varchar(64) UK | 合作方编码 |
| app_id | varchar(64) UK | 应用 ID |
| app_secret | varchar(256) | 密钥密文 |
| sign_type | varchar(32) | HMAC/RSA |
| ip_whitelist | text | IP 白名单 |
| status | tinyint | 状态 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

## 10.2 请求与决策

### `rc_decision_request`

用途：在线风控请求主表。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| request_id | varchar(64) UK | 平台请求号 |
| tenant_id | varchar(64) IDX | 租户编码 |
| partner_code | varchar(64) IDX | 合作方编码 |
| partner_request_id | varchar(128) | 第三方请求号 |
| scene_code | varchar(64) IDX | 场景编码 |
| product_code | varchar(64) | 产品编码 |
| event_type | varchar(64) | 事件类型 |
| subject_type | varchar(32) | USER/ACCOUNT/ORDER |
| subject_id | varchar(64) IDX | 主体 ID |
| account_id | varchar(64) | 账户 ID |
| order_id | varchar(64) | 订单 ID |
| transaction_id | varchar(64) | 交易 ID |
| amount | decimal(18,2) | 金额 |
| currency | varchar(16) | 币种 |
| occur_time | datetime | 事件发生时间 |
| request_status | varchar(32) | RECEIVED/PROCESSED/FAILED |
| raw_payload | json | 原始报文 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

索引建议：

- `uk_request_id`
- `idx_tenant_partner_scene`
- `idx_subject_id`
- `idx_create_time`
- `uk_tenant_partner_req(tenant_id, partner_code, partner_request_id, scene_code)`

### `rc_decision_result`

用途：最终决策结果表。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| request_id | varchar(64) UK | 平台请求号 |
| tenant_id | varchar(64) IDX | 租户编码 |
| scene_code | varchar(64) IDX | 场景编码 |
| policy_set_code | varchar(64) | 策略集 |
| policy_version | varchar(32) | 策略版本 |
| final_decision | varchar(32) IDX | PASS/REVIEW/REJECT/BLOCK |
| risk_level | varchar(32) | 风险等级 |
| total_score | decimal(10,4) | 综合风险分 |
| hit_rule_count | int | 命中规则数 |
| hit_model_count | int | 命中模型数 |
| suggestion_actions | json | 建议动作 |
| reason_summary | varchar(512) | 决策摘要 |
| cost_ms | int | 耗时 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

### `rc_feature_snapshot`

用途：在线特征快照。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| request_id | varchar(64) IDX | 请求号 |
| feature_version | varchar(32) | 特征版本 |
| subject_id | varchar(64) IDX | 主体 ID |
| feature_json | json | 特征快照 |
| hash_value | varchar(64) | 快照 hash |
| create_time | datetime | 创建时间 |

### `rc_rule_hit_detail`

用途：规则命中明细。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| request_id | varchar(64) IDX | 请求号 |
| rule_code | varchar(64) IDX | 规则编码 |
| rule_version | varchar(32) | 规则版本 |
| rule_name | varchar(128) | 规则名称 |
| hit_flag | tinyint | 是否命中 |
| hit_score | decimal(10,4) | 规则贡献分 |
| priority | int | 优先级 |
| hit_detail | json | 命中明细 |
| create_time | datetime | 创建时间 |

### `rc_model_result`

用途：模型调用结果明细。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| request_id | varchar(64) IDX | 请求号 |
| model_code | varchar(64) IDX | 模型编码 |
| model_version | varchar(32) | 模型版本 |
| score | decimal(10,4) | 风险分 |
| probability | decimal(10,4) | 概率 |
| decision_suggestion | varchar(32) | 模型建议 |
| explanation_json | json | 解释信息 |
| latency_ms | int | 耗时 |
| status | varchar(32) | SUCCESS/TIMEOUT/DEGRADE |
| create_time | datetime | 创建时间 |

## 10.3 策略、规则、模型

### `rc_policy_set`

用途：策略集主表。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| tenant_id | varchar(64) IDX | 租户编码 |
| scene_code | varchar(64) IDX | 场景编码 |
| policy_set_code | varchar(64) UK | 策略集编码 |
| policy_set_name | varchar(128) | 策略集名称 |
| status | tinyint | 状态 |
| current_version | varchar(32) | 当前生效版本 |
| description | varchar(512) | 描述 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

### `rc_rule_def`

用途：规则定义表。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| tenant_id | varchar(64) IDX | 租户编码 |
| rule_code | varchar(64) UK | 规则编码 |
| rule_name | varchar(128) | 规则名称 |
| rule_type | varchar(64) IDX | 类型 |
| scene_code | varchar(64) IDX | 场景 |
| status | tinyint | 状态 |
| owner | varchar(64) | 负责人 |
| description | varchar(512) | 描述 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

### `rc_rule_version`

用途：规则版本表。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| rule_code | varchar(64) IDX | 规则编码 |
| version_no | varchar(32) | 版本号 |
| expression | text | 规则表达式 |
| params_json | json | 参数 |
| action_json | json | 动作模板 |
| priority | int | 优先级 |
| effect_status | varchar(32) | DRAFT/TEST/ONLINE/OFFLINE |
| checksum | varchar(64) | 校验值 |
| publisher | varchar(64) | 发布人 |
| publish_time | datetime | 发布时间 |
| create_time | datetime | 创建时间 |

唯一约束建议：

- `uk_rule_version(rule_code, version_no)`

### `rc_model_registry`

用途：模型注册表。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| tenant_id | varchar(64) IDX | 租户编码 |
| model_code | varchar(64) UK | 模型编码 |
| model_name | varchar(128) | 模型名称 |
| model_type | varchar(64) | LR/XGBOOST/GRAPH |
| service_type | varchar(32) | LOCAL/REMOTE/PYTHON |
| endpoint | varchar(256) | 调用地址 |
| timeout_ms | int | 超时 |
| status | tinyint | 状态 |
| current_version | varchar(32) | 当前版本 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

### `rc_model_version`

用途：模型版本表。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| model_code | varchar(64) IDX | 模型编码 |
| version_no | varchar(32) | 版本号 |
| feature_schema | json | 特征 schema |
| threshold_json | json | 阈值配置 |
| route_weight | int | 灰度权重 |
| effect_status | varchar(32) | DRAFT/ONLINE/OFFLINE |
| publisher | varchar(64) | 发布人 |
| publish_time | datetime | 发布时间 |
| create_time | datetime | 创建时间 |

## 10.4 名单、动作、告警、案件

### `rc_list_entry`

用途：黑名单、白名单、灰名单、监管名单统一表。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| tenant_id | varchar(64) IDX | 租户编码 |
| list_type | varchar(32) IDX | BLACK/WHITE/GREY/SANCTION |
| subject_type | varchar(32) | USER/ACCOUNT/DEVICE/IP |
| subject_value | varchar(128) IDX | 名单值 |
| source | varchar(64) | 来源 |
| start_time | datetime | 生效开始 |
| end_time | datetime | 生效结束 |
| status | tinyint | 状态 |
| reason | varchar(512) | 原因 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

### `rc_action_task`

用途：决策后动作执行任务。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| request_id | varchar(64) IDX | 请求号 |
| action_type | varchar(64) IDX | 动作类型 |
| action_payload | json | 动作参数 |
| execute_status | varchar(32) | PENDING/SUCCESS/FAILED |
| retry_count | int | 重试次数 |
| next_retry_time | datetime | 下次重试 |
| result_msg | varchar(512) | 结果 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

### `rc_alert`

用途：告警主表。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| alert_id | varchar(64) UK | 告警号 |
| request_id | varchar(64) IDX | 请求号 |
| tenant_id | varchar(64) IDX | 租户编码 |
| scene_code | varchar(64) IDX | 场景编码 |
| alert_type | varchar(64) | 告警类型 |
| alert_level | varchar(32) IDX | LOW/MEDIUM/HIGH/CRITICAL |
| subject_id | varchar(64) IDX | 主体 ID |
| final_decision | varchar(32) | 决策结果 |
| alert_status | varchar(32) IDX | NEW/ASSIGNED/HANDLED/CLOSED |
| title | varchar(256) | 标题 |
| content | varchar(1024) | 内容 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

### `rc_case`

用途：人工审核案件主表。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| case_id | varchar(64) UK | 案件号 |
| request_id | varchar(64) IDX | 请求号 |
| alert_id | varchar(64) IDX | 关联告警 |
| tenant_id | varchar(64) IDX | 租户编码 |
| case_type | varchar(64) | 案件类型 |
| case_status | varchar(32) IDX | 状态 |
| priority | varchar(32) | 优先级 |
| assignee | varchar(64) IDX | 当前处理人 |
| sla_deadline | datetime | SLA 截止 |
| review_result | varchar(32) | 审核结果 |
| review_comment | varchar(1024) | 审核意见 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

### `rc_case_log`

用途：案件流转日志。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| case_id | varchar(64) IDX | 案件号 |
| action | varchar(64) | 操作 |
| operator_id | varchar(64) | 操作人 |
| from_status | varchar(32) | 原状态 |
| to_status | varchar(32) | 新状态 |
| comment | varchar(1024) | 备注 |
| create_time | datetime | 创建时间 |

### `rc_feedback_label`

用途：反馈回流表。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| request_id | varchar(64) IDX | 请求号 |
| case_id | varchar(64) | 案件号 |
| label_type | varchar(32) | FRAUD/NORMAL/AML |
| label_value | varchar(32) | 正负样本 |
| source | varchar(64) | 来源 |
| feedback_time | datetime | 反馈时间 |
| create_time | datetime | 创建时间 |

## 10.5 AML 表

### `aml_customer_rating`

用途：AML 客户风险评级。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| tenant_id | varchar(64) IDX | 租户编码 |
| customer_id | varchar(64) IDX | 客户 ID |
| rating_level | varchar(32) | 风险等级 |
| rating_score | decimal(10,4) | 评分 |
| rating_method | varchar(64) | 评级方法 |
| factors_json | json | 风险因子 |
| valid_from | datetime | 生效开始 |
| valid_to | datetime | 生效结束 |
| status | varchar(32) | 状态 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

### `aml_large_transaction`

用途：大额交易识别记录。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| report_id | varchar(64) UK | 报告号 |
| tenant_id | varchar(64) IDX | 租户编码 |
| customer_id | varchar(64) IDX | 客户 ID |
| transaction_id | varchar(64) | 交易 ID |
| capital_flow_id | varchar(64) | 资金流水 ID |
| amount | decimal(18,2) | 金额 |
| currency | varchar(16) | 币种 |
| transaction_type | varchar(64) | 类型 |
| branch_id | varchar(64) | 营业部 |
| report_status | varchar(32) | PENDING/REPORTED |
| report_time | datetime | 报送时间 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

### `aml_suspicious_transaction`

用途：可疑交易识别记录。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| report_id | varchar(64) UK | 报告号 |
| tenant_id | varchar(64) IDX | 租户编码 |
| customer_id | varchar(64) IDX | 客户 ID |
| suspicious_type | varchar(64) | 可疑类型 |
| suspicious_level | varchar(32) | 风险等级 |
| suspicious_indicators | json | 可疑指标 |
| total_amount | decimal(18,2) | 总金额 |
| branch_id | varchar(64) | 营业部 |
| investigate_status | varchar(32) | 调查状态 |
| report_status | varchar(32) | 报送状态 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

## 10.6 基础保障表

### `rc_idempotency_record`

用途：幂等记录表。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| idem_key | varchar(128) UK | 幂等键 |
| request_id | varchar(64) | 请求号 |
| status | varchar(32) | PROCESSING/SUCCESS/FAILED |
| expire_time | datetime | 失效时间 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

### `rc_outbox_event`

用途：事务外发事件表。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| event_id | varchar(64) UK | 事件号 |
| aggregate_type | varchar(64) | 聚合类型 |
| aggregate_id | varchar(64) | 聚合 ID |
| event_type | varchar(64) IDX | 事件类型 |
| payload | json | 事件内容 |
| publish_status | varchar(32) | NEW/SENT/FAILED |
| retry_count | int | 重试次数 |
| next_retry_time | datetime | 下次重试 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

### `rc_audit_log`

用途：审计日志表。

| 字段 | 类型 | 说明 |
|---|---|---|
| id | bigint PK | 主键 |
| trace_id | varchar(64) IDX | Trace ID |
| request_id | varchar(64) IDX | 请求号 |
| operator_type | varchar(32) | SYSTEM/USER |
| operator_id | varchar(64) | 操作人 |
| biz_type | varchar(64) | 业务类型 |
| action | varchar(64) | 操作 |
| before_json | json | 变更前 |
| after_json | json | 变更后 |
| create_time | datetime | 创建时间 |

---

## 11. Java HTTP API 设计

## 11.1 基础约定

### 基础路径

建议统一：

- 外部 API：`/riskcontrol/api/v1`
- 内部管理 API：`/riskcontrol/admin/v1`

### 请求头

外部接口统一要求：

- `X-App-Id`
- `X-Timestamp`
- `X-Nonce`
- `X-Sign`
- `X-Request-Id`
- `X-Idempotency-Key`

### 鉴权方式

优先建议：

- HMAC-SHA256 签名

内部管理接口建议：

- OAuth2 / JWT / SSO

### 返回格式

```json
{
  "code": "0000",
  "message": "SUCCESS",
  "requestId": "RC202604230001",
  "traceId": "7f3f1d...",
  "data": {}
}
```

---

## 12. 对外核心 API

## 12.1 在线决策

### `POST /riskcontrol/api/v1/decisions/evaluate`

用途：单笔实时风控决策。

请求示例：

```json
{
  "partnerRequestId": "REQ-20260423-0001",
  "sceneCode": "PAYMENT_PRE",
  "productCode": "AGG_PAY",
  "eventType": "PAYMENT",
  "subjectType": "USER",
  "subjectId": "U10001",
  "accountId": "A10001",
  "orderId": "O10001",
  "transactionId": "T10001",
  "amount": 12888.50,
  "currency": "CNY",
  "ip": "1.2.3.4",
  "deviceId": "DVC-001",
  "location": {
    "country": "CN",
    "province": "SH",
    "city": "Shanghai",
    "latitude": 31.23,
    "longitude": 121.47
  },
  "occurTime": "2026-04-23T00:00:00+08:00",
  "ext": {
    "merchantId": "M10001",
    "channelCode": "APP"
  }
}
```

响应示例：

```json
{
  "code": "0000",
  "message": "SUCCESS",
  "requestId": "RC202604230001",
  "traceId": "trace-001",
  "data": {
    "decision": "REVIEW",
    "riskLevel": "HIGH",
    "totalScore": 82.35,
    "actions": [
      "CREATE_ALERT",
      "CREATE_CASE",
      "REQUIRE_OTP"
    ],
    "hitRules": [
      {
        "ruleCode": "PAY_FREQ_001",
        "ruleName": "高频支付",
        "score": 20
      }
    ],
    "modelResults": [
      {
        "modelCode": "XGB_FRAUD_V1",
        "modelVersion": "1.2.0",
        "score": 0.91
      }
    ],
    "policyVersion": "PAYMENT_PRE-20260423-01",
    "decisionId": "D202604230001"
  }
}
```

### `POST /riskcontrol/api/v1/decisions/batch-evaluate`

用途：批量决策。

说明：

- 适合批量补算
- 同步返回简版结果，详细明细异步查询

### `GET /riskcontrol/api/v1/decisions/{requestId}`

用途：查询某次决策详情。

## 12.2 告警与案件

### `GET /riskcontrol/api/v1/alerts`

用途：分页查询告警。

查询参数：

- `tenantId`
- `sceneCode`
- `alertLevel`
- `alertStatus`
- `subjectId`
- `startTime`
- `endTime`
- `pageNo`
- `pageSize`

### `GET /riskcontrol/api/v1/alerts/{alertId}`

用途：告警详情查询。

### `POST /riskcontrol/api/v1/cases`

用途：手工创建案件或外部转人工审核。

### `GET /riskcontrol/api/v1/cases`

用途：分页查询案件。

### `POST /riskcontrol/api/v1/cases/{caseId}/assign`

用途：分派案件。

### `POST /riskcontrol/api/v1/cases/{caseId}/review`

用途：审核案件并形成反馈标签。

请求字段：

- `reviewResult`
- `reviewComment`
- `labelType`
- `labelValue`

## 12.3 规则与策略管理

以下接口建议仅供内部管理端使用。

### `POST /riskcontrol/admin/v1/policy-sets`

用途：创建策略集。

### `POST /riskcontrol/admin/v1/rules`

用途：创建规则定义。

### `POST /riskcontrol/admin/v1/rules/{ruleCode}/versions`

用途：创建规则版本。

### `POST /riskcontrol/admin/v1/rules/{ruleCode}/publish`

用途：发布规则版本。

### `GET /riskcontrol/admin/v1/rules/{ruleCode}`

用途：查询规则详情。

### `POST /riskcontrol/admin/v1/models`

用途：注册模型。

### `POST /riskcontrol/admin/v1/models/{modelCode}/versions`

用途：注册模型版本。

### `POST /riskcontrol/admin/v1/models/{modelCode}/publish`

用途：切换模型生效版本。

## 12.4 名单管理

### `POST /riskcontrol/admin/v1/lists`

用途：新增名单项。

### `DELETE /riskcontrol/admin/v1/lists/{id}`

用途：删除名单项。

### `GET /riskcontrol/admin/v1/lists`

用途：查询名单。

## 12.5 AML API

### `POST /riskcontrol/api/v1/aml/customer/rate`

用途：客户 AML 风险评级。

### `GET /riskcontrol/api/v1/aml/customer/{customerId}/rating`

用途：查询客户 AML 评级。

### `POST /riskcontrol/api/v1/aml/large-transactions/check`

用途：大额交易识别。

### `GET /riskcontrol/api/v1/aml/large-transactions`

用途：分页查询大额交易记录。

### `POST /riskcontrol/api/v1/aml/suspicious-transactions/analyze`

用途：可疑交易识别。

### `GET /riskcontrol/api/v1/aml/suspicious-transactions`

用途：分页查询可疑交易。

### `POST /riskcontrol/api/v1/aml/suspicious-transactions/{reportId}/investigate`

用途：记录调查结果。

### `POST /riskcontrol/api/v1/aml/reports/{reportId}/submit`

用途：提交 AML 报送。

## 12.6 接入辅助 API

### `POST /riskcontrol/api/v1/feedback`

用途：第三方回传欺诈确认/审核结果。

### `GET /riskcontrol/api/v1/health`

用途：健康检查。

### `GET /riskcontrol/api/v1/meta/scenes`

用途：查询可用场景。

---

## 13. 建议的实施顺序

## 第一阶段：统一在线决策主链路

建设内容：

- Java 统一 HTTP API
- 请求/决策/命中/动作主表
- 基础规则引擎
- 模型网关
- 决策编排
- 幂等、审计、日志

## 第二阶段：告警、案件、反馈闭环

建设内容：

- 告警中心
- 案件中心
- 人工审核流
- 反馈标签回流

## 第三阶段：AML 与证券专项

建设内容：

- AML 独立子域
- 证券专项规则
- 大额交易和可疑交易报送链路

## 第四阶段：治理与优化

建设内容：

- 规则灰度发布
- 模型灰度发布
- 在线回放
- 指标平台
- 数据归档与分区

---

## 14. 最终结论

新的工业级架构应该明确以下边界：

- **Java 是统一接入与决策平台**
- **Python 是内部模型能力，不直接对外**
- **规则、模型、特征、决策、告警、案件、AML 必须统一纳入一条审计主线**
- **数据库围绕请求主表、决策结果、命中明细、告警案件、AML 专项来设计**
- **对外 Java HTTP API 只保留稳定、清晰、可版本化的接口集合**

如果按本文档推进，当前仓库可以从“示例工程”演进为“可生产落地的工业级风控平台”。  
