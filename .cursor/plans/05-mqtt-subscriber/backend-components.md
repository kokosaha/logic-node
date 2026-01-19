# MQTT订阅层 - 后端组件

## 核心组件

### 1. MqttSubscriber（MQTT订阅器）

#### 类定义
```java
@Component
public class MqttSubscriber {
    private MqttClient client;
    private String clientId;
    private String brokerUrl;
    private MessageBuffer messageBuffer;
    
    // 订阅MQTT主题并接收消息
    public void subscribeTopic(String topic, int qos) throws MqttException;
    
    // 取消订阅主题
    public void unsubscribeTopic(String topic) throws MqttException;
    
    // 启动订阅客户端
    public void start() throws MqttException;
    
    // 停止订阅客户端
    public void stop();
    
    // 检查连接状态
    public boolean isConnected();
    
    // 获取已订阅的主题列表
    public List<String> getSubscribedTopics();
}
```

#### 职责
- 创建独立的MQTT订阅客户端（与发送设备的客户端分离）
- 订阅指定主题（支持通配符，如 `iot/devices/+/data`）
- 接收并解析MQTT消息
- 将消息放入MessageBuffer

#### 实现要点
```java
@Override
public void messageArrived(String topic, MqttMessage message) throws Exception {
    MqttMessageDTO dto = new MqttMessageDTO();
    dto.setMessageId(UUID.randomUUID().toString());
    dto.setTopic(topic);
    dto.setPayload(new String(message.getPayload()));
    dto.setQos(message.getQos());
    dto.setRetained(message.isRetained());
    dto.setTimestamp(System.currentTimeMillis());
    dto.setDeviceId(extractDeviceId(topic));  // 从主题提取设备ID
    
    messageBuffer.addMessage(dto);
}
```

---

### 2. MessageBuffer（消息缓冲区）

#### 类定义
```java
@Component
public class MessageBuffer {
    private final CircularFifoQueue<MqttMessageDTO> buffer;
    private final int capacity;
    
    // 添加消息
    public synchronized void addMessage(MqttMessageDTO message);
    
    // 获取最近N条消息
    public synchronized List<MqttMessageDTO> getRecentMessages(int limit);
    
    // 根据过滤条件获取消息
    public synchronized List<MqttMessageDTO> getMessagesByFilter(MessageFilter filter);
    
    // 清空缓冲区
    public synchronized void clear();
    
    // 获取当前消息数量
    public int getSize();
    
    // 获取缓冲区容量
    public int getCapacity();
}
```

#### 职责
- 使用环形缓冲区存储最近N条消息（默认1000条）
- 提供消息查询和过滤功能
- 线程安全的消息读写

#### 环形队列实现
```java
public class MessageBuffer {
    private final CircularFifoQueue<MqttMessageDTO> buffer;
    
    @PostConstruct
    public void init() {
        this.buffer = new CircularFifoQueue<>(capacity);
    }
    
    public synchronized void addMessage(MqttMessageDTO message) {
        buffer.add(message);  // 自动移除最旧消息
        notifyListeners(message);
    }
}
```

---

### 3. MessageWebSocketHandler（消息WebSocket处理器）

#### 类定义
```java
@Component
public class MessageWebSocketHandler extends TextWebSocketHandler {
    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();
    
    // 处理文本消息
    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message);
    
    // 连接建立后
    @Override
    public void afterConnectionEstablished(WebSocketSession session);
    
    // 连接关闭后
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status);
    
    // 广播消息给所有连接的客户端
    public void broadcastMessage(MqttMessageDTO message);
}
```

#### 职责
- 管理WebSocket连接
- 实时推送新消息到前端
- 支持客户端订阅过滤条件

#### 消息推送实现
```java
public void broadcastMessage(MqttMessageDTO message) {
    String json = objectMapper.writeValueAsString(Map.of(
        "type", "mqtt_message",
        "data", message
    ));
    
    sessions.forEach(session -> {
        try {
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(json));
            }
        } catch (IOException e) {
            log.error("推送消息失败", e);
        }
    });
}
```

---

### 4. MqttMessageDTO（消息数据传输对象）

