# 工业级风控系统 - 项目结构说明

## 概述

本项目是一个基于Maven多模块架构的工业级风控系统，采用分层设计模式，包含以下核心模块：

- **common**：公共模块，提供通用工具类和枚举
- **core**：核心模块，提供风控核心服务
- **rules**：规则引擎模块，提供规则配置和执行
- **api**：API模块，提供RESTful接口
- **payment-app**：支付应用模块
- **aggregation-payment**：聚合支付模块
- **application**：主应用模块，提供应用入口和配置

## 模块说明

### 1. common 模块

**作用**：提供整个项目通用的工具类、枚举和异常处理

**主要组件**：

#### 枚举类 (enums)

- **RiskLevelEnum**：风险等级枚举
  - LOW：低风险
  - MEDIUM：中风险
  - HIGH：高风险
  - CRITICAL：严重风险

- **DecisionResultEnum**：决策结果枚举
  - PASS：通过
  - REVIEW：审核
  - REJECT：拒绝
  - FREEZE：冻结

- **AlertLevelEnum**：告警级别枚举
  - LOW：低级别
  - MEDIUM：中级别
  - HIGH：高级别
  - CRITICAL：严重级别

- **AlertStatusEnum**：告警状态枚举
  - NEW：新告警
  - HANDLED：已处理
  - ESCALATED：已升级

- **AuditStatusEnum**：审核状态枚举
  - PENDING：待审核
  - APPROVED：已通过
  - REJECTED：已拒绝

- **ReportStatusEnum**：报告状态枚举
  - DRAFT：草稿
  - SUBMITTED：已提交
  - APPROVED：已审核
  - PUBLISHED：已发布

- **FeedbackTypeEnum**：反馈类型枚举
  - AUDIT：审核反馈
  - APPEAL：申诉反馈
  - COMPLAINT：投诉反馈

#### 异常类 (exception)

- **RiskControlException**：风控系统异常基类
- **RuleException**：规则引擎异常
- **ScoreException**：评分异常
- **DecisionException**：决策异常
- **AlertException**：告警异常
- **AuditException**：审核异常
- **ReportException**：报告异常

#### 工具类 (util)

- **IdGenerator**：ID生成器
- **DateUtil**：日期工具类
- **ValidationUtil**：验证工具类

### 2. core 模块

**作用**：提供风控核心服务，包括评分、决策、规则执行等

**主要组件**：

#### 数据模型 (model)

- **RiskScore**：风控评分模型
  - 基础信息：用户ID、订单ID、交易ID
  - 评分信息：总分、欺诈分、洗钱分等
  - 风险等级：LOW、MEDIUM、HIGH、CRITICAL
  - 评分详情：各维度评分、风险因素、缓解措施

- **RiskDecision**：风控决策模型
  - 决策结果：PASS、REVIEW、REJECT、FREEZE
  - 决策原因：触发的规则、风险因素
  - 决策动作：SEND_ALERT、REQUIRE_AUTH等

- **RiskRule**：风控规则模型
  - 规则基本信息：规则ID、名称、编码、类型
  - 规则表达式：规则条件、分数、优先级
  - 规则状态：启用/禁用

#### 服务层 (service)

##### 接口

- **RiskScoreService**：风控评分服务
  - `score(RiskScoreRequest request)`：执行风险评分
  - `getScore(Long id)`：获取评分详情
  - `updateScore(RiskScore score)`：更新评分

- **RiskDecisionService**：风控决策服务
  - `decision(RiskDecisionRequest request)`：执行风控决策
  - `getDecision(Long id)`：获取决策详情
  - `updateDecision(RiskDecision decision)`：更新决策

- **RiskRuleService**：风控规则服务
  - `executeRules(RiskRuleRequest request)`：执行规则
  - `getRule(String code)`：获取规则详情
  - `updateRule(RiskRule rule)`：更新规则

##### 实现类

- **RiskScoreServiceImpl**：评分服务实现
  - 多维度评分计算
  - 风险等级判定
  - 评分结果缓存

- **RiskDecisionServiceImpl**：决策服务实现
  - 规则匹配
  - 决策逻辑执行
  - 决策结果生成

- **RiskRuleServiceImpl**：规则服务实现
  - 规则加载
  - 规则执行
  - 规则缓存

#### 数据访问层 (mapper)

- **RiskScoreMapper**：评分数据访问
- **RiskDecisionMapper**：决策数据访问
- **RiskRuleMapper**：规则数据访问

### 3. rules 模块

**作用**：提供规则引擎功能，支持灵活的规则配置和执行

**主要组件**：

#### 服务层 (service)

- **RuleEngineService**：规则引擎服务
  - `addRule(RiskRule rule)`：添加规则
  - `removeRule(String code)`：移除规则
  - `executeRules(List<RuleAction> actions)`：执行规则
  - `getRule(String code)`：获取规则
  - `getAllRules()`：获取所有规则

