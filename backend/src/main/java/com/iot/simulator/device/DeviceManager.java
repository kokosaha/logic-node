package com.iot.simulator.device;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

/**
 * 设备管理器 - 使用线程池管理多个设备
 * 
 * @author IoT Simulator Team
 */
@Slf4j
@Component
public class DeviceManager {
    
    /**
     * 设备列表
     */
    private final Map<String, Device> devices = new ConcurrentHashMap<>();
    
    /**
     * 线程池执行器
     */
    private ExecutorService executorService;
    
    /**
     * 线程池配置
     */
    private int corePoolSize = 10;
    private int maxPoolSize = 50;
    private int queueCapacity = 100;
    
    /**
     * 运行状态
     */
    private volatile boolean initialized = false;
    
    /**
     * 初始化设备管理器
     */
    public void initialize(int corePoolSize, int maxPoolSize, int queueCapacity) {
        if (initialized) {
            log.warn("设备管理器已经初始化");
            return;
        }
        
        this.corePoolSize = corePoolSize;
        this.maxPoolSize = maxPoolSize;
        this.queueCapacity = queueCapacity;
        
        // 创建线程池
        executorService = new ThreadPoolExecutor(
            corePoolSize,
            maxPoolSize,
            60L,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(queueCapacity),
            new ThreadFactory() {
                private int counter = 0;
                
                @Override
                public Thread newThread(Runnable r) {
                    return new Thread(r, "DeviceManager-Thread-" + (++counter));
                }
            },
            new ThreadPoolExecutor.CallerRunsPolicy()
        );
        
        initialized = true;
        log.info("设备管理器初始化成功，线程池配置: core={}, max={}, queue={}", 
            corePoolSize, maxPoolSize, queueCapacity);
    }
    
    /**
     * 添加设备
     */
    public void addDevice(Device device) {
        if (!initialized) {
            throw new IllegalStateException("设备管理器未初始化");
        }
        
        String deviceId = device.getDeviceId();
        
        if (devices.containsKey(deviceId)) {
            log.warn("设备 {} 已存在", deviceId);
            return;
        }
        
        devices.put(deviceId, device);
        log.info("添加设备: {}", deviceId);
    }
    
    /**
     * 移除设备
     */
    public void removeDevice(String deviceId) {
        Device device = devices.remove(deviceId);
        if (device != null) {
            // 停止设备
            if (device.getStatus() == Device.DeviceStatus.RUNNING) {
                device.stop();
            }
            log.info("移除设备: {}", deviceId);
        }
    }
    
    /**
     * 获取设备
     */
    public Device getDevice(String deviceId) {
        return devices.get(deviceId);
    }
    
    /**
     * 获取所有设备
     */
    public List<Device> getAllDevices() {
        return new ArrayList<>(devices.values());
    }
    
    /**
     * 获取设备数量
     */
    public int getDeviceCount() {
        return devices.size();
    }
    
    /**
     * 启动所有设备
     */
    public void startAllDevices() {
        if (!initialized) {
            throw new IllegalStateException("设备管理器未初始化");
        }
        
        log.info("启动所有设备，总数: {}", devices.size());
        
        for (Device device : devices.values()) {
            try {
                device.start();
            } catch (Exception e) {
                log.error("启动设备 {} 失败: {}", device.getDeviceId(), e.getMessage(), e);
            }
        }
        
        log.info("所有设备启动完成");
    }
    
    /**
     * 停止所有设备
     */
    public void stopAllDevices() {
        log.info("停止所有设备，总数: {}", devices.size());
        
        for (Device device : devices.values()) {
            try {
                device.stop();
            } catch (Exception e) {
                log.error("停止设备 {} 失败: {}", device.getDeviceId(), e.getMessage(), e);
            }
        }
        
        log.info("所有设备停止完成");
    }
    
    /**
     * 启动单个设备
     */
    public void startDevice(String deviceId) {
        Device device = devices.get(deviceId);
        if (device == null) {
            throw new IllegalArgumentException("设备不存在: " + deviceId);
        }
        
        device.start();
    }
    
    /**
     * 停止单个设备
     */
    public void stopDevice(String deviceId) {
        Device device = devices.get(deviceId);
        if (device == null) {
            throw new IllegalArgumentException("设备不存在: " + deviceId);
        }
        
        device.stop();
    }
    
    /**
     * 清除所有设备
     */
    public void clearAllDevices() {
        log.info("清除所有设备");
        
        // 先停止所有设备
        stopAllDevices();
        
        // 清空设备列表
        devices.clear();
        
        log.info("所有设备已清除");
    }
    
    /**
     * 获取统计信息
     */
    public DeviceStats getStats() {
        DeviceStats stats = new DeviceStats();
        
        for (Device device : devices.values()) {
            stats.totalDevices++;
            
            switch (device.getStatus()) {
                case RUNNING:
                    stats.runningDevices++;
                    break;
                case STOPPED:
                    stats.stoppedDevices++;
                    break;
                case ERROR:
                    stats.errorDevices++;
                    break;
                case IDLE:
                    stats.idleDevices++;
                    break;
            }
            
            stats.totalSendCount += device.getSendCount().get();
            stats.totalErrorCount += device.getErrorCount().get();
        }
        
        return stats;
    }
    
    /**
     * 关闭设备管理器
     */
    public void shutdown() {
        log.info("关闭设备管理器");
        
        // 停止所有设备
        stopAllDevices();
        
        // 关闭线程池
        if (executorService != null) {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        
        initialized = false;
        log.info("设备管理器已关闭");
    }
    
    /**
     * 统计信息类
     */
    public static class DeviceStats {
        public int totalDevices = 0;
        public int runningDevices = 0;
        public int stoppedDevices = 0;
        public int errorDevices = 0;
        public int idleDevices = 0;
        public long totalSendCount = 0;
        public long totalErrorCount = 0;
    }
}
