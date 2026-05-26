import request from '@/utils/request'

export const adminLogin = (data) => {
  return request.post('/admin/login', data)
}

export const getPendingVerificationUsers = (params) => {
  return request.get('/admin/users/verification', { params })
}

export const verifyUser = (userId, result, reason) => {
  return request.post(`/admin/users/${userId}/verify`, null, { params: { result, reason } })
}

export const banUser = (userId, days, reason) => {
  return request.post(`/admin/users/${userId}/ban`, null, { params: { days, reason } })
}

export const unbanUser = (userId) => {
  return request.post(`/admin/users/${userId}/unban`)
}

export const getAllUsers = (params) => {
  return request.get('/admin/users', { params })
}

export const getPendingProducts = (params) => {
  return request.get('/admin/products/pending', { params })
}

export const auditProduct = (productId, status, reason) => {
  return request.post(`/admin/products/${productId}/audit`, null, { params: { status, reason } })
}

export const getPendingReports = (params) => {
  return request.get('/admin/reports/pending', { params })
}

export const handleReport = (reportId, result, handleResult) => {
  return request.post(`/admin/reports/${reportId}/handle`, null, { params: { result, handleResult } })
}

export const getAllReports = (params) => {
  return request.get('/admin/reports', { params })
}

export const getAllOrders = (params) => {
  return request.get('/admin/orders', { params })
}

export const getSystemStats = () => {
  return request.get('/admin/stats')
}

export const clearCache = () => {
  return request.post('/admin/cache/clear')
}

export const getAdminInfo = () => {
  return request.get('/admin/info')
}
