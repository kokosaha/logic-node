# 前端组件设计

## 页面组件

### Layout.vue ✅

**布局结构**：
```
┌─────────────────────────────────────┐
│  Header (顶部导航栏)                 │
├────────┬────────────────────────────┤
│        │                            │
│ Aside  │  Main Content (路由出口)   │
│ (菜单) │                            │
│        │                            │
└────────┴────────────────────────────┘
```

**组件结构**：
```vue
<template>
  <el-container>
    <el-aside width="200px">
      <el-menu :default-active="activeMenu" router>
        <el-menu-item index="/dashboard">仪表盘</el-menu-item>
        <el-menu-item index="/config">配置管理</el-menu-item>
        <el-menu-item index="/monitor">设备监控</el-menu-item>
        <el-menu-item index="/chat">Chat交互</el-menu-item>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header>
        <h2>IoT客户端模拟器</h2>
        <div>健康状态: <el-tag :type="healthStatus">{{ healthText }}</el-tag></div>
      </el-header>
      
      <el-main>
        <router-view></router-view>
      </el-main>
    </el-container>
  </el-container>
</template>
```

**功能**：
- 侧边栏菜单导航
- 顶部应用标题
- 后端健康检查指示器
- 响应式布局

---

### Dashboard.vue ✅

**页面布局**：
```
┌─────────────────────────────────────────────┐
│  设备统计                                    │
│  ┌────────┬────────┬────────┬────────┐     │
│  │ 总设备 │ 运行中 │ 已停止 │ 错误   │     │
│  │  100   │  50    │  45    │  5     │     │
│  └────────┴────────┴────────┴────────┘     │
│                                             │
│  消息统计                                    │
│  ┌────────┬────────┬────────────────┐      │
│  │ 发送数 │ 错误数 │ 成功率         │      │
│  │ 10000  │  50    │  99.5%         │      │
│  └────────┴────────┴────────────────┘      │
│                                             │
│  快速操作                                    │
│  [启动全部] [停止全部] [刷新]               │
└─────────────────────────────────────────────┘
```

**数据结构**：
```javascript
data() {
  return {
    stats: {
      totalDevices: 0,
      runningDevices: 0,
      stoppedDevices: 0,
      errorDevices: 0,
      totalSent: 0,
      totalErrors: 0,
      successRate: 0
    },
    loading: false,
    autoRefresh: true,
    refreshInterval: 3000
  }
}
```

**主要方法**：
```javascript
methods: {
  async fetchStats() {
    const response = await api.getSimulatorStatus();
    this.stats = response.data;
  },
  
  async startAll() {
    await api.startAllDevices();
    this.fetchStats();
  },
  
  async stopAll() {
    await api.stopAllDevices();
    this.fetchStats();
  }
}
```

**轮询机制**：
```javascript
mounted() {
  this.fetchStats();
  if (this.autoRefresh) {
    this.timer = setInterval(() => {
      this.fetchStats();
    }, this.refreshInterval);
  }
},

beforeUnmount() {
  if (this.timer) {
    clearInterval(this.timer);
  }
}
```

---

### ConfigPage.vue ✅

**页面布局**：
```
┌─────────────────────────────────────────────┐
│  配置管理                                    │
│  ┌────────────────────────────────────────┐ │
│  │ 设备配置                                │ │
│  │  设备数量: [10]                         │ │
│  │  设备ID模式: [device_{index}]          │ │
│  │                                         │ │
│  │ MQTT配置                                │ │
│  │  Broker地址: [tcp://localhost:1883]    │ │
│  │  主题: [iot/devices/{deviceId}/data]   │ │
│  │  QoS: [1]                               │ │
│  │                                         │ │
│  │ 数据配置                                 │ │
│  │  数据模板: [JSON模板]                   │ │
│  │  发送间隔: [5000] ms                    │ │
│  │                                         │ │
│  │  [加载配置文件] [应用配置]              │ │
│  └────────────────────────────────────────┘ │
└─────────────────────────────────────────────┘
```

**表单数据**：
```javascript
data() {
  return {
    configForm: {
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
  }
}
```

**主要方法**：
```javascript
methods: {
  async loadFileConfig() {
    await api.loadConfig();
    this.$message.success('配置文件加载成功');
  },
  
  async applyConfig() {
    // 构造配置参数
    const params = {
      deviceCount: this.configForm.deviceCount,
      deviceIdPattern: this.configForm.deviceIdPattern,
      brokerUrl: this.configForm.mqtt.brokerUrl,
      topic: this.configForm.mqtt.topic,
      qos: this.configForm.mqtt.qos,
      template: this.configForm.dataTemplate,
      interval: this.configForm.sendInterval
    };
    
    await api.loadConfig(params);
    this.$message.success('配置应用成功');
  }
}
```

**表单验证**：
```javascript
rules: {
  deviceCount: [
    { required: true, message: '请输入设备数量' },
    { type: 'number', min: 1, max: 10000, message: '设备数量范围1-10000' }
  ],
  'mqtt.brokerUrl': [
    { required: true, message: '请输入Broker地址' }
  ]
}
```

---

### MonitorPage.vue ✅

