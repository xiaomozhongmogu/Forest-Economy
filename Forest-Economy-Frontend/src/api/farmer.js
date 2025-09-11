// 文件: src/api/farmer.js

import request from '@/utils/request'

/**
 * 查询农户列表
 * @param {object} queryParams - 查询参数对象, 例如 { page: 1, pageSize: 10 }
 */
export const getFarmerListApi = (queryParams) => {
  return request.get('/farmerInfo', {
    params: queryParams,
  })
}

/**
 * 编辑/更新农户信息
 * @param {object} farmerData - 包含农户信息的对象，必须含有 id 属性
 */
export const updateFarmerApi = (farmerData) => {
  return request.put(`/farmerInfo`, farmerData)
}

/**
 * 删除农户信息
 * @param {number} farmerId - 要删除的农户的ID
 */
export const deleteFarmerApi = (farmerId) => {
  return request.delete(`/farmerInfo/${farmerId}`)
}
