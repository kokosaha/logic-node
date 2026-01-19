import { defineStore } from 'pinia'
import { ref, computed, triggerRef } from 'vue'
import * as messageService from '../services/messageService'
import websocketService from '../services/websocket'

/**
 * 消息状态管理
 */
export const useMessageStore = defineStore('message', () => {
  // ========== 状态 ==========
  
  // 消息列表（按订阅客户端ID分组）- 使用响应式对象代替Map
  const messagesBySubscriber = ref({})
  
  // 当前查看的订阅客户端ID
  const currentSubscriberId = ref(null)
  
  // 消息过滤条件
  const filter = ref({
    topic: '',
    deviceId: '',
    isValid: null, // null表示全部，true表示通过，false表示失败
    payloadContains: '',
    limit: 100
  })
  
  // 加载状态
  const loading = ref(false)
  
  // 错误信息
  const error = ref(null)
  
  // 是否自动滚动
  const autoScroll = ref(true)
  
  // 是否暂停接收新消息
  const paused = ref(false)
  
  // 消息缓冲区统计信息
  const bufferStats = ref(null)
  
  // ========== 计算属性 ==========
  
  // 当前订阅客户端的消息列表
  const currentMessages = computed(() => {
    if (!currentSubscriberId.value) return []
    return messagesBySubscriber.value[currentSubscriberId.value] || []
  })
  
  // 过滤后的消息列表
  const filteredMessages = computed(() => {
    let messages = currentMessages.value
    
    // 应用过滤条件
    if (filter.value.topic) {
      messages = messages.filter(m => m.topic.includes(filter.value.topic))
    }
    
    if (filter.value.deviceId) {
      messages = messages.filter(m => m.deviceId === filter.value.deviceId)
    }
    
    if (filter.value.isValid !== null) {
      messages = messages.filter(m => 
        m.validationResult && m.validationResult.isValid === filter.value.isValid
      )
    }
    
    if (filter.value.payloadContains) {
      messages = messages.filter(m => 
        m.payload && m.payload.includes(filter.value.payloadContains)
      )
    }
    
    return messages
  })
  
  // 验证失败的消息数量
  const invalidMessageCount = computed(() => {
    return currentMessages.value.filter(m => 
      m.validationResult && !m.validationResult.isValid
    ).length
  })
  
  // 总消息数
  const totalMessageCount = computed(() => {
    return currentMessages.value.length
  })
  
  // ========== 方法 ==========
  
  /**
   * 加载消息历史
   */
  const fetchMessages = async (subscriberId, params = {}) => {
    loading.value = true
    error.value = null
    
    try {
      const response = await messageService.getMessages({
        subscriberId,
        ...params,
        ...filter.value
      })
      
      if (response.data.code === 200) {
        const messages = response.data.data || []
        // 反转消息顺序，让最新的消息在前面
        messagesBySubscriber.value[subscriberId] = messages.reverse()
        console.log(`📥 加载消息历史: ${subscriberId}, 数量: ${messages.length}, 最新消息在前`)
      } else {
        error.value = response.data.message || '加载失败'
      }
    } catch (err) {
      console.error('加载消息失败:', err)
      error.value = err.message || '加载失败'
    } finally {
      loading.value = false
    }
  }
  
  /**
   * 添加新消息（WebSocket推送时调用）
   */
  const addMessage = (message) => {
    if (paused.value) {
      console.log('⏸️ 消息接收已暂停，忽略消息')
      return
    }
    
    console.log('📩 收到WebSocket推送消息:', {
      subscriberId: message.subscriberId,
      topic: message.topic,
      messageId: message.messageId,
      timestamp: message.timestamp
    })
    
    const subscriberId = message.subscriberId
    
    // 确保订阅客户端有消息数组
    if (!messagesBySubscriber.value[subscriberId]) {
      messagesBySubscriber.value[subscriberId] = []
      console.log(`🆕 创建新的消息数组: ${subscriberId}`)
    }
    
    // 获取当前数组的副本
    const currentArray = [...messagesBySubscriber.value[subscriberId]]
    
    // 添加到列表开头（最新消息在前）
    currentArray.unshift(message)
    
    // 限制消息数量（保留最近1000条）
    if (currentArray.length > 1000) {
      currentArray.pop()
    }
    
    // 重新赋值整个数组以触发响应式更新
    messagesBySubscriber.value[subscriberId] = currentArray
    
    // 强制触发 ref 的响应式更新
    triggerRef(messagesBySubscriber)
    
    console.log(`✅ 消息已添加并触发更新: ${subscriberId}, 当前消息数: ${currentArray.length}, messageId: ${message.messageId}`)
  }
  
  /**
   * 清空消息列表
   */
  const clearMessages = async (subscriberId) => {
    try {
      const response = await messageService.clearMessages(subscriberId)
      if (response.data.code === 200) {
        messagesBySubscriber.value[subscriberId] = []
        console.log(`🗑️ 清空消息: ${subscriberId}`)
        return true
      } else {
        throw new Error(response.data.message || '清空失败')
      }
    } catch (err) {
      console.error('清空消息失败:', err)
      throw err
    }
  }
  
  /**
   * 获取验证失败的消息
   */
  const fetchInvalidMessages = async (subscriberId, ruleId = null) => {
    try {
      const response = await messageService.getInvalidMessages(subscriberId, ruleId, filter.value.limit)
      if (response.data.code === 200) {
        return response.data.data || []
      } else {
        throw new Error(response.data.message || '加载失败')
      }
    } catch (err) {
      console.error('加载验证失败消息失败:', err)
      throw err
    }
  }
  
  /**
   * 获取消息缓冲区统计信息
   */
  const fetchBufferStats = async (subscriberId) => {
    try {
      const response = await messageService.getMessageStats(subscriberId)
      if (response.data.code === 200) {
        bufferStats.value = response.data.data
        return response.data.data
      } else {
        throw new Error(response.data.message || '获取统计失败')
      }
    } catch (err) {
      console.error('获取缓冲区统计失败:', err)
      throw err
    }
  }
  
  /**
   * 设置当前查看的订阅客户端
   */
  const setCurrentSubscriber = async (subscriberId) => {
    console.log('🔄 切换订阅客户端:', subscriberId)
    currentSubscriberId.value = subscriberId
    
    // 加载该订阅客户端的消息
    if (subscriberId && !messagesBySubscriber.value[subscriberId]) {
      console.log('📡 首次查看，加载消息历史...')
      await fetchMessages(subscriberId)
    }
    
    // WebSocket订阅该客户端的消息
    if (subscriberId && websocketService.isConnected()) {
      console.log('📡 WebSocket订阅:', subscriberId)
      websocketService.subscribe(subscriberId)
    } else if (subscriberId) {
      console.warn('⚠️ WebSocket未连接，无法订阅')
    }
  }
  
  /**
   * 更新过滤条件
   */
  const updateFilter = (newFilter) => {
    filter.value = { ...filter.value, ...newFilter }
  }
  
  /**
   * 重置过滤条件
   */
  const resetFilter = () => {
    filter.value = {
      topic: '',
      deviceId: '',
      isValid: null,
      payloadContains: '',
      limit: 100
    }
  }
  
  /**
   * 切换暂停状态
   */
  const togglePause = () => {
    paused.value = !paused.value
  }
  
  /**
   * 切换自动滚动
   */
  const toggleAutoScroll = () => {
    autoScroll.value = !autoScroll.value
  }
  
  /**
   * 导出消息
   */
  const exportMessages = (subscriberId, format = 'json') => {
    const messages = messagesBySubscriber.value.get(subscriberId) || []
    
    if (format === 'json') {
      const json = JSON.stringify(messages, null, 2)
      downloadFile(json, `messages-${subscriberId}-${Date.now()}.json`, 'application/json')
    } else if (format === 'csv') {
      const csv = convertToCSV(messages)
      downloadFile(csv, `messages-${subscriberId}-${Date.now()}.csv`, 'text/csv')
    }
  }
  
  /**
   * 下载文件
   */
  const downloadFile = (content, filename, contentType) => {
    const blob = new Blob([content], { type: contentType })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = filename
    link.click()
    URL.revokeObjectURL(url)
  }
  
  /**
   * 转换为CSV格式
   */
  const convertToCSV = (messages) => {
    const headers = ['时间', '主题', '设备ID', 'QoS', '验证状态', '消息内容']
    const rows = messages.map(m => [
      new Date(m.timestamp).toLocaleString(),
      m.topic,
      m.deviceId || '',
      m.qos,
      m.validationResult ? (m.validationResult.isValid ? '通过' : '失败') : '未验证',
      m.payload
    ])
    
    return [
      headers.join(','),
      ...rows.map(row => row.map(cell => `"${cell}"`).join(','))
    ].join('\n')
  }
  
  return {
    // 状态
    messagesBySubscriber,
    currentSubscriberId,
    filter,
    loading,
    error,
    autoScroll,
    paused,
    bufferStats,
    
    // 计算属性
    currentMessages,
    filteredMessages,
    invalidMessageCount,
    totalMessageCount,
    
    // 方法
    fetchMessages,
    addMessage,
    clearMessages,
    fetchInvalidMessages,
    fetchBufferStats,
    setCurrentSubscriber,
    updateFilter,
    resetFilter,
    togglePause,
    toggleAutoScroll,
    exportMessages
  }
})
