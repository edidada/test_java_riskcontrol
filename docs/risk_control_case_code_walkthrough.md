# 风控案例代码说明

## 统一入口

`DecisionApiController` 将 HTTP 请求转换为 `DecisionCommand`，调用 `DecisionOrchestratorServiceImpl.evaluate`。该服务先按租户、合作方、场景和合作方请求号查询历史结果，保证重复请求返回同一决策。

## 放行案例

`HeuristicFeatureService` 构造金额、夜间、设备、IP 和设备风险特征。`StaticRuleEngine` 未命中强规则或审核规则时，编排器返回 `PASS` 和 `ALLOW`。

## 黑名单拦截

`JdbcRiskListService` 查询 `rc_list_entry` 中启用且在有效期内的 BLACK 条目，覆盖 USER、ACCOUNT、DEVICE、IP。`StaticRuleEngine` 将结果转换为优先级 1 的 `BLACKLIST_HIT`；`DecisionOrchestratorServiceImpl` 发现 BLOCK 动作后返回拦截结果。

## 设备行为拦截

`DeviceRiskServiceImpl` 从 `ext.deviceProfile` 与 `ext.behavior` 计算风险分；模拟器、Root、低完整性分、失败次数和异常点击间隔会累加分数。分数不低于 90 时，`StaticRuleEngine` 生成 `DEVICE_CRITICAL_RISK`，最终拦截。

## 告警、案件、审计

拦截和审核结果由 `DecisionPostProcessServiceImpl` 调用 `RiskOpsServiceImpl` 创建告警和案件。`JdbcDecisionAuditService` 在同一决策事务中写入 `rc_audit_log` 与 `rc_outbox_event`，便于审计和后续消息发布。
