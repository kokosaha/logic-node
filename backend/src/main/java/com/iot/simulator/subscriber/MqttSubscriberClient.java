package com.iot.simulator.subscriber;

import com.iot.simulator.message.MessageRouter;
import com.iot.simulator.message.MqttMessageDTO;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MQTT订阅客户端 - 管理单个订阅客户端实例
 * 
 * @author IoT Simulator Team
 */
@Slf4j
public class MqttSubscriberClient {
    
    /**
     * 订阅客户端ID
     */
    private final String subscriberId;
    
    /**
     * 订阅客户端配置
     */
    private final SubscriberConfig config;
    
    /**
     * MQTT客户端
     */
    private IMqttClient mqttClient;
    
    /**
     * 当前状态
     */
    private SubscriberStatus status;
    
    /**
     * 已订阅的主题 (topic -> TopicConfig)
     */
    private final Map<String, TopicConfig> subscribedTopics;
    
    /**
     * 统计信息
     */
    private final SubscriberStatistics statistics;
    
    /**
     * 消息路由器
     */
    private final MessageRouter messageRouter;
    
    /**
     * 构造函数
     */
    public MqttSubscriberClient(SubscriberConfig config, MessageRouter messageRouter) {
        this.subscriberId = config.getSubscriberId();
        this.config = config;
        this.messageRouter = messageRouter;
        this.status = SubscriberStatus.CREATED;
        this.subscribedTopics = new ConcurrentHashMap<>();
        this.statistics = SubscriberStatistics.builder()
                .startTime(System.currentTimeMillis())
                .build();
        
        log.info("创建订阅客户端: {} ({})", subscriberId, config.getName());
    }
    
