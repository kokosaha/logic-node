package com.iot.simulator.api.controller;

import com.iot.simulator.api.dto.ResponseDTO;
import com.iot.simulator.subscriber.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订阅客户端管理REST API
 * 
 * @author IoT Simulator Team
 */
@Slf4j
@RestController
@RequestMapping("/api/subscribers")
@CrossOrigin(origins = "*")
public class SubscriberController {
    
    @Autowired
    private SubscriberManager subscriberManager;
    
    /**
     * 创建订阅客户端
     * POST /api/subscribers
     */
    @PostMapping
    public ResponseEntity<ResponseDTO<Map<String, String>>> createSubscriber(
            @RequestBody SubscriberConfig config) {
        try {
            log.info("创建订阅客户端: {}", config.getName());
            
            String subscriberId = subscriberManager.createSubscriber(config);
            
            Map<String, String> result = new HashMap<>();
            result.put("subscriberId", subscriberId);
            result.put("status", "created");
            
            return ResponseEntity.ok(ResponseDTO.success(result));
            
        } catch (Exception e) {
            log.error("创建订阅客户端失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("创建订阅客户端失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取所有订阅客户端
     * GET /api/subscribers
     */
    @GetMapping
    public ResponseEntity<ResponseDTO<List<SubscriberInfo>>> getAllSubscribers() {
        try {
            List<SubscriberInfo> subscribers = subscriberManager.getAllSubscribers();
            return ResponseEntity.ok(ResponseDTO.success(subscribers));
            
        } catch (Exception e) {
            log.error("获取订阅客户端列表失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("获取订阅客户端列表失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取单个订阅客户端详情
     * GET /api/subscribers/{subscriberId}
     */
    @GetMapping("/{subscriberId}")
    public ResponseEntity<ResponseDTO<SubscriberInfo>> getSubscriberInfo(
            @PathVariable String subscriberId) {
        try {
            SubscriberInfo info = subscriberManager.getSubscriberInfo(subscriberId);
            return ResponseEntity.ok(ResponseDTO.success(info));
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseDTO.error("订阅客户端不存在: " + subscriberId));
                    
        } catch (Exception e) {
            log.error("获取订阅客户端详情失败: {}", subscriberId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("获取订阅客户端详情失败: " + e.getMessage()));
        }
    }
    
    /**
     * 更新订阅客户端配置
     * PUT /api/subscribers/{subscriberId}
     */
    @PutMapping("/{subscriberId}")
    public ResponseEntity<ResponseDTO<String>> updateSubscriber(
            @PathVariable String subscriberId,
            @RequestBody SubscriberConfig config) {
        try {
            log.info("更新订阅客户端配置: {}", subscriberId);
            
            // 先删除旧的，再创建新的
            subscriberManager.deleteSubscriber(subscriberId);
            config.setSubscriberId(subscriberId);
            subscriberManager.createSubscriber(config);
            
            return ResponseEntity.ok(ResponseDTO.success("更新成功"));
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseDTO.error("订阅客户端不存在: " + subscriberId));
                    
        } catch (Exception e) {
            log.error("更新订阅客户端失败: {}", subscriberId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("更新订阅客户端失败: " + e.getMessage()));
        }
    }
    
    /**
     * 删除订阅客户端
     * DELETE /api/subscribers/{subscriberId}
     */
    @DeleteMapping("/{subscriberId}")
    public ResponseEntity<ResponseDTO<String>> deleteSubscriber(
            @PathVariable String subscriberId) {
        try {
            log.info("删除订阅客户端: {}", subscriberId);
            
            subscriberManager.deleteSubscriber(subscriberId);
            
            return ResponseEntity.ok(ResponseDTO.success("删除成功"));
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseDTO.error("订阅客户端不存在: " + subscriberId));
                    
        } catch (Exception e) {
            log.error("删除订阅客户端失败: {}", subscriberId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("删除订阅客户端失败: " + e.getMessage()));
        }
    }
    
    /**
     * 启动订阅客户端
     * POST /api/subscribers/{subscriberId}/start
     */
    @PostMapping("/{subscriberId}/start")
    public ResponseEntity<ResponseDTO<String>> startSubscriber(
            @PathVariable String subscriberId) {
        try {
            log.info("启动订阅客户端: {}", subscriberId);
            
            subscriberManager.startSubscriber(subscriberId);
            
            return ResponseEntity.ok(ResponseDTO.success("启动成功"));
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseDTO.error("订阅客户端不存在: " + subscriberId));
                    
        } catch (Exception e) {
            log.error("启动订阅客户端失败: {}", subscriberId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("启动订阅客户端失败: " + e.getMessage()));
        }
    }
    
    /**
     * 停止订阅客户端
     * POST /api/subscribers/{subscriberId}/stop
     */
    @PostMapping("/{subscriberId}/stop")
    public ResponseEntity<ResponseDTO<String>> stopSubscriber(
            @PathVariable String subscriberId) {
        try {
            log.info("停止订阅客户端: {}", subscriberId);
            
            subscriberManager.stopSubscriber(subscriberId);
            
            return ResponseEntity.ok(ResponseDTO.success("停止成功"));
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseDTO.error("订阅客户端不存在: " + subscriberId));
                    
        } catch (Exception e) {
            log.error("停止订阅客户端失败: {}", subscriberId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("停止订阅客户端失败: " + e.getMessage()));
        }
    }
    
    /**
     * 更新订阅主题
     * PUT /api/subscribers/{subscriberId}/topics
     */
    @PutMapping("/{subscriberId}/topics")
    public ResponseEntity<ResponseDTO<String>> updateTopics(
            @PathVariable String subscriberId,
            @RequestBody List<TopicConfig> topics) {
        try {
            log.info("更新订阅客户端主题: {}, topics={}", subscriberId, topics.size());
            
            subscriberManager.updateTopics(subscriberId, topics);
            
            return ResponseEntity.ok(ResponseDTO.success("更新主题成功"));
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseDTO.error("订阅客户端不存在: " + subscriberId));
                    
        } catch (Exception e) {
            log.error("更新订阅主题失败: {}", subscriberId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("更新订阅主题失败: " + e.getMessage()));
        }
    }
    
