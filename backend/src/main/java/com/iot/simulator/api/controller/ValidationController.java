package com.iot.simulator.api.controller;

import com.iot.simulator.api.dto.ResponseDTO;
import com.iot.simulator.message.MqttMessageDTO;
import com.iot.simulator.validation.ValidationEngine;
import com.iot.simulator.validation.ValidationResult;
import com.iot.simulator.validation.ValidationRule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 验证规则管理REST API
 * 
 * @author IoT Simulator Team
 */
@Slf4j
@RestController
@RequestMapping("/api/validation")
@CrossOrigin(origins = "*")
public class ValidationController {
    
    @Autowired
    private ValidationEngine validationEngine;
    
    /**
     * 创建验证规则
     * POST /api/validation/rules
     */
    @PostMapping("/rules")
    public ResponseEntity<ResponseDTO<String>> createRule(
            @RequestBody ValidationRule rule) {
        try {
            log.info("创建验证规则: {}", rule.getName());
            
            validationEngine.registerRule(rule);
            
            return ResponseEntity.ok(ResponseDTO.success("创建成功"));
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ResponseDTO.error(e.getMessage()));
                    
        } catch (Exception e) {
            log.error("创建验证规则失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("创建验证规则失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取所有验证规则
     * GET /api/validation/rules
     */
    @GetMapping("/rules")
    public ResponseEntity<ResponseDTO<List<ValidationRule>>> getAllRules() {
        try {
            List<ValidationRule> rules = validationEngine.getAllRules();
            return ResponseEntity.ok(ResponseDTO.success(rules));
            
        } catch (Exception e) {
            log.error("获取验证规则列表失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("获取验证规则列表失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取验证规则详情
     * GET /api/validation/rules/{ruleId}
     */
    @GetMapping("/rules/{ruleId}")
    public ResponseEntity<ResponseDTO<ValidationRule>> getRuleDetail(
            @PathVariable String ruleId) {
        try {
            ValidationRule rule = validationEngine.getRule(ruleId);
            
            if (rule == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ResponseDTO.error("验证规则不存在: " + ruleId));
            }
            
            return ResponseEntity.ok(ResponseDTO.success(rule));
            
        } catch (Exception e) {
            log.error("获取验证规则详情失败: {}", ruleId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("获取验证规则详情失败: " + e.getMessage()));
        }
    }
    
    /**
     * 更新验证规则
     * PUT /api/validation/rules/{ruleId}
     */
    @PutMapping("/rules/{ruleId}")
    public ResponseEntity<ResponseDTO<String>> updateRule(
            @PathVariable String ruleId,
            @RequestBody ValidationRule rule) {
        try {
            log.info("更新验证规则: {}", ruleId);
            
            rule.setRuleId(ruleId);
            validationEngine.updateRule(rule);
            
            return ResponseEntity.ok(ResponseDTO.success("更新成功"));
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseDTO.error(e.getMessage()));
                    
        } catch (Exception e) {
            log.error("更新验证规则失败: {}", ruleId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("更新验证规则失败: " + e.getMessage()));
        }
    }
    
    /**
     * 删除验证规则
     * DELETE /api/validation/rules/{ruleId}
     */
    @DeleteMapping("/rules/{ruleId}")
    public ResponseEntity<ResponseDTO<String>> deleteRule(
            @PathVariable String ruleId) {
        try {
            log.info("删除验证规则: {}", ruleId);
            
            validationEngine.removeRule(ruleId);
            
            return ResponseEntity.ok(ResponseDTO.success("删除成功"));
            
        } catch (Exception e) {
            log.error("删除验证规则失败: {}", ruleId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("删除验证规则失败: " + e.getMessage()));
        }
    }
    
    /**
     * 测试验证规则
     * POST /api/validation/rules/{ruleId}/test
     */
    @PostMapping("/rules/{ruleId}/test")
    public ResponseEntity<ResponseDTO<ValidationResult>> testRule(
            @PathVariable String ruleId,
            @RequestBody Map<String, String> request) {
        try {
            String sampleMessage = request.get("sampleMessage");
            
            if (sampleMessage == null || sampleMessage.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ResponseDTO.error("测试消息不能为空"));
            }
            
            ValidationRule rule = validationEngine.getRule(ruleId);
            if (rule == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ResponseDTO.error("验证规则不存在: " + ruleId));
            }
            
            // 创建临时消息DTO
            MqttMessageDTO testMessage = MqttMessageDTO.builder()
                    .messageId("test-" + System.currentTimeMillis())
                    .payload(sampleMessage)
                    .build();
            
            // 执行验证
            ValidationResult result = validationEngine.validate(testMessage, rule);
            
            log.info("测试验证规则: ruleId={}, result={}", ruleId, result.getIsValid());
            
            return ResponseEntity.ok(ResponseDTO.success(result));
            
        } catch (Exception e) {
            log.error("测试验证规则失败: {}", ruleId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("测试验证规则失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取验证统计信息
     * GET /api/validation/statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<ResponseDTO<Map<String, Object>>> getStatistics() {
        try {
            Map<String, Object> statistics = validationEngine.getStatistics();
            return ResponseEntity.ok(ResponseDTO.success(statistics));
            
        } catch (Exception e) {
            log.error("获取验证统计信息失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("获取验证统计信息失败: " + e.getMessage()));
        }
    }
    
    /**
     * 关联主题到验证规则
     * POST /api/validation/topics
     */
    @PostMapping("/topics")
    public ResponseEntity<ResponseDTO<String>> associateTopicToRule(
            @RequestBody Map<String, String> request) {
        try {
            String topic = request.get("topic");
            String ruleId = request.get("ruleId");
            
            if (topic == null || topic.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ResponseDTO.error("主题不能为空"));
            }
            
            log.info("关联主题到验证规则: topic={}, ruleId={}", topic, ruleId);
            
            validationEngine.associateTopicToRule(topic, ruleId);
            
            return ResponseEntity.ok(ResponseDTO.success("关联成功"));
            
        } catch (Exception e) {
            log.error("关联主题到验证规则失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDTO.error("关联失败: " + e.getMessage()));
        }
    }
}
