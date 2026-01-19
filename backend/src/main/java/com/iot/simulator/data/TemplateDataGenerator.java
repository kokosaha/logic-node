package com.iot.simulator.data;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.simulator.device.Device;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 模板数据生成器 - 支持变量替换
 * 
 * 支持的变量：
 * - ${deviceId}: 设备ID
 * - ${timestamp}: 当前时间戳（毫秒）
 * - ${datetime}: 当前日期时间（格式：yyyy-MM-dd HH:mm:ss）
 * - ${random}: 随机数（0-100）
 * - ${random:min:max}: 指定范围的随机数
 * - ${uuid}: UUID
 * 
 * @author IoT Simulator Team
 */
@Slf4j
public class TemplateDataGenerator implements DataGenerator {
    
    /**
     * 模板字符串
     */
    private final String template;
    
    /**
     * JSON对象映射器
     */
    private final ObjectMapper objectMapper;
    
    /**
     * 随机数生成器
     */
    private final Random random;
    
    /**
     * 日期格式化器
     */
    private final SimpleDateFormat dateFormat;
    
    /**
     * 变量替换的正则表达式
     */
    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\$\\{([^}]+)\\}");
    
    /**
     * 构造函数
     * 
     * @param template 模板字符串（JSON格式）
     */
    public TemplateDataGenerator(String template) {
        this.template = template;
        this.objectMapper = new ObjectMapper();
        this.random = new Random();
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    }
    
    @Override
    public String generate(Device device) {
        try {
            String result = template;
            
            // 查找所有变量
            Matcher matcher = VARIABLE_PATTERN.matcher(template);
            
            while (matcher.find()) {
                String variable = matcher.group(1);
                String replacement = resolveVariable(variable, device);
                result = result.replace("${" + variable + "}", replacement);
            }
            
            // 验证生成的JSON是否有效
            objectMapper.readValue(result, Map.class);
            
            return result;
            
        } catch (Exception e) {
            log.error("生成数据失败: {}", e.getMessage(), e);
            return createErrorData(device);
        }
    }
    
    /**
     * 解析变量
     * 
     * @param variable 变量名
     * @param device 设备实例
     * @return 变量值
     */
    private String resolveVariable(String variable, Device device) {
        try {
            // ${deviceId}
            if ("deviceId".equals(variable)) {
                return device.getDeviceId();
            }
            
            // ${timestamp}
            if ("timestamp".equals(variable)) {
                return String.valueOf(System.currentTimeMillis());
            }
            
            // ${datetime}
            if ("datetime".equals(variable)) {
                return dateFormat.format(new Date());
            }
            
            // ${random} - 默认0-100
            if ("random".equals(variable)) {
                return String.valueOf(random.nextInt(101));
            }
            
            // ${random:min:max} - 指定范围
            if (variable.startsWith("random:")) {
                String[] parts = variable.split(":");
                if (parts.length == 3) {
                    int min = Integer.parseInt(parts[1]);
                    int max = Integer.parseInt(parts[2]);
                    int value = random.nextInt(max - min + 1) + min;
                    return String.valueOf(value);
                }
            }
            
            // ${uuid}
            if ("uuid".equals(variable)) {
                return java.util.UUID.randomUUID().toString();
            }
            
            // 未知变量，返回原值
            log.warn("未知变量: {}", variable);
            return "${" + variable + "}";
            
        } catch (Exception e) {
            log.error("解析变量 {} 失败: {}", variable, e.getMessage());
            return "${" + variable + "}";
        }
    }
    
    /**
     * 创建错误数据
     */
    private String createErrorData(Device device) {
        return String.format(
            "{\"deviceId\":\"%s\",\"timestamp\":%d,\"error\":\"data generation failed\"}",
            device.getDeviceId(),
            System.currentTimeMillis()
        );
    }
    
    @Override
    public String getDataFormat() {
        return "template";
    }
}
