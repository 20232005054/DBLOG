import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useConfigStore = defineStore('config', () => {
  // 网站配置
  const siteConfig = ref({
    siteName: '我的博客',
    siteDescription: '记录生活，分享技术',
    welcomeMessage: '欢迎来到我的博客',
    motto: '代码改变世界',
    backgroundImage: '',
    backgroundMusic: '',
    theme: 'light'
  })
  
  // 更新网站配置
  function updateConfig(config) {
    siteConfig.value = { ...siteConfig.value, ...config }
  }
  
  // 设置网站配置
  function setConfig(config) {
    siteConfig.value = config
  }
  
  return {
    siteConfig,
    updateConfig,
    setConfig
  }
})
