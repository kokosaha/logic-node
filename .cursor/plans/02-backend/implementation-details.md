# 关键实现细节

## MQTT协议实现

### 技术选型
- **库**：Eclipse Paho MQTT Client
- **版本**：支持MQTT 3.1.1和5.0
- **依赖**：`org.eclipse.paho:org.eclipse.paho.client.mqttv3`

### 核心实现

#### 连接管理
```java
public class MqttProtocol implements Protocol {
    private MqttClient client;
    private String brokerUrl;
    private String clientId;
    
    @Override
    public void connect() throws Exception {
        MqttConnectOptions options = new MqttConnectOptions();
        options.setCleanSession(true);
        options.setAutomaticReconnect(true);
        options.setConnectionTimeout(10);
        options.setKeepAliveInterval(20);
        
        client = new MqttClient(brokerUrl, clientId);
        client.connect(options);
    }
}
```

#### QoS支持
- **QoS 0**：最多一次（Fire and Forget）
- **QoS 1**：至少一次（确认）
- **QoS 2**：恰好一次（两次握手）

#### 消息发布
```java
@Override
public void send(byte[] data) throws Exception {
    MqttMessage message = new MqttMessage(data);
    message.setQos(qos);
    message.setRetained(false);
    client.publish(topic, message);
}
```

#### 自动重连
- 使用 `MqttConnectOptions.setAutomaticReconnect(true)`
- 连接断开后自动尝试重连

---

## Socket TCP协议实现 ⏳

### 技术选型
- **方案1**：Java NIO（适合轻量级场景）
- **方案2**：Netty（适合高并发场景）

### 核心设计

#### 包格式处理
通过 `PacketFormatter` 插件处理不同的包格式：

```java
public interface PacketFormatter {
    byte[] format(byte[] data);  // 添加包头、包尾、校验等
    byte[] parse(byte[] packet); // 解析包
    int getPacketLength(byte[] data);
}
```

#### 示例：固定长度包格式
```
[包头2字节][长度2字节][数据N字节][校验1字节]
```

#### 示例：TLV格式
```
[Type1字节][Length2字节][Value N字节]
```

### 实现要点
1. **粘包/拆包处理**：基于长度字段或分隔符
2. **超时控制**：读写超时设置
3. **连接池**：复用TCP连接

---

## 插件系统 ⏳

### 设计目标
- 支持动态加载包格式化插件
- 无需重启应用即可添加新插件
- 插件之间相互独立

### 实现方式

#### 方案1：Java SPI（Service Provider Interface）
**步骤**：
1. 定义插件接口 `PacketFormatter`
2. 插件实现该接口
3. 在 `META-INF/services/` 目录下声明实现类
4. 使用 `ServiceLoader` 加载

**示例**：
```java
ServiceLoader<PacketFormatter> loader = ServiceLoader.load(PacketFormatter.class);
for (PacketFormatter formatter : loader) {
    // 注册插件
}
```

#### 方案2：反射机制
**步骤**：
1. 插件JAR放在 `plugins/` 目录
2. 扫描JAR文件，加载类
3. 使用反射实例化插件

**示例**：
```java
URLClassLoader classLoader = new URLClassLoader(new URL[]{pluginJar.toURI().toURL()});
Class<?> clazz = classLoader.loadClass("com.example.MyFormatter");
PacketFormatter formatter = (PacketFormatter) clazz.newInstance();
```

---

## 设备管理

### DeviceManager设计

#### 线程池管理
```java
public class DeviceManager {
    private ExecutorService executorService;
    private Map<String, Device> devices;
    
    public DeviceManager(int threadPoolSize) {
        this.executorService = Executors.newFixedThreadPool(threadPoolSize);
        this.devices = new ConcurrentHashMap<>();
    }
    
    public void startAllDevices() {
        devices.values().forEach(device -> 
            executorService.submit(device)
        );
    }
}
```

#### 设备生命周期
```
创建 -> 初始化 -> 连接 -> 运行 -> 停止 -> 断开 -> 销毁
```

#### 设备状态管理
```java
public enum DeviceStatus {
    CREATED,    // 已创建
    CONNECTING, // 连接中
    RUNNING,    // 运行中
    STOPPED,    // 已停止
    ERROR       // 错误
}
```

#### 并发控制
- 使用 `ConcurrentHashMap` 存储设备
- 使用 `AtomicLong` 统计计数
- 线程安全的状态更新

---

## 数据生成

### TemplateDataGenerator

#### 模板解析
使用正则表达式匹配变量占位符：
```java
Pattern pattern = Pattern.compile("\\$\\{([^}]+)\\}");
Matcher matcher = pattern.matcher(template);
```

