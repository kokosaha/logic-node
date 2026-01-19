# 核心组件设计

## 组件架构图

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

## 组件职责说明

### 前端层

#### 配置页面 (ConfigPage)
- **职责**：提供设备配置、协议参数、发送策略等配置管理界面
- **功能**：
  - 编辑设备数量、设备ID模式
  - 配置MQTT连接参数（Broker地址、QoS等）
  - 配置数据模板和发送间隔
  - 加载/保存配置文件
- **状态**：✅ 已实现

#### Chat页面 (ChatPage)
- **职责**：预留MCP自然语言交互接口
- **功能**：
  - 聊天消息输入和显示
  - 命令识别和解析
  - MCP服务调用接口
- **状态**：⏳ 预留

#### 设备监控 (MonitorPage)
- **职责**：实时显示设备状态、消息发送情况、连接状态等
- **功能**：
  - 设备列表展示
  - 设备状态过滤
  - 启动/停止单个设备
  - 实时数据刷新
- **状态**：✅ 已实现

#### API服务层 (APIService)
- **职责**：封装后端API调用和WebSocket连接
- **功能**：
  - REST API封装（Axios）
  - WebSocket连接管理
  - 统一错误处理
- **状态**：✅ 已实现

---

### 接口层

#### REST控制器 (RESTController)
- **职责**：提供设备管理、配置管理等RESTful API
- **端点**：
  - `GET/POST /api/config` - 配置管理
  - `GET/POST /api/devices` - 设备管理
  - `POST /api/devices/start` - 启动设备
  - `POST /api/devices/stop` - 停止设备
  - `GET /api/status` - 状态查询
- **状态**：✅ 已实现

#### WebSocket处理器 (WSHandler)
- **职责**：实时推送设备状态和消息
- **功能**：
  - 连接管理
  - 消息广播
  - 状态推送
- **状态**：⏳ 待实现

#### MCP服务接口 (MCPServiceAPI)
- **职责**：预留MCP协议适配接口
- **功能**：
  - MCP命令解析
  - 命令执行
  - 响应适配
- **状态**：⏳ 预留

---

### 后端核心层

#### 模拟器核心 (SimulatorCore)
- **职责**：协调设备管理、配置加载等核心功能
- **功能**：
  - 设备生命周期管理
  - 配置加载和验证
  - 状态统计和监控
- **状态**：✅ 已实现（SimulatorService）

#### 配置加载器 (ConfigLoader)
- **职责**：加载和解析配置文件（JSON格式）
- **功能**：
  - 读取 `simulator-config.json`
  - 批量生成设备配置
  - 配置验证
- **状态**：✅ 已实现

#### 设备管理器 (DeviceManager)
- **职责**：使用线程池管理多个设备实例，控制并发
- **功能**：
  - 设备实例管理
  - 线程池管理
  - 批量启动/停止
  - 状态统计
- **状态**：✅ 已实现

---

### 设备层

#### 模拟设备 (Device)
- **职责**：设备实例，包含设备ID、协议、数据生成和发送逻辑
- **功能**：
  - 协议连接/断开
  - 数据生成和发送
  - 状态管理
  - 错误处理
- **状态**：✅ 已实现

#### 协议接口 (Protocol)
- **职责**：定义标准通信协议方法
- **方法**：
  - `connect()` - 建立连接
  - `disconnect()` - 断开连接
  - `send(byte[] data)` - 发送数据
  - `isConnected()` - 检查连接状态
  - `getProtocolName()` - 获取协议名称
- **状态**：✅ 已实现

#### 数据生成器 (DataGenerator)
- **职责**：生成设备发送的数据
- **实现**：
  - **TemplateDataGenerator**：模板变量替换 ✅ 已实现
  - **JsonSchemaDataGenerator**：基于JSON Schema生成 ⏳ 待实现
  - **ConfigDataGenerator**：从配置文件读取 ⏳ 待实现
- **方法**：
  - `generate()` - 生成数据
  - `getDataFormat()` - 获取数据格式类型

#### 发送策略 (SendStrategy)
- **职责**：控制数据发送的时机和频率
- **实现**：
  - **FixedIntervalStrategy**：固定间隔发送 ✅ 已实现
  - **RandomIntervalStrategy**：随机间隔发送 ⏳ 待实现
  - **ScheduledStrategy**：Cron定时发送 ⏳ 待实现
- **方法**：
  - `shouldSend(long lastSendTime)` - 判断是否应该发送
  - `getNextSendDelay()` - 获取下次发送延迟
  - `getStrategyType()` - 获取策略类型

---

### 协议实现层

#### MQTT协议 (MqttProtocol)
- **职责**：基于Eclipse Paho实现MQTT通信
- **功能**：
  - MQTT 3.1.1/5.0支持
  - QoS级别配置
  - 主题发布
  - 连接管理
- **状态**：✅ 已实现

#### Socket TCP协议 (SocketTcpProtocol)
- **职责**：基于Java NIO/Netty实现TCP通信
- **功能**：
  - TCP连接管理
  - 可插拔包格式处理
  - 自定义包头/包尾
- **状态**：⏳ 待实现

---

### 插件层

#### 包格式化接口 (PacketFormatter)
- **职责**：定义包格式处理标准
- **方法**：
  - `format(byte[] data)` - 格式化数据为包
  - `parse(byte[] packet)` - 解析包为数据
  - `getPacketLength(byte[] data)` - 获取包长度
- **状态**：⏳ 待实现

#### 格式化插件 (Formatter Plugins)
- **职责**：通过SPI机制动态加载的包格式处理插件
- **示例**：
  - 固定长度格式化器
  - TLV格式化器
  - 自定义协议格式化器
- **状态**：⏳ 待实现

---

## 组件交互流程

### 设备启动流程
```
用户操作 -> ConfigPage -> REST API -> SimulatorService
  -> ConfigLoader(加载配置) -> DeviceManager(创建设备)
  -> Device(初始化) -> Protocol.connect() -> 设备就绪
```

### 消息发送流程
```
Device.run() -> SendStrategy.shouldSend()(判断时机)
  -> DataGenerator.generate()(生成数据)
  -> Protocol.send()(发送消息) -> MQTT Broker/TCP Server
```

### 状态监控流程
```
Device(状态变化) -> DeviceManager(状态收集)
  -> WebSocket Handler -> 前端展示
```

## 扩展点总结

| 扩展点 | 接口 | 说明 |
|--------|------|------|
| 新增协议 | Protocol | 实现接口添加CoAP、HTTP等 |
| 新增数据生成方式 | DataGenerator | 实现接口添加新的生成逻辑 |
| 新增发送策略 | SendStrategy | 实现接口添加新的策略 |
| 新增包格式 | PacketFormatter | 实现接口添加新的格式处理 |
| MCP能力 | MCPService/MCPAdapter | 暴露为MCP服务 |
