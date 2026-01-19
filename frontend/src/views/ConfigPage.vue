<template>
  <div class="config-page">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>模拟器配置</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleLoadConfig" :loading="loading">
              加载文件配置
            </el-button>
            <el-button type="success" @click="handleSaveAndLoad" :loading="loading">
              应用配置
            </el-button>
          </div>
        </div>
      </template>
      
      <el-form :model="config" label-width="140px" :rules="rules" ref="formRef">
        <!-- 基本配置 -->
        <el-divider content-position="left">基本配置</el-divider>
        
        <el-form-item label="设备数量" prop="deviceCount">
          <el-input-number 
            v-model="config.deviceCount" 
            :min="1" 
            :max="1000" 
            :step="1"
          />
          <span class="form-tip">模拟器将创建的设备数量</span>
        </el-form-item>
        
        <el-form-item label="设备ID模式" prop="deviceIdPattern">
          <el-input 
            v-model="config.deviceIdPattern" 
            placeholder="例如: device_{index}"
          />
          <span class="form-tip">使用{index}作为设备编号占位符</span>
        </el-form-item>
        
        <!-- MQTT配置 -->
        <el-divider content-position="left">MQTT配置</el-divider>
        
        <el-form-item label="Broker地址" prop="mqtt.brokerUrl">
          <el-input 
            v-model="config.mqtt.brokerUrl" 
            placeholder="tcp://localhost:1883"
          />
        </el-form-item>
        
        <el-form-item label="用户名">
          <el-input 
            v-model="config.mqtt.username" 
            placeholder="留空表示无需认证"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="密码">
          <el-input 
            v-model="config.mqtt.password" 
            type="password"
            placeholder="留空表示无需认证"
            show-password
            clearable
          />
        </el-form-item>
        
        <el-form-item label="主题" prop="mqtt.topic">
          <el-input 
            v-model="config.mqtt.topic" 
            placeholder="iot/devices/{deviceId}/data"
          />
          <span class="form-tip">使用{deviceId}作为设备ID占位符</span>
        </el-form-item>
        
        <el-form-item label="QoS等级" prop="mqtt.qos">
          <el-radio-group v-model="config.mqtt.qos">
            <el-radio :label="0">QoS 0 (最多一次)</el-radio>
            <el-radio :label="1">QoS 1 (至少一次)</el-radio>
            <el-radio :label="2">QoS 2 (恰好一次)</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="清除会话">
          <el-switch v-model="config.mqtt.cleanSession" />
          <span class="form-tip">重连时是否清除之前的会话</span>
        </el-form-item>
        
        <!-- 数据生成配置 -->
        <el-divider content-position="left">数据生成配置</el-divider>
        
        <el-form-item label="数据模板">
          <el-input 
            v-model="templateJson" 
            type="textarea" 
            :rows="6"
            placeholder='{"deviceId":"${deviceId}","timestamp":"${timestamp}","temperature":"${random:15:35}"}'
          />
          <span class="form-tip">
            支持变量: ${deviceId}, ${timestamp}, ${datetime}, ${random}, ${random:min:max}, ${uuid}
          </span>
        </el-form-item>
        
        <!-- 发送策略配置 -->
        <el-divider content-position="left">发送策略配置</el-divider>
        
        <el-form-item label="发送间隔(毫秒)" prop="sendStrategy.interval">
          <el-input-number 
            v-model="config.sendStrategy.interval" 
            :min="100" 
            :max="60000" 
            :step="100"
          />
          <span class="form-tip">设备发送数据的时间间隔</span>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 配置预览 -->
    <el-card shadow="hover" style="margin-top: 20px;">
      <template #header>
        <span>配置预览 (JSON格式)</span>
      </template>
      <pre class="config-preview">{{ JSON.stringify(config, null, 2) }}</pre>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { loadConfig, loadCustomConfig, clearAllDevices } from '@/services/api'

const formRef = ref(null)
const loading = ref(false)

const config = reactive({
  deviceCount: 5,
  deviceConfigMode: 'batch',
  protocol: 'mqtt',
  deviceIdPattern: 'device_{index}',
  mqtt: {
    brokerUrl: 'tcp://localhost:1883',
    username: '',
    password: '',
    topic: 'iot/devices/{deviceId}/data',
    qos: 1,
    cleanSession: true,
    connectionTimeout: 30,
    keepAliveInterval: 60
  },
  dataGeneration: {
    type: 'template',
    template: {
      deviceId: '${deviceId}',
      timestamp: '${timestamp}',
      temperature: '${random:15:35}',
      humidity: '${random:30:80}',
      status: 'online'
    }
  },
  sendStrategy: {
    type: 'fixed_interval',
    interval: 5000
  }
})

const templateJson = computed({
  get: () => JSON.stringify(config.dataGeneration.template, null, 2),
  set: (val) => {
    try {
      config.dataGeneration.template = JSON.parse(val)
    } catch (error) {
      ElMessage.warning('JSON格式不正确')
    }
  }
})

const rules = {
  deviceCount: [
    { required: true, message: '请输入设备数量', trigger: 'blur' },
    { type: 'number', min: 1, max: 1000, message: '设备数量必须在1-1000之间', trigger: 'blur' }
  ],
  deviceIdPattern: [
    { required: true, message: '请输入设备ID模式', trigger: 'blur' }
  ],
  'mqtt.brokerUrl': [
    { required: true, message: '请输入Broker地址', trigger: 'blur' }
  ],
  'mqtt.topic': [
    { required: true, message: '请输入主题', trigger: 'blur' }
  ],
  'sendStrategy.interval': [
    { required: true, message: '请输入发送间隔', trigger: 'blur' },
    { type: 'number', min: 100, message: '发送间隔最小为100毫秒', trigger: 'blur' }
  ]
}

const handleLoadConfig = async () => {
  loading.value = true
  try {
    const response = await loadConfig()
    if (response.data.code === 200) {
      ElMessage.success('配置文件加载成功')
    } else {
      ElMessage.error(response.data.message || '加载配置失败')
    }
  } catch (error) {
    ElMessage.error('加载配置失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

const handleSaveAndLoad = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) {
      ElMessage.warning('请检查表单输入')
      return
    }
    
    loading.value = true
    try {
      // 先清除现有设备
      await clearAllDevices()
      
      // 加载新配置
      const response = await loadCustomConfig(config)
      if (response.data.code === 200) {
        ElMessage.success('配置已应用，设备已创建')
      } else {
        ElMessage.error(response.data.message || '应用配置失败')
      }
    } catch (error) {
      ElMessage.error('应用配置失败: ' + error.message)
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.config-page {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.form-tip {
  margin-left: 10px;
  font-size: 12px;
  color: #909399;
}

.config-preview {
  background: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
  font-size: 13px;
  line-height: 1.5;
  max-height: 400px;
  overflow-y: auto;
}

:deep(.el-divider__text) {
  font-weight: 600;
  color: #409eff;
}
</style>
