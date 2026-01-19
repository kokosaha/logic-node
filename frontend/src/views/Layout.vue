<template>
  <el-container class="layout-container">
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <el-icon><Connection /></el-icon>
        <span>MQTT模拟器</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        class="menu"
      >
        <el-menu-item index="/dashboard">
          <el-icon><Monitor /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        
        <el-divider class="menu-divider" />
        <div class="menu-title">设备模拟器</div>
        
        <el-menu-item index="/config">
          <el-icon><Setting /></el-icon>
          <span>配置管理</span>
        </el-menu-item>
        <el-menu-item index="/monitor">
          <el-icon><List /></el-icon>
          <span>设备监控</span>
        </el-menu-item>
        
        <el-divider class="menu-divider" />
        <div class="menu-title">平台模拟器</div>
        
        <el-menu-item index="/platform/subscribers">
          <el-icon><Connection /></el-icon>
          <span>订阅客户端</span>
        </el-menu-item>
        <el-menu-item index="/platform/messages">
          <el-icon><ChatLineSquare /></el-icon>
          <span>消息监控</span>
        </el-menu-item>
        <el-menu-item index="/platform/validation">
          <el-icon><CircleCheck /></el-icon>
          <span>验证规则</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <div class="header-title">{{ currentTitle }}</div>
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentGroup">{{ currentGroupName }}</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-actions">
          <el-tag :type="wsConnected ? 'success' : 'info'" size="small">
            <el-icon><Connection /></el-icon>
            {{ wsConnected ? 'WebSocket已连接' : 'WebSocket未连接' }}
          </el-tag>
          <el-tag :type="isServerConnected ? 'success' : 'danger'" size="small">
            {{ isServerConnected ? '后端已连接' : '后端未连接' }}
          </el-tag>
        </div>
      </el-header>
      
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { Connection, Monitor, Setting, List, ChatLineSquare, CircleCheck } from '@element-plus/icons-vue'
import { checkHealth } from '@/services/api'
import websocketService from '@/services/websocket'

const route = useRoute()
const isServerConnected = ref(false)
const wsConnected = ref(false)

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta?.title || '')
const currentGroup = computed(() => route.meta?.group)
const currentGroupName = computed(() => {
  if (currentGroup.value === 'platform') return '平台模拟器'
  return '设备模拟器'
})

const checkServerHealth = async () => {
  try {
    await checkHealth()
    isServerConnected.value = true
  } catch (error) {
    isServerConnected.value = false
  }
}

const updateWsStatus = () => {
  wsConnected.value = websocketService.isConnected()
}

onMounted(() => {
  checkServerHealth()
  // 定期检查服务器连接状态
  const healthCheckInterval = setInterval(checkServerHealth, 30000)
  
  // 连接WebSocket
  websocketService.connect()
  
  // 监听WebSocket连接状态
  websocketService.on('ws_connected', updateWsStatus)
  websocketService.on('ws_disconnected', updateWsStatus)
  
  // 定期更新WebSocket状态
  const wsCheckInterval = setInterval(updateWsStatus, 3000)
  
  onUnmounted(() => {
    clearInterval(healthCheckInterval)
    clearInterval(wsCheckInterval)
    websocketService.off('ws_connected', updateWsStatus)
    websocketService.off('ws_disconnected', updateWsStatus)
  })
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.sidebar {
  background: #304156;
  box-shadow: 2px 0 6px rgba(0, 21, 41, .35);
  overflow-y: auto;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  gap: 10px;
}

.logo .el-icon {
  font-size: 24px;
}

.menu {
  border: none;
  background: #304156;
}

.menu .el-menu-item {
  color: #bfcbd9;
}

.menu .el-menu-item:hover,
.menu .el-menu-item.is-active {
  background-color: #263445;
  color: #409eff;
}

.menu-divider {
  margin: 10px 0;
  background-color: #263445;
}

.menu-title {
  padding: 7px 0 7px 20px;
  font-size: 12px;
  color: #8492a6;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 21, 41, .08);
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.header-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.breadcrumb {
  font-size: 12px;
}

.header-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.header-actions .el-tag {
  display: flex;
  align-items: center;
  gap: 5px;
}

.main-content {
  background: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}
</style>
