// 文件: src/api/chat.js

import request from '@/utils/request'

/**
 * 发送消息到现有对话
 * @param {object} messageData - 消息数据对象
 */
export const createMessageApi = (messageData) => {
  return request.post('/message', messageData)
}

/**
 * 创建新对话
 * @param {object} conversationData - 对话数据对象
 */
export const createConversationApi = (conversationData) => {
  return request.post('/conversation', conversationData)
}

/**
 * 获取用户的对话列表
 * @param {number} userId - 用户ID
 * @param {number} limit - 限制返回数量，默认为5
 */
export const getUserConversationsApi = (userId, limit = 5) => {
  return request.get('/conversations', {
    params: {
      userId,
      limit,
    },
  })
}

/**
 * 查询对话历史记录
 * @param {number} conversationId - 对话ID
 */
export const getConversationHistoryApi = (conversationId) => {
  return request.get(`/messages/${conversationId}`)
}
