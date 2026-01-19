# MQTT订阅层 - 架构设计

## 系统架构图

```mermaid
graph TB
    subgraph frontend[Vue前端应用]
        ConfigPage[配置页面]
        MonitorPage[设备监控]
        MessageMonitorPage[消息监控<br/>新增]
        APIService[API服务层]
        MessageWSClient[消息WebSocket客户端<br/>新增]
    end
    
    subgraph backend[Spring Boot后端]
        RESTController[REST控制器]
        SimulatorCore[模拟器核心]
        MqttSubscriber[MQTT订阅器<br/>新增]
        MessageWSHandler[消息WebSocket处理器<br/>新增]
        MessageBuffer[消息缓冲区<br/>新增]
    end
    
    subgraph devices[模拟设备]
        Device1[设备1]
        Device2[设备2]
        DeviceN[设备N]
    end
    
    subgraph external[外部系统]
        MQTTBroker[MQTT Broker]
    end
    
    ConfigPage --> APIService
    MonitorPage --> APIService
    MessageMonitorPage --> MessageWSClient
    
    APIService --> RESTController
    MessageWSClient --> MessageWSHandler
    
    RESTController --> SimulatorCore
    RESTController --> MqttSubscriber
    
    SimulatorCore --> Device1
    SimulatorCore --> Device2
    SimulatorCore --> DeviceN
    
    Device1 -->|publish| MQTTBroker
    Device2 -->|publish| MQTTBroker
    DeviceN -->|publish| MQTTBroker
    
    MQTTBroker -->|subscribe| MqttSubscriber
    MqttSubscriber --> MessageBuffer
    MessageBuffer --> MessageWSHandler
```

## 数据流向

### 消息发送流
```
设备1/2/N -> MQTT Broker
```
设备通过各自的MQTT客户端发送消息到Broker。

### 消息订阅流
```
MQTT Broker -> MqttSubscriber -> MessageBuffer -> MessageWSHandler -> 前端
```
1. **MQTT Broker** 接收到设备发送的消息
2. **MqttSubscriber** 订阅相应主题，接收消息
3. **MessageBuffer** 缓存消息（环形队列）
4. **MessageWSHandler** 通过WebSocket推送到前端
5. **前端MessageMonitorPage** 实时显示消息

### 订阅管理流
```
前端 -> REST API -> MqttSubscriber
```
前端通过REST API控制订阅器的启动、停止、主题订阅等操作。

---

## 核心组件关系

### 组件依赖图

```
SubscriberController (REST API)
    ↓
MqttSubscriber (MQTT订阅客户端)
    ↓
MessageBuffer (消息缓冲)
    ↓
MessageWSHandler (WebSocket推送)
    ↓
前端 MessageMonitorPage
```

### 组件职责划分

| 组件 | 职责 | 技术 |
|------|------|------|
| MqttSubscriber | MQTT消息订阅 | Eclipse Paho |
| MessageBuffer | 消息缓存 | 环形队列 |
| MessageWSHandler | WebSocket推送 | Spring WebSocket |
| SubscriberController | REST API | Spring MVC |
| MessageMonitorPage | 前端展示 | Vue 3 + Element Plus |

---

## 设计原则

### 1. 独立性
- 订阅器使用独立的MQTT客户端
- 不与发送设备的客户端冲突
- 可以独立启停，不影响设备运行

### 2. 解耦性
- 订阅器通过MQTT Broker与设备解耦
- 前后端通过WebSocket解耦
- 各组件职责单一，易于维护

### 3. 可扩展性
- 可扩展到订阅多个主题
- 可扩展到其他消息协议（AMQP、Kafka等）
- 可添加更多消息处理逻辑

### 4. 高性能
- 环形队列避免内存溢出
- 批量推送减少网络开销
- 客户端虚拟滚动处理大量消息

---

## 消息缓冲区设计

### 环形队列原理

```
[新消息] -> [头指针] -> [消息1][消息2][消息3]...[消息N] -> [尾指针]
                         ↑                              ↓
                         └──────────────────────────────┘
                              容量满时，覆盖最旧消息
```

**特点**：
- 固定容量（默认1000条）
- FIFO（先进先出）
- 容量满时自动删除最旧消息
- O(1)时间复杂度的添加和删除

### 实现示例

```java
public class MessageBuffer {
    private final int capacity;
    private final CircularFifoQueue<MqttMessageDTO> buffer;
    
    public MessageBuffer(int capacity) {
        this.capacity = capacity;
        this.buffer = new CircularFifoQueue<>(capacity);
    }
    
    public synchronized void addMessage(MqttMessageDTO message) {
        buffer.add(message);  // 自动移除最旧的消息
    }
    
    public synchronized List<MqttMessageDTO> getRecentMessages(int limit) {
        return buffer.stream()
                     .skip(Math.max(0, buffer.size() - limit))
                     .collect(Collectors.toList());
    }
}
```

