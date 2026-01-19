package com.iot.simulator.subscriber;

/**
 * 订阅客户端状态枚举
 * 
 * @author IoT Simulator Team
 */
public enum SubscriberStatus {
    /**
     * 已创建，未启动
     */
    CREATED("已创建"),
    
    /**
     * 连接中
     */
    CONNECTING("连接中"),
    
    /**
     * 已连接，运行中
     */
    CONNECTED("已连接"),
    
    /**
     * 已停止
     */
    STOPPED("已停止"),
    
    /**
     * 连接失败/错误
     */
    ERROR("错误");
    
    private final String description;
    
    SubscriberStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
