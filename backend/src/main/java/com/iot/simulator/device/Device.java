package com.iot.simulator.device;

import com.iot.simulator.data.DataGenerator;
import com.iot.simulator.protocol.Protocol;
import com.iot.simulator.strategy.SendStrategy;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.atomic.AtomicLong;

/**
 * 设备类 - 模拟设备实例
 * 
 * @author IoT Simulator Team
 */
@Slf4j
@Getter
public class Device implements Runnable {
    
    /**
     * 设备配置
     */
    private final DeviceConfig config;
    
    /**
     * 协议实例
     */
    private final Protocol protocol;
    
    /**
     * 数据生成器
     */
    private final DataGenerator dataGenerator;
    
    /**
     * 发送策略
     */
    private final SendStrategy sendStrategy;
    
    /**
     * 设备运行状态
     */
    private volatile DeviceStatus status;
    
    /**
     * 上次发送时间
     */
    private volatile long lastSendTime;
    
    /**
     * 发送计数
     */
    private final AtomicLong sendCount;
    
    /**
     * 错误计数
     */
    private final AtomicLong errorCount;
    
    /**
     * 设备线程
     */
    private volatile Thread deviceThread;
    
    /**
     * 停止标志
     */
    private volatile boolean stopped;
    
    /**
     * 构造函数
     */
    public Device(DeviceConfig config, Protocol protocol, 
                  DataGenerator dataGenerator, SendStrategy sendStrategy) {
        this.config = config;
        this.protocol = protocol;
        this.dataGenerator = dataGenerator;
        this.sendStrategy = sendStrategy;
        this.status = DeviceStatus.IDLE;
        this.lastSendTime = 0;
        this.sendCount = new AtomicLong(0);
        this.errorCount = new AtomicLong(0);
        this.stopped = false;
    }
    
    /**
     * 启动设备
     */
    public void start() {
        if (status == DeviceStatus.RUNNING) {
            log.warn("设备 {} 已经在运行中", config.getDeviceId());
            return;
        }
        
        try {
            log.info("启动设备: {}", config.getDeviceId());
            protocol.connect();
            status = DeviceStatus.RUNNING;
            stopped = false;
            
            deviceThread = new Thread(this, "Device-" + config.getDeviceId());
            deviceThread.start();
            
            log.info("设备 {} 启动成功", config.getDeviceId());
        } catch (Exception e) {
            log.error("设备 {} 启动失败: {}", config.getDeviceId(), e.getMessage(), e);
            status = DeviceStatus.ERROR;
            errorCount.incrementAndGet();
        }
    }
    
    /**
     * 停止设备
     */
    public void stop() {
        log.info("停止设备: {}", config.getDeviceId());
        stopped = true;
        status = DeviceStatus.STOPPED;
        
        if (deviceThread != null) {
            deviceThread.interrupt();
        }
        
        protocol.disconnect();
        log.info("设备 {} 已停止", config.getDeviceId());
    }
    
    /**
     * 设备运行主循环
     */
    @Override
    public void run() {
        log.info("设备 {} 开始运行", config.getDeviceId());
        
        while (!stopped && !Thread.currentThread().isInterrupted()) {
            try {
                // 检查是否应该发送数据
                if (sendStrategy.shouldSend(lastSendTime)) {
                    sendData();
                }
                
                // 等待下次发送
                long delay = sendStrategy.getNextSendDelay();
                Thread.sleep(delay);
                
            } catch (InterruptedException e) {
                log.info("设备 {} 线程被中断", config.getDeviceId());
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.error("设备 {} 运行异常: {}", config.getDeviceId(), e.getMessage(), e);
                errorCount.incrementAndGet();
                status = DeviceStatus.ERROR;
                
                // 发生错误后等待一段时间再重试
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        
        log.info("设备 {} 运行结束", config.getDeviceId());
    }
    
    /**
     * 发送数据
     */
    private void sendData() {
        try {
            if (!protocol.isConnected()) {
                log.warn("设备 {} 未连接，尝试重新连接", config.getDeviceId());
                protocol.connect();
            }
            
            // 生成数据
            String data = dataGenerator.generate(this);
            
            // 发送数据
            protocol.send(data.getBytes());
            
            // 更新状态
            lastSendTime = System.currentTimeMillis();
            sendCount.incrementAndGet();
            status = DeviceStatus.RUNNING;
            
            log.debug("设备 {} 发送数据: {}", config.getDeviceId(), data);
            
        } catch (Exception e) {
            log.error("设备 {} 发送数据失败: {}", config.getDeviceId(), e.getMessage(), e);
            errorCount.incrementAndGet();
            status = DeviceStatus.ERROR;
        }
    }
    
    /**
     * 获取设备ID
     */
    public String getDeviceId() {
        return config.getDeviceId();
    }
    
    /**
     * 设备状态枚举
     */
    public enum DeviceStatus {
        /**
         * 空闲
         */
        IDLE,
        
        /**
         * 运行中
         */
        RUNNING,
        
        /**
         * 已停止
         */
        STOPPED,
        
        /**
         * 错误
         */
        ERROR
    }
}
