# 风险控制系统 · k3s 部署说明

## 架构
- 应用：Spring Boot 2.7 可执行 jar，运行在 riskcontrol 命名空间（1 副本，NodePort 30097）。
- 中间件复用 middleware 命名空间（按 r630 的命名空间规划）：
  - MySQL  -> mysql.middleware.svc.cluster.local:3306，库名 riskcontrol
  - Redis  -> redis.middleware.svc.cluster.local:6379
- 应用通过 Deployment 的 env 覆盖 application.properties 里的 localhost，指向集群内服务，无需改代码。

## 部署文件（本目录）
| 文件 | 作用 |
|---|---|
| Dockerfile | 基于 registry.galaxy.local:30500/base/eclipse-temurin:17-jre 构建运行镜像 |
| namespace.yaml | 创建 riskcontrol 命名空间 |
| secret.yaml | 数据库密码 Secret 模板（真实密码用命令创建，不入库） |
| deployment.yaml | Deployment：env 覆盖数据源/Redis、探针、资源限位、galaxy-registry 拉取凭证 |
| service.yaml | NodePort 30097 |
| deploy.ps1 | 一键：构建 -> 打镜像 -> 推仓库 -> apply -> 冒烟（PowerShell，不用 git bash） |

## 一键部署
```powershell
# 首次前置（仅一次）：
#   bash cicd/scripts/win11-docker-registry-trust.sh   # Docker VM 信任私有 CA
#   docker login registry.galaxy.local:30500           # 凭据见 master /root/registry-credentials.txt
powershell -ExecutionPolicy Bypass -File k8s/deploy.ps1
```

## 踩过的坑（已解决）
1. imagePullSecret 是命名空间级的：galaxy-registry 只在 middleware 里有，应用 ns 必须另建一份，否则 ImagePullBackOff。deploy.ps1 已自动复制。
2. MySQL 密码：application.properties 里硬编码的 5Edidada 是错的；集群里 middleware/MySQL 的 root 密码是 ChangeMe_2026!，用 env SPRING_DATASOURCE_PASSWORD 覆盖。
3. schema 不会自动建：spring.sql.init.mode=never，必须手动把 mysql8.sql 导入 riskcontrol 库。

## 从 Win11 访问（三种方式）
### A. NodePort（最简单，已验证可用）
浏览器 / curl 直接打 master 节点 IP：
```
http://192.168.31.77:30097/riskcontrol/api/v1/health
http://192.168.31.77:30097/riskcontrol/api/v1/meta/scenes
```
192.168.31.77 是 k3s-master 的局域网 IP；NodePort 在所有节点都监听，用 worker IP 也行。

### B. kubectl port-forward（适合本地开发）
先把 master 的 kubeconfig 拿到本机（注意把 server 改成 https://192.168.31.77:6443）：
```powershell
ssh k3s-master 'cat /etc/rancher/k3s/k3s.yaml' > $env:USERPROFILE.kubeconfig
# 编辑该文件，把 server: https://127.0.0.1:6443 改成 https://192.168.31.77:6443
$env:KUBECONFIG = $env:USERPROFILE + '.kubeconfig'
kubectl -n riskcontrol port-forward svc/riskcontrol 8097:8097
# 然后访问 http://localhost:8097/riskcontrol/...
```

### C. Ingress / Traefik（生产推荐，本环境未配置）
集群自带 Traefik，可加 IngressRoute 暴露域名，避免直接用 NodePort。

## 测试
详见仓库根目录 DEPLOY_TEST_REPORT.md。
