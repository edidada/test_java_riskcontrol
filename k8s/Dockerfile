# 风险控制系统 - 应用镜像
# 构建上下文：仓库根目录（test_java_riskcontrol/）
# 用法：docker build -t registry.galaxy.local:30500/riskcontrol/riskcontrol-app:git-<sha> -f k8s/Dockerfile .
FROM registry.galaxy.local:30500/base/eclipse-temurin:17-jre

WORKDIR /app
COPY application/target/riskcontrol-application.jar app.jar

ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75"
EXPOSE 8097

ENTRYPOINT ["sh", "-c", "exec java ${JAVA_OPTS} -jar /app/app.jar"]
