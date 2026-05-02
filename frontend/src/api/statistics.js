import request from '@/utils/request'

/**
 * 获取站点统计数据
 * @returns {Promise}
 */
export const getSiteStatistics = () => {
  return request.get('/statistics/site')
}

/**
 * 获取站点统计数据（前台用）
 * @returns {Promise}
 */
export const getStatistics = () => {
  return request.get('/statistics/site')
}
