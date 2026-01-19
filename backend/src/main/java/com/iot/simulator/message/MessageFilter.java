package com.iot.simulator.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 消息过滤器 - 用于过滤和查询消息
 * 
 * @author IoT Simulator Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageFilter {
    
    /**
     * 订阅客户端ID
     */
    private String subscriberId;
    
    /**
     * 主题过滤（支持模糊匹配）
     */
    private String topic;
    
    /**
     * 设备ID过滤
     */
    private String deviceId;
    
    /**
     * 验证状态过滤（null表示全部，true表示通过，false表示失败）
     */
    private Boolean isValid;
    
    /**
     * 开始时间（毫秒时间戳）
     */
    private Long startTime;
    
    /**
     * 结束时间（毫秒时间戳）
     */
    private Long endTime;
    
    /**
     * Payload内容包含的关键字
     */
    private String payloadContains;
    
    /**
     * 限制返回数量（默认100）
     */
    @Builder.Default
    private int limit = 100;
    
    /**
     * 检查消息是否匹配过滤条件
     * 
     * @param message 消息
     * @return true表示匹配，false表示不匹配
     */
    public boolean matches(MqttMessageDTO message) {
        // 主题过滤
        if (topic != null && !topic.isEmpty()) {
            if (!message.getTopic().contains(topic)) {
                return false;
            }
        }
        
        // 设备ID过滤
        if (deviceId != null && !deviceId.isEmpty()) {
            if (message.getDeviceId() == null || !message.getDeviceId().equals(deviceId)) {
                return false;
            }
        }
        
        // 验证状态过滤
        if (isValid != null) {
            if (message.getValidationResult() == null) {
                return false;
            }
            if (!isValid.equals(message.getValidationResult().getIsValid())) {
                return false;
            }
        }
        
        // 时间范围过滤
        if (startTime != null && message.getTimestamp() < startTime) {
            return false;
        }
        if (endTime != null && message.getTimestamp() > endTime) {
            return false;
        }
        
        // Payload内容过滤
        if (payloadContains != null && !payloadContains.isEmpty()) {
            if (message.getPayload() == null || !message.getPayload().contains(payloadContains)) {
                return false;
            }
        }
        
        return true;
    }
}
