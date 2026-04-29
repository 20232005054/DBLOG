import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getToken, setToken, removeToken, getUserInfo, setUserInfo, clearAuth } from '@/utils/auth'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref(getToken())
  const userInfo = ref(getUserInfo())
  
  // 是否登录
  const isLogin = ref(!!token.value)
  
  // 是否是管理员
  const isAdmin = ref(userInfo.value?.role === 'ADMIN')
  
  // 登录
  function login(tokenValue, user) {
    token.value = tokenValue
    userInfo.value = user
    isLogin.value = true
    isAdmin.value = user.role === 'ADMIN'
    
    setToken(tokenValue)
    setUserInfo(user)
  }
  
  // 登出
  function logout() {
    token.value = ''
    userInfo.value = null
    isLogin.value = false
    isAdmin.value = false
    
    clearAuth()
  }
  
  // 更新用户信息
  function updateUserInfo(user) {
    userInfo.value = user
    isAdmin.value = user.role === 'ADMIN'
    setUserInfo(user)
  }
  
  return {
    token,
    userInfo,
    isLogin,
    isAdmin,
    login,
    logout,
    updateUserInfo
  }
})
