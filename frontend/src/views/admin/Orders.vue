<template>
  <div class="admin-orders">
    <div class="admin-header">
      <h1>订单管理</h1>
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
          <el-select v-model="statusFilter" placeholder="订单状态" clearable @change="fetchOrders" style="width:140px">
            <el-option label="待付款" :value="0" />
            <el-option label="待确认" :value="1" />
            <el-option label="待发货" :value="2" />
            <el-option label="待收货" :value="3" />
            <el-option label="已完成" :value="4" />
            <el-option label="已取消" :value="-1" />
          </el-select>
        </div>
        <el-table :data="orders" v-loading="loading" stripe style="width:100%">
          <el-table-column prop="id" label="订单号" width="100" />
          <el-table-column prop="productName" label="商品" width="200" show-overflow-tooltip />
          <el-table-column prop="buyerNickname" label="买家" width="120" />
          <el-table-column prop="sellerNickname" label="卖家" width="120" />
          <el-table-column label="金额" width="100">
            <template #default="{ row }">¥{{ row.totalPrice }}</template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="180">
            <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button size="small" @click="$router.push(`/product/${row.productId}`)">查看商品</el-button>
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
import { getAllOrders } from '@/api/admin'

const router = useRouter()
const activeMenu = ref('orders')
const orders = ref([])
const loading = ref(false)
const statusFilter = ref(undefined)
const page = ref(1)
const size = ref(20)
const total = ref(0)

const fetchOrders = async () => {
  loading.value = true
  try {
    const res = await getAllOrders({ status: statusFilter.value, page: page.value - 1, size: size.value })
    if (res.code === 200) { orders.value = res.data.content || []; total.value = res.data.totalElements || 0 }
  } finally { loading.value = false }
}

const handlePageChange = (p) => { page.value = p; fetchOrders() }
const handleMenuSelect = (i) => router.push(`/admin${i === 'dashboard' ? '' : `/${i}`}`)
const statusTag = (s) => {
  const map = { '-1': 'danger', '0': 'warning', '1': 'info', '2': 'primary', '3': 'warning', '4': 'success' }
  return map[String(s)] || 'info'
}
const statusText = (s) => {
  const map = { '-1': '已取消', '0': '待付款', '1': '待确认', '2': '待发货', '3': '待收货', '4': '已完成' }
  return map[String(s)] || '未知'
}
const formatTime = (t) => t ? new Date(t).toLocaleString('zh-CN') : ''

onMounted(fetchOrders)
</script>

<style scoped>
.admin-orders { min-height: 100vh; background: #f0f2f5; }
.admin-header { background: #fff; padding: 16px 30px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 1px 4px rgba(0,0,0,0.1); }
.admin-header h1 { margin: 0; font-size: 20px; }
.admin-layout { display: flex; gap: 20px; padding: 20px; }
.admin-sidebar { width: 200px; border-radius: 8px; }
.admin-content { flex: 1; background: #fff; border-radius: 8px; padding: 20px; }
.toolbar { display: flex; gap: 12px; margin-bottom: 20px; }
.pagination { display: flex; justify-content: center; padding: 20px 0; }
</style>
