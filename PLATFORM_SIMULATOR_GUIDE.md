# 平台模拟器使用指南

## 📋 功能概述

平台模拟器是MQTT客户端模拟器的**订阅和验证**功能模块，用于模拟物联网平台接收设备上报的消息并进行验证。

### 核心功能

1. **多订阅客户端管理**：支持创建多个订阅客户端实例，模拟多个平台或平台集群
2. **多Topic订阅**：每个订阅客户端可以订阅多个topic（支持MQTT通配符 `+` 和 `#`）
3. **消息Schema验证**：基于JSON Schema验证接收到的消息是否符合规范
4. **实时消息监控**：通过WebSocket实时查看接收到的消息和验证结果
5. **消息过滤和导出**：多维度过滤消息，支持导出为JSON或CSV格式

---

## 🚀 快速开始

### 1. 启动应用

**启动后端**：
```bash
cd backend
mvn spring-boot:run
```

**启动前端**：
```bash
cd frontend
npm install  # 首次运行需要安装依赖
npm run dev
```

访问：`http://localhost:5173`

### 2. 启动MQTT Broker（需要）

订阅客户端需要连接到MQTT Broker，推荐使用Mosquitto：

```bash
# macOS
brew install mosquitto
brew services start mosquitto

# 或使用Docker
docker run -d -p 1883:1883 -p 9001:9001 eclipse-mosquitto
```

默认地址：`tcp://localhost:1883`

---

## 📖 使用教程

### 第一步：创建订阅客户端

1. 点击左侧菜单"平台模拟器" → "订阅客户端"
2. 点击"新建订阅客户端"按钮
3. 填写配置：
   - **基本信息**：
     - 客户端名称：`平台1`
     - 描述：`模拟主平台接收设备数据`
   - **MQTT连接配置**：
     - Broker地址：`tcp://localhost:1883`
     - 客户端ID：`platform-subscriber-1`（自动生成）
     - 用户名/密码：可选
   - **订阅主题**：
     - 主题：`iot/devices/+/data`（使用通配符订阅所有设备）
     - QoS：`1`
     - 点击"添加主题"可添加更多主题
4. 勾选"自动启动"
5. 点击"创建"

### 第二步：配置验证规则（可选）

1. 点击左侧菜单"平台模拟器" → "验证规则"
2. 点击"新建验证规则"或"使用模板"
3. 选择模板（如"设备数据模板"）或自定义：
   ```json
   {
     "type": "object",
     "properties": {
       "deviceId": { "type": "string" },
       "timestamp": { "type": "integer" },
       "data": {
         "type": "object",
         "properties": {
           "temperature": { "type": "number", "minimum": -50, "maximum": 100 },
           "humidity": { "type": "number", "minimum": 0, "maximum": 100 }
         },
         "required": ["temperature", "humidity"]
       }
     },
     "required": ["deviceId", "timestamp", "data"]
   }
   ```
4. 点击"测试规则"验证Schema是否正确
5. 点击"创建"

### 第三步：关联规则到订阅客户端

1. 在"订阅客户端管理"页面，点击某个客户端的"详情"
2. 在订阅主题列表中，为每个主题关联验证规则
3. 或者在创建订阅客户端时直接在主题配置中关联规则

### 第四步：启动设备模拟器发送消息

1. 点击左侧菜单"设备模拟器" → "配置管理"
2. 加载设备配置或自定义配置
3. 点击"启动所有设备"
4. 设备开始向MQTT Broker发送消息

### 第五步：监控消息

1. 点击左侧菜单"平台模拟器" → "消息监控"
2. 选择订阅客户端
3. 实时查看接收到的消息
4. 使用过滤器：
   - 按主题过滤：`iot/devices/device_1/data`
   - 按验证状态过滤：选择"验证失败"查看有问题的消息
5. 点击"展开"查看消息详情和验证错误
6. 点击"导出"保存消息记录

---

## 🎯 典型使用场景

### 场景1：开发调试

**目标**：验证设备发送的消息格式是否正确

1. 创建订阅客户端订阅开发环境的topic
2. 配置对应的JSON Schema验证规则
3. 启动设备模拟器发送测试数据
4. 在消息监控页面查看验证结果
5. 如果验证失败，查看详细错误信息并修改设备数据格式

### 场景2：压力测试

**目标**：测试平台接收消息的性能

1. 创建订阅客户端订阅所有设备topic（使用通配符）
2. 启动多个设备模拟器（如100个设备）
3. 在消息监控页面查看：
   - 消息接收速率
   - 验证通过率
   - 缓冲区使用率
4. 分析性能瓶颈

### 场景3：消息质量监控

**目标**：持续监控设备数据质量

1. 为不同类型的topic配置不同的验证规则
2. 订阅所有业务topic
3. 定期导出验证失败的消息进行分析
4. 优化验证规则或通知设备端修复问题

---

## 📊 功能说明

### 订阅客户端管理页面

