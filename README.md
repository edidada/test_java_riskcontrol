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

## 联系方式

如有问题，请联系开发团队。
