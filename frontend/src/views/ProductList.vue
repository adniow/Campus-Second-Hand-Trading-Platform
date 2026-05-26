<template>
  <div class="product-list-page">
    <!-- 顶部导航栏 -->
    <div class="navbar">
      <div class="container navbar-content">
        <el-button @click="router.back()" text class="back-btn">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>

        <div class="search-section">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索商品..."
            @keyup.enter="handleSearch"
            clearable
            class="search-input"
          >
            <template #append>
              <el-button @click="handleSearch">
                <el-icon><Search /></el-icon>
              </el-button>
            </template>
          </el-input>
        </div>

        <div class="user-actions">
          <template v-if="userStore.token">
            <el-dropdown>
              <div class="user-info">
                <el-avatar
                  :src="userStore.userInfo?.avatar"
                  :size="32"
                >
                  {{ userStore.userInfo?.nickname?.charAt(0) }}
                </el-avatar>
                <span class="username">{{ userStore.userInfo?.nickname }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="router.push('/profile')">个人中心</el-dropdown-item>
                  <el-dropdown-item @click="router.push('/publish')">发布商品</el-dropdown-item>
                  <el-dropdown-item @click="router.push('/orders')">我的订单</el-dropdown-item>
                  <el-dropdown-item @click="router.push('/favorites')">我的收藏</el-dropdown-item>
                  <el-dropdown-item @click="router.push('/chat')">消息中心</el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button @click="router.push('/login')">登录</el-button>
            <el-button type="primary" @click="router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="container main-content">
      <!-- 筛选和排序栏 -->
      <div class="filter-section">
        <div class="filter-row">
          <!-- 分类筛选 -->
          <div class="category-filter">
            <el-select
              v-model="selectedCategory"
              placeholder="全部分类"
              clearable
              @change="handleFilterChange"
              style="width: 140px"
            >
              <el-option
                v-for="category in categories"
                :key="category.id"
                :label="category.name"
                :value="category.id"
              />
            </el-select>
          </div>

          <!-- 排序选项 -->
          <div class="sort-options">
            <el-radio-group v-model="sortType" @change="handleFilterChange" size="small">
              <el-radio-button value="comprehensive">综合</el-radio-button>
              <el-radio-button value="latest">最新</el-radio-button>
              <el-radio-button value="price_asc">价格↑</el-radio-button>
              <el-radio-button value="price_desc">价格↓</el-radio-button>
              <el-radio-button value="popular">人气🔥</el-radio-button>
            </el-radio-group>
          </div>
        </div>
      </div>

      <!-- 商品列表 -->
      <div class="product-section">
        <!-- 加载状态 -->
        <div v-if="loading && products.length === 0" class="loading-container">
          <el-skeleton :rows="3" animated />
        </div>

        <!-- 商品网格 -->
        <div v-else class="product-grid">
          <ProductCard
            v-for="product in products"
            :key="product.id"
            :product="product"
            @click="goToProduct(product.id)"
            class="product-card"
          />
        </div>

        <!-- 加载更多状态 -->
        <div v-if="loadingMore" class="loading-more">
          <el-icon class="is-loading"><Loading /></el-icon>
          <span>加载更多商品...</span>
        </div>

        <!-- 空状态 -->
        <div v-if="!loading && products.length === 0" class="empty-state">
          <el-empty
            description="暂无商品"
            :image-size="200"
          >
            <template #description>
              <p class="empty-text">暂无相关商品</p>
              <p class="empty-subtext">试试其他关键词或分类</p>
            </template>
          </el-empty>
        </div>

        <!-- 加载更多按钮 -->
        <div
          v-if="!loading && hasMore && products.length > 0"
          class="load-more-container"
        >
          <el-button
            type="primary"
            plain
            @click="loadMore"
            :loading="loadingMore"
            class="load-more-btn"
          >
            {{ loadingMore ? '加载中...' : '加载更多' }}
          </el-button>
        </div>

        <!-- 已加载全部 -->
        <div v-if="!hasMore && products.length > 0" class="no-more">
          <span>已显示全部商品</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search, ArrowLeft } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { searchProducts, getCategories, getHotProducts, getLatestProducts } from '@/api/product'
import ProductCard from '@/components/ProductCard.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const searchKeyword = ref(route.query.keyword || '')
const selectedCategory = ref(route.query.categoryId ? Number(route.query.categoryId) : undefined)
const sortType = ref('comprehensive') // comprehensive, latest, price_asc, price_desc, popular
const categories = ref([])
const products = ref([])
const loading = ref(false)
const loadingMore = ref(false)
const page = ref(0)
const size = ref(20)
const total = ref(0)

// 计算属性
const hasMore = computed(() => {
  return products.value.length < total.value
})

