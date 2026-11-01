# 风控系统 Python AI/ML 服务（riskcontrol-server）部署运维 SOP

> 适用对象：riskcontrol-server（Python Flask 风控模型服务）
> 仓库：test_java_riskcontrol（server/ 子目录）
> 集群：k3s（R630 Proxmox），命名空间 `riskcontrol`
> 维护人：风控平台组

---

## 1. 概述

| 项 | 值 |
| --- | --- |
| 服务名 | riskcontrol-server |
| 镜像 | `registry.galaxy.local:30500/riskcontrol/riskcontrol-server:git-<short-sha>` |
| 容器内端口 | 8080（gunicorn，4 worker） |
| NodePort | **30098**（宿主机 `192.168.31.77:30098`） |
| 命名空间 | `riskcontrol` |
| 部署节点 | `k3s-worker4`（私有镜像仓库仅该节点可解析/缓存） |
| 拉取密钥 | `galaxy-registry`（同命名空间内） |
| 健康检查 | `GET /health`（startup/readiness/liveness 探针） |

**服务定位**：基于 Flask 的机器学习风控服务，内部由 `RiskServiceContainer` 加载 6 个引擎
（fraud_detection / ml_classifier / graph_analytics / feature_engineering / cep_engine 等），
通过 `app_factory.create_app()` 暴露 `app:app` 给 gunicorn。

**与其他组件的关系**：该服务**自包含**，不依赖 MySQL / Redis / RocketMQ，
与 Java 风控应用（NodePort 30097）是并列的独立服务。

**关键接口**：
- `GET /health` → `{"status":"UP","service":"risk-control-ai-server","version":"1.0.0"}`
- `POST /api/python/score`、`/api/python/predict`、`/api/python/graph`
- `POST /api/nebula/evaluate`、`/api/flink/cep`

---

## 2. 前置条件

1. **Win11 Docker Desktop 已登录私有仓库**
   - 凭据存储于 desktop credential helper（无需明文），配置见 master `/root/registry-credentials.txt`
   - 验证：`cat ~/.docker/config.json` 含 `registry.galaxy.local:30500` 条目
2. **Windows hosts 映射**（nslookup 解析不到，但 docker 走 hosts）：
   ```
   192.168.31.77 registry.galaxy.local
   ```
3. **k3s 访问**：`ssh k3s-master`（BatchMode，ed25519），`k3s kubectl` 可用
4. **命名空间与密钥**：`riskcontrol` 命名空间已存在；`galaxy-registry` pull secret 已在该命名空间内
   （首次部署需从 `middleware` 命名空间拷贝，见 §5）

---

## 3. 目录与产物

```
test_java_riskcontrol/
├── server/                      # Python 服务源码（独立构建上下文）
│   ├── Dockerfile               # 基于 python:3.11-slim
│   ├── .dockerignore           # 排除 venv/、data/ 等
│   ├── requirements.txt        # 固定版本 ML 依赖
│   ├── app.py                  # 入口（create_app 工厂）
│   ├── package.json            # start:prod = gunicorn -w 4 -b 0.0.0.0:8080 app:app
│   └── riskcontrol/            # 业务代码（引擎、路由）
└── k8s/
    ├── server-deployment.yaml  # Deployment（非 root / 只读根 / 探针）
    └── server-service.yaml     # NodePort 30098
```


---

## 4. 构建镜像

在 Win11（Docker Desktop）执行，**不要**在节点上手工构建：

```bash
cd /d/develops/git/github/java/test_java_riskcontrol
TAG=$(git rev-parse --short HEAD)
IMG=registry.galaxy.local:30500/riskcontrol/riskcontrol-server:git-$TAG

echo "== build $IMG =="
docker build -t "$IMG" -f server/Dockerfile server/
echo "BUILD_RC=$?"

echo "== push =="
docker push "$IMG"
```

> 镜像标签统一为 `git-<short-sha>`（不可变）。回滚时切换 tag，不覆盖旧镜像。

### 踩坑记录（必读）

| # | 现象 | 根因 | 解决 |
| --- | --- | --- | --- |
| 1 | pip 安装 tensorflow/torch 报平台不支持或编译错 | **Python 版本不对**：tensorflow 2.13 / torch 2.0.1 仅支持到 Python 3.11，不支持 3.12 | 基础镜像固定用 `python:3.11-slim`。注意 `server/venv` 是 3.12，**仅能本地开发**，不能用于构建镜像 |
| 2 | `pip ReadTimeoutError: files.pythonhosted.org` | 国内网络直连 PyPI 超时 | Dockerfile 已设 `PIP_INDEX_URL=https://pypi.tuna.tsinghua.edu.cn/simple` + `PIP_TIMEOUT=120` + `PIP_RETRIES=10` |
| 3 | `docker build` 卡在发送构建上下文 | 上下文 `server/` 含 `venv/`（3.12，数百 MB）与 `data/` | `server/.dockerignore` 已排除 `venv/`、`data/`、`*.md`、`demo_classify.py` 等 |
| 4 | Pod 一直处于 `ContainerCreating` / 启动极慢 | 镜像含 tensorflow+torch，体积数 GB，worker4 首次拉取 + 模型加载慢 | `startupProbe` 已给 150s 宽限（`failureThreshold:30 × periodSeconds:5`）；勿调小 |
| 5 | `ImagePullBackOff` | `riskcontrol` 命名空间缺少 `galaxy-registry` 密钥，或镜像 tag 不存在 | 见 §5 步骤 2 拷贝密钥；确认 `docker push` 成功 |

