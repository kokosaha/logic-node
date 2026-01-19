# IoT Simulator Dockerfile
# 基于OpenJDK 8的轻量级镜像

FROM openjdk:8-jre-alpine

# 维护者信息
LABEL maintainer="IoT Simulator Team"
LABEL description="IoT MQTT Client Simulator"
LABEL version="1.0.0"

# 设置工作目录
WORKDIR /app

# 安装必要的工具
RUN apk add --no-cache \
    bash \
    curl \
    tzdata

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 创建日志目录
RUN mkdir -p /app/logs

# 复制jar文件
# 构建时需要先执行: cd backend && mvn clean package
COPY backend/target/iot-simulator-1.0.0.jar /app/app.jar

# 复制配置文件（可选）
# COPY application.yml /app/config/application.yml
# COPY backend/src/main/resources/config/simulator-config.json /app/config/simulator-config.json

# 暴露端口
# 8080: Web服务端口
EXPOSE 8080

# 健康检查
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# JVM参数
ENV JAVA_OPTS="-Xmx512m -Xms256m -XX:+UseG1GC -XX:+PrintGCDetails -XX:+PrintGCDateStamps"

# Spring Boot环境变量
ENV SERVER_PORT=8080
ENV MQTT_BROKER_URL=tcp://localhost:1883

# 启动命令
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar \
  --server.port=$SERVER_PORT \
  --simulator.mqtt.broker-url=$MQTT_BROKER_URL"]
