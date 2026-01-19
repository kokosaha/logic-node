---
name: MQTT客户端模拟器
overview: 开发一个基于Java的MQTT客户端模拟器，支持MQTT和Socket TCP协议，具备可插拔的包格式处理、多设备模拟、并发控制和灵活的数据生成能力。包含Vue前端界面用于配置管理，预留MCP接口适配层和Chat交互层以便未来扩展。
todos: []
---

# MQTT客户端模拟器开发计划

## 项目架构

### 系统架构图

```mermaid
graph TB
    subgraph frontend[Vue前端应用]
        ConfigPage[配置页面]
        ChatPage[Chat页面<br/>预留MCP交互]
        MonitorPage[监控页面]
        APIService[API服务层]
        WebSocketClient[WebSocket客户端]
        MCPServiceClient[MCP服务客户端<br/>预留]
    end
    
    subgraph backend[Spring Boot后端]
        RESTController[REST控制器]
        WSHandler[WebSocket处理器]
        MCPService[MCP服务接口<br/>预留]
        MCPAdapter[MCP适配器接口<br/>预留]
        SimulatorCore[模拟器核心]
    end
    
    subgraph simulator[模拟器核心模块]
        DeviceManager[设备管理器]
        ProtocolLayer[协议层]
        DataGenerator[数据生成器]
        SendStrategy[发送策略]
        PluginSystem[插件系统]
    end
    
    subgraph devices[模拟设备]
        Device1[设备1]
        Device2[设备2]
        DeviceN[设备N...]
    end
    
    subgraph external[外部系统]
        MQTTBroker[MQTT Broker]
        TCPServer[TCP服务器]
    end
    
    ConfigPage --> APIService
    ChatPage --> MCPServiceClient
    MonitorPage --> WebSocketClient
    APIService --> RESTController
    WebSocketClient --> WSHandler
    MCPServiceClient -.预留.-> MCPService
    
    RESTController --> SimulatorCore
    WSHandler --> SimulatorCore
    MCPService -.预留.-> MCPAdapter
    MCPAdapter -.预留.-> SimulatorCore
    
    SimulatorCore --> DeviceManager
    DeviceManager --> ProtocolLayer
    DeviceManager --> DataGenerator
    DeviceManager --> SendStrategy
    ProtocolLayer --> PluginSystem
    
    DeviceManager --> Device1
    DeviceManager --> Device2
    DeviceManager --> DeviceN
    
    Device1 --> MQTTBroker
    Device2 --> TCPServer
    DeviceN --> MQTTBroker
    
    style MCPService fill:#ffcccc,stroke:#ff0000,stroke-dasharray: 5 5
    style MCPAdapter fill:#ffcccc,stroke:#ff0000,stroke-dasharray: 5 5
    style MCPServiceClient fill:#ffcccc,stroke:#ff0000,stroke-dasharray: 5 5
    style ChatPage fill:#ffffcc,stroke:#ffaa00,stroke-dasharray: 5 5
```

### 核心组件设计

