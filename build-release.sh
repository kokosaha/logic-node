#!/bin/bash

# IoT Simulator 发布包构建脚本
# 创建完整的发布包，包含所有必要文件

set -e

echo "========================================="
echo "IoT Simulator 发布包构建"
echo "========================================="
echo ""

# 版本信息
VERSION="1.0.0"
RELEASE_DIR="iot-simulator-release-${VERSION}"
BUILD_DATE=$(date +"%Y-%m-%d")

echo "版本: $VERSION"
echo "构建日期: $BUILD_DATE"
echo ""

# 清理旧的发布目录
if [ -d "$RELEASE_DIR" ]; then
    echo "清理旧的发布目录..."
    rm -rf "$RELEASE_DIR"
fi

# 创建发布目录结构
echo "创建发布目录结构..."
mkdir -p "$RELEASE_DIR"
mkdir -p "$RELEASE_DIR/config"
mkdir -p "$RELEASE_DIR/docs"
mkdir -p "$RELEASE_DIR/logs"

# 构建jar包
echo ""
echo "========================================="
echo "步骤 1/5: 构建jar包"
echo "========================================="
cd backend
echo "执行: mvn clean package -DskipTests"
mvn clean package -DskipTests

# 检查jar文件
if [ ! -f "target/iot-simulator-${VERSION}.jar" ]; then
    echo "❌ 错误: jar文件构建失败"
    exit 1
fi
echo "✅ jar包构建成功"
cd ..

# 复制文件
echo ""
echo "========================================="
echo "步骤 2/5: 复制文件"
echo "========================================="

# 复制jar文件
echo "复制jar文件..."
cp "backend/target/iot-simulator-${VERSION}.jar" "$RELEASE_DIR/"
echo "✅ jar文件已复制"

# 复制启动脚本
echo "复制启动脚本..."
cp start.sh "$RELEASE_DIR/"
cp start.bat "$RELEASE_DIR/"
chmod +x "$RELEASE_DIR/start.sh"
echo "✅ 启动脚本已复制"

# 复制README
echo "复制README..."
cp README.txt "$RELEASE_DIR/"
echo "✅ README已复制"

# 复制配置示例
echo "复制配置示例..."
if [ -f "backend/src/main/resources/config/simulator-config.json" ]; then
    cp "backend/src/main/resources/config/simulator-config.json" "$RELEASE_DIR/config/simulator-config-example.json"
    echo "✅ 配置示例已复制"
fi

# 复制Docker相关文件
echo "复制Docker文件..."
cp Dockerfile "$RELEASE_DIR/"
cp docker-compose.yml "$RELEASE_DIR/"
echo "✅ Docker文件已复制"

# 复制文档
echo "复制文档..."
for doc in BUILD_GUIDE.md DEV_GUIDE.md DEPLOY_GUIDE.md PLATFORM_SIMULATOR_GUIDE.md DEBUG_GUIDE.md; do
    if [ -f "$doc" ]; then
        cp "$doc" "$RELEASE_DIR/docs/"
    fi
done
echo "✅ 文档已复制"

# 创建application.yml示例
echo ""
echo "========================================="
echo "步骤 3/5: 创建配置模板"
echo "========================================="
cat > "$RELEASE_DIR/config/application-example.yml" << 'EOF'
# IoT Simulator 配置文件示例
# 将此文件复制为 application.yml 并根据需要修改

server:
  port: 8080

spring:
  application:
    name: iot-simulator

# 模拟器配置
simulator:
  mqtt:
    broker-url: tcp://localhost:1883
    username:
    password:
    client-id-prefix: device_
    qos: 1
    clean-session: true
    connection-timeout: 30
    keep-alive-interval: 60
  
  thread-pool:
    core-size: 10
    max-size: 50
    queue-capacity: 100

# 日志配置
logging:
  level:
    root: INFO
    com.iot.simulator: DEBUG
  file:
    name: logs/iot-simulator.log
    max-size: 10MB
    max-history: 30
EOF
echo "✅ 配置模板已创建"

# 创建版本信息文件
echo ""
echo "========================================="
echo "步骤 4/5: 创建版本信息"
echo "========================================="
cat > "$RELEASE_DIR/VERSION.txt" << EOF
IoT Simulator
版本: $VERSION
构建日期: $BUILD_DATE
Java版本要求: 1.8+
Spring Boot版本: 2.7.18
EOF
echo "✅ 版本信息已创建"

# 打包
echo ""
echo "========================================="
echo "步骤 5/5: 打包发布文件"
echo "========================================="

# 创建tar.gz包
echo "创建 tar.gz 压缩包..."
tar -czf "${RELEASE_DIR}.tar.gz" "$RELEASE_DIR"
echo "✅ 已创建: ${RELEASE_DIR}.tar.gz"

# 创建zip包（Windows友好）
echo "创建 zip 压缩包..."
zip -r -q "${RELEASE_DIR}.zip" "$RELEASE_DIR"
echo "✅ 已创建: ${RELEASE_DIR}.zip"

# 显示文件大小
echo ""
echo "========================================="
echo "构建完成"
echo "========================================="
echo ""
echo "发布包:"
echo "  - ${RELEASE_DIR}.tar.gz ($(du -h "${RELEASE_DIR}.tar.gz" | cut -f1))"
echo "  - ${RELEASE_DIR}.zip ($(du -h "${RELEASE_DIR}.zip" | cut -f1))"
echo ""
echo "发布目录: $RELEASE_DIR/"
echo ""

# 显示目录结构
echo "目录结构:"
tree -L 2 "$RELEASE_DIR" 2>/dev/null || find "$RELEASE_DIR" -type f -o -type d | sort

echo ""
echo "========================================="
echo "✅ 发布包构建成功！"
echo "========================================="
echo ""
echo "下一步:"
echo "  1. 测试发布包: cd $RELEASE_DIR && ./start.sh"
echo "  2. 分发压缩包: ${RELEASE_DIR}.tar.gz 或 ${RELEASE_DIR}.zip"
echo "  3. 构建Docker镜像: cd $RELEASE_DIR && docker build -t iot-simulator:$VERSION ."
echo ""
