import request from '@/utils/request'

// 获取社区帖子列表（分页）
export const getCommunityPostsApi = (page, pageSize) => {
  return request.get(`/community?page=${page}&pageSize=${pageSize}`)
}

// 发布新帖子
export const createCommunityPostApi = (postData) => {
  return request.post('/community', postData)
}

// 删除帖子
export const deleteCommunityPostApi = (id) => {
  return request.delete(`/community/${id}`)
}
