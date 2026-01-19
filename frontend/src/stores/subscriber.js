import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as subscriberService from '../services/subscriberService'
import websocketService from '../services/websocket'

/**
 * 订阅客户端状态管理
 */
export const useSubscriberStore = defineStore('subscriber', () => {
  // ========== 状态 ==========
  
  // 订阅客户端列表
  const subscribers = ref([])
  
  // 当前选中的订阅客户端ID
  const currentSubscriberId = ref(null)
  
  // 加载状态
  const loading = ref(false)
  
  // 错误信息
  const error = ref(null)
  
  // ========== 计算属性 ==========
  
  // 当前选中的订阅客户端
  const currentSubscriber = computed(() => {
    if (!currentSubscriberId.value) return null
    return subscribers.value.find(s => s.subscriberId === currentSubscriberId.value)
  })
  
  // 运行中的订阅客户端数量
  const runningCount = computed(() => {
    return subscribers.value.filter(s => s.status === 'CONNECTED').length
  })
  
  // 订阅客户端总数
  const totalCount = computed(() => {
    return subscribers.value.length
  })
  
  // ========== 方法 ==========
  
  /**
   * 加载所有订阅客户端
   */
  const fetchSubscribers = async () => {
    loading.value = true
    error.value = null
    
    try {
      const response = await subscriberService.getAllSubscribers()
      if (response.data.code === 200) {
        subscribers.value = response.data.data || []
      } else {
        error.value = response.data.message || '加载失败'
      }
    } catch (err) {
      console.error('加载订阅客户端失败:', err)
      error.value = err.message || '加载失败'
    } finally {
      loading.value = false
    }
  }
  
  /**
   * 创建订阅客户端
   */
  const createSubscriber = async (config) => {
    try {
      const response = await subscriberService.createSubscriber(config)
      if (response.data.code === 200) {
        await fetchSubscribers() // 重新加载列表
        return response.data.data
      } else {
        throw new Error(response.data.message || '创建失败')
      }
    } catch (err) {
      console.error('创建订阅客户端失败:', err)
      throw err
    }
  }
  
  /**
   * 更新订阅客户端
   */
  const updateSubscriber = async (subscriberId, config) => {
    try {
      const response = await subscriberService.updateSubscriber(subscriberId, config)
      if (response.data.code === 200) {
        await fetchSubscribers()
        return true
      } else {
        throw new Error(response.data.message || '更新失败')
      }
    } catch (err) {
      console.error('更新订阅客户端失败:', err)
      throw err
    }
  }
  
  /**
   * 删除订阅客户端
   */
  const deleteSubscriber = async (subscriberId) => {
    try {
      const response = await subscriberService.deleteSubscriber(subscriberId)
      if (response.data.code === 200) {
        // 从列表中移除
        const index = subscribers.value.findIndex(s => s.subscriberId === subscriberId)
        if (index !== -1) {
          subscribers.value.splice(index, 1)
        }
        
        // 如果删除的是当前选中的，清除选中
        if (currentSubscriberId.value === subscriberId) {
          currentSubscriberId.value = null
        }
        
        return true
      } else {
        throw new Error(response.data.message || '删除失败')
      }
    } catch (err) {
      console.error('删除订阅客户端失败:', err)
      throw err
    }
  }
  
  /**
   * 启动订阅客户端
   */
  const startSubscriber = async (subscriberId) => {
    try {
      const response = await subscriberService.startSubscriber(subscriberId)
      if (response.data.code === 200) {
        await fetchSubscribers()
        return true
      } else {
        throw new Error(response.data.message || '启动失败')
      }
    } catch (err) {
      console.error('启动订阅客户端失败:', err)
      throw err
    }
  }
  
  /**
   * 停止订阅客户端
   */
  const stopSubscriber = async (subscriberId) => {
    try {
      const response = await subscriberService.stopSubscriber(subscriberId)
      if (response.data.code === 200) {
        await fetchSubscribers()
        return true
      } else {
        throw new Error(response.data.message || '停止失败')
      }
    } catch (err) {
      console.error('停止订阅客户端失败:', err)
      throw err
    }
  }
  
  /**
   * 更新订阅主题
   */
  const updateTopics = async (subscriberId, topics) => {
    try {
      const response = await subscriberService.updateTopics(subscriberId, topics)
      if (response.data.code === 200) {
        await fetchSubscribers()
        return true
      } else {
        throw new Error(response.data.message || '更新主题失败')
      }
    } catch (err) {
      console.error('更新订阅主题失败:', err)
      throw err
    }
  }
  
  /**
   * 获取订阅客户端详情
   */
  const fetchSubscriberInfo = async (subscriberId) => {
    try {
      const response = await subscriberService.getSubscriberInfo(subscriberId)
      if (response.data.code === 200) {
        return response.data.data
      } else {
        throw new Error(response.data.message || '获取详情失败')
      }
    } catch (err) {
      console.error('获取订阅客户端详情失败:', err)
      throw err
    }
  }
  
  /**
   * 获取订阅客户端统计信息
   */
  const fetchStatistics = async (subscriberId) => {
    try {
      const response = await subscriberService.getStatistics(subscriberId)
      if (response.data.code === 200) {
        return response.data.data
      } else {
        throw new Error(response.data.message || '获取统计失败')
      }
    } catch (err) {
      console.error('获取统计信息失败:', err)
      throw err
    }
  }
  
  /**
   * 批量导入订阅客户端
   */
  const importSubscribers = async (configs) => {
    try {
      const response = await subscriberService.importSubscribers(configs)
      if (response.data.code === 200) {
        await fetchSubscribers()
        return response.data.data
      } else {
        throw new Error(response.data.message || '导入失败')
      }
    } catch (err) {
      console.error('导入订阅客户端失败:', err)
      throw err
    }
  }
  
  /**
   * 设置当前选中的订阅客户端
   */
  const setCurrentSubscriber = (subscriberId) => {
    currentSubscriberId.value = subscriberId
    
    // 如果WebSocket已连接，订阅该客户端的消息
    if (subscriberId && websocketService.isConnected()) {
      websocketService.subscribe(subscriberId)
    }
  }
  
  /**
   * 更新订阅客户端状态（WebSocket推送时使用）
   */
  const updateSubscriberStatus = (subscriberId, status, statistics) => {
    const subscriber = subscribers.value.find(s => s.subscriberId === subscriberId)
    if (subscriber) {
      subscriber.status = status
      if (statistics) {
        subscriber.statistics = statistics
      }
    }
  }
  
  return {
    // 状态
    subscribers,
    currentSubscriberId,
    loading,
    error,
    
    // 计算属性
    currentSubscriber,
    runningCount,
    totalCount,
    
    // 方法
    fetchSubscribers,
    fetchSubscriberInfo,
    createSubscriber,
    updateSubscriber,
    deleteSubscriber,
    startSubscriber,
    stopSubscriber,
    updateTopics,
    fetchStatistics,
    importSubscribers,
    setCurrentSubscriber,
    updateSubscriberStatus
  }
})
