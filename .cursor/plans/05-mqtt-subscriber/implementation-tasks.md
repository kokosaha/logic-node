# MQTT订阅层 - 实现任务清单

## 后端开发任务

### 1. 核心组件实现

- [ ] **MqttSubscriber 订阅客户端**
  - 创建独立的MQTT客户端
  - 实现订阅/取消订阅功能
  - 实现消息接收回调
  - 添加连接管理和错误处理
  - 支持通配符主题订阅

- [ ] **MessageBuffer 消息缓冲区**
  - 实现环形队列（CircularFifoQueue）
  - 线程安全的消息读写
  - 实现消息查询和过滤
  - 实现统计功能（消息数、速率等）

- [ ] **MessageWebSocketHandler WebSocket处理器**
  - 实现WebSocket连接管理
  - 实现消息推送逻辑
  - 支持客户端过滤订阅
  - 实现心跳机制

- [ ] **SubscriberController REST API**
  - POST /api/subscriber/start - 启动订阅
  - POST /api/subscriber/stop - 停止订阅
  - POST /api/subscriber/topics - 订阅主题
  - DELETE /api/subscriber/topics/{topic} - 取消订阅
  - GET /api/subscriber/status - 获取状态
  - GET /api/subscriber/messages - 获取消息历史
  - DELETE /api/subscriber/messages - 清空消息
  - GET /api/subscriber/stats - 获取统计信息

### 2. 数据模型

- [ ] **MqttMessageDTO**
  - 定义消息数据结构
  - 实现Builder模式
  - 添加设备ID解析逻辑

- [ ] **SubscriberStatus**
  - 定义订阅器状态枚举
  - 实现状态转换逻辑

- [ ] **MessageStats**
  - 定义统计信息数据结构
  - 实现统计计算逻辑

### 3. 配置

- [ ] **SubscriberProperties**
  - 定义配置属性类
  - 添加到application.yml
  - 实现配置验证

- [ ] **WebSocketConfig**
  - 配置WebSocket端点
  - 配置CORS
  - 配置消息大小限制

### 4. 测试

- [ ] **单元测试**
  - MqttSubscriber测试
  - MessageBuffer测试
  - MessageWebSocketHandler测试
  - SubscriberController测试

- [ ] **集成测试**
  - 启动EMQX Broker
  - 测试订阅和接收消息
  - 测试WebSocket推送
  - 测试过滤功能

---

## 前端开发任务

### 1. 页面开发

- [ ] **MessageMonitorPage 消息监控页面**
  - 创建页面组件
  - 实现订阅配置区
  - 实现统计信息区
  - 实现过滤器区
  - 实现消息列表区
  - 实现操作按钮区

### 2. 可复用组件

- [ ] **MessageList 消息列表组件**
  - 实现虚拟滚动
  - 实现消息展开/折叠
  - 实现消息操作（复制、详情）

- [ ] **MessageFilter 过滤组件**
  - 主题过滤
  - 设备ID过滤
  - 时间范围过滤
  - 内容搜索

- [ ] **MessageStats 统计组件**
  - 总消息数统计
  - 消息速率统计
  - 主题分布统计
  - 设备分布统计

- [ ] **MessageDetail 消息详情弹窗**
  - JSON格式化显示
  - 语法高亮
  - 字段展开/折叠

### 3. 服务层

- [ ] **messageWebSocket.js WebSocket服务**
  - 实现WebSocket连接管理
  - 实现消息接收和分发
  - 实现自动重连
  - 实现心跳机制

- [ ] **subscriberApi.js API服务**
  - 封装所有REST API调用
  - 添加错误处理
  - 添加请求拦截器

### 4. 路由和菜单

- [ ] **添加消息监控路由**
  - 在router/index.js中添加路由
  - 配置路由路径和组件

- [ ] **添加菜单项**
  - 在Layout.vue中添加菜单项
  - 配置菜单图标和链接

### 5. 功能增强

- [ ] **消息导出功能**
  - 导出为JSON格式
  - 导出为CSV格式
  - 下载文件

- [ ] **消息搜索功能**
  - 实时搜索
  - 关键字高亮
  - 搜索历史

- [ ] **消息详情弹窗**
  - 显示完整消息信息
  - JSON格式化和高亮
  - 复制功能

