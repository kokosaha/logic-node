# IoT客户端模拟器 - 开发文档

## 项目概述

基于Java的MQTT客户端模拟器，支持MQTT和Socket TCP协议，具备可插拔的包格式处理、多设备模拟、并发控制和灵活的数据生成能力。包含Vue前端界面用于配置管理，预留MCP接口适配层和Chat交互层以便未来扩展。

## 技术栈

**后端**：Spring Boot 2.7.18 + Java 8 + Eclipse Paho MQTT + Maven

**前端**：Vue 3 + Vite + Element Plus + Pinia + Axios

**通信**：REST API + WebSocket

**部署**：Docker + Kubernetes (Helm)

## 当前实现状态

✅ **已完成**：
- 后端核心框架（Spring Boot）
- 核心接口定义（Protocol、DataGenerator、SendStrategy）
- MQTT协议实现
- 模板数据生成器
- 固定间隔发送策略
- 设备管理器（线程池管理）
- 配置加载器
- REST API（设备控制、状态查询）
- 前端基础框架（Vue 3）
- 配置页面、监控页面、Dashboard

🚧 **设计中**：
- MQTT订阅层（消息监控调试）

⏳ **待开发**：
- Socket TCP协议实现
- 插件系统
- JSON Schema数据生成器
- 随机间隔/定时发送策略
- MCP接口适配层
- Chat交互层
- Docker/K8S部署配置

---

## 📚 文档导航

### 架构设计
- **[系统架构](01-architecture/system-architecture.md)** - 整体架构和层次设计
- **[组件设计](01-architecture/component-design.md)** - 核心组件详细设计

### 后端开发
- **[项目结构](02-backend/project-structure.md)** - 后端代码组织
- **[核心接口](02-backend/core-interfaces.md)** - 接口定义和说明
- **[实现细节](02-backend/implementation-details.md)** - 关键技术实现
- **[依赖库](02-backend/dependencies.md)** - Maven依赖说明

### 前端开发
- **[项目结构](03-frontend/project-structure.md)** - 前端代码组织
- **[组件设计](03-frontend/components.md)** - 页面和组件
- **[依赖库](03-frontend/dependencies.md)** - NPM依赖说明

### API文档
- **[REST API](04-api/rest-api.md)** - RESTful接口
- **[WebSocket API](04-api/websocket-api.md)** - 实时消息接口
- **[MCP接口](04-api/mcp-api.md)** - MCP协议接口（预留）

### MQTT订阅层
- **[功能概述](05-mqtt-subscriber/overview.md)** - 订阅层介绍
- **[架构设计](05-mqtt-subscriber/architecture.md)** - 设计方案
- **[后端组件](05-mqtt-subscriber/backend-components.md)** - 后端实现
- **[前端组件](05-mqtt-subscriber/frontend-components.md)** - 前端实现
- **[实现任务](05-mqtt-subscriber/implementation-tasks.md)** - 开发清单

### 配置说明
- **[模拟器配置](06-configuration/simulator-config.md)** - simulator-config.json说明
- **[设备模板](06-configuration/device-template.md)** - device-template.json说明
- **[应用配置](06-configuration/application-yml.md)** - Spring Boot配置

### 部署文档
- **[Docker部署](07-deployment/docker.md)** - Docker部署指南
- **[Kubernetes部署](07-deployment/kubernetes.md)** - K8S Helm部署指南

### 扩展指南
- **[扩展性设计](08-extension/extensibility.md)** - 扩展性设计说明

---

## 快速开始

### 前置要求
- Java 8+
- Node.js 16+
- MQTT Broker (如 EMQX、Mosquitto)

### 启动后端
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

### 启动前端
```bash
cd frontend
npm install
npm run dev
```

### 访问应用
- 前端界面：http://localhost:5173
- 后端API：http://localhost:8080/api

---

## 项目仓库结构

```
logic-node/
├── backend/                    # 后端Java项目
├── frontend/                   # 前端Vue项目
├── .cursor/plans/              # 开发计划文档（本目录）
└── README.md                   # 项目说明
```

---

## 贡献指南

请参考各个子文档了解具体模块的实现细节和扩展方式。

## 许可证

待定
