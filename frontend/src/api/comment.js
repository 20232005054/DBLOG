import request from '@/utils/request'

/**
 * 分页查询评论列表（按文章）
 * @param {Number} articleId - 文章ID
 * @param {Object} params - 查询参数
 * @param {Number} params.current - 页码
 * @param {Number} params.size - 每页数量
 * @returns {Promise}
 */
export const getCommentList = (articleId, params) => {
  return request.get(`/comments/article/${articleId}`, { params })
}

/**
 * 管理员分页查询所有评论
 * @param {Object} params - 查询参数
 * @param {Number} params.current - 页码
 * @param {Number} params.size - 每页数量
 * @param {Number} [params.articleId] - 文章ID（可选）
 * @param {String} [params.keyword] - 关键词（可选）
 * @returns {Promise}
 */
export const getCommentListAdmin = (params) => {
  return request.get('/comments/admin', { params })
}

/**
 * 删除评论
 * @param {Number} id - 评论ID
 * @returns {Promise}
 */
export const deleteComment = (id) => {
  return request.delete(`/comments/admin/${id}`)
}

