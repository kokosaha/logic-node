package com.iot.simulator.protocol;

import com.iot.simulator.device.DeviceConfig;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

/**
 * MQTT协议实现类 - 基于Eclipse Paho实现
 * 
 * @author IoT Simulator Team
 */
@Slf4j
public class MqttProtocol implements Protocol {
    
    /**
     * MQTT配置
     */
    private final DeviceConfig.MqttConfig mqttConfig;
    
    /**
     * 设备ID
     */
    private final String deviceId;
    
    /**
     * MQTT客户端
     */
    private MqttClient mqttClient;
    
    /**
     * 主题（替换变量后）
     */
    private final String topic;
    
    /**
     * 构造函数
     */
    public MqttProtocol(String deviceId, DeviceConfig.MqttConfig mqttConfig) {
        this.deviceId = deviceId;
        this.mqttConfig = mqttConfig;
        // 替换主题中的{deviceId}变量
        this.topic = mqttConfig.getTopic().replace("{deviceId}", deviceId);
    }
    
    @Override
    public void connect() throws Exception {
        try {
            log.info("设备 {} 正在连接MQTT Broker: {}", deviceId, mqttConfig.getBrokerUrl());
            
            // 创建持久化对象
            MemoryPersistence persistence = new MemoryPersistence();
            
            // 创建MQTT客户端
            mqttClient = new MqttClient(
                mqttConfig.getBrokerUrl(),
                deviceId,
                persistence
            );
            
            // 配置连接选项
            MqttConnectOptions connOpts = new MqttConnectOptions();
            
            // 设置用户名和密码（如果有）
            if (mqttConfig.getUsername() != null && !mqttConfig.getUsername().isEmpty()) {
                connOpts.setUserName(mqttConfig.getUsername());
            }
            if (mqttConfig.getPassword() != null && !mqttConfig.getPassword().isEmpty()) {
                connOpts.setPassword(mqttConfig.getPassword().toCharArray());
            }
            
            // 设置清除会话
            connOpts.setCleanSession(mqttConfig.getCleanSession() != null ? 
                mqttConfig.getCleanSession() : true);
            
            // 设置连接超时
            connOpts.setConnectionTimeout(mqttConfig.getConnectionTimeout() != null ? 
                mqttConfig.getConnectionTimeout() : 30);
            
            // 设置保活间隔
            connOpts.setKeepAliveInterval(mqttConfig.getKeepAliveInterval() != null ? 
                mqttConfig.getKeepAliveInterval() : 60);
            
            // 设置自动重连
            connOpts.setAutomaticReconnect(true);
            
            // 设置回调
            mqttClient.setCallback(new MqttCallback() {
                @Override
                public void connectionLost(Throwable cause) {
                    log.warn("设备 {} MQTT连接丢失: {}", deviceId, cause.getMessage());
                }
                
                @Override
                public void messageArrived(String topic, MqttMessage message) throws Exception {
                    // 不处理接收消息（模拟器只发送）
                }
                
                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {
                    log.trace("设备 {} 消息发送完成", deviceId);
                }
            });
            
            // 连接
            mqttClient.connect(connOpts);
            
            log.info("设备 {} MQTT连接成功，主题: {}", deviceId, topic);
            
        } catch (MqttException e) {
            log.error("设备 {} MQTT连接失败: {}", deviceId, e.getMessage(), e);
            throw new Exception("MQTT连接失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void disconnect() {
        if (mqttClient != null && mqttClient.isConnected()) {
            try {
                log.info("设备 {} 正在断开MQTT连接", deviceId);
                mqttClient.disconnect();
                mqttClient.close();
                log.info("设备 {} MQTT连接已断开", deviceId);
            } catch (MqttException e) {
                log.error("设备 {} 断开MQTT连接失败: {}", deviceId, e.getMessage(), e);
            }
        }
    }
    
    @Override
    public void send(byte[] data) throws Exception {
        if (!isConnected()) {
            throw new Exception("MQTT未连接");
        }
        
        try {
            // 创建MQTT消息
            MqttMessage message = new MqttMessage(data);
            
            // 设置QoS
            int qos = mqttConfig.getQos() != null ? mqttConfig.getQos() : 1;
            message.setQos(qos);
            
            // 设置不保留消息
            message.setRetained(false);
            
            // 发布消息
            mqttClient.publish(topic, message);
            
            log.debug("设备 {} 发送MQTT消息到主题 {}: {} bytes", 
                deviceId, topic, data.length);
            
        } catch (MqttException e) {
            log.error("设备 {} 发送MQTT消息失败: {}", deviceId, e.getMessage(), e);
            throw new Exception("MQTT消息发送失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean isConnected() {
        return mqttClient != null && mqttClient.isConnected();
    }
    
    @Override
    public String getProtocolName() {
        return "MQTT";
    }
}
