package com.iot.simulator.api.dto;

import com.iot.simulator.device.DeviceManager;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 模拟器统计DTO
 * 
 * @author IoT Simulator Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SimulatorStatsDTO {
    
    /**
     * 总设备数
     */
    private Integer totalDevices;
    
    /**
     * 运行中设备数
     */
    private Integer runningDevices;
    
    /**
     * 已停止设备数
     */
    private Integer stoppedDevices;
    
    /**
     * 错误设备数
     */
    private Integer errorDevices;
    
    /**
     * 空闲设备数
     */
    private Integer idleDevices;
    
    /**
     * 总发送计数
     */
    private Long totalSendCount;
    
    /**
     * 总错误计数
     */
    private Long totalErrorCount;
    
    /**
     * 从DeviceStats转换
     */
    public static SimulatorStatsDTO from(DeviceManager.DeviceStats stats) {
        return SimulatorStatsDTO.builder()
                .totalDevices(stats.totalDevices)
                .runningDevices(stats.runningDevices)
                .stoppedDevices(stats.stoppedDevices)
                .errorDevices(stats.errorDevices)
                .idleDevices(stats.idleDevices)
                .totalSendCount(stats.totalSendCount)
                .totalErrorCount(stats.totalErrorCount)
                .build();
    }
}
