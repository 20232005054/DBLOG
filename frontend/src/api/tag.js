import request from '@/utils/request'

/**
 * 获取标签列表
 */
export function getTagList() {
  return request({
    url: '/tags',
    method: 'get'
  })
}

/**
 * 获取标签详情
 */
export function getTagDetail(id) {
  return request({
    url: `/tags/${id}`,
    method: 'get'
  })
}

/**
 * 创建标签（管理员）
 */
export function createTag(data) {
  return request({
    url: '/tags/admin',
    method: 'post',
    data
  })
}

/**
 * 更新标签（管理员）
 */
export function updateTag(id, data) {
  return request({
    url: `/tags/admin/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除标签（管理员）
 */
export function deleteTag(id) {
  return request({
    url: `/tags/admin/${id}`,
    method: 'delete'
  })
}
