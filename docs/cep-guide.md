# CEP（复杂事件处理）是什么 & 本项目中的实现

- 日期：2026-12-20
- 对应代码：`server/riskcontrol/cep_engine.py`、接口 `POST /api/flink/cep`
- 一句话解释：**CEP 就是在持续不断的事件流里，按“时间窗口 + 多事件顺序 + 聚合条件”找出有业务意义的复合事件模式，并实时触发动作。**
    - 普通规则引擎：只看**单条**事件，如“这一笔金额 > 50000”；
    - CEP：看**多条事件 + 时间**，如“同一用户在 60 秒内连续发生 3 笔交易”“连续 3 笔金额一笔比一笔高 1.5 倍以上”。

---

## 一、核心概念

| 概念 | 含义 |
|---|---|
| 事件（Event） | 一次交易、一次登录、一次转账、一次跨境支付等带时间戳的记录 |
| 事件流（Stream） | 源源不断到达的事件序列 |
| 实体键（Key / Partition） | 按用户/账户/设备分区，各分区独立维护状态 |
| 滑动时间窗（Sliding Window） | 只保留最近 N 秒/分钟/小时的事件参与匹配，过期自动淘汰 |
| 模式（Pattern） | 匹配条件：出现次数、金额关系、间隔/顺序、属性条件等 |
| 动作（Action） | 命中后输出：ALERT / REVIEW / BLOCK 等 |
| 状态（State） | 每个实体键的事件缓冲；CEP 是有状态的流式计算 |

CEP 与“流式计算”的关系：CEP 通常跑在流处理引擎上（如 Apache Flink、Apache Kafka Streams、Esper、Siddhi），对实时事件流做窗口聚合、序列匹配、超时检测，再把结果送给风控决策/告警系统。

---

## 二、金融风控里的典型 CEP 场景

1. **短时高频交易 / 盗刷**：同一卡/账户 60 秒内 ≥3 笔交易。
2. **递增试探后大额盗刷**：连续小额试探，金额逐笔放大。
3. **拆分交易（structuring）**：多笔金额刚好低于上报或限额阈值。
4. **机器养号 / 脚本操作**：注册、登录、交易呈现固定时间间隔。
5. **夜间异常大额**：凌晨时段出现远超日常的大额交易。
6. **跨境突发**：短时间内在多个跨境/境外商户连续支付。
7. **设备聚集**：同一设备 10 分钟内切换多个账户登录。

---

## 三、本项目中的实现（`server/riskcontrol/cep_engine.py`）

### 1. 设计
- 每个实体键（`user_id` → `account_id` → `device_id` → `entity_id` → `global`）维护一个**带锁的事件缓冲**；
- 默认最大窗口 1 小时（`max_window_ms=3_600_000`），每个实体最多保留 500 条事件，每次新事件到达时按时间戳裁剪过期事件；
- 事件按时间戳排序后，用真实**时间戳、金额、事件类型**逐条匹配模式，返回命中的证据。

### 2. 内置 5 条模式

| 模式 | 条件 | 窗口 / 阈值 | 动作 | 级别 |
|---|---|---|---|---|
| `rapid_transaction` | 同一实体 ≥3 笔交易 | 60 秒窗口 | ALERT | HIGH |
| `increasing_amount` | 最近连续 3 笔交易，每笔金额 > 前一笔 × 1.5 | 600 秒窗口 | REVIEW | MEDIUM |
| `regular_interval` | ≥5 笔交易，相邻间隔均 < 300 秒 | 1800 秒窗口 | ALERT | HIGH |
| `night_big_transaction` | 单笔金额 > 50000 且发生在 00:00–05:59 | 最新一笔 | BLOCK | CRITICAL |
| `cross_border_rush` | 同一实体 ≥3 笔跨境事件（`event_type=cross_border`） | 300 秒窗口 | REVIEW | HIGH |

### 3. 请求与响应示例

请求（同一用户 3 笔交易，间隔 5 秒）：

```json
POST /api/flink/cep
{
  "event_id": "e-102",
  "user_id": "user-001",
  "event_type": "transaction",
  "amount": 5000,
  "timestamp": 1780300810000
}
```

响应（节选）：

```json
{
  "event_id": "e-102",
  "event_type": "transaction",
  "entity_key": "user_id:user-001",
  "buffer_size": 3,
  "patterns_matched": 1,
  "matches": [
    {
      "pattern_name": "rapid_transaction",
      "pattern": "Rapid Transaction Pattern",
      "matched": true,
      "severity": "HIGH",
      "action": "ALERT",
      "match_details": {
        "entity_key": "user_id:user-001",
        "count": 3,
        "min_count": 3,
        "window_ms": 60000,
        "event_ids": ["e-100", "e-101", "e-102"],
        "time_span_ms": 10000
      }
    }
  ],
  "all_passed": false
}
```

### 4. 当前实现的项目内定位
- 服务于单实例/演示与 unit test，接口路径沿用 `/api/flink/cep`（历史命名），**底层不是 Flink**，而是纯 Python 的滑动窗口状态机；
- 已验证的测试：`server/tests/test_cep.py`（9 个用例，覆盖 5 条模式、实体隔离、窗口过期、稀疏事件不误报）。

---

## 四、与工业级 CEP 引擎（如 Flink CEP）的差距

| 维度 | 本项目当前实现 | 工业级（Apache Flink CEP / Esper / Siddhi） |
|---|---|---|
| 部署形态 | 单进程内存状态 | 分布式集群、状态后端（RocksDB）、Checkpoint |
| 多实例 | gunicorn 多 worker 状态不共享 | 按 key 分区并行、Exactly-Once |
| 时间语义 | 仅处理时间（到达时间） | 事件时间 + Watermark，处理乱序/迟到事件 |
| 规则管理 | 代码内置 5 条模式 | 规则动态加载/热更新，可视化配置 |
| 持久化 | 重启丢失 | 状态持久化、故障恢复 |
| 吞吐 | 测试级 | 十万～百万级 TPS |

**后续演进建议**：
1. 短期：把事件缓冲外置到 Redis（按实体 key 存 ZSET，窗口裁剪 + 原子追加），解决多 worker 共享与重启丢失；
2. 中期：规则配置化（YAML/DB 定义窗口、阈值、动作），支持按租户/场景动态加载；
3. 长期：接入 Apache Flink CEP（Kafka 事件流 → Flink 窗口/模式匹配 → 风控决策），实现事件时间语义与水平扩展。

---

## 五、参考
- Apache Flink CEP 文档：https://nightlies.apache.org/flink/flink-docs-stable/docs/libs/cep/
- Esper（开源 CEP 引擎）：https://www.espertech.com/esper/
- Siddhi（开源流处理/CEP）：https://github.com/siddhi-io/siddhi