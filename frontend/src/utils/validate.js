/**
 * 表单验证工具
 */

/**
 * 验证邮箱
 */
export function validateEmail(rule, value, callback) {
  if (!value) {
    callback()
    return
  }
  const reg = /^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]+)+$/
  if (reg.test(value)) {
    callback()
  } else {
    callback(new Error('请输入正确的邮箱格式'))
  }
}

/**
 * 验证手机号
 */
export function validatePhone(rule, value, callback) {
  if (!value) {
    callback()
    return
  }
  const reg = /^1[3-9]\d{9}$/
  if (reg.test(value)) {
    callback()
  } else {
    callback(new Error('请输入正确的手机号'))
  }
}

/**
 * 验证URL
 */
export function validateUrl(rule, value, callback) {
  if (!value) {
    callback()
    return
  }
  const reg = /^(https?:\/\/)?([\da-z.-]+)\.([a-z.]{2,6})([/\w .-]*)*\/?$/
  if (reg.test(value)) {
    callback()
  } else {
    callback(new Error('请输入正确的URL格式'))
  }
}

/**
 * 验证用户名（4-20位字母数字下划线）
 */
export function validateUsername(rule, value, callback) {
  if (!value) {
    callback()
    return
  }
  const reg = /^[a-zA-Z0-9_]{4,20}$/
  if (reg.test(value)) {
    callback()
  } else {
    callback(new Error('用户名为4-20位字母、数字或下划线'))
  }
}

/**
 * 验证密码（6-20位）
 */
export function validatePassword(rule, value, callback) {
  if (!value) {
    callback()
    return
  }
  if (value.length >= 6 && value.length <= 20) {
    callback()
  } else {
    callback(new Error('密码长度为6-20个字符'))
  }
}

/**
 * 验证是否为空
 */
export function validateRequired(value) {
  if (typeof value === 'string') {
    return value.trim() !== ''
  }
  if (Array.isArray(value)) {
    return value.length > 0
  }
  return value !== null && value !== undefined
}
