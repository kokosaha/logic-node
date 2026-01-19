package com.iot.simulator.service;

import com.iot.simulator.config.ConfigLoader;
import com.iot.simulator.config.SimulatorConfig;
import com.iot.simulator.data.TemplateDataGenerator;
import com.iot.simulator.device.Device;
import com.iot.simulator.device.DeviceConfig;
import com.iot.simulator.device.DeviceManager;
import com.iot.simulator.protocol.MqttProtocol;
import com.iot.simulator.strategy.FixedIntervalStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.List;

/**
 * 模拟器服务 - 提供模拟器的核心业务逻辑
 * 
 * @author IoT Simulator Team
 */
@Slf4j
@Service
public class SimulatorService {
    
    private final DeviceManager deviceManager;
    private final ConfigLoader configLoader;
    
    @Value("${simulator.thread-pool.core-size:10}")
    private int corePoolSize;
    
    @Value("${simulator.thread-pool.max-size:50}")
    private int maxPoolSize;
    
    @Value("${simulator.thread-pool.queue-capacity:100}")
    private int queueCapacity;
    
    @Value("${simulator.config.file-path:classpath:config/simulator-config.json}")
    private String configFilePath;
    
    public SimulatorService(DeviceManager deviceManager, ConfigLoader configLoader) {
        this.deviceManager = deviceManager;
        this.configLoader = configLoader;
    }
    
    /**
     * 初始化
     */
    @PostConstruct
    public void init() {
        log.info("初始化模拟器服务");
        deviceManager.initialize(corePoolSize, maxPoolSize, queueCapacity);
    }
    
    /**
     * 销毁
     */
    @PreDestroy
    public void destroy() {
        log.info("销毁模拟器服务");
        deviceManager.shutdown();
    }
    
    /**
     * 从配置文件加载并初始化设备
     */
    public void loadFromConfig() throws Exception {
        log.info("从配置文件加载设备: {}", configFilePath);
        
        // 清除现有设备
        deviceManager.clearAllDevices();
        
        // 加载配置
        SimulatorConfig config = configLoader.loadConfig(configFilePath);
        
        // 生成设备配置
        List<DeviceConfig> deviceConfigs = configLoader.generateDeviceConfigs(config);
        
        // 创建设备
        for (DeviceConfig deviceConfig : deviceConfigs) {
            Device device = createDevice(deviceConfig);
            deviceManager.addDevice(device);
        }
        
        log.info("设备加载完成，总数: {}", deviceConfigs.size());
    }
    
    /**
     * 从自定义配置创建设备
     */
    public void loadFromCustomConfig(SimulatorConfig config) throws Exception {
        log.info("从自定义配置加载设备");
        
        // 清除现有设备
        deviceManager.clearAllDevices();
        
        // 生成设备配置
        List<DeviceConfig> deviceConfigs = configLoader.generateDeviceConfigs(config);
        
        // 创建设备
        for (DeviceConfig deviceConfig : deviceConfigs) {
            Device device = createDevice(deviceConfig);
            deviceManager.addDevice(device);
        }
        
        log.info("设备加载完成，总数: {}", deviceConfigs.size());
    }
    
    /**
     * 创建设备实例
     */
    private Device createDevice(DeviceConfig deviceConfig) {
        // 创建协议
        MqttProtocol protocol = new MqttProtocol(
                deviceConfig.getDeviceId(),
                deviceConfig.getMqttConfig()
        );
        
        // 创建数据生成器
        TemplateDataGenerator dataGenerator = new TemplateDataGenerator(
                deviceConfig.getDataGenerationConfig().getTemplate()
        );
        
        // 创建发送策略
        FixedIntervalStrategy sendStrategy = new FixedIntervalStrategy(
                deviceConfig.getSendStrategyConfig().getInterval()
        );
        
        // 创建设备
        return new Device(deviceConfig, protocol, dataGenerator, sendStrategy);
    }
    
    /**
     * 启动所有设备
     */
    public void startAll() {
        deviceManager.startAllDevices();
    }
    
    /**
     * 停止所有设备
     */
    public void stopAll() {
        deviceManager.stopAllDevices();
    }
    
    /**
     * 启动单个设备
     */
    public void startDevice(String deviceId) {
        deviceManager.startDevice(deviceId);
    }
    
    /**
     * 停止单个设备
     */
    public void stopDevice(String deviceId) {
        deviceManager.stopDevice(deviceId);
    }
    
    /**
     * 获取所有设备
     */
    public List<Device> getAllDevices() {
        return deviceManager.getAllDevices();
    }
    
    /**
     * 获取单个设备
     */
    public Device getDevice(String deviceId) {
        return deviceManager.getDevice(deviceId);
    }
    
    /**
     * 获取统计信息
     */
    public DeviceManager.DeviceStats getStats() {
        return deviceManager.getStats();
    }
    
    /**
     * 清除所有设备
     */
    public void clearAll() {
        deviceManager.clearAllDevices();
    }
}
