import request from '@/utils/request'

/**
 * 分页查询留言列表
 */
export function getMessageList(params) {
  return request({
    url: '/messages',
    method: 'get',
    params
  })
}

/**
 * 发表留言
 */
export function createMessage(data) {
  return request({
    url: '/messages',
    method: 'post',
    data
  })
}

/**
 * 删除留言
 */
export function deleteMessage(id) {
  return request({
    url: `/messages/${id}`,
    method: 'delete'
  })
}

/**
 * 分页查询留言列表（管理员）
 */
export function getMessageListAdmin(params) {
  return request({
    url: '/messages/admin',
    method: 'get',
    params
  })
}

/**
 * 审核留言（管理员）
 */
export function reviewMessage(id, data) {
  return request({
    url: `/messages/admin/${id}/review`,
    method: 'put',
    data
  })
}

/**
 * 删除留言（管理员）
 */
export function deleteMessageAdmin(id) {
  return request({
    url: `/messages/admin/${id}`,
    method: 'delete'
  })
}
