# 后端依赖库

## Maven依赖配置

### Spring Boot基础依赖

#### spring-boot-starter-web
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```
**用途**：
- 提供Spring MVC和REST API支持
- 内嵌Tomcat服务器
- JSON序列化/反序列化

---

#### spring-boot-starter-websocket ⏳
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-websocket</artifactId>
</dependency>
```
**用途**：
- WebSocket支持
- 实时消息推送
- STOMP协议支持

---

#### spring-boot-starter-actuator ✅
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```
**用途**：
- 健康检查端点 `/actuator/health`
- 应用监控和管理
- 指标收集

---

### MQTT客户端

#### Eclipse Paho MQTT ✅
```xml
<dependency>
    <groupId>org.eclipse.paho</groupId>
    <artifactId>org.eclipse.paho.client.mqttv3</artifactId>
    <version>1.2.5</version>
</dependency>
```
**用途**：
- MQTT 3.1.1协议支持
- 连接MQTT Broker
- 消息发布和订阅

**官方文档**：https://www.eclipse.org/paho/

---

### JSON处理

#### Jackson ✅
```xml
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
</dependency>
```
**用途**：
- JSON序列化和反序列化
- 配置文件解析
- REST API响应格式化

**内置于Spring Boot**，无需指定版本

---

#### Everit JSON Schema ⏳
```xml
<dependency>
    <groupId>com.github.erosb</groupId>
    <artifactId>everit-json-schema</artifactId>
    <version>1.14.1</version>
</dependency>
```
**用途**：
- JSON Schema验证
- 基于Schema生成数据
- 数据格式校验

---

### 代码简化

#### Lombok ✅
```xml
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>
```
**用途**：
- 自动生成getter/setter
- 自动生成toString/equals/hashCode
- Builder模式支持
- `@Data`、`@Slf4j` 等注解

**常用注解**：
- `@Data` - 生成getter/setter/toString/equals/hashCode
- `@Builder` - 生成Builder模式
- `@Slf4j` - 自动生成日志对象
- `@NoArgsConstructor`、`@AllArgsConstructor` - 构造函数

---

### 日志

#### SLF4J + Logback ✅
```xml
<!-- Spring Boot自动包含 -->
```
**用途**：
- 日志门面（SLF4J）
- 日志实现（Logback）
- 日志级别控制

**配置示例**（`application.yml`）：
```yaml
logging:
  level:
    com.iot.simulator: DEBUG
    org.eclipse.paho: INFO
  file:
    name: logs/simulator.log
```

---

### 网络通信（可选）

#### Netty ⏳
```xml
<dependency>
    <groupId>io.netty</groupId>
    <artifactId>netty-all</artifactId>
    <version>4.1.100.Final</version>
</dependency>
```
**用途**：
- Socket TCP协议实现
- 高性能异步IO
- 粘包/拆包处理

---

### 工具库

#### Apache Commons Lang ⏳
```xml
<dependency>
    <groupId>org.apache.commons</groupId>
    <artifactId>commons-lang3</artifactId>
    <version>3.14.0</version>
</dependency>
```
**用途**：
- 字符串处理工具
- 数组和集合工具
- 日期时间工具

---

#### Guava ⏳
```xml
<dependency>
    <groupId>com.google.guava</groupId>
    <artifactId>guava</artifactId>
    <version>32.1.3-jre</version>
</dependency>
```
**用途**：
- 增强的集合类
- 缓存工具
- 事件总线

---

### 测试依赖

#### Spring Boot Test ⏳
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```
**用途**：
- 单元测试
- 集成测试
- Mock工具

---

## 完整pom.xml示例

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>2.7.18</version>
        <relativePath/>
    </parent>
    
    <groupId>com.iot</groupId>
    <artifactId>simulator</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <name>IoT Client Simulator</name>
    
    <properties>
        <java.version>1.8</java.version>
        <maven.compiler.source>1.8</maven.compiler.source>
        <maven.compiler.target>1.8</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>
    
    <dependencies>
        <!-- Spring Boot Web -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        
        <!-- Spring Boot Actuator -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        
        <!-- MQTT Client -->
        <dependency>
            <groupId>org.eclipse.paho</groupId>
            <artifactId>org.eclipse.paho.client.mqttv3</artifactId>
            <version>1.2.5</version>
        </dependency>
        
        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        
        <!-- Test -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## 依赖版本管理

### Spring Boot版本
- **当前版本**：2.7.18
- **原因**：兼容Java 8

### Java版本
- **当前版本**：Java 8 (1.8)
- **编译目标**：1.8

---

## 依赖冲突处理

### 排除传递依赖
如果遇到依赖冲突，可以排除传递依赖：
```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>some-library</artifactId>
    <version>1.0.0</version>
    <exclusions>
        <exclusion>
            <groupId>conflict-group</groupId>
            <artifactId>conflict-artifact</artifactId>
        </exclusion>
    </exclusions>
</dependency>
```

### 统一版本管理
在 `<properties>` 中定义版本：
```xml
<properties>
    <paho.version>1.2.5</paho.version>
</properties>

<dependency>
    <groupId>org.eclipse.paho</groupId>
    <artifactId>org.eclipse.paho.client.mqttv3</artifactId>
    <version>${paho.version}</version>
</dependency>
```

---

## 相关文档

- [项目结构](project-structure.md)
- [核心接口设计](core-interfaces.md)
- [实现细节](implementation-details.md)