**功能列表**：
- ✅ 创建订阅客户端（名称、描述、MQTT配置）
- ✅ 配置订阅主题（支持多个topic和通配符）
- ✅ 启动/停止订阅客户端
- ✅ 查看客户端详情（配置、统计、订阅列表）
- ✅ 动态添加/删除订阅主题
- ✅ 实时统计信息（总消息、验证通过/失败、消息速率）
- ✅ 批量导入/导出配置（开发中）

**统计指标**：
- 订阅客户端总数
- 运行中客户端数量
- 每个客户端的消息统计

### 消息监控页面

**功能列表**：
- ✅ 选择订阅客户端查看消息
- ✅ 实时接收并显示消息（WebSocket）
- ✅ 多维度过滤：
  - 按主题过滤
  - 按设备ID过滤
  - 按验证状态过滤
  - 按内容关键字过滤
- ✅ 消息详情展示：
  - JSON格式化
  - 验证结果和错误详情
  - 元数据（时间、QoS、Retained等）
- ✅ 操作功能：
  - 暂停/继续接收
  - 清空消息列表
  - 导出消息（JSON/CSV）
  - 复制消息内容
  - 自动滚动开关

**统计指标**：
- 总消息数
- 验证失败消息数
- 缓冲区使用率
- 接收状态

### 验证规则配置页面

**功能列表**：
- ✅ 创建/编辑/删除验证规则
- ✅ JSON Schema编辑器
- ✅ 规则测试功能（输入示例消息测试）
- ✅ Schema模板库（4个预设模板）
- ✅ 快速启用/禁用规则
- ✅ 关联主题到验证规则
- ✅ JSON Schema帮助文档链接

**Schema模板**：
1. 设备数据模板（温度、湿度）
2. 设备状态模板（online/offline/fault）
3. 设备告警模板（告警类型、级别）
4. 自定义空白模板

---

## 🔌 WebSocket连接

### 连接地址
```
ws://localhost:8080/ws/messages
```

### 消息类型

**客户端发送**：
```json
{
  "type": "subscribe",
  "subscriberId": "subscriber-xxx"
}
```

**服务端推送**：
```json
{
  "type": "mqtt_message",
  "data": {
    "messageId": "msg-uuid",
    "subscriberId": "subscriber-xxx",
    "topic": "iot/devices/device_1/data",
    "payload": "{...}",
    "qos": 1,
    "timestamp": 1705823456789,
    "validationResult": {
      "isValid": true,
      "errors": []
    }
  }
}
```

### 连接状态

应用会自动连接WebSocket，连接状态显示在页面右上角：
- 🟢 "WebSocket已连接"：正常
- 🔵 "WebSocket未连接"：断开（会自动重连）

---

## 🛠️ REST API端点

### 订阅客户端管理

```bash
POST   /api/subscribers                     # 创建订阅客户端
GET    /api/subscribers                     # 获取所有订阅客户端
GET    /api/subscribers/{id}                # 获取客户端详情
PUT    /api/subscribers/{id}                # 更新客户端配置
DELETE /api/subscribers/{id}                # 删除订阅客户端
POST   /api/subscribers/{id}/start          # 启动客户端
POST   /api/subscribers/{id}/stop           # 停止客户端
PUT    /api/subscribers/{id}/topics         # 更新订阅主题
POST   /api/subscribers/{id}/topics         # 订阅新主题
DELETE /api/subscribers/{id}/topics/{topic} # 取消订阅
GET    /api/subscribers/{id}/statistics     # 获取统计信息
```

### 验证规则管理

```bash
POST   /api/validation/rules            # 创建验证规则
GET    /api/validation/rules            # 获取所有规则
GET    /api/validation/rules/{id}       # 获取规则详情
PUT    /api/validation/rules/{id}       # 更新规则
DELETE /api/validation/rules/{id}       # 删除规则
POST   /api/validation/rules/{id}/test  # 测试规则
GET    /api/validation/statistics       # 获取验证统计
```

### 消息查询

```bash
GET    /api/messages                    # 获取消息历史（支持过滤）
GET    /api/messages/{id}               # 获取消息详情
GET    /api/messages/invalid            # 获取验证失败的消息
DELETE /api/messages                    # 清空消息缓冲区
GET    /api/messages/stats              # 获取缓冲区统计
```

---

## 💡 高级技巧

### 1. 使用MQTT通配符

**单层通配符 `+`**：
```
iot/devices/+/data  # 匹配: iot/devices/device_1/data
                    #       iot/devices/device_2/data
```

**多层通配符 `#`**：
```
iot/devices/#       # 匹配: iot/devices/device_1/data
                    #       iot/devices/device_1/status
                    #       iot/devices/device_2/alarm
```

### 2. JSON Schema验证技巧

**数值范围验证**：
```json
{
  "properties": {
    "temperature": {
      "type": "number",
      "minimum": -50,
      "maximum": 100
    }
  }
}
```

**枚举值验证**：
```json
{
  "properties": {
    "status": {
      "type": "string",
      "enum": ["online", "offline", "fault"]
    }
  }
}
```

**字符串模式验证**：
```json
{
  "properties": {
    "deviceId": {
      "type": "string",
      "pattern": "^device_[0-9]+$"
    }
  }
}
```

