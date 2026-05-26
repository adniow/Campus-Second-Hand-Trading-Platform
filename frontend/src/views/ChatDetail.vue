<template>
  <div class="product-detail">
    <!-- 顶部导航栏 -->
    <div class="header">
      <div class="header-left">
        <el-button link @click="goBack" class="back-btn">
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        <span class="header-title">商品详情</span>
      </div>
      <div class="header-right">
        <el-button link @click="goToHome" class="home-btn">
          <el-icon><HomeFilled /></el-icon>
        </el-button>
      </div>
    </div>

    <div v-loading="loading" class="detail-content">
      <template v-if="product">
        <!-- 图片轮播区域 -->
        <div class="image-section">
          <el-carousel
              ref="carouselRef"
              :height="carouselHeight"
              :interval="4000"
              indicator-position="outside"
              arrow="always"
              @change="handleImageChange"
          >
            <el-carousel-item v-for="(img, idx) in imageList" :key="idx">
              <img :src="img" class="product-image" @click="previewImage(idx)" />
            </el-carousel-item>
          </el-carousel>
          <div class="image-count" v-if="imageList.length > 1">
            {{ currentImageIndex + 1 }}/{{ imageList.length }}
          </div>
        </div>

        <!-- 商品信息区域 -->
        <div class="info-section">
          <div class="price-box">
            <span class="price-symbol">¥</span>
            <span class="price-value">{{ formatPrice(product.price) }}</span>
            <span class="original-price" v-if="product.originalPrice">
              ¥{{ formatPrice(product.originalPrice) }}
            </span>
          </div>

          <h1 class="product-name">{{ product.name }}</h1>

          <div class="product-tags">
            <span class="tag" :class="conditionClass">
              {{ conditionText }}
            </span>
            <span class="tag trade-tag">
              {{ tradeTypeText }}
            </span>
            <span class="tag view-tag">
              <el-icon><View /></el-icon> {{ product.viewCount || 0 }}人浏览
            </span>
          </div>

          <div class="product-meta">
            <div class="meta-item">
              <span class="meta-label">商品编号</span>
              <span class="meta-value">#{{ product.id }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">发布时间</span>
              <span class="meta-value">{{ formatTime(product.createdAt) }}</span>
            </div>
          </div>
        </div>

        <!-- 卖家信息区域 -->
        <div class="seller-section" @click="goToSeller">
          <div class="seller-avatar">
            <el-avatar :size="48" :src="seller.avatar">
              {{ seller.nickname?.charAt(0) }}
            </el-avatar>
          </div>
          <div class="seller-info">
            <div class="seller-name">{{ seller.nickname }}</div>
            <div class="seller-stats">
              <span>好评率 {{ seller.goodRate || 100 }}%</span>
              <span>成交 {{ seller.dealCount || 0 }}单</span>
            </div>
          </div>
          <div class="seller-action">
            <el-button size="small" @click="contactSeller">
              <el-icon><ChatDotRound /></el-icon> 聊天
            </el-button>
          </div>
        </div>

        <!-- 商品详情描述 -->
        <div class="desc-section">
          <div class="section-title">
            <span>商品详情</span>
          </div>
          <div class="desc-content">
            <div class="desc-item" v-if="product.categoryName">
              <span class="desc-label">商品分类</span>
              <span class="desc-value">{{ product.categoryName }}</span>
            </div>
            <div class="desc-item" v-if="product.condition">
              <span class="desc-label">新旧程度</span>
              <span class="desc-value">{{ conditionText }}</span>
            </div>
            <div class="desc-item" v-if="product.tradeType">
              <span class="desc-label">交易方式</span>
              <span class="desc-value">{{ tradeTypeText }}</span>
            </div>
            <div class="desc-text">
              <p>{{ product.description || '暂无详细描述' }}</p>
            </div>
          </div>
        </div>
      </template>

      <!-- 加载失败状态 -->
      <div v-if="!loading && !product" class="error-state">
        <el-empty description="商品不存在或已下架">
          <el-button type="primary" @click="goBack">返回首页</el-button>
        </el-empty>
      </div>
    </div>

    <!-- 底部操作栏 -->
    <div class="bottom-bar" v-if="product">
      <div class="action-item" @click="addToFavorite">
        <el-icon :class="{ active: isFavorited }">
          <Star :color="isFavorited ? '#ff6b35' : '#999'" />
        </el-icon>
        <span :class="{ active: isFavorited }">收藏</span>
      </div>
      <div class="action-item" @click="contactSeller">
        <el-icon><ChatDotRound /></el-icon>
        <span>联系</span>
      </div>
      <div class="buy-btn" @click="buyNow">立即购买</div>
    </div>

    <!-- 图片预览 -->
    <el-image-viewer
        v-if="showViewer"
        :url-list="imageList"
        :initial-index="previewIndex"
        @close="showViewer = false"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  ArrowLeft, HomeFilled, View, ChatDotRound, Star
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getProductDetail, favoriteProduct, unfavoriteProduct } from '@/api/product'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const product = ref(null)
const seller = ref({})
const isFavorited = ref(false)
const showViewer = ref(false)
const previewIndex = ref(0)
const currentImageIndex = ref(0)
const carouselHeight = ref('400px')

