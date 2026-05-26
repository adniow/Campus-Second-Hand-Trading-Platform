<template>
  <div class="admin-reports">
    <div class="admin-header">
      <h1>举报管理</h1>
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
        <el-tabs v-model="reportTab" @tab-change="fetchReports">
          <el-tab-pane label="全部举报" name="all" />
          <el-tab-pane label="待处理" name="pending" />
        </el-tabs>
        <el-table :data="reports" v-loading="loading" stripe style="width:100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="reason" label="举报原因" width="200" show-overflow-tooltip />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 0 ? 'danger' : 'success'">{{ row.status === 0 ? '待处理' : '已处理' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="180">
            <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button v-if="row.status === 0" type="primary" size="small" @click="handleResolve(row.id, 1)">确认违规</el-button>
              <el-button v-if="row.status === 0" type="default" size="small" @click="handleResolve(row.id, 2)">驳回</el-button>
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
import { getPendingReports, getAllReports, handleReport } from '@/api/admin'

const router = useRouter()
const activeMenu = ref('reports')
const reportTab = ref('all')
const reports = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)

const fetchReports = async () => {
  loading.value = true
  try {
    let res
    if (reportTab.value === 'pending') {
      res = await getPendingReports({ page: page.value - 1, size: size.value })
    } else {
      res = await getAllReports({ page: page.value - 1, size: size.value })
    }
    if (res.code === 200) { reports.value = res.data.content || []; total.value = res.data.totalElements || 0 }
  } finally { loading.value = false }
}

const handlePageChange = (p) => { page.value = p; fetchReports() }
const handleMenuSelect = (i) => router.push(`/admin${i === 'dashboard' ? '' : `/${i}`}`)

const handleResolve = async (id, result) => {
  const actionText = result === 1 ? '确认违规' : '驳回'
  try {
    const { value } = await ElMessageBox.prompt(`请输入处理结果`, actionText, { confirmButtonText: '确认' })
    await handleReport(id, result, value)
    ElMessage.success('处理完成')
    fetchReports()
  } catch {}
}

const formatTime = (t) => t ? new Date(t).toLocaleString('zh-CN') : ''

onMounted(fetchReports)
</script>

<style scoped>
.admin-reports { min-height: 100vh; background: #f0f2f5; }
.admin-header { background: #fff; padding: 16px 30px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 1px 4px rgba(0,0,0,0.1); }
.admin-header h1 { margin: 0; font-size: 20px; }
.admin-layout { display: flex; gap: 20px; padding: 20px; }
.admin-sidebar { width: 200px; border-radius: 8px; }
.admin-content { flex: 1; background: #fff; border-radius: 8px; padding: 20px; }
.pagination { display: flex; justify-content: center; padding: 20px 0; }
</style>
