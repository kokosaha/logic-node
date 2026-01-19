package com.iot.simulator.message;

import com.iot.simulator.validation.ValidationResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * MQTT消息数据传输对象
 * 
 * @author IoT Simulator Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MqttMessageDTO {
    
    /**
     * 消息ID（UUID）
     */
    private String messageId;
    
    /**
     * 订阅客户端ID
     */
    private String subscriberId;
    
    /**
     * 主题
     */
    private String topic;
    
    /**
     * 消息内容（Payload）
     */
    private String payload;
    
    /**
     * QoS等级
     */
    private Integer qos;
    
    /**
     * 是否为保留消息
     */
    private Boolean retained;
    
    /**
     * 接收时间戳（毫秒）
     */
    private Long timestamp;
    
    /**
     * 设备ID（从主题或payload中解析）
     */
    private String deviceId;
    
    /**
     * 验证结果（如果进行了验证）
     */
    private ValidationResult validationResult;
    
    /**
     * 从主题中提取设备ID
     * 假设主题格式为: iot/devices/{deviceId}/xxx
     */
    public void extractDeviceIdFromTopic() {
        if (topic != null && topic.contains("/")) {
            String[] parts = topic.split("/");
            // 查找devices后面的部分作为deviceId
            for (int i = 0; i < parts.length - 1; i++) {
                if ("devices".equals(parts[i]) && i + 1 < parts.length) {
                    this.deviceId = parts[i + 1];
                    break;
                }
            }
        }
    }
}
