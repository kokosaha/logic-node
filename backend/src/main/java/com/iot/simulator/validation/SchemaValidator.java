package com.iot.simulator.validation;

import lombok.extern.slf4j.Slf4j;
import org.everit.json.schema.Schema;
import org.everit.json.schema.ValidationException;
import org.everit.json.schema.loader.SchemaLoader;
import org.json.JSONObject;
import org.json.JSONTokener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * JSON Schema验证器
 * 
 * @author IoT Simulator Team
 */
@Slf4j
@Component
public class SchemaValidator {
    
    /**
     * Schema缓存（ruleId -> Schema）
     */
    private final Map<String, Schema> schemaCache;
    
    public SchemaValidator() {
        this.schemaCache = new ConcurrentHashMap<>();
    }
    
    /**
     * 验证JSON消息
     * 
     * @param message 消息内容（JSON字符串）
     * @param schemaDefinition Schema定义（JSON字符串）
     * @param ruleId 规则ID（用于缓存）
     * @return 验证结果
     */
    public ValidationResult validate(String message, String schemaDefinition, String ruleId) {
        long startTime = System.currentTimeMillis();
        
        ValidationResult.ValidationResultBuilder resultBuilder = ValidationResult.builder()
                .ruleId(ruleId)
                .isValid(true)
                .errors(new ArrayList<>());
        
        try {
            // 解析消息JSON
            JSONObject messageJson;
            try {
                messageJson = new JSONObject(new JSONTokener(message));
            } catch (Exception e) {
                resultBuilder.isValid(false);
                resultBuilder.errors(Collections.singletonList("消息不是有效的JSON格式: " + e.getMessage()));
                resultBuilder.validationTime(System.currentTimeMillis() - startTime);
                return resultBuilder.build();
            }
            
            // 获取或创建Schema
            Schema schema = getOrCreateSchema(schemaDefinition, ruleId);
            
            // 执行验证
            schema.validate(messageJson);
            
            log.debug("消息验证通过: ruleId={}", ruleId);
            
        } catch (ValidationException e) {
            // 验证失败
            resultBuilder.isValid(false);
            
            List<String> errors = new ArrayList<>();
            errors.add(e.getMessage());
            
            // 添加所有验证错误
            e.getCausingExceptions().forEach(cause -> {
                errors.add(cause.getMessage());
            });
            
            resultBuilder.errors(errors);
            
            log.debug("消息验证失败: ruleId={}, errors={}", ruleId, errors.size());
            
        } catch (Exception e) {
            // 其他错误（如Schema解析失败）
            resultBuilder.isValid(false);
            resultBuilder.errors(Collections.singletonList("验证失败: " + e.getMessage()));
            
            log.error("消息验证异常: ruleId={}", ruleId, e);
        }
        
        resultBuilder.validationTime(System.currentTimeMillis() - startTime);
        return resultBuilder.build();
    }
    
    /**
     * 获取或创建Schema（带缓存）
     * 
     * @param schemaDefinition Schema定义
     * @param ruleId 规则ID
     * @return Schema对象
     */
    private Schema getOrCreateSchema(String schemaDefinition, String ruleId) {
        // 从缓存获取
        Schema schema = schemaCache.get(ruleId);
        if (schema != null) {
            return schema;
        }
        
        // 解析Schema
        JSONObject schemaJson = new JSONObject(new JSONTokener(schemaDefinition));
        schema = SchemaLoader.load(schemaJson);
        
        // 放入缓存
        schemaCache.put(ruleId, schema);
        
        log.info("创建并缓存Schema: ruleId={}", ruleId);
        
        return schema;
    }
    
    /**
     * 清除Schema缓存
     * 
     * @param ruleId 规则ID（null表示清除全部）
     */
    public void clearCache(String ruleId) {
        if (ruleId == null) {
            schemaCache.clear();
            log.info("清除所有Schema缓存");
        } else {
            schemaCache.remove(ruleId);
            log.info("清除Schema缓存: ruleId={}", ruleId);
        }
    }
    
    /**
     * 获取缓存大小
     * 
     * @return 缓存中的Schema数量
     */
    public int getCacheSize() {
        return schemaCache.size();
    }
}