    /**
     * 连接到MQTT Broker
     */
    public synchronized void connect() throws Exception {
        if (status == SubscriberStatus.CONNECTED) {
            log.warn("订阅客户端 {} 已连接", subscriberId);
            return;
        }
        
        try {
            log.info("订阅客户端 {} 正在连接MQTT Broker: {}", 
                    subscriberId, config.getConnection().getBrokerUrl());
            
            status = SubscriberStatus.CONNECTING;
            
            // 创建持久化对象
            MemoryPersistence persistence = new MemoryPersistence();
            
            // 创建MQTT客户端
            mqttClient = new MqttClient(
                    config.getConnection().getBrokerUrl(),
                    config.getConnection().getClientId(),
                    persistence
            );
            
            // 配置连接选项
            MqttConnectOptions connOpts = new MqttConnectOptions();
            
            // 设置用户名和密码
            if (config.getConnection().getUsername() != null && 
                    !config.getConnection().getUsername().isEmpty()) {
                connOpts.setUserName(config.getConnection().getUsername());
            }
            if (config.getConnection().getPassword() != null && 
                    !config.getConnection().getPassword().isEmpty()) {
                connOpts.setPassword(config.getConnection().getPassword().toCharArray());
            }
            
            // 设置连接参数
            connOpts.setCleanSession(config.getConnection().getCleanSession());
            connOpts.setConnectionTimeout(config.getConnection().getConnectionTimeout());
            connOpts.setKeepAliveInterval(config.getConnection().getKeepAliveInterval());
            connOpts.setAutomaticReconnect(true);
            connOpts.setMaxReconnectDelay(config.getConnection().getMaxReconnectDelay());
            
            // 设置回调
            mqttClient.setCallback(new MqttCallback() {
                @Override
                public void connectionLost(Throwable cause) {
                    log.warn("订阅客户端 {} MQTT连接丢失: {}", subscriberId, cause.getMessage());
                    status = SubscriberStatus.ERROR;
                }
                
                @Override
                public void messageArrived(String topic, MqttMessage message) throws Exception {
                    handleMessage(topic, message);
                }
                
                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {
                    // 订阅客户端不发送消息
                }
            });
            
            // 连接
            mqttClient.connect(connOpts);
            
            status = SubscriberStatus.CONNECTED;
            log.info("订阅客户端 {} MQTT连接成功", subscriberId);
            
            // 订阅配置的主题
            subscribeTopics(config.getTopics());
            
        } catch (MqttException e) {
            status = SubscriberStatus.ERROR;
            log.error("订阅客户端 {} MQTT连接失败: {}", subscriberId, e.getMessage(), e);
            throw new Exception("MQTT连接失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 断开连接
     */
    public synchronized void disconnect() {
        if (mqttClient != null && mqttClient.isConnected()) {
            try {
                log.info("订阅客户端 {} 正在断开MQTT连接", subscriberId);
                mqttClient.disconnect();
                mqttClient.close();
                status = SubscriberStatus.STOPPED;
                log.info("订阅客户端 {} MQTT连接已断开", subscriberId);
            } catch (MqttException e) {
                log.error("订阅客户端 {} 断开MQTT连接失败: {}", subscriberId, e.getMessage(), e);
            }
        }
    }
    
    /**
     * 订阅主题
     */
    public synchronized void subscribeTopic(String topic, int qos) throws Exception {
        if (!isConnected()) {
            throw new Exception("MQTT未连接");
        }
        
        try {
            mqttClient.subscribe(topic, qos);
            subscribedTopics.put(topic, TopicConfig.builder()
                    .topic(topic)
                    .qos(qos)
                    .build());
            log.info("订阅客户端 {} 订阅主题成功: {} (QoS: {})", subscriberId, topic, qos);
        } catch (MqttException e) {
            log.error("订阅客户端 {} 订阅主题失败: {}", subscriberId, e.getMessage(), e);
            throw new Exception("订阅主题失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 取消订阅主题
     */
    public synchronized void unsubscribeTopic(String topic) throws Exception {
        if (!isConnected()) {
            throw new Exception("MQTT未连接");
        }
        
        try {
            mqttClient.unsubscribe(topic);
            subscribedTopics.remove(topic);
            log.info("订阅客户端 {} 取消订阅主题: {}", subscriberId, topic);
        } catch (MqttException e) {
            log.error("订阅客户端 {} 取消订阅主题失败: {}", subscriberId, e.getMessage(), e);
            throw new Exception("取消订阅失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 批量订阅主题
     */
    public synchronized void subscribeTopics(List<TopicConfig> topics) throws Exception {
        if (topics == null || topics.isEmpty()) {
            return;
        }
        
        for (TopicConfig topicConfig : topics) {
            subscribeTopic(topicConfig.getTopic(), topicConfig.getQos());
        }
    }
    
    /**
     * 处理接收到的消息
     */
    private void handleMessage(String topic, MqttMessage message) {
        try {
            // 创建消息DTO
            MqttMessageDTO messageDTO = MqttMessageDTO.builder()
                    .messageId(UUID.randomUUID().toString())
                    .subscriberId(subscriberId)
                    .topic(topic)
                    .payload(new String(message.getPayload()))
                    .qos(message.getQos())
                    .retained(message.isRetained())
                    .timestamp(System.currentTimeMillis())
                    .build();
            
            // 更新统计
            if (config.getEnableMetrics()) {
                statistics.incrementMessage(topic);
            }
            
            // 路由消息
            messageRouter.routeMessage(messageDTO);
            
            log.debug("订阅客户端 {} 接收消息: topic={}, size={}", 
                    subscriberId, topic, message.getPayload().length);
            
        } catch (Exception e) {
            log.error("订阅客户端 {} 处理消息失败: {}", subscriberId, e.getMessage(), e);
        }
    }
    
    /**
     * 下发指令到设备（通过订阅客户端发布消息）
     */
    public void publishCommand(String topic, String payload, int qos) throws Exception {
        if (!isConnected()) {
            throw new Exception("MQTT未连接");
        }
        
        try {
            MqttMessage message = new MqttMessage(payload.getBytes());
            message.setQos(qos);
            message.setRetained(false);
            
            mqttClient.publish(topic, message);
            log.info("订阅客户端 {} 下发指令: topic={}, size={}", 
                    subscriberId, topic, payload.length());
            
        } catch (MqttException e) {
            log.error("订阅客户端 {} 下发指令失败: {}", subscriberId, e.getMessage(), e);
            throw new Exception("下发指令失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 检查连接状态
     */
    public boolean isConnected() {
        return mqttClient != null && mqttClient.isConnected();
    }
    
    /**
     * 获取订阅客户端ID
     */
    public String getSubscriberId() {
        return subscriberId;
    }
    
    /**
     * 获取配置
     */
    public SubscriberConfig getConfig() {
        return config;
    }
    
    /**
     * 获取状态
     */
    public SubscriberStatus getStatus() {
        return status;
    }
    
    /**
     * 获取已订阅的主题
     */
    public List<String> getSubscribedTopics() {
        return new ArrayList<>(subscribedTopics.keySet());
    }
    
    /**
     * 获取统计信息
     */
    public SubscriberStatistics getStatistics() {
        if (config.getEnableMetrics()) {
            statistics.calculateMetrics();
        }
        return statistics;
    }
}
