import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: () => import('@/views/Home.vue')
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue')
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/Register.vue')
    },
    {
      path: '/products',
      name: 'ProductList',
      component: () => import('@/views/ProductList.vue')
    },
    {
      path: '/product/:id',
      name: 'ProductDetail',
      component: () => import('@/views/ProductDetail.vue')
    },
    {
      path: '/publish',
      name: 'PublishProduct',
      component: () => import('@/views/PublishProduct.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/profile',
      name: 'UserProfile',
      component: () => import('@/views/UserProfile.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/orders',
      name: 'OrderList',
      component: () => import('@/views/OrderList.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/chat',
      name: 'ChatList',
      component: () => import('@/views/ChatList.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/chat/:sessionId',
      name: 'ChatDetail',
      component: () => import('@/views/ChatDetail.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/favorites',
      name: 'Favorites',
      component: () => import('@/views/Favorites.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/my-products',
      name: 'MyProducts',
      component: () => import('@/views/MyProducts.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/admin',
      name: 'AdminDashboard',
      component: () => import('@/views/admin/Dashboard.vue'),
      meta: { requiresAdmin: true }
    },
    {
      path: '/admin/users',
      name: 'AdminUsers',
      component: () => import('@/views/admin/Users.vue'),
      meta: { requiresAdmin: true }
    },
    {
      path: '/admin/products',
      name: 'AdminProducts',
      component: () => import('@/views/admin/Products.vue'),
      meta: { requiresAdmin: true }
    },
    {
      path: '/admin/orders',
      name: 'AdminOrders',
      component: () => import('@/views/admin/Orders.vue'),
      meta: { requiresAdmin: true }
    },
    {
      path: '/admin/reports',
      name: 'AdminReports',
      component: () => import('@/views/admin/Reports.vue'),
      meta: { requiresAdmin: true }
    },
    {
      path: '/admin/verification',
      name: 'AdminVerification',
      component: () => import('@/views/admin/Verification.vue'),
      meta: { requiresAdmin: true }
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  if (to.meta.requiresAuth && !userStore.token) {
    ElMessage.warning('请先登录')
    next('/login')
    return
  }

  if (to.meta.requiresAdmin && userStore.userInfo?.role !== 1) {
    ElMessage.error('无权访问管理员页面')
    next('/')
    return
  }

  next()
})

export default router