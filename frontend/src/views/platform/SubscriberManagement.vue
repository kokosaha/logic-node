<template>
  <div class="subscriber-management">
    <el-card shadow="never" class="toolbar-card">
      <el-row :gutter="20" align="middle">
        <el-col :span="12">
          <el-statistic title="订阅客户端总数" :value="subscriberStore.totalCount" />
        </el-col>
        <el-col :span="12">
          <el-statistic title="运行中" :value="subscriberStore.runningCount">
            <template #suffix>
              <el-icon color="#67C23A"><CircleCheck /></el-icon>
            </template>
          </el-statistic>
        </el-col>
      </el-row>
      <el-divider />
      <el-space wrap>
        <el-button type="primary" :icon="Plus" @click="handleCreate">新建订阅客户端</el-button>
        <el-button :icon="Refresh" @click="handleRefresh" :loading="subscriberStore.loading">刷新</el-button>
        <el-button :icon="Upload" @click="handleImport">导入配置</el-button>
        <el-button :icon="Download" @click="handleExport">导出配置</el-button>
      </el-space>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table
        :data="subscriberStore.subscribers"
        v-loading="subscriberStore.loading"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="subscriberId" label="客户端ID" width="180" />
        <el-table-column prop="name" label="名称" width="200" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="connected" label="连接状态" width="120">
          <template #default="{ row }">
            <el-icon :color="row.connected ? '#67C23A' : '#909399'" size="18">
              <component :is="row.connected ? 'CircleCheck' : 'CircleClose'" />
            </el-icon>
            {{ row.connected ? '已连接' : '未连接' }}
          </template>
        </el-table-column>
        <el-table-column label="订阅主题" width="150">
          <template #default="{ row }">
            <el-tag size="small">{{ row.subscribedTopics?.length || 0 }} 个主题</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="统计信息" min-width="200">
          <template #default="{ row }">
            <div class="stats-cell">
              <span>总消息: {{ row.statistics?.totalMessages?.value || 0 }}</span>
              <el-divider direction="vertical" />
              <span>通过: {{ row.statistics?.validMessages?.value || 0 }}</span>
              <el-divider direction="vertical" />
              <span>失败: {{ row.statistics?.invalidMessages?.value || 0 }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-space wrap>
              <el-button
                v-if="!row.connected"
                type="success"
                size="small"
                :icon="VideoPlay"
                @click="handleStart(row)"
              >启动</el-button>
              <el-button
                v-else
                type="warning"
                size="small"
                :icon="VideoPause"
                @click="handleStop(row)"
              >停止</el-button>
              <el-button size="small" :icon="View" @click="handleViewDetail(row)">详情</el-button>
              <el-button size="small" :icon="Edit" @click="handleEdit(row)">编辑</el-button>
              <el-button size="small" type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
            </el-space>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新建/编辑对话框 -->
    <subscriber-form-dialog
      v-model="formDialogVisible"
      :subscriber="currentSubscriber"
      :mode="formMode"
      @success="handleFormSuccess"
    />

    <!-- 详情抽屉 -->
    <subscriber-detail-drawer
      v-model="detailDrawerVisible"
      :subscriber-id="currentSubscriberId"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus, Refresh, Upload, Download, CircleCheck, CircleClose,
  VideoPlay, VideoPause, View, Edit, Delete
} from '@element-plus/icons-vue'
import { useSubscriberStore } from '@/stores/subscriber'
import SubscriberFormDialog from './components/SubscriberFormDialog.vue'
import SubscriberDetailDrawer from './components/SubscriberDetailDrawer.vue'

const subscriberStore = useSubscriberStore()

const formDialogVisible = ref(false)
const detailDrawerVisible = ref(false)
const currentSubscriber = ref(null)
const currentSubscriberId = ref(null)
const formMode = ref('create') // 'create' | 'edit'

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

// 刷新列表
const handleRefresh = async () => {
  await subscriberStore.fetchSubscribers()
  ElMessage.success('刷新成功')
}

// 新建订阅客户端
const handleCreate = () => {
  formMode.value = 'create'
  currentSubscriber.value = null
  formDialogVisible.value = true
}

// 编辑订阅客户端
const handleEdit = (row) => {
  formMode.value = 'edit'
  currentSubscriber.value = row
  formDialogVisible.value = true
}

// 启动订阅客户端
const handleStart = async (row) => {
  try {
    await subscriberStore.startSubscriber(row.subscriberId)
    ElMessage.success('启动成功')
    await handleRefresh()
  } catch (error) {
    ElMessage.error(error.message || '启动失败')
  }
}

// 停止订阅客户端
const handleStop = async (row) => {
  try {
    await subscriberStore.stopSubscriber(row.subscriberId)
    ElMessage.success('停止成功')
    await handleRefresh()
  } catch (error) {
    ElMessage.error(error.message || '停止失败')
  }
}

// 查看详情
const handleViewDetail = (row) => {
  currentSubscriberId.value = row.subscriberId
  detailDrawerVisible.value = true
}

// 删除订阅客户端
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除订阅客户端"${row.name}"吗？此操作不可恢复。`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await subscriberStore.deleteSubscriber(row.subscriberId)
      ElMessage.success('删除成功')
    } catch (error) {
      ElMessage.error(error.message || '删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 导入配置
const handleImport = () => {
  ElMessage.info('导入配置功能开发中')
}

// 导出配置
const handleExport = () => {
  ElMessage.info('导出配置功能开发中')
}

// 表单提交成功
const handleFormSuccess = async () => {
  await handleRefresh()
}

onMounted(() => {
  subscriberStore.fetchSubscribers()
})
</script>

<style scoped>
.subscriber-management {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.toolbar-card {
  margin-bottom: 0;
}

.table-card {
  flex: 1;
}

.stats-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #606266;
}
</style>
