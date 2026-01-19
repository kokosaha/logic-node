package com.iot.simulator.subscriber;

import com.iot.simulator.message.MessageRouter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 订阅客户端管理器 - 管理多个订阅客户端实例
 * 
 * @author IoT Simulator Team
 */
@Slf4j
@Component
public class SubscriberManager {
    
    /**
     * 订阅客户端实例池 (subscriberId -> MqttSubscriberClient)
     */
    private final Map<String, MqttSubscriberClient> subscribers;
    
    /**
     * 消息路由器
     */
    private final MessageRouter messageRouter;
    
    @Autowired
    public SubscriberManager(MessageRouter messageRouter) {
        this.subscribers = new ConcurrentHashMap<>();
        this.messageRouter = messageRouter;
        log.info("订阅客户端管理器初始化完成");
    }
    
    /**
     * 创建订阅客户端
     * 
     * @param config 订阅客户端配置
     * @return 订阅客户端ID
     */
    public String createSubscriber(SubscriberConfig config) {
        // 生成订阅客户端ID（如果未指定）
        if (config.getSubscriberId() == null || config.getSubscriberId().isEmpty()) {
            config.setSubscriberId(generateSubscriberId());
        }
        
        String subscriberId = config.getSubscriberId();
        
        // 检查是否已存在
        if (subscribers.containsKey(subscriberId)) {
            throw new IllegalArgumentException("订阅客户端ID已存在: " + subscriberId);
        }
        
        // 创建订阅客户端实例
        MqttSubscriberClient client = new MqttSubscriberClient(config, messageRouter);
        subscribers.put(subscriberId, client);
        
        log.info("创建订阅客户端成功: {} ({})", subscriberId, config.getName());
        
        // 如果配置了自动启动，则启动
        if (config.getAutoStart()) {
            try {
                startSubscriber(subscriberId);
            } catch (Exception e) {
                log.error("自动启动订阅客户端失败: {}", subscriberId, e);
            }
        }
        
        return subscriberId;
    }
    
    /**
     * 启动订阅客户端
     * 
     * @param subscriberId 订阅客户端ID
     */
    public void startSubscriber(String subscriberId) throws Exception {
        MqttSubscriberClient client = getSubscriberClient(subscriberId);
        client.connect();
        log.info("启动订阅客户端: {}", subscriberId);
    }
    
    /**
     * 停止订阅客户端
     * 
     * @param subscriberId 订阅客户端ID
     */
    public void stopSubscriber(String subscriberId) {
        MqttSubscriberClient client = getSubscriberClient(subscriberId);
        client.disconnect();
        log.info("停止订阅客户端: {}", subscriberId);
    }
    
    /**
     * 删除订阅客户端
     * 
     * @param subscriberId 订阅客户端ID
     */
    public void deleteSubscriber(String subscriberId) {
        MqttSubscriberClient client = subscribers.get(subscriberId);
        if (client == null) {
            throw new IllegalArgumentException("订阅客户端不存在: " + subscriberId);
        }
        
        // 先停止
        if (client.isConnected()) {
            client.disconnect();
        }
        
        // 从池中移除
        subscribers.remove(subscriberId);
        log.info("删除订阅客户端: {}", subscriberId);
    }
    
    /**
     * 获取订阅客户端状态
     * 
     * @param subscriberId 订阅客户端ID
     * @return 订阅客户端状态
     */
    public SubscriberStatus getSubscriberStatus(String subscriberId) {
        MqttSubscriberClient client = getSubscriberClient(subscriberId);
        return client.getStatus();
    }
    
