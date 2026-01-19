package com.iot.simulator.api.controller;

import com.iot.simulator.api.dto.ResponseDTO;
import com.iot.simulator.message.MessageBuffer;
import com.iot.simulator.message.MessageFilter;
import com.iot.simulator.message.MqttMessageDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 消息查询REST API
 * 
 * @author IoT Simulator Team
 */
@Slf4j
@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "*")
public class MessageController {
    
    @Autowired
    private MessageBuffer messageBuffer;
    
    /**
     * 获取消息历史
     * GET /api/messages?subscriberId=xxx&topic=xxx&limit=100&offset=0
     */
    @GetMapping
    public ResponseEntity<ResponseDTO<List<MqttMessageDTO>>> getMessages(
            @RequestParam String subscriberId,
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) Boolean isValid,
            @RequestParam(required = false) Long startTime,
            @RequestParam(required = false) Long endTime,
            @RequestParam(required = false) String payloadContains,
            @RequestParam(defaultValue = "100") int limit) {
        try {
            MessageFilter filter = MessageFilter.builder()
                    .subscriberId(subscriberId)
                    .topic(topic)
                    .deviceId(deviceId)
                    .isValid(isValid)
                    .startTime(startTime)
                    .endTime(endTime)
                    .payloadContains(payloadContains)
                    .limit(limit)
                    .build();
            
            List<MqttMessageDTO> messages;
            if (topic == null && deviceId == null && isValid == null && 
                startTime == null && endTime == null && payloadContains == null) {
                // 无过滤条件，直接获取最近的消息
                messages = messageBuffer.getRecentMessages(subscriberId, limit);
            } else {
                // 有过滤条件，使用过滤器
                messages = messageBuffer.getMessagesByFilter(filter);
            }
            
            return ResponseEntity.ok(ResponseDTO.success(messages));
            
        } catch (Exception e) {
            log.error("获取消息历史失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("获取消息历史失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取消息详情
     * GET /api/messages/{messageId}
     */
    @GetMapping("/{messageId}")
    public ResponseEntity<ResponseDTO<MqttMessageDTO>> getMessageDetail(
            @PathVariable String messageId,
            @RequestParam String subscriberId) {
        try {
            // 从缓冲区中查找指定消息ID的消息
            List<MqttMessageDTO> messages = messageBuffer.getMessagesByFilter(
                    MessageFilter.builder()
                            .subscriberId(subscriberId)
                            .limit(1000)
                            .build()
            );
            
            MqttMessageDTO message = messages.stream()
                    .filter(m -> m.getMessageId().equals(messageId))
                    .findFirst()
                    .orElse(null);
            
            if (message == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ResponseDTO.error("消息不存在: " + messageId));
            }
            
            return ResponseEntity.ok(ResponseDTO.success(message));
            
        } catch (Exception e) {
            log.error("获取消息详情失败: {}", messageId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("获取消息详情失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取验证失败的消息
     * GET /api/messages/invalid?subscriberId=xxx&ruleId=xxx
     */
    @GetMapping("/invalid")
    public ResponseEntity<ResponseDTO<List<MqttMessageDTO>>> getInvalidMessages(
            @RequestParam String subscriberId,
            @RequestParam(required = false) String ruleId,
            @RequestParam(defaultValue = "100") int limit) {
        try {
            MessageFilter filter = MessageFilter.builder()
                    .subscriberId(subscriberId)
                    .isValid(false)
                    .limit(limit)
                    .build();
            
            List<MqttMessageDTO> messages = messageBuffer.getMessagesByFilter(filter);
            
            // 如果指定了ruleId，进一步过滤
            if (ruleId != null && !ruleId.isEmpty()) {
                messages.removeIf(m -> m.getValidationResult() == null || 
                        !ruleId.equals(m.getValidationResult().getRuleId()));
            }
            
            return ResponseEntity.ok(ResponseDTO.success(messages));
            
        } catch (Exception e) {
            log.error("获取验证失败消息失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("获取验证失败消息失败: " + e.getMessage()));
        }
    }
    
    /**
     * 清空消息缓冲区
     * DELETE /api/messages?subscriberId=xxx
     */
    @DeleteMapping
    public ResponseEntity<ResponseDTO<String>> clearMessages(
            @RequestParam String subscriberId) {
        try {
            log.info("清空订阅客户端 {} 的消息缓冲区", subscriberId);
            
            messageBuffer.clear(subscriberId);
            
            return ResponseEntity.ok(ResponseDTO.success("清空成功"));
            
        } catch (Exception e) {
            log.error("清空消息缓冲区失败: {}", subscriberId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("清空消息缓冲区失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取消息缓冲区统计信息
     * GET /api/messages/stats?subscriberId=xxx
     */
    @GetMapping("/stats")
    public ResponseEntity<ResponseDTO<Map<String, Integer>>> getMessageStats(
            @RequestParam String subscriberId) {
        try {
            int size = messageBuffer.getSize(subscriberId);
            int capacity = messageBuffer.getCapacity(subscriberId);
            
            Map<String, Integer> stats = new HashMap<>();
            stats.put("size", size);
            stats.put("capacity", capacity);
            stats.put("usagePercent", capacity > 0 ? (size * 100 / capacity) : 0);
            
            return ResponseEntity.ok(ResponseDTO.success(stats));
            
        } catch (Exception e) {
            log.error("获取消息缓冲区统计失败: {}", subscriberId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("获取统计信息失败: " + e.getMessage()));
        }
    }
}