```mermaid
graph TB
    subgraph frontend[前端层 Vue Frontend]
        ConfigPage[配置页面<br/>Config Page]
        ChatPage[Chat页面<br/>预留MCP交互]
        MonitorPage[设备监控<br/>Device Monitor]
        APIService[API服务层<br/>API Service]
    end
    
    subgraph apiLayer[接口层 API Layer]
        RESTController[REST控制器<br/>REST Controller]
        WSHandler[WebSocket处理器<br/>WebSocket Handler]
        MCPServiceAPI[MCP服务接口<br/>预留]
    end
    
    subgraph backend[后端核心层 Spring Boot Backend]
        SimulatorCore[模拟器核心<br/>Simulator Core]
        ConfigLoader[配置加载器<br/>Config Loader]
        DeviceManager[设备管理器<br/>Device Manager]
    end
    
    subgraph device[设备层 Device Layer]
        Device[模拟设备<br/>Device Instance]
        Protocol[协议接口<br/>Protocol]
        DataGen[数据生成器<br/>Data Generator]
        SendStrategy[发送策略<br/>Send Strategy]
    end
    
    subgraph protocol[协议实现层 Protocol Implementation]
        MqttProtocol[MQTT协议<br/>MQTT Protocol]
        SocketTcpProtocol[Socket TCP协议<br/>Socket TCP Protocol]
    end
    
    subgraph plugin[插件层 Plugin System]
        PacketFormatter[包格式化接口<br/>Packet Formatter]
        Formatter1[格式化插件1<br/>Formatter Plugin 1]
        Formatter2[格式化插件2<br/>Formatter Plugin 2]
        FormatterN[格式化插件N<br/>Formatter Plugin N]
    end
    
    subgraph external[外部系统 External Systems]
        MQTTBroker[MQTT Broker]
        TCPServer[TCP Server]
    end
    
    ConfigPage --> APIService
    ChatPage --> APIService
    MonitorPage --> APIService
    
    APIService --> RESTController
    APIService --> WSHandler
    APIService -.预留.-> MCPServiceAPI
    
    RESTController --> SimulatorCore
    WSHandler --> SimulatorCore
    MCPServiceAPI -.预留.-> SimulatorCore
    
    SimulatorCore --> ConfigLoader
    SimulatorCore --> DeviceManager
    
    DeviceManager -->|管理多个| Device
    Device --> Protocol
    Device --> DataGen
    Device --> SendStrategy
    
    Protocol --> MqttProtocol
    Protocol --> SocketTcpProtocol
    
    SocketTcpProtocol --> PacketFormatter
    PacketFormatter --> Formatter1
    PacketFormatter --> Formatter2
    PacketFormatter --> FormatterN
    
    MqttProtocol --> MQTTBroker
    SocketTcpProtocol --> TCPServer
```

#### 组件职责说明

**前端层**
- **配置页面**: 提供设备配置、协议参数、发送策略等配置管理界面
- **Chat页面**: 预留MCP自然语言交互接口
- **设备监控**: 实时显示设备状态、消息发送情况、连接状态等
- **API服务层**: 封装后端API调用和WebSocket连接

**接口层**
- **REST控制器**: 提供设备管理、配置管理等RESTful API
- **WebSocket处理器**: 实时推送设备状态和消息
- **MCP服务接口**: 预留MCP协议适配接口

**后端核心层**
- **模拟器核心**: 协调设备管理、配置加载等核心功能
- **配置加载器**: 加载和解析配置文件（JSON格式）
- **设备管理器**: 使用线程池管理多个设备实例，控制并发

**设备层**
- **模拟设备**: 设备实例，包含设备ID、协议、数据生成和发送逻辑
- **协议接口**: 定义connect、disconnect、send、receive等标准方法
- **数据生成器**: 支持模板、JSON Schema、配置文件三种数据生成方式
- **发送策略**: 支持固定间隔、随机间隔、Cron定时三种策略

**协议实现层**
- **MQTT协议**: 基于Eclipse Paho实现，支持MQTT 3.1.1/5.0
- **Socket TCP协议**: 基于Java NIO/Netty实现，支持可插拔包格式

**插件层**
- **包格式化接口**: 定义format、parse、getPacketLength等方法
- **格式化插件**: 通过SPI机制动态加载的包格式处理插件

## 实现计划

### 1. 项目结构

