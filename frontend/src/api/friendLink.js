import request from '@/utils/request'

/**
 * 获取友情链接列表（前台）
 */
export function getFriendLinkList() {
  return request({
    url: '/friendLinks',
    method: 'get'
  })
}

/**
 * 获取友情链接列表（管理员）
 */
export function getFriendLinkListAdmin(params) {
  return request({
    url: '/friendLinks/admin',
    method: 'get',
    params
  })
}

/**
 * 创建友情链接（管理员）
 */
export function createFriendLink(data) {
  return request({
    url: '/friendLinks/admin',
    method: 'post',
    data
  })
}

/**
 * 更新友情链接（管理员）
 */
export function updateFriendLink(id, data) {
  return request({
    url: `/friendLinks/admin/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除友情链接（管理员）
 */
export function deleteFriendLink(id) {
  return request({
    url: `/friendLinks/admin/${id}`,
    method: 'delete'
  })
}
