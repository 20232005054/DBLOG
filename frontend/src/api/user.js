import request from '@/utils/request'

/**
 * 获取当前用户信息
 */
export function getUserInfo() {
  return request({
    url: '/users/me',
    method: 'get'
  })
}

/**
 * 更新当前用户信息
 */
export function updateUserInfo(data) {
  return request({
    url: '/users/me',
    method: 'put',
    data
  })
}

/**
 * 修改密码
 */
export function changePassword(data) {
  return request({
    url: '/users/me/password',
    method: 'put',
    data
  })
}

/**
 * 分页查询用户列表（管理员）
 */
export function getUserList(params) {
  return request({
    url: '/users/admin',
    method: 'get',
    params
  })
}

/**
 * 创建用户（管理员）
 */
export function createUser(data) {
  return request({
    url: '/users/admin',
    method: 'post',
    data
  })
}

/**
 * 更新用户（管理员）
 */
export function updateUser(id, data) {
  return request({
    url: `/users/admin/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除用户（管理员）
 */
export function deleteUser(id) {
  return request({
    url: `/users/admin/${id}`,
    method: 'delete'
  })
}

/**
 * 重置用户密码（管理员）
 */
export function resetPassword(id, data) {
  return request({
    url: `/users/admin/${id}/password`,
    method: 'put',
    data
  })
}
