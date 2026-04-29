<template>
  <header class="app-header">
    <div class="header-container">
      <!-- Logo -->
      <div class="logo" @click="$router.push('/')">
        <h1>{{ siteConfig.siteName || '个人博客' }}</h1>
      </div>

      <!-- 导航菜单 -->
      <nav class="nav-menu">
        <router-link to="/" class="nav-item">首页</router-link>
        <router-link to="/articles" class="nav-item">文章</router-link>
        <router-link to="/archive" class="nav-item">归档</router-link>
        <router-link to="/category" class="nav-item">分类</router-link>
        <router-link to="/tag" class="nav-item">标签</router-link>
        <router-link to="/message" class="nav-item">留言板</router-link>
        <router-link to="/about" class="nav-item">关于</router-link>
      </nav>

      <!-- 右侧操作区 -->
      <div class="header-actions">
        <!-- 主题切换 -->
        <el-button
          :icon="themeStore.isDark ? 'Sunny' : 'Moon'"
          circle
          @click="themeStore.toggleTheme"
        />

        <!-- 用户信息 -->
        <template v-if="userStore.isLogin">
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32">{{ userStore.userInfo?.nickname?.charAt(0) }}</el-avatar>
              <span class="username">{{ userStore.userInfo?.nickname }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="favorites">我的收藏</el-dropdown-item>
                <el-dropdown-item command="admin" v-if="userStore.isAdmin" divided>
                  后台管理
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button type="primary" @click="$router.push('/login')">登录</el-button>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useThemeStore } from '@/stores/theme'
import { useConfigStore } from '@/stores/config'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const themeStore = useThemeStore()
const configStore = useConfigStore()

const siteConfig = configStore.siteConfig

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'favorites':
      router.push('/favorites')
      break
    case 'admin':
      router.push('/admin')
      break
    case 'logout':
      handleLogout()
      break
  }
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    ElMessage.success('退出成功')
    router.push('/')
  }).catch(() => {})
}
</script>

<style scoped lang="scss">
.app-header {
  position: sticky;
  top: 0;
  z-index: 1000;
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

  .header-container {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 20px;
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .logo {
    cursor: pointer;
    
    h1 {
      margin: 0;
      font-size: 24px;
      font-weight: bold;
      color: #409EFF;
    }
  }

  .nav-menu {
    display: flex;
    gap: 30px;

    .nav-item {
      color: #606266;
      text-decoration: none;
      font-size: 16px;
      transition: color 0.3s;

      &:hover,
      &.router-link-active {
        color: #409EFF;
      }
    }
  }

  .header-actions {
    display: flex;
    align-items: center;
    gap: 15px;

    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;

      .username {
        font-size: 14px;
        color: #606266;
      }
    }
  }
}

// 暗黑模式
:global(.dark) .app-header {
  background-color: #2d2d2d;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);

  .logo h1 {
    color: #409EFF;
  }

  .nav-menu .nav-item {
    color: #e0e0e0;

    &:hover,
    &.router-link-active {
      color: #409EFF;
    }
  }

  .user-info .username {
    color: #e0e0e0;
  }
}

// 响应式
@media (max-width: 768px) {
  .app-header {
    .nav-menu {
      display: none;
    }
  }
}
</style>
