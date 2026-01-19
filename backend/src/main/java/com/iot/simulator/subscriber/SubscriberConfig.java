package com.iot.simulator.subscriber;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 订阅客户端配置类
 * 
 * @author IoT Simulator Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriberConfig {
    
    /**
     * 订阅客户端ID（自动生成或指定）
     */
    private String subscriberId;
    
    /**
     * 客户端名称
     */
    private String name;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * MQTT连接配置
     */
    private MqttConnectionConfig connection;
    
    /**
     * 订阅主题列表
     */
    @Builder.Default
    private List<TopicConfig> topics = new ArrayList<>();
    
    /**
     * 是否自动启动（默认false）
     */
    @Builder.Default
    private Boolean autoStart = false;
    
    /**
     * 消息缓冲区大小（默认1000）
     */
    @Builder.Default
    private Integer messageBufferSize = 1000;
    
    /**
     * 是否启用指标统计（默认true）
     */
    @Builder.Default
    private Boolean enableMetrics = true;
}
