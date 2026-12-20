# 代码评审报告（2026-12-20）

- 仓库：`test_java_riskcontrol`（分支 `main`，评审基线 `6dcb791`）
- 评审范围：多模块 Java 风控平台（`common / core / rules / api / application / payment-app / aggregation-payment`）+ Python 智能风控服务（`server`）+ 部署配置（`k8s`、`.github/workflows`）
- 评审方式：静态走查（重点：`application` 安全配置、`core` 决策编排/落库/后处理、`api` 接口层、`server` Python 服务、SQL schema、K8s 与 CI）+ 本地 `mvn test` 验证
- 总体评价：**架构清晰、分层合理，决策链路（特征 → 规则 → 模型 → 编排 → 落库 → MQ 后处理 → 运营闭环）完整，测试与 CI 已具备**。主要问题集中在：**配置与凭据安全、鉴权默认关闭、分布式锁与事务边界、MQ 与 DB 一致性、策略阈值硬编码、仓库内混入运行日志**。

---

## 一、问题汇总

| 编号 | 级别 | 模块 / 位置 | 问题摘要 |
|---|---|---|---|
| H-1 | 高 | `application.properties:9` | 数据库明文密码提交进 Git 仓库 |
| H-2 | 高 | `PartnerAuthenticationFilter` / `application.properties:83` | 合作方鉴权默认关闭，默认配置下接口裸奔 |
| H-3 | 高 | `PartnerAuthenticationFilter:50,91-97` | 请求体无限读取（DoS 风险）；每请求清理 nonce 表，DB 压力大 |
| H-4 | 高 | `DecisionOrchestratorServiceImpl:75-128` | `@Transactional` 内释放分布式锁，锁早于事务提交释放；抢锁失败仍继续执行 |
| H-5 | 高 | `DecisionPostProcessServiceImpl` | 事务内发 MQ，存在「消息先于提交」与回调线程兜底双写问题；outbox 表已建未用 |
| M-1 | 中 | `CorsConfig` + `WebConfig` | 两套 CORS 配置冲突，`CorsConfig` 允许任意来源 + 携带凭证 |
| M-2 | 中 | `DecisionOrchestratorServiceImpl:166` / `StaticRuleEngine` / `HeuristicModelGateway` | 策略版本号、金额阈值、权重全部硬编码，不可配置/不可灰度；风险 IP 规则使用测试网段 |
| M-3 | 中 | `JdbcDecisionRepository.save` | 逐条 insert 无批处理；幂等查询两次 DB；无重复键兜底处理 |
| M-4 | 中 | `JdbcRiskListService` / `RedisCacheConfig` | 黑名单缓存固定 60s 才失效，无主动刷新；缓存 key 用 `:` 拼接存在碰撞可能 |
| M-5 | 中 | `application.properties:119` / `GlobalExceptionHandler` | Actuator health `show-details=always` 对外暴露组件详情；异常处理只覆盖两类异常，错误信息直接回显 |
| M-6 | 中 | `server/riskcontrol/*.py`、`server/app.py` | Python 服务无鉴权/限流，`str(e)` 直接返回；`debug` 可由环境变量打开；分类模型为随机合成数据训练的演示模型 |
| M-7 | 中 | 仓库根目录 / `application/logs/` | 运行日志（*.log、*.gz）被提交进 Git，污染仓库并可能泄露敏感数据 |
| L-1 | 低 | `RiskController` | 30 个近乎重复的决策端点，接口膨胀，建议收敛 |
| L-2 | 低 | `DecisionApiController.batchEvaluate` | 批处理逐条独立事务，中途失败不回滚；未限制单条失败处理策略 |
| L-3 | 低 | `application.properties` | MyBatis 大段配置实际未使用（数据访问走 JdbcTemplate）；Druid `wall` 过滤器的实际行为需回归验证 |
| L-4 | 低 | 测试与 CI | 缺鉴权过滤器、MQ 消费者单测；H2 与 MySQL DDL 兼容性依赖 schema_v2.sql 写法 |
| L-5 | 低 | 金额与分数计算 | 分数用 `double` 累加，金额未做精度/币种校验 |

---

## 二、详细说明与修复建议

### H-1 数据库明文密码入库
- 位置：`application/src/main/resources/application.properties:9`，`spring.datasource.password=5Edidada`。
- 风险：凭据已进入 Git 历史；任何能读仓库的人都能拿到（即使后续删除，历史仍在）。
- 建议：
  1. 立即**轮换**该 MySQL 密码；
  2. 改为 `${DB_PASSWORD:}` 环境变量（K8s 已用 `SPRING_DATASOURCE_PASSWORD` Secret 注入，本地用 `.env` / IDE 环境变量）；
  3. 清理历史文件里的密码（如 BFG / `git filter-repo`，需团队评估）。

