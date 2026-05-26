<template>
  <div class="my-products-page">
    <div class="header">
      <div class="container">
        <div class="header-content">
          <div class="logo" @click="$router.push('/')"><h1>校园二手交易平台</h1></div>
          <div class="user-actions">
            <el-button type="primary" @click="$router.push('/publish')">发布商品</el-button>
            <el-dropdown>
              <div class="user-info">
                <el-avatar :src="userStore.userInfo?.avatar" :size="32">{{ userStore.userInfo?.nickname?.charAt(0) }}</el-avatar>
                <span class="username">{{ userStore.userInfo?.nickname }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="$router.push('/profile')">个人中心</el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/orders')">我的订单</el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/favorites')">我的收藏</el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/chat')">消息中心</el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </div>
    </div>
    <div class="container">
      <h2 class="page-title">我的商品</h2>
      <el-tabs v-model="statusFilter" @tab-change="fetchProducts">
        <el-tab-pane label="全部" name="" />
        <el-tab-pane label="待审核" name="0" />
        <el-tab-pane label="在售" name="1" />
        <el-tab-pane label="已下架" name="2" />
        <el-tab-pane label="审核不通过" name="3" />
      </el-tabs>
      <div v-loading="loading" class="product-grid">
        <el-card v-for="product in products" :key="product.id" class="product-card" shadow="hover">
          <div class="product-body" @click="goToProduct(product.id)">
            <el-image :src="product.images?.[0]" style="width:120px;height:120px;border-radius:8px" fit="cover" />
            <div class="product-info">
              <h4>{{ product.name }}</h4>
              <p class="product-price">¥{{ product.price }}</p>
              <p class="product-meta">浏览量: {{ product.viewCount }} | 收藏: {{ product.favoriteCount }}</p>
              <el-tag :type="statusTag(product.status)" size="small">{{ statusText(product.status) }}</el-tag>
            </div>
          </div>
          <div class="product-actions">
            <el-button v-if="product.status === 1" size="small" @click.stop="handleTakeOff(product.id)">下架</el-button>
            <el-button v-if="product.status === 2" size="small" type="primary" @click.stop="handleRepublish(product.id)">重新上架</el-button>
            <el-button size="small" @click.stop="goToEdit(product.id)">编辑</el-button>
            <el-button size="small" type="danger" @click.stop="handleDelete(product.id)">删除</el-button>
          </div>
        </el-card>
        <el-empty v-if="!loading && products.length === 0" description="暂无商品" />
      </div>
      <div class="pagination" v-if="total > size">
        <el-pagination v-model:current-page="page" :page-size="size" :total="total" layout="prev,pager,next" @current-change="handlePageChange" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { getUserProducts, takeOffProduct, deleteProduct } from '@/api/product'

const router = useRouter()
const userStore = useUserStore()

const products = ref([])
const loading = ref(false)
const statusFilter = ref('')
const page = ref(1)
const size = ref(20)
const total = ref(0)

const fetchProducts = async () => {
  loading.value = true
  try {
    const res = await getUserProducts({ status: statusFilter.value || undefined, page: page.value - 1, size: size.value })
    if (res.code === 200) {
      products.value = res.data.content || []
      total.value = res.data.totalElements || 0
    }
  } finally {
    loading.value = false
  }
}

const handlePageChange = (p) => { page.value = p; fetchProducts() }
const goToProduct = (id) => router.push(`/product/${id}`)
const goToEdit = (id) => router.push(`/publish/${id}`)

const handleTakeOff = async (id) => {
  try { await ElMessageBox.confirm('确认下架该商品？'); await takeOffProduct(id); ElMessage.success('已下架'); fetchProducts() } catch {}
}

const handleRepublish = async (id) => {
  try { await ElMessageBox.confirm('确认重新上架？'); await takeOffProduct(id); ElMessage.success('已重新上架'); fetchProducts() } catch {}
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('删除后不可恢复，确认删除？', '警告', { confirmButtonText: '确认删除', type: 'warning' })
    await deleteProduct(id)
    ElMessage.success('已删除')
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
const handleLogout = () => userStore.logout()

onMounted(fetchProducts)
</script>

<style scoped>
.my-products-page { min-height: 100vh; background: #f5f5f5; }
.header { background: #fff; box-shadow: 0 2px 8px rgba(0,0,0,0.1); }
.header-content { display: flex; align-items: center; height: 60px; justify-content: space-between; }
.logo h1 { color: #409eff; font-size: 20px; margin: 0; cursor: pointer; }
.user-actions { display: flex; align-items: center; gap: 12px; }
.user-info { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.username { font-size: 14px; color: #606266; }
.page-title { font-size: 24px; margin: 20px 0; }
.product-card { margin-bottom: 16px; }
.product-body { display: flex; gap: 20px; cursor: pointer; }
.product-info { flex: 1; }
.product-info h4 { margin: 0 0 8px; font-size: 16px; }
.product-price { font-size: 18px; font-weight: 700; color: #f56c6c; margin: 0 0 8px; }
.product-meta { font-size: 14px; color: #909399; margin: 0 0 8px; }
.product-actions { display: flex; gap: 8px; justify-content: flex-end; margin-top: 12px; padding-top: 12px; border-top: 1px solid #f0f0f0; }
.pagination { display: flex; justify-content: center; padding: 30px 0; }
</style>
