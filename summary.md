# 项目总结

## 1. 阅读范围

本次已阅读并交叉核对以下内容：

- 顶层文档：`README.md`、`PROJECT_STRUCTURE.md`、`SECURITIES_RISK_CONTROL_README.md`、`my.md`
- Maven 多模块结构：根 `pom.xml` 及各子模块 `pom.xml`
- Java 启动与配置：`application` 模块
- Java 控制器、服务、规则、示例、外部调用代码
- Python HTTP 服务：`server/` 下的 Flask 应用、路由、模型与说明文档

下面的结论以“当前代码真实状态”为准，不完全沿用文档中的目标性描述。

---

## 2. 项目整体结论

这是一个“多模块 Java 风控项目 + 一个独立 Python 风控 HTTP 服务”的组合工程。

- Java 部分更像“领域模型 + 规则/算法示例 + 证券风控/反洗钱演示代码 + REST 控制器骨架”
- Python 部分是当前最接近“可直接对外提供 HTTP 服务”的实现
- 顶层文档写得比较大而全，但部分内容属于设计目标，不等于当前代码已经全部落地

一句话概括：

- **Java：有接口定义、有控制器、有部分内存实现，但整体还不是一个可直接稳定对外提供服务的完整应用**
- **Python：已经是一个独立 Flask 服务，可以直接提供 HTTP 接口给第三方系统调用**

---

## 3. 现有文档梳理

### `README.md`

定位为“工业级风控系统”总说明，介绍了模块结构、技术栈、数据库初始化、接口示例和运行方式。

问题：

- 文档把 Java 应用描述成可直接启动的完整服务，但代码里并没有真正的 Spring Boot 启动逻辑
- 文档列出的很多能力是“目标能力”，并不都已经在代码中实现

### `PROJECT_STRUCTURE.md`

偏向架构设计说明，按模块解释 common/core/rules/api/application 等职责。

问题：

- 说明内容比实际落地更完整
- 提到的一些 mapper、DTO、Controller 在代码里并不完整，或者只是概念性描述

### `SECURITIES_RISK_CONTROL_README.md`

这份文档和真实代码的贴合度相对更高，主要覆盖：

- 证券业务风险监控
- 反洗钱 AML 监控
- 柜台系统对接示例
- 证券相关 API 列表

这部分是当前 Java 代码里最“像样”的一块。

### `server/README.md`

这份文档和 Python 代码基本一致，描述了：

- Flask 服务结构
- 环境变量
- HTTP 接口
- Gunicorn 部署方式

这部分文档可信度最高。

### `my.md`

更像一次阶段性整理文档，重点在 Python `server/` 服务的能力说明，包含：

- Python 模块职责
- 编程模型
- 输入/输出数据
- 供应商评估模板

内容有参考价值，但同样混合了“已实现”和“规划/抽象总结”。

---

## 4. 所有代码大致做了什么

## `common` 模块

作用：公共基础层。

已实现内容：

- 各类枚举：业务类型、风险等级、客户风险等级、交易类型、决策来源等
- 通用异常：`RiskControlException`、`BusinessRuleException`、`SystemException`
- 工具类：日期、JSON、校验、集合、随机数、ID 生成
- 通用返回结构：`BaseResponse`、`PageResponse`

结论：

- 这是纯基础设施模块，比较完整，问题不大

## `core` 模块

作用：核心领域模型、算法接口、证券风控、AML、图计算、ML 示例、外部调用封装。

### 4.1 核心风控模型

包含：

- `RiskContext`
- `RiskScore`
- `DecisionResult`
- `RiskDecision`
- `RiskRule`
- `RiskEvent`
- `RiskFeature`

特点：

- 字段很多，覆盖了风控、审计、告警、报告、反馈等概念
- 更偏“数据模型定义”，不等于背后流程都已实现

### 4.2 风控服务接口与实现

包含：

- `RiskDecisionService`
- `RiskScoreService`
- 对应的 `impl`

真实情况：

- `RiskDecisionServiceImpl` 基本全部 `return null`
- `RiskScoreServiceImpl` 基本全部 `return null`

结论：

- 这部分接口很多，但当前属于占位实现
- `api/RiskController` 虽然暴露了大量 `/api/risk/decision/*` 接口，但背后服务并没有真正业务逻辑

### 4.3 证券公司风控与 AML

这部分是 Java 里最实用的一块。

包含：

