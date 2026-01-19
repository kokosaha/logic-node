<template>
  <div class="monitor-page">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>设备监控</span>
          <div class="header-actions">
            <el-button 
              :icon="autoRefresh ? VideoPause : VideoPlay" 
              @click="toggleAutoRefresh"
              :type="autoRefresh ? 'warning' : 'success'"
            >
              {{ autoRefresh ? '停止自动刷新' : '开启自动刷新' }}
            </el-button>
            <el-button :icon="Refresh" @click="loadDevices" :loading="loading">
              手动刷新
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 过滤器 -->
      <div class="filter-bar">
        <el-input 
          v-model="filterText" 
          placeholder="搜索设备ID" 
          clearable
          style="width: 300px;"
          :prefix-icon="Search"
        />
        <el-select v-model="statusFilter" placeholder="筛选状态" clearable style="width: 150px; margin-left: 10px;">
          <el-option label="全部" value="" />
          <el-option label="运行中" value="RUNNING" />
          <el-option label="已停止" value="STOPPED" />
          <el-option label="错误" value="ERROR" />
          <el-option label="空闲" value="IDLE" />
        </el-select>
      </div>
      
      <!-- 设备列表表格 -->
      <el-table 
        :data="filteredDevices" 
        stripe
        style="width: 100%; margin-top: 20px;"
        v-loading="loading"
      >
        <el-table-column prop="deviceId" label="设备ID" width="180" />
        
        <el-table-column prop="protocol" label="协议" width="100" />
        
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="sendCount" label="发送次数" width="120" sortable />
        
        <el-table-column prop="errorCount" label="错误次数" width="120" sortable />
        
        <el-table-column label="成功率" width="100">
          <template #default="scope">
            <span :class="{'success-rate': true, 'low': getSuccessRate(scope.row) < 90}">
              {{ getSuccessRate(scope.row) }}%
            </span>
          </template>
        </el-table-column>
        
        <el-table-column prop="lastSendTime" label="最后发送时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.lastSendTime) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="scope">
            <el-button 
              v-if="scope.row.status !== 'RUNNING'" 
              type="success" 
              size="small"
              :icon="VideoPlay"
              @click="handleStart(scope.row.deviceId)"
            >
              启动
            </el-button>
            <el-button 
              v-else
              type="warning" 
              size="small"
              :icon="VideoPause"
              @click="handleStop(scope.row.deviceId)"
            >
              停止
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="filteredDevices.length"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { VideoPlay, VideoPause, Refresh, Search } from '@element-plus/icons-vue'
import { getAllDevices, startDevice, stopDevice } from '@/services/api'

const devices = ref([])
const loading = ref(false)
const autoRefresh = ref(true)
const filterText = ref('')
const statusFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(20)

let timer = null

const filteredDevices = computed(() => {
  let result = devices.value
  
  // 按设备ID过滤
  if (filterText.value) {
    result = result.filter(device => 
      device.deviceId.toLowerCase().includes(filterText.value.toLowerCase())
    )
  }
  
  // 按状态过滤
  if (statusFilter.value) {
    result = result.filter(device => device.status === statusFilter.value)
  }
  
  return result
})

const getStatusType = (status) => {
  const typeMap = {
    'RUNNING': 'success',
    'STOPPED': 'info',
    'ERROR': 'danger',
    'IDLE': 'warning'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    'RUNNING': '运行中',
    'STOPPED': '已停止',
    'ERROR': '错误',
    'IDLE': '空闲'
  }
  return textMap[status] || status
}

const getSuccessRate = (device) => {
  const total = device.sendCount + device.errorCount
  if (total === 0) return '100.00'
  return ((device.sendCount / total) * 100).toFixed(2)
}

const formatTime = (timestamp) => {
  if (!timestamp || timestamp === 0) return '-'
  const date = new Date(timestamp)
  return date.toLocaleString('zh-CN')
}

const loadDevices = async () => {
  loading.value = true
  try {
    const response = await getAllDevices()
    if (response.data.code === 200) {
      devices.value = response.data.data || []
    }
  } catch (error) {
    console.error('获取设备列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleStart = async (deviceId) => {
  try {
    const response = await startDevice(deviceId)
    if (response.data.code === 200) {
      ElMessage.success(`设备 ${deviceId} 启动成功`)
      await loadDevices()
    } else {
      ElMessage.error(response.data.message || '启动失败')
    }
  } catch (error) {
    ElMessage.error('启动设备失败: ' + error.message)
  }
}

const handleStop = async (deviceId) => {
  try {
    const response = await stopDevice(deviceId)
    if (response.data.code === 200) {
      ElMessage.success(`设备 ${deviceId} 已停止`)
      await loadDevices()
    } else {
      ElMessage.error(response.data.message || '停止失败')
    }
  } catch (error) {
    ElMessage.error('停止设备失败: ' + error.message)
  }
}

const toggleAutoRefresh = () => {
  autoRefresh.value = !autoRefresh.value
  if (autoRefresh.value) {
    startAutoRefresh()
    ElMessage.success('已开启自动刷新')
  } else {
    stopAutoRefresh()
    ElMessage.info('已停止自动刷新')
  }
}

const startAutoRefresh = () => {
  if (timer) clearInterval(timer)
  timer = setInterval(loadDevices, 3000)
}

const stopAutoRefresh = () => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

onMounted(() => {
  loadDevices()
  if (autoRefresh.value) {
    startAutoRefresh()
  }
})

onUnmounted(() => {
  stopAutoRefresh()
})
</script>

<style scoped>
.monitor-page {
  height: 100%;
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

.filter-bar {
  display: flex;
  align-items: center;
}

.success-rate {
  color: #67c23a;
  font-weight: 500;
}

.success-rate.low {
  color: #f56c6c;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
