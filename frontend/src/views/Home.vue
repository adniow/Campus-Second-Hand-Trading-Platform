<template>
  <div class="home">
    <!-- 顶部导航栏 - 闲鱼风格 -->
    <div class="header">
      <div class="header-top">
        <div class="container">
          <div class="header-left">
            <div class="location" @click="showLocationPicker">
              <span>{{ currentLocation }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
          </div>
          <div class="header-right">
            <el-badge :value="messageCount" :hidden="messageCount === 0">
              <el-icon :size="22" @click="goToChat"><ChatDotRound /></el-icon>
            </el-badge>
            <div class="user-avatar" @click="goToProfile">
              <el-avatar :size="32" :src="userStore.avatar">
                {{ (userStore.nickname || '我').charAt(0) }}
              </el-avatar>
            </div>
          </div>
        </div>
      </div>

      <!-- 搜索栏 - 闲鱼风格 -->
      <div class="search-bar">
        <div class="container">
          <div class="search-wrapper">
            <div class="search-category" @click="showCategoryPicker">
              <span>{{ selectedCategoryName || '分类' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <div class="search-input-wrapper">
              <el-icon class="search-icon"><Search /></el-icon>
              <input
                  v-model="searchKeyword"
                  type="text"
                  placeholder="搜索你想要的..."
                  @keyup.enter="handleSearch"
              />
            </div>
            <el-button type="primary" @click="handleSearch" class="search-btn">搜索</el-button>
          </div>
        </div>
      </div>

      <!-- 快捷入口 -->
      <div class="quick-actions">
        <div class="container">
          <div class="quick-list">
            <div class="quick-item" @click="goToPublish">
              <div class="quick-icon">📷</div>
              <span>发布</span>
            </div>
            <div class="quick-item" @click="goToOrders">
              <div class="quick-icon">📦</div>
              <span>订单</span>
            </div>
            <div class="quick-item" @click="goToFavorites">
              <div class="quick-icon">❤️</div>
              <span>收藏</span>
            </div>
            <div class="quick-item" @click="goToChat">
              <div class="quick-icon">💬</div>
              <span>消息</span>
            </div>
            <div class="quick-item" @click="goToProfile">
              <div class="quick-icon">👤</div>
              <span>我的</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 分类导航 - 闲鱼风格 -->
    <div class="category-nav">
      <div class="container">
        <div class="category-scroll">
          <div
              v-for="cat in mainCategories"
              :key="cat.id"
              class="category-item"
              :class="{ active: activeCategory === cat.id }"
              @click="selectCategory(cat.id)"
          >
            <span class="category-icon">{{ cat.icon }}</span>
            <span class="category-name">{{ cat.name }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 轮播图 -->
    <div class="banner">
      <div class="container">
        <el-carousel height="160px" :interval="3000" indicator-position="outside">
          <el-carousel-item v-for="item in banners" :key="item.id">
            <img :src="item.imageUrl" class="banner-image" />
          </el-carousel-item>
        </el-carousel>
      </div>
    </div>

    <!-- 商品列表 - 双列瀑布流 -->
    <div class="product-section">
      <div class="container">
        <div class="product-tabs">
          <span
              class="tab-item"
              :class="{ active: currentTab === 'recommend' }"
              @click="switchTab('recommend')"
          >为你推荐</span>
          <span
              class="tab-item"
              :class="{ active: currentTab === 'latest' }"
              @click="switchTab('latest')"
          >最新发布</span>
          <span
              class="tab-item"
              :class="{ active: currentTab === 'hot' }"
              @click="switchTab('hot')"
          >人气热卖</span>
        </div>

        <div class="product-list">
          <div
              v-for="product in displayProducts"
              :key="product.id"
              class="product-card"
              @click="goToProduct(product.id)"
          >
            <div class="product-image-wrapper">
              <img :src="product.image" class="product-image" />
              <div class="product-tag" v-if="product.isHot">🔥 热门</div>
            </div>
            <div class="product-info">
              <div class="product-title">{{ product.name }}</div>
              <div class="product-price">¥{{ product.price }}</div>
              <div class="product-meta">
                <span class="product-location">{{ product.location || '校内' }}</span>
                <span class="product-views">{{ product.viewCount || 0 }}人浏览</span>
              </div>
            </div>
          </div>
        </div>

        <div class="load-more" v-if="hasMore" @click="loadMore">
          <span>加载更多</span>
        </div>
        <div class="no-more" v-else>没有更多了~</div>
      </div>
    </div>

    <!-- 底部Tab栏 - 移动端 -->
    <div class="bottom-tab">
      <div class="tab-item" @click="goToHome">
        <div class="tab-icon">🏠</div>
        <span>首页</span>
      </div>
      <div class="tab-item" @click="goToProducts">
        <div class="tab-icon">🔍</div>
        <span>发现</span>
      </div>
      <div class="tab-item publish-btn" @click="goToPublish">
        <div class="publish-icon">+</div>
      </div>
      <div class="tab-item" @click="goToOrders">
        <div class="tab-icon">📋</div>
        <span>订单</span>
      </div>
      <div class="tab-item" @click="goToProfile">
        <div class="tab-icon">👤</div>
        <span>我的</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, ArrowDown, ChatDotRound } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

// 状态
const searchKeyword = ref('')
const currentLocation = ref('附近')
const messageCount = ref(3)
const activeCategory = ref(0)
const currentTab = ref('recommend')
const selectedCategoryName = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const hasMore = ref(true)

// 轮播图
const banners = ref([
  { id: 1, imageUrl: 'https://picsum.photos/1200/200?random=1' },
  { id: 2, imageUrl: 'https://picsum.photos/1200/200?random=2' },
  { id: 3, imageUrl: 'https://picsum.photos/1200/200?random=3' }
])

// 主要分类
const mainCategories = ref([
  { id: 1, name: '推荐', icon: '🔥' },
  { id: 2, name: '数码', icon: '📱' },
  { id: 3, name: '图书', icon: '📚' },
  { id: 4, name: '生活', icon: '🏠' },
  { id: 5, name: '服饰', icon: '👕' },
  { id: 6, name: '运动', icon: '⚽' },
  { id: 7, name: '其他', icon: '🎁' }
])

// 商品数据
const products = ref([
  { id: 1, name: 'iPhone 15 Pro 256GB 原色钛金属', price: '6999', image: 'https://picsum.photos/300/300?random=10', isHot: true, location: '3号楼', viewCount: 128 },
  { id: 2, name: 'MacBook Pro 14寸 M3芯片 16+512', price: '12999', image: 'https://picsum.photos/300/300?random=11', isHot: true, location: '图书馆', viewCount: 89 },
  { id: 3, name: '高等数学第七版 同济大学 全新', price: '35', image: 'https://picsum.photos/300/300?random=12', isHot: false, location: '5号楼', viewCount: 45 },
  { id: 4, name: '考研英语真题 2025版 含解析', price: '68', image: 'https://picsum.photos/300/300?random=13', isHot: false, location: '2号楼', viewCount: 67 },
  { id: 5, name: '小米手环8 标准版 黑色', price: '189', image: 'https://picsum.photos/300/300?random=14', isHot: true, location: '体育馆', viewCount: 234 },
  { id: 6, name: '二手九成新自行车 校园代步神器', price: '280', image: 'https://picsum.photos/300/300?random=15', isHot: false, location: '7号楼', viewCount: 156 },
  { id: 7, name: '四级真题试卷 全新带听力', price: '25', image: 'https://picsum.photos/300/300?random=16', isHot: false, location: '教学楼', viewCount: 78 },
  { id: 8, name: '台灯护眼 LED 可充电', price: '45', image: 'https://picsum.photos/300/300?random=17', isHot: false, location: '宿舍区', viewCount: 112 },
  { id: 9, name: '蓝牙耳机 降噪 长续航', price: '159', image: 'https://picsum.photos/300/300?random=18', isHot: true, location: '3号楼', viewCount: 201 },
  { id: 10, name: '瑜伽垫 加厚 防滑', price: '68', image: 'https://picsum.photos/300/300?random=19', isHot: false, location: '健身房', viewCount: 34 },
  { id: 11, name: '充电宝 20000mAh 快充', price: '89', image: 'https://picsum.photos/300/300?random=20', isHot: false, location: '2号楼', viewCount: 67 },
  { id: 12, name: '保温杯 316不锈钢 500ml', price: '39', image: 'https://picsum.photos/300/300?random=21', isHot: false, location: '1号楼', viewCount: 45 }
])

// 计算属性 - 显示的商品的商品
const displayProducts = computed(() => {
  let list = [...products.value]

  if (currentTab.value === 'hot') {
    list = list.filter(p => p.isHot).sort((a, b) => b.viewCount - a.viewCount)
  } else if (currentTab.value === 'latest') {
    list = list.reverse()
  }

  if (activeCategory.value !== 0) {
    // 分类过滤逻辑
  }

  return list.slice(0, currentPage.value * pageSize.value)
})

// 方法
const selectCategory = (id) => {
  activeCategory.value = id
  currentPage.value = 1
}

const switchTab = (tab) => {
  currentTab.value = tab
  currentPage.value = 1
}

const loadMore = () => {
  if (displayProducts.value.length < products.value.length) {
    currentPage.value++
  } else {
    hasMore.value = false
  }
}

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/products', query: { keyword: searchKeyword.value.trim() } })
  }
}

const showLocationPicker = () => {
  // 位置选择逻辑
}

const showCategoryPicker = () => {
  // 分类选择逻辑
}

// 页面跳转
const goToHome = () => router.push('/')
const goToLogin = () => router.push('/login')
const goToRegister = () => router.push('/register')
const goToProfile = () => router.push('/profile')
const goToPublish = () => router.push('/publish')
const goToOrders = () => router.push('/orders')
const goToFavorites = () => router.push('/favorites')
const goToChat = () => router.push('/chat')
const goToProducts = () => router.push('/products')
const goToProduct = (id) => {
  console.log('点击商品，ID:', id, '类型:', typeof id)
  console.log('当前路由信息:', router.currentRoute.value)
  router.push(`/product/${id}`).then(() => {
    console.log('路由跳转成功')
  }).catch(err => {
    console.error('路由跳转失败:', err)
  })
}

onMounted(() => {
  // 加载数据
})
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.home {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 70px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 15px;
}

/* 头部 */
.header {
  background: white;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-top {
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.header-top .container {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.location {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #333;
  cursor: pointer;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-right .el-icon {
  cursor: pointer;
  color: #666;
}

.user-avatar {
  cursor: pointer;
}

/* 搜索栏 */
.search-bar {
  padding: 12px 0;
  background: white;
}

.search-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
  background: #f5f5f5;
  border-radius: 30px;
  padding: 4px;
}

.search-category {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 0 16px;
  font-size: 14px;
  color: #333;
  cursor: pointer;
  border-right: 1px solid #ddd;
}

.search-input-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  background: transparent;
}

.search-icon {
  color: #999;
  margin-right: 8px;
}

.search-input-wrapper input {
  flex: 1;
  border: none;
  outline: none;
  background: transparent;
  font-size: 14px;
  padding: 10px 0;
}

.search-input-wrapper input::placeholder {
  color: #bbb;
}

.search-btn {
  background: #ff6b35;
  border: none;
  border-radius: 30px;
  padding: 8px 24px;
}

/* 快捷入口 */
.quick-actions {
  background: white;
  padding: 12px 0;
  border-top: 1px solid #f0f0f0;
}

.quick-list {
  display: flex;
  justify-content: space-around;
}

.quick-item {
  text-align: center;
  cursor: pointer;
}

.quick-icon {
  width: 48px;
  height: 48px;
  background: #f8f8f8;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-bottom: 6px;
}

.quick-item span {
  font-size: 12px;
  color: #666;
}

/* 分类导航 */
.category-nav {
  background: white;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.category-scroll {
  display: flex;
  overflow-x: auto;
  gap: 20px;
  scrollbar-width: none;
}

.category-scroll::-webkit-scrollbar {
  display: none;
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  padding: 4px 0;
}

.category-icon {
  font-size: 22px;
}

.category-name {
  font-size: 12px;
  color: #666;
}

.category-item.active .category-name {
  color: #ff6b35;
  font-weight: 500;
}

/* 轮播图 */
.banner {
  margin: 12px 0;
}

.banner-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 12px;
}

/* 商品列表 */
.product-section {
  padding: 16px 0;
}

.product-tabs {
  display: flex;
  gap: 24px;
  margin-bottom: 16px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}

.tab-item {
  font-size: 16px;
  color: #666;
  cursor: pointer;
  position: relative;
}

.tab-item.active {
  color: #ff6b35;
  font-weight: 500;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: -11px;
  left: 0;
  right: 0;
  height: 2px;
  background: #ff6b35;
}

/* 商品卡片 - 双列瀑布流 */
.product-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.product-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s;
}

.product-card:active {
  transform: scale(0.98);
}

.product-image-wrapper {
  position: relative;
  padding-top: 100%;
}

.product-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-tag {
  position: absolute;
  top: 8px;
  left: 8px;
  background: linear-gradient(135deg, #ff6b35, #ff8c42);
  color: white;
  font-size: 10px;
  padding: 2px 8px;
  border-radius: 12px;
}

.product-info {
  padding: 10px;
}

.product-title {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  color: #333;
}

.product-price {
  color: #ff6b35;
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 6px;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  color: #999;
}

.load-more, .no-more {
  text-align: center;
  padding: 20px;
  color: #999;
  font-size: 14px;
}

.load-more {
  cursor: pointer;
  color: #ff6b35;
}

/* 底部Tab栏 */
.bottom-tab {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: white;
  display: flex;
  justify-content: space-around;
  align-items: center;
  padding: 8px 16px;
  border-top: 1px solid #f0f0f0;
  z-index: 100;
}

.bottom-tab .tab-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #999;
  cursor: pointer;
  flex: 1;
}

.bottom-tab .tab-icon {
  font-size: 22px;
}

.bottom-tab .tab-item.active {
  color: #ff6b35;
}

.publish-btn {
  position: relative;
  top: -10px;
}

.publish-icon {
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, #ff6b35, #ff8c42);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  color: white;
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.4);
}

/* 响应式 */
@media (min-width: 768px) {
  .product-list {
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
  }

  .bottom-tab {
    display: none;
  }

  .home {
    padding-bottom: 0;
  }
}

@media (max-width: 767px) {
  .category-nav {
    overflow-x: auto;
  }

  .quick-icon {
    width: 40px;
    height: 40px;
    font-size: 20px;
  }
}
</style>