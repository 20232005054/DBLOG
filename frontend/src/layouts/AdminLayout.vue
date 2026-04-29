<template>
  <div class="admin-layout">
    <el-container>
      <!-- 侧边栏 -->
      <el-aside :width="isCollapse ? '64px' : '200px'" class="admin-aside">
        <div class="logo-container">
          <h2 v-if="!isCollapse">博客管理</h2>
          <span v-else>博</span>
        </div>

        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :unique-opened="true"
          router
        >
          <el-menu-item index="/admin/dashboard">
            <el-icon><DataAnalysis /></el-icon>
            <template #title>仪表盘</template>
          </el-menu-item>

          <el-sub-menu index="article">
            <template #title>
              <el-icon><Document /></el-icon>
              <span>文章管理</span>
            </template>
            <el-menu-item index="/admin/article/list">文章列表</el-menu-item>
            <el-menu-item index="/admin/article/create">创建文章</el-menu-item>
          </el-sub-menu>

          <el-menu-item index="/admin/category">
            <el-icon><Folder /></el-icon>
            <template #title>分类管理</template>
          </el-menu-item>

          <el-menu-item index="/admin/tag">
            <el-icon><PriceTag /></el-icon>
            <template #title>标签管理</template>
          </el-menu-item>

          <el-menu-item index="/admin/comment">
            <el-icon><ChatDotRound /></el-icon>
            <template #title>评论管理</template>
          </el-menu-item>

          <el-menu-item index="/admin/message">
            <el-icon><Message /></el-icon>
            <template #title>留言管理</template>
          </el-menu-item>

          <el-menu-item index="/admin/friendLink">
            <el-icon><Link /></el-icon>
            <template #title>友情链接</template>
          </el-menu-item>

          <el-menu-item index="/admin/config">
            <el-icon><Setting /></el-icon>
            <template #title>网站配置</template>
          </el-menu-item>

          <el-menu-item index="/admin/user">
            <el-icon><User /></el-icon>
            <template #title>用户管理</template>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <!-- 主内容区 -->
      <el-container>
        <!-- 顶部栏 -->
        <el-header class="admin-header">
          <div class="header-left">
            <el-button
              :icon="isCollapse ? 'Expand' : 'Fold'"
              circle
              @click="toggleCollapse"
            />
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/admin' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
                {{ item.title }}
              </el-breadcrumb-item>
            </el-breadcrumb>
          </div>

          <div class="header-right">
            <!-- 主题切换 -->
            <el-button
              :icon="themeStore.isDark ? 'Sunny' : 'Moon'"
              circle
              @click="themeStore.toggleTheme"
            />

            <!-- 返回前台 -->
            <el-button @click="$router.push('/')">
              <el-icon><HomeFilled /></el-icon>
              返回前台
            </el-button>

            <!-- 用户信息 -->
            <el-dropdown @command="handleCommand">
              <div class="user-info">
                <el-avatar :size="32">{{ userStore.userInfo?.nickname?.charAt(0) }}</el-avatar>
                <span class="username">{{ userStore.userInfo?.nickname }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>

        <!-- 主内容 -->
        <el-main class="admin-main">
          <router-view v-slot="{ Component }">
            <transition name="fade" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useThemeStore } from '@/stores/theme'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  DataAnalysis,
  Document,
  Folder,
  PriceTag,
  ChatDotRound,
  Message,
  Link,
  Setting,
  User,
  HomeFilled
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const themeStore = useThemeStore()

const isCollapse = ref(false)
const activeMenu = computed(() => route.path)

// 面包屑导航
const breadcrumbs = computed(() => {
  const matched = route.matched.filter(item => item.meta && item.meta.title)
  return matched.map(item => ({
    path: item.path,
    title: item.meta.title
  }))
})

// 切换侧边栏折叠
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

// 下拉菜单命令
const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'logout':
      handleLogout()
      break
  }
}

// 退出登录
const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    ElMessage.success('退出成功')
    router.push('/login')
  }).catch(() => {})
}

// 监听路由变化，自动展开对应菜单
watch(() => route.path, () => {
  // 可以在这里添加自动展开逻辑
})
</script>

<style scoped lang="scss">
.admin-layout {
  height: 100vh;
  overflow: hidden;

  .el-container {
    height: 100%;
  }

  .admin-aside {
    background-color: #001529;
    transition: width 0.3s;

    .logo-container {
      height: 60px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      font-size: 20px;
      font-weight: bold;
      border-bottom: 1px solid rgba(255, 255, 255, 0.1);

      h2 {
        margin: 0;
      }
    }

    :deep(.el-menu) {
      border-right: none;
      background-color: #001529;

      .el-menu-item,
      .el-sub-menu__title {
        color: rgba(255, 255, 255, 0.65);

        &:hover {
          background-color: rgba(255, 255, 255, 0.08);
          color: #fff;
        }

        &.is-active {
          background-color: #1890ff;
          color: #fff;
        }
      }

      .el-sub-menu {
        .el-menu-item {
          background-color: #000c17;

          &:hover {
            background-color: rgba(255, 255, 255, 0.08);
          }

          &.is-active {
            background-color: #1890ff;
          }
        }
      }
    }
  }

  .admin-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    background-color: #fff;
    border-bottom: 1px solid #f0f0f0;
    padding: 0 20px;

    .header-left {
      display: flex;
      align-items: center;
      gap: 20px;
    }

    .header-right {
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

  .admin-main {
    background-color: #f0f2f5;
    overflow-y: auto;
  }
}

// 页面切换动画
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

// 暗黑模式
:global(.dark) .admin-layout {
  .admin-header {
    background-color: #2d2d2d;
    border-bottom-color: #3a3a3a;

    .user-info .username {
      color: #e0e0e0;
    }
  }

  .admin-main {
    background-color: #1e1e1e;
  }
}
</style>
