import request from '@/utils/request'

/**
 * 获取网站统计数据
 */
export function getStatistics() {
  return request({
    url: '/statistics',
    method: 'get'
  })
}

/**
 * 获取文章统计
 */
export function getArticleStatistics() {
  return request({
    url: '/statistics/articles',
    method: 'get'
  })
}

/**
 * 获取分类统计
 */
export function getCategoryStatistics() {
  return request({
    url: '/statistics/categories',
    method: 'get'
  })
}

/**
 * 获取标签统计
 */
export function getTagStatistics() {
  return request({
    url: '/statistics/tags',
    method: 'get'
  })
}

/**
 * 获取评论统计
 */
export function getCommentStatistics() {
  return request({
    url: '/statistics/comments',
    method: 'get'
  })
}
