# REST API文档

## 基础信息

- **Base URL**: `http://localhost:8080/api`
- **Content-Type**: `application/json`
- **响应格式**: JSON

---

## 响应格式

### 成功响应
```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    // 具体数据
  }
}
```

### 错误响应
```json
{
  "success": false,
  "message": "错误描述",
  "error": "详细错误信息"
}
```

---

## API端点列表

### 1. 配置管理

#### 加载配置
**端点**: `POST /api/simulator/load-config`

**描述**: 加载配置文件或应用配置参数

**请求参数**（可选）:
```json
{
  "deviceCount": 10,
  "deviceIdPattern": "device_{index}",
  "brokerUrl": "tcp://localhost:1883",
  "topic": "iot/devices/{deviceId}/data",
  "qos": 1,
  "template": "{\"deviceId\":\"${deviceId}\",\"temperature\":${random}}",
  "interval": 5000
}
```

**响应示例**:
```json
{
  "success": true,
  "message": "配置加载成功",
  "data": {
    "loadedDeviceCount": 10
  }
}
```

**状态码**:
- `200` - 成功
- `400` - 请求参数错误
- `500` - 服务器错误

---

### 2. 设备控制

#### 启动所有设备
**端点**: `POST /api/simulator/start-all`

**描述**: 启动所有已配置的设备

**请求参数**: 无

**响应示例**:
```json
{
  "success": true,
  "message": "所有设备启动成功",
  "data": {
    "startedDeviceCount": 10
  }
}
```

---

#### 停止所有设备
**端点**: `POST /api/simulator/stop-all`

**描述**: 停止所有运行中的设备

**请求参数**: 无

**响应示例**:
```json
{
  "success": true,
  "message": "所有设备已停止",
  "data": {
    "stoppedDeviceCount": 10
  }
}
```

---

#### 启动单个设备
**端点**: `POST /api/simulator/devices/{deviceId}/start`

**描述**: 启动指定设备

**路径参数**:
- `deviceId` (string) - 设备ID

**响应示例**:
```json
{
  "success": true,
  "message": "设备 device_1 启动成功"
}
```

**状态码**:
- `200` - 成功
- `404` - 设备不存在
- `500` - 服务器错误

---

#### 停止单个设备
**端点**: `POST /api/simulator/devices/{deviceId}/stop`

**描述**: 停止指定设备

**路径参数**:
- `deviceId` (string) - 设备ID

**响应示例**:
```json
{
  "success": true,
  "message": "设备 device_1 已停止"
}
```

---

### 3. 状态查询

#### 获取模拟器状态
**端点**: `GET /api/simulator/status`

**描述**: 获取模拟器整体运行状态和统计信息

**请求参数**: 无

**响应示例**:
```json
{
  "success": true,
  "data": {
    "totalDevices": 10,
    "runningDevices": 5,
    "stoppedDevices": 4,
    "errorDevices": 1,
    "totalSent": 10000,
    "totalErrors": 50,
    "successRate": 99.5
  }
}
```

**字段说明**:
- `totalDevices` - 总设备数
- `runningDevices` - 运行中的设备数
- `stoppedDevices` - 已停止的设备数
- `errorDevices` - 错误状态的设备数
- `totalSent` - 总发送次数
- `totalErrors` - 总错误次数
- `successRate` - 成功率（百分比）

---

#### 获取设备列表
**端点**: `GET /api/simulator/devices`

**描述**: 获取所有设备的详细信息

**请求参数**: 无

**响应示例**:
```json
{
  "success": true,
  "data": {
    "devices": [
      {
        "deviceId": "device_1",
        "protocol": "MQTT",
        "status": "RUNNING",
        "sentCount": 100,
        "errorCount": 0,
        "lastSendTime": 1705823456789
      },
      {
        "deviceId": "device_2",
        "protocol": "MQTT",
        "status": "STOPPED",
        "sentCount": 50,
        "errorCount": 2,
        "lastSendTime": 1705823450000
      }
    ]
  }
}
```

**设备状态枚举**:
- `CREATED` - 已创建
- `CONNECTING` - 连接中
- `RUNNING` - 运行中
- `STOPPED` - 已停止
- `ERROR` - 错误

---

#### 获取单个设备详情
**端点**: `GET /api/simulator/devices/{deviceId}`

**描述**: 获取指定设备的详细信息

**路径参数**:
- `deviceId` (string) - 设备ID

**响应示例**:
```json
{
  "success": true,
  "data": {
    "deviceId": "device_1",
    "protocol": "MQTT",
    "status": "RUNNING",
    "config": {
      "brokerUrl": "tcp://localhost:1883",
      "topic": "iot/devices/device_1/data",
      "qos": 1
    },
    "sentCount": 100,
    "errorCount": 0,
    "lastSendTime": 1705823456789,
    "lastSendData": "{\"deviceId\":\"device_1\",\"temperature\":25.5}"
  }
}
```

---

### 4. 健康检查

#### 健康检查端点
**端点**: `GET /actuator/health`

**描述**: Spring Boot Actuator健康检查端点

**响应示例**:
```json
{
  "status": "UP"
}
```

**状态枚举**:
- `UP` - 服务正常
- `DOWN` - 服务异常

---

## 错误码说明

| HTTP状态码 | 说明 |
|-----------|------|
| 200 | 请求成功 |
| 400 | 请求参数错误 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |
| 503 | 服务不可用 |

---

## 使用示例

### JavaScript (Axios)

```javascript
import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000
});

// 加载配置
async function loadConfig() {
  const response = await api.post('/simulator/load-config', {
    deviceCount: 10,
    brokerUrl: 'tcp://localhost:1883'
  });
  console.log(response.data);
}

// 获取设备列表
async function getDevices() {
  const response = await api.get('/simulator/devices');
  console.log(response.data.data.devices);
}

// 启动设备
async function startDevice(deviceId) {
  const response = await api.post(`/simulator/devices/${deviceId}/start`);
  console.log(response.data.message);
}
```

---

### cURL

```bash
# 加载配置
curl -X POST http://localhost:8080/api/simulator/load-config \
  -H "Content-Type: application/json" \
  -d '{"deviceCount":10,"brokerUrl":"tcp://localhost:1883"}'

# 启动所有设备
curl -X POST http://localhost:8080/api/simulator/start-all

# 获取设备列表
curl -X GET http://localhost:8080/api/simulator/devices

# 获取模拟器状态
curl -X GET http://localhost:8080/api/simulator/status
```

---

## 跨域配置

后端已配置CORS，允许前端跨域访问：

```java
@Configuration
public class CorsConfig {
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOrigin("http://localhost:5173");
        config.addAllowedMethod("*");
        config.addAllowedHeader("*");
        return new CorsFilter(new UrlBasedCorsConfigurationSource());
    }
}
```

---

## API版本管理

当前版本: **v1**

未来可能引入版本前缀：`/api/v1/simulator/...`

---

## 相关文档

- [WebSocket API](websocket-api.md)
- [MCP接口](mcp-api.md)
- [前端API服务](../03-frontend/project-structure.md#services---服务层)
