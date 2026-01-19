package com.iot.simulator.subscriber;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 订阅客户端信息 - 用于返回给前端的DTO
 * 
 * @author IoT Simulator Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriberInfo {
    
    /**
     * 订阅客户端ID
     */
    private String subscriberId;
    
    /**
     * 名称
     */
    private String name;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * 状态
     */
    private SubscriberStatus status;
    
    /**
     * 是否已连接
     */
    private Boolean connected;
    
    /**
     * 已订阅的主题列表
     */
    private List<String> subscribedTopics;
    
    /**
     * 统计信息
     */
    private SubscriberStatistics statistics;
    
    /**
     * 完整配置（可选）
     */
    private SubscriberConfig config;
}
