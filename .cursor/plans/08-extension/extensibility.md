# 扩展性设计

## 核心扩展点

本系统设计了多个扩展点，支持在不修改核心代码的情况下添加新功能。

---

## 1. 协议扩展

通过实现 `Protocol` 接口添加新的通信协议。

### 扩展方式

```java
public class HttpProtocol implements Protocol {
    @Override
    public void connect() throws Exception {
        // HTTP连接逻辑
    }
    
    @Override
    public void disconnect() throws Exception {
        // HTTP断开逻辑
    }
    
    @Override
    public void send(byte[] data) throws Exception {
        // HTTP POST请求
    }
    
    @Override
    public boolean isConnected() {
        return true;
    }
    
    @Override
    public String getProtocolName() {
        return "HTTP";
    }
}
```

### 注册协议

在 `SimulatorService` 中注册新协议：

```java
private Protocol createProtocol(DeviceConfig config) {
    switch (config.getProtocol()) {
        case "mqtt":
            return new MqttProtocol(config);
        case "http":
            return new HttpProtocol(config);
        default:
            throw new IllegalArgumentException("不支持的协议: " + config.getProtocol());
    }
}
```

### 支持的协议（规划）

- [x] MQTT (已实现)
- [ ] Socket TCP
- [ ] HTTP/HTTPS
- [ ] CoAP
- [ ] WebSocket
- [ ] AMQP

---

## 2. 包格式扩展

通过实现 `PacketFormatter` 接口添加新的包格式处理插件。

### 扩展方式

```java
public class TLVFormatter implements PacketFormatter {
    @Override
    public byte[] format(byte[] data) {
        // TLV格式化: [Type1字节][Length2字节][Value N字节]
        byte type = 0x01;
        int length = data.length;
        byte[] packet = new byte[3 + length];
        packet[0] = type;
        packet[1] = (byte) (length >> 8);
        packet[2] = (byte) length;
        System.arraycopy(data, 0, packet, 3, length);
        return packet;
    }
    
    @Override
    public byte[] parse(byte[] packet) {
        // 解析TLV
        int length = ((packet[1] & 0xFF) << 8) | (packet[2] & 0xFF);
        byte[] data = new byte[length];
        System.arraycopy(packet, 3, data, 0, length);
        return data;
    }
    
    @Override
    public int getPacketLength(byte[] data) {
        return 3 + data.length;
    }
}
```

### 插件加载方式

#### 方式1: SPI机制

在 `META-INF/services/com.iot.simulator.protocol.packet.PacketFormatter` 文件中声明：
```
com.example.TLVFormatter
com.example.FixedLengthFormatter
```

#### 方式2: 配置文件指定

```json
{
  "socketTcp": {
    "packetFormatter": "com.example.TLVFormatter"
  }
}
```

---

## 3. 数据生成扩展

通过实现 `DataGenerator` 接口添加新的数据生成方式。

### 扩展方式

```java
public class RandomSensorDataGenerator implements DataGenerator {
    private Random random = new Random();
    
    @Override
    public String generate() {
        double temperature = 20 + random.nextDouble() * 15;  // 20-35度
        double humidity = 30 + random.nextDouble() * 40;     // 30-70%
        
        return String.format(
            "{\"temperature\":%.2f,\"humidity\":%.2f,\"timestamp\":%d}",
            temperature, humidity, System.currentTimeMillis()
        );
    }
    
    @Override
    public String getDataFormat() {
        return "random_sensor";
    }
}
```

### 使用新的数据生成器

在配置中指定：
```json
{
  "dataGeneration": {
    "type": "random_sensor"
  }
}
```

### 支持的数据生成器（规划）

- [x] Template - 模板变量替换 (已实现)
- [ ] JSON Schema - 基于Schema生成
- [ ] CSV - 从CSV文件读取
- [ ] Database - 从数据库查询
- [ ] Random - 随机生成
- [ ] Replay - 历史数据重放

---

## 4. 发送策略扩展

通过实现 `SendStrategy` 接口添加新的发送策略。

### 扩展方式

```java
public class BurstStrategy implements SendStrategy {
    private int burstSize;
    private long burstInterval;
    private int sentInBurst = 0;
    
    @Override
    public boolean shouldSend(long lastSendTime) {
        if (sentInBurst < burstSize) {
            return true;
        }
        if (System.currentTimeMillis() - lastSendTime >= burstInterval) {
            sentInBurst = 0;
            return true;
        }
        return false;
    }
    
    @Override
    public long getNextSendDelay() {
        if (sentInBurst < burstSize) {
            sentInBurst++;
            return 10;  // 快速连续发送
        }
        return burstInterval;
    }
    
    @Override
    public String getStrategyType() {
        return "burst";
    }
}
```

