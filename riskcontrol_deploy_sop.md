# 风控系统 - Python 推理服务（server/）部署 SOP

本 SOP 记录将 server/ 下的 Python Flask 风控推理服务打包为镜像并部署到 k3s 集群的标准流程。
包含本次部署中踩到的关键环境坑（均已验证可用）。

---

## 0. 环境关键约束（务必先读）

1. 镜像必须含 tensorflow / torch，二者都需要 AVX2 指令集。
   当前集群只有 ubuntu2404-dev 支持 AVX2（其余 master / worker1~4 均为 QEMU 虚拟机，CPU 无 AVX2/FMA）。
   在【非 AVX2 节点】上 import tensorflow 会直接触发 SIGILL（exit code 132），gunicorn worker 不断崩溃。
   => 服务必须调度到 ubuntu2404-dev。
2. 集群节点无法访问公网（Docker Hub / PyPI 均超时），只能访问内网私有仓库 registry.galaxy.local:30500。
   => 镜像只能在能联网的机器（本机 Win11 Docker Desktop）构建，再离线灌入目标节点。
3. 私有仓库对大镜像上传极慢且不稳定（实测 ~0.3 MB/s 然后 EOF）。
   => 不要用 docker push 推这个 ~10GB 镜像，改用 docker save + scp + k3s ctr import 直接灌进节点 containerd。
4. 服务实际监听 8080（gunicorn），不是 5000。Dockerfile: EXPOSE 8080 + CMD gunicorn -w 4 -b 0.0.0.0:8080 app:app。
5. 容器以 UID 1001（appuser）运行，k8s securityContext.runAsUser 应设为 1001。

---

## 1. 构建镜像（在可联网的本机，如 Win11 Docker Desktop）

用 buildx --load 把镜像留在本地 daemon，不要走 docker buildx 默认的推送到仓库（会去连私有仓库并 EOF 失败）。

    cd <repo>/server
    TAG=git-$(git rev-parse --short HEAD)     # 例如 git-ce6e8bf
    IMG=registry.galaxy.local:30500/riskcontrol/riskcontrol-server:$TAG
    docker buildx build --load -t "$IMG" -f Dockerfile .
    docker images | grep riskcontrol-server

镜像虚拟大小约 10GB（tensorflow + torch），docker save 出的 tar 约 3.1GB。

## 2. 离线传输并导入目标节点（ubuntu2404-dev）

    # 1) 导出为 tar（本机）
    docker save "$IMG" -o /tmp/rc-server.tar
    # 2) 传到 AVX2 节点（内网 scp 实测 ~75 MB/s，3GB 约 40s）
    scp -o BatchMode=yes /tmp/rc-server.tar ubuntu2404-dev:/tmp/rc-server.tar
    # 3) 在节点上导入 containerd（k3s ctr 默认 namespace 即 k8s.io，kubelet 可直接使用）
    ssh ubuntu2404-dev "k3s ctr images import /tmp/rc-server.tar"
    # 4) 校验
    ssh ubuntu2404-dev "k3s ctr images list | grep riskcontrol-server"
    # 5) 清理节点上的 tar（可选）
    ssh ubuntu2404-dev "rm -f /tmp/rc-server.tar"

## 3. 集群侧：命名空间与拉取 Secret

    kubectl create namespace riskcontrol            # 首次需要
    # 使用私有仓库【拉取】账号（regread）创建 pull secret，凭据见 master /root/registry-credentials.txt
    kubectl -n riskcontrol create secret docker-registry galaxy-registry \
      --docker-server=registry.galaxy.local:30500 \
      --docker-username=regread \
      --docker-password=<REGREAD_PASS> \
      --docker-email=regread@galaxy.local

因为镜像已离线灌入节点且 imagePullPolicy: IfNotPresent，实际不会去拉仓库；
但 deployment 引用了 imagePullSecrets: [galaxy-registry]，该 secret 必须存在，否则 Pod 创建报 secret not found。

## 4. 部署 manifest（k8s/riskcontrol-server-deployment.yaml + -service.yaml）

关键点（已写入文件）：
- nodeName: ubuntu2404-dev —— 必须用 AVX2 节点，否则 TF 直接 SIGILL。
- imagePullPolicy: IfNotPresent —— 用本地已导入的镜像。
- 容器端口 / 探针端口均为 8080。
- securityContext.runAsUser/Group: 1001（对应镜像内 appuser）。
- 资源：请求 cpu 1 / mem 2Gi，限制 cpu 4 / mem 8Gi。
  （gunicorn 4 个 worker 各自加载一份 TF，内存占用较大；8Gi 留足余量。）
- startupProbe 指向 /health，periodSeconds:10, failureThreshold:30（启动时训练模型，留 5 分钟窗口）。
- 挂载 emptyDir 到 /tmp 与 /app/models（模型自训练后落盘用）。

    kubectl apply -f k8s/riskcontrol-server-deployment.yaml \
                 -f k8s/riskcontrol-server-service.yaml
    kubectl -n riskcontrol get pods -o wide
    kubectl -n riskcontrol logs -l app=riskcontrol-server --tail=50

## 5. 验证

    POD=$(kubectl -n riskcontrol get pod -l app=riskcontrol-server -o jsonpath='{.items[0].metadata.name}')
    kubectl -n riskcontrol port-forward $POD 18080:8080 &
    curl -s http://localhost:18080/health          # => {"status":"UP", ...}
    curl -s -X POST http://localhost:18080/api/python/predict \
      -H 'Content-Type: application/json' \
      -d '{"transaction_id":"t1","amount_percentile":0.9,"is_night":1,"is_emulator":1,"frequency_ratio":0.6,"location_change":10,"device_risk":0.8,"velocity":0.7,"hour":3,"day_of_week":1,"amount_zscore":0.5}'

服务启动时会用合成数据自训练 IsolationForest / LOF / OneClassSVM / Autoencoder（TF），无需提前准备模型文件，开箱即用。

---

## 6. 排障 & 备注

- worker 崩溃 exit 132（SIGILL）：节点 CPU 无 AVX2。确认 Pod 跑在 ubuntu2404-dev。
- Pod 一直 ContainerCreating / ImagePullBackOff：镜像没灌进该节点；回到第 2 步导入，或确认 nodeName 与导入节点一致。
- 本机 Docker Desktop 守护进程 unable to start：做大镜像（save/buildx）后偶发。
  可在终端重启 Docker Desktop 后端（如 wsl --terminate docker-desktop 后重新打开 Docker Desktop），待 docker info 恢复 Server Version 后再试。
- 不要用 docker push 推这个镜像到私有仓库：实测上传 ~0.3MB/s 且会 EOF，离线灌入是可靠路径。
- Java 风控应用 riskcontrol-app 走另一套（标签 riskcontrol-app:git-...，端口 8097，上下文 /riskcontrol），与本 Python 服务相互独立。
