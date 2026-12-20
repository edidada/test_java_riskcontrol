# 风控 AI/ML HTTP 服务 (Python Flask + PyTorch) 镜像
# 构建上下文：仓库根目录下的 server/ 目录
# 用法：docker build -t registry.galaxy.local:30500/riskcontrol/riskcontrol-server:git-<sha> -f server/Dockerfile server/
FROM python:3.11-slim

ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1 \
    PIP_NO_CACHE_DIR=1 \
    RISKCONTROL_PORT=8080 \
    RISKCONTROL_MODELS_DIR=/app/models \
    PIP_INDEX_URL=https://pypi.tuna.tsinghua.edu.cn/simple \
    PIP_TIMEOUT=120 \
    PIP_RETRIES=10

# ML 运行时依赖（PyTorch 需要 OpenMP 等）
RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        libgomp1 \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# 先装 CPU 版 PyTorch（避免拉取 CUDA 依赖导致镜像过大），再装其余依赖
COPY requirements.txt .
RUN pip install --no-cache-dir --timeout 120 --retries 10 \
        torch==2.0.1 --index-url https://download.pytorch.org/whl/cpu \
    && pip install --no-cache-dir --timeout 120 --retries 10 -r requirements.txt

# 拷贝应用代码与离线训练入口
COPY app.py train.py ./
COPY riskcontrol/ ./riskcontrol/

# 冷启动基线模型：离线训练并固化到镜像（生产可替换为挂载真实数据训练的产物）
RUN python train.py --output /app/models --bootstrap --rows 800 --backend torch

# 非 root 用户运行（与 k8s runAsNonRoot 配合）
RUN useradd -m -u 1001 appuser \
    && chown -R appuser:appuser /app
USER appuser

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=3s --start-period=20s --retries=3 \
    CMD python -c "import urllib.request,sys; sys.exit(0 if urllib.request.urlopen('http://127.0.0.1:8080/health', timeout=2).status == 200 else 1)" || exit 1

# 生产入口：gunicorn，4 worker，绑定 8080
CMD ["gunicorn", "-w", "4", "-b", "0.0.0.0:8080", "--timeout", "30", "app:app"]