package com.iot.simulator.data;

import com.iot.simulator.device.Device;

/**
 * 数据生成器接口 - 定义设备数据生成的标准方法
 * 
 * @author IoT Simulator Team
 */
public interface DataGenerator {
    
    /**
     * 生成设备数据
     * 
     * @param device 设备实例
     * @return 生成的数据（JSON格式字符串）
     */
    String generate(Device device);
    
    /**
     * 获取数据格式类型
     * 
     * @return 数据格式类型（如：template、json_schema、config）
     */
    String getDataFormat();
}