    /**
     * 获取所有订阅客户端信息
     * 
     * @return 订阅客户端信息列表
     */
    public List<SubscriberInfo> getAllSubscribers() {
        return subscribers.values().stream()
                .map(this::buildSubscriberInfo)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取订阅客户端详情
     * 
     * @param subscriberId 订阅客户端ID
     * @return 订阅客户端信息
     */
    public SubscriberInfo getSubscriberInfo(String subscriberId) {
        MqttSubscriberClient client = getSubscriberClient(subscriberId);
        return buildSubscriberInfo(client);
    }
    
    /**
     * 更新订阅主题
     * 
     * @param subscriberId 订阅客户端ID
     * @param topics 主题配置列表
     */
    public void updateTopics(String subscriberId, List<TopicConfig> topics) throws Exception {
        MqttSubscriberClient client = getSubscriberClient(subscriberId);
        
        if (!client.isConnected()) {
            throw new Exception("订阅客户端未连接");
        }
        
        // 获取当前订阅的主题
        Set<String> currentTopics = new HashSet<>(client.getSubscribedTopics());
        Set<String> newTopics = topics.stream()
                .map(TopicConfig::getTopic)
                .collect(Collectors.toSet());
        
        // 找出需要取消订阅的主题
        Set<String> toUnsubscribe = new HashSet<>(currentTopics);
        toUnsubscribe.removeAll(newTopics);
        
        // 找出需要新订阅的主题
        Set<String> toSubscribe = new HashSet<>(newTopics);
        toSubscribe.removeAll(currentTopics);
        
        // 取消订阅
        for (String topic : toUnsubscribe) {
            client.unsubscribeTopic(topic);
        }
        
        // 新订阅
        for (TopicConfig topicConfig : topics) {
            if (toSubscribe.contains(topicConfig.getTopic())) {
                client.subscribeTopic(topicConfig.getTopic(), topicConfig.getQos());
            }
        }
        
        log.info("更新订阅客户端 {} 的主题: 新增 {}, 移除 {}", 
                subscriberId, toSubscribe.size(), toUnsubscribe.size());
    }
    
    /**
     * 批量导入订阅客户端配置
     * 
     * @param configs 订阅客户端配置列表
     * @return 创建的订阅客户端ID列表
     */
    public List<String> importSubscribers(List<SubscriberConfig> configs) {
        List<String> subscriberIds = new ArrayList<>();
        
        for (SubscriberConfig config : configs) {
            try {
                String subscriberId = createSubscriber(config);
                subscriberIds.add(subscriberId);
            } catch (Exception e) {
                log.error("导入订阅客户端失败: {}", config.getName(), e);
            }
        }
        
        log.info("批量导入订阅客户端完成: 成功 {}/{}", subscriberIds.size(), configs.size());
        return subscriberIds;
    }
    
    /**
     * 获取订阅客户端实例
     */
    private MqttSubscriberClient getSubscriberClient(String subscriberId) {
        MqttSubscriberClient client = subscribers.get(subscriberId);
        if (client == null) {
            throw new IllegalArgumentException("订阅客户端不存在: " + subscriberId);
        }
        return client;
    }
    
    /**
     * 生成订阅客户端ID
     */
    private String generateSubscriberId() {
        return "subscriber-" + UUID.randomUUID().toString().substring(0, 8);
    }
    
    /**
     * 构建订阅客户端信息
     */
    private SubscriberInfo buildSubscriberInfo(MqttSubscriberClient client) {
        return SubscriberInfo.builder()
                .subscriberId(client.getSubscriberId())
                .name(client.getConfig().getName())
                .description(client.getConfig().getDescription())
                .status(client.getStatus())
                .connected(client.isConnected())
                .subscribedTopics(client.getSubscribedTopics())
                .statistics(client.getStatistics())
                .config(client.getConfig())
                .build();
    }
    
    /**
     * 清理资源
     */
    @PreDestroy
    public void cleanup() {
        log.info("订阅客户端管理器正在清理资源...");
        
        for (MqttSubscriberClient client : subscribers.values()) {
            try {
                if (client.isConnected()) {
                    client.disconnect();
                }
            } catch (Exception e) {
                log.error("清理订阅客户端失败: {}", client.getSubscriberId(), e);
            }
        }
        
        subscribers.clear();
        log.info("订阅客户端管理器清理完成");
    }
}
