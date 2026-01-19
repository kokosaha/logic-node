# WebSocket API文档

## 基础信息

- **WebSocket URL**: `ws://localhost:8080/ws/simulator`
- **协议**: WebSocket
- **消息格式**: JSON

---

## 连接建立

### JavaScript示例

```javascript
const ws = new WebSocket('ws://localhost:8080/ws/simulator');

ws.onopen = () => {
  console.log('WebSocket连接成功');
};

ws.onmessage = (event) => {
  const message = JSON.parse(event.data);
  handleMessage(message);
};

ws.onerror = (error) => {
  console.error('WebSocket错误:', error);
};

ws.onclose = () => {
  console.log('WebSocket连接关闭');
};
```

---

## 消息类型

### 1. 设备状态更新

**类型**: `device_status`

**服务端 -> 客户端**

**消息格式**:
```json
{
  "type": "device_status",
  "timestamp": 1705823456789,
  "data": {
    "deviceId": "device_1",
    "status": "RUNNING",
    "sentCount": 100,
    "errorCount": 0,
    "lastSendTime": 1705823456789
  }
}
```

**字段说明**:
- `type` - 消息类型
- `timestamp` - 时间戳（毫秒）
- `data.deviceId` - 设备ID
- `data.status` - 设备状态（RUNNING/STOPPED/ERROR）
- `data.sentCount` - 发送次数
- `data.errorCount` - 错误次数
- `data.lastSendTime` - 最后发送时间

**触发时机**:
- 设备状态变化时
- 设备发送消息后
- 设备发生错误时

---

### 2. 设备消息

**类型**: `device_message`

**服务端 -> 客户端**

**消息格式**:
```json
{
  "type": "device_message",
  "timestamp": 1705823456789,
  "data": {
    "deviceId": "device_1",
    "protocol": "MQTT",
    "topic": "iot/devices/device_1/data",
    "message": "{\"deviceId\":\"device_1\",\"temperature\":25.5}",
    "success": true
  }
}
```

**字段说明**:
- `data.deviceId` - 设备ID
- `data.protocol` - 协议类型
- `data.topic` - MQTT主题（仅MQTT协议）
- `data.message` - 发送的消息内容
- `data.success` - 是否发送成功

**触发时机**:
- 设备成功发送消息时
- 设备发送消息失败时

---

### 3. 系统状态

**类型**: `system_status`

**服务端 -> 客户端**

**消息格式**:
```json
{
  "type": "system_status",
  "timestamp": 1705823456789,
  "data": {
    "totalDevices": 10,
    "runningDevices": 5,
    "stoppedDevices": 4,
    "errorDevices": 1,
    "totalSent": 10000,
    "totalErrors": 50,
    "messageRate": 10.5
  }
}
```

**字段说明**:
- `data.totalDevices` - 总设备数
- `data.runningDevices` - 运行中的设备数
- `data.stoppedDevices` - 已停止的设备数
- `data.errorDevices` - 错误状态的设备数
- `data.totalSent` - 总发送次数
- `data.totalErrors` - 总错误次数
- `data.messageRate` - 消息速率（消息/秒）

**推送频率**: 每5秒推送一次

---

### 4. 错误消息

**类型**: `error`

**服务端 -> 客户端**

**消息格式**:
```json
{
  "type": "error",
  "timestamp": 1705823456789,
  "data": {
    "deviceId": "device_1",
    "errorType": "CONNECTION_FAILED",
    "errorMessage": "无法连接到MQTT Broker",
    "details": "Connection refused: tcp://localhost:1883"
  }
}
```

**错误类型**:
- `CONNECTION_FAILED` - 连接失败
- `SEND_FAILED` - 发送失败
- `PROTOCOL_ERROR` - 协议错误
- `TIMEOUT` - 超时
- `UNKNOWN` - 未知错误

---

### 5. 心跳消息

**类型**: `ping` / `pong`

**双向**

**客户端 -> 服务端** (ping):
```json
{
  "type": "ping",
  "timestamp": 1705823456789
}
```

**服务端 -> 客户端** (pong):
```json
{
  "type": "pong",
  "timestamp": 1705823456789
}
```

**用途**: 保持连接活跃，检测连接状态

---

## 客户端订阅

### 订阅过滤

**客户端 -> 服务端**

**消息格式**:
```json
{
  "type": "subscribe",
  "data": {
    "deviceIds": ["device_1", "device_2"],
    "eventTypes": ["device_status", "device_message"]
  }
}
```