    /**
     * 订阅新主题
     * POST /api/subscribers/{subscriberId}/topics
     */
    @PostMapping("/{subscriberId}/topics")
    public ResponseEntity<ResponseDTO<String>> subscribeTopic(
            @PathVariable String subscriberId,
            @RequestBody TopicConfig topicConfig) {
        try {
            log.info("订阅新主题: {}, topic={}", subscriberId, topicConfig.getTopic());
            
            // 获取当前配置，添加新主题
            SubscriberInfo info = subscriberManager.getSubscriberInfo(subscriberId);
            List<TopicConfig> topics = info.getConfig().getTopics();
            topics.add(topicConfig);
            
            subscriberManager.updateTopics(subscriberId, topics);
            
            return ResponseEntity.ok(ResponseDTO.success("订阅主题成功"));
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseDTO.error("订阅客户端不存在: " + subscriberId));
                    
        } catch (Exception e) {
            log.error("订阅主题失败: {}", subscriberId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("订阅主题失败: " + e.getMessage()));
        }
    }
    
    /**
     * 取消订阅主题
     * DELETE /api/subscribers/{subscriberId}/topics/{topic}
     */
    @DeleteMapping("/{subscriberId}/topics/{topic}")
    public ResponseEntity<ResponseDTO<String>> unsubscribeTopic(
            @PathVariable String subscriberId,
            @PathVariable String topic) {
        try {
            log.info("取消订阅主题: {}, topic={}", subscriberId, topic);
            
            // URL编码的topic需要解码（如果包含特殊字符）
            String decodedTopic = java.net.URLDecoder.decode(topic, "UTF-8");
            
            // 获取当前配置，移除指定主题
            SubscriberInfo info = subscriberManager.getSubscriberInfo(subscriberId);
            List<TopicConfig> topics = info.getConfig().getTopics();
            topics.removeIf(t -> t.getTopic().equals(decodedTopic));
            
            subscriberManager.updateTopics(subscriberId, topics);
            
            return ResponseEntity.ok(ResponseDTO.success("取消订阅成功"));
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseDTO.error("订阅客户端不存在: " + subscriberId));
                    
        } catch (Exception e) {
            log.error("取消订阅主题失败: {}", subscriberId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("取消订阅主题失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取订阅统计信息
     * GET /api/subscribers/{subscriberId}/statistics
     */
    @GetMapping("/{subscriberId}/statistics")
    public ResponseEntity<ResponseDTO<SubscriberStatistics>> getStatistics(
            @PathVariable String subscriberId) {
        try {
            SubscriberInfo info = subscriberManager.getSubscriberInfo(subscriberId);
            SubscriberStatistics statistics = info.getStatistics();
            
            return ResponseEntity.ok(ResponseDTO.success(statistics));
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseDTO.error("订阅客户端不存在: " + subscriberId));
                    
        } catch (Exception e) {
            log.error("获取统计信息失败: {}", subscriberId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("获取统计信息失败: " + e.getMessage()));
        }
    }
    
    /**
     * 批量导入订阅客户端配置
     * POST /api/subscribers/import
     */
    @PostMapping("/import")
    public ResponseEntity<ResponseDTO<Map<String, Object>>> importSubscribers(
            @RequestBody Map<String, List<SubscriberConfig>> request) {
        try {
            List<SubscriberConfig> configs = request.get("configs");
            log.info("批量导入订阅客户端: {} 个", configs.size());
            
            List<String> subscriberIds = subscriberManager.importSubscribers(configs);
            
            Map<String, Object> result = new HashMap<>();
            result.put("total", configs.size());
            result.put("success", subscriberIds.size());
            result.put("subscriberIds", subscriberIds);
            
            return ResponseEntity.ok(ResponseDTO.success(result));
            
        } catch (Exception e) {
            log.error("批量导入订阅客户端失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("批量导入失败: " + e.getMessage()));
        }
    }
}