// ========== 图片处理（核心修复） ==========
// 默认图片
const getDefaultImage = (productId) => {
  return `https://picsum.photos/400/400?random=${productId || 1}`
}

// 图片列表 - 处理没有图片的情况
const imageList = computed(() => {
  if (!product.value) return [getDefaultImage(1)]

  // 尝试获取图片
  let images = []
  if (product.value.images) {
    try {
      // 如果是字符串，尝试解析JSON
      if (typeof product.value.images === 'string') {
        if (product.value.images.startsWith('[')) {
          images = JSON.parse(product.value.images)
        } else if (product.value.images.startsWith('http')) {
          images = [product.value.images]
        }
      } else if (Array.isArray(product.value.images)) {
        images = product.value.images
      }
    } catch (e) {
      console.error('解析图片失败:', e)
      images = []
    }
  }

  // 过滤掉无效图片
  images = images.filter(img => img && typeof img === 'string' && img.trim() !== '')

  // 如果有有效图片，返回图片列表
  if (images.length > 0) {
    return images
  }

  // 没有图片，返回默认图片
  return [getDefaultImage(product.value.id)]
})

// ========== 其他计算属性 ==========
const conditionText = computed(() => {
  const map = { 1: '全新', 2: '几乎全新', 3: '有使用痕迹', 4: '有明显瑕疵' }
  return map[product.value?.condition] || '未知'
})

const conditionClass = computed(() => {
  const map = { 1: 'new', 2: 'like-new', 3: 'used', 4: 'worn' }
  return map[product.value?.condition] || ''
})

const tradeTypeText = computed(() => {
  const map = { 1: '仅自提', 2: '仅邮寄', 3: '自提/邮寄均可' }
  return map[product.value?.tradeType] || '未知'
})

