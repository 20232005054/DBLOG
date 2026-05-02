<template>
  <div class="home-page">
    <!-- Banner 区域 -->
    <div class="banner">
      <div class="banner-content">
        <h1 class="banner-title">{{ siteConfig.siteName || '欢迎来到我的博客' }}</h1>
        <p class="banner-subtitle">{{ siteConfig.motto || '分享技术，记录生活' }}</p>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="home-content">
      <!-- 左侧：文章列表 -->
      <div class="main-section">
        <Loading v-if="loading" />
        <Empty v-else-if="!loading && articleList.length === 0" description="暂无文章" />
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
          :current="currentPage"
          :page-size="pageSize"
          :total="total"
          @change="handlePageChange"
        />
      </div>

      <!-- 右侧：侧边栏 -->
      <aside class="sidebar">
        <!-- 个人信息卡片 -->
        <div class="sidebar-card author-card">
          <el-avatar :size="80" class="author-avatar">
            {{ siteConfig.authorName?.charAt(0) || 'A' }}
          </el-avatar>
          <h3 class="author-name">{{ siteConfig.authorName || '博主' }}</h3>
          <p class="author-desc">{{ siteConfig.authorDesc || '这个人很懒，什么都没写' }}</p>
          <div class="author-stats">
            <div class="stat-item">
              <div class="stat-value">{{ statistics.articleCount || 0 }}</div>
              <div class="stat-label">文章</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ statistics.categoryCount || 0 }}</div>
              <div class="stat-label">分类</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ statistics.tagCount || 0 }}</div>
              <div class="stat-label">标签</div>
            </div>
          </div>
        </div>

        <!-- 热门文章 -->
        <div class="sidebar-card">
          <h3 class="card-title">
            <el-icon><TrendCharts /></el-icon>
            热门文章
          </h3>
          <div class="hot-articles">
            <div
              v-for="(article, index) in hotArticles"
              :key="article.id"
              class="hot-article-item"
              @click="$router.push(`/article/${article.id}`)"
            >
              <span class="hot-index" :class="`rank-${index + 1}`">{{ index + 1 }}</span>
              <span class="hot-title">{{ article.title }}</span>
            </div>
            <Empty v-if="hotArticles.length === 0" description="暂无热门文章" :size="60" />
          </div>
        </div>

        <!-- 标签云 -->
        <div class="sidebar-card">
          <h3 class="card-title">
            <el-icon><PriceTag /></el-icon>
            标签云
          </h3>
          <div class="tag-cloud">
            <el-tag
              v-for="tag in tags"
              :key="tag.id"
              class="tag-item"
              :style="{
                backgroundColor: tag.color || '#409EFF',
                color: getContrastColor(tag.color || '#409EFF'),
                borderColor: tag.color || '#409EFF'
              }"
              @click="$router.push(`/tag/${tag.id}`)"
            >
              {{ tag.name }} ({{ tag.articleCount }})
            </el-tag>
            <Empty v-if="tags.length === 0" description="暂无标签" :size="60" />
          </div>
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useConfigStore } from '@/stores/config'
import { getArticleList } from '@/api/article'
import { getTagList } from '@/api/tag'
import { getStatistics } from '@/api/statistics'
import ArticleCard from '@/components/article/ArticleCard.vue'
import Loading from '@/components/common/Loading.vue'
import Empty from '@/components/common/Empty.vue'
import Pagination from '@/components/common/Pagination.vue'
import { TrendCharts, PriceTag } from '@element-plus/icons-vue'
import { getContrastColor } from '@/utils/color'

const router = useRouter()
const configStore = useConfigStore()

const siteConfig = computed(() => configStore.siteConfig)

// 文章列表
const loading = ref(false)
const articleList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 热门文章
const hotArticles = ref([])

// 标签云
const tags = ref([])

// 统计数据
const statistics = ref({
  articleCount: 0,
  categoryCount: 0,
  tagCount: 0
})

// 加载文章列表
// 后端接口：GET /api/articles?current=1&size=10
// 返回类型：Result<PageResult<ArticleVO>>
// 响应拦截器返回：PageResult对象 {total: Long, list: List<ArticleVO>}
const loadArticles = async () => {
  loading.value = true
  try {
    const res = await getArticleList({
      current: currentPage.value,
      size: pageSize.value
    })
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
    loading.value = false
  }
}

// 加载热门文章（按浏览量排序，取前5条）
const loadHotArticles = async () => {
  try {
    const res = await getArticleList({
      current: 1,
      size: 5,
      orderBy: 'view_count',
      orderType: 'desc'
    })
    console.log('热门文章响应数据：', res)
    // 后端返回 PageResult：{total, list}
    if (res && typeof res === 'object' && 'list' in res) {
      hotArticles.value = res.list || []
    } else {
      hotArticles.value = []
    }
  } catch (error) {
    console.error('加载热门文章失败：', error)
  }
}

