# 系统架构

## 系统架构图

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
```

## 架构层次说明

### 前端层（Vue Frontend）
负责用户界面交互和数据展示：
- 配置管理界面
- 设备监控界面
- Chat交互界面（预留MCP）
- WebSocket实时数据展示

### 接口层（API Layer）
提供前后端通信接口：
- REST API：设备管理、配置管理
- WebSocket：实时状态推送
- MCP接口：预留自然语言交互

### 后端核心层（Spring Boot Backend）
业务逻辑处理和设备管理：
- 模拟器核心控制
- 配置加载和管理
- 设备生命周期管理

### 设备层（Device Layer）
单个设备实例的运行逻辑：
- 协议连接管理
- 数据生成
- 发送策略执行

### 协议实现层（Protocol Implementation）
具体协议的实现：
- MQTT协议（Eclipse Paho）
- Socket TCP协议（Java NIO/Netty）

### 插件层（Plugin System）
可扩展的插件机制：
- 包格式化插件（Socket TCP）
- SPI动态加载

### 外部系统（External Systems）
与外部服务交互：
- MQTT Broker（EMQX、Mosquitto）
- TCP服务器

## 数据流向

### 配置流
```
用户输入配置 -> 前端配置页面 -> REST API -> 配置加载器 -> 设备管理器 -> 设备实例创建
```

### 消息发送流
```
设备实例 -> 数据生成器(生成数据) -> 发送策略(判断时机) -> 协议层(发送消息) -> MQTT Broker/TCP Server
```

### 状态监控流
```
设备状态变化 -> WebSocket Handler -> 前端WebSocket客户端 -> 监控页面展示
```

## 技术选型

| 层次 | 技术栈 |
|------|--------|
| 前端 | Vue 3 + Vite + Element Plus + Pinia + Axios |
| 后端 | Spring Boot 2.7.18 + Java 8 |
| 协议 | Eclipse Paho MQTT + Java NIO |
| 通信 | REST API + WebSocket |
| 数据 | JSON配置 |
| 部署 | Docker + Kubernetes (Helm) |

## 扩展点

1. **协议扩展**：实现 `Protocol` 接口添加新协议
2. **数据生成扩展**：实现 `DataGenerator` 接口添加新的生成方式
3. **发送策略扩展**：实现 `SendStrategy` 接口添加新的策略
4. **包格式扩展**：实现 `PacketFormatter` 接口添加新格式
5. **MCP扩展**：实现 `MCPService` 和 `MCPAdapter` 接口
