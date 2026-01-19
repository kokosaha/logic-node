package com.iot.simulator.protocol;

/**
 * 协议接口 - 定义设备通信协议的标准方法
 * 
 * @author IoT Simulator Team
 */
public interface Protocol {
    
    /**
     * 建立连接
     * 
     * @throws Exception 连接失败时抛出异常
     */
    void connect() throws Exception;
    
    /**
     * 断开连接
     */
    void disconnect();
    
    /**
     * 发送数据
     * 
     * @param data 要发送的数据（字节数组）
     * @throws Exception 发送失败时抛出异常
     */
    void send(byte[] data) throws Exception;
    
    /**
     * 检查连接状态
     * 
     * @return true表示已连接，false表示未连接
     */
    boolean isConnected();
    
    /**
     * 获取协议名称
     * 
     * @return 协议名称
     */
    String getProtocolName();
}
