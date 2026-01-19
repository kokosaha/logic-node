import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as validationService from '../services/validationService'

/**
 * 验证规则状态管理
 */
export const useValidationStore = defineStore('validation', () => {
  // ========== 状态 ==========
  
  // 验证规则列表
  const rules = ref([])
  
  // 当前选中的规则ID
  const currentRuleId = ref(null)
  
  // 加载状态
  const loading = ref(false)
  
  // 错误信息
  const error = ref(null)
  
  // 验证统计信息
  const statistics = ref(null)
  
  // ========== 计算属性 ==========
  
  // 当前选中的规则
  const currentRule = computed(() => {
    if (!currentRuleId.value) return null
    return rules.value.find(r => r.ruleId === currentRuleId.value)
  })
  
  // 启用的规则数量
  const enabledRulesCount = computed(() => {
    return rules.value.filter(r => r.enabled).length
  })
  
  // 规则总数
  const totalRulesCount = computed(() => {
    return rules.value.length
  })
  
  // ========== 方法 ==========
  
  /**
   * 加载所有验证规则
   */
  const fetchRules = async () => {
    loading.value = true
    error.value = null
    
    try {
      const response = await validationService.getAllRules()
      if (response.data.code === 200) {
        rules.value = response.data.data || []
      } else {
        error.value = response.data.message || '加载失败'
      }
    } catch (err) {
      console.error('加载验证规则失败:', err)
      error.value = err.message || '加载失败'
    } finally {
      loading.value = false
    }
  }
  
  /**
   * 创建验证规则
   */
  const createRule = async (rule) => {
    try {
      // 生成规则ID（如果未提供）
      if (!rule.ruleId) {
        rule.ruleId = `rule-${Date.now()}`
      }
      
      const response = await validationService.createRule(rule)
      if (response.data.code === 200) {
        await fetchRules()
        return rule.ruleId
      } else {
        throw new Error(response.data.message || '创建失败')
      }
    } catch (err) {
      console.error('创建验证规则失败:', err)
      throw err
    }
  }
  
  /**
   * 更新验证规则
   */
  const updateRule = async (ruleId, rule) => {
    try {
      const response = await validationService.updateRule(ruleId, rule)
      if (response.data.code === 200) {
        await fetchRules()
        return true
      } else {
        throw new Error(response.data.message || '更新失败')
      }
    } catch (err) {
      console.error('更新验证规则失败:', err)
      throw err
    }
  }
  
  /**
   * 删除验证规则
   */
  const deleteRule = async (ruleId) => {
    try {
      const response = await validationService.deleteRule(ruleId)
      if (response.data.code === 200) {
        const index = rules.value.findIndex(r => r.ruleId === ruleId)
        if (index !== -1) {
          rules.value.splice(index, 1)
        }
        
        if (currentRuleId.value === ruleId) {
          currentRuleId.value = null
        }
        
        return true
      } else {
        throw new Error(response.data.message || '删除失败')
      }
    } catch (err) {
      console.error('删除验证规则失败:', err)
      throw err
    }
  }
  
  /**
   * 测试验证规则
   */
  const testRule = async (ruleId, sampleMessage) => {
    try {
      const response = await validationService.testRule(ruleId, sampleMessage)
      if (response.data.code === 200) {
        return response.data.data
      } else {
        throw new Error(response.data.message || '测试失败')
      }
    } catch (err) {
      console.error('测试验证规则失败:', err)
      throw err
    }
  }
  
  /**
   * 获取验证统计信息
   */
  const fetchStatistics = async () => {
    try {
      const response = await validationService.getValidationStatistics()
      if (response.data.code === 200) {
        statistics.value = response.data.data
        return response.data.data
      } else {
        throw new Error(response.data.message || '获取统计失败')
      }
    } catch (err) {
      console.error('获取验证统计失败:', err)
      throw err
    }
  }
  
  /**
   * 关联主题到验证规则
   */
  const associateTopic = async (topic, ruleId) => {
    try {
      const response = await validationService.associateTopicToRule(topic, ruleId)
      if (response.data.code === 200) {
        return true
      } else {
        throw new Error(response.data.message || '关联失败')
      }
    } catch (err) {
      console.error('关联主题到验证规则失败:', err)
      throw err
    }
  }
  
  /**
   * 设置当前选中的规则
   */
  const setCurrentRule = (ruleId) => {
    currentRuleId.value = ruleId
  }
  
  /**
   * 根据类型获取规则列表
   */
  const getRulesByType = (type) => {
    return rules.value.filter(r => r.type === type)
  }
  
  return {
    // 状态
    rules,
    currentRuleId,
    loading,
    error,
    statistics,
    
    // 计算属性
    currentRule,
    enabledRulesCount,
    totalRulesCount,
    
    // 方法
    fetchRules,
    createRule,
    updateRule,
    deleteRule,
    testRule,
    fetchStatistics,
    associateTopic,
    setCurrentRule,
    getRulesByType
  }
})
