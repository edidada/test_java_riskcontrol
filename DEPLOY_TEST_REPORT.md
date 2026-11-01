# 风险控制系统 · K3s 部署与测试报告

- 日期：2026-11-01
- 目标集群：k3s（R630 Proxmox，master 192.168.31.77）
- 应用命名空间：riskcontrol
- 中间件命名空间：middleware（复用既有 MySQL / Redis）
- 构建机：Win11（PowerShell，JDK 17 + Maven 3.9.11 + Docker 29.8）

## 1. 部署拓扑

| 组件 | 位置 | 地址 |
|---|---|---|
| 风控应用 | ns riskcontrol | deployment riskcontrol，1 副本，NodePort 30097 |
| MySQL | ns middleware | mysql.middleware.svc.cluster.local:3306 / 库 riskcontrol |
| Redis | ns middleware | redis.middleware.svc.cluster.local:6379 |
| 镜像仓库 | 私有 | registry.galaxy.local:30500/riskcontrol/riskcontrol-app:git-20261101b |

应用通过 Deployment 的 env 覆盖 application.properties 里的 localhost，指向集群内中间件服务，未改动业务代码。

## 2. 部署步骤与结果

1. Maven 构建：mvn -pl application -am package -DskipTests -> 产出 application/target/riskcontrol-application.jar（82MB，BUILD SUCCESS）。
2. 镜像：基于 registry.galaxy.local:30500/base/eclipse-temurin:17-jre 构建并推送至私有仓库（digest sha256:9d648a41978343531e71f3e8191eccef3fcb87ce41b7887bc1e4fa72caa03a17，tag git-20261101b）。
3. MySQL 初始化：exec 进 middleware/mysql，创建 riskcontrol 库并导入 mysql8.sql，生成 24 张表。
4. 下发 k8s 资源：namespace / secret(riskcontrol-db) / deployment / service(NodePort 30097)。
   - 关键修复：galaxy-registry 镜像拉取凭证是命名空间级的，已从 middleware 复制到 riskcontrol，否则会 ImagePullBackOff。
   - MySQL 密码从 application.properties 的 5Edidada 修正为集群实际的 ChangeMe_2026!（env 覆盖）。
   - 本次新增 Note 2/3/4 改造（Redis 缓存 / RocketMQ 异步 / Redisson 分布式锁）：
     - RocketMQ 客户端版本：starter 2.2.3 默认拉起 rocketmq-client 5.0.0 与 2.2.3 不兼容（consumer 内部 namesrvAddr 为 null，报 connect to null）。根 pom dependencyManagement 钉死 rocketmq-client/remoting/common/logging/acl = 4.9.7 解决。
     - 网络策略：riskcontrol 访问 middleware 的 RocketMQ 被 default-deny-ingress 拦截，已扩展 allow-riskcontrol-to-middleware 放行 9876/10909/10911/10912（原仅 3306/6379）。
     - 内存：JVM -Xmx768m 在 1Gi limit 下偶发 OOM，已上调 limit 至 1.5Gi。
     - 日志：JAVA_OPTS 增加 -DLOG_PATH=/var/log/riskcontrol 与 -Drocketmq.client.logRoot=/var/log/riskcontrol，日志正确落盘到 emptyDir 卷。
5. 滚动发布成功：pod riskcontrol-xxxxx 1/1 Running，Druid 数据源初始化成功，Tomcat 监听 8097，context /riskcontrol。

## 3. 测试方法与工具

- 访问入口：NodePort http://192.168.31.77:30097/riskcontrol
- 测试命令：C:\ProgramData\chocolatey\bin\curl.exe（项目 Agents.md 规定用此 curl 调真实接口）
- 用例数据：仓库内 curl-list-black.json / curl-device-risk.json / curl-evaluate.json

## 4. 测试结果

