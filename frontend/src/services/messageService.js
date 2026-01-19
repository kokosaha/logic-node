import request from './api'

/**
 * 消息查询API服务
 */

// ========== 消息查询 ==========

/**
 * 获取消息历史
 * @param {Object} params - 查询参数
 * @param {string} params.subscriberId - 订阅客户端ID（必填）
 * @param {string} params.topic - 主题过滤（可选）
 * @param {string} params.deviceId - 设备ID过滤（可选）
 * @param {boolean} params.isValid - 验证状态过滤（可选）
 * @param {number} params.startTime - 开始时间（可选）
 * @param {number} params.endTime - 结束时间（可选）
 * @param {string} params.payloadContains - Payload内容包含（可选）
 * @param {number} params.limit - 限制数量（默认100）
 */
export const getMessages = (params) => {
  return request.get('/messages', { params })
}

/**
 * 获取消息详情
 */
export const getMessageDetail = (messageId, subscriberId) => {
  return request.get(`/messages/${messageId}`, {
    params: { subscriberId }
  })
}

/**
 * 获取验证失败的消息
 */
export const getInvalidMessages = (subscriberId, ruleId = null, limit = 100) => {
  return request.get('/messages/invalid', {
    params: { subscriberId, ruleId, limit }
  })
}

/**
 * 清空消息缓冲区
 */
export const clearMessages = (subscriberId) => {
  return request.delete('/messages', {
    params: { subscriberId }
  })
}

/**
 * 获取消息缓冲区统计信息
 */
export const getMessageStats = (subscriberId) => {
  return request.get('/messages/stats', {
    params: { subscriberId }
  })
}
