<template>
  <div class="favorites-page">
    <div class="header">
      <div class="container">
        <div class="header-content">
          <div class="logo" @click="$router.push('/')"><h1>校园二手交易平台</h1></div>
          <div class="user-actions">
            <el-dropdown>
              <div class="user-info">
                <el-avatar :src="userStore.userInfo?.avatar" :size="32">{{ userStore.userInfo?.nickname?.charAt(0) }}</el-avatar>
                <span class="username">{{ userStore.userInfo?.nickname }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="$router.push('/profile')">个人中心</el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/publish')">发布商品</el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/orders')">我的订单</el-dropdown-item>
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
      <h2 class="page-title">我的收藏</h2>
      <div v-loading="loading" class="product-grid">
        <ProductCard v-for="product in products" :key="product.id" :product="product" @click="goToProduct(product.id)" />
      </div>
      <el-empty v-if="!loading && products.length === 0" description="暂无收藏" />
      <div class="pagination" v-if="total > size">
        <el-pagination v-model:current-page="page" :page-size="size" :total="total" layout="prev,pager,next" @current-change="handlePageChange" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getUserFavorites } from '@/api/product'
import ProductCard from '@/components/ProductCard.vue'

const router = useRouter()
const userStore = useUserStore()

const products = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)

const fetchFavorites = async () => {
  loading.value = true
  try {
    const res = await getUserFavorites({ page: page.value - 1, size: size.value })
    if (res.code === 200) {
      products.value = res.data.content || []
      total.value = res.data.totalElements || 0
    }
  } finally {
    loading.value = false
  }
}

const handlePageChange = (p) => { page.value = p; fetchFavorites(); window.scrollTo(0, 0) }
const goToProduct = (id) => router.push(`/product/${id}`)
const handleLogout = () => userStore.logout()

onMounted(fetchFavorites)
</script>

<style scoped>
.favorites-page { min-height: 100vh; background: #f5f5f5; }
.header { background: #fff; box-shadow: 0 2px 8px rgba(0,0,0,0.1); }
.header-content { display: flex; align-items: center; height: 60px; justify-content: space-between; }
.logo h1 { color: #409eff; font-size: 20px; margin: 0; cursor: pointer; }
.user-actions { display: flex; align-items: center; gap: 12px; }
.user-info { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.username { font-size: 14px; color: #606266; }
.page-title { font-size: 24px; margin: 20px 0; }
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  min-height: 200px;
}
.pagination { display: flex; justify-content: center; padding: 30px 0; }
</style>
