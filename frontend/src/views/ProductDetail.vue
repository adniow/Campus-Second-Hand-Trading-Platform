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
            <el-carousel-item v-for="(image, index) in imageList" :key="index">
              <img :src="image" :alt="product.name" class="gallery-image" />
            </el-carousel-item>
          </el-carousel>
          <div class="image-count" v-if="imageList.length > 1">
            {{ currentImageIndex + 1 }}/{{ imageList.length }}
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
              <span class="value" :class="'condition-' + product.condition">{{ getConditionText(product.condition) }}</span>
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
              {{ product.description || '暂无详细描述' }}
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
import { getProductDetail, favoriteProduct, unfavoriteProduct } from '@/api/product'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const product = ref(null)
const currentImageIndex = ref(0)

// ========== 图片处理（核心修复） ==========
// 图片列表 - 处理 JSON 字符串格式的图片
const imageList = computed(() => {
  if (!product.value) return []

  const images = product.value.images

  // 如果已经是数组且有内容
  if (Array.isArray(images) && images.length > 0) {
    return images.filter(img => img && typeof img === 'string')
  }

  // 如果是字符串
  if (typeof images === 'string') {
    // 如果是 JSON 数组格式
    if (images.startsWith('[')) {
      try {
        const parsed = JSON.parse(images)
        if (Array.isArray(parsed) && parsed.length > 0) {
          return parsed.filter(img => img && typeof img === 'string')
        }
      } catch (e) {
        console.error('解析图片JSON失败:', e)
      }
    }
    // 如果是单独的 URL
    if (images.startsWith('http')) {
      return [images]
    }
  }

  // 如果有单独的 image 字段
  if (product.value.image && product.value.image.startsWith('http')) {
    return [product.value.image]
  }

  // 默认图片（使用商品ID生成随机图片）
  return [`https://picsum.photos/400/400?random=${product.value.id || 1}`]
})

// 获取商品详情
const fetchProductDetail = async () => {
  loading.value = true
  try {
    const res = await getProductDetail(route.params.id)
    if (res.code === 200) {
      product.value = res.data
      console.log('商品数据:', product.value)
      console.log('图片列表:', imageList.value)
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

// 立即购买
const handleBuy = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  if (product.value.sellerId === userStore.userId) {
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
      path: '/order/create',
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

  try {
    if (product.value.favorited) {
      await unfavoriteProduct(product.value.id)
      product.value.favorited = false
      product.value.favoriteCount = (product.value.favoriteCount || 1) - 1
      ElMessage.success('已取消收藏')
    } else {
      await favoriteProduct(product.value.id)
      product.value.favorited = true
      product.value.favoriteCount = (product.value.favoriteCount || 0) + 1
      ElMessage.success('收藏成功')
    }
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  }
}

// 联系卖家
const handleChat = () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  router.push({
    path: '/chat',
    query: { userId: product.value.sellerId, productId: product.value.id }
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

onMounted(() => {
  fetchProductDetail()
})
</script>

<style scoped>
.product-detail-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

/* 头部导航 */
.header {
  background: white;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 60px;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  color: #333;
}

.back-btn .el-icon {
  font-size: 18px;
}

.header-title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}

.header-actions {
  display: flex;
  gap: 16px;
}

.action-icon {
  font-size: 20px;
  cursor: pointer;
  color: #666;
}

.action-icon.active {
  color: #ff6b35;
}

/* 商品图片轮播 */
.product-gallery {
  background: white;
  margin: 16px 0;
  border-radius: 12px;
  overflow: hidden;
  position: relative;
}

.gallery-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-count {
  position: absolute;
  bottom: 16px;
  right: 16px;
  background: rgba(0,0,0,0.6);
  color: white;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
}

/* 商品信息 */
.product-info {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
}

.product-name {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0 0 12px 0;
}

.product-price-section {
  margin-bottom: 16px;
}

.current-price {
  font-size: 28px;
  font-weight: 700;
  color: #ff6b35;
}

.original-price {
  font-size: 16px;
  color: #999;
  text-decoration: line-through;
  margin-left: 8px;
}

.product-attributes {
  background: #f8f8f8;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 20px;
}

.attribute-item {
  display: flex;
  margin-bottom: 8px;
  font-size: 14px;
}

.attribute-item .label {
  width: 80px;
  color: #999;
}

.attribute-item .value {
  color: #333;
}

.condition-1 { color: #67c23a; }
.condition-2 { color: #409eff; }
.condition-3 { color: #e6a23c; }
.condition-4 { color: #f56c6c; }

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 16px 0;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
}

.description-content {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

/* 卖家信息 */
.seller-card {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #f8f8f8;
  border-radius: 12px;
  padding: 16px;
}

.seller-details {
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

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.seller-meta {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

/* 底部操作栏 */
.bottom-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: white;
  border-top: 1px solid #f0f0f0;
  padding: 12px 0;
  z-index: 100;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.action-btn {
  flex: 1;
  height: 48px;
}

.buy-btn {
  flex: 2;
  height: 48px;
  background: linear-gradient(135deg, #ff6b35, #ff8c42);
  border: none;
}

.buy-btn:hover {
  opacity: 0.9;
}

/* 错误状态 */
.error-state {
  padding: 60px 20px;
  text-align: center;
}

/* 响应式 */
@media (max-width: 768px) {
  .container {
    padding: 0 12px;
  }

  .current-price {
    font-size: 24px;
  }

  .seller-card {
    flex-direction: column;
    text-align: center;
  }

  .action-buttons {
    gap: 8px;
  }

  .action-btn {
    flex: 1;
  }

  .buy-btn {
    flex: 1;
  }
}
</style>