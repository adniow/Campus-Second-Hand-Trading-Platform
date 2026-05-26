import request from '@/utils/request'

export const createEvaluation = (data) => {
  return request.post('/evaluations', data)
}

export const getProductEvaluations = (productId, params) => {
  return request.get(`/evaluations/product/${productId}`, { params })
}

export const getUserReceivedEvaluations = (params) => {
  return request.get('/evaluations/received', { params })
}

export const getUserSentEvaluations = (params) => {
  return request.get('/evaluations/sent', { params })
}

export const getProductRating = (productId) => {
  return request.get(`/evaluations/product/${productId}/rating`)
}

export const getUserRating = (userId) => {
  return request.get(`/evaluations/user/${userId}/rating`)
}

export const getEvaluationStats = (targetId, isProduct) => {
  return request.get(`/evaluations/stats/${targetId}`, { params: { isProduct } })
}

export const getEvaluationDetail = (evaluationId) => {
  return request.get(`/evaluations/${evaluationId}`)
}

export const checkOrderEvaluated = (orderId) => {
  return request.get(`/evaluations/order/${orderId}/check`)
}

export const getLatestEvaluations = (limit) => {
  return request.get('/evaluations/latest', { params: { limit } })
}
