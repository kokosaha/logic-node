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
        meta: { title: '仪表盘' }
      },
      {
        path: 'config',
        name: 'Config',
        component: () => import('@/views/ConfigPage.vue'),
        meta: { title: '配置管理' }
      },
      {
        path: 'monitor',
        name: 'Monitor',
        component: () => import('@/views/MonitorPage.vue'),
        meta: { title: '设备监控' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
