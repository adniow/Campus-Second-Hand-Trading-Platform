<template>
  <div class="orders-page">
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
      <h2 class="page-title">我的订单</h2>
      <el-tabs v-model="activeRole" @tab-change="handleRoleChange">
        <el-tab-pane label="买家订单" name="buyer" />
        <el-tab-pane label="卖家订单" name="seller" />
      </el-tabs>
      <el-tabs v-model="statusFilter" @tab-change="fetchOrders">
        <el-tab-pane label="全部" name="" />
        <el-tab-pane label="待付款" name="0" />
        <el-tab-pane label="待确认" name="1" />
        <el-tab-pane label="待发货" name="2" />
        <el-tab-pane label="待收货" name="3" />
        <el-tab-pane label="已完成" name="4" />
        <el-tab-pane label="已取消" name="-1" />
      </el-tabs>
      <div v-loading="loading" class="order-list">
        <el-card v-for="order in orders" :key="order.id" class="order-card" shadow="hover">
          <div class="order-header">
            <span class="order-id">订单号: {{ order.id }}</span>
            <el-tag :type="statusTagType(order.status)">{{ statusText(order.status) }}</el-tag>
          </div>
          <div class="order-body">
            <el-image :src="order.productImage" style="width:80px;height:80px;border-radius:8px" fit="cover" />
            <div class="order-info">
              <h4>{{ order.productName }}</h4>
              <p class="order-meta" v-if="activeRole === 'buyer'">卖家: {{ order.sellerNickname }}</p>
              <p class="order-meta" v-else>买家: {{ order.buyerNickname }}</p>
            </div>
            <div class="order-price">¥{{ order.totalPrice }}</div>
            <div class="order-actions">
              <el-button v-if="order.status === 0" type="danger" size="small" @click="handleCancel(order.id)">取消订单</el-button>
              <el-button v-if="order.status === 1 && activeRole === 'seller'" type="primary" size="small" @click="handleConfirm(order.id)">确认订单</el-button>
              <el-button v-if="order.status === 2 && activeRole === 'seller'" type="primary" size="small" @click="handleDeliver(order.id)">发货</el-button>
              <el-button v-if="order.status === 3 && activeRole === 'buyer'" type="success" size="small" @click="handleReceive(order.id)">确认收货</el-button>
              <el-button v-if="order.status === 4" size="small" @click="goToEvaluate(order.id)">评价</el-button>
            </div>
          </div>
        </el-card>
        <el-empty v-if="!loading && orders.length === 0" description="暂无订单" />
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
import { useUserStore } from '@/store/user'
import { getBuyerOrders, getSellerOrders, cancelOrder, confirmOrder, deliverOrder, receiveOrder } from '@/api/order'

const router = useRouter()
const userStore = useUserStore()
const activeRole = ref('buyer')
const statusFilter = ref('')
const orders = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)

const fetchOrders = async () => {
  loading.value = true
  try {
    const params = { status: statusFilter.value || undefined, page: page.value - 1, size: size.value }
    const fn = activeRole.value === 'buyer' ? getBuyerOrders : getSellerOrders
    const res = await fn(params)
    if (res.code === 200) {
      orders.value = res.data.content || []
      total.value = res.data.totalElements || 0
    }
  } finally {
    loading.value = false
  }
}

const handleRoleChange = () => { page.value = 1; fetchOrders() }
const handlePageChange = (p) => { page.value = p; fetchOrders() }

const handleCancel = async (id) => {
  try { await ElMessageBox.confirm('确认取消订单？'); await cancelOrder(id); ElMessage.success('已取消'); fetchOrders() } catch {}
}
const handleConfirm = async (id) => {
  try { await ElMessageBox.confirm('确认该订单？'); await confirmOrder(id); ElMessage.success('已确认'); fetchOrders() } catch {}
}
const handleDeliver = async (id) => {
  try { await ElMessageBox.confirm('确认已发货？'); await deliverOrder(id); ElMessage.success('已发货'); fetchOrders() } catch {}
}
const handleReceive = async (id) => {
  try { await ElMessageBox.confirm('确认收到商品？'); await receiveOrder(id); ElMessage.success('交易完成'); fetchOrders() } catch {}
}
const goToEvaluate = (orderId) => router.push({ path: '/orders/evaluate', query: { orderId } })

const statusTagType = (s) => {
  const map = { '-1': 'danger', '0': 'warning', '1': 'info', '2': 'primary', '3': 'warning', '4': 'success', '5': 'info' }
  return map[String(s)] || 'info'
}
const statusText = (s) => {
  const map = { '-1': '已取消', '0': '待付款', '1': '待确认', '2': '待发货', '3': '待收货', '4': '已完成', '5': '退款中' }
  return map[String(s)] || '未知'
}
const handleLogout = () => userStore.logout()

onMounted(fetchOrders)
</script>

<style scoped>
.orders-page { min-height: 100vh; background: #f5f5f5; }
.header { background: #fff; box-shadow: 0 2px 8px rgba(0,0,0,0.1); }
.header-content { display: flex; align-items: center; height: 60px; justify-content: space-between; }
.logo h1 { color: #409eff; font-size: 20px; margin: 0; cursor: pointer; }
.user-actions { display: flex; align-items: center; gap: 12px; }
.user-info { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.username { font-size: 14px; color: #606266; }
.page-title { font-size: 24px; margin: 20px 0; }
.order-card { margin-bottom: 16px; }
.order-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.order-id { font-size: 14px; color: #909399; }
.order-body { display: flex; align-items: center; gap: 20px; }
.order-info { flex: 1; }
.order-info h4 { margin: 0 0 8px; font-size: 16px; }
.order-meta { color: #909399; font-size: 14px; margin: 0; }
.order-price { font-size: 20px; font-weight: 700; color: #f56c6c; }
.order-actions { display: flex; flex-direction: column; gap: 8px; }
.pagination { display: flex; justify-content: center; padding: 30px 0; }
</style>
