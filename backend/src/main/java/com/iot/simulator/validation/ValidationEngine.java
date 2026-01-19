package com.iot.simulator.validation;

import com.iot.simulator.message.MqttMessageDTO;
import com.iot.simulator.subscriber.SubscriberStatistics;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 验证引擎 - 管理验证规则并执行消息验证
 * 
 * @author IoT Simulator Team
 */
@Slf4j
@Component
public class ValidationEngine {
    
    /**
     * 验证规则缓存（ruleId -> ValidationRule）
     */
    private final Map<String, ValidationRule> validationRules;
    
    /**
     * Schema验证器
     */
    private final SchemaValidator schemaValidator;
    
    /**
     * 主题到规则的映射（topic -> ruleId）
     * 用于快速查找某个主题应使用的验证规则
     */
    private final Map<String, String> topicRuleMapping;
    
    @Autowired
    public ValidationEngine(SchemaValidator schemaValidator) {
        this.validationRules = new ConcurrentHashMap<>();
        this.schemaValidator = schemaValidator;
        this.topicRuleMapping = new ConcurrentHashMap<>();
        log.info("验证引擎初始化完成");
    }
    
    /**
     * 注册验证规则
     * 
     * @param rule 验证规则
     */
    public void registerRule(ValidationRule rule) {
        if (rule.getRuleId() == null || rule.getRuleId().isEmpty()) {
            throw new IllegalArgumentException("验证规则ID不能为空");
        }
        
        // 设置时间戳
        if (rule.getCreatedAt() == null) {
            rule.setCreatedAt(System.currentTimeMillis());
        }
        rule.setUpdatedAt(System.currentTimeMillis());
        
        validationRules.put(rule.getRuleId(), rule);
        log.info("注册验证规则: ruleId={}, name={}", rule.getRuleId(), rule.getName());
    }
    
    /**
     * 删除验证规则
     * 
     * @param ruleId 规则ID
     */
    public void removeRule(String ruleId) {
        ValidationRule removed = validationRules.remove(ruleId);
        if (removed != null) {
            // 清除Schema缓存
            schemaValidator.clearCache(ruleId);
            
            // 清除主题映射
            topicRuleMapping.entrySet().removeIf(entry -> ruleId.equals(entry.getValue()));
            
            log.info("删除验证规则: ruleId={}", ruleId);
        }
    }
    
    /**
     * 验证消息
     * 
     * @param message 消息
     * @return 验证结果
     */
    public ValidationResult validateMessage(MqttMessageDTO message) {
        try {
            // 查找适用的验证规则
            ValidationRule rule = findRuleForMessage(message);
            
            if (rule == null || !rule.getEnabled()) {
                // 没有规则或规则未启用，不进行验证
                return ValidationResult.builder()
                        .messageId(message.getMessageId())
                        .isValid(true)
                        .build();
            }
            
            // 执行验证
            ValidationResult result = validate(message, rule);
            result.setMessageId(message.getMessageId());
            
            return result;
            
        } catch (Exception e) {
            log.error("消息验证失败: messageId={}", message.getMessageId(), e);
            
            return ValidationResult.builder()
                    .messageId(message.getMessageId())
                    .isValid(false)
                    .errors(Collections.singletonList("验证异常: " + e.getMessage()))
                    .build();
        }
    }
    
    /**
     * 验证单个消息
     * 
     * @param message 消息
     * @param rule 验证规则
     * @return 验证结果
     */
    public ValidationResult validate(MqttMessageDTO message, ValidationRule rule) {
        ValidationResult result;
        
        switch (rule.getType()) {
            case JSON_SCHEMA:
                result = schemaValidator.validate(
                        message.getPayload(), 
                        rule.getSchemaDefinition(), 
                        rule.getRuleId()
                );
                break;
                
            case REGEX:
                result = validateRegex(message, rule);
                break;
                
            case CUSTOM:
                result = validateCustom(message, rule);
                break;
                
            default:
                result = ValidationResult.builder()
                        .ruleId(rule.getRuleId())
                        .isValid(false)
                        .errors(Collections.singletonList("不支持的验证类型: " + rule.getType()))
                        .build();
        }
        
        return result;
    }
    