// 获取商品列表
const fetchProducts = async (isLoadMore = false) => {
  if (isLoadMore) {
    loadingMore.value = true
  } else {
    loading.value = true
    page.value = 0 // 重置页码
    products.value = [] // 清空现有商品
  }

  try {
    let res

    // 根据排序类型选择不同的接口
    if (sortType.value === 'popular') {
      // 热门商品使用缓存接口，响应更快
      const params = {
        categoryId: selectedCategory.value,
        keyword: searchKeyword.value || undefined,
        page: page.value,
        size: size.value
      }
      res = await getHotProducts(params)
    } else if (sortType.value === 'latest') {
      // 最新商品
      const params = {
        categoryId: selectedCategory.value,
        keyword: searchKeyword.value || undefined,
        page: page.value,
        size: size.value
      }
      res = await getLatestProducts(params)
    } else {
      // 其他排序使用搜索接口
      const params = {
        keyword: searchKeyword.value || undefined,
        categoryId: selectedCategory.value,
        sort: sortType.value,
        page: page.value,
        size: size.value
      }
      res = await searchProducts(params)
    }

    if (res.code === 200) {
      const newProducts = res.data.content || res.data || []
      const totalElements = res.data.totalElements || 0

      if (isLoadMore) {
        products.value = [...products.value, ...newProducts]
      } else {
        products.value = newProducts
      }

      total.value = totalElements
      page.value += 1
    }
  } catch (error) {
    console.error('获取商品列表失败:', error)
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

// 获取分类列表
const fetchCategories = async () => {
  try {
    const res = await getCategories()
    if (res.code === 200) {
      categories.value = res.data || []
    }
  } catch (error) {
    console.error('获取分类列表失败:', error)
  }
}

// 处理搜索
const handleSearch = () => {
  fetchProducts()
}

// 处理筛选条件变化
const handleFilterChange = () => {
  // 如果切换到热门商品，显示提示
  if (sortType.value === 'popular') {
    // 这里可以添加一个轻量级的提示，告知用户这是缓存的热门数据
    console.log('正在加载热门商品缓存数据，响应更快...')
  }
  fetchProducts()
}

// 加载更多
const loadMore = () => {
  if (hasMore.value && !loadingMore.value) {
    fetchProducts(true)
  }
}

// 跳转到商品详情
const goToProduct = (id) => {
  router.push(`/product/${id}`)
}

// 处理退出登录
const handleLogout = () => {
  userStore.logout()
}

// 滚动加载更多
const handleScroll = () => {
  if (loadingMore.value || !hasMore.value) return

  const scrollTop = document.documentElement.scrollTop || document.body.scrollTop
  const scrollHeight = document.documentElement.scrollHeight
  const clientHeight = document.documentElement.clientHeight

  // 当滚动到底部还有 200px 时开始加载
  if (scrollTop + clientHeight >= scrollHeight - 200) {
    loadMore()
  }
}

// 初始化
onMounted(() => {
  fetchCategories()
  fetchProducts()

  // 添加滚动监听
  window.addEventListener('scroll', handleScroll)
})

// 清理
onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style scoped>
.product-list-page {
  min-height: 100vh;
  background: #f5f7fa;
}

/* 顶部导航栏 */
.navbar {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  position: sticky;
  top: 0;
  z-index: 100;
  border-bottom: 1px solid #e4e7ed;
}

.navbar-content {
  display: flex;
  align-items: center;
  height: 56px;
  gap: 16px;
}

.back-btn {
  font-weight: 500;
  color: #606266;
}

.back-btn:hover {
  color: #409eff;
}

.search-section {
  flex: 1;
  max-width: 500px;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 8px;
}

.user-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 8px;
  transition: all 0.3s;
}

.user-info:hover {
  background-color: #f5f7fa;
}

.username {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

/* 主要内容区域 */
.main-content {
  padding: 20px 0;
}

/* 筛选区域 */
.filter-section {
  background: #fff;
  padding: 16px 20px;
  border-radius: 12px;
  margin-bottom: 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
  border: 1px solid #e4e7ed;
}

.filter-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  flex-wrap: wrap;
}

.category-filter {
  flex-shrink: 0;
}

.sort-options {
  flex: 1;
  display: flex;
  justify-content: flex-end;
}

/* 商品区域 */
.product-section {
  min-height: 400px;
}

.loading-container {
  padding: 40px;
  background: #fff;
  border-radius: 12px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.product-card {
  cursor: pointer;
  transition: all 0.3s;
}

.product-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

/* 加载更多 */
.loading-more {
  text-align: center;
  padding: 20px;
  color: #909399;
}

.load-more-container {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}

.load-more-btn {
  min-width: 140px;
  height: 40px;
  border-radius: 8px;
  font-weight: 500;
}

.no-more {
  text-align: center;
  padding: 20px;
  color: #909399;
  font-size: 14px;
}

/* 空状态 */
.empty-state {
  padding: 80px 0;
  text-align: center;
}

.empty-text {
  font-size: 16px;
  color: #606266;
  margin-bottom: 8px;
}

.empty-subtext {
  font-size: 14px;
  color: #909399;
}

/* 响应式设计 */
@media (min-width: 768px) {
  .product-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 20px;
  }

  .navbar-content {
    height: 64px;
  }
}

@media (min-width: 1024px) {
  .product-grid {
    grid-template-columns: repeat(4, 1fr);
    gap: 24px;
  }

  .search-section {
    max-width: 600px;
  }
}

@media (min-width: 1280px) {
  .product-grid {
    grid-template-columns: repeat(4, 1fr);
    gap: 28px;
  }
}

/* 移动端优化 */
@media (max-width: 767px) {
  .navbar-content {
    padding: 0 12px;
    gap: 12px;
  }

  .search-section {
    max-width: none;
  }

  .main-content {
    padding: 12px;
  }

  .filter-section {
    padding: 12px 16px;
    margin-bottom: 16px;
  }

  .filter-row {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }

  .sort-options {
    justify-content: flex-start;
    overflow-x: auto;
    padding-bottom: 4px;
  }

  .sort-options :deep(.el-radio-group) {
    flex-wrap: nowrap;
  }

  .product-grid {
    gap: 12px;
  }

  .empty-state {
    padding: 40px 0;
  }
}
</style>
