package com.iot.simulator.api.controller;

import com.iot.simulator.api.dto.DeviceDTO;
import com.iot.simulator.api.dto.ResponseDTO;
import com.iot.simulator.api.dto.SimulatorStatsDTO;
import com.iot.simulator.config.SimulatorConfig;
import com.iot.simulator.device.Device;
import com.iot.simulator.device.DeviceManager;
import com.iot.simulator.service.SimulatorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 模拟器控制器 - 提供REST API
 * 
 * @author IoT Simulator Team
 */
@Slf4j
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class SimulatorController {
    
    private final SimulatorService simulatorService;
    
    public SimulatorController(SimulatorService simulatorService) {
        this.simulatorService = simulatorService;
    }
    
    /**
     * 从配置文件加载设备
     */
    @PostMapping("/config/load")
    public ResponseDTO<Void> loadConfig() {
        try {
            simulatorService.loadFromConfig();
            return ResponseDTO.success();
        } catch (Exception e) {
            log.error("加载配置失败: {}", e.getMessage(), e);
            return ResponseDTO.error("加载配置失败: " + e.getMessage());
        }
    }
    
    /**
     * 从自定义配置加载设备
     */
    @PostMapping("/config/custom")
    public ResponseDTO<Void> loadCustomConfig(@RequestBody SimulatorConfig config) {
        try {
            simulatorService.loadFromCustomConfig(config);
            return ResponseDTO.success();
        } catch (Exception e) {
            log.error("加载自定义配置失败: {}", e.getMessage(), e);
            return ResponseDTO.error("加载自定义配置失败: " + e.getMessage());
        }
    }
    
    /**
     * 启动所有设备
     */
    @PostMapping("/devices/start")
    public ResponseDTO<Void> startAllDevices() {
        try {
            simulatorService.startAll();
            return ResponseDTO.success();
        } catch (Exception e) {
            log.error("启动设备失败: {}", e.getMessage(), e);
            return ResponseDTO.error("启动设备失败: " + e.getMessage());
        }
    }
    
    /**
     * 停止所有设备
     */
    @PostMapping("/devices/stop")
    public ResponseDTO<Void> stopAllDevices() {
        try {
            simulatorService.stopAll();
            return ResponseDTO.success();
        } catch (Exception e) {
            log.error("停止设备失败: {}", e.getMessage(), e);
            return ResponseDTO.error("停止设备失败: " + e.getMessage());
        }
    }
    
    /**
     * 启动单个设备
     */
    @PostMapping("/devices/{deviceId}/start")
    public ResponseDTO<Void> startDevice(@PathVariable String deviceId) {
        try {
            simulatorService.startDevice(deviceId);
            return ResponseDTO.success();
        } catch (Exception e) {
            log.error("启动设备 {} 失败: {}", deviceId, e.getMessage(), e);
            return ResponseDTO.error("启动设备失败: " + e.getMessage());
        }
    }
    
    /**
     * 停止单个设备
     */
    @PostMapping("/devices/{deviceId}/stop")
    public ResponseDTO<Void> stopDevice(@PathVariable String deviceId) {
        try {
            simulatorService.stopDevice(deviceId);
            return ResponseDTO.success();
        } catch (Exception e) {
            log.error("停止设备 {} 失败: {}", deviceId, e.getMessage(), e);
            return ResponseDTO.error("停止设备失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有设备列表
     */
    @GetMapping("/devices")
    public ResponseDTO<List<DeviceDTO>> getAllDevices() {
        try {
            List<Device> devices = simulatorService.getAllDevices();
            List<DeviceDTO> deviceDTOs = devices.stream()
                    .map(DeviceDTO::from)
                    .collect(Collectors.toList());
            return ResponseDTO.success(deviceDTOs);
        } catch (Exception e) {
            log.error("获取设备列表失败: {}", e.getMessage(), e);
            return ResponseDTO.error("获取设备列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取单个设备详情
     */
    @GetMapping("/devices/{deviceId}")
    public ResponseDTO<DeviceDTO> getDevice(@PathVariable String deviceId) {
        try {
            Device device = simulatorService.getDevice(deviceId);
            if (device == null) {
                return ResponseDTO.error("设备不存在: " + deviceId);
            }
            return ResponseDTO.success(DeviceDTO.from(device));
        } catch (Exception e) {
            log.error("获取设备 {} 失败: {}", deviceId, e.getMessage(), e);
            return ResponseDTO.error("获取设备失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取模拟器统计信息
     */
    @GetMapping("/status")
    public ResponseDTO<SimulatorStatsDTO> getStatus() {
        try {
            DeviceManager.DeviceStats stats = simulatorService.getStats();
            return ResponseDTO.success(SimulatorStatsDTO.from(stats));
        } catch (Exception e) {
            log.error("获取状态失败: {}", e.getMessage(), e);
            return ResponseDTO.error("获取状态失败: " + e.getMessage());
        }
    }
    
    /**
     * 清除所有设备
     */
    @PostMapping("/devices/clear")
    public ResponseDTO<Void> clearAllDevices() {
        try {
            simulatorService.clearAll();
            return ResponseDTO.success();
        } catch (Exception e) {
            log.error("清除设备失败: {}", e.getMessage(), e);
            return ResponseDTO.error("清除设备失败: " + e.getMessage());
        }
    }
    
    /**
     * 健康检查
     */
    @GetMapping("/health")
    public ResponseDTO<String> health() {
        return ResponseDTO.success("OK");
    }
}
