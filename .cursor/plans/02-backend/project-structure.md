# 后端项目结构

## 项目目录树

```
backend/
├── src/main/java/com/iot/simulator/
│   ├── protocol/                               # 协议层
│   │   ├── Protocol.java                       # 协议接口 ✅
│   │   ├── MqttProtocol.java                   # MQTT协议实现 ✅
│   │   ├── SocketTcpProtocol.java              # Socket TCP协议实现 ⏳
│   │   └── packet/                             # 包格式处理
│   │       ├── PacketFormatter.java            # 包格式处理接口 ⏳
│   │       ├── DefaultPacketFormatter.java     # 默认包格式实现 ⏳
│   │       └── formatter/                      # 插件目录 ⏳
│   │
│   ├── device/                                 # 设备层
│   │   ├── Device.java                         # 设备类 ✅
│   │   ├── DeviceManager.java                  # 设备管理器 ✅
│   │   └── DeviceConfig.java                   # 设备配置类 ✅
│   │
│   ├── data/                                   # 数据生成层
│   │   ├── DataGenerator.java                  # 数据生成器接口 ✅
│   │   ├── TemplateDataGenerator.java          # 模板数据生成器 ✅
│   │   ├── JsonSchemaDataGenerator.java        # JSON Schema数据生成器 ⏳
│   │   └── ConfigDataGenerator.java            # 配置文件数据生成器 ⏳
│   │
│   ├── strategy/                               # 发送策略层
│   │   ├── SendStrategy.java                   # 发送策略接口 ✅
│   │   ├── FixedIntervalStrategy.java          # 固定间隔策略 ✅
│   │   ├── RandomIntervalStrategy.java         # 随机间隔策略 ⏳
│   │   └── ScheduledStrategy.java              # 定时任务策略 ⏳
│   │
│   ├── plugin/                                 # 插件系统 ⏳
│   │   ├── PluginLoader.java                   # 插件加载器
│   │   └── PluginManager.java                  # 插件管理器
│   │
│   ├── config/                                 # 配置层
│   │   ├── ConfigLoader.java                   # 配置加载器 ✅
│   │   └── SimulatorConfig.java                # 模拟器配置 ✅
│   │
│   ├── api/                                    # API层
│   │   ├── controller/
│   │   │   ├── SimulatorController.java        # REST API控制器 ✅
│   │   │   ├── DeviceController.java           # 设备管理API ⏳
│   │   │   └── ConfigController.java           # 配置管理API ⏳
│   │   ├── websocket/                          # WebSocket ⏳
│   │   │   ├── SimulatorWebSocketHandler.java  # WebSocket处理器
│   │   │   └── WebSocketConfig.java            # WebSocket配置
│   │   └── dto/                                # 数据传输对象
│   │       ├── DeviceDTO.java                  # 设备DTO ✅
│   │       ├── ConfigDTO.java                  # 配置DTO ⏳
│   │       ├── ResponseDTO.java                # 响应DTO ✅
│   │       └── SimulatorStatsDTO.java          # 统计DTO ✅
│   │
│   ├── service/                                # 业务服务层
│   │   └── SimulatorService.java               # 模拟器服务 ✅
│   │
│   ├── mcp/                                    # MCP接口适配层（预留） ⏳
│   │   ├── MCPService.java                     # MCP服务接口
│   │   ├── MCPAdapter.java                     # MCP适配器接口
│   │   ├── impl/
│   │   │   ├── PlaceholderMCPService.java      # 占位实现
│   │   │   └── PlaceholderMCPAdapter.java      # 占位实现
│   │   └── model/                              # MCP数据模型
│   │       ├── MCPRequest.java
│   │       └── MCPResponse.java
│   │
│   └── SimulatorApplication.java               # Spring Boot主类 ✅
│
├── src/main/resources/
│   ├── application.yml                         # Spring Boot配置 ✅
│   ├── config/
│   │   ├── simulator-config.json               # 模拟器主配置 ✅
│   │   └── device-template.json                # 设备模板配置 ⏳
│   └── plugins/                                # 插件目录 ⏳
│
├── src/test/java/                              # 测试目录 ⏳
│
└── pom.xml                                     # Maven依赖配置 ✅
```

