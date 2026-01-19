import axios from 'axios'

// 创建axios实例
const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    return response
  },
  error => {
    console.error('响应错误:', error)
    return Promise.reject(error)
  }
)

// ========== 配置管理 API ==========

/**
 * 从配置文件加载设备
 */
export const loadConfig = () => {
  return request.post('/config/load')
}

/**
 * 从自定义配置加载设备
 */
export const loadCustomConfig = (config) => {
  return request.post('/config/custom', config)
}

// ========== 设备管理 API ==========

/**
 * 获取所有设备列表
 */
export const getAllDevices = () => {
  return request.get('/devices')
}

/**
 * 获取单个设备详情
 */
export const getDevice = (deviceId) => {
  return request.get(`/devices/${deviceId}`)
}

/**
 * 启动所有设备
 */
export const startAllDevices = () => {
  return request.post('/devices/start')
}

/**
 * 停止所有设备
 */
export const stopAllDevices = () => {
  return request.post('/devices/stop')
}

/**
 * 启动单个设备
 */
export const startDevice = (deviceId) => {
  return request.post(`/devices/${deviceId}/start`)
}

/**
 * 停止单个设备
 */
export const stopDevice = (deviceId) => {
  return request.post(`/devices/${deviceId}/stop`)
}

/**
 * 清除所有设备
 */
export const clearAllDevices = () => {
  return request.post('/devices/clear')
}

// ========== 状态查询 API ==========

/**
 * 获取模拟器统计信息
 */
export const getStatus = () => {
  return request.get('/status')
}

/**
 * 健康检查
 */
export const checkHealth = () => {
  return request.get('/health')
}

export default request
