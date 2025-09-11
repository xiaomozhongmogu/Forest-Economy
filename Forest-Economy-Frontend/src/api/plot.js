// src/api/plot.js
import request from '@/utils/request' // 引入封装好的 request 实例

/**
 * 查询地块列表
 * @param {object} queryParams - 查询参数对象, 例如 { page: 1, pageSize: 10 }
 */
export const getPlotListApi = (queryParams) => {
  return request.get('/plotInfo', {
    params: queryParams,
  })
}

/**
 * 新增地块信息
 * @param {object} plotData - 包含地块信息的对象
 */
export const createPlotApi = (plotData) => {
  return request.post('/plotInfo', plotData)
}

/**
 * 编辑/更新地块信息
 * @param {object} plotData - 包含地块信息的对象，必须含有 id 属性
 */
export const updatePlotApi = (plotData) => {
  return request.put('/plotInfo', plotData)
}

/**
 * 删除地块信息
 * @param {number} plotId - 要删除的地块的ID
 */
export const deletePlotApi = (plotId) => {
  return request.delete(`/plotInfo/${plotId}`)
}
