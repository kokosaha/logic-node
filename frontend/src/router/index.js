import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '仪表盘', icon: 'Monitor' }
      },
      {
        path: 'config',
        name: 'Config',
        component: () => import('@/views/ConfigPage.vue'),
        meta: { title: '配置管理', icon: 'Setting' }
      },
      {
        path: 'monitor',
        name: 'Monitor',
        component: () => import('@/views/MonitorPage.vue'),
        meta: { title: '设备监控', icon: 'List' }
      },
      // 平台模拟器路由
      {
        path: 'platform/subscribers',
        name: 'SubscriberManagement',
        component: () => import('@/views/platform/SubscriberManagement.vue'),
        meta: { title: '订阅客户端管理', icon: 'Connection', group: 'platform' }
      },
      {
        path: 'platform/messages',
        name: 'MessageMonitor',
        component: () => import('@/views/platform/MessageMonitor.vue'),
        meta: { title: '消息监控', icon: 'ChatLineSquare', group: 'platform' }
      },
      {
        path: 'platform/validation',
        name: 'ValidationRules',
        component: () => import('@/views/platform/ValidationRules.vue'),
        meta: { title: '验证规则', icon: 'CircleCheck', group: 'platform' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
