package com.iot.simulator.subscriber;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 订阅客户端统计信息
 * 
 * @author IoT Simulator Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriberStatistics {
    
    /**
     * 总接收消息数
     */
    @Builder.Default
    private AtomicLong totalMessages = new AtomicLong(0);
    
    /**
     * 验证通过的消息数
     */
    @Builder.Default
    private AtomicLong validMessages = new AtomicLong(0);
    
    /**
     * 验证失败的消息数
     */
    @Builder.Default
    private AtomicLong invalidMessages = new AtomicLong(0);
    
    /**
     * 按主题统计消息数
     */
    @Builder.Default
    private Map<String, Long> topicStats = new HashMap<>();
    
    /**
     * 消息速率（消息/秒）
     */
    private Double messageRate;
    
    /**
     * 验证通过率（百分比）
     */
    private Double validationPassRate;
    
    /**
     * 启动时间戳
     */
    private Long startTime;
    
    /**
     * 最后接收消息时间戳
     */
    private Long lastMessageTime;
    
    /**
     * 增加消息计数
     */
    public void incrementMessage(String topic) {
        totalMessages.incrementAndGet();
        topicStats.merge(topic, 1L, Long::sum);
        lastMessageTime = System.currentTimeMillis();
    }
    
    /**
     * 增加验证通过计数
     */
    public void incrementValidMessage() {
        validMessages.incrementAndGet();
    }
    
    /**
     * 增加验证失败计数
     */
    public void incrementInvalidMessage() {
        invalidMessages.incrementAndGet();
    }
    
    /**
     * 计算统计指标
     */
    public void calculateMetrics() {
        long total = totalMessages.get();
        if (total > 0) {
            validationPassRate = (validMessages.get() * 100.0) / total;
        } else {
            validationPassRate = 0.0;
        }
        
        if (startTime != null) {
            long runningTime = (System.currentTimeMillis() - startTime) / 1000; // 秒
            if (runningTime > 0) {
                messageRate = total / (double) runningTime;
            } else {
                messageRate = 0.0;
            }
        } else {
            messageRate = 0.0;
        }
    }
}
