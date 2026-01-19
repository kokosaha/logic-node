<template>
  <el-container class="layout-container">
    <el-aside width="200px" class="sidebar">
      <div class="logo">
        <el-icon><Connection /></el-icon>
        <span>IoT模拟器</span>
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
        <el-menu-item index="/config">
          <el-icon><Setting /></el-icon>
          <span>配置管理</span>
        </el-menu-item>
        <el-menu-item index="/monitor">
          <el-icon><List /></el-icon>
          <span>设备监控</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="header">
        <div class="header-title">{{ currentTitle }}</div>
        <div class="header-actions">
          <el-tag :type="isServerConnected ? 'success' : 'danger'">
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
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Connection, Monitor, Setting, List } from '@element-plus/icons-vue'
import { checkHealth } from '@/services/api'

const route = useRoute()
const isServerConnected = ref(false)

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta?.title || '')

const checkServerHealth = async () => {
  try {
    await checkHealth()
    isServerConnected.value = true
  } catch (error) {
    isServerConnected.value = false
  }
}

onMounted(() => {
  checkServerHealth()
  // 定期检查服务器连接状态
  setInterval(checkServerHealth, 30000)
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.sidebar {
  background: #304156;
  box-shadow: 2px 0 6px rgba(0, 21, 41, .35);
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

.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 21, 41, .08);
}

.header-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.main-content {
  background: #f0f2f5;
  padding: 20px;
}
</style>
