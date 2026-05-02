<template>
  <div class="article-detail-page">
    <Loading v-if="loading" />
    <div v-else-if="article" class="article-content">
      <!-- 文章头部 -->
      <div class="article-header">
        <h1 class="article-title">{{ article.title }}</h1>
        
        <div class="article-meta">
          <span class="meta-item">
            <el-icon><User /></el-icon>
            {{ article.authorName || '匿名' }}
          </span>
          <span class="meta-item">
            <el-icon><Calendar /></el-icon>
            {{ formatDate(article.createTime) }}
          </span>
          <span class="meta-item">
            <el-icon><View /></el-icon>
            {{ article.viewCount || 0 }} 次浏览
          </span>
          <span class="meta-item">
            <el-icon><ChatDotRound /></el-icon>
            {{ article.commentCount || 0 }} 条评论
          </span>
        </div>

        <!-- 分类和标签 -->
        <div class="article-tags">
          <el-tag 
            v-if="article.categoryName" 
            type="primary" 
            @click="$router.push(`/category/${article.categoryId}`)"
          >
            {{ article.categoryName }}
          </el-tag>
          <el-tag
            v-for="tag in article.tags"
            :key="tag.id"
            :style="{
              backgroundColor: tag.color || '#409EFF',
              color: getContrastColor(tag.color || '#409EFF'),
              borderColor: tag.color || '#409EFF'
            }"
            @click="$router.push(`/tag/${tag.id}`)"
          >
            {{ tag.name }}
          </el-tag>
        </div>
      </div>

      <!-- 文章封面 -->
      <div v-if="article.coverImage" class="article-cover">
        <img :src="article.coverImage" :alt="article.title" />
      </div>

      <!-- 文章内容 -->
      <div class="article-body">
        <div v-html="article.content" class="markdown-body"></div>
      </div>

      <!-- 文章操作 -->
      <div class="article-actions">
        <el-button
          :type="isLiked ? 'danger' : 'default'"
          :icon="isLiked ? 'StarFilled' : 'Star'"
          @click="handleLike"
        >
          {{ isLiked ? '已点赞' : '点赞' }} ({{ article.likeCount || 0 }})
        </el-button>
        <el-button
          :type="isFavorited ? 'warning' : 'default'"
          :icon="isFavorited ? 'CollectionTag' : 'Collection'"
          @click="handleFavorite"
        >
          {{ isFavorited ? '已收藏' : '收藏' }}
        </el-button>
      </div>

      <!-- 评论区 -->
      <div class="comment-section">
        <h3 class="section-title">评论 ({{ article.commentCount || 0 }})</h3>
        
        <!-- 评论表单 -->
        <CommentForm
          :article-id="article.id"
          @success="handleCommentSuccess"
        />

        <!-- 评论列表 -->
        <CommentList
          :article-id="article.id"
          :key="commentKey"
        />
      </div>
    </div>
    <Empty v-else description="文章不存在" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getArticleById, likeArticle, unlikeArticle, checkLikeStatus } from '@/api/article'
import { addFavorite, removeFavorite, checkFavoriteStatus } from '@/api/favorite'
import { ElMessage } from 'element-plus'
import { formatDate } from '@/utils/format'
import { getContrastColor } from '@/utils/color'
import Loading from '@/components/common/Loading.vue'
import Empty from '@/components/common/Empty.vue'
import CommentForm from '@/components/comment/CommentForm.vue'
import CommentList from '@/components/comment/CommentList.vue'
import { User, Calendar, View, ChatDotRound } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const article = ref(null)
const isLiked = ref(false)
const isFavorited = ref(false)
const commentKey = ref(0)

// 加载文章详情
const loadArticle = async () => {
  loading.value = true
  try {
    const articleId = route.params.id
    article.value = await getArticleById(articleId)
    
    // 如果用户已登录,检查点赞和收藏状态
    if (userStore.isLogin) {
      checkLikeAndFavoriteStatus(articleId)
    }
  } catch (error) {
    console.error('加载文章失败：', error)
    ElMessage.error('文章不存在或已被删除')
  } finally {
    loading.value = false
  }
}

// 检查点赞和收藏状态
const checkLikeAndFavoriteStatus = async (articleId) => {
  try {
    const [likeStatus, favoriteStatus] = await Promise.all([
      checkLikeStatus(articleId),
      checkFavoriteStatus(articleId)
    ])
    isLiked.value = likeStatus
    isFavorited.value = favoriteStatus
  } catch (error) {
    console.error('检查状态失败：', error)
  }
}

