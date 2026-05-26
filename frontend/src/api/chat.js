import request from '@/utils/request'

export const sendMessage = (data) => {
  return request.post('/chat/message', data)
}

export const getChatMessages = (sessionId, params) => {
  return request.get(`/chat/messages/${sessionId}`, { params })
}

export const getUserConversations = () => {
  return request.get('/chat/conversations')
}

export const markMessagesAsRead = (sessionId) => {
  return request.post(`/chat/messages/${sessionId}/read`)
}

export const getUnreadCount = () => {
  return request.get('/chat/unread-count')
}

export const getOrCreateSession = (otherUserId, productId) => {
  return request.get(`/chat/session/${otherUserId}`, { params: { productId } })
}

export const deleteConversation = (sessionId) => {
  return request.delete(`/chat/conversation/${sessionId}`)
}

export const getConversationStats = () => {
  return request.get('/chat/stats')
}