```
iot-client-simulator/
├── backend/                                  # 后端Java项目
│   ├── src/main/java/com/iot/simulator/
│   │   ├── protocol/
│   │   │   ├── Protocol.java                    # 协议接口
│   │   │   ├── MqttProtocol.java                # MQTT协议实现
│   │   │   ├── SocketTcpProtocol.java           # Socket TCP协议实现
│   │   │   └── packet/
│   │   │       ├── PacketFormatter.java         # 包格式处理接口
│   │   │       ├── DefaultPacketFormatter.java  # 默认包格式实现
│   │   │       └── formatter/                   # 插件目录
│   │   ├── device/
│   │   │   ├── Device.java                      # 设备类
│   │   │   ├── DeviceManager.java               # 设备管理器
│   │   │   └── DeviceConfig.java                # 设备配置类
│   │   ├── data/
│   │   │   ├── DataGenerator.java               # 数据生成器接口
│   │   │   ├── TemplateDataGenerator.java       # 模板数据生成器
│   │   │   ├── JsonSchemaDataGenerator.java     # JSON Schema数据生成器
│   │   │   └── ConfigDataGenerator.java         # 配置文件数据生成器
│   │   ├── strategy/
│   │   │   ├── SendStrategy.java                 # 发送策略接口
│   │   │   ├── FixedIntervalStrategy.java       # 固定间隔策略
│   │   │   ├── RandomIntervalStrategy.java      # 随机间隔策略
│   │   │   └── ScheduledStrategy.java           # 定时任务策略
│   │   ├── plugin/
│   │   │   ├── PluginLoader.java                # 插件加载器
│   │   │   └── PluginManager.java               # 插件管理器
│   │   ├── config/
│   │   │   ├── ConfigLoader.java                # 配置加载器
│   │   │   └── SimulatorConfig.java             # 模拟器配置
│   │   ├── api/                                 # API层
│   │   │   ├── controller/
│   │   │   │   ├── SimulatorController.java     # REST API控制器
│   │   │   │   ├── DeviceController.java        # 设备管理API
│   │   │   │   └── ConfigController.java        # 配置管理API
│   │   │   ├── websocket/
│   │   │   │   ├── SimulatorWebSocketHandler.java # WebSocket处理器
│   │   │   │   └── WebSocketConfig.java         # WebSocket配置
│   │   │   └── dto/                             # 数据传输对象
│   │   │       ├── DeviceDTO.java
│   │   │       ├── ConfigDTO.java
│   │   │       └── ResponseDTO.java
│   │   ├── mcp/                                 # MCP接口适配层（预留）
│   │   │   ├── MCPService.java                  # MCP服务接口
│   │   │   ├── MCPAdapter.java                  # MCP适配器接口
│   │   │   ├── impl/
│   │   │   │   ├── PlaceholderMCPService.java   # 占位实现
│   │   │   │   └── PlaceholderMCPAdapter.java   # 占位实现
│   │   │   └── model/                           # MCP数据模型
│   │   │       ├── MCPRequest.java
│   │   │       └── MCPResponse.java
│   │   └── SimulatorApplication.java           # Spring Boot主类
│   ├── src/main/resources/
│   │   ├── application.yml                      # Spring Boot配置
│   │   ├── config/
│   │   │   ├── simulator-config.json            # 模拟器主配置
│   │   │   └── device-template.json             # 设备模板配置
│   │   └── plugins/                              # 插件目录
│   └── pom.xml                                   # Maven依赖配置
│
├── frontend/                                    # 前端Vue项目
│   ├── src/
│   │   ├── components/
│   │   │   ├── ConfigForm.vue                   # 配置表单组件
│   │   │   ├── DeviceList.vue                   # 设备列表组件
│   │   │   ├── DeviceMonitor.vue                # 设备监控组件
│   │   │   ├── ChatInterface.vue                # Chat交互组件（预留）
│   │   │   └── common/                          # 通用组件
│   │   ├── views/
│   │   │   ├── ConfigPage.vue                   # 配置页面
│   │   │   ├── ChatPage.vue                     # Chat页面（预留）
│   │   │   ├── MonitorPage.vue                  # 监控页面
│   │   │   └── Dashboard.vue                    # 仪表盘
│   │   ├── services/
│   │   │   ├── api.js                            # API调用服务
│   │   │   ├── websocket.js                     # WebSocket服务
│   │   │   └── mcpService.js                    # MCP服务调用（预留）
│   │   ├── router/
│   │   │   └── index.js                         # 路由配置
│   │   ├── store/                               # Vuex状态管理
│   │   │   ├── modules/
│   │   │   │   ├── device.js
│   │   │   │   ├── config.js
│   │   │   │   └── chat.js                      # Chat状态（预留）
│   │   │   └── index.js
│   │   ├── App.vue
│   │   └── main.js
│   ├── package.json
│   └── vite.config.js                           # Vite配置
│
└── README.md
```

### 2. 核心接口设计

#### Protocol接口 (`protocol/Protocol.java`)

- `connect()`: 建立连接
- `disconnect()`: 断开连接
- `send(byte[] data)`: 发送数据
- `receive()`: 接收数据
- `isConnected()`: 检查连接状态

