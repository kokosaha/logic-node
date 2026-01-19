========================================
IoT MQTT客户端模拟器 v1.0.0
========================================

一个功能强大的MQTT客户端模拟工具，支持：
- 多设备并发模拟
- 实时消息发送和接收
- 订阅客户端管理（模拟物联网平台）
- 消息验证和监控
- Web界面操作

========================================
快速开始
========================================

1. 环境要求
   - Java 8 或更高版本
   - MQTT Broker（Mosquitto或EMQX）

2. 验证Java安装
   
   java -version
   
   应该显示: java version "1.8" 或更高

3. 启动MQTT Broker（如果还没有）
   
   使用Docker快速启动：
   docker run -d -p 1883:1883 eclipse-mosquitto:2.0
   
   或使用docker-compose：
   docker-compose up -d

4. 运行程序
   
   Windows:
     双击 start.bat
     
   Linux/Mac:
     chmod +x start.sh
     ./start.sh
     
   或直接运行:
     java -jar iot-simulator-1.0.0.jar

5. 访问Web界面
   
   打开浏览器访问: http://localhost:8080

========================================
配置说明
========================================

1. 修改服务器端口
   
   Windows:
     set SERVER_PORT=9090
     start.bat
   
   Linux/Mac:
     SERVER_PORT=9090 ./start.sh
   
   或:
     java -jar iot-simulator-1.0.0.jar --server.port=9090

2. 修改MQTT Broker地址
   
   Windows:
     set MQTT_BROKER_URL=tcp://192.168.1.100:1883
     start.bat
   
   Linux/Mac:
     MQTT_BROKER_URL=tcp://192.168.1.100:1883 ./start.sh

3. 使用配置文件
   
   在jar文件同目录创建 application.yml:
   
   server:
     port: 8080
   
   simulator:
     mqtt:
       broker-url: tcp://localhost:1883
       username: admin
       password: password

========================================
主要功能
========================================

1. 设备模拟器
   - 批量创建虚拟设备
   - 自定义消息模板
   - 控制发送频率
   - 监控设备状态

2. 平台模拟器
   - 订阅客户端管理
   - 实时消息监控
   - 消息格式验证
   - JSON Schema支持

3. 数据生成
   - 模板化数据生成
   - 随机数据支持
   - 自定义字段类型

========================================
使用示例
========================================

1. 创建设备模拟器
   
   访问: http://localhost:8080
   菜单: 设备模拟器 > 配置管理
   
   - 点击"加载文件配置"或"应用配置"
   - 点击"全部启动"开始发送消息

2. 监控设备消息
   
   菜单: 设备模拟器 > 设备监控
   
   - 查看设备状态
   - 监控发送计数
   - 查看实时数据

3. 创建订阅客户端
   
   菜单: 平台模拟器 > 订阅客户端
   
   - 点击"新建订阅客户端"
   - 配置MQTT连接信息
   - 添加订阅主题（如: iot/devices/+/data）
   - 启动订阅

4. 监控接收消息
   
   菜单: 平台模拟器 > 消息监控
   
   - 选择订阅客户端
   - 查看实时接收的消息
   - 使用过滤器筛选
   - 导出消息数据

========================================
故障排查
========================================

问题1: 端口被占用
  错误: Address already in use
  解决: 更改端口或停止占用进程
    Windows: netstat -ano | findstr :8080
    Linux: lsof -i:8080
    然后 kill 进程或使用其他端口

问题2: MQTT连接失败
  错误: Connection refused
  解决:
    1. 检查MQTT Broker是否运行
    2. 验证地址和端口是否正确
    3. 检查防火墙设置

问题3: 前端页面无法访问
  错误: 404 Not Found
  解决:
    1. 确认jar包完整构建
    2. 检查浏览器地址是否正确
    3. 清除浏览器缓存

问题4: Java版本不兼容
  错误: Unsupported class file major version
  解决: 升级Java到1.8或更高版本

========================================
后台运行
========================================

Linux/Mac:
  nohup java -jar iot-simulator-1.0.0.jar > app.log 2>&1 &
  
  查看日志:
    tail -f app.log
  
  停止:
    ps aux | grep iot-simulator
    kill <PID>

Windows:
  使用任务计划程序或NSSM创建服务

Docker:
  docker run -d \
    -p 8080:8080 \
    -e MQTT_BROKER_URL=tcp://mqtt-broker:1883 \
    iot-simulator:1.0.0

========================================
系统要求
========================================

最低配置:
  - CPU: 1核
  - 内存: 512MB
  - 磁盘: 100MB

推荐配置:
  - CPU: 2核+
  - 内存: 1GB+
  - 磁盘: 500MB

网络要求:
  - 端口8080（Web界面）
  - 端口1883（MQTT Broker）

========================================
获取帮助
========================================

文档:
  - BUILD_GUIDE.md - 构建指南
  - DEV_GUIDE.md - 开发指南
  - DEPLOY_GUIDE.md - 部署指南
  - PLATFORM_SIMULATOR_GUIDE.md - 功能使用指南

在线支持:
  - 查看GitHub Issues
  - 阅读完整文档
  - 联系技术支持

========================================
版本信息
========================================

版本: 1.0.0
构建日期: 2026-01-19
Java版本: 1.8+
Spring Boot: 2.7.18

========================================
许可证
========================================

本软件遵循相关开源协议。

========================================