**字段说明**:
- `data.deviceIds` - 订阅的设备ID列表（空数组表示全部）
- `data.eventTypes` - 订阅的事件类型列表

**响应**:
```json
{
  "type": "subscribe_ack",
  "data": {
    "success": true,
    "message": "订阅成功"
  }
}
```

---

### 取消订阅

**客户端 -> 服务端**

**消息格式**:
```json
{
  "type": "unsubscribe",
  "data": {
    "deviceIds": ["device_1"]
  }
}
```

---

## 前端实现示例

### Vue 3 Composition API

```javascript
import { ref, onMounted, onUnmounted } from 'vue';

export function useWebSocket(url) {
  const ws = ref(null);
  const messages = ref([]);
  const connected = ref(false);
  
  const connect = () => {
    ws.value = new WebSocket(url);
    
    ws.value.onopen = () => {
      connected.value = true;
      console.log('WebSocket连接成功');
      
      // 发送心跳
      setInterval(() => {
        if (connected.value) {
          ws.value.send(JSON.stringify({
            type: 'ping',
            timestamp: Date.now()
          }));
        }
      }, 30000);
    };
    
    ws.value.onmessage = (event) => {
      const message = JSON.parse(event.data);
      messages.value.push(message);
      handleMessage(message);
    };
    
    ws.value.onerror = (error) => {
      console.error('WebSocket错误:', error);
    };
    
    ws.value.onclose = () => {
      connected.value = false;
      console.log('WebSocket连接关闭');
      
      // 自动重连
      setTimeout(() => {
        connect();
      }, 3000);
    };
  };
  
  const handleMessage = (message) => {
    switch (message.type) {
      case 'device_status':
        console.log('设备状态更新:', message.data);
        break;
      case 'device_message':
        console.log('设备消息:', message.data);
        break;
      case 'system_status':
        console.log('系统状态:', message.data);
        break;
      case 'error':
        console.error('错误消息:', message.data);
        break;
    }
  };
  
  const send = (data) => {
    if (ws.value && connected.value) {
      ws.value.send(JSON.stringify(data));
    }
  };
  
  const disconnect = () => {
    if (ws.value) {
      ws.value.close();
    }
  };
  
  onMounted(() => {
    connect();
  });
  
  onUnmounted(() => {
    disconnect();
  });
  
  return {
    connected,
    messages,
    send,
    disconnect
  };
}
```

---

### 使用示例

```vue
<template>
  <div>
    <div v-if="connected">WebSocket已连接</div>
    <div v-else>WebSocket未连接</div>
    
    <ul>
      <li v-for="msg in messages" :key="msg.timestamp">
        {{ msg.type }}: {{ JSON.stringify(msg.data) }}
      </li>
    </ul>
  </div>
</template>

<script setup>
import { useWebSocket } from '@/composables/useWebSocket';

const { connected, messages, send } = useWebSocket('ws://localhost:8080/ws/simulator');

// 订阅特定设备
send({
  type: 'subscribe',
  data: {
    deviceIds: ['device_1', 'device_2'],
    eventTypes: ['device_status', 'device_message']
  }
});
</script>
```

---

## 连接管理

### 心跳机制
- 客户端每30秒发送一次ping
- 服务端收到ping后回复pong
- 超过60秒未收到pong，认为连接断开

### 自动重连
- 连接断开后，3秒后自动重连
- 最多重连10次，之后停止

### 断线处理
- 保存未发送的消息
- 重连后重新订阅
- 补发未接收的状态更新

---

## 性能优化

### 消息批量推送
服务端可以批量推送多个消息，减少推送频率：

```json
{
  "type": "batch",
  "messages": [
    { "type": "device_status", "data": {...} },
    { "type": "device_status", "data": {...} },
    { "type": "device_status", "data": {...} }
  ]
}
```

### 消息压缩
对于大量消息，可以考虑使用压缩算法。

---

## 安全考虑

### 认证 ⏳
未来可以添加WebSocket认证：
- 在连接时传递token
- 使用Sec-WebSocket-Protocol进行身份验证

### 授权 ⏳
根据用户权限过滤推送的消息。

---

## 相关文档

- [REST API](rest-api.md)
- [MCP接口](mcp-api.md)
- [MQTT订阅层](../05-mqtt-subscriber/overview.md)