- [ ] **主题订阅管理**
  - 多主题订阅
  - 订阅列表显示
  - 取消订阅

- [ ] **消息统计图表**
  - 使用ECharts绘制
  - 消息速率折线图
  - 主题分布饼图
  - 时间分布柱状图

---

## 集成测试任务

### 1. 环境准备

- [ ] **启动EMQX Broker**
  ```bash
  docker run -d --name emqx \
    -p 1883:1883 \
    -p 8083:8083 \
    -p 8084:8084 \
    -p 8883:8883 \
    -p 18083:18083 \
    emqx/emqx:latest
  ```

- [ ] **配置连接信息**
  - 更新application.yml中的Broker地址
  - 配置订阅主题

### 2. 功能测试

- [ ] **订阅功能测试**
  - 启动订阅器
  - 订阅主题
  - 验证连接状态

- [ ] **消息接收测试**
  - 启动设备模拟器
  - 发送消息
  - 验证订阅器能接收消息

- [ ] **消息展示测试**
  - 打开前端消息监控页面
  - 验证消息实时显示
  - 验证消息格式正确

- [ ] **过滤功能测试**
  - 测试主题过滤
  - 测试设备ID过滤
  - 测试内容搜索

- [ ] **统计功能测试**
  - 验证消息计数
  - 验证消息速率
  - 验证主题统计

- [ ] **导出功能测试**
  - 测试JSON导出
  - 测试CSV导出
  - 验证导出文件内容

### 3. 性能测试

- [ ] **高消息速率测试**
  - 启动100个设备，每秒发送1条消息
  - 验证订阅器性能
  - 验证前端展示性能

- [ ] **长时间运行测试**
  - 运行24小时
  - 验证内存稳定性
  - 验证WebSocket连接稳定性

- [ ] **大量历史消息测试**
  - 缓存1000条消息
  - 测试查询性能
  - 测试过滤性能

---

## 优化任务 ⏳

### 1. 性能优化

- [ ] **批量推送**
  - 实现消息批量累积
  - 按时间或数量触发推送
  - 减少WebSocket帧数量

- [ ] **客户端侧过滤**
  - 客户端设置过滤条件
  - 服务端只推送符合条件的消息
  - 减少带宽占用

- [ ] **消息压缩**
  - 对大量消息使用压缩算法
  - 减少网络传输量

### 2. 功能增强

- [ ] **消息持久化**
  - 将消息存储到数据库
  - 支持长期历史查询
  - 支持数据分析

- [ ] **多协议支持**
  - 扩展到AMQP协议
  - 扩展到Kafka协议
  - 统一订阅接口

- [ ] **权限控制**
  - WebSocket连接认证
  - 基于用户的消息过滤
  - 操作权限控制

### 3. 用户体验

- [ ] **消息通知**
  - 浏览器通知
  - 错误消息提示
  - 重要消息高亮

- [ ] **自定义主题**
  - 支持保存常用主题
  - 快速切换主题
  - 主题模板

- [ ] **数据可视化**
  - 实时图表展示
  - 数据趋势分析
  - 异常检测

---

## 文档任务

- [ ] **API文档**
  - 完善REST API文档
  - 添加请求/响应示例
  - 添加错误码说明

- [ ] **用户手册**
  - 编写使用指南
  - 添加截图和示例
  - 常见问题解答

- [ ] **开发文档**
  - 架构设计文档
  - 组件说明文档
  - 扩展开发指南

---

## 优先级

### P0 - 核心功能（必须完成）
- MqttSubscriber实现
- MessageBuffer实现
- MessageWebSocketHandler实现
- SubscriberController实现
- MessageMonitorPage实现
- WebSocket服务实现
- 基本的订阅和消息展示功能

### P1 - 重要功能
- 消息过滤
- 消息统计
- 消息导出
- 路由和菜单集成

### P2 - 增强功能
- 图表展示
- 性能优化
- 消息持久化

### P3 - 可选功能
- 多协议支持
- 权限控制
- 高级数据分析

---

## 相关文档

- [功能概述](overview.md)
- [架构设计](architecture.md)
- [后端组件](backend-components.md)
- [前端组件](frontend-components.md)
