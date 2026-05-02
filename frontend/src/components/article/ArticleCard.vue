<template>
  <el-card class="article-card" shadow="hover" @click="goToDetail">
    <!-- 封面图 -->
    <div class="cover-image" v-if="article.coverImage">
      <img :src="article.coverImage" :alt="article.title" />
    </div>

    <!-- 文章信息 -->
    <div class="article-info">
      <!-- 标题 -->
      <h3 class="title">{{ article.title }}</h3>

      <!-- 摘要 -->
      <p class="summary" v-if="article.summary">{{ article.summary }}</p>

      <!-- 标签 -->
      <div class="tags" v-if="article.tags && article.tags.length">
        <el-tag
          v-for="tag in article.tags"
          :key="tag.id"
          size="small"
          :style="{
            backgroundColor: tag.color || '#409EFF',
            color: getContrastColor(tag.color || '#409EFF'),
            borderColor: tag.color || '#409EFF'
          }"
        >
          {{ tag.name }}
        </el-tag>
      </div>

      <!-- 底部信息 -->
      <div class="meta">
        <div class="meta-left">
          <span class="meta-item">
            <el-icon><View /></el-icon>
            {{ article.viewCount || 0 }}
          </span>
          <span class="meta-item">
            <el-icon><ChatDotRound /></el-icon>
            {{ article.commentCount || 0 }}
          </span>
          <span class="meta-item">
            <el-icon><Star /></el-icon>
            {{ article.likeCount || 0 }}
          </span>
        </div>
        <div class="meta-right">
          <span class="date">{{ formatDate(article.publishedAt) }}</span>
        </div>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { View, ChatDotRound, Star } from '@element-plus/icons-vue'
import { formatDate } from '@/utils/format'
import { getContrastColor } from '@/utils/color'

const props = defineProps({
  article: {
    type: Object,
    required: true
  }
})

const router = useRouter()

const goToDetail = () => {
  router.push(`/article/${props.article.id}`)
}
</script>

<style scoped lang="scss">
.article-card {
  cursor: pointer;
  transition: transform 0.3s;

  &:hover {
    transform: translateY(-5px);
  }

  .cover-image {
    width: 100%;
    height: 200px;
    overflow: hidden;
    border-radius: 4px;
    margin-bottom: 15px;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      transition: transform 0.3s;
    }

    &:hover img {
      transform: scale(1.1);
    }
  }

  .article-info {
    .title {
      margin: 0 0 10px;
      font-size: 18px;
      font-weight: bold;
      color: #303133;
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
    }

    .summary {
      margin: 0 0 15px;
      font-size: 14px;
      color: #606266;
      line-height: 1.6;
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-line-clamp: 3;
      -webkit-box-orient: vertical;
    }

    .tags {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      margin-bottom: 15px;
    }

    .meta {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding-top: 15px;
      border-top: 1px solid #ebeef5;
      font-size: 13px;
      color: #909399;

      .meta-left {
        display: flex;
        gap: 15px;

        .meta-item {
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }

      .date {
        color: #909399;
      }
    }
  }
}

// 暗黑模式
:global(.dark) .article-card {
  .article-info {
    .title {
      color: #e0e0e0;
    }

    .summary {
      color: #b0b0b0;
    }

    .meta {
      border-top-color: #3a3a3a;
    }
  }
}
</style>
