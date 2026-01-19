package com.iot.simulator.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.simulator.message.MqttMessageDTO;
import com.iot.simulator.subscriber.SubscriberStatistics;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * 消息WebSocket处理器 - 实时推送消息到前端
 * 
 * @author IoT Simulator Team
 */
@Slf4j
@Component
public class MessageWebSocketHandler extends TextWebSocketHandler {
    
    /**
     * WebSocket会话集合（订阅客户端ID -> WebSocket会话集合）
     * 支持多个前端客户端同时连接
     */
    private final Map<String, CopyOnWriteArraySet<WebSocketSession>> subscriberSessions;
    
    /**
     * 所有WebSocket会话（sessionId -> WebSocketSession）
     */
    private final Map<String, WebSocketSession> allSessions;
    
    /**
     * JSON对象映射器
     */
    private final ObjectMapper objectMapper;
    
    public MessageWebSocketHandler() {
        this.subscriberSessions = new ConcurrentHashMap<>();
        this.allSessions = new ConcurrentHashMap<>();
        this.objectMapper = new ObjectMapper();
        log.info("WebSocket处理器初始化完成");
    }
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("WebSocket连接建立: sessionId={}", session.getId());
        allSessions.put(session.getId(), session);
        
        // 发送欢迎消息
        Map<String, Object> data = new HashMap<>();
        data.put("sessionId", session.getId());
        data.put("timestamp", System.currentTimeMillis());
        sendMessage(session, createWsMessage("connection_established", data));
    }
    
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        log.info("WebSocket连接关闭: sessionId={}, status={}", session.getId(), status);
        
        allSessions.remove(session.getId());
        
        // 从所有订阅者的会话集合中移除
        subscriberSessions.values().forEach(sessions -> sessions.remove(session));
    }
    
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            // 解析客户端消息
            String payload = message.getPayload();
            log.debug("收到WebSocket消息: sessionId={}, payload={}", session.getId(), payload);
            
            @SuppressWarnings("unchecked")
            Map<String, Object> request = objectMapper.readValue(payload, Map.class);
            String type = (String) request.get("type");
            
            if ("subscribe".equals(type)) {
                // 订阅特定订阅客户端的消息
                String subscriberId = (String) request.get("subscriberId");
                subscribe(session, subscriberId);
                
            } else if ("unsubscribe".equals(type)) {
                // 取消订阅
                String subscriberId = (String) request.get("subscriberId");
                unsubscribe(session, subscriberId);
                
            } else if ("ping".equals(type)) {
                // 心跳响应
                Map<String, Object> pongData = new HashMap<>();
                pongData.put("timestamp", System.currentTimeMillis());
                sendMessage(session, createWsMessage("pong", pongData));
            }
            
        } catch (Exception e) {
            log.error("处理WebSocket消息失败: sessionId={}", session.getId(), e);
            sendError(session, "处理消息失败: " + e.getMessage());
        }
    }
    
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("WebSocket传输错误: sessionId={}", session.getId(), exception);
    }
    
    /**
     * 订阅订阅客户端的消息
     * 
     * @param session WebSocket会话
     * @param subscriberId 订阅客户端ID
     */
    private void subscribe(WebSocketSession session, String subscriberId) {
        CopyOnWriteArraySet<WebSocketSession> sessions = subscriberSessions.computeIfAbsent(
                subscriberId, 
                k -> new CopyOnWriteArraySet<>()
        );
        sessions.add(session);
        
        log.info("WebSocket订阅: sessionId={}, subscriberId={}", session.getId(), subscriberId);
        
        // 发送订阅确认
        Map<String, Object> subData = new HashMap<>();
        subData.put("subscriberId", subscriberId);
        subData.put("timestamp", System.currentTimeMillis());
        sendMessage(session, createWsMessage("subscribed", subData));
    }
    
    /**
     * 取消订阅
     * 
     * @param session WebSocket会话
     * @param subscriberId 订阅客户端ID
     */
    private void unsubscribe(WebSocketSession session, String subscriberId) {
        CopyOnWriteArraySet<WebSocketSession> sessions = subscriberSessions.get(subscriberId);
        if (sessions != null) {
            sessions.remove(session);
            log.info("WebSocket取消订阅: sessionId={}, subscriberId={}", session.getId(), subscriberId);
        }
        
        // 发送取消订阅确认
        Map<String, Object> unsubData = new HashMap<>();
        unsubData.put("subscriberId", subscriberId);
        unsubData.put("timestamp", System.currentTimeMillis());
        sendMessage(session, createWsMessage("unsubscribed", unsubData));
    }
    
    /**
     * 广播消息到所有订阅了该订阅客户端的前端
     * 
     * @param message MQTT消息
     */
    public void broadcastMessage(MqttMessageDTO message) {
        String subscriberId = message.getSubscriberId();
        CopyOnWriteArraySet<WebSocketSession> sessions = subscriberSessions.get(subscriberId);
        
        if (sessions == null || sessions.isEmpty()) {
            return;
        }
        
        // 创建WebSocket消息
        Map<String, Object> wsMessage = createWsMessage("mqtt_message", message);
        
        // 广播到所有订阅的会话
        for (WebSocketSession session : sessions) {
            sendMessage(session, wsMessage);
        }
        
        log.debug("广播消息: subscriberId={}, sessions={}", subscriberId, sessions.size());
    }
    
    /**
     * 推送订阅客户端状态更新
     * 
     * @param subscriberId 订阅客户端ID
     * @param status 状态
     * @param statistics 统计信息
     */
    public void pushStatusUpdate(String subscriberId, String status, SubscriberStatistics statistics) {
        CopyOnWriteArraySet<WebSocketSession> sessions = subscriberSessions.get(subscriberId);
        
        if (sessions == null || sessions.isEmpty()) {
            return;
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("subscriberId", subscriberId);
        data.put("status", status);
        data.put("statistics", statistics);
        data.put("timestamp", System.currentTimeMillis());
        
        Map<String, Object> wsMessage = createWsMessage("status_update", data);
        
        for (WebSocketSession session : sessions) {
            sendMessage(session, wsMessage);
        }
        
        log.debug("推送状态更新: subscriberId={}, status={}", subscriberId, status);
    }
    
    /**
     * 推送验证失败通知
     * 
     * @param message 消息
     */
    public void pushValidationFailed(MqttMessageDTO message) {
        String subscriberId = message.getSubscriberId();
        CopyOnWriteArraySet<WebSocketSession> sessions = subscriberSessions.get(subscriberId);
        
        if (sessions == null || sessions.isEmpty()) {
            return;
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("messageId", message.getMessageId());
        data.put("subscriberId", subscriberId);
        data.put("topic", message.getTopic());
        data.put("errors", message.getValidationResult().getErrors());
        data.put("timestamp", message.getTimestamp());
        
        Map<String, Object> wsMessage = createWsMessage("validation_failed", data);
        
        for (WebSocketSession session : sessions) {
            sendMessage(session, wsMessage);
        }
        
        log.debug("推送验证失败通知: subscriberId={}, messageId={}", subscriberId, message.getMessageId());
    }
    
    /**
     * 创建WebSocket消息
     * 
     * @param type 消息类型
     * @param data 数据
     * @return WebSocket消息Map
     */
    private Map<String, Object> createWsMessage(String type, Object data) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", type);
        message.put("data", data);
        message.put("timestamp", System.currentTimeMillis());
        return message;
    }
    
    /**
     * 发送消息到WebSocket会话
     * 
     * @param session WebSocket会话
     * @param message 消息对象
     */
    private void sendMessage(WebSocketSession session, Object message) {
        if (!session.isOpen()) {
            return;
        }
        
        try {
            String json = objectMapper.writeValueAsString(message);
            session.sendMessage(new TextMessage(json));
        } catch (IOException e) {
            log.error("发送WebSocket消息失败: sessionId={}", session.getId(), e);
        }
    }
    
    /**
     * 发送错误消息
     * 
     * @param session WebSocket会话
     * @param error 错误信息
     */
    private void sendError(WebSocketSession session, String error) {
        Map<String, Object> errorData = new HashMap<>();
        errorData.put("message", error);
        sendMessage(session, createWsMessage("error", errorData));
    }
    
    /**
     * 获取当前连接数
     * 
     * @return 连接数
     */
    public int getConnectionCount() {
        return allSessions.size();
    }
    
    /**
     * 获取订阅某个订阅客户端的连接数
     * 
     * @param subscriberId 订阅客户端ID
     * @return 连接数
     */
    public int getSubscriberConnectionCount(String subscriberId) {
        CopyOnWriteArraySet<WebSocketSession> sessions = subscriberSessions.get(subscriberId);
        return sessions != null ? sessions.size() : 0;
    }
}
