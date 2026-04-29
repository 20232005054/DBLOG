<template>
  <div class="default-layout">
    <!-- 顶部导航 -->
    <Header />

    <!-- 主内容区 -->
    <main class="main-content">
      <div class="content-container">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </main>

    <!-- 底部 -->
    <Footer />

    <!-- 回到顶部按钮 -->
    <el-backtop :right="40" :bottom="40" />
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import Header from '@/components/common/Header.vue'
import Footer from '@/components/common/Footer.vue'
import { getSiteConfigMap } from '@/api/siteConfig'
import { useConfigStore } from '@/stores/config'

const configStore = useConfigStore()

// 加载网站配置
onMounted(async () => {
  try {
    const config = await getSiteConfigMap()
    if (config) {
      configStore.setConfig(config)
    }
  } catch (error) {
    console.error('加载网站配置失败：', error)
  }
})
</script>

<style scoped lang="scss">
.default-layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;

  .main-content {
    flex: 1;
    padding: 30px 0;

    .content-container {
      max-width: 1200px;
      margin: 0 auto;
      padding: 0 20px;
    }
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
:global(.dark) .default-layout {
  background-color: #1e1e1e;
}
</style>
