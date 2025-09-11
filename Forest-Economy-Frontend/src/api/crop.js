import request from "@/utils/request";

/**
 * 查询作物主列表（包含总产量）
 * @param {object} queryParams - 查询参数对象, 例如 { page: 1, pageSize: 10, cropName: '小麦' }
 */
export const getCropListApi = (queryParams) => {
  // 这个方法是正确的，用于获取主列表，无需改动
  return request.get("/cropInfo", {
    params: queryParams
  });
};


/**
 * 根据作物ID查询其关联的农户/地块详情列表
 * @param {number | string} cropId - 作物的ID
 */
export const getCropDetailListApi = (cropId) => {
  return request.get(`/cropInfo/${cropId}`);
};
