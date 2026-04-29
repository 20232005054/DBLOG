<template>
  <div class="blank-layout">
    <router-view v-slot="{ Component }">
      <transition name="fade" mode="out-in">
        <component :is="Component" />
      </transition>
    </router-view>
  </div>
</template>

<script setup>
// 空白布局，不包含任何导航栏和底部
// 用于登录、注册、404等页面
</script>

<style scoped lang="scss">
.blank-layout {
  width: 100%;
  min-height: 100vh;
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
:global(.dark) .blank-layout {
  background-color: #1e1e1e;
}
</style>