#### PacketFormatter接口 (`protocol/packet/PacketFormatter.java`)

- `format(byte[] data)`: 将数据格式化为包
- `parse(byte[] packet)`: 解析包为数据
- `getPacketLength(byte[] data)`: 获取包长度

#### DataGenerator接口 (`data/DataGenerator.java`)

- `generate(Device device)`: 生成设备数据
- `getDataFormat()`: 获取数据格式类型

#### SendStrategy接口 (`strategy/SendStrategy.java`)

- `shouldSend(long lastSendTime)`: 判断是否应该发送
- `getNextSendDelay()`: 获取下次发送延迟

### 3. 关键实现细节

#### MQTT协议实现

- 使用Eclipse Paho MQTT客户端库
- 支持MQTT 3.1.1和5.0版本
- 支持QoS级别配置
- 支持主题订阅和发布

#### Socket TCP协议实现

- 使用Java NIO或Netty框架
- 通过PacketFormatter插件处理包格式
- 支持自定义包头、包尾、长度字段等

#### 插件系统

- 使用Java SPI (Service Provider Interface) 或反射机制
- 插件实现PacketFormatter接口
- 通过配置文件指定使用的插件
- 支持运行时动态加载插件

#### 设备管理

- DeviceManager使用线程池管理多个设备
- 每个设备运行在独立线程中
- 支持设备配置的批量生成和列表配置两种方式
- 设备配置包括：设备ID、协议类型、连接参数、数据格式、发送策略等

#### 数据生成

- TemplateDataGenerator: 支持变量替换（${deviceId}, ${timestamp}, ${random}等）
- JsonSchemaDataGenerator: 基于JSON Schema生成符合规范的数据
- ConfigDataGenerator: 从配置文件读取固定或随机数据

#### 发送策略

- FixedIntervalStrategy: 固定时间间隔发送
- RandomIntervalStrategy: 随机时间间隔发送（可配置范围）
- ScheduledStrategy: 基于Cron表达式的定时发送

### 4. 配置文件设计

#### simulator-config.json

```json
{
  "deviceCount": 10,
  "deviceConfigMode": "batch|list",
  "protocol": "mqtt|socket_tcp",
  "concurrency": {
    "threadPoolSize": 20
  },
  "mqtt": {
    "brokerUrl": "tcp://localhost:1883",
    "clientIdPrefix": "device_",
    "qos": 1
  },
  "socketTcp": {
    "host": "localhost",
    "port": 8080,
    "packetFormatter": "default|custom"
  }
}
```

#### device-template.json (批量模式)

```json
{
  "deviceIdPattern": "device_{index}",
  "dataFormat": "template|json_schema|config",
  "sendStrategy": {
    "type": "fixed_interval|random_interval|scheduled",
    "interval": 5000,
    "randomRange": [1000, 10000],
    "cron": "0/5 * * * * ?"
  }
}
```

### 5. 依赖库

#### 后端依赖

- Spring Boot: `org.springframework.boot:spring-boot-starter-web`
- WebSocket: `org.springframework.boot:spring-boot-starter-websocket`
- MQTT: `org.eclipse.paho:org.eclipse.paho.client.mqttv3` 或 `org.eclipse.paho:org.eclipse.paho.client.mqttv5`
- JSON处理: `com.fasterxml.jackson.core:jackson-databind`
- JSON Schema: `com.github.erosb:everit-json-schema` 或 `com.networknt:json-schema-validator`
- 日志: `org.slf4j:slf4j-api` + `ch.qos.logback:logback-classic`
- 可选: `io.netty:netty-all` (如果使用Netty实现Socket TCP)
- CORS支持: Spring Boot内置

#### 前端依赖

- Vue 3: `vue@^3.x`
- Vue Router: `vue-router@^4.x`
- Vuex/Pinia: `pinia@^2.x` (状态管理)
- Axios: `axios` (HTTP请求)
- Element Plus 或 Ant Design Vue (UI组件库)
- WebSocket客户端: 原生或 `socket.io-client`

### 6. 实现步骤

#### 后端实现

