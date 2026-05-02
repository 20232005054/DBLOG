/**
 * 颜色工具函数
 */

/**
 * 将 HEX 颜色转换为 RGB
 * @param {string} hex - HEX 颜色值，如 #409EFF
 * @returns {object} RGB 对象 {r, g, b}
 */
export function hexToRgb(hex) {
  // 移除 # 号
  hex = hex.replace('#', '')
  
  // 处理简写形式 #RGB -> #RRGGBB
  if (hex.length === 3) {
    hex = hex.split('').map(char => char + char).join('')
  }
  
  const r = parseInt(hex.substring(0, 2), 16)
  const g = parseInt(hex.substring(2, 4), 16)
  const b = parseInt(hex.substring(4, 6), 16)
  
  return { r, g, b }
}

/**
 * 计算颜色亮度（使用 YIQ 公式）
 * @param {string} hexColor - HEX 颜色值
 * @returns {number} 亮度值 (0-255)
 */
export function getColorBrightness(hexColor) {
  if (!hexColor || typeof hexColor !== 'string') {
    return 128 // 默认中等亮度
  }
  
  try {
    const rgb = hexToRgb(hexColor)
    // YIQ 公式：根据人眼对不同颜色的敏感度加权
    return (rgb.r * 299 + rgb.g * 587 + rgb.b * 114) / 1000
  } catch (error) {
    console.error('计算颜色亮度失败：', error)
    return 128
  }
}

/**
 * 根据背景色自动选择对比色（黑色或白色）
 * @param {string} backgroundColor - 背景色 HEX 值
 * @returns {string} 对比色 HEX 值（#000000 或 #FFFFFF）
 */
export function getContrastColor(backgroundColor) {
  if (!backgroundColor) {
    return '#000000'
  }
  
  const brightness = getColorBrightness(backgroundColor)
  
  // 亮度大于 128 使用黑色，否则使用白色
  // 这个阈值可以根据实际效果调整（128 是中间值）
  return brightness > 128 ? '#000000' : '#FFFFFF'
}

/**
 * 加深颜色
 * @param {string} hexColor - HEX 颜色值
 * @param {number} percent - 加深百分比 (0-100)
 * @returns {string} 加深后的 HEX 颜色值
 */
export function darkenColor(hexColor, percent) {
  if (!hexColor) {
    return '#000000'
  }
  
  try {
    const rgb = hexToRgb(hexColor)
    const factor = 1 - percent / 100
    
    const r = Math.max(0, Math.floor(rgb.r * factor))
    const g = Math.max(0, Math.floor(rgb.g * factor))
    const b = Math.max(0, Math.floor(rgb.b * factor))
    
    return `#${r.toString(16).padStart(2, '0')}${g.toString(16).padStart(2, '0')}${b.toString(16).padStart(2, '0')}`
  } catch (error) {
    console.error('加深颜色失败：', error)
    return hexColor
  }
}

/**
 * 变浅颜色
 * @param {string} hexColor - HEX 颜色值
 * @param {number} percent - 变浅百分比 (0-100)
 * @returns {string} 变浅后的 HEX 颜色值
 */
export function lightenColor(hexColor, percent) {
  if (!hexColor) {
    return '#FFFFFF'
  }
  
  try {
    const rgb = hexToRgb(hexColor)
    const factor = percent / 100
    
    const r = Math.min(255, Math.floor(rgb.r + (255 - rgb.r) * factor))
    const g = Math.min(255, Math.floor(rgb.g + (255 - rgb.g) * factor))
    const b = Math.min(255, Math.floor(rgb.b + (255 - rgb.b) * factor))
    
    return `#${r.toString(16).padStart(2, '0')}${g.toString(16).padStart(2, '0')}${b.toString(16).padStart(2, '0')}`
  } catch (error) {
    console.error('变浅颜色失败：', error)
    return hexColor
  }
}

/**
 * 验证是否为有效的 HEX 颜色
 * @param {string} color - 颜色值
 * @returns {boolean} 是否有效
 */
export function isValidHexColor(color) {
  if (!color || typeof color !== 'string') {
    return false
  }
  
  // 匹配 #RGB 或 #RRGGBB 格式
  return /^#([0-9A-Fa-f]{3}|[0-9A-Fa-f]{6})$/.test(color)
}

/**
 * 标准化 HEX 颜色（转换为大写，补全 # 号）
 * @param {string} color - 颜色值
 * @returns {string} 标准化后的颜色值
 */
export function normalizeHexColor(color) {
  if (!color) {
    return '#409EFF'
  }
  
  // 移除空格
  color = color.trim()
  
  // 补全 # 号
  if (!color.startsWith('#')) {
    color = '#' + color
  }
  
  // 转换为大写
  return color.toUpperCase()
}
