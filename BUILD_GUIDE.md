# 前后端统一打包构建指南

本项目支持前后端统一打包，最终生成一个可执行的 jar 文件。

## 📋 目录

1. [项目结构](#项目结构)
2. [开发模式](#开发模式)
3. [生产构建](#生产构建)
4. [部署运行](#部署运行)
5. [常见问题](#常见问题)

---

## 📂 项目结构

```
logic-node/
├── backend/                          # 后端Spring Boot项目
│   ├── pom.xml                      # Maven配置（包含前端构建插件）
│   └── src/
│       └── main/
│           ├── java/
│           └── resources/
│               ├── application.yml
│               └── static/          # 前端构建产物（自动生成，已忽略）
│
└── frontend/                         # 前端Vue项目
    ├── package.json
    ├── vite.config.js               # Vite配置（输出到backend/resources/static）
    └── src/
```

---

## 🛠️ 开发模式

开发时前后端分离运行，支持热重载。

### 1. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端运行在：`http://localhost:8080`

### 2. 启动前端开发服务器

```bash
cd frontend
npm install          # 首次运行需要安装依赖
npm run dev
```

前端运行在：`http://localhost:3000`

### 3. 访问应用

开发时访问：**`http://localhost:3000`**

- 前端页面由Vite开发服务器提供
- API请求自动代理到后端 `http://localhost:8080`
- WebSocket自动代理到后端 `ws://localhost:8080`

---

## 📦 生产构建

生产构建会自动构建前端并打包到 jar 文件中。

### 完整构建（推荐）

```bash
cd backend
mvn clean package
```

**构建过程：**
1. 清理旧的构建产物
2. 自动安装 Node.js 和 npm（版本：Node 18.19.0, npm 10.2.3）
3. 在 `frontend/` 目录执行 `npm install`
4. 在 `frontend/` 目录执行 `npm run build`
5. 前端构建产物输出到 `backend/src/main/resources/static/`
6. 编译后端Java代码
7. 打包成可执行jar文件

**构建产物：**
```
backend/target/iot-simulator-1.0.0.jar
```

### 跳过前端构建（开发用）

如果前端没有变化，可以跳过前端构建以加快速度：

```bash
cd backend
mvn clean package -DskipTests -Dfrontend.skip=true
```

> 注意：第一次构建或前端有修改时，必须完整构建。

---

## 🚀 部署运行

### 运行打包后的应用

```bash
java -jar backend/target/iot-simulator-1.0.0.jar
```

### 指定端口运行

```bash
java -jar backend/target/iot-simulator-1.0.0.jar --server.port=9090
```

### 后台运行

```bash
nohup java -jar backend/target/iot-simulator-1.0.0.jar > app.log 2>&1 &
```

### 访问应用

生产环境访问：**`http://localhost:8080`**

- 前后端统一在8080端口
- 前端静态资源由Spring Boot提供
- 无跨域问题，无需额外配置

---

## 🔍 常见问题

### Q1: 构建失败：npm install 超时

**原因：** 网络问题或npm镜像源慢

**解决方案：** 在 `frontend/` 目录手动配置npm镜像

```bash
cd frontend
npm config set registry https://registry.npmmirror.com
```

然后重新构建：

```bash
cd ../backend
mvn clean package
```

### Q2: 前端页面刷新后404

**原因：** Vue Router使用history模式，需要后端支持

**解决方案：** 已自动配置 `SpaWebConfiguration.java`，无需额外处理。如果仍有问题，检查：

1. 确认 `backend/src/main/resources/static/index.html` 存在
2. 检查 `application.yml` 中的静态资源配置

### Q3: WebSocket连接失败

**原因：** WebSocket路径被前端路由拦截

**解决方案：** 已在 `SpaWebConfiguration.java` 中排除 `ws/` 路径，无需额外处理。

### Q4: 修改前端代码后，jar包没有更新

**解决方案：** 需要重新完整构建

```bash
cd backend
mvn clean package
```

### Q5: 本地开发时，前端调用API报CORS错误

**解决方案：** 确保使用前端开发服务器（`npm run dev`），它会自动代理API请求。

如果直接访问 `http://localhost:8080`，前端是生产构建版本，需要重新构建才能看到修改。

### Q6: 想单独构建前端

```bash
cd frontend
npm run build
```

构建产物会输出到 `backend/src/main/resources/static/`

### Q7: 查看构建日志

Maven构建时会显示详细日志，包括：
- Node.js和npm安装日志
- npm install 输出
- npm run build 输出

如果构建失败，检查这些日志可以找到原因。

---

## 📊 构建流程图

```
开发模式：
  前端(3000) ─代理─> 后端(8080)
     ↓
  热重载开发
  
生产模式：
  mvn clean package
     ↓
  1. 安装Node.js/npm (backend/target/)
     ↓
  2. npm install (frontend/)
     ↓
  3. npm run build → backend/src/main/resources/static/
     ↓
  4. Maven打包 → backend/target/iot-simulator-1.0.0.jar
     ↓
  java -jar → http://localhost:8080
     ↓
  前端+后端统一服务
```

---

## 🔧 高级配置

### 自定义Node版本

修改 `backend/pom.xml` 中的版本号：

```xml
<configuration>
    <nodeVersion>v20.10.0</nodeVersion>
    <npmVersion>10.2.5</npmVersion>
</configuration>
```

### 修改前端构建输出目录

修改 `frontend/vite.config.js`：

```javascript
build: {
  outDir: '../backend/src/main/resources/static',  // 自定义输出路径
}
```

### 添加Maven Profile（跳过前端构建）

在 `backend/pom.xml` 中添加：

```xml
<profiles>
    <profile>
        <id>skip-frontend</id>
        <properties>
            <skipFrontend>true</skipFrontend>
        </properties>
    </profile>
</profiles>
```

在frontend-maven-plugin中添加：
```xml
<configuration>
    <skip>${skipFrontend}</skip>
    <!-- ... -->
</configuration>
```

使用：
```bash
mvn clean package -Pskip-frontend
```

---

## 📞 获取帮助

如果遇到其他问题，请查看：

1. Maven构建日志：查看详细的构建过程
2. 应用日志：`app.log` 或控制台输出
3. 浏览器控制台：F12查看前端错误

---

**构建成功标志：**
```
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time: XX:XX min
[INFO] Finished at: YYYY-MM-DD HH:mm:ss
[INFO] ------------------------------------------------------------------------
```

生成的jar文件：`backend/target/iot-simulator-1.0.0.jar`
