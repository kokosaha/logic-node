package com.iot.simulator.strategy;

import lombok.extern.slf4j.Slf4j;

/**
 * 固定间隔发送策略 - 按固定时间间隔发送数据
 * 
 * @author IoT Simulator Team
 */
@Slf4j
public class FixedIntervalStrategy implements SendStrategy {
    
    /**
     * 发送间隔（毫秒）
     */
    private final long interval;
    
    /**
     * 构造函数
     * 
     * @param interval 发送间隔（毫秒）
     */
    public FixedIntervalStrategy(long interval) {
        if (interval <= 0) {
            throw new IllegalArgumentException("发送间隔必须大于0");
        }
        this.interval = interval;
        log.debug("创建固定间隔发送策略，间隔: {} ms", interval);
    }
    
    @Override
    public boolean shouldSend(long lastSendTime) {
        // 如果从未发送过，应该立即发送
        if (lastSendTime == 0) {
            return true;
        }
        
        // 检查是否达到发送间隔
        long currentTime = System.currentTimeMillis();
        long elapsedTime = currentTime - lastSendTime;
        
        return elapsedTime >= interval;
    }
    
    @Override
    public long getNextSendDelay() {
        // 固定间隔策略直接返回配置的间隔时间
        return interval;
    }
    
    @Override
    public String getStrategyType() {
        return "fixed_interval";
    }
    
    /**
     * 获取间隔时间
     * 
     * @return 间隔时间（毫秒）
     */
    public long getInterval() {
        return interval;
    }
}
