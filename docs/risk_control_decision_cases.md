# 风控决策案例

## 1. 放行：正常支付

请求：

```json
{"tenantId":"tenant-a","partnerCode":"partner-a","partnerRequestId":"case-pass-001","sceneCode":"PAYMENT_PRE","subjectType":"USER","subjectId":"user-normal-001","accountId":"acc-normal-001","amount":500.00,"currency":"CNY","ip":"10.0.0.1","deviceId":"device-normal-001","occurTime":"2026-08-01T10:00:00+08:00"}
```

预期：`PASS`，动作 `ALLOW`。金额低于大额阈值、非风险 IP、有设备标识，且未命中黑/灰名单。

## 2. 拦截：数据库黑名单

前置数据：`rc_list_entry` 存在启用且在有效期内的 `tenant-a / BLACK / USER / user-black-001`。

请求：

```json
{"tenantId":"tenant-a","partnerCode":"partner-a","partnerRequestId":"case-block-list-001","sceneCode":"PAYMENT_PRE","subjectType":"USER","subjectId":"user-black-001","amount":100.00,"currency":"CNY","ip":"10.0.0.1","deviceId":"device-safe-001","occurTime":"2026-08-01T10:00:00+08:00"}
```

预期：`BLOCK`，命中 `BLACKLIST_HIT`，动作 `CREATE_ALERT`、`CREATE_CASE`、`FREEZE_ACCOUNT`。

## 3. 拦截：高危设备与异常行为

请求中的 `ext`：

```json
{"deviceProfile":{"rooted":true,"emulator":true,"integrityScore":40},"behavior":{"failedAttempts":4,"clickIntervalMs":80,"copyPasteCount":3}}
```

预期：设备风险分不低于 90，命中 `DEVICE_CRITICAL_RISK`，返回 `BLOCK`。完整请求见根目录 `curl-device-risk.json`。

## 4. 人工审核：夜间中等金额且未上报设备

请求：

```json
{"tenantId":"tenant-a","partnerCode":"partner-a","partnerRequestId":"case-review-001","sceneCode":"PAYMENT_PRE","subjectType":"USER","subjectId":"user-review-001","amount":30000.00,"currency":"CNY","ip":"10.0.0.1","deviceId":"","occurTime":"2026-08-01T23:30:00+08:00"}
```

预期：命中 `NIGHT_LARGE_REVIEW` 与 `MISSING_DEVICE`，返回 `REVIEW`，并自动创建告警和人工审核案件。
