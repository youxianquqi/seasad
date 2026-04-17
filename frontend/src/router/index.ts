import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Auth/Login.vue'),
  },
  {
    path: '/register',
    name: 'RegisterChoice',
    component: () => import('@/views/Auth/RegisterChoice.vue'),
  },
  {
    path: '/register/student',
    name: 'RegisterStudent',
    component: () => import('@/views/Auth/RegisterStudent.vue'),
  },
  {
    path: '/register/enterprise',
    name: 'RegisterEnterprise',
    component: () => import('@/views/Auth/RegisterEnterprise.vue'),
  },
  {
    path: '/register/social',
    name: 'RegisterSocial',
    component: () => import('@/views/Auth/RegisterEnterprise.vue'),
  },
  {
    path: '/clubs',
    name: 'Clubs',
    component: () => import('@/views/Clubs/Index.vue'),
  },
  {
    path: '/clubs/:id',
    name: 'ClubDetail',
    component: () => import('@/views/Clubs/Detail.vue'),
  },
  {
    path: '/activities',
    name: 'Activities',
    component: () => import('@/views/Activities/Index.vue'),
  },
  {
    path: '/activities/:id',
    name: 'ActivityDetail',
    component: () => import('@/views/Activities/Detail.vue'),
  },
  {
    path: '/recruitments',
    name: 'Recruitments',
    component: () => import('@/views/Recruitments/Index.vue'),
  },
  {
    path: '/recruitments/publish',
    name: 'RecruitmentPublish',
    component: () => import('@/views/Recruitments/Publish.vue'),
    meta: { requiresAuth: true, requiresRole: 'organization' },
  },
  {
    path: '/recruitments/manage',
    name: 'RecruitmentManage',
    component: () => import('@/views/Recruitments/Manage.vue'),
    meta: { requiresAuth: true, requiresRole: 'organization' },
  },
  {
    path: '/recruitments/:id',
    name: 'RecruitmentDetail',
    component: () => import('@/views/Recruitments/Detail.vue'),
  },
  {
    path: '/knowledge',
    name: 'Knowledge',
    component: () => import('@/views/Knowledge/Index.vue'),
  },
  {
    path: '/knowledge/mine',
    name: 'KnowledgeMine',
    component: () => import('@/views/Knowledge/MyArticles.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/knowledge/:id',
    name: 'KnowledgeDetail',
    component: () => import('@/views/Knowledge/Detail.vue'),
  },
  {
    path: '/rankings',
    name: 'Rankings',
    component: () => import('@/views/Rankings/Index.vue'),
  },
  {
    path: '/messages',
    name: 'Messages',
    component: () => import('@/views/Messages/Index.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/layouts/DashboardLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        component: () => import('@/views/Dashboard/Profile.vue'),
      },
      {
        path: 'clubs',
        component: () => import('@/views/Dashboard/MyClubs.vue'),
      },
    ],
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: 'audit',
        component: () => import('@/views/Admin/CertificationAudit.vue'),
      },
      {
        path: 'reports',
        component: () => import('@/views/Admin/Reports.vue'),
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 路由守卫
router.beforeEach(async (to, _from, next) => {
  const userStore = useUserStore()
  if (userStore.isLoggedIn && !userStore.userInfo) {
    try {
      await userStore.fetchProfile()
    } catch (_error) {
      await userStore.logout()
    }
  }

  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next('/login')
  } else if (to.meta.requiresRole && userStore.userInfo?.role !== to.meta.requiresRole) {
    next('/')
  } else if (to.meta.requiresAdmin && userStore.userInfo?.role !== 'admin') {
    next('/')
  } else {
    next()
  }
})

export default router
