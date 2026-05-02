import request from '@/utils/request'

/**
 * 获取所有网站配置（Map格式）
 * @returns {Promise}
 */
export const getSiteConfigMap = () => {
  return request.get('/site-config')
}

/**
 * 获取所有网站配置（List格式）
 * @returns {Promise}
 */
export const getSiteConfigList = () => {
  return request.get('/site-config/list')
}

/**
 * 创建或更新单个配置
 * @param {Object} data - 配置数据
 * @param {String} data.configKey - 配置键
 * @param {String} data.configValue - 配置值
 * @param {String} [data.description] - 配置描述
 * @returns {Promise}
 */
export const saveOrUpdateConfig = (data) => {
  return request.post('/site-config/admin', data)
}

/**
 * 批量更新配置
 * @param {Array} dataList - 配置数据列表
 * @returns {Promise}
 */
export const batchUpdateConfigs = (dataList) => {
  return request.put('/site-config/admin/batch', dataList)
}

/**
 * 删除配置
 * @param {Number} id - 配置ID
 * @returns {Promise}
 */
export const deleteConfig = (id) => {
  return request.delete(`/site-config/admin/${id}`)
}