#### 变量替换
```java
switch (varName) {
    case "deviceId":
        return deviceId;
    case "timestamp":
        return String.valueOf(System.currentTimeMillis());
    case "random":
        return String.valueOf(random.nextInt(101));
    case "uuid":
        return UUID.randomUUID().toString();
    // ...
}
```

#### 性能优化
- 预编译模板（缓存正则匹配结果）
- 避免重复解析

### JsonSchemaDataGenerator ⏳

#### 实现思路
1. 解析JSON Schema
2. 根据类型和约束生成随机数据
3. 处理嵌套对象和数组

#### 依赖库
```xml
<dependency>
    <groupId>com.github.erosb</groupId>
    <artifactId>everit-json-schema</artifactId>
    <version>1.14.1</version>
</dependency>
```

---

## 发送策略

### FixedIntervalStrategy

#### 实现逻辑
```java
public class FixedIntervalStrategy implements SendStrategy {
    private long interval;
    
    @Override
    public boolean shouldSend(long lastSendTime) {
        return System.currentTimeMillis() - lastSendTime >= interval;
    }
    
    @Override
    public long getNextSendDelay() {
        return interval;
    }
}
```

#### 定时机制
设备在每次循环中：
1. 检查 `shouldSend()`
2. 如果为true，生成并发送数据
3. 等待 `getNextSendDelay()` 毫秒
4. 重复

### RandomIntervalStrategy ⏳

#### 实现思路
```java
public long getNextSendDelay() {
    return minInterval + random.nextInt(maxInterval - minInterval);
}
```

### ScheduledStrategy ⏳

#### 实现思路
使用Spring的 `CronTrigger` 或 Quartz：
```java
CronTrigger trigger = new CronTrigger(cronExpression);
Date nextExecutionTime = trigger.nextExecutionTime(context);
```

---

## 配置加载

### ConfigLoader设计

#### 配置文件格式
```json
{
  "deviceCount": 10,
  "deviceIdPattern": "device_{index}",
  "protocol": "mqtt",
  "mqtt": {
    "brokerUrl": "tcp://localhost:1883",
    "topic": "iot/devices/{deviceId}/data",
    "qos": 1
  },
  "dataGeneration": {
    "type": "template",
    "template": "{\"deviceId\":\"${deviceId}\",\"temperature\":${random}}"
  },
  "sendStrategy": {
    "type": "fixed_interval",
    "interval": 5000
  }
}
```

#### 批量生成设备配置
```java
public List<DeviceConfig> loadConfig(String configPath) {
    SimulatorConfig config = objectMapper.readValue(
        new File(configPath), SimulatorConfig.class
    );
    
    List<DeviceConfig> deviceConfigs = new ArrayList<>();
    for (int i = 1; i <= config.getDeviceCount(); i++) {
        DeviceConfig deviceConfig = new DeviceConfig();
        deviceConfig.setDeviceId(
            config.getDeviceIdPattern().replace("{index}", String.valueOf(i))
        );
        // 设置其他参数...
        deviceConfigs.add(deviceConfig);
    }
    return deviceConfigs;
}
```

#### 配置验证
- 检查必需字段
- 验证参数范围
- 检查文件路径有效性

---

## 异常处理

### 连接异常
```java
try {
    protocol.connect();
} catch (MqttException e) {
    log.error("MQTT连接失败: {}", e.getMessage());
    device.setStatus(DeviceStatus.ERROR);
}
```

### 发送异常
```java
try {
    protocol.send(data.getBytes());
    device.incrementSentCount();
} catch (Exception e) {
    log.error("消息发送失败: {}", e.getMessage());
    device.incrementErrorCount();
}
```

### 重试机制
```java
int retries = 0;
while (retries < maxRetries) {
    try {
        protocol.send(data.getBytes());
        break;
    } catch (Exception e) {
        retries++;
        Thread.sleep(retryDelay);
    }
}
```

---

## 性能优化

### 线程池优化
- 根据设备数量调整线程池大小
- 使用有界队列避免内存溢出
- 设置合理的线程存活时间

### 连接复用
- MQTT客户端复用（每个设备一个客户端）
- TCP连接池（多个设备共享连接）

### 内存优化
- 使用对象池减少GC
- 及时释放资源
- 避免大对象创建

---

## 日志和监控

### 日志级别
- **DEBUG**：详细的调试信息
- **INFO**：关键操作日志
- **WARN**：警告信息
- **ERROR**：错误信息

### 关键日志
```java
log.info("设备 {} 启动", deviceId);
log.info("设备 {} 发送消息: {}", deviceId, data);
log.error("设备 {} 发生错误: {}", deviceId, e.getMessage());
```

### 统计指标
- 总发送次数
- 成功/失败次数
- 平均发送速率
- 连接状态

---

## 相关文档

- [核心接口设计](core-interfaces.md)
- [项目结构](project-structure.md)
- [依赖库说明](dependencies.md)
