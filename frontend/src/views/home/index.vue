<template>
  <div class="home-page">
    <el-container>
      <el-header>
        <h1>个人博客系统</h1>
      </el-header>
      <el-main>
        <el-card>
          <h2>欢迎来到个人博客系统</h2>
          <p>前端项目框架搭建完成！</p>
          <el-space>
            <el-button type="primary" @click="$router.push('/login')">登录</el-button>
            <el-button @click="$router.push('/register')">注册</el-button>
            <el-button @click="toggleTheme">切换主题</el-button>
          </el-space>
        </el-card>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { useThemeStore } from '@/stores/theme'

const themeStore = useThemeStore()

const toggleTheme = () => {
  themeStore.toggleTheme()
}
</script>

<style scoped lang="scss">
.home-page {
  width: 100%;
  min-height: 100vh;
  
  .el-header {
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: #409EFF;
    color: white;
  }
  
  .el-main {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 40px;
    
    .el-card {
      width: 600px;
      text-align: center;
      
      h2 {
        margin-bottom: 20px;
      }
      
      p {
        margin-bottom: 30px;
        color: #666;
      }
    }
  }
}
</style>
