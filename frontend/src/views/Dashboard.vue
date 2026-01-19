<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <el-icon class="stat-icon total"><Box /></el-icon>
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalDevices }}</div>
              <div class="stat-label">总设备数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <el-icon class="stat-icon running"><VideoPlay /></el-icon>
            <div class="stat-content">
              <div class="stat-value">{{ stats.runningDevices }}</div>
              <div class="stat-label">运行中</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <el-icon class="stat-icon stopped"><VideoPause /></el-icon>
            <div class="stat-content">
              <div class="stat-value">{{ stats.stoppedDevices }}</div>
              <div class="stat-label">已停止</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <el-icon class="stat-icon error"><CircleClose /></el-icon>
            <div class="stat-content">
              <div class="stat-value">{{ stats.errorDevices }}</div>
              <div class="stat-label">错误</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>发送统计</span>
            </div>
          </template>
          <div class="stat-detail">
            <div class="stat-detail-item">
              <span class="label">总发送次数：</span>
              <span class="value success">{{ stats.totalSendCount }}</span>
            </div>
            <div class="stat-detail-item">
              <span class="label">总错误次数：</span>
              <span class="value danger">{{ stats.totalErrorCount }}</span>
            </div>
            <div class="stat-detail-item">
              <span class="label">成功率：</span>
              <span class="value">{{ successRate }}%</span>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>快速操作</span>
            </div>
          </template>
          <div class="quick-actions">
            <el-button type="primary" :icon="VideoPlay" @click="handleStartAll" :loading="loading">
              启动所有设备
            </el-button>
            <el-button type="warning" :icon="VideoPause" @click="handleStopAll" :loading="loading">
              停止所有设备
            </el-button>
            <el-button type="success" :icon="Refresh" @click="loadStats" :loading="loading">
              刷新数据
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Box, VideoPlay, VideoPause, CircleClose, Refresh } from '@element-plus/icons-vue'
import { getStatus, startAllDevices, stopAllDevices } from '@/services/api'

const stats = ref({
  totalDevices: 0,
  runningDevices: 0,
  stoppedDevices: 0,
  errorDevices: 0,
  idleDevices: 0,
  totalSendCount: 0,
  totalErrorCount: 0
})

const loading = ref(false)
let timer = null

const successRate = computed(() => {
  const total = stats.value.totalSendCount + stats.value.totalErrorCount
  if (total === 0) return '100.00'
  return ((stats.value.totalSendCount / total) * 100).toFixed(2)
})

const loadStats = async () => {
  try {
    const response = await getStatus()
    if (response.data.code === 200) {
      stats.value = response.data.data
    }
  } catch (error) {
    console.error('获取统计信息失败:', error)
  }
}

const handleStartAll = async () => {
  loading.value = true
  try {
    const response = await startAllDevices()
    if (response.data.code === 200) {
      ElMessage.success('所有设备启动成功')
      await loadStats()
    } else {
      ElMessage.error(response.data.message || '启动失败')
    }
  } catch (error) {
    ElMessage.error('启动设备失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

const handleStopAll = async () => {
  loading.value = true
  try {
    const response = await stopAllDevices()
    if (response.data.code === 200) {
      ElMessage.success('所有设备已停止')
      await loadStats()
    } else {
      ElMessage.error(response.data.message || '停止失败')
    }
  } catch (error) {
    ElMessage.error('停止设备失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadStats()
  // 每3秒刷新一次数据
  timer = setInterval(loadStats, 3000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<style scoped>
.dashboard {
  height: 100%;
}

.stat-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  font-size: 48px;
}

.stat-icon.total {
  color: #409eff;
}

.stat-icon.running {
  color: #67c23a;
}

.stat-icon.stopped {
  color: #909399;
}

.stat-icon.error {
  color: #f56c6c;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.card-header {
  font-weight: 600;
}

.stat-detail {
  padding: 10px 0;
}

.stat-detail-item {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
}

.stat-detail-item:last-child {
  border-bottom: none;
}

.stat-detail-item .label {
  color: #606266;
}

.stat-detail-item .value {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.stat-detail-item .value.success {
  color: #67c23a;
}

.stat-detail-item .value.danger {
  color: #f56c6c;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.quick-actions .el-button {
  width: 100%;
}
</style>
