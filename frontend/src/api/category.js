import request from '@/utils/request'

/**
 * 获取分类列表
 */
export function getCategoryList() {
  return request({
    url: '/categories',
    method: 'get'
  })
}

/**
 * 获取分类详情
 */
export function getCategoryDetail(id) {
  return request({
    url: `/categories/${id}`,
    method: 'get'
  })
}

/**
 * 创建分类（管理员）
 */
export function createCategory(data) {
  return request({
    url: '/categories/admin',
    method: 'post',
    data
  })
}

/**
 * 更新分类（管理员）
 */
export function updateCategory(id, data) {
  return request({
    url: `/categories/admin/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除分类（管理员）
 */
export function deleteCategory(id) {
  return request({
    url: `/categories/admin/${id}`,
    method: 'delete'
  })
}