## 模块说明

### protocol/ - 协议层
负责与外部系统的通信协议实现。

**核心类**：
- `Protocol.java` - 协议接口，定义标准方法
- `MqttProtocol.java` - MQTT协议实现（基于Eclipse Paho）
- `SocketTcpProtocol.java` - Socket TCP协议实现（待开发）

**扩展**：
- 通过实现 `Protocol` 接口添加新协议（如CoAP、HTTP）
- 通过 `PacketFormatter` 插件扩展包格式

---

### device/ - 设备层
管理设备实例和设备配置。

**核心类**：
- `Device.java` - 单个设备实例，包含运行逻辑
- `DeviceManager.java` - 设备管理器，使用线程池管理多设备
- `DeviceConfig.java` - 设备配置数据模型

**职责**：
- 设备生命周期管理
- 线程池管理
- 设备状态统计

---

### data/ - 数据生成层
负责生成设备发送的数据。

**核心类**：
- `DataGenerator.java` - 数据生成器接口
- `TemplateDataGenerator.java` - 模板数据生成器，支持变量替换
- `JsonSchemaDataGenerator.java` - 基于JSON Schema生成（待开发）
- `ConfigDataGenerator.java` - 从配置文件读取数据（待开发）

**扩展**：
- 实现 `DataGenerator` 接口添加新的数据生成方式

---

### strategy/ - 发送策略层
控制数据发送的时机和频率。

**核心类**：
- `SendStrategy.java` - 发送策略接口
- `FixedIntervalStrategy.java` - 固定间隔发送
- `RandomIntervalStrategy.java` - 随机间隔发送（待开发）
- `ScheduledStrategy.java` - Cron定时发送（待开发）

**扩展**：
- 实现 `SendStrategy` 接口添加新的发送策略

---

### plugin/ - 插件系统（待开发）
提供可扩展的插件加载机制。

**实现方式**：
- Java SPI (Service Provider Interface)
- 反射机制
- 运行时动态加载

---

### config/ - 配置层
负责配置文件的加载和解析。

**核心类**：
- `ConfigLoader.java` - 配置加载器
- `SimulatorConfig.java` - 模拟器配置数据模型

**职责**：
- 读取 `simulator-config.json`
- 批量生成设备配置
- 配置验证

---

### api/ - API层
提供REST API和WebSocket接口。

**controller/** - REST API控制器
- `SimulatorController.java` - 模拟器控制API（启动、停止、状态查询）

**websocket/** - WebSocket（待开发）
- 实时推送设备状态
- 消息广播

**dto/** - 数据传输对象
- 定义API的请求和响应格式
- 提供数据转换方法

---

### service/ - 业务服务层
核心业务逻辑。

**核心类**：
- `SimulatorService.java` - 模拟器服务，协调各个组件

---

### mcp/ - MCP接口适配层（预留）
为未来的MCP集成预留接口。

**设计**：
- `MCPService` - MCP服务接口
- `MCPAdapter` - MCP适配器接口
- 当前提供占位实现

---

## 关键文件说明

### SimulatorApplication.java
Spring Boot应用入口。

```java
@SpringBootApplication
public class SimulatorApplication {
    public static void main(String[] args) {
        SpringApplication.run(SimulatorApplication.class, args);
    }
}
```

---

### application.yml
Spring Boot配置文件。

**主要配置**：
- 服务器端口
- MQTT Broker连接信息
- 线程池配置
- 配置文件路径

---

### pom.xml
Maven依赖配置。

**主要依赖**：
- Spring Boot Web
- Eclipse Paho MQTT
- Jackson（JSON处理）
- Lombok（代码简化）

---

## 实现状态

✅ **已实现**：
- 核心接口（Protocol、DataGenerator、SendStrategy）
- MQTT协议实现
- 设备管理器和设备类
- 模板数据生成器
- 固定间隔发送策略
- 配置加载器
- REST API基础端点

⏳ **待开发**：
- Socket TCP协议
- 插件系统
- 更多数据生成器和发送策略
- WebSocket实时推送
- MCP接口适配

---

## 相关文档

- [核心接口设计](core-interfaces.md)
- [实现细节](implementation-details.md)
- [依赖库说明](dependencies.md)