---

## 5. 部署

```bash
REPO=/d/develops/git/github/java/test_java_riskcontrol
cd "$REPO"

# 1) 拷贝 k8s 清单到 master
scp -o BatchMode=yes -r k8s k3s-master:/tmp/rc-k8s

# 2) 在 riskcontrol 命名空间确保 galaxy-registry 拉取密钥存在
#    （私有仓库密钥在 middleware 命名空间，需跨命名空间拷贝）
ssh k3s-master 'k3s kubectl get secret galaxy-registry -n middleware -o yaml \
  | sed "s/namespace: middleware/namespace: riskcontrol/" \
  | k3s kubectl apply -f -'

# 3) 应用 Deployment 与 Service
ssh k3s-master 'k3s kubectl -n riskcontrol apply -f /tmp/rc-k8s/server-deployment.yaml -f /tmp/rc-k8s/server-service.yaml'

# 4) 等待滚动就绪（模型加载慢，放宽超时）
ssh k3s-master 'k3s kubectl -n riskcontrol rollout status deployment/riskcontrol-server --timeout=300s'
```

> 说明：Deployment 已声明 `imagePullSecrets:[galaxy-registry]`、`nodeName: k3s-worker4`、
> `runAsNonRoot` + `uid 1001`、`readOnlyRootFilesystem:true`（挂 `emptyDir` 到 `/tmp`）、
> 以及 `/health` 三类探针，无需额外手工配置。


---

## 6. 验证

```bash
# 6.1 健康检查（期望返回 status:UP）
curl -sS --max-time 10 http://192.168.31.77:30098/health

# 6.2 示例评分请求
curl -sS --max-time 20 -X POST http://192.168.31.77:30098/api/python/score \
  -H 'Content-Type: application/json' \
  -d '{"user_id":"u123","amount":1000,"features":{"v1":1.0}}'
```

期望：`/health` 返回 `{"status":"UP","service":"risk-control-ai-server",...}`；
评分接口返回 JSON 结果（具体字段由引擎决定）。

---

## 7. 回滚

```bash
# 查看发布历史
ssh k3s-master 'k3s kubectl -n riskcontrol rollout history deployment/riskcontrol-server'

# 回滚到上一版本
ssh k3s-master 'k3s kubectl -n riskcontrol rollout undo deployment/riskcontrol-server'

# 推荐：显式切回已知可用镜像（标签不可变，最安全）
ssh k3s-master 'k3s kubectl -n riskcontrol set image deployment/riskcontrol-server \
  riskcontrol-server=registry.galaxy.local:30500/riskcontrol/riskcontrol-server:git-<known-good-sha>'
```

---

## 8. 故障排查

| 现象 | 可能原因 | 排查/处理 |
| --- | --- | --- |
| `ImagePullBackOff` | 镜像 tag 不存在 / `galaxy-registry` 密钥缺失 / worker4 无法解析仓库 | 1) 确认 `docker push` 成功且 tag 匹配；2) `k3s kubectl -n riskcontrol get secret galaxy-registry` 存在；3) 在 worker4 上 `docker pull` 同 tag 验证；4) 复查 Windows hosts 映射 |
| Pod 长期 `ContainerCreating` / 启动慢 | 镜像大（tensorflow+torch）、首拉+模型加载慢 | 等待；确认 `startupProbe` 宽限 150s；`k3s kubectl -n riskcontrol describe pod` 看事件 |
| `CrashLoopBackOff` 报只读/写盘失败 | 向只读根文件系统写文件 | 确认服务只写 `/tmp`；env `HOME=/tmp`、`XDG_CACHE_HOME=/tmp` 已设；不要写 `/app` |
| 503 / 端口不通 | Service 或探针配置错 | 确认 Service `nodePort:30098` 且 `selector: app:riskcontrol-server` 与 Pod 标签一致；容器内监听 8080 |
| `OOMKilled` | 模型占内存超 2Gi | 调高 `limits.memory`（deployment.yaml）；或减小 gunicorn worker 数 |
| 启动报用户不存在 | 镜像未含 uid 1001 | 确认 Dockerfile `useradd -m -u 1001 appuser` 已执行并 `USER appuser` |

常用命令：
```bash
ssh k3s-master 'k3s kubectl -n riskcontrol get pods -o wide'
ssh k3s-master 'k3s kubectl -n riskcontrol logs -f deployment/riskcontrol-server'
ssh k3s-master 'k3s kubectl -n riskcontrol describe deployment riskcontrol-server'
```

---

## 9. 资源配置说明

- **副本**：1（无状态，按需横向扩展）
- **资源**：`requests {cpu:200m, memory:512Mi}`，`limits {memory:2Gi}`
- **运行时**：gunicorn 4 worker，绑定 `0.0.0.0:8080`
- **安全**：`runAsNonRoot` uid/gid 1001、`readOnlyRootFilesystem:true`（挂 `emptyDir` 到 `/tmp`）、`capabilities.drop:[ALL]`、`seccompProfile:RuntimeDefault`
- **探针**：`/health` —— startup(150s 宽限) / readiness(10s) / liveness(20s)
- **调度**：`nodeName: k3s-worker4`（私有仓库仅该节点可解析）

**相关文档**：
- Java 风控应用部署：见本仓库 `k8s/deploy.ps1` 与 `k8s/README.md`
- 通用 k3s 部署规范：`r630-proxmox8/cicd/app-deploy-win11-to-k3s.md`