### H-2 鉴权默认关闭
- 位置：`application.properties:83` `risk.access.enforce=false`；`PartnerAuthenticationFilter:52` `if (!enforce && isBlank(appId))` 直接放行。
- 风险：默认部署下 `/api/v1/decisions/evaluate`、`/api/v1/feedback`、`/api/v1/cases` 等写接口无需签名即可调用；只读接口 `GET /api/v1/decisions/{id}` 即使开启 enforce 也受签名保护（未在白名单），但健康/场景元数据白名单用 `endsWith` 判断也偏宽。
- 建议：默认 `enforce=true`，开发环境显式置 `false`；白名单改为精确路径匹配；补充 `PartnerAuthenticationFilter` 单元测试（缺头 401、过期 401、错签 401、重放 401、正确签名 200）。

### H-3 过滤器健壮性与性能
- `request.getInputStream().readAllBytes()` 无长度上限，大请求体可打满 JVM 内存。建议先校验 `Content-Length` 或使用限长读取（例如超过 1MB 直接 413）。
- 每个请求都执行 `delete from rc_api_nonce where expire_time < current_timestamp`：高并发下产生大量无索引删除与行锁竞争。建议改为定时任务清理 + 给 `expire_time` 建索引。
- 失败响应手工拼 JSON（`ex.getMessage()` 固定文案，风险较低），建议统一走序列化，避免后续消息变化导致 JSON 非法。

### H-4 分布式锁与事务边界
- 位置：`DecisionOrchestratorServiceImpl:75-128`。
- 问题 1：`@Transactional` 由代理在方法外层开启/提交，方法 `finally` 中 `unlock()` 发生在**事务提交之前**，其他实例可能在锁释放后、提交前查询不到记录而重复落库。
- 问题 2：`tryLock` 失败（`locked=false`）后流程照常向下执行，互斥形同虚设。
- 建议：
  - 使用 `TransactionTemplate` 在锁内手动执行事务，锁释放放在事务提交之后；
  - 或明确以 DB 唯一索引 `uk_rc_decision_request_partner` 兜底：捕获 `DuplicateKeyException` 后重新查询返回；
  - 抢锁失败应快速失败（返回 409/重试）或按限定时长重试，不应静默继续。

### H-5 MQ 与事务一致性
- `DecisionPostProcessServiceImpl` 在决策事务内 `asyncSend`：消费者可能在事务提交前消费（查不到决策结果或生成告警后主流程回滚）；发送失败回调线程调用 `riskOpsService.createPostDecisionArtifacts`，与正常消费者并发时 `findAlertByRequestId` 是 check-then-act，靠唯一索引兜底，重复键会记录 error 日志。
- `schema_v2.sql:215` 已建 `rc_outbox_event` 表但代码未使用。
- 建议：改为**本地消息表（Outbox）**——事务内写 outbox，事务提交后由定时任务/事务同步回调投递，消费端按 `request_id` 幂等；或至少在 `TransactionSynchronizationManager.registerSynchronization` 的 `afterCommit` 里发消息。

### M-1 CORS 双配置冲突
- `CorsConfig`：`allowedOriginPatterns("*")` + `allowCredentials(true)`，任意站点的带凭证跨域请求都会被放行。
- `WebConfig`：读取 `cors.allowed-origins`（默认 `http://localhost:8080,http://localhost:3000`）做 `/api/**` 映射。
- 两套逻辑叠加，实际效果取决于执行顺序。建议只保留 `WebConfig` 一套，从配置读取白名单；`CorsConfig` 删除或改为同源读取配置，禁止 `* + credentials`。

### M-2 策略硬编码
- `policyVersion` 写死 `sceneCode + "-20260423-01"`；金额阈值 `100000/20000`、规则分阈值 `40`、模型概率阈值 `0.70/0.85`、风险 IP 前缀 `203.` / `198.51.`（RFC 5737 文档示例网段）散落在 `StaticRuleEngine`、`HeuristicModelGateway`、`DecisionOrchestratorServiceImpl`。
- 建议：阈值/权重/版本放配置中心或 DB 策略表，按 `tenant + scene` 维度生效并支持灰度；风险 IP 改为实时名单/三方能力，而不是写死网段。

### M-3 数据访问
- `JdbcDecisionRepository.save` 中 ruleHit/modelResult 循环逐条 insert，规则多时 RT 高，建议 `batchUpdate`。
- `findByPartnerRequest` 先查 request 再查 result（2 次查询），可合并为 join。
- `findByRequestId` 分 3 次查询（结果、规则命中、模型结果），可接受但可合并。
- 缺少对重复插入的 `DuplicateKeyException` 捕获，异常直接冒到接口层会被默认 500 处理。

### M-4 缓存
- `RedisCacheConfig` TTL 固定 60s，黑名单新增/移除最长 60s 才生效，金融风控场景需要可接受的延迟定义；建议黑名单变更时主动 `@CacheEvict` 或走版本号。
- 缓存 key 直接字符串拼接，若租户/主体值含 `:` 会碰撞，建议使用无歧义分隔或结构化 key。
- `GenericJackson2JsonRedisSerializer` 会写入类型信息，需确保 Redis 访问受控（密码、网络隔离）。

