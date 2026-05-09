<template>
  <div class="category-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <h1 class="page-title">文章分类</h1>
      <p class="page-subtitle">共 {{ categories.length }} 个分类</p>
    </div>

    <!-- 分类列表 -->
    <div class="category-content">
      <Loading v-if="loading" />
      <Empty v-else-if="!loading && categories.length === 0" description="暂无分类" />
      <div v-else class="category-grid">
        <div
          v-for="category in categories"
          :key="category.id"
          class="category-card"
          @click="goToCategoryArticles(category.id)"
        >
          <div class="category-icon">
            <el-icon :size="40">
              <Folder />
            </el-icon>
          </div>
          <div class="category-info">
            <h3 class="category-name">{{ category.name }}</h3>
            <p class="category-desc" v-if="category.description">
              {{ category.description }}
            </p>
            <div class="category-meta">
              <span class="article-count">
                <el-icon><Document /></el-icon>
                {{ category.articleCount || 0 }} 篇文章
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 选中分类的文章列表 -->
    <div v-if="selectedCategoryId" class="articles-section">
      <div class="section-header">
        <h2 class="section-title">
          {{ selectedCategoryName }} 的文章
          <span class="count">({{ total }})</span>
        </h2>
        <el-button text @click="clearCategory">
          <el-icon><Close /></el-icon>
          清除筛选
        </el-button>
      </div>

      <div class="articles-content">
        <Loading v-if="articlesLoading" />
        <Empty v-else-if="!articlesLoading && articleList.length === 0" description="该分类下暂无文章" />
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
import { getCategoryList } from '@/api/category'
import { getArticleList } from '@/api/article'
import ArticleCard from '@/components/article/ArticleCard.vue'
import Loading from '@/components/common/Loading.vue'
import Empty from '@/components/common/Empty.vue'
import Pagination from '@/components/common/Pagination.vue'
import { Folder, Document, Close } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const categories = ref([])
const selectedCategoryId = ref(null)
const articlesLoading = ref(false)
const articleList = ref([])
const total = ref(0)

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 10,
  categoryId: null
})

// 选中分类的名称
const selectedCategoryName = computed(() => {
  if (!selectedCategoryId.value) return ''
  const category = categories.value.find(c => c.id === selectedCategoryId.value)
  return category ? category.name : ''
})

// 加载分类列表
// 后端接口：GET /api/categories
// 返回类型：Result<List<CategoryVO>>
// 响应拦截器返回：List<CategoryVO>（数组）
const loadCategories = async () => {
  loading.value = true
  try {
    const res = await getCategoryList()
    console.log('分类列表响应数据：', res)
    
    // 后端返回数组
    if (Array.isArray(res)) {
      // 按文章数量降序排序
      categories.value = res.sort((a, b) => (b.articleCount || 0) - (a.articleCount || 0))
    } else {
      console.error('响应数据格式错误，期望数组，实际：', res)
      categories.value = []
    }
  } catch (error) {
    console.error('加载分类列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 加载文章列表
// 后端接口：GET /api/articles?current=1&size=10&categoryId=
// 返回类型：Result<PageResult<ArticleVO>>
// 响应拦截器返回：PageResult对象 {total: Long, list: List<ArticleVO>}
const loadArticles = async () => {
  if (!selectedCategoryId.value) return
  
  articlesLoading.value = true
  try {
    const params = {
      current: queryParams.current,
      size: queryParams.size,
      categoryId: selectedCategoryId.value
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

// 跳转到分类文章列表
const goToCategoryArticles = (categoryId) => {
  selectedCategoryId.value = categoryId
  queryParams.current = 1
  queryParams.categoryId = categoryId
  
  // 更新路由参数
  router.push({
    path: '/category',
    query: { categoryId }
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

// 清除分类筛选
const clearCategory = () => {
  selectedCategoryId.value = null
  queryParams.categoryId = null
  articleList.value = []
  total.value = 0
  
  // 清除路由参数
  router.push({ path: '/category' })
  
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
  // 加载分类列表
  loadCategories()
  
  // 如果路由中有分类ID，自动加载该分类的文章
  if (route.query.categoryId) {
    selectedCategoryId.value = Number(route.query.categoryId)
    queryParams.categoryId = selectedCategoryId.value
    loadArticles()
  }
})
</script>

<style scoped lang="scss">
.category-page {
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

  .category-content {
    margin-bottom: 60px;

    .category-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
      gap: 20px;

      .category-card {
        background: #fff;
        border-radius: 12px;
        padding: 30px 20px;
        box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
        cursor: pointer;
        transition: all 0.3s;
        display: flex;
        flex-direction: column;
        align-items: center;
        text-align: center;

        &:hover {
          transform: translateY(-8px);
          box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);

          .category-icon {
            transform: scale(1.1);
            color: #409EFF;
          }
        }

        .category-icon {
          margin-bottom: 20px;
          color: #909399;
          transition: all 0.3s;
        }

        .category-info {
          width: 100%;

          .category-name {
            font-size: 20px;
            font-weight: bold;
            margin: 0 0 10px;
            color: #303133;
          }

          .category-desc {
            font-size: 14px;
            color: #606266;
            margin: 0 0 15px;
            line-height: 1.6;
            overflow: hidden;
            text-overflow: ellipsis;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            min-height: 44px;
          }

          .category-meta {
            .article-count {
              display: inline-flex;
              align-items: center;
              gap: 5px;
              font-size: 14px;
              color: #909399;
              padding: 5px 12px;
              background: #f5f7fa;
              border-radius: 20px;
            }
          }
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

// 暗黑模式
:global(.dark) .category-page {
  .page-header {
    .page-title {
      color: #e0e0e0;
    }
  }

  .category-content {
    .category-grid {
      .category-card {
        background: #2d2d2d;

        &:hover {
          .category-icon {
            color: #409EFF;
          }
        }

        .category-info {
          .category-name {
            color: #e0e0e0;
          }

          .category-desc {
            color: #b0b0b0;
          }

          .category-meta {
            .article-count {
              background: #3a3a3a;
              color: #b0b0b0;
            }
          }
        }
      }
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
  .category-page {
    .page-header {
      .page-title {
        font-size: 24px;
      }
    }

    .category-content {
      .category-grid {
        grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
        gap: 15px;

        .category-card {
          padding: 20px 15px;

          .category-icon {
            :deep(.el-icon) {
              font-size: 32px;
            }
          }

          .category-info {
            .category-name {
              font-size: 18px;
            }
          }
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
        }
      }
    }
  }
}

@media (max-width: 480px) {
  .category-page {
    .category-content {
      .category-grid {
        grid-template-columns: 1fr;
      }
    }
  }
}
</style>
