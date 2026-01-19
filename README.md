# IoT客户端模拟器

一个功能强大的IoT设备客户端模拟器，支持MQTT协议，可模拟大量设备并发连接和数据发送，适用于IoT系统的压力测试、功能验证和演示。

## 功能特性

### 核心功能
- ✅ **MQTT协议支持**：基于Eclipse Paho实现，支持MQTT 3.1.1
- ✅ **多设备并发**：使用线程池管理，支持同时运行数百个模拟设备
- ✅ **灵活数据生成**：模板数据生成器，支持多种变量替换
- ✅ **可配置发送策略**：支持固定间隔发送
- ✅ **Web管理界面**：基于Vue 3的现代化管理界面
- ✅ **实时监控**：实时查看设备状态、发送计数、错误统计
- ✅ **RESTful API**：完整的REST API支持，方便集成

### 技术栈

**后端**
- Spring Boot 3.2.1
- Java 17
- Eclipse Paho MQTT Client 1.2.5
- Maven

**前端**
- Vue 3
- Vite
- Element Plus
- Axios
- Vue Router
- Pinia

## 快速开始

### 环境要求

- JDK 17+
- Node.js 18+
- Maven 3.6+
- MQTT Broker (如 Eclipse Mosquitto)

### 安装MQTT Broker

#### 使用Docker安装Mosquitto

```bash
docker run -d --name mosquitto -p 1883:1883 eclipse-mosquitto
```

#### 使用Homebrew安装（macOS）

```bash
brew install mosquitto
brew services start mosquitto
```

### 后端启动

1. **进入后端目录**
```bash
cd backend
```

2. **编译项目**
```bash
mvn clean package
```

3. **启动应用**
```bash
mvn spring-boot:run
```

或直接运行jar包：
```bash
java -jar target/iot-simulator-1.0.0.jar
```

后端服务默认运行在 `http://localhost:8080`

### 前端启动

1. **进入前端目录**
```bash
cd frontend
```

2. **安装依赖**
```bash
npm install
```

3. **启动开发服务器**
```bash
npm run dev
```

前端应用默认运行在 `http://localhost:3000`

### 访问应用

打开浏览器访问：`http://localhost:3000`

## 使用指南

### 1. 配置设备

在**配置管理**页面，您可以配置：

- **基本配置**
  - 设备数量：要模拟的设备总数
  - 设备ID模式：设备ID生成规则（如 `device_{index}`）

- **MQTT配置**
  - Broker地址：MQTT服务器地址（如 `tcp://localhost:1883`）
  - 用户名/密码：如需认证
  - 主题：消息发布主题（支持 `{deviceId}` 变量）
  - QoS等级：0, 1 或 2
  - 清除会话：是否在重连时清除会话

- **数据生成配置**
  - 数据模板：JSON格式的数据模板，支持以下变量：
    - `${deviceId}`: 设备ID
    - `${timestamp}`: 当前时间戳（毫秒）
    - `${datetime}`: 当前日期时间
    - `${random}`: 0-100的随机数
    - `${random:min:max}`: 指定范围的随机数
    - `${uuid}`: UUID

- **发送策略配置**
  - 发送间隔：设备发送数据的时间间隔（毫秒）

### 2. 应用配置

点击**应用配置**按钮，系统将：
1. 清除现有设备
2. 根据配置创建新设备
3. 设备进入就绪状态

### 3. 启动设备

在**仪表盘**或**设备监控**页面：
- 点击**启动所有设备**：启动所有模拟设备
- 点击单个设备的**启动**按钮：启动指定设备

### 4. 监控运行

- **仪表盘**：查看总体统计信息
  - 总设备数
  - 运行中/已停止/错误设备数
  - 总发送次数和错误次数
  - 成功率

- **设备监控**：查看详细设备信息
  - 每个设备的实时状态
  - 发送计数和错误计数
  - 最后发送时间
  - 支持按设备ID搜索和状态筛选
  - 支持自动刷新（每3秒）

### 5. 停止设备

- 点击**停止所有设备**：停止所有运行中的设备
- 点击单个设备的**停止**按钮：停止指定设备

## 配置文件

### 后端配置 (application.yml)

```yaml
server:
  port: 8080

simulator:
  mqtt:
    broker-url: tcp://localhost:1883
    username: 
    password: 
    client-id-prefix: device_
    qos: 1
  
  thread-pool:
    core-size: 10
    max-size: 50
    queue-capacity: 100
  
  config:
    file-path: classpath:config/simulator-config.json
```

### 设备配置 (simulator-config.json)

```json
{
  "deviceCount": 5,
  "deviceConfigMode": "batch",
  "protocol": "mqtt",
  "deviceIdPattern": "device_{index}",
  "mqtt": {
    "brokerUrl": "tcp://localhost:1883",
    "clientIdPrefix": "device_",
    "qos": 1,
    "topic": "iot/devices/{deviceId}/data"
  },
  "dataGeneration": {
    "type": "template",
    "template": {
      "deviceId": "${deviceId}",
      "timestamp": "${timestamp}",
      "temperature": "${random:15:35}",
      "humidity": "${random:30:80}",
      "status": "online"
    }
  },
  "sendStrategy": {
    "type": "fixed_interval",
    "interval": 5000
  }
}
```

