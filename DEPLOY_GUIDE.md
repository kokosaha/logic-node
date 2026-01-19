# IoT Simulator 部署指南

本指南介绍如何在生产环境中部署IoT MQTT客户端模拟器。

## 📋 目录

1. [环境要求](#环境要求)
2. [构建发布包](#构建发布包)
3. [部署方式](#部署方式)
4. [配置说明](#配置说明)
5. [监控和维护](#监控和维护)
6. [故障排查](#故障排查)

---

## 🔧 环境要求

### 必需环境

| 组件 | 版本要求 | 说明 |
|------|---------|------|
| Java | 1.8+ | 运行环境 |
| MQTT Broker | Mosquitto 2.0+ 或 EMQX | 消息中间件 |

### 推荐配置

**最低配置：**
- CPU: 1核
- 内存: 512MB
- 磁盘: 100MB

**推荐配置：**
- CPU: 2核+
- 内存: 1GB+
- 磁盘: 500MB

**网络端口：**
- 8080: Web服务（可配置）
- 1883: MQTT Broker

---

## 📦 构建发布包

### 方式1：使用构建脚本（推荐）

```bash
# 在项目根目录执行
./build-release.sh
```

**构建产物：**
- `iot-simulator-release-1.0.0/` - 发布目录
- `iot-simulator-release-1.0.0.tar.gz` - Linux/Mac压缩包
- `iot-simulator-release-1.0.0.zip` - Windows压缩包

### 方式2：手动构建

```bash
# 1. 构建jar包
cd backend
mvn clean package -DskipTests

# 2. 创建发布目录
mkdir iot-simulator-release
cd iot-simulator-release

# 3. 复制必要文件
cp ../backend/target/iot-simulator-1.0.0.jar .
cp ../start.sh .
cp ../start.bat .
cp ../README.txt .
cp -r ../config .

# 4. 打包
cd ..
tar -czf iot-simulator-release.tar.gz iot-simulator-release/
```

---

## 🚀 部署方式

### 方式1：直接运行（最简单）

适用于：测试环境、小规模部署

```bash
# 1. 解压发布包
tar -xzf iot-simulator-release-1.0.0.tar.gz
cd iot-simulator-release-1.0.0/

# 2. 运行
./start.sh

# 或Windows
start.bat
```

### 方式2：Docker部署（推荐）

适用于：容器化环境、云部署

#### 步骤1：构建镜像

```bash
# 在项目根目录
docker build -t iot-simulator:1.0.0 .
```

#### 步骤2：运行容器

```bash
# 单独运行
docker run -d \
  --name iot-simulator \
  -p 8080:8080 \
  -e MQTT_BROKER_URL=tcp://mqtt-broker:1883 \
  iot-simulator:1.0.0

# 使用docker-compose（推荐）
docker-compose up -d
```

#### 步骤3：验证

```bash
# 查看容器状态
docker ps

# 查看日志
docker logs -f iot-simulator

# 健康检查
curl http://localhost:8080/actuator/health
```

### 方式3：系统服务（生产环境）

适用于：长期运行的生产服务器

#### Linux Systemd

创建服务文件：`/etc/systemd/system/iot-simulator.service`

```ini
[Unit]
Description=IoT MQTT Client Simulator
After=network.target

[Service]
Type=simple
User=iot
WorkingDirectory=/opt/iot-simulator
ExecStart=/usr/bin/java -jar /opt/iot-simulator/iot-simulator-1.0.0.jar
Restart=on-failure
RestartSec=10
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
```

启动服务：

```bash
# 重新加载systemd
sudo systemctl daemon-reload

# 启动服务
sudo systemctl start iot-simulator

# 设置开机自启
sudo systemctl enable iot-simulator

# 查看状态
sudo systemctl status iot-simulator

# 查看日志
sudo journalctl -u iot-simulator -f
```

#### Windows服务

使用NSSM（Non-Sucking Service Manager）：

```batch
# 1. 下载NSSM
# https://nssm.cc/download

# 2. 安装服务
nssm install IoTSimulator "C:\Program Files\Java\jdk1.8.0_151\bin\java.exe"
nssm set IoTSimulator AppParameters "-jar C:\iot-simulator\iot-simulator-1.0.0.jar"
nssm set IoTSimulator AppDirectory "C:\iot-simulator"

# 3. 启动服务
nssm start IoTSimulator

# 4. 查看状态
nssm status IoTSimulator
```

---

## ⚙️ 配置说明

### 1. 环境变量配置（推荐）

```bash
# 服务器端口
export SERVER_PORT=8080

# MQTT配置
export MQTT_BROKER_URL=tcp://localhost:1883
export MQTT_USERNAME=admin
export MQTT_PASSWORD=password

# 线程池配置
export THREAD_POOL_CORE_SIZE=10
export THREAD_POOL_MAX_SIZE=50

# 启动
java -jar iot-simulator-1.0.0.jar
```

### 2. 配置文件方式

创建 `application.yml`：

```yaml
server:
  port: 8080

simulator:
  mqtt:
    broker-url: tcp://mqtt-server:1883
    username: admin
    password: ${MQTT_PASSWORD}  # 从环境变量读取
    qos: 1
  
  thread-pool:
    core-size: 10
    max-size: 50
    queue-capacity: 100

logging:
  level:
    root: INFO
    com.iot.simulator: DEBUG
  file:
    name: logs/iot-simulator.log
```

### 3. JVM参数调优

```bash
java \
  -Xmx1g \
  -Xms512m \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -XX:+HeapDumpOnOutOfMemoryError \
  -XX:HeapDumpPath=logs/heap-dump.hprof \
  -jar iot-simulator-1.0.0.jar
```

---

## 📊 监控和维护

### 1. 健康检查

```bash
# 检查应用健康状态
curl http://localhost:8080/actuator/health

# 预期返回
{
  "status": "UP",
  "components": {
    "diskSpace": {"status": "UP"},
    "ping": {"status": "UP"}
  }
}
```

### 2. 指标监控

访问：`http://localhost:8080/actuator/metrics`

关键指标：
- `jvm.memory.used` - 内存使用
- `jvm.threads.live` - 活动线程数
- `process.cpu.usage` - CPU使用率

### 3. 日志管理

**日志位置：**
- 控制台输出：标准输出
- 文件日志：`logs/iot-simulator.log`
- Docker日志：`docker logs iot-simulator`

**日志级别：**
```yaml
logging:
  level:
    root: INFO                    # 根日志级别
    com.iot.simulator: DEBUG      # 应用日志
    org.springframework: INFO     # Spring框架
```

### 4. 备份策略

**需要备份的内容：**
- 配置文件：`application.yml`, `simulator-config.json`
- 日志文件：`logs/`
- 数据文件（如果有）

**备份脚本：**
```bash
#!/bin/bash
BACKUP_DIR="/backup/iot-simulator"
DATE=$(date +%Y%m%d_%H%M%S)

# 创建备份
tar -czf "$BACKUP_DIR/backup_$DATE.tar.gz" \
  application.yml \
  config/ \
  logs/

# 保留最近7天的备份
find "$BACKUP_DIR" -name "backup_*.tar.gz" -mtime +7 -delete
```

---

## 🔍 故障排查

### 问题1：应用无法启动

**症状：**
```
Error: Unable to access jarfile iot-simulator-1.0.0.jar
```

**解决方案：**
1. 检查jar文件是否存在
2. 检查文件权限
3. 验证文件完整性

```bash
ls -lh iot-simulator-1.0.0.jar
md5sum iot-simulator-1.0.0.jar  # 或 shasum
```

### 问题2：端口被占用

**症状：**
```
Web server failed to start. Port 8080 was already in use.
```

**解决方案：**
```bash
# 查找占用进程
lsof -i:8080

# 停止进程或更换端口
java -jar iot-simulator-1.0.0.jar --server.port=9090
```

### 问题3：MQTT连接失败

**症状：**
```
MqttException: Connection refused
```

**解决方案：**
1. 检查MQTT Broker是否运行
   ```bash
   # Mosquitto
   systemctl status mosquitto
   
   # Docker
   docker ps | grep mosquitto
   ```

2. 测试连接
   ```bash
   mosquitto_pub -h localhost -t test -m "hello"
   ```

3. 检查防火墙
   ```bash
   sudo firewall-cmd --list-ports
   sudo firewall-cmd --add-port=1883/tcp --permanent
   ```

### 问题4：内存溢出

**症状：**
```
java.lang.OutOfMemoryError: Java heap space
```

**解决方案：**
1. 增加堆内存
   ```bash
   java -Xmx2g -jar iot-simulator-1.0.0.jar
   ```

2. 分析堆转储
   ```bash
   jmap -dump:live,format=b,file=heap.bin <pid>
   ```

3. 优化配置，减少设备数量或发送频率

### 问题5：前端页面无法访问

**症状：**
```
404 Not Found
```

**解决方案：**
1. 确认jar包完整构建
   ```bash
   # 检查jar包中是否包含static目录
   jar tf iot-simulator-1.0.0.jar | grep static
   ```

2. 检查浏览器URL
   - 正确：`http://localhost:8080/`
   - 错误：`http://localhost:8080/index.html`

3. 清除浏览器缓存

---

## 🔒 安全建议

### 1. 网络安全

```yaml
# 限制访问IP
server:
  address: 192.168.1.100  # 只绑定内网IP
  
# 使用反向代理
# Nginx配置示例
location / {
    proxy_pass http://localhost:8080;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
}
```

### 2. MQTT认证

```yaml
simulator:
  mqtt:
    username: ${MQTT_USER}
    password: ${MQTT_PASS}
```

从环境变量或密钥管理系统读取敏感信息。

### 3. 日志脱敏

避免在日志中记录敏感信息：
- MQTT密码
- 设备密钥
- 用户凭证

---

## 📈 性能优化

### 1. JVM调优

```bash
java \
  -server \
  -Xmx2g -Xms2g \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -XX:ParallelGCThreads=4 \
  -XX:ConcGCThreads=2 \
  -XX:InitiatingHeapOccupancyPercent=45 \
  -jar iot-simulator-1.0.0.jar
```

### 2. 线程池配置

```yaml
simulator:
  thread-pool:
    core-size: 20      # 根据CPU核心数调整
    max-size: 100      # 最大线程数
    queue-capacity: 1000  # 队列容量
```

### 3. 设备数量建议

| 配置 | 推荐设备数 | 发送间隔 |
|------|-----------|---------|
| 1核512MB | 10-50 | 5秒+ |
| 2核1GB | 50-200 | 3秒+ |
| 4核2GB | 200-500 | 1秒+ |
| 8核4GB | 500-1000+ | 1秒+ |

---

## 🔄 版本升级

### 升级步骤

```bash
# 1. 备份当前版本
cp iot-simulator-1.0.0.jar iot-simulator-1.0.0.jar.bak
cp application.yml application.yml.bak

# 2. 停止服务
systemctl stop iot-simulator
# 或
docker-compose down

# 3. 替换jar文件
mv iot-simulator-1.1.0.jar iot-simulator-1.0.0.jar

# 4. 启动服务
systemctl start iot-simulator
# 或
docker-compose up -d

# 5. 验证
curl http://localhost:8080/actuator/health
```

### 回滚

```bash
# 恢复旧版本
mv iot-simulator-1.0.0.jar.bak iot-simulator-1.0.0.jar
systemctl restart iot-simulator
```

---

## 📝 检查清单

### 部署前检查

- [ ] Java环境已安装并配置
- [ ] MQTT Broker正常运行
- [ ] 端口8080可用
- [ ] 网络连通性正常
- [ ] 防火墙规则配置
- [ ] 配置文件已准备

### 部署后验证

- [ ] 应用正常启动
- [ ] Web界面可访问
- [ ] MQTT连接成功
- [ ] 设备可以发送消息
- [ ] 订阅客户端可以接收消息
- [ ] 日志正常输出
- [ ] 健康检查通过

---

## 📞 获取帮助

- 查看日志：`logs/iot-simulator.log`
- 健康检查：`http://localhost:8080/actuator/health`
- 查看指标：`http://localhost:8080/actuator/metrics`
- 参考文档：
  - BUILD_GUIDE.md
  - DEV_GUIDE.md
  - PLATFORM_SIMULATOR_GUIDE.md

---

**部署成功后，访问 `http://localhost:8080` 即可使用Web界面！**
