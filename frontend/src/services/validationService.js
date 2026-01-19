import request from './api'

/**
 * 验证规则管理API服务
 */

// ========== 验证规则管理 ==========

/**
 * 创建验证规则
 */
export const createRule = (rule) => {
  return request.post('/validation/rules', rule)
}

/**
 * 获取所有验证规则
 */
export const getAllRules = () => {
  return request.get('/validation/rules')
}

/**
 * 获取验证规则详情
 */
export const getRuleDetail = (ruleId) => {
  return request.get(`/validation/rules/${ruleId}`)
}

/**
 * 更新验证规则
 */
export const updateRule = (ruleId, rule) => {
  return request.put(`/validation/rules/${ruleId}`, rule)
}

/**
 * 删除验证规则
 */
export const deleteRule = (ruleId) => {
  return request.delete(`/validation/rules/${ruleId}`)
}

/**
 * 测试验证规则
 */
export const testRule = (ruleId, sampleMessage) => {
  return request.post(`/validation/rules/${ruleId}/test`, { sampleMessage })
}

/**
 * 获取验证统计信息
 */
export const getValidationStatistics = () => {
  return request.get('/validation/statistics')
}

/**
 * 关联主题到验证规则
 */
export const associateTopicToRule = (topic, ruleId) => {
  return request.post('/validation/topics', { topic, ruleId })
}
