import request from './api'

/**
 * 订阅客户端管理API服务
 */

// ========== 订阅客户端管理 ==========

/**
 * 创建订阅客户端
 */
export const createSubscriber = (config) => {
  return request.post('/subscribers', config)
}

/**
 * 获取所有订阅客户端
 */
export const getAllSubscribers = () => {
  return request.get('/subscribers')
}

/**
 * 获取单个订阅客户端详情
 */
export const getSubscriberInfo = (subscriberId) => {
  return request.get(`/subscribers/${subscriberId}`)
}

/**
 * 更新订阅客户端配置
 */
export const updateSubscriber = (subscriberId, config) => {
  return request.put(`/subscribers/${subscriberId}`, config)
}

/**
 * 删除订阅客户端
 */
export const deleteSubscriber = (subscriberId) => {
  return request.delete(`/subscribers/${subscriberId}`)
}

/**
 * 启动订阅客户端
 */
export const startSubscriber = (subscriberId) => {
  return request.post(`/subscribers/${subscriberId}/start`)
}

/**
 * 停止订阅客户端
 */
export const stopSubscriber = (subscriberId) => {
  return request.post(`/subscribers/${subscriberId}/stop`)
}

/**
 * 更新订阅主题
 */
export const updateTopics = (subscriberId, topics) => {
  return request.put(`/subscribers/${subscriberId}/topics`, topics)
}

/**
 * 订阅新主题
 */
export const subscribeTopic = (subscriberId, topicConfig) => {
  return request.post(`/subscribers/${subscriberId}/topics`, topicConfig)
}

/**
 * 取消订阅主题
 */
export const unsubscribeTopic = (subscriberId, topic) => {
  // URL编码topic（处理特殊字符）
  const encodedTopic = encodeURIComponent(topic)
  return request.delete(`/subscribers/${subscriberId}/topics/${encodedTopic}`)
}

/**
 * 获取订阅统计信息
 */
export const getStatistics = (subscriberId) => {
  return request.get(`/subscribers/${subscriberId}/statistics`)
}

/**
 * 批量导入订阅客户端配置
 */
export const importSubscribers = (configs) => {
  return request.post('/subscribers/import', { configs })
}

/**
 * 导出订阅客户端配置
 */
export const exportSubscribers = () => {
  return request.get('/subscribers/export')
}