- **RuleActionService**：规则动作服务
  - `executeAction(RuleAction action)`：执行规则动作
  - `getAction(String code)`：获取动作详情

#### 规则引擎实现

- **SimpleRuleEngine**：简单规则引擎
- **ComplexRuleEngine**：复杂规则引擎
- **DynamicRuleEngine**：动态规则引擎

### 4. api 模块

**作用**：提供RESTful API接口

**主要组件**：

#### 控制器 (controller)

- **RiskController**：风控控制器
  - `POST /api/risk/score`：执行风险评分
  - `POST /api/risk/decision`：执行风控决策
  - `GET /api/risk/rules`：获取风控规则
  - `POST /api/risk/alert`：创建风控告警
  - `GET /api/risk/alerts`：获取风控告警列表

- **RuleController**：规则控制器
  - `POST /api/rule`：创建规则
  - `PUT /api/rule/{code}`：更新规则
  - `DELETE /api/rule/{code}`：删除规则
  - `GET /api/rule/{code}`：获取规则详情
  - `GET /api/rules`：获取规则列表

- **AlertController**：告警控制器
  - `POST /api/alert`：创建告警
  - `PUT /api/alert/{id}`：更新告警
  - `GET /api/alert/{id}`：获取告警详情
  - `GET /api/alerts`：获取告警列表

#### 数据传输对象 (dto)

- **RiskScoreRequest**：评分请求
- **RiskScoreResponse**：评分响应
- **RiskDecisionRequest**：决策请求
- **RiskDecisionResponse**：决策响应
- **RiskRuleRequest**：规则请求
- **RiskRuleResponse**：规则响应
- **RiskAlertRequest**：告警请求
- **RiskAlertResponse**：告警响应

### 5. payment-app 模块

**作用**：提供支付应用功能

**主要组件**：

- **PaymentService**：支付服务
- **PaymentController**：支付控制器
- **PaymentModel**：支付模型

### 6. aggregation-payment 模块

**作用**：提供聚合支付功能

**主要组件**：

- **AggregationPaymentService**：聚合支付服务
- **AggregationPaymentController**：聚合支付控制器
- **PaymentGateway**：支付网关接口

### 7. application 模块

**作用**：主应用模块，提供应用入口和配置

**主要组件**：

#### 配置类 (config)

- **DatabaseConfig**：数据库配置
  - 数据源配置
  - MyBatis配置
  - 事务管理配置

- **WebConfig**：Web配置
  - CORS配置
  - 拦截器配置
  - 消息转换器配置

- **CorsConfig**：跨域配置
- **RequestInterceptor**：请求拦截器

#### 主应用类

- **RiskControlApplication**：风控系统主应用
  - 应用启动入口
  - 组件扫描配置
  - 异步和定时任务配置

#### 资源文件 (resources)

- **application.properties**：应用配置
  - 数据库配置
  - 服务器配置
  - CORS配置
  - 日志配置

- **logback.xml**：日志配置
  - 日志级别
  - 日志输出格式
  - 日志文件滚动策略

- **schema.sql**：数据库初始化脚本
  - 表结构定义
  - 示例数据

## 项目依赖关系

```
application
├── common
├── core
│   └── common
├── rules
│   └── core
│       └── common
├── api
│   ├── core
│   │   └── common
│   └── rules
│       └── core
│           └── common
├── payment-app
│   └── common
└── aggregation-payment
    ├── payment-app
    └── common
```

## 数据库表结构

### 核心表

1. **risk_rule**：风控规则表
2. **risk_score**：风控评分表
3. **risk_alert**：风控告警表
4. **risk_audit**：风控审核表
5. **risk_report**：风控报告表
6. **risk_config**：风控配置表
7. **risk_log**：风控日志表

## 扩展开发指南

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

## 部署说明

### 开发环境

```bash
mvn clean install -DskipTests
cd application
mvn tomcat7:run
```

### 生产环境

```bash
mvn clean package -DskipTests
java -jar application/target/riskcontrol-application.war
```

## 监控和日志

### 日志配置

- 日志级别：INFO
- 日志输出：控制台 + 文件
- 日志文件：/var/log/riskcontrol/

### 监控指标

- 规则执行时间
- 评分计算时间
- 决策响应时间
- 告警数量
- 审核数量

## 安全建议

1. 使用HTTPS协议
2. 添加身份验证和授权
3. 输入验证和输出编码
4. SQL注入防护
5. XSS防护
6. CSRF防护
7. 日志审计
8. 数据加密

## 性能优化建议

1. 使用Redis缓存
2. 使用消息队列
3. 数据库连接池优化
4. 异步处理
5. 批量操作
6. 数据分片

## 常见问题

### 1. 编译错误

**问题**：依赖版本冲突  
**解决方案**：检查parent pom.xml中的dependencyManagement

### 2. 运行错误

**问题**：数据库连接失败  
**解决方案**：检查application.properties中的数据库配置

### 3. 性能问题

**问题**：规则执行慢  
**解决方案**：优化规则表达式，使用缓存
