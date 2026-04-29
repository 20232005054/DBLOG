import request from '@/utils/request'

/**
 * 分页查询评论列表
 */
export function getCommentList(params) {
  return request({
    url: '/comments',
    method: 'get',
    params
  })
}

/**
 * 发表评论
 */
export function createComment(data) {
  return request({
    url: '/comments',
    method: 'post',
    data
  })
}

/**
 * 删除评论
 */
export function deleteComment(id) {
  return request({
    url: `/comments/${id}`,
    method: 'delete'
  })
}

/**
 * 分页查询评论列表（管理员）
 */
export function getCommentListAdmin(params) {
  return request({
    url: '/comments/admin',
    method: 'get',
    params
  })
}

/**
 * 审核评论（管理员）
 */
export function reviewComment(id, data) {
  return request({
    url: `/comments/admin/${id}/review`,
    method: 'put',
    data
  })
}

/**
 * 删除评论（管理员）
 */
export function deleteCommentAdmin(id) {
  return request({
    url: `/comments/admin/${id}`,
    method: 'delete'
  })
}
