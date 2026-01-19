# 消息监控调试指南

## 问题：消息监控页面没有收到消息

### 立即检查清单

请按顺序执行以下检查，并将结果告诉我：

#### 1. 打开浏览器控制台（F12）

查看Console标签，回答以下问题：

**Q1: 是否看到页面加载日志？**
```
应该看到：
🚀 消息监控页面加载
🔌 WebSocket未连接，开始连接... (或 ✅ WebSocket已连接)
📋 订阅客户端列表数量: X
```

**Q2: WebSocket是否成功连接？**
```
应该看到：
✅ WebSocket已连接
或
📨 WebSocket收到消息: {type: "connection_established", ...}
```

**Q3: 是否成功订阅了订阅客户端？**
```
应该看到：
🔄 切换订阅客户端: subscriber-xxx
📡 WebSocket订阅: subscriber-xxx
```

**Q4: 是否收到任何WebSocket消息？**
```
检查是否有：
📨 WebSocket收到消息: {...}
```

#### 2. 检查Network标签

1. 打开浏览器 Network 标签
2. 过滤类型选择 "WS" (WebSocket)
3. 查找 `ws://localhost:8080/ws/messages`

**Q5: WebSocket连接状态是什么？**
- [ ] 101 Switching Protocols (成功)
- [ ] 其他状态码
- [ ] 没有找到WebSocket连接

**Q6: 点击WebSocket连接，查看Messages标签**
- 是否看到发送的消息？（subscribe消息）
- 是否收到任何消息？（mqtt_message消息）

#### 3. 检查订阅客户端状态

在"平台模拟器" → "订阅客户端"页面检查：

**Q7: 订阅客户端状态**
- [ ] 显示"已连接"（绿色图标）
- [ ] 显示"未连接"（灰色图标）
- [ ] 订阅主题数量显示 > 0

**Q8: 订阅的主题是什么？**
（在详情中查看）

#### 4. 检查设备发送状态

在"设备模拟器" → "设备监控"页面检查：

**Q9: 设备状态**
- [ ] 设备显示"运行中"
- [ ] 发送计数 > 0
- [ ] 设备topic是: `iot/devices/device_X/data`

#### 5. 测试设备和订阅是否匹配

**Q10: Topic是否匹配？**

设备发送topic: `iot/devices/{deviceId}/data`
订阅客户端订阅: `iot/devices/+/data` ✅ (通配符匹配)

或者：
订阅客户端订阅: `iot/devices/device_0/data` ✅ (精确匹配)

如果不匹配则收不到消息！

---

## 最可能的3个原因

### 原因1: WebSocket没有订阅到正确的subscriberId

**症状**: 控制台显示订阅了，但后端没有session

**解决**: 
1. 刷新页面（Ctrl+Shift+R 硬刷新）
2. 重新选择订阅客户端

### 原因2: 订阅客户端未连接到MQTT Broker

**症状**: 订阅客户端状态显示"未连接"

**解决**:
1. 点击"启动"按钮启动订阅客户端
2. 检查MQTT Broker是否运行: `docker ps | grep mosquitto`

### 原因3: Topic不匹配

**症状**: 设备在发送，订阅客户端已连接，但就是没消息

**解决**:
1. 确认设备topic: `iot/devices/device_0/data`
2. 确认订阅topic: `iot/devices/+/data` (包含通配符)
3. 如果订阅的是 `test/+`，设备发送 `iot/devices/+/data` 则不匹配！

---

## 快速测试命令

### 测试1: 手动发送MQTT消息测试订阅

```bash
# 安装mosquitto客户端
brew install mosquitto

# 发送测试消息
mosquitto_pub -t "iot/devices/test_device/data" -m '{"deviceId":"test","timestamp":123456,"data":{"temp":25}}'
```

如果订阅客户端订阅了 `iot/devices/+/data`，应该能收到这条消息。

### 测试2: 检查后端是否收到消息

查看后端日志（运行mvn spring-boot:run的终端），应该看到：
```
消息路由完成: subscriberId=subscriber-xxx, topic=iot/devices/test_device/data
```

### 测试3: 检查WebSocket Session

后端日志应该显示：
```
WebSocket订阅: sessionId=xxx, subscriberId=subscriber-xxx
广播消息: subscriberId=subscriber-xxx, sessions=1
```

如果 `sessions=0`，说明前端没有成功订阅！

---

## 请回答上面的10个问题

特别是 Q1-Q4 和 Q9-Q10，这样我可以准确定位问题！
