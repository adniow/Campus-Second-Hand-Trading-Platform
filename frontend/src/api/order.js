import request from '@/utils/request'

// 创建订单
export const createOrder = (data) => {
  return request({
    url: '/orders',
    method: 'post',
    data
  })
}

// 获取买家订单列表
export const getBuyerOrders = (params) => {
  return request({
    url: '/orders/buyer',
    method: 'get',
    params
  })
}

// 获取卖家订单列表
export const getSellerOrders = (params) => {
  return request({
    url: '/orders/seller',
    method: 'get',
    params
  })
}

// 获取订单详情
export const getOrderDetail = (orderId) => {
  return request({
    url: `/orders/${orderId}`,
    method: 'get'
  })
}

// 取消订单
export const cancelOrder = (orderId) => {
  return request({
    url: `/orders/${orderId}/cancel`,
    method: 'post'
  })
}

// 确认订单
export const confirmOrder = (orderId) => {
  return request({
    url: `/orders/${orderId}/confirm`,
    method: 'post'
  })
}

// 发货
export const deliverOrder = (orderId) => {
  return request({
    url: `/orders/${orderId}/deliver`,
    method: 'post'
  })
}

// 确认收货
export const receiveOrder = (orderId) => {
  return request({
    url: `/orders/${orderId}/receive`,
    method: 'post'
  })
}

// 获取订单统计
export const getOrderStats = (isSeller) => {
  return request({
    url: '/orders/stats',
    method: 'get',
    params: { isSeller }
  })
}