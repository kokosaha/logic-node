# application.yml配置文档

**位置**: `backend/src/main/resources/application.yml`

**作用**: Spring Boot应用配置文件

---

## 完整配置示例

```yaml
server:
  port: 8080

spring:
  application:
    name: iot-simulator
  
  web:
    resources:
      static-locations: classpath:/static/
  
  jackson:
    time-zone: GMT+8
    date-format: yyyy-MM-DD HH:mm:ss

management:
  endpoints:
    web:
      exposure:
        include: health
  endpoint:
    health:
      show-details: always

simulator:
  mqtt:
    broker-url: ${MQTT_BROKER_URL:tcp://localhost:1883}
    default-qos: 1
    connection-timeout: 10
    keep-alive-interval: 60
  
  thread-pool:
    core-size: 10
    max-size: 50
    queue-capacity: 100
  
  config-file: ${CONFIG_FILE:classpath:config/simulator-config.json}
  
  subscriber:
    enabled: true
    client-id: simulator-subscriber
    default-topic: iot/devices/+/data
    qos: 1
    buffer-size: 1000
    auto-start: false

logging:
  level:
    root: INFO
    com.iot.simulator: DEBUG
    org.eclipse.paho: INFO
  file:
    name: logs/simulator.log
    max-size: 10MB
    max-history: 30
```

---

## 配置项说明

### server配置

#### server.port
- **说明**: 应用HTTP端口
- **默认值**: 8080
- **环境变量**: `SERVER_PORT`

---

### spring配置

#### spring.application.name
- **说明**: 应用名称
- **默认值**: iot-simulator

#### spring.jackson
- **说明**: Jackson JSON序列化配置
- **time-zone**: 时区
- **date-format**: 日期格式

---

### management配置（Actuator）

#### management.endpoints.web.exposure.include
- **说明**: 暴露的端点
- **默认值**: health
- **可选值**: health, info, metrics, prometheus

**健康检查端点**: `http://localhost:8080/actuator/health`

---

### simulator配置

#### simulator.mqtt
MQTT相关配置

- **broker-url**: MQTT Broker地址
  - 支持环境变量 `MQTT_BROKER_URL`
  - 默认值: `tcp://localhost:1883`

- **default-qos**: 默认QoS级别
  - 默认值: 1

- **connection-timeout**: 连接超时（秒）
  - 默认值: 10

- **keep-alive-interval**: 心跳间隔（秒）
  - 默认值: 60

#### simulator.thread-pool
线程池配置

- **core-size**: 核心线程数
  - 默认值: 10

- **max-size**: 最大线程数
  - 默认值: 50

- **queue-capacity**: 队列容量
  - 默认值: 100

#### simulator.config-file
配置文件路径

- **默认值**: `classpath:config/simulator-config.json`
- **支持环境变量**: `CONFIG_FILE`

#### simulator.subscriber
MQTT订阅层配置

- **enabled**: 是否启用订阅功能
  - 默认值: true

- **client-id**: 订阅客户端ID
  - 默认值: simulator-subscriber

- **default-topic**: 默认订阅主题
  - 默认值: `iot/devices/+/data`

- **qos**: 订阅QoS级别
  - 默认值: 1

- **buffer-size**: 消息缓冲区大小
  - 默认值: 1000

- **auto-start**: 是否自动启动订阅
  - 默认值: false

---

### logging配置

#### logging.level
日志级别配置

- **root**: 根日志级别 (INFO)
- **com.iot.simulator**: 应用日志级别 (DEBUG)
- **org.eclipse.paho**: Paho MQTT日志级别 (INFO)

#### logging.file
日志文件配置

- **name**: 日志文件路径
  - 默认值: `logs/simulator.log`

- **max-size**: 单个日志文件最大大小
  - 默认值: 10MB

- **max-history**: 保留的日志文件数量
  - 默认值: 30天

---

## 环境变量配置

### 支持的环境变量

| 环境变量 | 对应配置 | 说明 |
|---------|---------|------|
| `SERVER_PORT` | server.port | 服务端口 |
| `MQTT_BROKER_URL` | simulator.mqtt.broker-url | MQTT Broker地址 |
| `CONFIG_FILE` | simulator.config-file | 配置文件路径 |

### 使用示例

```bash
# 设置环境变量
export SERVER_PORT=9090
export MQTT_BROKER_URL=tcp://192.168.1.100:1883
export CONFIG_FILE=/opt/config/custom-config.json

# 启动应用
java -jar simulator.jar
```

或使用命令行参数：
```bash
java -jar simulator.jar \
  --server.port=9090 \
  --simulator.mqtt.broker-url=tcp://192.168.1.100:1883
```

---

## 多环境配置

### application-dev.yml (开发环境)
```yaml
server:
  port: 8080

simulator:
  mqtt:
    broker-url: tcp://localhost:1883

logging:
  level:
    com.iot.simulator: DEBUG
```

### application-prod.yml (生产环境)
```yaml
server:
  port: 80

simulator:
  mqtt:
    broker-url: tcp://prod-broker.example.com:1883

logging:
  level:
    com.iot.simulator: INFO
  file:
    name: /var/log/simulator/simulator.log
```

### 激活特定环境
```bash
# 方式1: 环境变量
export SPRING_PROFILES_ACTIVE=prod

# 方式2: 命令行参数
java -jar simulator.jar --spring.profiles.active=prod
```

---

## Docker环境配置

在Docker环境中，通过环境变量覆盖配置：

```yaml
version: '3'
services:
  simulator:
    image: iot-simulator:latest
    ports:
      - "8080:8080"
    environment:
      - MQTT_BROKER_URL=tcp://mqtt-broker:1883
      - SERVER_PORT=8080
```

---

## 相关文档

- [模拟器配置](simulator-config.md)
- [设备模板配置](device-template.md)
- [后端依赖](../02-backend/dependencies.md)