1. **项目初始化**: 创建Spring Boot Maven项目结构，配置依赖
2. **核心接口**: 实现Protocol、PacketFormatter、DataGenerator、SendStrategy接口
3. **MQTT协议**: 实现MqttProtocol
4. **Socket TCP协议**: 实现SocketTcpProtocol和默认PacketFormatter
5. **插件系统**: 实现PluginLoader和PluginManager
6. **数据生成器**: 实现三种数据生成器
7. **发送策略**: 实现三种发送策略
8. **设备管理**: 实现Device、DeviceManager和配置加载
9. **REST API**: 实现REST Controller，提供配置、设备管理、状态查询等接口
10. **WebSocket**: 实现WebSocket Handler，推送设备状态、消息等实时数据
11. **MCP适配层**: 定义MCPService和MCPAdapter接口，实现占位类（预留扩展）
12. **Spring Boot集成**: 将模拟器核心集成到Spring Boot应用

#### 前端实现

13. **项目初始化**: 创建Vue 3项目，配置Vite和依赖
14. **路由和布局**: 配置Vue Router，创建页面布局
15. **配置页面**: 实现ConfigPage和ConfigForm组件，支持配置编辑和保存
16. **设备监控**: 实现DeviceMonitor组件，通过WebSocket实时显示设备状态
17. **API服务**: 实现api.js和websocket.js，封装后端API调用
18. **状态管理**: 使用Pinia管理设备、配置等状态
19. **Chat组件预留**: 创建ChatInterface组件和ChatPage页面框架（预留MCP调用接口）
20. **MCP服务预留**: 创建mcpService.js，定义MCP调用接口（当前为空实现）

#### 集成和测试

21. **前后端联调**: 测试配置管理、设备启动、监控等功能
22. **文档编写**: 编写API文档、配置说明和README

### 7. API设计

#### REST API端点

- `GET /api/config` - 获取当前配置
- `POST /api/config` - 更新配置
- `GET /api/devices` - 获取所有设备列表
- `GET /api/devices/{id}` - 获取单个设备详情
- `POST /api/devices/start` - 启动模拟器
- `POST /api/devices/stop` - 停止模拟器
- `POST /api/devices/{id}/start` - 启动单个设备
- `POST /api/devices/{id}/stop` - 停止单个设备
- `GET /api/status` - 获取模拟器运行状态

#### WebSocket端点

- `/ws/simulator` - 模拟器状态推送
  - 消息类型: `device_status`, `device_message`, `error`, `system_status`

#### MCP接口设计（预留）

```java
// MCPService.java - 服务层接口
public interface MCPService {
    MCPResponse executeCommand(MCPRequest request);
    List<String> getAvailableCommands();
    boolean isCommandSupported(String command);
}

// MCPAdapter.java - 适配器接口
public interface MCPAdapter {
    Object adaptRequest(MCPRequest request);
    MCPResponse adaptResponse(Object nativeResponse);
    String getAdapterType();
}
```

前端MCP服务接口（预留）:

```javascript
// mcpService.js
export const mcpService = {
  async callMCP(command, params) {
    // 预留接口，当前返回占位响应
    console.log('MCP call:', command, params);
    return { success: false, message: 'MCP not implemented yet' };
  },
  
  async getAvailableCommands() {
    // 预留接口
    return [];
  }
};
```

### 8. 前端Chat交互层设计（预留）

ChatInterface组件将提供：

- 聊天消息输入和显示
- 命令识别和解析
- 与MCP服务的集成接口（预留）
- 消息历史记录

ChatPage将包含：

- 完整的聊天界面布局
- 侧边栏显示可用命令列表
- 消息流显示区域
- 输入框和发送按钮

当前实现：基础UI框架，MCP调用接口预留，实际功能待后续实现。

## 扩展性设计

- 协议扩展: 通过实现Protocol接口添加新协议（如CoAP、HTTP等）
- 包格式扩展: 通过实现PacketFormatter接口添加新的包格式插件
- 数据格式扩展: 通过实现DataGenerator接口添加新的数据生成方式
- 发送策略扩展: 通过实现SendStrategy接口添加新的发送策略
- MCP能力扩展: 通过实现MCPService和MCPAdapter接口，将模拟器能力暴露为MCP服务
- 前端Chat扩展: 通过mcpService.js调用后端MCP接口，实现自然语言交互控制模拟器