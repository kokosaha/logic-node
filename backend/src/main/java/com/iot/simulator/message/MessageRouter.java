package com.iot.simulator.message;

import com.iot.simulator.validation.ValidationEngine;
import com.iot.simulator.validation.ValidationResult;
import com.iot.simulator.websocket.MessageWebSocketHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 消息路由器 - 接收订阅客户端的消息并进行路由处理
 * 
 * @author IoT Simulator Team
 */
@Slf4j
@Component
public class MessageRouter {
    
    /**
     * 消息缓冲区
     */
    private final MessageBuffer messageBuffer;
    
    /**
     * 验证引擎（延迟注入，避免循环依赖）
     */
    private ValidationEngine validationEngine;
    
    /**
     * WebSocket处理器（延迟注入，避免循环依赖）
     */
    private MessageWebSocketHandler wsHandler;
    
    /**
     * 消息处理器列表
     */
    private final List<MessageProcessor> processors;
    
    @Autowired
    public MessageRouter(MessageBuffer messageBuffer) {
        this.messageBuffer = messageBuffer;
        this.processors = new ArrayList<>();
        log.info("消息路由器初始化完成");
    }
    
    /**
     * 设置验证引擎（延迟注入）
     */
    @Autowired(required = false)
    public void setValidationEngine(ValidationEngine validationEngine) {
        this.validationEngine = validationEngine;
        log.info("消息路由器：验证引擎已注入");
    }
    
    /**
     * 设置WebSocket处理器（延迟注入）
     */
    @Autowired(required = false)
    public void setWsHandler(MessageWebSocketHandler wsHandler) {
        this.wsHandler = wsHandler;
        log.info("消息路由器：WebSocket处理器已注入");
    }
    
    /**
     * 路由消息
     * 
     * @param message 消息
     */
    public void routeMessage(MqttMessageDTO message) {
        try {
            // 1. 从主题中提取设备ID
            message.extractDeviceIdFromTopic();
            
            // 2. 创建处理上下文
            ProcessContext context = new ProcessContext(message);
            
            // 3. 验证消息（如果配置了验证引擎）
            if (validationEngine != null) {
                ValidationResult validationResult = validationEngine.validateMessage(message);
                message.setValidationResult(validationResult);
                context.setValidationResult(validationResult);
            }
            
            // 4. 执行自定义处理器
            for (MessageProcessor processor : processors) {
                try {
                    processor.process(message, context);
                } catch (Exception e) {
                    log.error("消息处理器执行失败: {}", processor.getClass().getSimpleName(), e);
                }
            }
            
            // 5. 存入缓冲区
            messageBuffer.addMessage(message);
            
            // 6. 通过WebSocket推送到前端（如果配置了WebSocket处理器）
            if (wsHandler != null) {
                wsHandler.broadcastMessage(message);
            }
            
            log.debug("消息路由完成: subscriberId={}, topic={}, valid={}", 
                    message.getSubscriberId(), 
                    message.getTopic(),
                    message.getValidationResult() != null ? 
                            message.getValidationResult().getIsValid() : "N/A");
            
        } catch (Exception e) {
            log.error("消息路由失败: subscriberId={}, messageId={}", 
                    message.getSubscriberId(), message.getMessageId(), e);
        }
    }
    
    /**
     * 添加消息处理器
     * 
     * @param processor 消息处理器
     */
    public void addProcessor(MessageProcessor processor) {
        processors.add(processor);
        processors.sort((p1, p2) -> Integer.compare(p1.getOrder(), p2.getOrder()));
        log.info("添加消息处理器: {} (order={})", 
                processor.getClass().getSimpleName(), processor.getOrder());
    }
    
    /**
     * 移除消息处理器
     * 
     * @param processor 消息处理器
     */
    public void removeProcessor(MessageProcessor processor) {
        processors.remove(processor);
        log.info("移除消息处理器: {}", processor.getClass().getSimpleName());
    }
    
    /**
     * 处理上下文
     */
    public static class ProcessContext {
        private final MqttMessageDTO message;
        private ValidationResult validationResult;
        
        public ProcessContext(MqttMessageDTO message) {
            this.message = message;
        }
        
        public MqttMessageDTO getMessage() {
            return message;
        }
        
        public ValidationResult getValidationResult() {
            return validationResult;
        }
        
        public void setValidationResult(ValidationResult validationResult) {
            this.validationResult = validationResult;
        }
    }
}
