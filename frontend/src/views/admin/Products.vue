<template>
  <div class="admin-products">
    <div class="admin-header">
      <h1>商品管理</h1>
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
        <el-tabs v-model="productTab" @tab-change="fetchProducts">
          <el-tab-pane label="全部商品" name="all" />
          <el-tab-pane label="待审核" name="pending" />
        </el-tabs>
        <el-table :data="products" v-loading="loading" stripe style="width:100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="名称" width="200" show-overflow-tooltip />
          <el-table-column prop="price" label="价格" width="100">
            <template #default="{ row }">¥{{ row.price }}</template>
          </el-table-column>
          <el-table-column prop="viewCount" label="浏览量" width="80" />
          <el-table-column prop="favoriteCount" label="收藏" width="80" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button v-if="row.status === 0" type="success" size="small" @click="handleAudit(row.id, 1)">通过</el-button>
              <el-button v-if="row.status === 0" type="danger" size="small" @click="handleAudit(row.id, 3)">驳回</el-button>
              <el-button v-if="row.status === 1" type="warning" size="small" @click="handleAudit(row.id, 2)">下架</el-button>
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
import { getPendingProducts, auditProduct } from '@/api/admin'
import { searchProducts } from '@/api/product'

const router = useRouter()
const activeMenu = ref('products')
const productTab = ref('all')
const products = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)

const fetchProducts = async () => {
  loading.value = true
  try {
    let res
    if (productTab.value === 'pending') {
      res = await getPendingProducts({ page: page.value - 1, size: size.value })
    } else {
      res = await searchProducts({ page: page.value - 1, size: size.value })
    }
    if (res.code === 200) { products.value = res.data.content || []; total.value = res.data.totalElements || 0 }
  } finally { loading.value = false }
}

const handlePageChange = (p) => { page.value = p; fetchProducts() }
const handleMenuSelect = (i) => router.push(`/admin${i === 'dashboard' ? '' : `/${i}`}`)

const handleAudit = async (id, status) => {
  try {
    const actionText = status === 1 ? '通过' : status === 2 ? '下架' : '驳回'
    await ElMessageBox.confirm(`确认${actionText}该商品？`)
    await auditProduct(id, status, '')
    ElMessage.success(`${actionText}成功`)
    fetchProducts()
  } catch {}
}

const statusTag = (s) => {
  const map = { '0': 'warning', '1': 'success', '2': 'info', '3': 'danger' }
  return map[String(s)] || 'info'
}
const statusText = (s) => {
  const map = { '0': '待审核', '1': '在售', '2': '已下架', '3': '审核不通过' }
  return map[String(s)] || '未知'
}

onMounted(fetchProducts)
</script>

<style scoped>
.admin-products { min-height: 100vh; background: #f0f2f5; }
.admin-header { background: #fff; padding: 16px 30px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 1px 4px rgba(0,0,0,0.1); }
.admin-header h1 { margin: 0; font-size: 20px; }
.admin-layout { display: flex; gap: 20px; padding: 20px; }
.admin-sidebar { width: 200px; border-radius: 8px; }
.admin-content { flex: 1; background: #fff; border-radius: 8px; padding: 20px; }
.pagination { display: flex; justify-content: center; padding: 20px 0; }
</style>
