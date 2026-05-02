import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getToken, setToken, removeToken, getUserInfo as getStoredUserInfo, setUserInfo, clearAuth } from '@/utils/auth'
import { login as loginApi, logout as logoutApi } from '@/api/auth'
import { getUserInfo as getUserInfoApi } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref(getToken())
  const userInfo = ref(getStoredUserInfo())
  
  // 计算属性
  const isLogin = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')
  
  // 登录
  async function login(loginForm) {
    try {
      const res = await loginApi(loginForm)
      
      // 保存 token 和用户信息
      token.value = res.token
      userInfo.value = res.user
      
      setToken(res.token)
      setUserInfo(res.user)
      
      return res
    } catch (error) {
      throw error
    }
  }
  
  // 登出
  async function logout() {
    try {
      await logoutApi()
    } catch (error) {
      console.error('登出接口调用失败：', error)
    } finally {
      // 无论接口是否成功，都清除本地数据
      token.value = ''
      userInfo.value = null
      clearAuth()
    }
  }
  
  // 获取用户信息
  async function getUserInfo() {
    try {
      const user = await getUserInfoApi()
      userInfo.value = user
      setUserInfo(user)
      return user
    } catch (error) {
      throw error
    }
  }
  
  // 更新用户信息
  function updateUserInfo(user) {
    userInfo.value = user
    setUserInfo(user)
  }
  
  return {
    token,
    userInfo,
    isLogin,
    isAdmin,
    login,
    logout,
    getUserInfo,
    updateUserInfo
  }
})
