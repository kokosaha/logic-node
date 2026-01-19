# 核心接口设计

## Protocol接口

### 定义
`protocol/Protocol.java`

```java
public interface Protocol {
    void connect() throws Exception;
    void disconnect() throws Exception;
    void send(byte[] data) throws Exception;
    boolean isConnected();
    String getProtocolName();
}
```

### 方法说明

| 方法 | 说明 | 返回值 |
|------|------|--------|
| `connect()` | 建立与外部系统的连接 | void |
| `disconnect()` | 断开连接 | void |
| `send(byte[] data)` | 发送数据 | void |
| `isConnected()` | 检查连接状态 | boolean |
| `getProtocolName()` | 获取协议名称（如"MQTT"、"TCP"） | String |

### 实现类

#### MqttProtocol ✅
- 基于Eclipse Paho MQTT客户端
- 支持MQTT 3.1.1/5.0
- 支持QoS级别配置
- 自动重连机制

#### SocketTcpProtocol ⏳
- 基于Java NIO或Netty
- 支持可插拔包格式处理
- 自定义包头/包尾

---

## PacketFormatter接口

### 定义
`protocol/packet/PacketFormatter.java`

```java
public interface PacketFormatter {
    byte[] format(byte[] data);
    byte[] parse(byte[] packet);
    int getPacketLength(byte[] data);
}
```

### 方法说明

| 方法 | 说明 | 返回值 |
|------|------|--------|
| `format(byte[] data)` | 将原始数据格式化为符合协议的包 | byte[] |
| `parse(byte[] packet)` | 解析包，提取原始数据 | byte[] |
| `getPacketLength(byte[] data)` | 计算格式化后的包长度 | int |

### 使用场景
主要用于Socket TCP协议的包格式处理。

### 插件机制
通过SPI或反射动态加载不同的格式化插件。

---

## DataGenerator接口

### 定义
`data/DataGenerator.java`

```java
public interface DataGenerator {
    String generate();
    String getDataFormat();
}
```

### 方法说明

| 方法 | 说明 | 返回值 |
|------|------|--------|
| `generate()` | 生成数据 | String |
| `getDataFormat()` | 获取数据格式类型（如"template"、"json_schema"） | String |

### 实现类

#### TemplateDataGenerator ✅
**功能**：基于模板字符串，支持变量替换。

**支持的变量**：
- `${deviceId}` - 设备ID
- `${timestamp}` - Unix时间戳（毫秒）
- `${datetime}` - ISO 8601日期时间
- `${random}` - 随机数（0-100）
- `${uuid}` - UUID

**示例模板**：
```json
{
  "deviceId": "${deviceId}",
  "timestamp": ${timestamp},
  "temperature": ${random},
  "uuid": "${uuid}"
}
```

**生成结果**：
```json
{
  "deviceId": "device_1",
  "timestamp": 1705823456789,
  "temperature": 42,
  "uuid": "550e8400-e29b-41d4-a716-446655440000"
}
```

#### JsonSchemaDataGenerator ⏳
**功能**：基于JSON Schema生成符合规范的随机数据。

**使用库**：
- `everit-json-schema` 或 `json-schema-validator`

**示例Schema**：
```json
{
  "type": "object",
  "properties": {
    "deviceId": { "type": "string" },
    "temperature": { "type": "number", "minimum": 20, "maximum": 30 }
  }
}
```

#### ConfigDataGenerator ⏳
**功能**：从配置文件读取固定或随机数据。

**示例配置**：
```json
{
  "dataPool": [
    "{\"temperature\": 25.5}",
    "{\"temperature\": 26.0}",
    "{\"temperature\": 24.8}"
  ],
  "mode": "random"
}
```

---

## SendStrategy接口

### 定义
`strategy/SendStrategy.java`

```java
public interface SendStrategy {
    boolean shouldSend(long lastSendTime);
    long getNextSendDelay();
    String getStrategyType();
}
```

### 方法说明

| 方法 | 说明 | 返回值 |
|------|------|--------|
| `shouldSend(long lastSendTime)` | 判断当前是否应该发送数据 | boolean |
| `getNextSendDelay()` | 获取下次发送的延迟时间（毫秒） | long |
| `getStrategyType()` | 获取策略类型（如"fixed_interval"） | String |

### 实现类

#### FixedIntervalStrategy ✅
**功能**：固定时间间隔发送。

**配置参数**：
- `interval` - 发送间隔（毫秒）

**示例**：
```java
FixedIntervalStrategy strategy = new FixedIntervalStrategy(5000); // 每5秒发送一次
```

#### RandomIntervalStrategy ⏳
**功能**：随机时间间隔发送。

**配置参数**：
- `minInterval` - 最小间隔（毫秒）
- `maxInterval` - 最大间隔（毫秒）

**示例**：
```java
RandomIntervalStrategy strategy = new RandomIntervalStrategy(1000, 10000); // 1-10秒随机
```

#### ScheduledStrategy ⏳
**功能**：基于Cron表达式的定时发送。

**配置参数**：
- `cronExpression` - Cron表达式

**示例**：
```java
ScheduledStrategy strategy = new ScheduledStrategy("0/5 * * * * ?"); // 每5秒执行
```

---

## 接口扩展指南

### 扩展Protocol
1. 创建新类实现 `Protocol` 接口
2. 实现所有必需方法
3. 在 `SimulatorService` 中注册协议类型

**示例**：
```java
public class HttpProtocol implements Protocol {
    @Override
    public void connect() throws Exception {
        // HTTP连接逻辑
    }
    
    @Override
    public void send(byte[] data) throws Exception {
        // HTTP POST请求
    }
    
    // ... 其他方法
}
```

### 扩展DataGenerator
1. 创建新类实现 `DataGenerator` 接口
2. 实现 `generate()` 方法
3. 在配置中指定数据生成器类型

**示例**：
```java
public class CsvDataGenerator implements DataGenerator {
    @Override
    public String generate() {
        return "device_1,25.5,2024-01-20";
    }
    
    @Override
    public String getDataFormat() {
        return "csv";
    }
}
```

### 扩展SendStrategy
1. 创建新类实现 `SendStrategy` 接口
2. 实现策略逻辑
3. 在配置中指定策略类型

**示例**：
```java
public class BurstStrategy implements SendStrategy {
    @Override
    public boolean shouldSend(long lastSendTime) {
        // 批量发送逻辑
        return true;
    }
    
    @Override
    public long getNextSendDelay() {
        return 100; // 快速连续发送
    }
    
    @Override
    public String getStrategyType() {
        return "burst";
    }
}
```

---

## 接口设计原则

1. **单一职责**：每个接口只负责一个方面的功能
2. **可扩展性**：通过实现接口轻松添加新功能
3. **解耦合**：接口与实现分离，依赖接口而非具体类
4. **简洁性**：方法数量少，易于实现和理解

---

## 相关文档

- [项目结构](project-structure.md)
- [实现细节](implementation-details.md)
- [扩展性设计](../08-extension/extensibility.md)
