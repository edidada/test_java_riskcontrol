# 证券公司风险管控系统

## 系统概述

证券公司风险管控系统是一个综合性的风险识别、计量、监控、报告和管理平台，被誉为证券公司稳健运行的"守护神"和业务拓展的"护航者"。

## 功能模块

### 1. 风险监控系统

支持以下业务类型的风险监控：

- 普通经纪业务监控
- 个股期权监控
- 港股通监控
- 股转监控
- 反洗钱监控
- 创业板监控
- OTC监控
- 多金融产品代销监控
- 开放式基金监控
- 融资融券监控
- 报价回购监控
- 约定式购回监控
- 股票质押回购监控
- 异常交易与大小非监控
- 转融通监控

### 2. 反洗钱监控系统

- 客户风险评级
- 大额交易识别与上报
- 可疑交易分析与调查
- 反洗钱制度管理

## 项目结构

```
common/src/main/java/com/riskcontrol/common/enums/
├── BusinessType.java              # 业务类型枚举
├── CustomerRiskLevel.java         # 客户风险等级枚举
└── TransactionType.java           # 交易类型枚举

core/src/main/java/com/riskcontrol/securities/
├── model/
│   ├── Customer.java              # 客户模型
│   ├── Account.java               # 账户模型
│   ├── Transaction.java           # 交易模型
│   ├── CapitalFlow.java           # 资金流水模型
│   ├── StockPosition.java         # 持仓模型
│   ├── CustomerModifyRecord.java  # 客户修改记录
│   ├── RiskMonitorResult.java     # 风险监控结果
│   ├── RiskAlert.java             # 风险告警
│   └── aml/
│       ├── AmlCustomerRating.java      # 反洗钱客户评级
│       ├── AmlLargeTransaction.java    # 大额交易
│       ├── AmlSuspiciousTransaction.java # 可疑交易
│       └── AmlRegulation.java          # 反洗钱制度
├── service/
│   ├── RiskMonitorService.java    # 风险监控服务接口
│   ├── AmlMonitorService.java     # 反洗钱监控服务接口
│   └── impl/
│       ├── RiskMonitorServiceImpl.java  # 风险监控服务实现
│       └── AmlMonitorServiceImpl.java   # 反洗钱监控服务实现
├── integration/
│   ├── ExternalSystemClient.java  # 外部系统客户端接口
│   └── impl/
│       └── CounterSystemClient.java    # 柜台系统客户端实现
└── example/
    └── SecuritiesRiskExample.java # 使用示例

api/src/main/java/com/riskcontrol/api/controller/
└── SecuritiesRiskController.java  # REST API控制器
```

## 核心API接口

### 风险监控接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/securities/monitor/transaction | POST | 监控交易 |
| /api/securities/monitor/capital-flow | POST | 监控资金流水 |
| /api/securities/monitor/customer | POST | 监控客户 |
| /api/securities/monitor/account | POST | 监控账户 |
| /api/securities/alerts/active | GET | 获取活跃告警 |
| /api/securities/alerts/{alertId}/handle | POST | 处理告警 |

### 反洗钱监控接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/securities/aml/customer/rate | POST | 客户风险评级 |
| /api/securities/aml/customer/{customerId}/rating | GET | 获取客户评级 |
| /api/securities/aml/large-transaction/check-capital-flow | POST | 检查大额资金流水 |
| /api/securities/aml/large-transaction/check-transaction | POST | 检查大额交易 |
| /api/securities/aml/large-transactions | GET | 获取大额交易列表 |
| /api/securities/aml/large-transaction/{id}/report | POST | 上报大额交易 |
| /api/securities/aml/suspicious-transaction/analyze | POST | 分析可疑交易 |
| /api/securities/aml/suspicious-transactions | GET | 获取可疑交易列表 |
| /api/securities/aml/suspicious-transaction/{id}/investigate | POST | 调查可疑交易 |
| /api/securities/aml/suspicious-transaction/{id}/report | POST | 上报可疑交易 |
| /api/securities/aml/regulation | POST/PUT | 创建/更新反洗钱制度 |
| /api/securities/aml/regulations | GET | 获取所有反洗钱制度 |

## 对接系统

系统支持对接以下外部系统：

- 集中交易系统
- 资管系统
- 账户系统
- 估值系统
- TA系统
- 数据中心系统
- 财务系统
- 营销经纪人监控系统
- 根网ETF系统
- 资讯系统

## 使用示例

运行示例代码：

```java
// 创建服务实例
RiskMonitorService riskMonitorService = new RiskMonitorServiceImpl();
AmlMonitorService amlMonitorService = new AmlMonitorServiceImpl();
CounterSystemClient counterClient = new CounterSystemClient();

// 1. 从柜台系统获取客户信息
Customer customer = counterClient.getCustomerFromCounter("CUST001");

// 2. 客户风险监控
RiskMonitorResult result = riskMonitorService.monitorCustomer(customer);

// 3. 客户风险评级
AmlCustomerRating rating = amlMonitorService.rateCustomer(customer);

// 4. 大额交易检查
Transaction tx = createTransaction();
AmlLargeTransaction largeTx = amlMonitorService.checkLargeTransaction(tx);

// 5. 上报大额交易
if (largeTx != null) {
    amlMonitorService.reportLargeTransaction(largeTx.getId(), "admin");
}
```

完整示例请参考：`SecuritiesRiskExample.java`

## 风险监控指标

### 交易监控指标

- 大额交易（≥100万）
- 价格异常偏离
- 频繁交易
- 非交易时段交易

### 反洗钱监控指标

- 大额现金交易（≥5万）
- 大额转账交易（≥20万）
- 拆分交易规避监测
- 频繁资金划转
- 异常交易模式
- 资金快进快出
- 政治公众人物（PEP）
- 黑名单客户

## 注意事项

- 本系统为示例实现，数据存储采用内存方式，生产环境需配置数据库
- 大额交易阈值可根据实际监管要求调整
- 风险评分规则可根据业务需求定制
