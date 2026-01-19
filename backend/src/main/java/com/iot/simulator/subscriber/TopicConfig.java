package com.iot.simulator.subscriber;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Topic配置类 - 订阅主题配置
 * 
 * @author IoT Simulator Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopicConfig {
    
    /**
     * 主题（支持通配符 +/#）
     */
    private String topic;
    
    /**
     * QoS等级 (0, 1, 2)
     */
    private Integer qos;
    
    /**
     * 主题描述
     */
    private String description;
    
    /**
     * 关联的验证规则ID（可选）
     */
    private String validationRuleId;
}
