<template>
  <el-dialog
    :model-value="modelValue"
    :title="mode === 'create' ? '新建订阅客户端' : '编辑订阅客户端'"
    width="700px"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
    >
      <el-form-item label="客户端名称" prop="name">
        <el-input v-model="form.name" placeholder="请输入客户端名称" />
      </el-form-item>

      <el-form-item label="描述" prop="description">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="2"
          placeholder="请输入描述信息"
        />
      </el-form-item>

      <el-divider content-position="left">MQTT连接配置</el-divider>

      <el-form-item label="Broker地址" prop="connection.brokerUrl">
        <el-input v-model="form.connection.brokerUrl" placeholder="tcp://localhost:1883" />
      </el-form-item>

      <el-form-item label="客户端ID" prop="connection.clientId">
        <el-input v-model="form.connection.clientId" placeholder="自动生成" />
        <template #append>
          <el-button :icon="Refresh" @click="generateClientId" />
        </template>
      </el-form-item>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="用户名">
            <el-input v-model="form.connection.username" placeholder="可选" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="密码">
            <el-input v-model="form.connection.password" type="password" placeholder="可选" show-password />
          </el-form-item>
        </el-col>
      </el-row>

      <el-divider content-position="left">订阅主题</el-divider>

      <el-form-item label="主题列表" required>
        <div class="topics-container">
          <div v-for="(topic, index) in form.topics" :key="index" class="topic-item">
            <el-input
              v-model="topic.topic"
              placeholder="iot/devices/+/data"
              style="flex: 1"
            />
            <el-select v-model="topic.qos" placeholder="QoS" style="width: 100px">
              <el-option label="QoS 0" :value="0" />
              <el-option label="QoS 1" :value="1" />
              <el-option label="QoS 2" :value="2" />
            </el-select>
            <el-button
              type="danger"
              :icon="Delete"
              circle
              @click="removeTopic(index)"
            />
          </div>
          <el-button :icon="Plus" @click="addTopic" style="width: 100%">添加主题</el-button>
        </div>
      </el-form-item>

      <el-form-item label="自动启动">
        <el-switch v-model="form.autoStart" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">
        {{ mode === 'create' ? '创建' : '保存' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Delete, Refresh } from '@element-plus/icons-vue'
import { useSubscriberStore } from '@/stores/subscriber'

const props = defineProps({
  modelValue: Boolean,
  subscriber: Object,
  mode: {
    type: String,
    default: 'create' // 'create' | 'edit'
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const subscriberStore = useSubscriberStore()
const formRef = ref(null)
const submitting = ref(false)

const defaultForm = () => ({
  name: '',
  description: '',
  connection: {
    brokerUrl: 'tcp://localhost:1883',
    clientId: `subscriber-${Date.now()}`,
    username: '',
    password: '',
    cleanSession: true,
    keepAliveInterval: 60,
    connectionTimeout: 30
  },
  topics: [
    { topic: 'iot/devices/+/data', qos: 1 }
  ],
  autoStart: false,
  messageBufferSize: 1000,
  enableMetrics: true
})

const form = ref(defaultForm())

const rules = {
  name: [
    { required: true, message: '请输入客户端名称', trigger: 'blur' }
  ],
  'connection.brokerUrl': [
    { required: true, message: '请输入Broker地址', trigger: 'blur' },
    { pattern: /^(tcp|mqtt):\/\/.+:\d+$/, message: '格式: tcp://host:port', trigger: 'blur' }
  ],
  'connection.clientId': [
    { required: true, message: '请输入客户端ID', trigger: 'blur' }
  ]
}

// 生成客户端ID
const generateClientId = () => {
  form.value.connection.clientId = `subscriber-${Date.now()}`
}

// 添加主题
const addTopic = () => {
  form.value.topics.push({ topic: '', qos: 1 })
}

// 移除主题
const removeTopic = (index) => {
  form.value.topics.splice(index, 1)
}

// 关闭对话框
const handleClose = () => {
  emit('update:modelValue', false)
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()

    // 验证至少有一个主题
    if (form.value.topics.length === 0) {
      ElMessage.warning('请至少添加一个订阅主题')
      return
    }

    // 验证主题不为空
    const emptyTopics = form.value.topics.filter(t => !t.topic)
    if (emptyTopics.length > 0) {
      ElMessage.warning('请填写所有主题')
      return
    }

    submitting.value = true

    if (props.mode === 'create') {
      await subscriberStore.createSubscriber(form.value)
      ElMessage.success('创建成功')
    } else {
      await subscriberStore.updateSubscriber(props.subscriber.subscriberId, form.value)
      ElMessage.success('更新成功')
    }

    emit('success')
    handleClose()
  } catch (error) {
    if (error.message) {
      ElMessage.error(error.message)
    }
  } finally {
    submitting.value = false
  }
}

// 监听对话框打开，重置表单
watch(() => props.modelValue, (newVal) => {
  if (newVal) {
    if (props.mode === 'edit' && props.subscriber) {
      // 编辑模式，填充现有数据
      form.value = {
        ...defaultForm(),
        ...props.subscriber.config
      }
    } else {
      // 创建模式，使用默认值
      form.value = defaultForm()
    }
    // 重置表单验证状态
    formRef.value?.clearValidate()
  }
})
</script>

<style scoped>
.topics-container {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.topic-item {
  display: flex;
  gap: 10px;
  align-items: center;
}
</style>
