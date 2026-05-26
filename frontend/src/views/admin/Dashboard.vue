<template>
  <div class="admin-dashboard">
    <div class="admin-header">
      <h1>管理后台</h1>
      <el-button @click="handleLogout">退出登录</el-button>
    </div>
    <div class="admin-layout">
      <el-menu :default-active="activeMenu" @select="handleMenuSelect" class="admin-sidebar">
        <el-menu-item index="dashboard">控制台</el-menu-item>
        <el-menu-item index="users">用户管理</el-menu-item>
        <el-menu-item index="products">商品管理</el-menu-item>
        <el-menu-item index="orders">订单管理</el-menu-item>
        <el-menu-item index="reports">举报管理</el-menu-item>
        <el-menu-item index="verification">实名认证</el-menu-item>
      </el-menu>
      <div class="admin-content">
        <div class="stats-grid">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-value">{{ stats.userCount ?? '-' }}</div>
            <div class="stat-label">注册用户</div>
          </el-card>
          <el-card shadow="hover" class="stat-card">
            <div class="stat-value">{{ stats.productCount ?? '-' }}</div>
            <div class="stat-label">商品总数</div>
          </el-card>
          <el-card shadow="hover" class="stat-card">
            <div class="stat-value">{{ stats.orderCount ?? '-' }}</div>
            <div class="stat-label">订单总数</div>
          </el-card>
          <el-card shadow="hover" class="stat-card">
            <div class="stat-value">{{ stats.pendingVerification ?? '-' }}</div>
            <div class="stat-label">待认证</div>
          </el-card>
          <el-card shadow="hover" class="stat-card">
            <div class="stat-value">{{ stats.pendingAudit ?? '-' }}</div>
            <div class="stat-label">待审核商品</div>
          </el-card>
          <el-card shadow="hover" class="stat-card">
            <div class="stat-value">{{ stats.pendingReports ?? '-' }}</div>
            <div class="stat-label">待处理举报</div>
          </el-card>
        </div>
        <el-button style="margin-top:20px" @click="handleClearCache">清除缓存</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { getSystemStats, clearCache } from '@/api/admin'

const router = useRouter()
const userStore = useUserStore()
const activeMenu = ref('dashboard')
const stats = ref({})

const fetchStats = async () => {
  try {
    const res = await getSystemStats()
    if (res.code === 200) stats.value = res.data
  } catch {}
}

const handleMenuSelect = (index) => {
  const pathMap = { dashboard: '/admin', users: '/admin/users', products: '/admin/products', orders: '/admin/orders', reports: '/admin/reports', verification: '/admin/verification' }
  router.push(pathMap[index])
}

const handleClearCache = async () => {
  try {
    await clearCache()
    ElMessage.success('缓存已清除')
  } catch {}
}

const handleLogout = () => userStore.logout()

onMounted(fetchStats)
</script>

<style scoped>
.admin-dashboard { min-height: 100vh; background: #f0f2f5; }
.admin-header { background: #fff; padding: 16px 30px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 1px 4px rgba(0,0,0,0.1); }
.admin-header h1 { margin: 0; font-size: 20px; color: #303133; }
.admin-layout { display: flex; gap: 20px; padding: 20px; }
.admin-sidebar { width: 200px; border-radius: 8px; }
.admin-content { flex: 1; }
.stats-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; }
.stat-card { text-align: center; padding: 20px; }
.stat-value { font-size: 36px; font-weight: 700; color: #409eff; }
.stat-label { font-size: 14px; color: #909399; margin-top: 8px; }
</style>
