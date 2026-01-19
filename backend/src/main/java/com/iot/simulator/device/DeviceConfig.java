package com.iot.simulator.device;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 设备配置类 - 包含设备的所有配置信息
 * 
 * @author IoT Simulator Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceConfig {
    
    /**
     * 设备ID
     */
    private String deviceId;
    
    /**
     * 协议类型（mqtt、socket_tcp）
     */
    private String protocol;
    
    /**
     * MQTT配置
     */
    private MqttConfig mqttConfig;
    
    /**
     * 数据生成配置
     */
    private DataGenerationConfig dataGenerationConfig;
    
    /**
     * 发送策略配置
     */
    private SendStrategyConfig sendStrategyConfig;
    
    /**
     * MQTT配置类
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MqttConfig {
        /**
         * Broker地址
         */
        private String brokerUrl;
        
        /**
         * 用户名
         */
        private String username;
        
        /**
         * 密码
         */
        private String password;
        
        /**
         * QoS等级（0、1、2）
         */
        private Integer qos;
        
        /**
         * 主题（支持{deviceId}变量）
         */
        private String topic;
        
        /**
         * 是否清除会话
         */
        private Boolean cleanSession;
        
        /**
         * 连接超时时间（秒）
         */
        private Integer connectionTimeout;
        
        /**
         * 保活间隔（秒）
         */
        private Integer keepAliveInterval;
    }
    
    /**
     * 数据生成配置类
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DataGenerationConfig {
        /**
         * 数据生成类型（template、json_schema、config）
         */
        private String type;
        
        /**
         * 模板内容（JSON格式）
         */
        private String template;
    }
    
    /**
     * 发送策略配置类
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SendStrategyConfig {
        /**
         * 策略类型（fixed_interval、random_interval、scheduled）
         */
        private String type;
        
        /**
         * 固定间隔时间（毫秒）
         */
        private Long interval;
        
        /**
         * 随机间隔范围 - 最小值（毫秒）
         */
        private Long randomMin;
        
        /**
         * 随机间隔范围 - 最大值（毫秒）
         */
        private Long randomMax;
        
        /**
         * Cron表达式
         */
        private String cron;
    }
}