- 模型：客户、账户、交易、资金流水、持仓、客户修改记录、风险告警、风险监控结果
- AML 模型：客户评级、大额交易、可疑交易、制度管理
- 服务：
  - `RiskMonitorServiceImpl`
  - `AmlMonitorServiceImpl`

已实现能力：

- 交易监控：大额交易、价格偏离、频繁交易、非交易时段等
- 资金流水监控：大额划转、频繁划转、跨境划转等
- 客户监控：黑名单、政治公众人物、风险等级
- 账户监控：维持担保比例、冻结状态
- AML 客户评级
- AML 大额交易识别与上报
- AML 可疑交易分析、调查、上报
- AML 制度创建/更新/查询

实现方式：

- 主要基于内存 `Map` 存储
- 逻辑是示例级/演示级，不依赖数据库

注意：

- 部分内部判断函数仍是简化版，甚至直接返回 `false`
- 更适合 Demo 或原型，不是成熟生产实现

### 4.4 外部系统与外部风控引擎对接

包含：

- `ExternalSystemClient` 和 `CounterSystemClient`
- `ExternalRiskEngineClient`

实际用途：

- `CounterSystemClient` 模拟从柜台系统读取客户、账户、交易、资金流水
- `ExternalRiskEngineClient` 试图调用 Nebula/Python/Flink 外部风控服务

问题：

- `ExternalRiskEngineClient` 的接口路径和 Python 服务真实路由不一致
  - 代码调用 `/api/predict`，但 Python 实际是 `/api/python/predict`
  - 代码调用 `/api/score`，但 Python 实际是 `/api/python/score`
  - 代码调用 `/api/graph`，但 Python 实际是 `/api/python/graph`
- DTO 字段和 Python 返回结构也不一致
  - Java 期望 `label/score`
  - Python 返回 `is_fraud/fraud_probability/probability/risk_level`

结论：

- 有“集成外部引擎”的意图，但当前未对齐，不能直接打通

### 4.5 算法、图计算、ML 示例

包含：

- 风险评分算法接口与简单实现
- 图算法接口与简单实现
- 机器学习服务接口与简单实现
- 示例类 `ExampleRiskAlgorithms`

特点：

- 更偏算法演示和内存计算
- 不属于完整在线服务链路

---

## `rules` 模块

作用：规则引擎相关代码。

已实现内容：

- 规则模型：`Rule`、`RuleAction`、`RuleCondition`、匹配结果、执行结果
- 规则服务：`SimpleRuleEngineServiceImpl`
- 规则匹配器：`SimpleRuleMatcher`
- 规则执行器：`SimpleRuleExecutor`
- 动作处理器：
  - `AlertActionHandler`
  - `BlockActionHandler`
  - `RequireAuthActionHandler`
- 示例规则：`ExampleRules`

真实能力：

- 支持基于表达式的简单匹配，例如 `amount > 10000`、`frequency > 5`
- 支持按类型缓存规则、查询规则、执行动作
- 动作处理器当前主要是日志输出和简单异步包装

结论：

- 这是一个“轻量内存规则引擎骨架”
- 规则引擎代码比 `RiskDecisionServiceImpl` 更实一些，但仍然偏示例实现

---

## `api` 模块

作用：对外 REST 控制器。

当前有两个控制器。

### `RiskController`

暴露了大量接口：

- `/api/risk/decision`
- `/api/risk/decision/rules`
- `/api/risk/decision/model`
- `/api/risk/decision/hybrid`
- 以及各种 `decision/*engine*` 变体

问题：

- 背后的 `RiskDecisionServiceImpl` 全部返回 `null`
- 所以这些接口即使 HTTP 层能跑起来，业务结果也基本不可用

### `SecuritiesRiskController`

暴露了较完整的证券/AML 接口，包括：

- `/api/securities/monitor/transaction`
- `/api/securities/monitor/capital-flow`
- `/api/securities/monitor/customer`
- `/api/securities/monitor/account`
- `/api/securities/alerts/active`
- `/api/securities/aml/*`

优点：

- 这组接口背后调用的是已有内存实现，能跑出结果

问题：

- `analyzeSuspiciousTransaction(...)` 方法用了两个 `@RequestBody`，这在 Spring MVC 中本身就是错误用法
- 控制器使用了 Swagger 注解，但 `pom.xml` 没有看到 Swagger 依赖

结论：

- `api` 模块“看起来接口很多”，但真正有业务逻辑支撑的主要是证券/AML 那组

