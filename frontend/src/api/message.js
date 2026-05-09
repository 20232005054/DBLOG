import request from '@/utils/request'

/**
 * 分页查询留言列表
 * @param {Object} params - 查询参数
 * @param {Number} params.current - 页码
 * @param {Number} params.size - 每页数量
 * @returns {Promise}
 */
export const getMessageList = (params) => {
  return request.get('/messages', { params })
}

/**
 * 发表留言
 * @param {Object} data - 留言数据
 * @param {String} data.content - 留言内容
 * @param {Number} data.parentId - 父留言ID（回复时使用）
 * @returns {Promise}
 */
export const createMessage = (data) => {
  return request.post('/messages', data)
}

/**
 * 删除留言
 * @param {Number} id - 留言ID
 * @returns {Promise}
 */
export const deleteMessage = (id) => {
  return request.delete(`/messages/admin/${id}`)
}
