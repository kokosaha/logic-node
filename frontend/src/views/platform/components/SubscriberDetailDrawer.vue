<template>
  <el-drawer
    :model-value="modelValue"
    title="订阅客户端详情"
    size="60%"
    @close="handleClose"
  >
    <div v-if="subscriber" class="detail-content">
      <!-- 基本信息 -->
      <el-descriptions title="基本信息" :column="2" border>
        <el-descriptions-item label="客户端ID">{{ subscriber.subscriberId }}</el-descriptions-item>
        <el-descriptions-item label="名称">{{ subscriber.name }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(subscriber.status)">
            {{ getStatusText(subscriber.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="连接状态">
          <el-icon :color="subscriber.connected ? '#67C23A' : '#909399'" size="18">
            <component :is="subscriber.connected ? 'CircleCheck' : 'CircleClose'" />
          </el-icon>
          {{ subscriber.connected ? '已连接' : '未连接' }}
        </el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">
          {{ subscriber.description || '-' }}
        </el-descriptions-item>
      </el-descriptions>

      <!-- 连接配置 -->
      <el-descriptions title="连接配置" :column="2" border style="margin-top: 20px">
        <el-descriptions-item label="Broker地址">
          {{ subscriber.config?.connection?.brokerUrl }}
        </el-descriptions-item>
        <el-descriptions-item label="客户端ID">
          {{ subscriber.config?.connection?.clientId }}
        </el-descriptions-item>
        <el-descriptions-item label="用户名">
          {{ subscriber.config?.connection?.username || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="清除会话">
          {{ subscriber.config?.connection?.cleanSession ? '是' : '否' }}
        </el-descriptions-item>
        <el-descriptions-item label="心跳间隔">
          {{ subscriber.config?.connection?.keepAliveInterval }}秒
        </el-descriptions-item>
        <el-descriptions-item label="连接超时">
          {{ subscriber.config?.connection?.connectionTimeout }}秒
        </el-descriptions-item>
      </el-descriptions>

      <!-- 订阅主题 -->
      <div class="section" style="margin-top: 20px">
        <div class="section-title">订阅主题</div>
        <el-table :data="subscriber.subscribedTopics || []" border style="margin-top: 10px">
          <el-table-column prop="topic" label="主题" />
          <el-table-column prop="qos" label="QoS" width="100" align="center" />
          <el-table-column label="操作" width="150" align="center">
            <template #default="{ row }">
              <el-button
                type="danger"
                size="small"
                :icon="Delete"
                @click="handleUnsubscribe(row)"
              >取消订阅</el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-button
          :icon="Plus"
          type="primary"
          style="margin-top: 10px; width: 100%"
          @click="showAddTopicDialog"
        >添加主题</el-button>
      </div>

      <!-- 统计信息 -->
      <div class="section" style="margin-top: 20px">
        <div class="section-title">统计信息</div>
        <el-row :gutter="20" style="margin-top: 10px">
          <el-col :span="8">
            <el-statistic title="总消息数" :value="subscriber.statistics?.totalMessages?.value || 0" />
          </el-col>
          <el-col :span="8">
            <el-statistic title="验证通过" :value="subscriber.statistics?.validMessages?.value || 0">
              <template #suffix>
                <el-icon color="#67C23A"><CircleCheck /></el-icon>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="8">
            <el-statistic title="验证失败" :value="subscriber.statistics?.invalidMessages?.value || 0">
              <template #suffix>
                <el-icon color="#F56C6C"><CircleClose /></el-icon>
              </template>
            </el-statistic>
          </el-col>
        </el-row>
        <el-row :gutter="20" style="margin-top: 20px">
          <el-col :span="12">
            <el-statistic
              title="消息速率"
              :value="subscriber.statistics?.messageRate || 0"
              :precision="2"
              suffix="条/秒"
            />
          </el-col>
          <el-col :span="12">
            <el-statistic
              title="验证通过率"
              :value="subscriber.statistics?.validationPassRate || 0"
              :precision="1"
              suffix="%"
            />
          </el-col>
        </el-row>
      </div>

      <!-- 操作按钮 -->
      <div class="actions" style="margin-top: 30px">
        <el-space wrap>
          <el-button
            v-if="!subscriber.connected"
            type="success"
            :icon="VideoPlay"
            @click="handleStart"
          >启动客户端</el-button>
          <el-button
            v-else
            type="warning"
            :icon="VideoPause"
            @click="handleStop"
          >停止客户端</el-button>
          <el-button :icon="Refresh" @click="loadDetail">刷新</el-button>
        </el-space>
      </div>
    </div>

    <el-empty v-else description="加载中..." />

    <!-- 添加主题对话框 -->
    <el-dialog
      v-model="addTopicDialogVisible"
      title="添加订阅主题"
      width="500px"
    >
      <el-form :model="topicForm" label-width="80px">
        <el-form-item label="主题" required>
          <el-input v-model="topicForm.topic" placeholder="iot/devices/+/data" />
        </el-form-item>
        <el-form-item label="QoS" required>
          <el-select v-model="topicForm.qos" style="width: 100%">
            <el-option label="QoS 0" :value="0" />
            <el-option label="QoS 1" :value="1" />
            <el-option label="QoS 2" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addTopicDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAddTopic">确定</el-button>
      </template>
    </el-dialog>
  </el-drawer>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import {
  CircleCheck, CircleClose, VideoPlay, VideoPause,
  Refresh, Plus, Delete
} from '@element-plus/icons-vue'
import { useSubscriberStore } from '@/stores/subscriber'

const props = defineProps({
  modelValue: Boolean,
  subscriberId: String
})

const emit = defineEmits(['update:modelValue'])

const subscriberStore = useSubscriberStore()
const subscriber = ref(null)
const addTopicDialogVisible = ref(false)
const topicForm = ref({ topic: '', qos: 1 })

// 获取状态类型
const getStatusType = (status) => {
  const types = {
    'CONNECTED': 'success',
    'CONNECTING': 'warning',
    'STOPPED': 'info',
    'ERROR': 'danger',
    'CREATED': 'info'
  }
  return types[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const texts = {
    'CONNECTED': '已连接',
    'CONNECTING': '连接中',
    'STOPPED': '已停止',
    'ERROR': '错误',
    'CREATED': '已创建'
  }
  return texts[status] || status
}

// 加载详情
const loadDetail = async () => {
  if (!props.subscriberId) return
  try {
    subscriber.value = await subscriberStore.fetchSubscriberInfo(props.subscriberId)
  } catch (error) {
    ElMessage.error('加载详情失败')
  }
}

// 启动客户端
const handleStart = async () => {
  try {
    await subscriberStore.startSubscriber(props.subscriberId)
    ElMessage.success('启动成功')
    await loadDetail()
  } catch (error) {
    ElMessage.error(error.message || '启动失败')
  }
}

// 停止客户端
const handleStop = async () => {
  try {
    await subscriberStore.stopSubscriber(props.subscriberId)
    ElMessage.success('停止成功')
    await loadDetail()
  } catch (error) {
    ElMessage.error(error.message || '停止失败')
  }
}

// 显示添加主题对话框
const showAddTopicDialog = () => {
  topicForm.value = { topic: '', qos: 1 }
  addTopicDialogVisible.value = true
}

// 添加主题
const handleAddTopic = async () => {
  if (!topicForm.value.topic) {
    ElMessage.warning('请输入主题')
    return
  }

  try {
    const topics = [...(subscriber.value.config?.topics || []), topicForm.value]
    await subscriberStore.updateTopics(props.subscriberId, topics)
    ElMessage.success('添加成功')
    addTopicDialogVisible.value = false
    await loadDetail()
  } catch (error) {
    ElMessage.error(error.message || '添加失败')
  }
}

// 取消订阅
const handleUnsubscribe = async (topic) => {
  try {
    const topics = (subscriber.value.config?.topics || []).filter(t => t.topic !== topic)
    await subscriberStore.updateTopics(props.subscriberId, topics)
    ElMessage.success('取消订阅成功')
    await loadDetail()
  } catch (error) {
    ElMessage.error(error.message || '取消订阅失败')
  }
}

// 关闭抽屉
const handleClose = () => {
  emit('update:modelValue', false)
}

// 监听抽屉打开，加载详情
watch(() => props.modelValue, (newVal) => {
  if (newVal && props.subscriberId) {
    loadDetail()
  }
})
</script>

<style scoped>
.detail-content {
  padding: 0 20px 20px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  padding-bottom: 10px;
  border-bottom: 1px solid #DCDFE6;
}

.actions {
  display: flex;
  justify-content: center;
  padding: 20px 0;
  border-top: 1px solid #DCDFE6;
}
</style>