// 格式化价格
const formatPrice = (price) => {
  if (!price) return '0.00'
  return Number(price).toFixed(2)
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getFullYear()}/${date.getMonth() + 1}/${date.getDate()} ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}:${String(date.getSeconds()).padStart(2, '0')}`
}

// 获取商品详情
const fetchProductDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const res = await getProductDetail(id)
    if (res.code === 200) {
      product.value = res.data
      seller.value = {
        id: res.data.userId,
        nickname: res.data.sellerName || '卖家用户',
        avatar: res.data.sellerAvatar || '',
        goodRate: res.data.goodRate || 100,
        dealCount: res.data.dealCount || 0
      }
      checkFavoriteStatus()
    } else {
      ElMessage.error(res.message || '获取商品详情失败')
    }
  } catch (error) {
    console.error('获取商品详情失败:', error)
    ElMessage.error('获取商品详情失败')
  } finally {
    loading.value = false
  }
}

// 检查收藏状态
const checkFavoriteStatus = async () => {
  try {
    // 调用检查收藏状态的接口
    isFavorited.value = false
  } catch (error) {
    console.error('检查收藏状态失败:', error)
  }
}

// 添加/取消收藏
const addToFavorite = async () => {
  if (!product.value) return

  try {
    if (isFavorited.value) {
      await unfavoriteProduct(product.value.id)
      ElMessage.success('已取消收藏')
      isFavorited.value = false
    } else {
      await favoriteProduct(product.value.id)
      ElMessage.success('收藏成功')
      isFavorited.value = true
    }
  } catch (error) {
    ElMessage.error('操作失败，请稍后重试')
  }
}

// 联系卖家
const contactSeller = () => {
  if (!product.value) return
  router.push({
    path: '/chat',
    query: { userId: product.value.userId, productId: product.value.id }
  })
}

// 立即购买
const buyNow = () => {
  if (!product.value) return
  router.push({
    path: '/order/create',
    query: { productId: product.value.id }
  })
}

// 图片切换
const handleImageChange = (index) => {
  currentImageIndex.value = index
}

// 预览图片
const previewImage = (index) => {
  previewIndex.value = index
  showViewer.value = true
}

// 返回
const goBack = () => {
  router.back()
}

// 去首页
const goToHome = () => {
  router.push('/')
}

// 去卖家主页
const goToSeller = () => {
  router.push(`/user/${product.value?.userId}`)
}

// 响应式调整轮播图高度
const updateCarouselHeight = () => {
  const width = window.innerWidth
  if (width <= 768) {
    carouselHeight.value = '300px'
  } else {
    carouselHeight.value = '400px'
  }
}

onMounted(() => {
  fetchProductDetail()
  updateCarouselHeight()
  window.addEventListener('resize', updateCarouselHeight)
})

onUnmounted(() => {
  window.removeEventListener('resize', updateCarouselHeight)
})
</script>

<style scoped>
.product-detail {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 70px;
}

/* 顶部导航 */
.header {
  background: white;
  padding: 12px 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: sticky;
  top: 0;
  z-index: 100;
  border-bottom: 1px solid #f0f0f0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.back-btn {
  padding: 0;
  font-size: 20px;
}

.header-title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}

.header-right {
  display: flex;
  gap: 16px;
}

.home-btn {
  padding: 0;
  font-size: 18px;
  color: #666;
}

/* 图片区域 */
.image-section {
  position: relative;
  background: white;
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  cursor: pointer;
}

.image-count {
  position: absolute;
  bottom: 16px;
  right: 16px;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  z-index: 10;
}

/* 商品信息 */
.info-section {
  background: white;
  padding: 16px;
  margin: 8px 0;
}

.price-box {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 12px;
}

.price-symbol {
  font-size: 18px;
  color: #ff6b35;
  font-weight: 600;
}

.price-value {
  font-size: 32px;
  color: #ff6b35;
  font-weight: 700;
}

.original-price {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
}

.product-name {
  font-size: 18px;
  font-weight: 500;
  color: #333;
  margin-bottom: 12px;
  line-height: 1.4;
}

.product-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.tag {
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.tag.new {
  background: #fff0e6;
  color: #ff6b35;
}

.tag.like-new {
  background: #e6f7ff;
  color: #1890ff;
}

.tag.used {
  background: #f6ffed;
  color: #52c41a;
}

.tag.worn {
  background: #fff1f0;
  color: #ff4d4f;
}

.trade-tag {
  background: #f5f5f5;
  color: #666;
}

.view-tag {
  background: #f5f5f5;
  color: #999;
}

.product-meta {
  display: flex;
  gap: 24px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.meta-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.meta-label {
  font-size: 12px;
  color: #999;
}

.meta-value {
  font-size: 13px;
  color: #333;
}

/* 卖家信息 */
.seller-section {
  background: white;
  padding: 16px;
  margin: 8px 0;
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
}

.seller-info {
  flex: 1;
}

.seller-name {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}

.seller-stats {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #999;
}

/* 商品详情描述 */
.desc-section {
  background: white;
  padding: 16px;
  margin: 8px 0;
}

.section-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.section-title span {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.desc-content {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

.desc-item {
  display: flex;
  margin-bottom: 12px;
}

.desc-label {
  width: 80px;
  color: #999;
}

.desc-value {
  flex: 1;
  color: #333;
}

.desc-text {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

/* 底部操作栏 */
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: white;
  display: flex;
  align-items: center;
  padding: 10px 20px;
  border-top: 1px solid #f0f0f0;
  z-index: 100;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 0 20px;
  cursor: pointer;
}

.action-item .el-icon {
  font-size: 22px;
  color: #999;
}

.action-item span {
  font-size: 11px;
  color: #999;
}

.action-item .active,
.action-item .active span {
  color: #ff6b35;
}

.buy-btn {
  flex: 1;
  background: linear-gradient(135deg, #ff6b35, #ff8c42);
  color: white;
  text-align: center;
  padding: 12px;
  border-radius: 30px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  margin-left: 16px;
}

/* 错误状态 */
.error-state {
  padding: 60px 20px;
  text-align: center;
}

/* 响应式 */
@media (max-width: 768px) {
  .price-value {
    font-size: 28px;
  }
}
</style>