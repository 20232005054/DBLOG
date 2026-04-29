import request from '@/utils/request'

/**
 * 获取网站配置（Map格式）
 */
export function getSiteConfigMap() {
  return request({
    url: '/siteConfig/map',
    method: 'get'
  })
}

/**
 * 获取网站配置列表
 */
export function getSiteConfigList() {
  return request({
    url: '/siteConfig/admin',
    method: 'get'
  })
}

/**
 * 获取单个配置
 */
export function getSiteConfig(key) {
  return request({
    url: `/siteConfig/admin/${key}`,
    method: 'get'
  })
}

/**
 * 保存或更新配置
 */
export function saveSiteConfig(data) {
  return request({
    url: '/siteConfig/admin',
    method: 'post',
    data
  })
}

/**
 * 批量更新配置
 */
export function batchUpdateSiteConfig(data) {
  return request({
    url: '/siteConfig/admin/batch',
    method: 'put',
    data
  })
}

/**
 * 删除配置
 */
export function deleteSiteConfig(key) {
  return request({
    url: `/siteConfig/admin/${key}`,
    method: 'delete'
  })
}
