package com.iot.simulator.validation;

/**
 * 验证类型枚举
 * 
 * @author IoT Simulator Team
 */
public enum ValidationType {
    /**
     * JSON Schema验证
     */
    JSON_SCHEMA,
    
    /**
     * 正则表达式验证
     */
    REGEX,
    
    /**
     * 自定义验证
     */
    CUSTOM
}
