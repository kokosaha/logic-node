#!/bin/bash

# IoT Simulator 启动脚本（生产环境）
# 适用于 Linux/Mac

echo "========================================="
echo "IoT MQTT客户端模拟器"
echo "========================================="
echo ""

# 检查Java环境
if ! command -v java &> /dev/null; then
    echo "❌ 错误: 未找到Java环境"
    echo ""
    echo "请安装Java 8或更高版本："
    echo "  - 下载地址: https://www.oracle.com/java/technologies/downloads/"
    echo "  - 或使用: brew install openjdk@8"
    echo ""
    exit 1
fi

# 显示Java版本
JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2)
echo "✅ Java版本: $JAVA_VERSION"
echo ""

# 查找jar文件
JAR_FILE=""
if [ -f "iot-simulator-1.0.0.jar" ]; then
    JAR_FILE="iot-simulator-1.0.0.jar"
elif [ -f "backend/target/iot-simulator-1.0.0.jar" ]; then
    JAR_FILE="backend/target/iot-simulator-1.0.0.jar"
else
    echo "❌ 错误: 未找到jar文件"
    echo ""
    echo "请确保以下文件存在："
    echo "  - iot-simulator-1.0.0.jar"
    echo "  或"
    echo "  - backend/target/iot-simulator-1.0.0.jar"
    echo ""
    echo "如需构建，请执行: cd backend && mvn clean package"
    exit 1
fi

echo "📦 使用jar文件: $JAR_FILE"
echo ""

# 检查端口
PORT=${SERVER_PORT:-8080}
if lsof -Pi :$PORT -sTCP:LISTEN -t >/dev/null 2>&1 ; then
    echo "⚠️  警告: 端口 $PORT 已被占用"
    echo ""
    echo "您可以："
    echo "  1. 停止占用端口的程序"
    echo "  2. 使用其他端口: SERVER_PORT=9090 ./start.sh"
    echo ""
    read -p "是否继续？(y/n) " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        exit 1
    fi
fi

# MQTT配置提示
MQTT_BROKER=${MQTT_BROKER_URL:-tcp://localhost:1883}
echo "📡 MQTT Broker: $MQTT_BROKER"
echo ""
echo "如需修改MQTT配置，请使用环境变量："
echo "  MQTT_BROKER_URL=tcp://your-broker:1883 ./start.sh"
echo ""

# 启动应用
echo "========================================="
echo "🚀 启动应用..."
echo "========================================="
echo ""
echo "访问地址:"
echo "  本地: http://localhost:$PORT"
echo "  网络: http://$(hostname -I | awk '{print $1}'):$PORT"
echo ""
echo "按 Ctrl+C 停止应用"
echo "========================================="
echo ""

# JVM参数（可根据需要调整）
JVM_OPTS="-Xmx512m -Xms256m"

# 启动
java $JVM_OPTS -jar $JAR_FILE \
  --server.port=$PORT \
  --simulator.mqtt.broker-url=$MQTT_BROKER