**页面布局**：
```
┌─────────────────────────────────────────────────────┐
│  设备监控                                            │
│  ┌────────────────────────────────────────────────┐ │
│  │ 过滤器: 设备ID[____] 状态[全部v]  [搜索]       │ │
│  └────────────────────────────────────────────────┘ │
│  ┌────────────────────────────────────────────────┐ │
│  │ 设备ID │ 协议 │ 状态 │ 发送数 │ 错误数 │ 操作 │ │
│  ├────────────────────────────────────────────────┤ │
│  │ device_1 │ MQTT │ 运行 │  100 │   0  │[停止]│ │
│  │ device_2 │ MQTT │ 停止 │   50 │   2  │[启动]│ │
│  │ device_3 │ MQTT │ 错误 │   10 │  10  │[启动]│ │
│  └────────────────────────────────────────────────┘ │
│  自动刷新: [开v]  刷新间隔: [3] 秒                 │
└─────────────────────────────────────────────────────┘
```

**数据结构**：
```javascript
data() {
  return {
    devices: [],
    filter: {
      deviceId: '',
      status: ''
    },
    autoRefresh: true,
    refreshInterval: 3000,
    timer: null
  }
}
```

**表格列定义**：
```javascript
columns: [
  { prop: 'deviceId', label: '设备ID' },
  { prop: 'protocol', label: '协议类型' },
  { prop: 'status', label: '状态', formatter: this.formatStatus },
  { prop: 'sentCount', label: '发送次数' },
  { prop: 'errorCount', label: '错误次数' },
  { prop: 'lastSendTime', label: '最后发送时间', formatter: this.formatTime }
]
```

**主要方法**：
```javascript
methods: {
  async fetchDevices() {
    const response = await api.getDevices();
    this.devices = response.data.devices;
  },
  
  async startDevice(deviceId) {
    await api.startDevice(deviceId);
    this.$message.success(`设备 ${deviceId} 启动成功`);
    this.fetchDevices();
  },
  
  async stopDevice(deviceId) {
    await api.stopDevice(deviceId);
    this.$message.success(`设备 ${deviceId} 停止成功`);
    this.fetchDevices();
  },
  
  formatStatus(row) {
    const statusMap = {
      RUNNING: { type: 'success', text: '运行中' },
      STOPPED: { type: 'info', text: '已停止' },
      ERROR: { type: 'danger', text: '错误' }
    };
    return statusMap[row.status] || { type: 'warning', text: '未知' };
  }
}
```

---

### ChatPage.vue ⏳

**页面布局**（预留）：
```
┌────────────────────────────────────────────┐
│  Chat交互                                  │
│  ┌────────┬─────────────────────────────┐ │
│  │ 命令   │  消息区域                    │ │
│  │ 列表   │  ┌─────────────────────────┐│ │
│  │        │  │ 用户: 启动设备1-10      ││ │
│  │ [启动] │  │ 系统: 正在启动...       ││ │
│  │ [停止] │  │ 系统: 启动成功          ││ │
│  │ [配置] │  └─────────────────────────┘│ │
│  │ [状态] │                              │ │
│  │        │  ┌─────────────────────────┐│ │
│  │        │  │ [输入框]    [发送]      ││ │
│  │        │  └─────────────────────────┘│ │
│  └────────┴─────────────────────────────┘ │
└────────────────────────────────────────────┘
```

**功能**（预留）：
- 聊天消息显示
- 命令快捷按钮
- 输入框和发送
- MCP服务调用

---

## 通用组件 ⏳

### ConfigForm.vue
可复用的配置表单组件。

### DeviceList.vue
可复用的设备列表组件。

### MessageMonitor.vue（新增）
消息监控组件，用于MQTT订阅层。

---

## 组件通信

### Props传递
父组件向子组件传递数据：
```vue
<DeviceList :devices="devices" @device-click="handleDeviceClick" />
```

### Event发射
子组件向父组件发送事件：
```javascript
this.$emit('device-click', deviceId);
```

### Pinia状态管理 ⏳
跨组件共享状态：
```javascript
import { useDeviceStore } from '@/store/modules/device';

const deviceStore = useDeviceStore();
deviceStore.fetchDevices();
```

---

## UI组件库 - Element Plus

### 常用组件

| 组件 | 用途 |
|------|------|
| `el-card` | 卡片容器 |
| `el-form` | 表单 |
| `el-table` | 数据表格 |
| `el-button` | 按钮 |
| `el-input` | 输入框 |
| `el-select` | 下拉选择 |
| `el-menu` | 导航菜单 |
| `el-tag` | 标签 |
| `el-dialog` | 对话框 |
| `el-message` | 消息提示 |

### 主题定制
在 `main.js` 中引入样式：
```javascript
import 'element-plus/dist/index.css';
```

---

## 响应式设计

### 断点定义
```css
/* 手机 */
@media (max-width: 768px) { }

/* 平板 */
@media (min-width: 768px) and (max-width: 1024px) { }

/* 桌面 */
@media (min-width: 1024px) { }
```

### Element Plus栅格系统
```vue
<el-row :gutter="20">
  <el-col :xs="24" :sm="12" :md="8" :lg="6">
    <!-- 内容 -->
  </el-col>
</el-row>
```

---

## 相关文档

- [项目结构](project-structure.md)
- [依赖库说明](dependencies.md)
- [REST API](../04-api/rest-api.md)
