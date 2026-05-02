import request from '@/utils/request'

/**
 * 获取当前用户信息
 * @returns {Promise}
 */
export const getUserInfo = () => {
  return request.get('/users/me')
}

/**
 * 分页查询用户列表（管理员）
 * @param {Object} params - 查询参数
 * @param {Number} params.current - 页码
 * @param {Number} params.size - 每页数量
 * @param {String} [params.username] - 用户名（模糊搜索）
 * @param {String} [params.nickname] - 昵称（模糊搜索）
 * @param {String} [params.role] - 角色
 * @returns {Promise}
 */
export const getUserListAdmin = (params) => {
  return request.get('/users/admin', { params })
}

/**
 * 查询用户详情（管理员）
 * @param {Number} id - 用户ID
 * @returns {Promise}
 */
export const getUserDetail = (id) => {
  return request.get(`/users/admin/${id}`)
}

/**
 * 创建用户（管理员）
 * @param {Object} data - 用户数据
 * @param {String} data.username - 用户名
 * @param {String} data.password - 密码
 * @param {String} data.nickname - 昵称
 * @param {String} [data.email] - 邮箱
 * @param {String} [data.role] - 角色
 * @returns {Promise}
 */
export const createUser = (data) => {
  return request.post('/users/admin', data)
}

/**
 * 更新用户信息（管理员）
 * @param {Number} id - 用户ID
 * @param {Object} data - 用户数据
 * @param {String} data.nickname - 昵称
 * @param {String} [data.email] - 邮箱
 * @param {String} [data.role] - 角色
 * @returns {Promise}
 */
export const updateUser = (id, data) => {
  return request.put(`/users/admin/${id}`, data)
}

/**
 * 删除用户（管理员）
 * @param {Number} id - 用户ID
 * @returns {Promise}
 */
export const deleteUser = (id) => {
  return request.delete(`/users/admin/${id}`)
}

/**
 * 重置用户密码（管理员）
 * @param {Number} id - 用户ID
 * @param {String} newPassword - 新密码
 * @returns {Promise}
 */
export const resetUserPassword = (id, newPassword) => {
  return request.put(`/users/admin/${id}/password`, null, {
    params: { newPassword }
  })
}

/**
 * 修改个人信息
 * @param {Object} data - 用户数据
 * @param {String} data.nickname - 昵称
 * @param {String} [data.email] - 邮箱
 * @param {String} [data.bio] - 个人简介
 * @returns {Promise}
 */
export const updateUserInfo = (data) => {
  return request.put('/users/me', data)
}

/**
 * 修改个人密码
 * @param {Object} data - 密码数据
 * @param {String} data.oldPassword - 原密码
 * @param {String} data.newPassword - 新密码
 * @returns {Promise}
 */
export const updatePassword = (data) => {
  return request.put('/users/me/password', data)
}
