# 风控 AI/ML HTTP 服务 (Python Flask) 镜像
# 构建上下文：仓库根目录下的 server/ 目录
# 用法：docker build -t registry.galaxy.local:30500/riskcontrol/riskcontrol-server:git-<sha> -f server/Dockerfile server/
FROM python:3.11-slim

ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1 \
    PIP_NO_CACHE_DIR=1 \
    RISKCONTROL_PORT=8080 \
    PIP_INDEX_URL=https://pypi.tuna.tsinghua.edu.cn/simple \
    PIP_TIMEOUT=120 \
    PIP_RETRIES=10

# ML 运行时依赖（tensorflow / torch 需要 OpenMP 等）
RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        libgomp1 \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# 先装依赖（利用镜像层缓存）
COPY requirements.txt .
RUN pip install --no-cache-dir --timeout 120 --retries 10 -r requirements.txt

# 拷贝应用代码
COPY app.py .
COPY riskcontrol/ ./riskcontrol/
COPY package.json .

# 非 root 用户运行（与 k8s runAsNonRoot 配合）
RUN useradd -m -u 1001 appuser \
    && chown -R appuser:appuser /app
USER appuser

EXPOSE 8080

# 生产入口：gunicorn，4 worker，绑定 8080
CMD ["gunicorn", "-w", "4", "-b", "0.0.0.0:8080", "app:app"]
