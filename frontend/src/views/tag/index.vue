<template>
  <div class="tag-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <h1 class="page-title">文章标签</h1>
      <p class="page-subtitle">共 {{ tags.length }} 个标签</p>
    </div>

    <!-- 标签云 -->
    <div class="tag-content">
      <Loading v-if="loading" />
      <Empty v-else-if="!loading && tags.length === 0" description="暂无标签" />
      <div v-else class="tag-cloud">
        <div
          v-for="tag in tags"
          :key="tag.id"
          class="tag-item"
          :class="{ active: selectedTagId === tag.id }"
          :style="{
            fontSize: getTagSize(tag.articleCount) + 'px',
            backgroundColor: tag.color || '#409EFF',
            color: getContrastColor(tag.color || '#409EFF')
          }"
          @click="goToTagArticles(tag.id)"
        >
          <span class="tag-name">{{ tag.name }}</span>
          <span class="tag-count">({{ tag.articleCount || 0 }})</span>
        </div>
      </div>
    </div>

    <!-- 选中标签的文章列表 -->
    <div v-if="selectedTagId" class="articles-section">
      <div class="section-header">
        <h2 class="section-title">
          <el-tag
            :style="{
              backgroundColor: selectedTagColor,
              color: getContrastColor(selectedTagColor),
              borderColor: selectedTagColor
            }"
            size="large"
          >
            {{ selectedTagName }}
          </el-tag>
          <span class="count">的文章 ({{ total }})</span>
        </h2>
        <el-button text @click="clearTag">
          <el-icon><Close /></el-icon>
          清除筛选
        </el-button>
      </div>

      <div class="articles-content">
        <Loading v-if="articlesLoading" />
        <Empty v-else-if="!articlesLoading && articleList.length === 0" description="该标签下暂无文章" />
        <div v-else class="article-list">
          <ArticleCard
            v-for="article in articleList"
            :key="article.id"
            :article="article"
          />
        </div>

        <!-- 分页 -->
        <Pagination
          v-if="total > 0"
          :current="queryParams.current"
          :page-size="queryParams.size"
          :total="total"
          @change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getTagList } from '@/api/tag'
import { getArticleList } from '@/api/article'
import ArticleCard from '@/components/article/ArticleCard.vue'
import Loading from '@/components/common/Loading.vue'
import Empty from '@/components/common/Empty.vue'
import Pagination from '@/components/common/Pagination.vue'
import { Close } from '@element-plus/icons-vue'
import { getContrastColor } from '@/utils/color'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const tags = ref([])
const selectedTagId = ref(null)
const articlesLoading = ref(false)
const articleList = ref([])
const total = ref(0)

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 10,
  tagId: null
})

// 选中标签的名称
const selectedTagName = computed(() => {
  if (!selectedTagId.value) return ''
  const tag = tags.value.find(t => t.id === selectedTagId.value)
  return tag ? tag.name : ''
})

// 选中标签的颜色
const selectedTagColor = computed(() => {
  if (!selectedTagId.value) return '#409EFF'
  const tag = tags.value.find(t => t.id === selectedTagId.value)
  return tag ? (tag.color || '#409EFF') : '#409EFF'
})

// 根据文章数量计算标签大小
const getTagSize = (articleCount) => {
  const count = articleCount || 0
  if (count === 0) return 14
  if (count <= 2) return 16
  if (count <= 5) return 18
  if (count <= 10) return 20
  if (count <= 20) return 22
  return 24
}

