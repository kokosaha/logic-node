<template>
  <div class="message-monitor">
    <!-- 订阅客户端选择和统计 -->
    <el-card shadow="never" class="toolbar-card">
      <el-row :gutter="20" align="middle">
        <el-col :span="6">
          <el-select
            v-model="currentSubscriberId"
            placeholder="选择订阅客户端"
            style="width: 100%"
            @change="handleSubscriberChange"
          >
            <el-option
              v-for="sub in subscriberStore.subscribers"
              :key="sub.subscriberId"
              :label="sub.name"
              :value="sub.subscriberId"
            >
              <span>{{ sub.name }}</span>
              <el-tag v-if="sub.connected" type="success" size="small" style="margin-left: 10px">在线</el-tag>
            </el-option>
          </el-select>
        </el-col>
        <el-col :span="18">
          <el-row :gutter="20">
            <el-col :span="6">
              <el-statistic title="总消息数" :value="messageStore.totalMessageCount" />
            </el-col>
            <el-col :span="6">
              <el-statistic title="验证失败" :value="messageStore.invalidMessageCount">
                <template #suffix>
                  <el-icon color="#F56C6C"><Warning /></el-icon>
                </template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="缓冲区使用" :value="bufferUsage" suffix="%" />
            </el-col>
            <el-col :span="6">
              <el-tag :type="messageStore.paused ? 'warning' : 'success'" size="large">
                {{ messageStore.paused ? '已暂停' : '接收中' }}
              </el-tag>
            </el-col>
          </el-row>
        </el-col>
      </el-row>

      <el-divider />

      <!-- 过滤器和操作 -->
      <el-row :gutter="20" align="middle">
        <el-col :span="18">
          <el-space wrap>
            <el-input
              v-model="filter.topic"
              placeholder="过滤主题"
              clearable
              style="width: 200px"
              :prefix-icon="Search"
            />
            <el-input
              v-model="filter.deviceId"
              placeholder="过滤设备ID"
              clearable
              style="width: 150px"
            />
            <el-select v-model="filter.isValid" placeholder="验证状态" clearable style="width: 120px">
              <el-option label="全部" :value="null" />
              <el-option label="验证通过" :value="true" />
              <el-option label="验证失败" :value="false" />
            </el-select>
            <el-input
              v-model="filter.payloadContains"
              placeholder="内容包含"
              clearable
              style="width: 150px"
            />
          </el-space>
        </el-col>
        <el-col :span="6">
          <el-space wrap style="float: right">
            <el-button
              type="primary"
              :icon="Refresh"
              @click="handleRefresh"
              :loading="messageStore.loading"
            >刷新</el-button>
            <el-button
              :type="messageStore.paused ? 'success' : 'warning'"
              :icon="messageStore.paused ? VideoPlay : VideoPause"
              @click="messageStore.togglePause()"
            >{{ messageStore.paused ? '继续' : '暂停' }}</el-button>
            <el-button :icon="Delete" @click="handleClearMessages">清空</el-button>
            <el-button :icon="Download" @click="handleExportMessages">导出</el-button>
          </el-space>
        </el-col>
      </el-row>
    </el-card>

    <!-- 消息列表 -->
    <el-card shadow="never" class="messages-card">
      <div class="messages-header">
        <span>消息列表 ({{ messageStore.filteredMessages.length }} 条)</span>
        <el-switch
          v-model="messageStore.autoScroll"
          active-text="自动滚动"
          @change="messageStore.toggleAutoScroll()"
        />
      </div>

      <div ref="messagesContainer" class="messages-container">
        <div
          v-for="message in messageStore.filteredMessages"
          :key="message.messageId"
          class="message-item"
          :class="{ 'message-invalid': message.validationResult && !message.validationResult.isValid }"
        >
          <div class="message-header">
            <div class="message-meta">
              <el-tag size="small" type="info">{{ formatTime(message.timestamp) }}</el-tag>
              <el-tag size="small">{{ message.topic }}</el-tag>
              <el-tag v-if="message.deviceId" size="small" type="warning">{{ message.deviceId }}</el-tag>
              <el-tag size="small">QoS {{ message.qos }}</el-tag>
              <el-tag
                v-if="message.validationResult"
                size="small"
                :type="message.validationResult.isValid ? 'success' : 'danger'"
              >
                <el-icon><component :is="message.validationResult.isValid ? 'CircleCheck' : 'CircleClose'" /></el-icon>
                {{ message.validationResult.isValid ? '验证通过' : '验证失败' }}
              </el-tag>
            </div>
            <el-button
              size="small"
              text
              :icon="expanded[message.messageId] ? 'ArrowUp' : 'ArrowDown'"
              @click="toggleExpand(message.messageId)"
            >{{ expanded[message.messageId] ? '收起' : '展开' }}</el-button>
          </div>

          <div v-if="expanded[message.messageId]" class="message-body">
            <div class="payload-container">
              <div class="payload-header">
                <span>消息内容:</span>
                <el-button size="small" text :icon="CopyDocument" @click="copyPayload(message.payload)">复制</el-button>
              </div>
              <pre class="payload-content">{{ formatJSON(message.payload) }}</pre>
            </div>

            <!-- 验证错误信息 -->
            <div v-if="message.validationResult && !message.validationResult.isValid" class="validation-errors">
              <div class="error-header">
                <el-icon color="#F56C6C"><Warning /></el-icon>
                验证错误:
              </div>
              <ul class="error-list">
                <li v-for="(error, index) in message.validationResult.errors" :key="index">
                  {{ error }}
                </li>
              </ul>
            </div>
          </div>
        </div>

        <el-empty v-if="messageStore.filteredMessages.length === 0">
          <template #description>
            <div>
              <p v-if="!currentSubscriberId" style="color: #909399;">请先选择订阅客户端</p>
              <p v-else-if="!subscriberStore.subscribers.find(s => s.subscriberId === currentSubscriberId)?.connected" style="color: #F56C6C;">
                订阅客户端未连接到MQTT Broker，请先启动订阅客户端
              </p>
              <p v-else style="color: #909399;">
                暂无消息，等待设备发送数据...
                <br />
                <small>确保设备已启动并正在发送消息到订阅的topic</small>
              </p>
            </div>
          </template>
        </el-empty>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick, watchEffect } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, VideoPlay, VideoPause, Delete, Download, Warning,
  CircleCheck, CircleClose, CopyDocument, Refresh
} from '@element-plus/icons-vue'
import { useSubscriberStore } from '@/stores/subscriber'
import { useMessageStore } from '@/stores/message'
import websocketService from '@/services/websocket'

