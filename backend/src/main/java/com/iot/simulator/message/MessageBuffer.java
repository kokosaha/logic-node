package com.iot.simulator.message;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

/**
 * 消息缓冲区 - 使用环形队列存储最近的消息
 * 
 * @author IoT Simulator Team
 */
@Slf4j
@Component
public class MessageBuffer {
    
    /**
     * 默认缓冲区容量
     */
    private static final int DEFAULT_CAPACITY = 1000;
    
    /**
     * 按订阅客户端ID分组的消息缓冲区
     */
    private final Map<String, CircularBuffer> buffers;
    
    /**
     * 读写锁
     */
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    
    public MessageBuffer() {
        this.buffers = new ConcurrentHashMap<>();
        log.info("消息缓冲区初始化完成");
    }
    
    /**
     * 添加消息
     * 
     * @param message 消息
     */
    public void addMessage(MqttMessageDTO message) {
        lock.writeLock().lock();
        try {
            String subscriberId = message.getSubscriberId();
            CircularBuffer buffer = buffers.computeIfAbsent(
                    subscriberId, 
                    k -> new CircularBuffer(DEFAULT_CAPACITY)
            );
            buffer.add(message);
            
            log.debug("添加消息到缓冲区: subscriberId={}, messageId={}", 
                    subscriberId, message.getMessageId());
            
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * 获取最近的消息
     * 
     * @param subscriberId 订阅客户端ID
     * @param limit 限制数量
     * @return 消息列表
     */
    public List<MqttMessageDTO> getRecentMessages(String subscriberId, int limit) {
        lock.readLock().lock();
        try {
            CircularBuffer buffer = buffers.get(subscriberId);
            if (buffer == null) {
                return new ArrayList<>();
            }
            
            return buffer.getRecent(limit);
            
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * 根据过滤条件获取消息
     * 
     * @param filter 消息过滤器
     * @return 消息列表
     */
    public List<MqttMessageDTO> getMessagesByFilter(MessageFilter filter) {
        lock.readLock().lock();
        try {
            CircularBuffer buffer = buffers.get(filter.getSubscriberId());
            if (buffer == null) {
                return new ArrayList<>();
            }
            
            return buffer.getAll().stream()
                    .filter(filter::matches)
                    .limit(filter.getLimit() > 0 ? filter.getLimit() : Integer.MAX_VALUE)
                    .collect(Collectors.toList());
            
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * 清空指定订阅客户端的消息缓冲区
     * 
     * @param subscriberId 订阅客户端ID
     */
    public void clear(String subscriberId) {
        lock.writeLock().lock();
        try {
            CircularBuffer buffer = buffers.get(subscriberId);
            if (buffer != null) {
                buffer.clear();
                log.info("清空订阅客户端 {} 的消息缓冲区", subscriberId);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * 获取缓冲区大小
     * 
     * @param subscriberId 订阅客户端ID
     * @return 缓冲区大小
     */
    public int getSize(String subscriberId) {
        lock.readLock().lock();
        try {
            CircularBuffer buffer = buffers.get(subscriberId);
            return buffer != null ? buffer.size() : 0;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * 获取缓冲区容量
     * 
     * @param subscriberId 订阅客户端ID
     * @return 缓冲区容量
     */
    public int getCapacity(String subscriberId) {
        lock.readLock().lock();
        try {
            CircularBuffer buffer = buffers.get(subscriberId);
            return buffer != null ? buffer.capacity() : 0;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * 环形缓冲区内部类
     */
    private static class CircularBuffer {
        private final MqttMessageDTO[] buffer;
        private final int capacity;
        private int head = 0;
        private int tail = 0;
        private int size = 0;
        
        public CircularBuffer(int capacity) {
            this.capacity = capacity;
            this.buffer = new MqttMessageDTO[capacity];
        }
        
        public synchronized void add(MqttMessageDTO message) {
            buffer[tail] = message;
            tail = (tail + 1) % capacity;
            
            if (size < capacity) {
                size++;
            } else {
                // 缓冲区已满，移动head指针
                head = (head + 1) % capacity;
            }
        }
        
        public synchronized List<MqttMessageDTO> getRecent(int limit) {
            List<MqttMessageDTO> result = new ArrayList<>();
            
            int count = Math.min(limit, size);
            int index = (tail - count + capacity) % capacity;
            
            for (int i = 0; i < count; i++) {
                result.add(buffer[index]);
                index = (index + 1) % capacity;
            }
            
            return result;
        }
        
        public synchronized List<MqttMessageDTO> getAll() {
            List<MqttMessageDTO> result = new ArrayList<>();
            
            int index = head;
            for (int i = 0; i < size; i++) {
                result.add(buffer[index]);
                index = (index + 1) % capacity;
            }
            
            return result;
        }
        
        public synchronized void clear() {
            Arrays.fill(buffer, null);
            head = 0;
            tail = 0;
            size = 0;
        }
        
        public synchronized int size() {
            return size;
        }
        
        public int capacity() {
            return capacity;
        }
    }
}
