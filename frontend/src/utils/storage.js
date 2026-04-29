/**
 * 本地存储工具类
 */

/**
 * 设置 localStorage
 */
export function setStorage(key, value) {
  try {
    localStorage.setItem(key, JSON.stringify(value))
  } catch (error) {
    console.error('设置 localStorage 失败：', error)
  }
}

/**
 * 获取 localStorage
 */
export function getStorage(key) {
  try {
    const value = localStorage.getItem(key)
    return value ? JSON.parse(value) : null
  } catch (error) {
    console.error('获取 localStorage 失败：', error)
    return null
  }
}

/**
 * 移除 localStorage
 */
export function removeStorage(key) {
  try {
    localStorage.removeItem(key)
  } catch (error) {
    console.error('移除 localStorage 失败：', error)
  }
}

/**
 * 清空 localStorage
 */
export function clearStorage() {
  try {
    localStorage.clear()
  } catch (error) {
    console.error('清空 localStorage 失败：', error)
  }
}

/**
 * 设置 sessionStorage
 */
export function setSessionStorage(key, value) {
  try {
    sessionStorage.setItem(key, JSON.stringify(value))
  } catch (error) {
    console.error('设置 sessionStorage 失败：', error)
  }
}

/**
 * 获取 sessionStorage
 */
export function getSessionStorage(key) {
  try {
    const value = sessionStorage.getItem(key)
    return value ? JSON.parse(value) : null
  } catch (error) {
    console.error('获取 sessionStorage 失败：', error)
    return null
  }
}

/**
 * 移除 sessionStorage
 */
export function removeSessionStorage(key) {
  try {
    sessionStorage.removeItem(key)
  } catch (error) {
    console.error('移除 sessionStorage 失败：', error)
  }
}

/**
 * 清空 sessionStorage
 */
export function clearSessionStorage() {
  try {
    sessionStorage.clear()
  } catch (error) {
    console.error('清空 sessionStorage 失败：', error)
  }
}