const subscriberStore = useSubscriberStore()
const messageStore = useMessageStore()

const currentSubscriberId = ref(null)
const messagesContainer = ref(null)
const expanded = ref({}) // 展开状态
const filter = computed(() => messageStore.filter)
const bufferUsage = computed(() => {
  if (!messageStore.bufferStats) return 0
  const stats = messageStore.bufferStats
  return stats.capacity > 0 ? Math.round((stats.size / stats.capacity) * 100) : 0
})

// 格式化时间
const formatTime = (timestamp) => {
  const date = new Date(timestamp)
  return date.toLocaleTimeString('zh-CN', { hour12: false })
}

// 格式化JSON
const formatJSON = (str) => {
  try {
    const obj = JSON.parse(str)
    return JSON.stringify(obj, null, 2)
  } catch {
    return str
  }
}

// 切换展开/收起
const toggleExpand = (messageId) => {
  expanded.value[messageId] = !expanded.value[messageId]
}

// 复制payload
const copyPayload = async (payload) => {
  try {
    await navigator.clipboard.writeText(payload)
    ElMessage.success('已复制到剪贴板')
  } catch {
    ElMessage.error('复制失败')
  }
}

// 切换订阅客户端
const handleSubscriberChange = async (subscriberId) => {
  await messageStore.setCurrentSubscriber(subscriberId)
  expanded.value = {}
}

// 手动刷新消息
const handleRefresh = async () => {
  if (!currentSubscriberId.value) {
    ElMessage.warning('请先选择订阅客户端')
    return
  }
  
  try {
    console.log('🔄 手动刷新消息列表')
    await messageStore.fetchMessages(currentSubscriberId.value)
    ElMessage.success('刷新成功')
    // 刷新后滚动到顶部
    nextTick(() => {
      scrollToTop()
    })
  } catch (error) {
    ElMessage.error(error.message || '刷新失败')
  }
}

// 清空消息
const handleClearMessages = () => {
  if (!currentSubscriberId.value) {
    ElMessage.warning('请先选择订阅客户端')
    return
  }

  ElMessageBox.confirm('确定要清空所有消息吗？', '清空确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await messageStore.clearMessages(currentSubscriberId.value)
      expanded.value = {}
      ElMessage.success('清空成功')
    } catch (error) {
      ElMessage.error(error.message || '清空失败')
    }
  }).catch(() => {})
}

// 导出消息
const handleExportMessages = () => {
  if (!currentSubscriberId.value) {
    ElMessage.warning('请先选择订阅客户端')
    return
  }

  ElMessageBox.confirm('选择导出格式', '导出消息', {
    confirmButtonText: 'JSON',
    cancelButtonText: 'CSV',
    distinguishCancelAndClose: true
  }).then(() => {
    messageStore.exportMessages(currentSubscriberId.value, 'json')
    ElMessage.success('导出成功')
  }).catch((action) => {
    if (action === 'cancel') {
      messageStore.exportMessages(currentSubscriberId.value, 'csv')
      ElMessage.success('导出成功')
    }
  })
}

