package com.iot.simulator.validation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 验证结果
 * 
 * @author IoT Simulator Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResult {
    
    /**
     * 消息ID
     */
    private String messageId;
    
    /**
     * 是否验证通过
     */
    private Boolean isValid;
    
    /**
     * 错误信息列表
     */
    @Builder.Default
    private List<String> errors = new ArrayList<>();
    
    /**
     * 元数据
     */
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();
    
    /**
     * 验证耗时（毫秒）
     */
    private Long validationTime;
    
    /**
     * 使用的验证规则ID
     */
    private String ruleId;
}
