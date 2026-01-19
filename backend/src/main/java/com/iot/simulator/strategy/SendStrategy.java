package com.iot.simulator.strategy;

/**
 * 发送策略接口 - 定义数据发送时机的标准方法
 * 
 * @author IoT Simulator Team
 */
public interface SendStrategy {
    
    /**
     * 判断是否应该发送数据
     * 
     * @param lastSendTime 上次发送时间（毫秒时间戳）
     * @return true表示应该发送，false表示不发送
     */
    boolean shouldSend(long lastSendTime);
    
    /**
     * 获取下次发送的延迟时间
     * 
     * @return 延迟时间（毫秒）
     */
    long getNextSendDelay();
    
    /**
     * 获取策略类型
     * 
     * @return 策略类型（如：fixed_interval、random_interval、scheduled）
     */
    String getStrategyType();
}
