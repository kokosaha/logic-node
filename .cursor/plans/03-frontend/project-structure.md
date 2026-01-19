# 前端项目结构

## 项目目录树

```
frontend/
├── public/                                     # 静态资源
│   └── favicon.ico
│
├── src/
│   ├── assets/                                 # 资源文件
│   │   └── logo.png
│   │
│   ├── components/                             # 通用组件
│   │   ├── ConfigForm.vue                      # 配置表单组件 ⏳
│   │   ├── DeviceList.vue                      # 设备列表组件 ⏳
│   │   ├── DeviceMonitor.vue                   # 设备监控组件 ⏳
│   │   ├── ChatInterface.vue                   # Chat交互组件（预留） ⏳
│   │   └── common/                             # 基础组件
│   │
│   ├── views/                                  # 页面组件
│   │   ├── Layout.vue                          # 主布局 ✅
│   │   ├── Dashboard.vue                       # 仪表盘 ✅
│   │   ├── ConfigPage.vue                      # 配置页面 ✅
│   │   ├── MonitorPage.vue                     # 监控页面 ✅
│   │   └── ChatPage.vue                        # Chat页面（预留） ⏳
│   │
│   ├── services/                               # 服务层
│   │   ├── api.js                              # API调用服务 ✅
│   │   ├── websocket.js                        # WebSocket服务 ⏳
│   │   └── mcpService.js                       # MCP服务调用（预留） ⏳
│   │
│   ├── router/                                 # 路由配置
│   │   └── index.js                            # 路由定义 ✅
│   │
│   ├── store/                                  # 状态管理（Pinia）
│   │   ├── modules/                            # 模块化store ⏳
│   │   │   ├── device.js                       # 设备状态
│   │   │   ├── config.js                       # 配置状态
│   │   │   └── chat.js                         # Chat状态（预留）
│   │   └── index.js                            # Store入口 ⏳
│   │
│   ├── utils/                                  # 工具函数
│   │   ├── format.js                           # 格式化工具
│   │   └── constants.js                        # 常量定义
│   │
│   ├── styles/                                 # 样式文件
│   │   ├── main.css                            # 主样式
│   │   └── variables.css                       # CSS变量
│   │
│   ├── App.vue                                 # 根组件 ✅
│   └── main.js                                 # 应用入口 ✅
│
├── index.html                                  # HTML模板 ✅
├── package.json                                # NPM依赖配置 ✅
├── vite.config.js                              # Vite配置 ✅
└── .env                                        # 环境变量配置
```

---

## 模块说明

### views/ - 页面组件

#### Layout.vue ✅
**职责**：主布局框架

**功能**：
- 侧边栏菜单
- 顶部导航栏
- 内容区域
- 健康检查指示器

**路由嵌套**：
```
/ (Layout)
├── /dashboard (Dashboard)
├── /config (ConfigPage)
├── /monitor (MonitorPage)
└── /chat (ChatPage)
```

---

#### Dashboard.vue ✅
**职责**：仪表盘，展示模拟器整体状态

**功能**：
- 设备统计卡片（总数、运行中、停止、错误）
- 消息统计（发送总数、错误数、成功率）
- 快速操作按钮（启动全部、停止全部、刷新）
- 自动轮询更新数据

**数据来源**：
```javascript
api.getSimulatorStatus()  // 获取统计数据
```

---

#### ConfigPage.vue ✅
**职责**：配置管理页面

**功能**：
- 设备数量配置
- 设备ID模式配置
- MQTT连接参数（Broker地址、QoS、Topic）
- 数据模板配置
- 发送间隔配置
- 加载配置文件
- 应用配置

**表单结构**：
```javascript
{
  deviceCount: 10,
  deviceIdPattern: 'device_{index}',
  mqtt: {
    brokerUrl: 'tcp://localhost:1883',
    topic: 'iot/devices/{deviceId}/data',
    qos: 1
  },
  dataTemplate: '{"deviceId":"${deviceId}","temperature":${random}}',
  sendInterval: 5000
}
```

---

#### MonitorPage.vue ✅
**职责**：设备监控页面

**功能**：
- 设备列表表格
- 设备状态显示（运行、停止、错误）
- 发送/错误计数
- 最后发送时间
- 过滤器（设备ID、状态）
- 启动/停止单个设备
- 自动刷新（轮询）