    /**
     * 批量验证
     * 
     * @param messages 消息列表
     * @return 验证结果列表
     */
    public List<ValidationResult> validateBatch(List<MqttMessageDTO> messages) {
        return messages.stream()
                .map(this::validateMessage)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取所有验证规则
     * 
     * @return 验证规则列表
     */
    public List<ValidationRule> getAllRules() {
        return new ArrayList<>(validationRules.values());
    }
    
    /**
     * 获取验证规则
     * 
     * @param ruleId 规则ID
     * @return 验证规则
     */
    public ValidationRule getRule(String ruleId) {
        return validationRules.get(ruleId);
    }
    
    /**
     * 更新验证规则
     * 
     * @param rule 验证规则
     */
    public void updateRule(ValidationRule rule) {
        if (!validationRules.containsKey(rule.getRuleId())) {
            throw new IllegalArgumentException("验证规则不存在: " + rule.getRuleId());
        }
        
        rule.setUpdatedAt(System.currentTimeMillis());
        validationRules.put(rule.getRuleId(), rule);
        
        // 清除Schema缓存（如果是JSON_SCHEMA类型）
        if (rule.getType() == ValidationType.JSON_SCHEMA) {
            schemaValidator.clearCache(rule.getRuleId());
        }
        
        log.info("更新验证规则: ruleId={}", rule.getRuleId());
    }
    
    /**
     * 关联主题到验证规则
     * 
     * @param topic 主题
     * @param ruleId 规则ID
     */
    public void associateTopicToRule(String topic, String ruleId) {
        if (ruleId == null) {
            topicRuleMapping.remove(topic);
        } else {
            topicRuleMapping.put(topic, ruleId);
        }
        log.info("关联主题到验证规则: topic={}, ruleId={}", topic, ruleId);
    }
    
    /**
     * 查找消息适用的验证规则
     * 
     * @param message 消息
     * @return 验证规则（可能为null）
     */
    private ValidationRule findRuleForMessage(MqttMessageDTO message) {
        // 1. 先从主题映射查找
        String ruleId = topicRuleMapping.get(message.getTopic());
        if (ruleId != null) {
            return validationRules.get(ruleId);
        }
        
        // 2. 尝试通配符匹配
        for (Map.Entry<String, String> entry : topicRuleMapping.entrySet()) {
            String topicPattern = entry.getKey();
            if (matchTopic(message.getTopic(), topicPattern)) {
                return validationRules.get(entry.getValue());
            }
        }
        
        return null;
    }
    
    /**
     * 主题通配符匹配
     * 
     * @param topic 实际主题
     * @param pattern 主题模式（支持MQTT通配符 + 和 #）
     * @return 是否匹配
     */
    private boolean matchTopic(String topic, String pattern) {
        // 简单实现：将MQTT通配符转换为正则表达式
        String regex = pattern
                .replace("+", "[^/]+")
                .replace("#", ".*");
        return topic.matches(regex);
    }
    
    /**
     * 正则表达式验证
     * 
     * @param message 消息
     * @param rule 验证规则
     * @return 验证结果
     */
    private ValidationResult validateRegex(MqttMessageDTO message, ValidationRule rule) {
        // TODO: 实现正则表达式验证
        return ValidationResult.builder()
                .ruleId(rule.getRuleId())
                .isValid(true)
                .errors(new ArrayList<>())
                .build();
    }
    
    /**
     * 自定义验证
     * 
     * @param message 消息
     * @param rule 验证规则
     * @return 验证结果
     */
    private ValidationResult validateCustom(MqttMessageDTO message, ValidationRule rule) {
        // TODO: 实现自定义验证逻辑
        return ValidationResult.builder()
                .ruleId(rule.getRuleId())
                .isValid(true)
                .errors(new ArrayList<>())
                .build();
    }
    
    /**
     * 获取验证统计信息
     * 
     * @return 统计信息
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new ConcurrentHashMap<>();
        stats.put("totalRules", validationRules.size());
        stats.put("enabledRules", validationRules.values().stream()
                .filter(ValidationRule::getEnabled)
                .count());
        stats.put("schemaCacheSize", schemaValidator.getCacheSize());
        stats.put("topicMappings", topicRuleMapping.size());
        return stats;
    }
}