### M-5 可观测性与错误处理
- `management.endpoint.health.show-details=always`，K8s 探针路径无须鉴权，外部可通过 `/riskcontrol/actuator/health` 看到 DB/Redis 等组件状态，建议改为 `never` 或 `when-authorized`，探针与业务端口分离。
- `GlobalExceptionHandler` 只处理 `IllegalArgumentException` / `IllegalStateException`；其余异常落 Spring 默认处理，可能返回堆栈信息（取决于配置），建议兜底 `Exception` 返回统一 500 文案并记录日志。
- 决策接口对 `OffsetDateTime.parse` 的非法时间会抛 `DateTimeParseException`（属于 RuntimeException，未被处理器捕获）→ 500，建议转 400。

### M-6 Python 服务
- `routes.py` 中所有异常直接 `{"error": str(e)}`，会暴露内部堆栈信息；建议记录日志、对外返回统一错误码。
- 无任何鉴权、限流、请求体大小限制；`app.run(debug=...)` 若误开 debug 会启用 Werkzeug 调试器（远程代码执行风险），生产建议 gunicorn + 固定 `debug=false`。
- `ml_classifier.py` 启动时用 `np.random` 合成数据训练（1200 正常 + 200 欺诈），特征列与真实特征顺序按 sorted 名称机械对应，属于演示性质；XGBoost 解释使用全局 `feature_importances_` 而非样本级 SHAP，监管解释力弱，建议接 SHAP/接入真实标注数据训练并固化模型版本。
- `server/venv` 被 `.gitignore` 忽略，但仍需确认不存在本地模型/数据文件入库。

### M-7 运行日志入库
- `git ls-files` 显示 `application/logs/*.log`、`*.log.gz` 等已提交，属于运行产物，含请求/业务数据，存在泄露风险且仓库膨胀。
- 建议：`git rm -r --cached application/logs logs` 并把 `logs/`、`application/logs/` 加入 `.gitignore`；评估历史日志是否含敏感信息。

### L 系列
- `RiskController`：30 个端点只是委托 `RiskDecisionService` 的不同方法，建议收敛为 `POST /api/risk/decision` + `strategy` 字段，减少维护成本。
- `batchEvaluate`：逐条 `evaluate`，某条异常会中断整批；建议单条捕获或全量事务。
- `application.properties`：MyBatis 配置项完整但仓库内未发现 mapper XML，实际 DAO 为 `JdbcTemplate`，建议清理无效配置，减少理解成本；Druid `wall` 过滤器需确认不会拦截 `rc_api_nonce` 的 `delete` 语句。
- 测试：建议补充 `PartnerAuthenticationFilter`、`DecisionEventConsumer`、`RiskOpsServiceImpl` 幂等分支的用例；确认 H2 执行 `schema_v2.sql` 中 `CREATE UNIQUE INDEX IF NOT EXISTS`、`current_timestamp` 的兼容性（本次 `mvn test` 结果见文末）。
- 金额/分数：`totalScore` 使用 `double` 累加再参与阈值比较，建议统一 `BigDecimal` 或按「分」整数计算。

---

## 三、优点（值得保留）
1. **决策链路完整**：请求幂等（partnerRequestId 唯一索引）、规则 + 模型 + 设备风险融合、结果/快照/命中明细全量留痕，满足审计要求。
2. **设备风险具备降级**：三方 HTTP 失败自动回退本地评分并标记 `DEGRADED`，可用性好。
3. **MQ 有降级兜底**：`RocketMQTemplate` 缺失或发送异常时回退同步生成告警/工单。
4. **部署已做安全加固**：非 root、只读根文件系统、drop ALL、Secret 注入数据库/Redis 密码。
5. **测试与 CI 就位**：GitHub Actions 跑 `mvn package`，集成测试用 H2 内存库隔离外部依赖。

---

## 四、建议修复优先级
1. **P0（本周）**：轮换并移除明文密码（H-1）；鉴权默认开启并统一 CORS（H-2、M-1）；清理入库日志（M-7）。
2. **P1（迭代内）**：锁/事务边界与唯一键兜底（H-4）；MQ 改 outbox 或 afterCommit 投递（H-5）；过滤器限长与 nonce 定时清理（H-3）。
3. **P2**：策略阈值配置化（M-2）、批量入库（M-3）、缓存失效策略（M-4）、health 详情收敛（M-5）、Python 服务加固（M-6）。
4. **P3**：接口收敛、清理无效配置、补测试（L 系列）。

---

## 五、本地验证结果（2026-12-20）
- 执行 `mvn -B test`：
  - `core` 模块：`DecisionOrchestratorServiceImplTest` 2 个、`DeviceRiskServiceImplTest` 3 个，共 5 个用例全部通过；
  - `application` 模块：`DecisionApiIntegrationTest` 5 个、`RiskOpsIntegrationTest` 1 个，共 6 个用例全部通过；
  - 全部 7 个模块 `BUILD SUCCESS`，与 CI 配置（JDK 17 + `mvn package`）一致。
- 结论：当前基线可正常编译与通过现有测试；上述问题均为静态评审发现的改进项，未发现阻断性缺陷。