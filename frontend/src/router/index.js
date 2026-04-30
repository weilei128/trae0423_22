import Vue from 'vue'
import VueRouter from 'vue-router'
import Layout from '@/layout/index.vue'

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'el-icon-s-home' }
      },
      {
        path: 'team',
        name: 'Team',
        component: () => import('@/views/personnel/team.vue'),
        meta: { title: '班组管理', icon: 'el-icon-s-flag' }
      },
      {
        path: 'worker',
        name: 'Worker',
        component: () => import('@/views/personnel/worker.vue'),
        meta: { title: '工人管理', icon: 'el-icon-user' }
      },
      {
        path: 'inspection-point',
        name: 'InspectionPoint',
        component: () => import('@/views/inspection/point.vue'),
        meta: { title: '巡检点配置', icon: 'el-icon-location' }
      },
      {
        path: 'check-item',
        name: 'CheckItem',
        component: () => import('@/views/inspection/check-item.vue'),
        meta: { title: '检查项管理', icon: 'el-icon-s-check' }
      },
      {
        path: 'inspection-task',
        name: 'InspectionTask',
        component: () => import('@/views/inspection/task.vue'),
        meta: { title: '巡检任务', icon: 'el-icon-s-claim' }
      },
      {
        path: 'hazard',
        name: 'Hazard',
        component: () => import('@/views/hazard/index.vue'),
        meta: { title: '隐患管理', icon: 'el-icon-warning' }
      },
      {
        path: 'rectification',
        name: 'Rectification',
        component: () => import('@/views/hazard/rectification.vue'),
        meta: { title: '整改跟踪', icon: 'el-icon-edit' }
      },
      {
        path: 'special-equipment',
        name: 'SpecialEquipment',
        component: () => import('@/views/equipment/index.vue'),
        meta: { title: '特种设备管理', icon: 'el-icon-truck' }
      },
      {
        path: 'training',
        name: 'Training',
        component: () => import('@/views/training/index.vue'),
        meta: { title: '培训管理', icon: 'el-icon-collection' }
      },
      {
        path: 'training-worker',
        name: 'TrainingWorker',
        component: () => import('@/views/training/worker.vue'),
        meta: { title: '培训人员', icon: 'el-icon-s-custom' }
      },
      {
        path: 'report',
        name: 'Report',
        component: () => import('@/views/report/index.vue'),
        meta: { title: '安全报表', icon: 'el-icon-s-data' }
      }
    ]
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    if (token) {
      next('/dashboard')
    } else {
      next()
    }
  } else {
    if (token) {
      next()
    } else {
      next('/login')
    }
  }
})

export default router
