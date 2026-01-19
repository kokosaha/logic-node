# MQTT订阅层 - 前端组件

## 页面结构

### MessageMonitorPage（消息监控页面）

**路由**: `/message-monitor`

**布局**:
```
┌─────────────────────────────────────────────────┐
│  消息监控                                        │
├─────────────────────────────────────────────────┤
│  [订阅配置]  [统计信息]  [过滤器]  [操作按钮]   │
├─────────────────────────────────────────────────┤
│                                                  │
│  消息列表（实时更新）                             │
│  ┌───────────────────────────────────────┐     │
│  │ 时间 | 设备ID | 主题 | 消息内容 | QoS  │     │
│  ├───────────────────────────────────────┤     │
│  │ [消息1] [展开] [复制] [详情]          │     │
│  │ [消息2] [展开] [复制] [详情]          │     │
│  │ ...                                    │     │
│  └───────────────────────────────────────┘     │
│                                                  │
└─────────────────────────────────────────────────┘
```

---

## 核心组件

### 1. MessageMonitorPage.vue

**功能模块**:

#### 订阅配置区
```vue
<template>
  <el-card title="订阅配置">
    <el-form :model="subscribeForm" label-width="100px">
      <el-form-item label="订阅主题">
        <el-input v-model="subscribeForm.topic" placeholder="iot/devices/+/data" />
      </el-form-item>
      <el-form-item label="QoS">
        <el-select v-model="subscribeForm.qos">
          <el-option label="0" :value="0" />
          <el-option label="1" :value="1" />
          <el-option label="2" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="startSubscribe">启动订阅</el-button>
        <el-button @click="stopSubscribe">停止订阅</el-button>
        <el-tag :type="connected ? 'success' : 'danger'">
          {{ connected ? '已连接' : '未连接' }}
        </el-tag>
      </el-form-item>
    </el-form>
  </el-card>
</template>
```

#### 统计信息区
```vue
<el-row :gutter="20">
  <el-col :span="6">
    <el-statistic title="总消息数" :value="stats.totalMessages" />
  </el-col>
  <el-col :span="6">
    <el-statistic title="消息速率" :value="stats.messageRate" suffix="条/秒" />
  </el-col>
  <el-col :span="6">
    <el-statistic title="主题数" :value="Object.keys(stats.topicStats).length" />
  </el-col>
  <el-col :span="6">
    <el-statistic title="设备数" :value="Object.keys(stats.deviceStats).length" />
  </el-col>
</el-row>
```

#### 过滤器区
```vue
<el-form :inline="true">
  <el-form-item label="主题">
    <el-input v-model="filter.topic" placeholder="过滤主题" clearable />
  </el-form-item>
  <el-form-item label="设备ID">
    <el-input v-model="filter.deviceId" placeholder="过滤设备ID" clearable />
  </el-form-item>
  <el-form-item label="内容搜索">
    <el-input v-model="filter.content" placeholder="搜索消息内容" clearable />
  </el-form-item>
  <el-form-item>
    <el-button @click="applyFilter">应用</el-button>
    <el-button @click="resetFilter">重置</el-button>
  </el-form-item>
</el-form>
```

#### 消息列表区
```vue
<el-table :data="filteredMessages" style="width: 100%" max-height="600">
  <el-table-column prop="timestamp" label="时间" width="180">
    <template #default="{ row }">
      {{ formatTime(row.timestamp) }}
    </template>
  </el-table-column>
  <el-table-column prop="deviceId" label="设备ID" width="120" />
  <el-table-column prop="topic" label="主题" width="200" />
  <el-table-column prop="payload" label="消息内容">
    <template #default="{ row }">
      <div v-if="row.expanded">
        <pre>{{ formatJSON(row.payload) }}</pre>
      </div>
      <div v-else>
        {{ truncate(row.payload, 50) }}
      </div>
    </template>
  </el-table-column>
  <el-table-column prop="qos" label="QoS" width="60" />
  <el-table-column label="操作" width="200">
    <template #default="{ row }">
      <el-button size="small" @click="toggleExpand(row)">
        {{ row.expanded ? '折叠' : '展开' }}
      </el-button>
      <el-button size="small" @click="copyMessage(row)">复制</el-button>
      <el-button size="small" @click="showDetails(row)">详情</el-button>
    </template>
  </el-table-column>
</el-table>
```

#### 操作按钮区
```vue
<el-row :gutter="20" style="margin-top: 20px">
  <el-col :span="24">
    <el-button @click="toggleAutoScroll">
      {{ autoScroll ? '暂停滚动' : '继续滚动' }}
    </el-button>
    <el-button @click="clearMessages">清空消息</el-button>
    <el-button @click="exportMessages('json')">导出JSON</el-button>
    <el-button @click="exportMessages('csv')">导出CSV</el-button>
    <el-switch v-model="autoRefresh" active-text="自动刷新" />
  </el-col>
</el-row>
```

---

### 2. MessageList.vue（可复用组件）

```vue
<template>
  <div class="message-list">
    <virtual-scroll
      :items="messages"
      :item-height="80"
      @scroll-end="handleScrollEnd"
    >
      <template #default="{ item }">
        <message-item
          :message="item"
          @expand="handleExpand"
          @copy="handleCopy"
          @detail="handleDetail"
        />
      </template>
    </virtual-scroll>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue';

const props = defineProps({
  messages: Array,
  autoScroll: Boolean
});

const emit = defineEmits(['message-click', 'copy-message']);
</script>
```

