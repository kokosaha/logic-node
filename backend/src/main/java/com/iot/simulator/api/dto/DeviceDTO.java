package com.iot.simulator.api.dto;

import com.iot.simulator.device.Device;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 设备DTO
 * 
 * @author IoT Simulator Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceDTO {
    
    /**
     * 设备ID
     */
    private String deviceId;
    
    /**
     * 协议类型
     */
    private String protocol;
    
    /**
     * 设备状态
     */
    private String status;
    
    /**
     * 发送计数
     */
    private Long sendCount;
    
    /**
     * 错误计数
     */
    private Long errorCount;
    
    /**
     * 上次发送时间
     */
    private Long lastSendTime;
    
    /**
     * 从Device对象转换
     */
    public static DeviceDTO from(Device device) {
        return DeviceDTO.builder()
                .deviceId(device.getDeviceId())
                .protocol(device.getProtocol().getProtocolName())
                .status(device.getStatus().name())
                .sendCount(device.getSendCount().get())
                .errorCount(device.getErrorCount().get())
                .lastSendTime(device.getLastSendTime())
                .build();
    }
}