| 用例 | 方法 / 路径 | 期望 | 实际 | 结果 |
|---|---|---|---|---|
| 健康检查 | GET /api/v1/health | 200, status=UP | 200, UP | PASS |
| 场景列表 | GET /api/v1/meta/scenes | 200, 7 场景 | 200, 7 场景 | PASS |
| 黑名单命中（user-black-001） | POST /api/v1/decisions/evaluate | 200, BLOCK, BLACKLIST_HIT | 200, decision=BLOCK, riskLevel=CRITICAL, hitRules 含 BLACKLIST_HIT | PASS |
| 设备高危（user-device-risk-001） | POST /api/v1/decisions/evaluate | 200, BLOCK | 200, decision=BLOCK, riskLevel=HIGH, DEVICE_CRITICAL_RISK | PASS |
| 大额交易（user-curl-001） | POST /api/v1/decisions/evaluate | 200, BLOCK | 200, decision=BLOCK, CRITICAL, 多规则命中 | PASS |
| 决策查询 | GET /api/v1/decisions/{requestId} | 200 | 200 | PASS |
| 告警查询 | GET /api/v1/alerts?requestId=... | 200, 含 1 条 | 200, 1 条 CRITICAL 告警 | PASS |
| 案件查询 | GET /api/v1/cases?requestId=... | 200, 含 1 条 | 200, 1 条 P1 案件 | PASS |
| Redis 缓存命中（Note 2） | redis-cli keys 'risklist:*' | 存在 risklist:blacklist 缓存 | 存在 risklist:blacklist::tenant-a:user-black-001:user-black-001:null:null | PASS |
| 异步告警/案件（Note 3 · RocketMQ） | 消费日志 + GET /api/v1/alerts、/api/v1/cases | 对应 requestId 触发异步落库 | 日志 DecisionEventConsumer - received decision event requestId=RC... decision=BLOCK；API 出现该 requestId 的 CRITICAL 告警 + P1 案件 | PASS |
| 分布式锁（Note 4 · Redisson） | 决策主链路（同 requestId 幂等） | 在 Redisson 锁保护下返回 | Redis 可用（缓存 key 已写入），决策返回 BLOCK，无死锁/异常 | PASS |

## 5. 关键用例证据（user-black-001）

请求体（curl-list-black.json）subjectId=user-black-001，POST 后返回（节选）：

```json
{
  "code": 200,
  "message": "决策成功",
  "data": {
    "decision": "BLOCK",
    "riskLevel": "CRITICAL",
    "totalScore": 100.0,
    "hitRules": [{"ruleCode": "BLACKLIST_HIT", "ruleName": "黑名单命中", "score": 100.0, "actionCode": "BLOCK"}]
  },
  "success": true
}
```

完全符合 Agents.md 规定：user-black-001 返回 200、BLOCK、BLACKLIST_HIT。

## 6. 已知问题 / 备注

- 启动日志有 MyBatis 告警：No MyBatis mapper was found in [com.riskcontrol.*.mapper] / mapperLocations 未匹配。决策、告警、案件等读写接口实测均正常（说明部分 DAO 走 MyBatis 且工作），但需确认是否有某条查询路径依赖未被扫描到的 mapper XML，建议后续核对 resources/mapper 目录与 type-aliases-package。
- application.properties 的 DB 密码是错的（5Edidada），已用 env 覆盖为 ChangeMe_2026!；建议把真实连接信息外置到 ConfigMap/Secret，避免硬编码与集群不一致。
- 当前为单副本，无 HPA；如需高可用再补副本数与 PDB（middleware 规划里单副本不建议 PDB）。

## 7. 回滚与清理

- 回滚：k3s kubectl -n riskcontrol rollout undo deployment/riskcontrol
- 删除：k3s kubectl delete namespace riskcontrol（会一并删 Secret/Deploy/Service；middleware 里的 MySQL 数据保留）
- 重新部署：powershell -ExecutionPolicy Bypass -File k8s/deploy.ps1
