# 前端依赖库

## NPM依赖配置

### 核心框架

#### Vue 3 ✅
```json
"vue": "^3.4.0"
```
**用途**：
- 渐进式JavaScript框架
- 组合式API（Composition API）
- 响应式数据绑定
- 组件化开发

**官方文档**：https://vuejs.org/

---

#### Vite ✅
```json
"vite": "^5.0.0"
```
**用途**：
- 快速的开发服务器
- 高效的热模块替换（HMR）
- 构建优化
- 支持TypeScript、JSX等

**官方文档**：https://vitejs.dev/

---

### 路由管理

#### Vue Router ✅
```json
"vue-router": "^4.2.0"
```
**用途**：
- 单页应用路由管理
- 嵌套路由
- 路由守卫
- 动态路由

**基本使用**：
```javascript
import { createRouter, createWebHistory } from 'vue-router';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: Home },
    { path: '/about', component: About }
  ]
});
```

**官方文档**：https://router.vuejs.org/

---

### 状态管理

#### Pinia ✅
```json
"pinia": "^2.1.0"
```
**用途**：
- Vue 3官方推荐的状态管理库
- 替代Vuex
- 更简洁的API
- TypeScript支持良好

**基本使用**：
```javascript
import { defineStore } from 'pinia';

export const useDeviceStore = defineStore('device', {
  state: () => ({ devices: [] }),
  actions: {
    addDevice(device) {
      this.devices.push(device);
    }
  }
});
```

**官方文档**：https://pinia.vuejs.org/

---

### HTTP客户端

#### Axios ✅
```json
"axios": "^1.6.0"
```
**用途**：
- HTTP请求库
- Promise API
- 请求/响应拦截器
- 自动转换JSON数据

**基本配置**：
```javascript
import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000
});

// 请求拦截器
api.interceptors.request.use(config => {
  // 添加token等
  return config;
});

// 响应拦截器
api.interceptors.response.use(
  response => response.data,
  error => {
    console.error('请求失败:', error);
    return Promise.reject(error);
  }
);
```

**官方文档**：https://axios-http.com/

---

### UI组件库

#### Element Plus ✅
```json
"element-plus": "^2.5.0"
```
**用途**：
- Vue 3组件库
- 丰富的UI组件
- 响应式设计
- 主题定制

**常用组件**：
- 表单：`el-form`、`el-input`、`el-select`
- 数据展示：`el-table`、`el-card`、`el-tag`
- 导航：`el-menu`、`el-breadcrumb`
- 布局：`el-container`、`el-row`、`el-col`
- 反馈：`el-message`、`el-dialog`

**按需引入**：
```javascript
import { ElButton, ElTable } from 'element-plus';
import 'element-plus/dist/index.css';

app.component(ElButton.name, ElButton);
app.component(ElTable.name, ElTable);
```

**官方文档**：https://element-plus.org/

---

### 图标库

#### Element Plus Icons ✅
```json
"@element-plus/icons-vue": "^2.3.0"
```
**用途**：
- Element Plus配套图标库
- SVG图标
- 按需引入

**使用示例**：
```vue
<template>
  <el-icon><Plus /></el-icon>
</template>

<script setup>
import { Plus } from '@element-plus/icons-vue';
</script>
```

---

### WebSocket客户端 ⏳

#### Native WebSocket
浏览器原生WebSocket API，无需额外依赖。

**示例**：
```javascript
const ws = new WebSocket('ws://localhost:8080/ws/simulator');

ws.onopen = () => {
  console.log('WebSocket连接成功');
};

ws.onmessage = (event) => {
  const data = JSON.parse(event.data);
  console.log('收到消息:', data);
};

ws.onerror = (error) => {
  console.error('WebSocket错误:', error);
};

ws.onclose = () => {
  console.log('WebSocket连接关闭');
};
```

#### Socket.io-client ⏳（可选）
```json
"socket.io-client": "^4.6.0"
```
**用途**：
- 更强大的WebSocket库
- 自动重连
- 房间/命名空间支持
- 回调和Promise支持

---

### 工具库

#### Day.js ⏳（可选）
```json
"dayjs": "^1.11.0"
```
**用途**：
- 日期时间处理
- 轻量级（替代Moment.js）
- 链式API

**示例**：
```javascript
import dayjs from 'dayjs';

const now = dayjs();
const formatted = now.format('YYYY-MM-DD HH:mm:ss');
```

---

#### Lodash ⏳（可选）
```json
"lodash": "^4.17.21"
```
**用途**：
- JavaScript工具库
- 数组、对象操作
- 防抖、节流函数

**示例**：
```javascript
import { debounce, throttle } from 'lodash';

const debouncedSearch = debounce((keyword) => {
  // 搜索逻辑
}, 300);
```

---

### 代码质量工具 ⏳

#### ESLint
```json
"eslint": "^8.56.0",
"eslint-plugin-vue": "^9.19.0"
```
**用途**：
- 代码检查
- 统一代码风格
- 发现潜在问题

---

#### Prettier
```json
"prettier": "^3.1.0"
```
**用途**：
- 代码格式化
- 自动缩进和换行
- 统一代码风格

---

## 完整package.json示例

```json
{
  "name": "iot-simulator-frontend",
  "version": "1.0.0",
  "type": "module",
  "scripts": {
    "dev": "vite",
    "build": "vite build",
    "preview": "vite preview"
  },
  "dependencies": {
    "vue": "^3.4.0",
    "vue-router": "^4.2.0",
    "pinia": "^2.1.0",
    "axios": "^1.6.0",
    "element-plus": "^2.5.0",
    "@element-plus/icons-vue": "^2.3.0"
  },
  "devDependencies": {
    "@vitejs/plugin-vue": "^5.0.0",
    "vite": "^5.0.0"
  }
}
```

---

## Vite配置

### vite.config.js ✅
```javascript
import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import { resolve } from 'path';

export default defineConfig({
  plugins: [vue()],
  
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  
  build: {
    outDir: 'dist',
    assetsDir: 'assets',
    sourcemap: false,
    minify: 'terser'
  }
});
```

**配置说明**：
- **plugins**: Vue插件
- **resolve.alias**: 路径别名（`@`指向`src`）
- **server.proxy**: 开发环境API代理（解决跨域）
- **build**: 构建配置

---

## 环境变量

### .env文件
```
VITE_API_BASE_URL=http://localhost:8080
VITE_WS_URL=ws://localhost:8080/ws
```

### 使用环境变量
```javascript
const apiBaseUrl = import.meta.env.VITE_API_BASE_URL;
```

---

## 依赖安装

### 安装所有依赖
```bash
npm install
```

### 安装单个依赖
```bash
npm install axios
npm install element-plus
```

### 安装开发依赖
```bash
npm install -D eslint prettier
```

---

## 依赖版本管理

### 锁定版本
使用 `package-lock.json` 锁定依赖版本，确保团队成员安装的依赖一致。

### 更新依赖
```bash
# 检查可更新的依赖
npm outdated

# 更新所有依赖
npm update

# 更新单个依赖
npm update axios
```

---

## 相关文档

- [项目结构](project-structure.md)
- [组件设计](components.md)
- [REST API](../04-api/rest-api.md)
