package com.iot.simulator.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.simulator.device.DeviceConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 配置加载器 - 加载和解析JSON配置文件
 * 
 * @author IoT Simulator Team
 */
@Slf4j
@Component
public class ConfigLoader {
    
    private final ResourceLoader resourceLoader;
    private final ObjectMapper objectMapper;
    
    public ConfigLoader(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * 从文件加载模拟器配置
     * 
     * @param configPath 配置文件路径
     * @return 模拟器配置
     * @throws IOException 加载失败
     */
    public SimulatorConfig loadConfig(String configPath) throws IOException {
        log.info("加载配置文件: {}", configPath);
        
        Resource resource = resourceLoader.getResource(configPath);
        
        if (!resource.exists()) {
            throw new IOException("配置文件不存在: " + configPath);
        }
        
        try (InputStream inputStream = resource.getInputStream()) {
            SimulatorConfig config = objectMapper.readValue(inputStream, SimulatorConfig.class);
            log.info("配置文件加载成功，设备数量: {}", config.getDeviceCount());
            return config;
        }
    }
    
    /**
     * 从模拟器配置生成设备配置列表
     * 
     * @param simulatorConfig 模拟器配置
     * @return 设备配置列表
     */
    public List<DeviceConfig> generateDeviceConfigs(SimulatorConfig simulatorConfig) {
        List<DeviceConfig> deviceConfigs = new ArrayList<>();
        
        String mode = simulatorConfig.getDeviceConfigMode();
        
        if ("batch".equals(mode)) {
            // 批量生成模式
            deviceConfigs = generateBatchConfigs(simulatorConfig);
        } else if ("list".equals(mode)) {
            // 列表配置模式（暂未实现）
            log.warn("列表配置模式暂未实现");
        } else {
            log.error("未知的设备配置模式: {}", mode);
        }
        
        log.info("生成设备配置数量: {}", deviceConfigs.size());
        return deviceConfigs;
    }
    
    /**
     * 批量生成设备配置
     */
    private List<DeviceConfig> generateBatchConfigs(SimulatorConfig simulatorConfig) {
        List<DeviceConfig> configs = new ArrayList<>();
        
        int deviceCount = simulatorConfig.getDeviceCount();
        String deviceIdPattern = simulatorConfig.getDeviceIdPattern();
        
        for (int i = 0; i < deviceCount; i++) {
            // 生成设备ID
            String deviceId = deviceIdPattern.replace("{index}", String.valueOf(i));
            
            // 创建设备配置
            DeviceConfig deviceConfig = new DeviceConfig();
            deviceConfig.setDeviceId(deviceId);
            deviceConfig.setProtocol(simulatorConfig.getProtocol());
            
            // MQTT配置
            if ("mqtt".equals(simulatorConfig.getProtocol())) {
                deviceConfig.setMqttConfig(createMqttConfig(simulatorConfig.getMqtt(), deviceId));
            }
            
            // 数据生成配置
            deviceConfig.setDataGenerationConfig(createDataGenerationConfig(simulatorConfig.getDataGeneration()));
            
            // 发送策略配置
            deviceConfig.setSendStrategyConfig(createSendStrategyConfig(simulatorConfig.getSendStrategy()));
            
            configs.add(deviceConfig);
        }
        
        return configs;
    }
    
    /**
     * 创建MQTT配置
     */
    private DeviceConfig.MqttConfig createMqttConfig(
            SimulatorConfig.MqttConfigSection mqttSection, String deviceId) {
        
        return DeviceConfig.MqttConfig.builder()
                .brokerUrl(mqttSection.getBrokerUrl())
                .username(mqttSection.getUsername())
                .password(mqttSection.getPassword())
                .qos(mqttSection.getQos())
                .topic(mqttSection.getTopic())
                .cleanSession(mqttSection.getCleanSession())
                .connectionTimeout(mqttSection.getConnectionTimeout())
                .keepAliveInterval(mqttSection.getKeepAliveInterval())
                .build();
    }
    
    /**
     * 创建数据生成配置
     */
    private DeviceConfig.DataGenerationConfig createDataGenerationConfig(
            SimulatorConfig.DataGenerationSection dataGenSection) {
        
        String template = null;
        if (dataGenSection.getTemplate() != null) {
            try {
                template = objectMapper.writeValueAsString(dataGenSection.getTemplate());
            } catch (Exception e) {
                log.error("序列化模板失败: {}", e.getMessage());
            }
        }
        
        return DeviceConfig.DataGenerationConfig.builder()
                .type(dataGenSection.getType())
                .template(template)
                .build();
    }
    
    /**
     * 创建发送策略配置
     */
    private DeviceConfig.SendStrategyConfig createSendStrategyConfig(
            SimulatorConfig.SendStrategySection strategySection) {
        
        return DeviceConfig.SendStrategyConfig.builder()
                .type(strategySection.getType())
                .interval(strategySection.getInterval())
                .randomMin(strategySection.getRandomMin())
                .randomMax(strategySection.getRandomMax())
                .cron(strategySection.getCron())
                .build();
    }
}
