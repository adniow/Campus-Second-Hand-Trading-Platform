<template>
  <div class="product-detail-page">
    <!-- 顶部导航栏 -->
    <div class="header">
      <div class="container">
        <div class="header-content">
          <div class="back-btn" @click="goBack">
            <el-icon><ArrowLeft /></el-icon>
            <span>返回</span>
          </div>
          <div class="header-title">商品详情</div>
          <div class="header-actions">
            <el-icon @click="shareProduct" class="action-icon"><Share /></el-icon>
            <el-icon @click="handleFavorite" class="action-icon" :class="{ active: product?.favorited }">
              <Star />
            </el-icon>
          </div>
        </div>
      </div>
    </div>

    <!-- 商品详情内容 -->
    <div class="container" v-loading="loading">
      <template v-if="product">
        <!-- 商品图片轮播 -->
        <div class="product-gallery">
          <el-carousel height="400px" :autoplay="false" indicator-position="outside" @change="handleImageChange">
            <el-carousel-item v-for="(image, index) in product.images" :key="index">
              <img :src="image" :alt="product.name" class="gallery-image" />
            </el-carousel-item>
          </el-carousel>
          <div class="image-count" v-if="product.images && product.images.length > 1">
            {{ currentImageIndex + 1 }}/{{ product.images.length }}
          </div>
        </div>

        <!-- 商品基本信息 -->
        <div class="product-info">
          <div class="product-header">
            <h1 class="product-name">{{ product.name }}</h1>
            <div class="product-price-section">
              <span class="current-price">¥{{ product.price }}</span>
              <span class="original-price" v-if="product.originalPrice && product.originalPrice > product.price">
                ¥{{ product.originalPrice }}
              </span>
            </div>
          </div>

          <!-- 商品属性 -->
          <div class="product-attributes">
            <div class="attribute-item">
              <span class="label">成色：</span>
              <span class="value condition-{{ product.condition }}">{{ getConditionText(product.condition) }}</span>
            </div>
            <div class="attribute-item">
              <span class="label">交易方式：</span>
              <span class="value">{{ getTradeTypeText(product.tradeType) }}</span>
            </div>
            <div class="attribute-item">
              <span class="label">浏览量：</span>
              <span class="value">{{ product.viewCount || 0 }} 次浏览</span>
            </div>
            <div class="attribute-item" v-if="product.location">
              <span class="label">交易地点：</span>
              <span class="value">{{ product.location }}</span>
            </div>
            <div class="attribute-item" v-if="product.categoryName">
              <span class="label">商品分类：</span>
              <span class="value">{{ product.categoryName }}</span>
            </div>
          </div>

          <!-- 商品描述 -->
          <div class="product-description">
            <h3 class="section-title">商品描述</h3>
            <div class="description-content">
              {{ product.description }}
            </div>
          </div>

          <!-- 卖家信息 -->
          <div class="seller-info">
            <h3 class="section-title">卖家信息</h3>
            <div class="seller-card">
              <div class="seller-avatar">
                <el-avatar :size="60" :src="product.sellerAvatar || product.seller?.avatar">
                  {{ (product.sellerNickname || product.seller?.nickname || '卖').charAt(0) }}
                </el-avatar>
              </div>
              <div class="seller-details">
                <div class="seller-name">{{ product.sellerNickname || product.seller?.nickname || '匿名用户' }}</div>
                <div class="seller-stats">
                  <span class="stat-item">
                    <el-icon><StarFilled /></el-icon>
                    好评率 {{ product.sellerRating || product.seller?.positiveRate || 100 }}%
                  </span>
                  <span class="stat-item">
                    <el-icon><Sell /></el-icon>
                    已售 {{ product.seller?.soldCount || 0 }} 件
                  </span>
                </div>
                <div class="seller-meta" v-if="product.createdAt">
                  发布时间：{{ formatDate(product.createdAt) }}
                </div>
              </div>
              <el-button type="primary" @click="viewSellerProducts" plain>查看Ta的商品</el-button>
            </div>
          </div>
        </div>
      </template>

      <!-- 加载失败状态 -->
      <div v-else-if="!loading && !product" class="error-state">
        <el-empty description="商品不存在或已被删除" />
      </div>
    </div>

    <!-- 底部操作栏 -->
    <div class="bottom-actions" v-if="product && !loading">
      <div class="container">
        <div class="action-buttons">
          <el-button type="default" @click="handleChat" class="action-btn">
            <el-icon><ChatDotRound /></el-icon>
            联系卖家
          </el-button>
          <el-button type="default" @click="handleFavorite" class="action-btn" :class="{ active: product.favorited }">
            <el-icon><Star /></el-icon>
            {{ product.favorited ? '已收藏' : '收藏' }}
          </el-button>
          <el-button type="primary" @click="handleBuy" class="buy-btn">
            立即购买
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Star, StarFilled, ChatDotRound, Share, Sell } from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { getProductDetail, toggleFavorite } from '@/api/product'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const favoriteLoading = ref(false)
const product = ref(null)
const currentImageIndex = ref(0)

// 获取商品详情
const fetchProductDetail = async () => {
  loading.value = true
  try {
    const res = await getProductDetail(route.params.id)
    if (res.code === 200) {
      product.value = res.data
      // 确保images数组存在
      if (!product.value.images) {
        product.value.images = [product.value.image].filter(Boolean)
      }
    }
  } catch (error) {
    console.error('获取商品详情失败:', error)
  } finally {
    loading.value = false
  }
}

