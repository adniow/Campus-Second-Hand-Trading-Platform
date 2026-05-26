<template>
  <div class="admin-users">
    <div class="admin-header">
      <h1>用户管理</h1>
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
        <div class="toolbar">
          <el-input v-model="keyword" placeholder="搜索用户..." clearable style="width:300px" @keyup.enter="handleSearch" />
          <el-select v-model="statusFilter" placeholder="状态" clearable @change="handleSearch" style="width:120px">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </div>
        <el-table :data="users" v-loading="loading" stripe style="width:100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="studentId" label="学号" width="140" />
          <el-table-column prop="nickname" label="昵称" width="140" />
          <el-table-column prop="email" label="邮箱" width="200" />
          <el-table-column prop="phone" label="手机号" width="130" />
          <el-table-column label="实名状态" width="100">
            <template #default="{ row }">{{ authText(row.authStatus) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-button v-if="row.status === 1" type="danger" size="small" @click="handleBan(row)">封禁</el-button>
              <el-button v-if="row.status === 0" type="success" size="small" @click="handleUnban(row.id)">解封</el-button>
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
import { getAllUsers, banUser, unbanUser } from '@/api/admin'

const router = useRouter()
const activeMenu = ref('users')
const users = ref([])
const loading = ref(false)
const keyword = ref('')
const statusFilter = ref(undefined)
const page = ref(1)
const size = ref(20)
const total = ref(0)

const fetchUsers = async () => {
  loading.value = true
  try {
    const params = { keyword: keyword.value || undefined, status: statusFilter.value, page: page.value - 1, size: size.value }
    const res = await getAllUsers(params)
    if (res.code === 200) { users.value = res.data.content || []; total.value = res.data.totalElements || 0 }
  } finally { loading.value = false }
}

const handleSearch = () => { page.value = 1; fetchUsers() }
const handlePageChange = (p) => { page.value = p; fetchUsers() }
const handleMenuSelect = (i) => router.push(`/admin${i === 'dashboard' ? '' : `/${i}`}`)

const authText = (s) => {
  const map = { '-1': '未认证', '0': '待审核', '1': '已认证', '2': '认证失败' }
  return map[String(s)] || '未知'
}

const handleBan = async (row) => {
  try {
    const { value } = await ElMessageBox.prompt('请输入封禁原因', '封禁用户', { confirmButtonText: '确认封禁' })
    await banUser(row.id, null, value)
    ElMessage.success('已封禁')
    fetchUsers()
  } catch {}
}

const handleUnban = async (id) => {
  try { await ElMessageBox.confirm('确认解封该用户？'); await unbanUser(id); ElMessage.success('已解封'); fetchUsers() } catch {}
}

onMounted(fetchUsers)
</script>

<style scoped>
.admin-users { min-height: 100vh; background: #f0f2f5; }
.admin-header { background: #fff; padding: 16px 30px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 1px 4px rgba(0,0,0,0.1); }
.admin-header h1 { margin: 0; font-size: 20px; }
.admin-layout { display: flex; gap: 20px; padding: 20px; }
.admin-sidebar { width: 200px; border-radius: 8px; }
.admin-content { flex: 1; background: #fff; border-radius: 8px; padding: 20px; }
.toolbar { display: flex; gap: 12px; margin-bottom: 20px; }
.pagination { display: flex; justify-content: center; padding: 20px 0; }
</style>
