# 模拟器配置文档

## simulator-config.json

**位置**: `backend/src/main/resources/config/simulator-config.json`

**作用**: 定义模拟器的运行参数和设备配置

---

## 配置文件结构

```json
{
  "deviceCount": 10,
  "deviceIdPattern": "device_{index}",
  "protocol": "mqtt",
  "mqtt": {
    "brokerUrl": "tcp://localhost:1883",
    "clientIdPrefix": "device_",
    "topic": "iot/devices/{deviceId}/data",
    "qos": 1,
    "cleanSession": true,
    "keepAliveInterval": 60
  },
  "dataGeneration": {
    "type": "template",
    "template": "{\"deviceId\":\"${deviceId}\",\"timestamp\":${timestamp},\"temperature\":${random},\"humidity\":${random}}"
  },
  "sendStrategy": {
    "type": "fixed_interval",
    "interval": 5000
  }
}
```

---

## 配置字段说明

### 基础配置

#### deviceCount
- **类型**: Integer
- **说明**: 要创建的设备数量
- **默认值**: 10
- **范围**: 1-10000
- **示例**: `10`

#### deviceIdPattern
- **类型**: String
- **说明**: 设备ID生成模式，`{index}` 会被替换为设备序号
- **默认值**: `"device_{index}"`
- **示例**: 
  - `"device_{index}"` → device_1, device_2, ...
  - `"sensor_{index}"` → sensor_1, sensor_2, ...

#### protocol
- **类型**: String
- **说明**: 通信协议类型
- **可选值**: `"mqtt"`, `"socket_tcp"`
- **默认值**: `"mqtt"`

---

### MQTT配置 (mqtt)

#### brokerUrl
- **类型**: String
- **说明**: MQTT Broker地址
- **格式**: `tcp://host:port` 或 `ssl://host:port`
- **示例**: 
  - `"tcp://localhost:1883"`
  - `"tcp://broker.emqx.io:1883"`
  - `"ssl://localhost:8883"`

#### clientIdPrefix
- **类型**: String
- **说明**: MQTT客户端ID前缀
- **默认值**: `"device_"`
- **说明**: 完整的client-id为 `{clientIdPrefix}{deviceId}`

#### topic
- **类型**: String
- **说明**: MQTT发布主题，`{deviceId}` 会被替换为实际设备ID
- **默认值**: `"iot/devices/{deviceId}/data"`
- **示例**:
  - `"iot/devices/{deviceId}/data"` → iot/devices/device_1/data
  - `"sensors/{deviceId}/telemetry"` → sensors/device_1/telemetry

#### qos
- **类型**: Integer
- **说明**: QoS级别
- **可选值**: `0`, `1`, `2`
- **默认值**: `1`
- **说明**:
  - 0: 最多一次
  - 1: 至少一次
  - 2: 恰好一次

#### cleanSession
- **类型**: Boolean
- **说明**: 是否使用Clean Session
- **默认值**: `true`

#### keepAliveInterval
- **类型**: Integer
- **说明**: 心跳间隔（秒）
- **默认值**: `60`

---

### 数据生成配置 (dataGeneration)

#### type
- **类型**: String
- **说明**: 数据生成器类型
- **可选值**: `"template"`, `"json_schema"`, `"config"`
- **默认值**: `"template"`

#### template (type=template时)
- **类型**: String
- **说明**: 数据模板，支持变量替换
- **支持的变量**:
  - `${deviceId}` - 设备ID
  - `${timestamp}` - Unix时间戳（毫秒）
  - `${datetime}` - ISO 8601日期时间
  - `${random}` - 随机数（0-100）
  - `${uuid}` - UUID

**示例**:
```json
{
  "type": "template",
  "template": "{\"deviceId\":\"${deviceId}\",\"temperature\":${random},\"timestamp\":${timestamp}}"
}
```

**生成结果**:
```json
{"deviceId":"device_1","temperature":42,"timestamp":1705823456789}
```

---

### 发送策略配置 (sendStrategy)

#### type
- **类型**: String
- **说明**: 发送策略类型
- **可选值**: `"fixed_interval"`, `"random_interval"`, `"scheduled"`
- **默认值**: `"fixed_interval"`

#### interval (type=fixed_interval时)
- **类型**: Integer
- **说明**: 发送间隔（毫秒）
- **默认值**: `5000`
- **示例**: `5000` 表示每5秒发送一次

#### minInterval, maxInterval (type=random_interval时)
- **类型**: Integer
- **说明**: 随机间隔的最小值和最大值（毫秒）
- **示例**:
```json
{
  "type": "random_interval",
  "minInterval": 1000,
  "maxInterval": 10000
}
```

#### cron (type=scheduled时)
- **类型**: String
- **说明**: Cron表达式
- **格式**: 标准Cron表达式
- **示例**:
```json
{
  "type": "scheduled",
  "cron": "0/5 * * * * ?"
}
```
表示每5秒执行一次

---

## 完整配置示例

### 示例1: 基础MQTT模拟
```json
{
  "deviceCount": 10,
  "deviceIdPattern": "device_{index}",
  "protocol": "mqtt",
  "mqtt": {
    "brokerUrl": "tcp://localhost:1883",
    "clientIdPrefix": "device_",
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

### 示例2: 温湿度传感器模拟
```json
{
  "deviceCount": 50,
  "deviceIdPattern": "sensor_{index}",
  "protocol": "mqtt",
  "mqtt": {
    "brokerUrl": "tcp://localhost:1883",
    "topic": "home/sensors/{deviceId}/data",
    "qos": 1
  },
  "dataGeneration": {
    "type": "template",
    "template": "{\"sensorId\":\"${deviceId}\",\"temperature\":${random},\"humidity\":${random},\"timestamp\":${timestamp}}"
  },
  "sendStrategy": {
    "type": "random_interval",
    "minInterval": 3000,
    "maxInterval": 10000
  }
}
```

### 示例3: 车辆定位模拟
```json
{
  "deviceCount": 100,
  "deviceIdPattern": "vehicle_{index}",
  "protocol": "mqtt",
  "mqtt": {
    "brokerUrl": "tcp://localhost:1883",
    "topic": "vehicles/{deviceId}/location",
    "qos": 2
  },
  "dataGeneration": {
    "type": "template",
    "template": "{\"vehicleId\":\"${deviceId}\",\"latitude\":${random},\"longitude\":${random},\"speed\":${random},\"timestamp\":\"${datetime}\"}"
  },
  "sendStrategy": {
    "type": "fixed_interval",
    "interval": 1000
  }
}
```

---

## 环境变量支持

配置文件中的某些字段可以通过环境变量覆盖：

```bash
# 设置环境变量
export MQTT_BROKER_URL=tcp://192.168.1.100:1883
export DEVICE_COUNT=100
```

在application.yml中引用：
```yaml
simulator:
  mqtt:
    broker-url: ${MQTT_BROKER_URL:tcp://localhost:1883}
  device-count: ${DEVICE_COUNT:10}
```

---

## 配置验证

### 必需字段
- `deviceCount`
- `protocol`
- `mqtt.brokerUrl` (当protocol为mqtt时)
- `dataGeneration.type`
- `sendStrategy.type`

### 验证规则
- deviceCount: 1 ≤ deviceCount ≤ 10000
- qos: 0, 1, 或 2
- interval: > 0
- brokerUrl: 必须是有效的URL格式

---

## 相关文档

- [设备模板配置](device-template.md)
- [应用配置](application-yml.md)
- [数据生成器文档](../02-backend/core-interfaces.md#datagenerator接口)
- [发送策略文档](../02-backend/core-interfaces.md#sendstrategy接口)
