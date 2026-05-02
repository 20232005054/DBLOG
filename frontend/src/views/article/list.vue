<template>
  <div class="article-list-page">
    <div class="page-header">
      <h1 class="page-title">文章列表</h1>
      <p class="page-subtitle">共 {{ total }} 篇文章</p>
    </div>

    <!-- 筛选区域 -->
    <div class="filter-section">
      <el-form :inline="true" :model="queryParams" class="filter-form">
        <el-form-item label="关键词">
          <el-input
            v-model="queryParams.keyword"
            placeholder="搜索文章标题"
            clearable
            @clear="handleSearch"
          />
        </el-form-item>

        <el-form-item label="分类">
          <el-select
            v-model="queryParams.categoryId"
            placeholder="选择分类"
            clearable
            @change="handleSearch"
          >
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="标签">
          <el-select
            v-model="queryParams.tagId"
            placeholder="选择标签"
            clearable
            @change="handleSearch"
          >
            <el-option
              v-for="tag in tags"
              :key="tag.id"
              :label="tag.name"
              :value="tag.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 文章列表 -->
    <div class="article-list-content">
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
        :current="queryParams.current"
        :page-size="queryParams.size"
        :total="total"
        @change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getArticleList } from '@/api/article'
import { getCategoryList } from '@/api/category'
import { getTagList } from '@/api/tag'
import ArticleCard from '@/components/article/ArticleCard.vue'
import Loading from '@/components/common/Loading.vue'
import Empty from '@/components/common/Empty.vue'
import Pagination from '@/components/common/Pagination.vue'
import { Search, Refresh } from '@element-plus/icons-vue'

const route = useRoute()

const loading = ref(false)
const articleList = ref([])
const total = ref(0)
const categories = ref([])
const tags = ref([])

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 10,
  keyword: '',
  categoryId: null,
  tagId: null
})

// 加载文章列表
// 后端接口：GET /api/articles?current=1&size=10&keyword=&categoryId=&tagId=
// 返回类型：Result<PageResult<ArticleVO>>
// 响应拦截器返回：PageResult对象 {total: Long, list: List<ArticleVO>}
const loadArticles = async () => {
  loading.value = true
  try {
    const params = {
      current: queryParams.current,
      size: queryParams.size
    }
    
    if (queryParams.keyword) {
      params.keyword = queryParams.keyword
    }
    if (queryParams.categoryId) {
      params.categoryId = queryParams.categoryId
    }
    if (queryParams.tagId) {
      params.tagId = queryParams.tagId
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
    loading.value = false
  }
}

// 加载分类列表
// 后端接口：GET /api/categories
// 返回类型：Result<List<CategoryVO>>
// 响应拦截器返回：List<CategoryVO>（数组）
const loadCategories = async () => {
  try {
    const res = await getCategoryList()
    console.log('分类列表响应数据：', res)
    
    // 后端返回数组
    if (Array.isArray(res)) {
      categories.value = res
    } else {
      console.error('响应数据格式错误，期望数组，实际：', res)
      categories.value = []
    }
  } catch (error) {
    console.error('加载分类列表失败：', error)
  }
}

// 加载标签列表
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
    console.error('加载标签列表失败：', error)
  }
}

// 搜索
const handleSearch = () => {
  queryParams.current = 1
  loadArticles()
}

// 重置
const handleReset = () => {
  queryParams.current = 1
  queryParams.keyword = ''
  queryParams.categoryId = null
  queryParams.tagId = null
  loadArticles()
}

// 分页切换
const handlePageChange = (page) => {
  queryParams.current = page
  loadArticles()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(() => {
  // 从路由参数获取分类或标签ID
  if (route.query.categoryId) {
    queryParams.categoryId = Number(route.query.categoryId)
  }
  if (route.query.tagId) {
    queryParams.tagId = Number(route.query.tagId)
  }

  loadArticles()
  loadCategories()
  loadTags()
})
</script>

<style scoped lang="scss">
.article-list-page {
  .page-header {
    text-align: center;
    margin-bottom: 30px;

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

  .filter-section {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 20px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

    .filter-form {
      margin: 0;

      :deep(.el-form-item) {
        margin-bottom: 0;
      }
    }
  }

  .article-list-content {
    .article-list {
      display: flex;
      flex-direction: column;
      gap: 20px;
      margin-bottom: 30px;
    }
  }
}

// 暗黑模式
:global(.dark) .article-list-page {
  .page-header {
    .page-title {
      color: #e0e0e0;
    }
  }

  .filter-section {
    background: #2d2d2d;
  }
}

// 响应式
@media (max-width: 768px) {
  .article-list-page {
    .page-header {
      .page-title {
        font-size: 24px;
      }
    }

    .filter-section {
      .filter-form {
        :deep(.el-form-item) {
          display: block;
          margin-bottom: 15px;

          &:last-child {
            margin-bottom: 0;
          }

          .el-form-item__content {
            margin-left: 0 !important;
          }
        }
      }
    }
  }
}
</style>