### 3. 消息过滤组合

在消息监控页面，可以组合多个过滤条件：

```
主题: iot/devices/+/data
设备ID: device_1
验证状态: 验证失败
内容包含: temperature
```

这样可以精确定位到设备1在数据主题上发送的包含temperature字段但验证失败的消息。

---

## 🐛 常见问题

### Q1: 订阅客户端无法连接？

**检查清单**：
1. MQTT Broker是否正常运行？
   ```bash
   telnet localhost 1883
   ```
2. Broker地址是否正确？格式：`tcp://host:port`
3. 如果需要认证，用户名密码是否正确？
4. 查看后端日志是否有错误信息

### Q2: 没有收到消息？

**检查清单**：
1. 订阅客户端是否已启动？（状态显示"已连接"）
2. 订阅的topic是否正确？是否使用了通配符？
3. 设备模拟器是否正常发送？（查看设备监控页面）
4. WebSocket是否已连接？（右上角状态）
5. 是否点击了"暂停"按钮？

### Q3: 所有消息都显示验证失败？

**检查清单**：
1. 验证规则是否正确？使用"测试规则"功能验证
2. 设备发送的消息格式是否符合Schema？
3. Schema中的required字段是否都包含？
4. 数据类型是否匹配？（如：字符串 vs 数字）
5. 是否启用了严格模式？（额外字段会导致失败）

### Q4: 消息缓冲区满了怎么办？

消息缓冲区默认容量1000条，满了会自动覆盖最早的消息。

**解决方案**：
1. 定期清空不需要的消息
2. 导出重要消息后清空
3. 在创建订阅客户端时增大`messageBufferSize`

---

## 📈 性能建议

### 1. 订阅客户端数量

- **开发环境**：1-3个订阅客户端足够
- **测试环境**：可创建5-10个模拟多平台场景
- **注意**：每个订阅客户端会占用一个MQTT连接

### 2. 订阅主题数量

- **推荐**：每个订阅客户端订阅3-10个topic
- **使用通配符**：减少订阅数量（如：`iot/devices/+/data`）
- **避免**：订阅过多细粒度topic（如：每个设备一个topic）

### 3. 消息验证

- **启用缓存**：验证引擎会自动缓存Schema，提高性能
- **异步验证**：验证不会阻塞消息接收
- **选择性验证**：只对重要topic配置验证规则

### 4. 前端性能

- **消息过滤**：及时使用过滤器减少显示的消息数量
- **定期清空**：清空不需要的历史消息
- **暂停接收**：在分析消息时暂停接收新消息

---

## 🔐 配置示例

### 完整订阅客户端配置

```json
{
  "name": "主平台订阅客户端",
  "description": "模拟主平台接收所有设备上报数据",
  "connection": {
    "brokerUrl": "tcp://localhost:1883",
    "clientId": "platform-subscriber-1",
    "username": "",
    "password": "",
    "cleanSession": true,
    "keepAliveInterval": 60,
    "connectionTimeout": 30
  },
  "topics": [
    {
      "topic": "iot/devices/+/data",
      "qos": 1,
      "description": "设备数据上报",
      "validationRuleId": "rule-device-data"
    },
    {
      "topic": "iot/devices/+/status",
      "qos": 1,
      "description": "设备状态上报",
      "validationRuleId": "rule-device-status"
    }
  ],
  "autoStart": true,
  "messageBufferSize": 2000,
  "enableMetrics": true
}
```

### 完整验证规则配置

```json
{
  "ruleId": "rule-device-data",
  "name": "设备数据验证规则",
  "description": "验证设备上报的温湿度数据",
  "type": "JSON_SCHEMA",
  "schemaDefinition": "{\"type\":\"object\",\"properties\":{\"deviceId\":{\"type\":\"string\"},\"timestamp\":{\"type\":\"integer\"},\"data\":{\"type\":\"object\",\"properties\":{\"temperature\":{\"type\":\"number\",\"minimum\":-50,\"maximum\":100},\"humidity\":{\"type\":\"number\",\"minimum\":0,\"maximum\":100}},\"required\":[\"temperature\",\"humidity\"]}},\"required\":[\"deviceId\",\"timestamp\",\"data\"]}",
  "strictMode": true,
  "enabled": true
}
```

---

## 📚 参考资料

- [JSON Schema官方文档](https://json-schema.org/)
- [MQTT协议文档](https://mqtt.org/)
- [Eclipse Paho MQTT客户端](https://www.eclipse.org/paho/)
- [Element Plus组件库](https://element-plus.org/)

---

## 🎉 总结

平台模拟器提供了完整的**接收、验证、监控**能力，配合设备模拟器的**发送**能力，形成完整的物联网消息流闭环，可用于：

- ✅ 开发调试
- ✅ 消息格式验证
- ✅ 压力测试
- ✅ 质量监控
- ✅ 问题排查

**下一步功能**（P1）：
- 指令下发：模拟平台向设备下发指令
- 自动响应：接收消息后自动回复
- 统计分析：图表展示消息趋势

**反馈和问题**：如有问题或建议，请提交Issue。
