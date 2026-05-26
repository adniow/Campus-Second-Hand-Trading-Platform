import request from '@/utils/request'

// 获取热门商品
export const getHotProducts = (params) => {
  return request({
    url: '/products/hot',
    method: 'get',
    params
  })
}

// 获取最新商品
export const getLatestProducts = (params) => {
  return request({
    url: '/products/latest',
    method: 'get',
    params
  })
}

// 获取商品详情
export const getProductDetail = (id) => {
  return request({
    url: `/products/${id}`,
    method: 'get'
  })
}

// 搜索商品
export const searchProducts = (params) => {
  return request({
    url: '/products/search',
    method: 'get',
    params
  })
}

// 发布商品
export const publishProduct = (data) => {
  return request({
    url: '/products',
    method: 'post',
    data
  })
}

// 更新商品
export const updateProduct = (id, data) => {
  return request({
    url: `/products/${id}`,
    method: 'put',
    data
  })
}

// 下架商品
export const takeOffProduct = (id) => {
  return request({
    url: `/products/${id}/take-off`,
    method: 'post'
  })
}

// 删除商品
export const deleteProduct = (id) => {
  return request({
    url: `/products/${id}`,
    method: 'delete'
  })
}

// 获取我的商品
export const getMyProducts = (params) => {
  return request({
    url: '/products/my',
    method: 'get',
    params
  })
}

// 收藏商品
export const favoriteProduct = (productId) => {
  return request({
    url: `/products/${productId}/favorite`,
    method: 'post'
  })
}

// 取消收藏
export const unfavoriteProduct = (productId) => {
  return request({
    url: `/products/${productId}/favorite`,
    method: 'delete'
  })
}

// 切换收藏状态
export const toggleFavorite = (productId) => {
  return request({
    url: `/products/${productId}/favorite`,
    method: 'post'
  })
}

// 检查收藏状态
export const checkFavorite = (productId) => {
  return request({
    url: `/products/${productId}/favorite/status`,
    method: 'get'
  })
}

// 获取用户收藏列表
export const getUserFavorites = (params) => {
  return request({
    url: '/favorites',
    method: 'get',
    params
  })
}