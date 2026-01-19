package com.iot.simulator.message;

/**
 * 消息处理器接口 - 用于扩展消息处理逻辑
 * 
 * @author IoT Simulator Team
 */
public interface MessageProcessor {
    
    /**
     * 处理消息
     * 
     * @param message 消息
     * @param context 处理上下文
     */
    void process(MqttMessageDTO message, MessageRouter.ProcessContext context);
    
    /**
     * 获取处理器顺序（数值越小越先执行）
     * 
     * @return 顺序值
     */
    default int getOrder() {
        return 100;
    }
}