---

## WebSocket推送策略

### 推送模式

#### 1. 实时推送（默认）
每条消息到达后立即推送到前端。

**优点**：实时性强
**缺点**：高频消息可能导致性能问题

#### 2. 批量推送
累积一定数量或一定时间后批量推送。

```javascript
// 每100条消息或每500ms推送一次
if (messageQueue.length >= 100 || elapsed >= 500) {
    broadcastMessages(messageQueue);
    messageQueue.clear();
}
```

**优点**：减少推送频率，提升性能
**缺点**：实时性略差

#### 3. 客户端过滤
客户端设置过滤条件，服务端只推送符合条件的消息。

```json
{
  "type": "subscribe_filter",
  "filter": {
    "deviceId": "device_1",
    "topic": "iot/devices/+/data"
  }
}
```

**优点**：减少带宽占用
**缺点**：服务端需要维护过滤逻辑

---

## 性能优化

### 1. 消息过滤
- 在服务端过滤不需要的消息
- 减少推送的数据量

### 2. 批量推送
- 累积多条消息后一次性推送
- 减少WebSocket帧数量

### 3. 前端虚拟滚动
- 只渲染可见区域的消息
- 避免DOM节点过多导致卡顿

### 4. 消息压缩
- 对大量消息使用压缩算法
- 减少网络传输量

---

## 安全设计

### 1. 客户端ID隔离
订阅器使用独立的client-id，避免与发送设备冲突。

```yaml
simulator:
  subscriber:
    client-id: "simulator-subscriber"  # 独立ID
```

### 2. 主题权限
确保订阅器有权限订阅目标主题。

### 3. WebSocket认证 ⏳
未来可添加WebSocket认证机制：
- Token验证
- 会话管理
- 权限控制

---

## 配置设计

### application.yml配置

```yaml
simulator:
  subscriber:
    enabled: true                              # 是否启用订阅功能
    client-id: "simulator-subscriber"          # 订阅客户端ID
    default-topic: "iot/devices/+/data"       # 默认订阅主题（支持通配符）
    qos: 1                                     # 默认QoS
    buffer-size: 1000                          # 消息缓冲区大小
    auto-start: false                          # 启动时是否自动开始订阅
    batch-size: 50                             # 批量推送大小
    batch-interval: 500                        # 批量推送间隔（毫秒）
```

**配置说明**：
- `enabled`: 全局开关，关闭时不加载订阅模块
- `client-id`: MQTT客户端ID，必须唯一
- `default-topic`: 默认订阅主题，支持MQTT通配符（`+`、`#`）
- `qos`: QoS级别（0/1/2）
- `buffer-size`: 环形缓冲区容量
- `auto-start`: 是否随应用启动而自动开始订阅
- `batch-size`: 批量推送的消息数量阈值
- `batch-interval`: 批量推送的时间间隔

---

## 状态管理

### 订阅器状态

```java
public enum SubscriberStatus {
    STOPPED,       // 已停止
    STARTING,      // 启动中
    CONNECTED,     // 已连接
    SUBSCRIBING,   // 订阅中
    RUNNING,       // 运行中
    ERROR          // 错误
}
```

### 状态转换

```
STOPPED -> STARTING -> CONNECTED -> SUBSCRIBING -> RUNNING
                          ↓                          ↓
                        ERROR  <─────────────────── ERROR
```

---

## 错误处理

### 连接失败
- 自动重连（最多3次）
- 记录错误日志
- 通知前端

### 订阅失败
- 记录失败的主题
- 尝试重新订阅
- 提示用户检查权限

### 推送失败
- 缓存失败的消息
- 等待WebSocket重连后重发

---

## 扩展性

### 支持多种消息协议 ⏳
将订阅层抽象为通用接口，支持：
- MQTT
- AMQP（RabbitMQ）
- Kafka
- Redis Pub/Sub

### 支持消息持久化 ⏳
将消息持久化到数据库或文件：
- 长期存储
- 历史查询
- 数据分析

### 支持消息转发 ⏳
将订阅的消息转发到其他系统：
- 日志系统
- 监控系统
- 数据仓库

---

## 相关文档

- [功能概述](overview.md)
- [后端组件](backend-components.md)
- [前端组件](frontend-components.md)
- [实现任务](implementation-tasks.md)