---

## `application` 模块

作用：主应用配置与打包。

包含：

- `RiskControlApplication`
- `DatabaseConfig`
- `WebConfig`
- `CorsConfig`
- `RequestInterceptor`
- `application.properties`
- `schema.sql`

当前状态：

- `RiskControlApplication` 只是一个 `main` 方法打印“启动成功”
- 没有 `SpringApplication.run(...)`
- 也没有 `web.xml`、`ServletInitializer`、`DispatcherServlet` 初始化器

这意味着：

- **当前 Java 工程并不会因为执行 `main` 就真正启动 HTTP 服务**

此外还有几个关键问题：

- `DataSourceProperties` 只是普通 `@Component`，没有看到 `@ConfigurationProperties` 之类的属性绑定配置
- 即使读取了 `application.properties`，数据源参数也未必能真正注入进去
- `application.properties` 里配置了 MyBatis、Redis、线程池、Actuator 等参数，但代码并没有完整对应实现

结论：

- 该模块更像“Spring 配置骨架 + WAR 打包准备”，不是已经可直接运行的完整入口

---

## `payment-app` 和 `aggregation-payment`

现状：

- 只有 `pom.xml`
- 基本没有业务源码

结论：

- 这两个模块当前只是占位模块

---

## `server` Python 模块

这是当前项目里最接近“可独立运行服务”的部分。

技术栈：

- Flask
- requests
- gunicorn
- numpy / scikit-learn / tensorflow / torch / xgboost

结构：

- `app.py`：启动入口
- `riskcontrol/app_factory.py`：构造 Flask app 与服务容器
- `riskcontrol/routes.py`：HTTP 路由
- `feature_engineering.py`：特征工程
- `fraud_detection.py`：无监督/异常检测组合模型
- `ml_classifier.py`：可解释监督分类，优先 XGBoost，不可用时回退 LogisticRegression
- `risk_scoring.py`：评分卡模型
- `graph_analytics.py`：图分析
- `cep_engine.py`：CEP 模式识别
- `nebula_engine.py`：规则引擎

真实能力：

- 可以启动 Flask HTTP 服务
- 可以接收 JSON 请求并返回结果
- 风险评分、分类、规则评估有真实代码
- 图分析和 CEP 更偏模拟/示例输出
- 训练数据多为合成数据，不是生产级模型

结论：

- **如果现在就要对外提供 HTTP 接口，优先选 Python `server/`**

---

## 5. 能否提供 HTTP 接口给第三方系统调用

## 结论先说

- **Python 服务：可以**
- **Java 服务：当前不能直接作为成熟 HTTP 服务交付第三方，至少还需要补一轮工程化修正**

## 5.1 Python 服务可提供的 HTTP 接口

当前实际存在的接口：

- `POST /api/nebula/evaluate`
- `POST /api/python/predict`
- `POST /api/python/classify`
- `POST /api/python/score`
- `POST /api/python/graph`
- `POST /api/flink/cep`
- `GET /health`

适用场景：

- 第三方系统通过 HTTP/JSON 调用规则评估、风险评分、分类、图分析、CEP 判断

前提：

- 先在目标机器安装 Python 依赖并启动 Flask/Gunicorn

## 5.2 Java 服务当前为什么不适合直接对外

主要原因：

1. 有控制器，但没有真正把 Web 容器启动起来
2. `RiskController` 背后的核心决策服务基本全是空实现
3. 编译验证未通过
4. 证券控制器存在方法签名问题
5. 外部引擎调用路径和 DTO 与 Python 服务不匹配

如果一定要让 Java 对外提供 HTTP 接口，至少需要：

1. 改造成真正可启动的 Spring Boot 应用，或者补齐标准 Servlet 初始化方式
2. 修复依赖和编译问题
3. 修复 `SecuritiesRiskController` 的请求体设计问题
4. 给 `RiskDecisionServiceImpl`、`RiskScoreServiceImpl` 实现真实逻辑
5. 修复 `ExternalRiskEngineClient` 与 Python 接口的路径/字段对齐问题

---

## 6. 当前需要配置什么

## 6.1 如果使用 Python 服务对外提供接口

需要配置：

- Python 版本环境
- 安装 `server/requirements.txt`
- 启动端口和日志级别

环境变量：

- `RISKCONTROL_HOST`：默认 `0.0.0.0`
- `RISKCONTROL_PORT`：默认 `5000`
- `RISKCONTROL_DEBUG`：默认 `false`
- `RISKCONTROL_LOG_LEVEL`：默认 `INFO`

