#!/bin/bash

# 后端开发服务器启动脚本

echo "========================================="
echo "后端开发服务器启动"
echo "========================================="
echo "工作目录: $(pwd)"
echo "Maven版本: $(mvn --version | head -1)"
echo "========================================="
echo ""

echo "🚀 启动Spring Boot应用..."
echo "后端将运行在: http://localhost:8080"
echo "API端点: http://localhost:8080/api/*"
echo "WebSocket: ws://localhost:8080/ws/messages"
echo "健康检查: http://localhost:8080/actuator/health"
echo ""

mvn spring-boot:run
