package com.iot.simulator.validation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * 验证规则
 * 
 * @author IoT Simulator Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationRule {
    
    /**
     * 规则ID
     */
    private String ruleId;
    
    /**
     * 规则名称
     */
    private String name;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * 验证类型
     */
    private ValidationType type;
    
    /**
     * Schema定义（JSON Schema格式）
     * 用于JSON_SCHEMA类型的验证
     */
    private String schemaDefinition;
    
    /**
     * 自定义验证规则
     * 用于CUSTOM类型的验证
     */
    @Builder.Default
    private Map<String, Object> customRules = new HashMap<>();
    
    /**
     * 是否严格模式（默认true）
     * 严格模式下，额外的字段会导致验证失败
     */
    @Builder.Default
    private Boolean strictMode = true;
    
    /**
     * 是否启用（默认true）
     */
    @Builder.Default
    private Boolean enabled = true;
    
    /**
     * 创建时间
     */
    private Long createdAt;
    
    /**
     * 更新时间
     */
    private Long updatedAt;
}