启动方式：

```bash
cd server
pip install -r requirements.txt
python app.py
```

生产建议：

```bash
cd server
gunicorn -w 2 -b 0.0.0.0:5000 app:app
```

第三方调用时只需要：

- 确认服务地址
- 按 JSON 协议传参
- 处理 HTTP 返回即可

## 6.2 如果想使用 Java 服务对外提供接口

配置文件里已有这些配置项：

- `server.port`
- `server.servlet.context-path`
- `spring.datasource.*`
- `cors.allowed-origins`
- `logging.*`
- `mybatis.*`
- `spring.redis.*`
- `spring.task.*`

但仅有配置还不够，还需要额外补齐：

- 真正可运行的 Web 启动方式
- 属性绑定机制
- 数据源/Mapper 的真实使用
- 外部依赖仓库可解析

特别说明：

- 如果 Java 服务未来真正跑起来，文档里的上下文路径是 `/riskcontrol`
- 也就是说理论上的完整地址会更像 `/riskcontrol/api/...`

---

## 7. 我实际看到的主要问题和风险

### 7.1 Java 启动入口不是可运行 Web 服务

`RiskControlApplication` 只是打印日志，不会拉起 HTTP 端口。

### 7.2 风控核心服务大量空实现

- `RiskDecisionServiceImpl` 基本全是 `return null`
- `RiskScoreServiceImpl` 基本全是 `return null`

### 7.3 Java 编译验证失败

本地执行：

```bash
mvn -q -DskipTests compile
```

结果失败，当前报错是：

- `org.apache.flink:flink-streaming-java:1.13.6`
- `org.apache.flink:flink-cep:1.13.6`

在当前 Maven 仓库镜像中无法解析。

这说明：

- Java 项目当前至少在依赖层面还没稳定到“开箱即编译”

### 7.4 控制器与依赖存在不一致

- `SecuritiesRiskController` 使用了 Swagger 注解，但 `pom.xml` 里没看到 Swagger 依赖
- `analyzeSuspiciousTransaction` 使用两个 `@RequestBody`，这是不合法的 Spring MVC 写法

### 7.5 Java 调 Python/外部引擎的代码未对齐

- 路径不一致
- 返回字段不一致
- 端口配置也有混用现象

### 7.6 文档和代码存在偏差

不少文档在描述“完整工业级平台”，但当前代码更接近：

- 一部分真实 Demo
- 一部分骨架
- 一部分占位实现

---

## 8. 推荐的落地方式

如果目标是“尽快给第三方系统一个可调用的 HTTP 接口”，建议顺序如下：

### 方案 A：优先用 Python `server/`

优点：

- 已经是独立 HTTP 服务
- 接口清晰
- 启动方式直接
- 第三方接入成本最低

缺点：

- 现在很多模型和图/CEP 逻辑仍是示例级或合成数据驱动

### 方案 B：继续完善 Java，再统一对外

适合场景：

- 希望最终由 Java 统一承接接口
- Python 只作为内部分模型服务

前提工作量：

- 补启动方式
- 修编译
- 补核心服务实现
- 修接口映射
- 完善数据库与配置绑定

---

## 9. 最终结论

### 这个项目现在到底做了什么

它已经具备以下代码资产：

- 一套风控领域模型
- 一套轻量规则引擎与动作执行骨架
- 一套证券风险监控与 AML 的内存版示例实现
- 一套 Python 风控 HTTP 服务，包含规则、评分、分类、图分析、CEP 等模块
- 一些外部系统和外部风控引擎对接样例

### 能否提供 HTTP 接口给第三方

- **能，但当前最适合的是 Python `server/` 服务**
- **Java 代码虽然有控制器，但还不能算可直接稳定交付的 HTTP 服务**

### 需要配置什么

最少配置分两类：

- Python：安装依赖、设置 `RISKCONTROL_HOST/PORT/DEBUG/LOG_LEVEL`
- Java：端口、上下文路径、数据源、CORS、日志、MyBatis、Redis 等配置之外，还必须补齐启动与实现问题

---

## 10. 简短建议

如果你的目标是“先让第三方系统调起来”，直接部署 `server/`。

如果你的目标是“长期统一平台化”，建议把 Java 改成真正可启动的 Spring Boot 服务，并把 Python 作为内部模型/规则子服务接入。
