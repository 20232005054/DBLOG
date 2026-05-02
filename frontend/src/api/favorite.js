import request from '@/utils/request'

/**
 * 收藏文章
 */
export function favoriteArticle(articleId) {
  return request({
    url: `/favorites/${articleId}`,
    method: 'post'
  })
}

/**
 * 收藏文章（别名）
 */
export function addFavorite(articleId) {
  return request({
    url: `/favorites/${articleId}`,
    method: 'post'
  })
}

/**
 * 取消收藏
 */
export function unfavoriteArticle(articleId) {
  return request({
    url: `/favorites/${articleId}`,
    method: 'delete'
  })
}

/**
 * 取消收藏（别名）
 */
export function removeFavorite(articleId) {
  return request({
    url: `/favorites/${articleId}`,
    method: 'delete'
  })
}

/**
 * 检查收藏状态
 */
export function checkFavoriteStatus(articleId) {
  return request({
    url: `/favorites/${articleId}/status`,
    method: 'get'
  })
}

/**
 * 我的收藏列表
 */
export function getMyFavorites(params) {
  return request({
    url: '/favorites/my',
    method: 'get',
    params
  })
}