## REST API文档

### 配置管理

#### 加载文件配置
```
POST /api/config/load
```

#### 加载自定义配置
```
POST /api/config/custom
Content-Type: application/json

{
  "deviceCount": 10,
  "mqtt": {...},
  ...
}
```

### 设备管理

#### 获取所有设备
```
GET /api/devices
```

#### 获取单个设备
```
GET /api/devices/{deviceId}
```

#### 启动所有设备
```
POST /api/devices/start
```

#### 停止所有设备
```
POST /api/devices/stop
```

#### 启动单个设备
```
POST /api/devices/{deviceId}/start
```

#### 停止单个设备
```
POST /api/devices/{deviceId}/stop
```

#### 清除所有设备
```
POST /api/devices/clear
```

### 状态查询

#### 获取统计信息
```
GET /api/status
```

响应示例：
```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "totalDevices": 5,
    "runningDevices": 3,
    "stoppedDevices": 2,
    "errorDevices": 0,
    "idleDevices": 0,
    "totalSendCount": 1250,
    "totalErrorCount": 0
  },
  "timestamp": 1705823456789
}
```

#### 健康检查
```
GET /api/health
```

## 项目结构

```
iot-client-simulator/
├── backend/                           # 后端Spring Boot项目
│   ├── src/main/java/com/iot/simulator/
│   │   ├── protocol/                  # 协议层
│   │   │   ├── Protocol.java          # 协议接口
│   │   │   └── MqttProtocol.java      # MQTT实现
│   │   ├── device/                    # 设备层
│   │   │   ├── Device.java            # 设备类
│   │   │   ├── DeviceConfig.java      # 设备配置
│   │   │   └── DeviceManager.java     # 设备管理器
│   │   ├── data/                      # 数据生成
│   │   │   ├── DataGenerator.java     # 数据生成器接口
│   │   │   └── TemplateDataGenerator.java  # 模板生成器
│   │   ├── strategy/                  # 发送策略
│   │   │   ├── SendStrategy.java      # 策略接口
│   │   │   └── FixedIntervalStrategy.java  # 固定间隔策略
│   │   ├── config/                    # 配置管理
│   │   │   ├── ConfigLoader.java      # 配置加载器
│   │   │   └── SimulatorConfig.java   # 配置类
│   │   ├── service/                   # 业务服务
│   │   │   └── SimulatorService.java  # 模拟器服务
│   │   ├── api/                       # API层
│   │   │   ├── controller/            # 控制器
│   │   │   └── dto/                   # 数据传输对象
│   │   └── SimulatorApplication.java  # 主类
│   ├── src/main/resources/
│   │   ├── application.yml            # 应用配置
│   │   └── config/
│   │       └── simulator-config.json  # 模拟器配置
│   └── pom.xml
│
└── frontend/                          # 前端Vue项目
    ├── src/
    │   ├── views/                     # 页面组件
    │   │   ├── Layout.vue             # 布局
    │   │   ├── Dashboard.vue          # 仪表盘
    │   │   ├── ConfigPage.vue         # 配置页面
    │   │   └── MonitorPage.vue        # 监控页面
    │   ├── router/                    # 路由配置
    │   ├── services/                  # API服务
    │   │   └── api.js                 # API封装
    │   ├── App.vue
    │   └── main.js
    ├── package.json
    └── vite.config.js
```

## 常见问题

### 1. 连接MQTT Broker失败

**问题**：设备无法连接到MQTT Broker

**解决方案**：
- 检查Broker是否正常运行
- 确认Broker地址和端口正确
- 检查防火墙设置
- 验证用户名密码（如果需要认证）

### 2. 前端无法访问后端API

**问题**：前端页面显示"后端未连接"

**解决方案**：
- 确认后端服务已启动
- 检查后端运行在端口8080
- 查看浏览器控制台是否有CORS错误
- 检查防火墙和代理设置

### 3. 设备启动后立即进入错误状态

**问题**：设备启动后状态显示为ERROR

**解决方案**：
- 查看后端日志查找具体错误信息
- 确认MQTT配置正确
- 检查数据模板JSON格式是否正确
- 确认发送间隔设置合理（不要太小）

## 扩展开发

### 添加新的协议

1. 实现 `Protocol` 接口
2. 在 `SimulatorService` 中添加协议创建逻辑
3. 更新配置文件支持新协议

### 添加新的数据生成器

1. 实现 `DataGenerator` 接口
2. 在配置加载器中添加新类型支持
3. 更新前端配置页面

### 添加新的发送策略

1. 实现 `SendStrategy` 接口
2. 在设备创建时添加策略选择逻辑
3. 更新配置文件和前端页面

## 贡献指南

欢迎提交Issue和Pull Request！

## 许可证

MIT License

## 联系方式

如有问题或建议，请通过以下方式联系：
- 提交Issue
- 发送邮件

---

**祝您使用愉快！**
