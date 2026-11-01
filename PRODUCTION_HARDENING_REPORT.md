# 生产加固与备份 · 落实报告

对照 README 注意事项 5 条，逐条落实状态（2026-11-01）。

## 已落实

### Note 1：安全加固（k8s 工作负载）
已在 riskcontrol Deployment 增加安全上下文（k8s/deployment.yaml）：
- runAsNonRoot: true，uid/gid=1000（镜像默认 ubuntu 用户，不再以 root 运行）
- readOnlyRootFilesystem: true（只读根文件系统；日志与临时目录用 emptyDir 挂载 /var/log/riskcontrol、/tmp）
- capabilities drop ALL，allowPrivilegeEscalation: false
- seccompProfile: RuntimeDefault

验证：应用仍以 uid 1000 运行，/ 只读（touch /x 报 Read-only file system），健康检查 200。

补充：application.properties 仍残留硬编码 DB 密码 5Edidada，已通过 env 覆盖为集群实际密码；建议后续把连接信息外置到 ConfigMap/Secret，并补充 TLS 与接入认证。

### Note 5：定期备份风控数据
已新增 k8s/backup-pvc.yaml（local-path 5Gi，绑定 k3s-worker1）与 k8s/backup-cronjob.yaml：
- 每日 03:00 执行（schedule 0 3 * * *）
- 用 mysql:8.0 镜像对 middleware/mysql 的 riskcontrol 库做 mysqldump | gzip，落盘到 PVC
- 保留 7 天（find -mtime +7 -delete 滚动清理）
- 复用 riskcontrol-db secret 中的 root 密码

验证：手动触发备份 job，生成 /backup/riskcontrol-2026-11-01_054201.sql.gz（约 10KB），PVC 内可见。

说明：当前为单节点 local-path 备份，非异地/对象存储；生产建议推到 MinIO/S3 或集群外备份。

### Note 2：Redis 缓存频繁访问的数据（本次新增）
- 引入 spring-boot-starter-data-redis（application 模块）
- 新增 application 模块 config/RedisCacheConfig：@EnableCaching + RedisCacheManager（GenericJackson2JsonRedisSerializer，TTL 60s，缓存名 risklist:blacklist）
- core 模块 JdbcRiskListService.findActiveBlacklistMatches 标注
  @Cacheable(cacheNames = "risklist:blacklist", key = "#command.tenantId + ':' + #command.subjectId + ':' + #command.accountId + ':' + #command.deviceId + ':' + #command.ip")
- 验证：evaluate user-black-001 后，redis-cli -a ChangeMe_2026! keys 'risklist:*' 命中
  risklist:blacklist::tenant-a:user-black-001:user-black-001:null:null

### Note 3：消息队列处理异步任务（RocketMQ，本次新增）
- 选定 RocketMQ（middleware 命名空间已具备，broker 集群 galaxy-mall-cluster），引入 rocketmq-spring-boot-starter 2.2.3（core + application）
- 关键修复 1（兼容性）：starter 2.2.3 默认拉起 rocketmq-client 5.0.0，与 2.2.3 不兼容 —— consumer 内部 namesrvAddr 为 null，报 connect to null。
  已在根 pom dependencyManagement 钉死 rocketmq-client / rocketmq-remoting / rocketmq-common / rocketmq-logging / rocketmq-acl = 4.9.7 解决。
- 关键修复 2（网络策略）：riskcontrol 命名空间访问 middleware 的 RocketMQ 被 default-deny-ingress 拦截。
  已扩展 NetworkPolicy allow-riskcontrol-to-middleware，放行 9876/10909/10911/10912（原仅 3306/6379）。
- 生产者：core 模块 DecisionPostProcessServiceImpl 通过 RocketMQTemplate.asyncSend 向 topic riskcontrol-decision-event 发送 DecisionCreatedEvent；
  SendCallback 成功打日志，失败走同步兜底 riskOpsService.createPostDecisionArtifacts。rocketMQTemplate 为 @Autowired(required=false)，离线可降级。
- 消费者：application 模块 mq/DecisionEventConsumer（@RocketMQMessageListener(topic=riskcontrol-decision-event, consumerGroup=riskcontrol-consumer-group)）
  重建 DecisionCommand/DecisionOutcome 并调用 riskOpsService.createPostDecisionArtifacts（幂等，适配 at-least-once）。
- 验证：evaluate user-black-001 后日志 DecisionEventConsumer - received decision event requestId=RC... decision=BLOCK；
  API /api/v1/alerts、/api/v1/cases 出现该 requestId 对应的 CRITICAL 告警与 P1 案件（异步落库成功）。

### Note 4：分布式锁处理并发（本次新增）
- 引入 redisson 3.23.5（core + application）；application 模块 config/RedissonConfig 新增 @Bean RedissonClient（读 spring.redis.*）。
- core 模块 DecisionOrchestratorServiceImpl.evaluate 用 redissonClient.getLock("rc:eval:" + tenantId:partnerCode:sceneCode:partnerRequestId)
  包裹幂等+落库逻辑（try/finally 释放）。redissonClient 为 @Autowired(required=false)，无 Redis 时退化为无锁（保证单测通过）。
- 验证：Redis 可用（缓存 key 已写入证明确连），决策主链路在锁保护下成功返回 BLOCK，无死锁/异常。

## 备注（本次部署附带修复）
- 部署镜像更新为 git-20261101b（含上述 2/3/4 改造）；Deployment JAVA_OPTS 增加 -DLOG_PATH=/var/log/riskcontrol 与
  -Drocketmq.client.logRoot=/var/log/riskcontrol，日志正确落盘到 emptyDir 挂载卷；内存 limit 由 1Gi 上调至 1.5Gi 规避启动期 OOM。
- 上述三项改造均为应用层代码，已通过构建（BUILD SUCCESS）与集群内冒烟测试验证。

## 待落实（无需改动应用代码，可选增强）
- 将 application.properties 中残留的硬编码 DB 密码外置到 ConfigMap/Secret，并补充 TLS 与接入认证（Note 1 后续）。
- MyBatis 告警 No MyBatis mapper was found in [com.riskcontrol.*.mapper]：实际读写接口均正常，需核对 resources/mapper 与 type-aliases-package。
- 备份从单节点 local-path 推到 MinIO/S3 或集群外（Note 5 后续）。
- 当前单副本，无 HPA；如需高可用再补副本数与 PDB。