// 加载标签云
// 后端接口：GET /api/tags
// 返回类型：Result<List<TagVO>>
// 响应拦截器返回：List<TagVO>（数组）
const loadTags = async () => {
  try {
    const res = await getTagList()
    console.log('标签列表响应数据：', res)
    // 后端返回数组
    if (Array.isArray(res)) {
      tags.value = res
    } else {
      console.error('响应数据格式错误，期望数组，实际：', res)
      tags.value = []
    }
  } catch (error) {
    console.error('加载标签失败：', error)
  }
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    const res = await getStatistics()
    statistics.value = res || {}
  } catch (error) {
    console.error('加载统计数据失败：', error)
  }
}

// 分页切换
const handlePageChange = (page) => {
  currentPage.value = page
  loadArticles()
  // 滚动到顶部
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(() => {
  loadArticles()
  loadHotArticles()
  loadTags()
  loadStatistics()
})
</script>

<style scoped lang="scss">
.home-page {
  .banner {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    padding: 80px 0;
    margin: -30px -20px 30px;
    text-align: center;
    color: #fff;

    .banner-content {
      .banner-title {
        font-size: 48px;
        font-weight: bold;
        margin: 0 0 20px;
      }

      .banner-subtitle {
        font-size: 20px;
        opacity: 0.9;
        margin: 0;
      }
    }
  }

  .home-content {
    display: grid;
    grid-template-columns: 1fr 300px;
    gap: 30px;

    .main-section {
      .article-list {
        display: flex;
        flex-direction: column;
        gap: 20px;
      }
    }

    .sidebar {
      .sidebar-card {
        background: #fff;
        border-radius: 8px;
        padding: 20px;
        margin-bottom: 20px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

        .card-title {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 18px;
          font-weight: bold;
          margin: 0 0 15px;
          color: #303133;
        }
      }

      .author-card {
        text-align: center;

        .author-avatar {
          margin-bottom: 15px;
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        }

        .author-name {
          font-size: 20px;
          font-weight: bold;
          margin: 0 0 10px;
          color: #303133;
        }

        .author-desc {
          font-size: 14px;
          color: #909399;
          margin: 0 0 20px;
        }

        .author-stats {
          display: flex;
          justify-content: space-around;
          padding-top: 20px;
          border-top: 1px solid #f0f0f0;

          .stat-item {
            .stat-value {
              font-size: 24px;
              font-weight: bold;
              color: #409EFF;
              margin-bottom: 5px;
            }

            .stat-label {
              font-size: 14px;
              color: #909399;
            }
          }
        }
      }

      .hot-articles {
        .hot-article-item {
          display: flex;
          align-items: center;
          gap: 10px;
          padding: 10px 0;
          border-bottom: 1px solid #f0f0f0;
          cursor: pointer;
          transition: all 0.3s;

          &:last-child {
            border-bottom: none;
          }

          &:hover {
            color: #409EFF;
            transform: translateX(5px);
          }

          .hot-index {
            flex-shrink: 0;
            width: 24px;
            height: 24px;
            line-height: 24px;
            text-align: center;
            border-radius: 4px;
            font-size: 12px;
            font-weight: bold;
            background: #f0f0f0;
            color: #909399;

            &.rank-1 {
              background: #f56c6c;
              color: #fff;
            }

            &.rank-2 {
              background: #e6a23c;
              color: #fff;
            }

            &.rank-3 {
              background: #67c23a;
              color: #fff;
            }
          }

          .hot-title {
            flex: 1;
            font-size: 14px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }
        }
      }

      .tag-cloud {
        display: flex;
        flex-wrap: wrap;
        gap: 10px;

        .tag-item {
          cursor: pointer;
          transition: transform 0.3s;

          &:hover {
            transform: scale(1.1);
          }
        }
      }
    }
  }
}

// 暗黑模式
:global(.dark) .home-page {
  .home-content .sidebar {
    .sidebar-card {
      background: #2d2d2d;

      .card-title {
        color: #e0e0e0;
      }
    }

    .author-card {
      .author-name {
        color: #e0e0e0;
      }
    }

    .hot-articles .hot-article-item {
      border-bottom-color: #3a3a3a;
    }
  }
}

// 响应式
@media (max-width: 992px) {
  .home-page {
    .banner {
      padding: 60px 0;

      .banner-content {
        .banner-title {
          font-size: 36px;
        }

        .banner-subtitle {
          font-size: 16px;
        }
      }
    }

    .home-content {
      grid-template-columns: 1fr;

      .sidebar {
        display: none;
      }
    }
  }
}
</style>