// 加载标签列表
// 后端接口：GET /api/tags
// 返回类型：Result<List<TagVO>>
// 响应拦截器返回：List<TagVO>（数组）
const loadTags = async () => {
  loading.value = true
  try {
    const res = await getTagList()
    console.log('标签列表响应数据：', res)
    
    // 后端返回数组
    if (Array.isArray(res)) {
      // 按文章数量降序排序
      tags.value = res.sort((a, b) => (b.articleCount || 0) - (a.articleCount || 0))
    } else {
      console.error('响应数据格式错误，期望数组，实际：', res)
      tags.value = []
    }
  } catch (error) {
    console.error('加载标签列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 加载文章列表
// 后端接口：GET /api/articles?current=1&size=10&tagId=
// 返回类型：Result<PageResult<ArticleVO>>
// 响应拦截器返回：PageResult对象 {total: Long, list: List<ArticleVO>}
const loadArticles = async () => {
  if (!selectedTagId.value) return
  
  articlesLoading.value = true
  try {
    const params = {
      current: queryParams.current,
      size: queryParams.size,
      tagId: selectedTagId.value
    }

    const res = await getArticleList(params)
    console.log('文章列表响应数据：', res)
    
    // 后端返回 PageResult：{total, list}
    if (res && typeof res === 'object' && 'list' in res) {
      articleList.value = res.list || []
      total.value = res.total || 0
    } else {
      console.error('响应数据格式错误，期望 PageResult 对象，实际：', res)
      articleList.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('加载文章列表失败：', error)
  } finally {
    articlesLoading.value = false
  }
}

// 跳转到标签文章列表
const goToTagArticles = (tagId) => {
  selectedTagId.value = tagId
  queryParams.current = 1
  queryParams.tagId = tagId
  
  // 更新路由参数
  router.push({
    path: '/tag',
    query: { tagId }
  })
  
  // 加载文章
  loadArticles()
  
  // 滚动到文章列表区域
  setTimeout(() => {
    const articlesSection = document.querySelector('.articles-section')
    if (articlesSection) {
      articlesSection.scrollIntoView({ behavior: 'smooth' })
    }
  }, 100)
}

// 清除标签筛选
const clearTag = () => {
  selectedTagId.value = null
  queryParams.tagId = null
  articleList.value = []
  total.value = 0
  
  // 清除路由参数
  router.push({ path: '/tag' })
  
  // 滚动到顶部
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

// 分页切换
const handlePageChange = (page) => {
  queryParams.current = page
  loadArticles()
  
  // 滚动到文章列表顶部
  setTimeout(() => {
    const articlesSection = document.querySelector('.articles-section')
    if (articlesSection) {
      articlesSection.scrollIntoView({ behavior: 'smooth' })
    }
  }, 100)
}

onMounted(() => {
  // 加载标签列表
  loadTags()
  
  // 如果路由中有标签ID，自动加载该标签的文章
  if (route.query.tagId) {
    selectedTagId.value = Number(route.query.tagId)
    queryParams.tagId = selectedTagId.value
    loadArticles()
  }
})
</script>

<style scoped lang="scss">
.tag-page {
  .page-header {
    text-align: center;
    margin-bottom: 40px;

    .page-title {
      font-size: 32px;
      font-weight: bold;
      margin: 0 0 10px;
      color: #303133;
    }

    .page-subtitle {
      font-size: 16px;
      color: #909399;
      margin: 0;
    }
  }

  .tag-content {
    margin-bottom: 60px;

    .tag-cloud {
      background: #fff;
      border-radius: 12px;
      padding: 40px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
      display: flex;
      flex-wrap: wrap;
      gap: 15px;
      justify-content: center;
      align-items: center;
      min-height: 200px;

      .tag-item {
        display: inline-flex;
        align-items: center;
        gap: 5px;
        padding: 8px 16px;
        border-radius: 20px;
        cursor: pointer;
        transition: all 0.3s;
        font-weight: 500;
        user-select: none;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

        &:hover {
          transform: translateY(-3px) scale(1.05);
          box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
        }

        &.active {
          transform: scale(1.1);
          box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
          animation: pulse 1s infinite;
        }

        .tag-name {
          font-weight: 600;
        }

        .tag-count {
          font-size: 0.85em;
          opacity: 0.8;
        }
      }
    }
  }

  .articles-section {
    margin-top: 60px;
    padding-top: 40px;
    border-top: 2px solid #e4e7ed;

    .section-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 30px;

      .section-title {
        display: flex;
        align-items: center;
        gap: 10px;
        font-size: 24px;
        font-weight: bold;
        margin: 0;
        color: #303133;

        .count {
          font-size: 18px;
          color: #909399;
          font-weight: normal;
        }
      }
    }

    .articles-content {
      .article-list {
        display: flex;
        flex-direction: column;
        gap: 20px;
        margin-bottom: 30px;
      }
    }
  }
}

// 脉冲动画
@keyframes pulse {
  0%, 100% {
    transform: scale(1.1);
  }
  50% {
    transform: scale(1.15);
  }
}

// 暗黑模式
:global(.dark) .tag-page {
  .page-header {
    .page-title {
      color: #e0e0e0;
    }
  }

  .tag-content {
    .tag-cloud {
      background: #2d2d2d;
    }
  }

  .articles-section {
    border-top-color: #3a3a3a;

    .section-header {
      .section-title {
        color: #e0e0e0;
      }
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .tag-page {
    .page-header {
      .page-title {
        font-size: 24px;
      }
    }

    .tag-content {
      .tag-cloud {
        padding: 30px 20px;
        gap: 12px;

        .tag-item {
          padding: 6px 12px;
          font-size: 14px !important;
        }
      }
    }

    .articles-section {
      .section-header {
        flex-direction: column;
        align-items: flex-start;
        gap: 15px;

        .section-title {
          font-size: 20px;
          flex-wrap: wrap;
        }
      }
    }
  }
}

@media (max-width: 480px) {
  .tag-page {
    .tag-content {
      .tag-cloud {
        padding: 20px 15px;
        gap: 10px;
      }
    }
  }
}
</style>
