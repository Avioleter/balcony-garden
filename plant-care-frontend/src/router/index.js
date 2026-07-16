import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Landing',
    component: () => import('../views/Landing.vue'),
    meta: { title: '欢迎', layout: 'blank' },
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/Dashboard.vue'),
    meta: { title: '首页概览', icon: 'HomeFilled', layout: 'app' },
  },
  {
    path: '/plants',
    name: 'Plants',
    component: () => import('../views/Plants.vue'),
    meta: { title: '我的植物', icon: 'Sunny', layout: 'app' },
  },
  {
    path: '/plants/:id',
    name: 'PlantDetail',
    component: () => import('../views/PlantDetail.vue'),
    meta: { title: '植物详情', hidden: true, layout: 'app' },
  },
  {
    path: '/varieties',
    name: 'Varieties',
    component: () => import('../views/Varieties.vue'),
    meta: { title: '品种管理', icon: 'Collection', layout: 'app' },
  },
  {
    path: '/care-logs',
    name: 'CareLogs',
    component: () => import('../views/CareLogs.vue'),
    meta: { title: '养护记录', icon: 'Edit', layout: 'app' },
  },
  {
    path: '/reminders',
    name: 'Reminders',
    component: () => import('../views/Reminders.vue'),
    meta: { title: '养护提醒', icon: 'Bell', layout: 'app' },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router
