<template>
  <div class="empty-container">
    <el-empty :description="description" :image-size="imageSize">
      <template #image v-if="customImage">
        <img :src="customImage" alt="empty" />
      </template>
      <slot></slot>
    </el-empty>
  </div>
</template>

<script setup>
defineProps({
  description: {
    type: String,
    default: '暂无数据'
  },
  imageSize: {
    type: Number,
    default: 200
  },
  customImage: {
    type: String,
    default: ''
  }
})
</script>

<style scoped lang="scss">
.empty-container {
  padding: 60px 20px;
  text-align: center;
}
</style>
