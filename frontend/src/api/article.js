import request from '@/utils/request'

/**
 * 分页查询文章列表（前台）
 */
export function getArticleList(params) {
  return request({
    url: '/articles',
    method: 'get',
    params
  })
}

/**
 * 获取文章详情
 */
export function getArticleDetail(id) {
  return request({
    url: `/articles/${id}`,
    method: 'get'
  })
}

/**
 * 文章点赞
 */
export function likeArticle(id) {
  return request({
    url: `/articles/${id}/like`,
    method: 'post'
  })
}

/**
 * 取消点赞
 */
export function unlikeArticle(id) {
  return request({
    url: `/articles/${id}/like`,
    method: 'delete'
  })
}

/**
 * 文章归档
 */
export function getArchive() {
  return request({
    url: '/articles/archive',
    method: 'get'
  })
}

/**
 * 热门文章
 */
export function getHotArticles(params) {
  return request({
    url: '/articles/hot',
    method: 'get',
    params
  })
}

/**
 * 分页查询文章列表（后台管理）
 */
export function getArticleListAdmin(params) {
  return request({
    url: '/articles/admin',
    method: 'get',
    params
  })
}

/**
 * 创建文章（管理员）
 */
export function createArticle(data) {
  return request({
    url: '/articles/admin',
    method: 'post',
    data
  })
}

/**
 * 更新文章（管理员）
 */
export function updateArticle(id, data) {
  return request({
    url: `/articles/admin/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除文章（管理员）
 */
export function deleteArticle(id) {
  return request({
    url: `/articles/admin/${id}`,
    method: 'delete'
  })
}

/**
 * 获取文章详情（管理员）
 */
export function getArticleById(id) {
  return request({
    url: `/articles/admin/${id}`,
    method: 'get'
  })
}

/**
 * 更新文章状态（管理员）
 */
export function updateArticleStatus(id, status) {
  return request({
    url: `/articles/admin/${id}/status`,
    method: 'put',
    data: { status }
  })
}

/**
 * 检查文章点赞状态
 */
export function checkLikeStatus(id) {
  return request({
    url: `/articles/${id}/like/status`,
    method: 'get'
  })
}