// 立即购买
const handleBuy = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  if (product.value.sellerId === userStore.userInfo.userId) {
    ElMessage.warning('不能购买自己的商品')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确认购买商品「${product.value.name}」，价格：¥${product.value.price}？`,
      '确认购买',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'info'
      }
    )

    router.push({
      path: '/orders/create',
      query: { productId: product.value.id }
    })
  } catch {
    // 用户取消
  }
}

// 收藏/取消收藏
const handleFavorite = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  favoriteLoading.value = true
  try {
    const res = await toggleFavorite(product.value.id)
    if (res.code === 200) {
      product.value.favorited = res.data.action === 'favorite'
      product.value.favoriteCount = res.data.favoriteCount
      ElMessage.success(res.data.message)
    }
  } catch (error) {
    console.error('操作失败:', error)
  } finally {
    favoriteLoading.value = false
  }
}

// 联系卖家
const handleChat = () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  if (product.value.sellerId === userStore.userInfo.userId) {
    ElMessage.warning('这是您的商品')
    return
  }

  router.push({
    path: '/chat/create',
    query: {
      sellerId: product.value.sellerId,
      productId: product.value.id
    }
  })
}

// 返回上一页
const goBack = () => {
  router.back()
}

// 分享商品
const shareProduct = () => {
  ElMessage.info('分享功能开发中')
}

// 查看卖家其他商品
const viewSellerProducts = () => {
  router.push(`/products?sellerId=${product.value.sellerId}`)
}

// 图片切换
const handleImageChange = (index) => {
  currentImageIndex.value = index
}

// 工具函数
const getConditionText = (condition) => {
  const conditions = {
    1: '全新',
    2: '几乎全新',
    3: '轻微使用痕迹',
    4: '明显使用痕迹'
  }
  return conditions[condition] || '未知'
}

const getTradeTypeText = (type) => {
  const types = {
    1: '仅限自提',
    2: '仅限邮寄',
    3: '自提或邮寄'
  }
  return types[type] || '未知'
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

const canBuy = computed(() => {
  return product.value &&
         product.value.status === 1 &&
         (!userStore.userInfo || product.value.sellerId !== userStore.userInfo.userId)
})

onMounted(() => {
  fetchProductDetail()
})
</script>

<style scoped>
.product-detail {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20px 0;
}

.product-header {
  margin-bottom: 20px;
}

.product-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 40px;
  background: white;
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 30px;
}

.product-images {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 10px;
}

.product-image {
  width: 100%;
  height: 300px;
  border-radius: 8px;
  object-fit: cover;
}

.product-title {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 20px 0;
  line-height: 1.3;
}

.product-price {
  margin-bottom: 30px;
}

.current-price {
  font-size: 32px;
  font-weight: 700;
  color: #f56c6c;
  margin-right: 16px;
}

.original-price {
  font-size: 18px;
  color: #909399;
  text-decoration: line-through;
}

.product-meta {
  margin-bottom: 30px;
}

.meta-item {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  font-size: 16px;
}

.meta-item .label {
  color: #909399;
  width: 80px;
}

.meta-item .value {
  color: #303133;
  font-weight: 500;
}

.condition-1 {
  color: #67c23a;
}

.condition-2 {
  color: #409eff;
}

.condition-3 {
  color: #e6a23c;
}

.condition-4 {
  color: #f56c6c;
}

.product-actions {
  display: flex;
  gap: 16px;
  margin-bottom: 30px;
}

.product-actions .el-button {
  flex: 1;
  height: 48px;
  font-size: 16px;
}

.seller-info {
  border-top: 1px solid #ebeef5;
  padding-top: 20px;
}

.seller-header {
  display: flex;
  align-items: center;
  gap: 16px;
}

.seller-details {
  flex: 1;
}

.seller-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.seller-rating {
  display: flex;
  align-items: center;
  gap: 8px;
}

.product-description {
  background: white;
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 30px;
}

.product-description h2 {
  font-size: 24px;
  color: #303133;
  margin: 0 0 20px 0;
}

.description-content {
  font-size: 16px;
  color: #606266;
  line-height: 1.6;
  white-space: pre-wrap;
}

.product-evaluations {
  background: white;
  border-radius: 12px;
  padding: 30px;
}

.product-evaluations h2 {
  font-size: 24px;
  color: #303133;
  margin: 0 0 20px 0;
}

.evaluation-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.evaluation-item {
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 20px;
}

.evaluation-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.evaluation-info {
  flex: 1;
}

.evaluation-user {
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.evaluation-rating {
  display: flex;
  align-items: center;
  gap: 8px;
}

.evaluation-time {
  font-size: 14px;
  color: #909399;
}

.evaluation-content {
  font-size: 15px;
  color: #606266;
  line-height: 1.5;
}

@media (max-width: 768px) {
  .product-content {
    grid-template-columns: 1fr;
    gap: 30px;
    padding: 20px;
  }

  .product-images {
    grid-template-columns: 1fr;
  }

  .product-image {
    height: 250px;
  }

  .product-title {
    font-size: 24px;
  }

  .product-actions {
    flex-direction: column;
  }

  .product-actions .el-button {
    flex: none;
  }
}
</style>