package com.iot.simulator.subscriber;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * MQTT连接配置类
 * 
 * @author IoT Simulator Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MqttConnectionConfig {
    
    /**
     * Broker地址 (如: tcp://localhost:1883)
     */
    private String brokerUrl;
    
    /**
     * MQTT客户端ID
     */
    private String clientId;
    
    /**
     * 用户名（可选）
     */
    private String username;
    
    /**
     * 密码（可选）
     */
    private String password;
    
    /**
     * 是否清除会话（默认true）
     */
    @Builder.Default
    private Boolean cleanSession = true;
    
    /**
     * 心跳间隔（秒，默认60）
     */
    @Builder.Default
    private Integer keepAliveInterval = 60;
    
    /**
     * 连接超时（秒，默认30）
     */
    @Builder.Default
    private Integer connectionTimeout = 30;
    
    /**
     * 最大重连延迟（毫秒，默认10000）
     */
    @Builder.Default
    private Integer maxReconnectDelay = 10000;
}
