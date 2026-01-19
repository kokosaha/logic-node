@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

REM IoT Simulator 启动脚本（生产环境）
REM 适用于 Windows

echo =========================================
echo IoT MQTT客户端模拟器
echo =========================================
echo.

REM 检查Java环境
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ 错误: 未找到Java环境
    echo.
    echo 请安装Java 8或更高版本：
    echo   - 下载地址: https://www.oracle.com/java/technologies/downloads/
    echo.
    pause
    exit /b 1
)

REM 显示Java版本
for /f "tokens=3" %%g in ('java -version 2^>^&1 ^| findstr /i "version"') do (
    set JAVA_VERSION=%%g
)
echo ✅ Java版本: %JAVA_VERSION%
echo.

REM 查找jar文件
set JAR_FILE=
if exist "iot-simulator-1.0.0.jar" (
    set JAR_FILE=iot-simulator-1.0.0.jar
) else if exist "backend\target\iot-simulator-1.0.0.jar" (
    set JAR_FILE=backend\target\iot-simulator-1.0.0.jar
) else (
    echo ❌ 错误: 未找到jar文件
    echo.
    echo 请确保以下文件存在：
    echo   - iot-simulator-1.0.0.jar
    echo   或
    echo   - backend\target\iot-simulator-1.0.0.jar
    echo.
    echo 如需构建，请执行: cd backend ^&^& mvn clean package
    echo.
    pause
    exit /b 1
)

echo 📦 使用jar文件: %JAR_FILE%
echo.

REM 设置端口
if "%SERVER_PORT%"=="" set SERVER_PORT=8080

REM MQTT配置
if "%MQTT_BROKER_URL%"=="" set MQTT_BROKER_URL=tcp://localhost:1883
echo 📡 MQTT Broker: %MQTT_BROKER_URL%
echo.

REM 启动应用
echo =========================================
echo 🚀 启动应用...
echo =========================================
echo.
echo 访问地址: http://localhost:%SERVER_PORT%
echo.
echo 按 Ctrl+C 停止应用
echo =========================================
echo.

REM JVM参数（可根据需要调整）
set JVM_OPTS=-Xmx512m -Xms256m

REM 启动
java %JVM_OPTS% -jar %JAR_FILE% ^
  --server.port=%SERVER_PORT% ^
  --simulator.mqtt.broker-url=%MQTT_BROKER_URL%

pause
