package com.iot.simulator.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.iot.simulator.device.DeviceConfig;
import lombok.Data;

import java.util.Map;

/**
 * 模拟器配置类 - 对应simulator-config.json
 * 
 * @author IoT Simulator Team
 */
@Data
public class SimulatorConfig {
    
    /**
     * 设备数量（批量模式）
     */
    @JsonProperty("deviceCount")
    private Integer deviceCount;
    
    /**
     * 设备配置模式（batch: 批量生成, list: 列表配置）
     */
    @JsonProperty("deviceConfigMode")
    private String deviceConfigMode;
    
    /**
     * 协议类型
     */
    @JsonProperty("protocol")
    private String protocol;
    
    /**
     * MQTT配置
     */
    @JsonProperty("mqtt")
    private MqttConfigSection mqtt;
    
    /**
     * 数据生成配置
     */
    @JsonProperty("dataGeneration")
    private DataGenerationSection dataGeneration;
    
    /**
     * 发送策略配置
     */
    @JsonProperty("sendStrategy")
    private SendStrategySection sendStrategy;
    
    /**
     * 设备ID模式（批量模式）
     */
    @JsonProperty("deviceIdPattern")
    private String deviceIdPattern;
    
    /**
     * MQTT配置段
     */
    @Data
    public static class MqttConfigSection {
        @JsonProperty("brokerUrl")
        private String brokerUrl;
        
        @JsonProperty("username")
        private String username;
        
        @JsonProperty("password")
        private String password;
        
        @JsonProperty("clientIdPrefix")
        private String clientIdPrefix;
        
        @JsonProperty("qos")
        private Integer qos;
        
        @JsonProperty("topic")
        private String topic;
        
        @JsonProperty("cleanSession")
        private Boolean cleanSession;
        
        @JsonProperty("connectionTimeout")
        private Integer connectionTimeout;
        
        @JsonProperty("keepAliveInterval")
        private Integer keepAliveInterval;
    }
    
    /**
     * 数据生成配置段
     */
    @Data
    public static class DataGenerationSection {
        @JsonProperty("type")
        private String type;
        
        @JsonProperty("template")
        private Map<String, Object> template;
    }
    
    /**
     * 发送策略配置段
     */
    @Data
    public static class SendStrategySection {
        @JsonProperty("type")
        private String type;
        
        @JsonProperty("interval")
        private Long interval;
        
        @JsonProperty("randomMin")
        private Long randomMin;
        
        @JsonProperty("randomMax")
        private Long randomMax;
        
        @JsonProperty("cron")
        private String cron;
    }
}
