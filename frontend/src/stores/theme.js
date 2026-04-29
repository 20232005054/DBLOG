import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getStorage, setStorage } from '@/utils/storage'

export const useThemeStore = defineStore('theme', () => {
  // 主题模式：light / dark
  const mode = ref(getStorage('theme_mode') || 'light')
  
  // 是否是暗黑模式
  const isDark = ref(mode.value === 'dark')
  
  // 切换主题
  function toggleTheme() {
    mode.value = mode.value === 'light' ? 'dark' : 'light'
    isDark.value = mode.value === 'dark'
    setStorage('theme_mode', mode.value)
    
    // 更新 HTML 类名
    if (isDark.value) {
      document.documentElement.classList.add('dark')
    } else {
      document.documentElement.classList.remove('dark')
    }
  }
  
  // 设置主题
  function setTheme(themeMode) {
    mode.value = themeMode
    isDark.value = themeMode === 'dark'
    setStorage('theme_mode', themeMode)
    
    // 更新 HTML 类名
    if (isDark.value) {
      document.documentElement.classList.add('dark')
    } else {
      document.documentElement.classList.remove('dark')
    }
  }
  
  // 初始化主题
  function initTheme() {
    if (isDark.value) {
      document.documentElement.classList.add('dark')
    }
  }
  
  return {
    mode,
    isDark,
    toggleTheme,
    setTheme,
    initTheme
  }
})
