<template>
  <div class="admin-verification">
    <div class="admin-header">
      <h1>实名认证审核</h1>
      <el-button @click="$router.push('/admin')">返回控制台</el-button>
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
        <el-table :data="users" v-loading="loading" stripe style="width:100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="studentId" label="学号" width="140" />
          <el-table-column prop="nickname" label="昵称" width="140" />
          <el-table-column prop="email" label="邮箱" width="200" />
          <el-table-column label="认证状态" width="120">
            <template #default="{ row }">
              <el-tag :type="authTag(row.authStatus)">{{ authText(row.authStatus) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button v-if="row.authStatus === 0" type="success" size="small" @click="handleVerify(row.id, 1)">通过</el-button>
              <el-button v-if="row.authStatus === 0" type="danger" size="small" @click="handleVerify(row.id, 2)">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination" v-if="total > size">
          <el-pagination v-model:current-page="page" :page-size="size" :total="total" layout="prev,pager,next" @current-change="handlePageChange" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingVerificationUsers, verifyUser } from '@/api/admin'

const router = useRouter()
const activeMenu = ref('verification')
const users = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)

const fetchUsers = async () => {
  loading.value = true
  try {
    const res = await getPendingVerificationUsers({ page: page.value - 1, size: size.value })
    if (res.code === 200) { users.value = res.data.content || []; total.value = res.data.totalElements || 0 }
  } finally { loading.value = false }
}

const handlePageChange = (p) => { page.value = p; fetchUsers() }
const handleMenuSelect = (i) => router.push(`/admin${i === 'dashboard' ? '' : `/${i}`}`)

const handleVerify = async (id, result) => {
  const actionText = result === 1 ? '通过' : '驳回'
  try {
    const { value } = result === 2 ? await ElMessageBox.prompt('请输入驳回原因', '驳回认证', { confirmButtonText: '确认' }) : { value: '' }
    await verifyUser(id, result, value || '')
    ElMessage.success(`认证${actionText}`)
    fetchUsers()
  } catch {}
}

const authTag = (s) => {
  const map = { '-1': 'info', '0': 'warning', '1': 'success', '2': 'danger' }
  return map[String(s)] || 'info'
}
const authText = (s) => {
  const map = { '-1': '未认证', '0': '待审核', '1': '已认证', '2': '认证失败' }
  return map[String(s)] || '未知'
}

onMounted(fetchUsers)
</script>

<style scoped>
.admin-verification { min-height: 100vh; background: #f0f2f5; }
.admin-header { background: #fff; padding: 16px 30px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 1px 4px rgba(0,0,0,0.1); }
.admin-header h1 { margin: 0; font-size: 20px; }
.admin-layout { display: flex; gap: 20px; padding: 20px; }
.admin-sidebar { width: 200px; border-radius: 8px; }
.admin-content { flex: 1; background: #fff; border-radius: 8px; padding: 20px; }
.pagination { display: flex; justify-content: center; padding: 20px 0; }
</style>
