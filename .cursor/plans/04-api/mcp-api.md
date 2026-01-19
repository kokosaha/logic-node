# MCP接口文档（预留）

## 概述

MCP (Model Context Protocol) 接口为未来的自然语言交互和AI能力集成预留。

**当前状态**: ⏳ 设计阶段，暂未实现

---

## 设计目标

### 1. 自然语言控制
通过自然语言命令控制模拟器：
- "启动设备1到10"
- "停止所有设备"
- "查看设备状态"
- "修改发送间隔为3秒"

### 2. 智能配置
通过对话式交互配置模拟器：
- "我需要模拟100个温度传感器"
- "设置数据格式为JSON，包含温度和湿度"

### 3. 数据分析
分析设备运行数据：
- "哪些设备发送失败率最高？"
- "过去1小时的消息发送趋势"

---

## 接口设计

### 后端接口

#### MCPService.java
```java
public interface MCPService {
    /**
     * 执行MCP命令
     */
    MCPResponse executeCommand(MCPRequest request);
    
    /**
     * 获取可用命令列表
     */
    List<String> getAvailableCommands();
    
    /**
     * 检查命令是否支持
     */
    boolean isCommandSupported(String command);
}
```

#### MCPAdapter.java
```java
public interface MCPAdapter {
    /**
     * 适配MCP请求到内部格式
     */
    Object adaptRequest(MCPRequest request);
    
    /**
     * 适配内部响应到MCP格式
     */
    MCPResponse adaptResponse(Object nativeResponse);
    
    /**
     * 获取适配器类型
     */
    String getAdapterType();
}
```

---

### 数据模型

#### MCPRequest
```java
public class MCPRequest {
    private String command;        // 命令类型
    private String naturalText;    // 自然语言文本
    private Map<String, Object> params;  // 参数
    private String sessionId;      // 会话ID
    private long timestamp;        // 时间戳
}
```

#### MCPResponse
```java
public class MCPResponse {
    private boolean success;       // 是否成功
    private String message;        // 响应消息
    private Object data;           // 响应数据
    private List<String> suggestions;  // 建议的后续操作
    private String sessionId;      // 会话ID
}
```

---

### REST API端点（预留）

#### 执行命令
**端点**: `POST /api/mcp/execute`

**请求**:
```json
{
  "command": "start_devices",
  "naturalText": "启动设备1到10",
  "params": {
    "deviceIdPattern": "device_[1-10]"
  }
}
```

**响应**:
```json
{
  "success": true,
  "message": "已启动10个设备",
  "data": {
    "startedDevices": ["device_1", "device_2", ..., "device_10"]
  },
  "suggestions": [
    "查看设备状态",
    "停止设备",
    "修改配置"
  ]
}
```

---

#### 获取可用命令
**端点**: `GET /api/mcp/commands`

**响应**:
```json
{
  "success": true,
  "data": {
    "commands": [
      {
        "name": "start_devices",
        "description": "启动设备",
        "examples": ["启动设备1到10", "启动所有设备"]
      },
      {
        "name": "stop_devices",
        "description": "停止设备",
        "examples": ["停止设备1", "停止所有设备"]
      },
      {
        "name": "query_status",
        "description": "查询状态",
        "examples": ["查看设备状态", "显示运行统计"]
      }
    ]
  }
}
```

---

## 命令列表（规划）

### 设备控制命令

| 命令 | 自然语言示例 | 参数 |
|------|-------------|------|
| `start_devices` | "启动设备1到10" | deviceIds |
| `stop_devices` | "停止所有设备" | deviceIds |
| `restart_devices` | "重启设备2" | deviceIds |

### 配置命令

| 命令 | 自然语言示例 | 参数 |
|------|-------------|------|
| `set_interval` | "设置发送间隔为3秒" | interval |
| `set_template` | "修改数据模板" | template |
| `set_broker` | "连接到新的MQTT Broker" | brokerUrl |

### 查询命令