#### 类定义
```java
@Data
@Builder
public class MqttMessageDTO {
    private String messageId;      // 消息ID（UUID）
    private String topic;          // 主题
    private String payload;        // 消息内容
    private int qos;              // QoS等级
    private boolean retained;     // 是否保留消息
    private long timestamp;       // 接收时间戳
    private String deviceId;      // 设备ID（从主题或payload解析）
}
```

---

### 5. SubscriberController（订阅管理REST API）

#### 类定义
```java
@RestController
@RequestMapping("/api/subscriber")
public class SubscriberController {
    
    @Autowired
    private MqttSubscriber mqttSubscriber;
    
    @Autowired
    private MessageBuffer messageBuffer;
    
    // 启动订阅
    @PostMapping("/start")
    public ResponseDTO<Void> start();
    
    // 停止订阅
    @PostMapping("/stop")
    public ResponseDTO<Void> stop();
    
    // 订阅主题
    @PostMapping("/topics")
    public ResponseDTO<Void> subscribeTopic(@RequestBody TopicRequest request);
    
    // 取消订阅主题
    @DeleteMapping("/topics/{topic}")
    public ResponseDTO<Void> unsubscribeTopic(@PathVariable String topic);
    
    // 获取订阅状态
    @GetMapping("/status")
    public ResponseDTO<SubscriberStatus> getStatus();
    
    // 获取消息历史
    @GetMapping("/messages")
    public ResponseDTO<List<MqttMessageDTO>> getMessages(
        @RequestParam(defaultValue = "100") int limit,
        @RequestParam(required = false) String topic,
        @RequestParam(required = false) String deviceId
    );
    
    // 清空消息历史
    @DeleteMapping("/messages")
    public ResponseDTO<Void> clearMessages();
    
    // 获取消息统计
    @GetMapping("/stats")
    public ResponseDTO<MessageStats> getStats();
}
```

#### API端点详情

##### POST /api/subscriber/start
启动订阅

**响应**:
```json
{
  "success": true,
  "message": "订阅器启动成功"
}
```

##### POST /api/subscriber/topics
订阅主题

**请求**:
```json
{
  "topic": "iot/devices/+/data",
  "qos": 1
}
```

##### GET /api/subscriber/messages
获取消息历史

**参数**:
- `limit`: 返回消息数量（默认100）
- `topic`: 主题过滤
- `deviceId`: 设备ID过滤

**响应**:
```json
{
  "success": true,
  "data": [
    {
      "messageId": "uuid-xxx",
      "topic": "iot/devices/device_1/data",
      "payload": "{\"temperature\":25.5}",
      "qos": 1,
      "timestamp": 1705823456789,
      "deviceId": "device_1"
    }
  ]
}
```

##### GET /api/subscriber/stats
获取消息统计

**响应**:
```json
{
  "success": true,
  "data": {
    "totalMessages": 1234,
    "messageRate": 10.5,
    "topicStats": {
      "iot/devices/device_1/data": 500,
      "iot/devices/device_2/data": 734
    },
    "deviceStats": {
      "device_1": 500,
      "device_2": 734
    }
  }
}
```

---

## 配置类

### SubscriberProperties
```java
@Data
@ConfigurationProperties(prefix = "simulator.subscriber")
public class SubscriberProperties {
    private boolean enabled = true;
    private String clientId = "simulator-subscriber";
    private String defaultTopic = "iot/devices/+/data";
    private int qos = 1;
    private int bufferSize = 1000;
    private boolean autoStart = false;
}
```

---

## WebSocket配置

### WebSocketConfig
```java
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    
    @Autowired
    private MessageWebSocketHandler messageWebSocketHandler;
    
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(messageWebSocketHandler, "/ws/messages")
                .setAllowedOrigins("*");
    }
}
```

---

## 依赖关系

```
SubscriberController
    ↓
MqttSubscriber → MessageBuffer → MessageWebSocketHandler
```

---

## 相关文档

- [功能概述](overview.md)
- [架构设计](architecture.md)
- [前端组件](frontend-components.md)
- [实现任务](implementation-tasks.md)