### 支持的发送策略（规划）

- [x] Fixed Interval - 固定间隔 (已实现)
- [ ] Random Interval - 随机间隔
- [ ] Scheduled - Cron定时
- [ ] Burst - 突发模式
- [ ] Conditional - 条件触发

---

## 5. MCP能力扩展

通过实现 `MCPService` 和 `MCPAdapter` 接口，将模拟器能力暴露为MCP服务。

### MCPService实现

```java
@Service
public class SimulatorMCPService implements MCPService {
    @Autowired
    private SimulatorService simulatorService;
    
    @Override
    public MCPResponse executeCommand(MCPRequest request) {
        switch (request.getCommand()) {
            case "start_devices":
                return handleStartDevices(request);
            case "stop_devices":
                return handleStopDevices(request);
            case "query_status":
                return handleQueryStatus(request);
            default:
                return MCPResponse.error("不支持的命令: " + request.getCommand());
        }
    }
    
    @Override
    public List<String> getAvailableCommands() {
        return Arrays.asList("start_devices", "stop_devices", "query_status");
    }
    
    @Override
    public boolean isCommandSupported(String command) {
        return getAvailableCommands().contains(command);
    }
}
```

---

## 6. 前端Chat扩展

通过 `mcpService.js` 调用后端MCP接口，实现自然语言交互控制模拟器。

### 前端实现

```javascript
export const mcpService = {
  async callMCP(command, params) {
    const response = await axios.post('/api/mcp/execute', {
      command,
      params
    });
    return response.data;
  },
  
  async processNaturalLanguage(text) {
    // 自然语言解析
    const response = await axios.post('/api/mcp/parse', {
      text
    });
    return response.data;
  }
};
```

---

## 7. 消息订阅扩展

支持多种消息协议的订阅和监控。

### 扩展到AMQP

```java
public interface MessageSubscriber {
    void subscribe(String destination);
    void unsubscribe(String destination);
    void start();
    void stop();
}

public class AmqpSubscriber implements MessageSubscriber {
    // RabbitMQ订阅实现
}
```

### 支持的订阅协议（规划）

- [x] MQTT (设计中)
- [ ] AMQP (RabbitMQ)
- [ ] Kafka
- [ ] Redis Pub/Sub
- [ ] WebSocket

---

## 扩展开发指南

### 1. 创建扩展项目

```
simulator-extensions/
├── protocol-extensions/
│   ├── http-protocol/
│   └── coap-protocol/
├── data-generator-extensions/
│   ├── json-schema-generator/
│   └── database-generator/
└── formatter-extensions/
    ├── tlv-formatter/
    └── protobuf-formatter/
```

### 2. 依赖核心模块

```xml
<dependency>
    <groupId>com.iot</groupId>
    <artifactId>simulator</artifactId>
    <version>1.0.0</version>
    <scope>provided</scope>
</dependency>
```

### 3. 实现扩展接口

选择要扩展的接口并实现。

### 4. 打包为JAR

```bash
mvn clean package
```

### 5. 部署扩展

将JAR文件放到 `plugins/` 目录，重启应用即可加载。

---

## 插件管理（规划）

### 插件配置

```yaml
simulator:
  plugins:
    enabled: true
    directory: plugins/
    auto-load: true
```

### 插件API

```java
@RestController
@RequestMapping("/api/plugins")
public class PluginController {
    // GET /api/plugins - 获取插件列表
    // POST /api/plugins/{id}/enable - 启用插件
    // POST /api/plugins/{id}/disable - 禁用插件
}
```

---

## 扩展示例

### 完整扩展示例：HTTP协议支持

**1. 实现Protocol接口**

参见上文 "协议扩展" 部分。

**2. 添加配置支持**

```json
{
  "protocol": "http",
  "http": {
    "url": "http://localhost:8080/api/data",
    "method": "POST",
    "headers": {
      "Content-Type": "application/json"
    }
  }
}
```

**3. 注册到系统**

在 `SimulatorService` 中添加创建逻辑。

**4. 测试**

启动设备，验证HTTP请求发送。

---

## 相关文档

- [核心接口设计](../02-backend/core-interfaces.md)
- [项目结构](../02-backend/project-structure.md)
- [实现细节](../02-backend/implementation-details.md)
