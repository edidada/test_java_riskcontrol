# 工业级风控系统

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

- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+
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

## 联系方式

如有问题，请联系开发团队。
