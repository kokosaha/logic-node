# 开发环境启动指南

本指南帮助您快速启动前后端开发环境。

## 🎯 快速开始

### 方式1：使用启动脚本（推荐）

#### 启动后端

```bash
cd backend
./start-dev.sh
```

#### 启动前端（新终端）

```bash
cd frontend
./start-dev.sh
```

### 方式2：手动启动

#### 启动后端

```bash
cd backend
mvn spring-boot:run
```

#### 启动前端（新终端）

```bash
cd frontend

# 设置Node.js路径（如果npm命令不可用）
export NODE_PATH="/opt/homebrew/Cellar/node@20/20.19.6"
export PATH="$NODE_PATH/bin:$PATH"

# 首次运行需要安装依赖
npm install

# 启动开发服务器
npm run dev
```

---

## 📍 访问地址

- **前端开发服务器**: http://localhost:3000
- **后端API服务器**: http://localhost:8080
- **API端点**: http://localhost:8080/api/*
- **WebSocket**: ws://localhost:8080/ws/messages
- **健康检查**: http://localhost:8080/actuator/health

---

## 🔧 环境要求

### 后端
- ✅ Java 8 或更高版本
- ✅ Maven 3.6 或更高版本
- ✅ MQTT Broker（Mosquitto或EMQX）运行在 localhost:1883

### 前端
- ✅ Node.js v18+ 或 v20+（已安装在 `/opt/homebrew/Cellar/node@20/20.19.6`）
- ✅ npm 10+

---

## 🐛 常见问题

### Q1: npm: command not found

**问题**: 终端找不到npm命令

**解决方案**: 

**选项A - 临时设置PATH（推荐）**
```bash
export NODE_PATH="/opt/homebrew/Cellar/node@20/20.19.6"
export PATH="$NODE_PATH/bin:$PATH"
```

**选项B - 使用启动脚本**
```bash
cd frontend
./start-dev.sh
```

**选项C - 永久设置PATH**

编辑 `~/.zshrc` 或 `~/.bash_profile`：
```bash
# 添加以下行
export NODE_PATH="/opt/homebrew/Cellar/node@20/20.19.6"
export PATH="$NODE_PATH/bin:$PATH"
```

然后执行：
```bash
source ~/.zshrc  # 或 source ~/.bash_profile
```

**选项D - 创建符号链接**
```bash
sudo ln -s /opt/homebrew/Cellar/node@20/20.19.6/bin/node /usr/local/bin/node
sudo ln -s /opt/homebrew/Cellar/node@20/20.19.6/bin/npm /usr/local/bin/npm
```

### Q2: 端口被占用

**后端 8080 端口被占用：**
```bash
lsof -ti:8080 | xargs kill -9
```

**前端 3000 端口被占用：**
```bash
lsof -ti:3000 | xargs kill -9
```

### Q3: MQTT连接失败

**确保MQTT Broker正在运行：**
```bash
# 检查Mosquitto是否运行
docker ps | grep mosquitto

# 或启动EMQX
docker run -d --name emqx -p 1883:1883 -p 8883:8883 -p 8083:8083 -p 8084:8084 -p 18083:18083 emqx/emqx:latest
```

### Q4: 前端代理失败

**检查 vite.config.js 代理配置：**
```javascript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true,
    },
    '/ws': {
      target: 'ws://localhost:8080',
      changeOrigin: true,
      ws: true,
    },
  },
}
```

### Q5: 前端依赖安装失败

**清理并重新安装：**
```bash
cd frontend
rm -rf node_modules package-lock.json
npm cache clean --force
npm install
```

**使用国内镜像源：**
```bash
npm config set registry https://registry.npmmirror.com
npm install
```

---

## 📊 开发工作流

### 1. 首次设置

```bash
# 克隆或下载项目后
cd logic-node

# 安装前端依赖
cd frontend
npm install
cd ..

# 后端首次构建（可选）
cd backend
mvn clean compile
cd ..
```

### 2. 日常开发

```bash
# 终端1 - 启动后端
cd backend
./start-dev.sh

# 终端2 - 启动前端
cd frontend
./start-dev.sh
```

### 3. 代码修改

- **后端修改**: Spring Boot DevTools会自动热重载
- **前端修改**: Vite会自动热重载，页面即时更新

### 4. 停止服务

- 前端：在终端按 `Ctrl + C`
- 后端：在终端按 `Ctrl + C`

---

## 🔍 调试技巧

### 后端调试

**查看日志：**
```bash
# 后端日志会直接输出到终端
# 或者查看应用日志
tail -f backend/logs/spring.log
```

**调试模式：**
```bash
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"
```

然后在IDE中连接到端口5005。

### 前端调试

**浏览器开发者工具：**
- 按 F12 打开
- Console标签查看日志
- Network标签查看API请求
- WS标签查看WebSocket连接

**Vite日志：**
```bash
# 启动时会显示详细的编译信息和错误
npm run dev
```

---

## 🚀 生产构建

当开发完成，需要打包部署时：

```bash
cd backend
mvn clean package

# 运行打包后的jar
java -jar target/iot-simulator-1.0.0.jar
```

访问：http://localhost:8080

详细构建说明请参考 [BUILD_GUIDE.md](BUILD_GUIDE.md)

---

## 📞 获取帮助

如果遇到其他问题：

1. 查看 [BUILD_GUIDE.md](BUILD_GUIDE.md) - 构建和部署指南
2. 查看 [PLATFORM_SIMULATOR_GUIDE.md](PLATFORM_SIMULATOR_GUIDE.md) - 平台模拟器使用指南
3. 查看 [DEBUG_GUIDE.md](DEBUG_GUIDE.md) - 消息监控调试指南
4. 检查终端日志和浏览器控制台

---

## ✅ 验证清单

启动后，检查以下项目：

### 后端验证
- [ ] 后端终端显示 "Started SimulatorApplication"
- [ ] 访问 http://localhost:8080/actuator/health 返回健康状态
- [ ] 访问 http://localhost:8080/api/devices 返回设备列表

### 前端验证
- [ ] 前端终端显示 "Local: http://localhost:3000"
- [ ] 访问 http://localhost:3000 显示登录/首页
- [ ] 可以访问各个菜单页面
- [ ] 浏览器控制台无严重错误

### 集成验证
- [ ] 前端可以调用后端API
- [ ] WebSocket连接成功（查看浏览器Network WS标签）
- [ ] 设备模拟器功能正常
- [ ] 平台模拟器功能正常

---

**祝开发愉快！** 🎉