// 点赞/取消点赞
const handleLike = async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push(`/login?redirect=${route.fullPath}`)
    return
  }

  try {
    if (isLiked.value) {
      await unlikeArticle(article.value.id)
      article.value.likeCount = (article.value.likeCount || 1) - 1
      isLiked.value = false
      ElMessage.success('已取消点赞')
    } else {
      await likeArticle(article.value.id)
      article.value.likeCount = (article.value.likeCount || 0) + 1
      isLiked.value = true
      ElMessage.success('点赞成功')
    }
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

// 收藏/取消收藏
const handleFavorite = async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push(`/login?redirect=${route.fullPath}`)
    return
  }

  try {
    if (isFavorited.value) {
      await removeFavorite(article.value.id)
      isFavorited.value = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(article.value.id)
      isFavorited.value = true
      ElMessage.success('收藏成功')
    }
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  }
}

// 评论成功回调
const handleCommentSuccess = () => {
  // 刷新评论列表
  commentKey.value++
  // 更新评论数
  if (article.value) {
    article.value.commentCount = (article.value.commentCount || 0) + 1
  }
}

onMounted(() => {
  loadArticle()
})
</script>

<style scoped lang="scss">
.article-detail-page {
  .article-content {
    background: #fff;
    border-radius: 8px;
    padding: 40px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

    .article-header {
      margin-bottom: 30px;

      .article-title {
        font-size: 36px;
        font-weight: bold;
        margin: 0 0 20px;
        color: #303133;
        line-height: 1.4;
      }

      .article-meta {
        display: flex;
        flex-wrap: wrap;
        gap: 20px;
        margin-bottom: 15px;

        .meta-item {
          display: flex;
          align-items: center;
          gap: 5px;
          font-size: 14px;
          color: #909399;

          .el-icon {
            font-size: 16px;
          }
        }
      }

      .article-tags {
        display: flex;
        flex-wrap: wrap;
        gap: 10px;

        .el-tag {
          cursor: pointer;
          transition: transform 0.3s;

          &:hover {
            transform: scale(1.05);
          }
        }
      }
    }

    .article-cover {
      margin-bottom: 30px;
      border-radius: 8px;
      overflow: hidden;

      img {
        width: 100%;
        height: auto;
        display: block;
      }
    }

    .article-body {
      margin-bottom: 30px;
      font-size: 16px;
      line-height: 1.8;
      color: #303133;

      .markdown-body {
        :deep(h1), :deep(h2), :deep(h3), :deep(h4), :deep(h5), :deep(h6) {
          margin: 20px 0 10px;
          font-weight: bold;
        }

        :deep(p) {
          margin: 15px 0;
        }

        :deep(img) {
          max-width: 100%;
          height: auto;
          border-radius: 4px;
        }

        :deep(code) {
          background: #f5f5f5;
          padding: 2px 6px;
          border-radius: 3px;
          font-family: 'Courier New', monospace;
        }

        :deep(pre) {
          background: #f5f5f5;
          padding: 15px;
          border-radius: 4px;
          overflow-x: auto;

          code {
            background: none;
            padding: 0;
          }
        }

        :deep(blockquote) {
          border-left: 4px solid #409EFF;
          padding-left: 15px;
          margin: 15px 0;
          color: #606266;
        }

        :deep(ul), :deep(ol) {
          padding-left: 30px;
          margin: 15px 0;
        }

        :deep(table) {
          width: 100%;
          border-collapse: collapse;
          margin: 15px 0;

          th, td {
            border: 1px solid #dcdfe6;
            padding: 10px;
            text-align: left;
          }

          th {
            background: #f5f7fa;
            font-weight: bold;
          }
        }
      }
    }

    .article-actions {
      display: flex;
      gap: 15px;
      padding: 20px 0;
      border-top: 1px solid #f0f0f0;
      border-bottom: 1px solid #f0f0f0;
      margin-bottom: 30px;
    }

    .comment-section {
      .section-title {
        font-size: 24px;
        font-weight: bold;
        margin: 0 0 20px;
        color: #303133;
      }
    }
  }
}

// 暗黑模式
:global(.dark) .article-detail-page {
  .article-content {
    background: #2d2d2d;

    .article-header {
      .article-title {
        color: #e0e0e0;
      }
    }

    .article-body {
      color: #e0e0e0;

      .markdown-body {
        :deep(code) {
          background: #3a3a3a;
        }

        :deep(pre) {
          background: #3a3a3a;
        }

        :deep(blockquote) {
          color: #b0b0b0;
        }

        :deep(table) {
          th, td {
            border-color: #4a4a4a;
          }

          th {
            background: #3a3a3a;
          }
        }
      }
    }

    .article-actions {
      border-top-color: #3a3a3a;
      border-bottom-color: #3a3a3a;
    }

    .comment-section {
      .section-title {
        color: #e0e0e0;
      }
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .article-detail-page {
    .article-content {
      padding: 20px;

      .article-header {
        .article-title {
          font-size: 24px;
        }

        .article-meta {
          gap: 10px;

          .meta-item {
            font-size: 12px;
          }
        }
      }

      .article-body {
        font-size: 14px;
      }
    }
  }
}
</style>
