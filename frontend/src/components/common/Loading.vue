<template>
  <div class="loading-container" v-if="loading">
    <el-icon class="loading-icon" :size="size">
      <Loading />
    </el-icon>
    <p class="loading-text" v-if="text">{{ text }}</p>
  </div>
</template>

<script setup>
import { Loading } from '@element-plus/icons-vue'

defineProps({
  loading: {
    type: Boolean,
    default: true
  },
  text: {
    type: String,
    default: '加载中...'
  },
  size: {
    type: Number,
    default: 40
  }
})
</script>

<style scoped lang="scss">
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;

  .loading-icon {
    color: #409EFF;
    animation: rotate 1s linear infinite;
  }

  .loading-text {
    margin-top: 15px;
    font-size: 14px;
    color: #909399;
  }
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

// 暗黑模式
:global(.dark) .loading-container {
  .loading-text {
    color: #909399;
  }
}
</style>