| 命令 | 自然语言示例 | 参数 |
|------|-------------|------|
| `query_status` | "查看设备状态" | deviceIds |
| `query_stats` | "显示统计信息" | - |
| `query_errors` | "显示错误设备" | - |

---

## 前端集成

### mcpService.js（预留）

```javascript
export const mcpService = {
  /**
   * 调用MCP命令
   */
  async callMCP(command, params) {
    // 预留接口
    console.log('MCP call:', command, params);
    return {
      success: false,
      message: 'MCP not implemented yet'
    };
  },
  
  /**
   * 自然语言处理
   */
  async processNaturalLanguage(text) {
    // 预留接口
    return {
      command: null,
      params: {},
      confidence: 0
    };
  },
  
  /**
   * 获取可用命令
   */
  async getAvailableCommands() {
    return [];
  }
};
```

---

### ChatInterface.vue（预留）

```vue
<template>
  <div class="chat-interface">
    <div class="messages">
      <div v-for="msg in messages" :key="msg.id" :class="msg.type">
        <div class="message-content">{{ msg.text }}</div>
      </div>
    </div>
    
    <div class="input-area">
      <el-input
        v-model="userInput"
        placeholder="输入命令或问题..."
        @keyup.enter="sendMessage"
      />
      <el-button @click="sendMessage">发送</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { mcpService } from '@/services/mcpService';

const userInput = ref('');
const messages = ref([]);

const sendMessage = async () => {
  if (!userInput.value.trim()) return;
  
  // 添加用户消息
  messages.value.push({
    id: Date.now(),
    type: 'user',
    text: userInput.value
  });
  
  // 调用MCP服务
  const response = await mcpService.processNaturalLanguage(userInput.value);
  
  // 添加系统响应
  messages.value.push({
    id: Date.now() + 1,
    type: 'system',
    text: response.message
  });
  
  userInput.value = '';
};
</script>
```

---

## 技术实现方案

### 方案1：基于规则的命令解析
- 使用正则表达式匹配命令模式
- 提取参数
- 映射到具体操作

**优点**: 实现简单，可控性强
**缺点**: 灵活性有限

---

### 方案2：集成大语言模型
- 使用GPT/Claude等大模型进行自然语言理解
- 将理解结果映射到具体操作
- 支持上下文对话

**优点**: 灵活性强，用户体验好
**缺点**: 需要外部API，成本较高

---

### 方案3：本地小模型
- 使用BERT等轻量级模型
- 训练命令分类器
- 本地部署

**优点**: 无需外部依赖，响应快
**缺点**: 需要训练数据，准确率可能较低

---

## 实现步骤（未来）

1. **定义命令集**
   - 列出所有支持的命令
   - 定义命令参数和响应格式

2. **实现命令解析**
   - 自然语言到命令的映射
   - 参数提取和验证

3. **实现命令执行**
   - 调用SimulatorService执行操作
   - 返回结构化响应

4. **前端Chat界面**
   - 实现聊天UI
   - 消息显示和输入
   - 命令建议

5. **会话管理**
   - 维护对话上下文
   - 支持多轮对话

---

## 示例对话流程

```
用户: 启动10个设备
系统: 正在启动10个设备...
系统: ✅ 已成功启动10个设备（device_1 到 device_10）
系统: 您可以：
      - 查看设备状态
      - 停止设备
      - 修改配置

用户: 查看状态
系统: 当前状态：
      - 运行中: 10个
      - 总发送: 500次
      - 成功率: 99.5%

用户: 停止设备1和设备2
系统: ✅ 已停止设备 device_1 和 device_2
```

---

## 安全考虑

### 命令授权
- 敏感操作需要确认
- 防止误操作

### 输入验证
- 过滤恶意输入
- 参数范围检查

---

## 相关文档

- [REST API](rest-api.md)
- [WebSocket API](websocket-api.md)
- [Chat组件设计](../03-frontend/components.md#chatpagevue-⏳)