**表格列**：
- 设备ID
- 协议类型
- 状态
- 发送次数
- 错误次数
- 最后发送时间
- 操作（启动/停止）

---

#### ChatPage.vue ⏳
**职责**：Chat交互页面（预留MCP）

**功能**：
- 聊天消息显示
- 输入框和发送按钮
- 命令列表侧边栏
- 消息历史记录

---

### services/ - 服务层

#### api.js ✅
**职责**：封装后端REST API调用

**主要方法**：
```javascript
export default {
  // 配置相关
  loadConfig: () => axios.post('/api/simulator/load-config'),
  
  // 设备控制
  startAllDevices: () => axios.post('/api/simulator/start-all'),
  stopAllDevices: () => axios.post('/api/simulator/stop-all'),
  startDevice: (deviceId) => axios.post(`/api/simulator/devices/${deviceId}/start`),
  stopDevice: (deviceId) => axios.post(`/api/simulator/devices/${deviceId}/stop`),
  
  // 状态查询
  getSimulatorStatus: () => axios.get('/api/simulator/status'),
  getDevices: () => axios.get('/api/simulator/devices')
}
```

**配置**：
- 基础URL：`http://localhost:8080`
- 超时时间：10秒
- 请求/响应拦截器

---

#### websocket.js ⏳
**职责**：WebSocket连接管理

**功能**：
- 建立WebSocket连接
- 消息接收和分发
- 心跳保活
- 断线重连

**示例**：
```javascript
export class WebSocketService {
  connect(url) {
    this.ws = new WebSocket(url);
    this.ws.onmessage = (event) => {
      const message = JSON.parse(event.data);
      this.handleMessage(message);
    };
  }
  
  handleMessage(message) {
    // 根据消息类型分发
    if (message.type === 'device_status') {
      // 更新设备状态
    }
  }
}
```

---

#### mcpService.js ⏳
**职责**：MCP服务调用（预留）

**接口**：
```javascript
export const mcpService = {
  async callMCP(command, params) {
    // 预留接口
    console.log('MCP call:', command, params);
    return { success: false, message: 'MCP not implemented yet' };
  },
  
  async getAvailableCommands() {
    return [];
  }
};
```

---

### router/ - 路由配置

#### index.js ✅
**职责**：定义应用路由

**路由结构**：
```javascript
const routes = [
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', component: Dashboard },
      { path: 'config', component: ConfigPage },
      { path: 'monitor', component: MonitorPage },
      { path: 'chat', component: ChatPage } // 预留
    ]
  }
];
```

---

### store/ - 状态管理（Pinia）⏳

#### 设计思路
使用Pinia进行全局状态管理。

**模块划分**：
- **device.js** - 设备状态（设备列表、运行状态）
- **config.js** - 配置状态（当前配置）
- **chat.js** - Chat状态（消息历史）

**示例（device.js）**：
```javascript
import { defineStore } from 'pinia';

export const useDeviceStore = defineStore('device', {
  state: () => ({
    devices: [],
    stats: {
      total: 0,
      running: 0,
      stopped: 0,
      error: 0
    }
  }),
  
  actions: {
    async fetchDevices() {
      const response = await api.getDevices();
      this.devices = response.data.devices;
    },
    
    async startDevice(deviceId) {
      await api.startDevice(deviceId);
      await this.fetchDevices();
    }
  }
});
```

---

### components/ - 通用组件

#### ConfigForm.vue ⏳
配置表单组件，可复用的表单元素。

#### DeviceList.vue ⏳
设备列表组件，展示设备信息。

#### ChatInterface.vue ⏳
Chat交互组件（预留）。

---

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.x | 渐进式JavaScript框架 |
| Vite | 5.x | 构建工具 |
| Vue Router | 4.x | 路由管理 |
| Pinia | 2.x | 状态管理 |
| Axios | 1.x | HTTP客户端 |
| Element Plus | 2.x | UI组件库 |

---

## 实现状态

✅ **已实现**：
- 基础项目结构
- Layout布局
- Dashboard页面
- ConfigPage页面
- MonitorPage页面
- API服务层
- 路由配置

⏳ **待开发**：
- WebSocket实时更新
- Pinia状态管理
- Chat页面
- 通用组件库
- 消息监控页面（MQTT订阅层）

---

## 相关文档

- [组件设计](components.md)
- [依赖库说明](dependencies.md)
- [前端API文档](../04-api/rest-api.md)