---

### 3. MessageFilter.vue（过滤组件）

```vue
<template>
  <el-form :model="filterModel" :inline="true">
    <el-form-item label="主题">
      <el-input v-model="filterModel.topic" clearable />
    </el-form-item>
    <el-form-item label="设备ID">
      <el-input v-model="filterModel.deviceId" clearable />
    </el-form-item>
    <el-form-item label="时间范围">
      <el-date-picker
        v-model="filterModel.timeRange"
        type="datetimerange"
        range-separator="至"
      />
    </el-form-item>
    <el-form-item>
      <el-button @click="handleFilterChange">应用</el-button>
      <el-button @click="handleReset">重置</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { reactive } from 'vue';

const filterModel = reactive({
  topic: '',
  deviceId: '',
  timeRange: [],
  content: ''
});

const emit = defineEmits(['filter-change', 'reset']);

const handleFilterChange = () => {
  emit('filter-change', filterModel);
};
</script>
```

---

### 4. MessageStats.vue（统计组件）

```vue
<template>
  <el-row :gutter="20">
    <el-col :span="6">
      <el-card>
        <el-statistic title="总消息数" :value="totalMessages" />
      </el-card>
    </el-col>
    <el-col :span="6">
      <el-card>
        <el-statistic 
          title="消息速率" 
          :value="messageRate" 
          suffix="条/秒"
          :precision="1"
        />
      </el-card>
    </el-col>
    <el-col :span="12">
      <el-card title="主题分布">
        <div v-for="(count, topic) in topicStats" :key="topic">
          {{ topic }}: {{ count }}
        </div>
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup>
const props = defineProps({
  totalMessages: Number,
  messageRate: Number,
  topicStats: Object,
  deviceStats: Object
});
</script>
```

---

## WebSocket服务

### messageWebSocket.js

```javascript
export class MessageWebSocketService {
  constructor(url) {
    this.url = url;
    this.ws = null;
    this.listeners = [];
    this.connected = false;
  }
  
  connect() {
    this.ws = new WebSocket(this.url);
    
    this.ws.onopen = () => {
      this.connected = true;
      console.log('消息WebSocket连接成功');
    };
    
    this.ws.onmessage = (event) => {
      const message = JSON.parse(event.data);
      this.handleMessage(message);
    };
    
    this.ws.onerror = (error) => {
      console.error('WebSocket错误:', error);
    };
    
    this.ws.onclose = () => {
      this.connected = false;
      // 自动重连
      setTimeout(() => this.connect(), 3000);
    };
  }
  
  handleMessage(message) {
    this.listeners.forEach(listener => {
      listener(message);
    });
  }
  
  addListener(listener) {
    this.listeners.push(listener);
  }
  
  removeListener(listener) {
    const index = this.listeners.indexOf(listener);
    if (index > -1) {
      this.listeners.splice(index, 1);
    }
  }
  
  send(data) {
    if (this.ws && this.connected) {
      this.ws.send(JSON.stringify(data));
    }
  }
  
  disconnect() {
    if (this.ws) {
      this.ws.close();
    }
  }
}
```

---

## API服务

### subscriberApi.js

```javascript
import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api/subscriber'
});

export default {
  // 启动订阅
  start: () => api.post('/start'),
  
  // 停止订阅
  stop: () => api.post('/stop'),
  
  // 订阅主题
  subscribeTopic: (topic, qos) => api.post('/topics', { topic, qos }),
  
  // 取消订阅
  unsubscribeTopic: (topic) => api.delete(`/topics/${encodeURIComponent(topic)}`),
  
  // 获取状态
  getStatus: () => api.get('/status'),
  
  // 获取消息历史
  getMessages: (params) => api.get('/messages', { params }),
  
  // 清空消息
  clearMessages: () => api.delete('/messages'),
  
  // 获取统计
  getStats: () => api.get('/stats')
};
```

---

## 数据处理

### 消息格式化
```javascript
function formatJSON(jsonString) {
  try {
    const obj = JSON.parse(jsonString);
    return JSON.stringify(obj, null, 2);
  } catch (e) {
    return jsonString;
  }
}
```

### 时间格式化
```javascript
import dayjs from 'dayjs';

function formatTime(timestamp) {
  return dayjs(timestamp).format('YYYY-MM-DD HH:mm:ss');
}
```

### 消息导出
```javascript
function exportMessages(messages, format) {
  if (format === 'json') {
    const json = JSON.stringify(messages, null, 2);
    downloadFile(json, 'messages.json', 'application/json');
  } else if (format === 'csv') {
    const csv = convertToCSV(messages);
    downloadFile(csv, 'messages.csv', 'text/csv');
  }
}
```

---

## 性能优化

### 虚拟滚动
使用虚拟滚动组件处理大量消息：
```vue
<virtual-list
  :data-key="'messageId'"
  :data-sources="messages"
  :data-component="MessageItem"
  :estimate-size="80"
/>
```

### 防抖和节流
```javascript
import { debounce } from 'lodash';

const handleSearch = debounce((keyword) => {
  // 搜索逻辑
}, 300);
```

---

## 相关文档

- [功能概述](overview.md)
- [架构设计](architecture.md)
- [后端组件](backend-components.md)
- [实现任务](implementation-tasks.md)