// 自动滚动到顶部（显示最新消息）
const scrollToTop = () => {
  if (!messageStore.autoScroll || !messagesContainer.value) {
    console.log('⏸️ 自动滚动已禁用或容器未就绪')
    return
  }
  nextTick(() => {
    messagesContainer.value.scrollTop = 0  // 滚动到顶部
    console.log('⬆️ 已滚动到顶部显示最新消息')
  })
}

// 使用 watchEffect 确保响应任何相关状态变化
watchEffect(() => {
  const messages = messageStore.filteredMessages
  const count = messages.length
  
  if (count > 0) {
    console.log(`🔄 消息列表自动更新检测: 共 ${count} 条消息`)
    console.log(`   最新消息: ID=${messages[0].messageId}, 时间=${new Date(messages[0].timestamp).toLocaleTimeString()}`)
    
    // 自动滚动到顶部
    nextTick(() => {
      scrollToTop()
    })
  }
})

// 监听消息数量变化
watch(() => messageStore.filteredMessages.length, (newCount, oldCount) => {
  if (newCount !== oldCount) {
    console.log(`📊 消息数量变化: ${oldCount} -> ${newCount}`)
  }
}, { immediate: false })

// WebSocket消息处理
const handleWebSocketMessage = (data) => {
  console.log('🔔 MessageMonitor收到WebSocket消息:', {
    messageId: data.messageId,
    topic: data.topic,
    timestamp: data.timestamp,
    subscriberId: data.subscriberId
  })
  
  // 添加消息到store
  messageStore.addMessage(data)
  
  console.log(`💬 当前显示的消息数: ${messageStore.filteredMessages.length}`)
  
  // 多次尝试确保滚动成功
  nextTick(() => {
    scrollToTop()
    setTimeout(() => scrollToTop(), 100)
  })
}

onMounted(async () => {
  console.log('🚀 消息监控页面加载')
  
  // 确保WebSocket已连接
  if (!websocketService.isConnected()) {
    console.log('🔌 WebSocket未连接，开始连接...')
    websocketService.connect()
    // 等待连接建立
    await new Promise(resolve => setTimeout(resolve, 1000))
  } else {
    console.log('✅ WebSocket已连接')
  }
  
  // 加载订阅客户端列表
  await subscriberStore.fetchSubscribers()
  console.log('📋 订阅客户端列表数量:', subscriberStore.subscribers.length)

  // 如果有订阅客户端，默认选择第一个
  if (subscriberStore.subscribers.length > 0) {
    currentSubscriberId.value = subscriberStore.subscribers[0].subscriberId
    console.log('🎯 默认选择订阅客户端:', currentSubscriberId.value)
    await handleSubscriberChange(currentSubscriberId.value)
  } else {
    console.warn('⚠️ 没有订阅客户端')
  }

  // 监听WebSocket消息
  console.log('👂 注册WebSocket消息监听器')
  websocketService.on('mqtt_message', handleWebSocketMessage)
})

onUnmounted(() => {
  websocketService.off('mqtt_message', handleWebSocketMessage)
})
</script>

<style scoped>
.message-monitor {
  display: flex;
  flex-direction: column;
  gap: 20px;
  height: calc(100vh - 140px);
}

.toolbar-card {
  flex-shrink: 0;
}

.messages-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.messages-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 15px;
  border-bottom: 1px solid #DCDFE6;
  font-size: 16px;
  font-weight: 600;
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  margin-top: 15px;
  padding-right: 10px;
}

.message-item {
  background: #fff;
  border: 1px solid #EBEEF5;
  border-radius: 4px;
  padding: 12px;
  margin-bottom: 10px;
  transition: all 0.3s;
}

.message-item:hover {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.message-invalid {
  border-left: 3px solid #F56C6C;
  background: #FEF0F0;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.message-meta {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.message-body {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #DCDFE6;
}

.payload-container {
  background: #F5F7FA;
  border-radius: 4px;
  padding: 10px;
}

.payload-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-size: 12px;
  color: #606266;
  font-weight: 600;
}

.payload-content {
  margin: 0;
  padding: 10px;
  background: #fff;
  border: 1px solid #DCDFE6;
  border-radius: 4px;
  font-size: 12px;
  line-height: 1.6;
  overflow-x: auto;
}

.validation-errors {
  margin-top: 12px;
  padding: 10px;
  background: #FEF0F0;
  border-left: 3px solid #F56C6C;
  border-radius: 4px;
}

.error-header {
  display: flex;
  align-items: center;
  gap: 5px;
  font-weight: 600;
  color: #F56C6C;
  margin-bottom: 8px;
}

.error-list {
  margin: 0;
  padding-left: 20px;
  color: #606266;
  font-size: 12px;
}

.error-list li {
  margin-bottom: 4px;
}
</style>
