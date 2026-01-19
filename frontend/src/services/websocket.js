/**
 * WebSocket服务 - 实时接收订阅消息
 */

class WebSocketService {
  constructor() {
    this.ws = null
    this.reconnectTimer = null
    this.reconnectDelay = 3000 // 重连延迟（毫秒）
    this.maxReconnectDelay = 30000 // 最大重连延迟
    this.currentReconnectDelay = this.reconnectDelay
    this.isManualClose = false // 是否手动关闭
    this.messageHandlers = new Map() // 消息处理器 (type -> handler)
    this.subscribedClients = new Set() // 已订阅的订阅客户端ID集合
  }

  /**
   * 连接WebSocket
   * @param {string} url - WebSocket URL（可选，默认使用当前host）
   */
  connect(url = null) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      console.log('WebSocket已连接')
      return
    }

    // 如果未指定URL，使用当前host
    if (!url) {
      const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
      const host = window.location.host
      url = `${protocol}//${host}/ws/messages`
    }

    console.log('连接WebSocket:', url)
    this.isManualClose = false

    try {
      this.ws = new WebSocket(url)

      this.ws.onopen = () => {
        console.log('WebSocket连接成功')
        this.currentReconnectDelay = this.reconnectDelay

        // 重新订阅之前订阅的客户端
        this.subscribedClients.forEach(subscriberId => {
          this.subscribe(subscriberId)
        })

        // 触发连接成功事件
        this.handleMessage({
          type: 'ws_connected',
          data: { timestamp: Date.now() }
        })
      }

      this.ws.onmessage = (event) => {
        try {
          const message = JSON.parse(event.data)
          this.handleMessage(message)
        } catch (error) {
          console.error('解析WebSocket消息失败:', error, event.data)
        }
      }

      this.ws.onerror = (error) => {
        console.error('WebSocket错误:', error)
      }

      this.ws.onclose = (event) => {
        console.log('WebSocket连接关闭:', event.code, event.reason)

        // 触发连接关闭事件
        this.handleMessage({
          type: 'ws_disconnected',
          data: { code: event.code, reason: event.reason }
        })

        // 如果不是手动关闭，则尝试重连
        if (!this.isManualClose) {
          this.reconnect()
        }
      }
    } catch (error) {
      console.error('创建WebSocket连接失败:', error)
      this.reconnect()
    }
  }

  /**
   * 断开WebSocket连接
   */
  disconnect() {
    this.isManualClose = true
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
    if (this.ws) {
      this.ws.close()
      this.ws = null
    }
    console.log('WebSocket已断开')
  }

  /**
   * 重连WebSocket
   */
  reconnect() {
    if (this.reconnectTimer) {
      return
    }

    console.log(`${this.currentReconnectDelay / 1000}秒后尝试重连WebSocket...`)

    this.reconnectTimer = setTimeout(() => {
      this.reconnectTimer = null
      this.connect()

      // 指数退避重连延迟
      this.currentReconnectDelay = Math.min(
        this.currentReconnectDelay * 2,
        this.maxReconnectDelay
      )
    }, this.currentReconnectDelay)
  }

  /**
   * 发送消息
   * @param {Object} message - 消息对象
   */
  send(message) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(JSON.stringify(message))
    } else {
      console.warn('WebSocket未连接，无法发送消息')
    }
  }

  /**
   * 订阅订阅客户端的消息
   * @param {string} subscriberId - 订阅客户端ID
   */
  subscribe(subscriberId) {
    this.subscribedClients.add(subscriberId)
    this.send({
      type: 'subscribe',
      subscriberId: subscriberId
    })
    console.log('订阅订阅客户端:', subscriberId)
  }

  /**
   * 取消订阅
   * @param {string} subscriberId - 订阅客户端ID
   */
  unsubscribe(subscriberId) {
    this.subscribedClients.delete(subscriberId)
    this.send({
      type: 'unsubscribe',
      subscriberId: subscriberId
    })
    console.log('取消订阅订阅客户端:', subscriberId)
  }

  /**
   * 发送心跳
   */
  ping() {
    this.send({ type: 'ping' })
  }

  /**
   * 注册消息处理器
   * @param {string} type - 消息类型
   * @param {Function} handler - 处理函数
   */
  on(type, handler) {
    if (!this.messageHandlers.has(type)) {
      this.messageHandlers.set(type, [])
    }
    this.messageHandlers.get(type).push(handler)
  }

  /**
   * 取消注册消息处理器
   * @param {string} type - 消息类型
   * @param {Function} handler - 处理函数
   */
  off(type, handler) {
    if (this.messageHandlers.has(type)) {
      const handlers = this.messageHandlers.get(type)
      const index = handlers.indexOf(handler)
      if (index !== -1) {
        handlers.splice(index, 1)
      }
    }
  }

  /**
   * 处理接收到的消息
   * @param {Object} message - 消息对象
   */
  handleMessage(message) {
    const { type, data } = message
    
    console.log('📨 WebSocket收到消息:', {
      type: type,
      dataPreview: data
    })

    // 调用注册的处理器
    if (this.messageHandlers.has(type)) {
      this.messageHandlers.get(type).forEach(handler => {
        try {
          handler(data, message)
        } catch (error) {
          console.error('❌ WebSocket消息处理器执行失败:', error)
        }
      })
    } else {
      console.warn('⚠️ 没有处理器处理消息类型:', type)
    }

    // 通用处理器（处理所有消息）
    if (this.messageHandlers.has('*')) {
      this.messageHandlers.get('*').forEach(handler => {
        try {
          handler(data, message)
        } catch (error) {
          console.error('通用消息处理器执行失败:', error)
        }
      })
    }
  }

  /**
   * 检查连接状态
   */
  isConnected() {
    return this.ws && this.ws.readyState === WebSocket.OPEN
  }

  /**
   * 获取连接状态
   */
  getReadyState() {
    if (!this.ws) return WebSocket.CLOSED
    return this.ws.readyState
  }
}

// 创建单例
const websocketService = new WebSocketService()

export default websocketService
