<template>
  <div class="article-manage">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>文章管理</h2>
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        创建文章
      </el-button>
    </div>

    <!-- 搜索筛选区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="关键词">
          <el-input
            v-model="queryParams.keyword"
            placeholder="搜索文章标题"
            clearable
            style="width: 200px"
            @clear="handleQuery"
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-select
            v-model="queryParams.categoryId"
            placeholder="选择分类"
            clearable
            style="width: 150px"
            @change="handleQuery"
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
            style="width: 150px"
            @change="handleQuery"
          >
            <el-option
              v-for="tag in tags"
              :key="tag.id"
              :label="tag.name"
              :value="tag.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="queryParams.status"
            placeholder="选择状态"
            clearable
            style="width: 120px"
            @change="handleQuery"
          >
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已归档" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <el-table
        v-loading="loading"
        :data="articleList"
        border
        stripe
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="tags" label="标签" width="200">
          <template #default="{ row }">
            <el-tag
              v-for="tag in row.tags"
              :key="tag.id"
              size="small"
              style="margin-right: 5px"
            >
              {{ tag.name }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="info">草稿</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">已发布</el-tag>
            <el-tag v-else-if="row.status === 2" type="warning">已归档</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览量" width="100" align="center">
          <template #default="{ row }">
            <el-tag type="info">{{ row.viewCount || 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="success" link @click="handleView(row)">
              <el-icon><View /></el-icon>
              预览
            </el-button>
            <el-dropdown @command="(command) => handleCommand(command, row)">
              <el-button type="info" link>
                更多<el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="publish" v-if="row.status !== 1">
                    <el-icon><Check /></el-icon>
                    发布
                  </el-dropdown-item>
                  <el-dropdown-item command="draft" v-if="row.status !== 0">
                    <el-icon><Document /></el-icon>
                    转为草稿
                  </el-dropdown-item>
                  <el-dropdown-item command="archive" v-if="row.status !== 2">
                    <el-icon><FolderOpened /></el-icon>
                    归档
                  </el-dropdown-item>
                  <el-dropdown-item command="delete" divided>
                    <el-icon><Delete /></el-icon>
                    删除
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.current"
          v-model:page-size="queryParams.size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleQuery"
          @current-change="handleQuery"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Search,
  Refresh,
  Edit,
  View,
  Delete,
  ArrowDown,
  Check,
  Document,
  FolderOpened
} from '@element-plus/icons-vue'
import { getArticleListAdmin, deleteArticle, updateArticleStatus } from '@/api/article'
import { getCategoryList } from '@/api/category'
import { getTagList } from '@/api/tag'
import { formatDate } from '@/utils/format'

const router = useRouter()

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 10,
  keyword: '',
  categoryId: null,
  tagId: null,
  status: null
})

// 数据
const loading = ref(false)
const articleList = ref([])
const total = ref(0)
const categories = ref([])
const tags = ref([])

// 加载文章列表
const loadArticleList = async () => {
  loading.value = true
  try {
    const params = {
      current: queryParams.current,
      size: queryParams.size
    }
    
    if (queryParams.keyword) params.keyword = queryParams.keyword
    if (queryParams.categoryId) params.categoryId = queryParams.categoryId
    if (queryParams.tagId) params.tagId = queryParams.tagId
    if (queryParams.status !== null && queryParams.status !== '') {
      params.status = queryParams.status
    }

    const res = await getArticleListAdmin(params)
    articleList.value = res.list || []
    total.value = res.total || 0
  } catch (error) {
    console.error('加载文章列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 加载分类列表
const loadCategories = async () => {
  try {
    const res = await getCategoryList({ current: 1, size: 100 })
    // 分类接口返回数组
    categories.value = Array.isArray(res) ? res : []
  } catch (error) {
    console.error('加载分类列表失败：', error)
  }
}

// 加载标签列表
const loadTags = async () => {
  try {
    const res = await getTagList({ current: 1, size: 100 })
    // 标签接口返回数组
    tags.value = Array.isArray(res) ? res : []
  } catch (error) {
    console.error('加载标签列表失败：', error)
  }
}

// 搜索
const handleQuery = () => {
  queryParams.current = 1
  loadArticleList()
}

// 重置
const handleReset = () => {
  queryParams.current = 1
  queryParams.keyword = ''
  queryParams.categoryId = null
  queryParams.tagId = null
  queryParams.status = null
  loadArticleList()
}

// 创建文章
const handleCreate = () => {
  router.push('/admin/article/create')
}

// 编辑文章
const handleEdit = (row) => {
  router.push(`/admin/article/edit/${row.id}`)
}

// 预览文章
const handleView = (row) => {
  window.open(`/article/${row.id}`, '_blank')
}

// 下拉菜单命令
const handleCommand = async (command, row) => {
  switch (command) {
    case 'publish':
      await handleUpdateStatus(row.id, 1, '发布')
      break
    case 'draft':
      await handleUpdateStatus(row.id, 0, '转为草稿')
      break
    case 'archive':
      await handleUpdateStatus(row.id, 2, '归档')
      break
    case 'delete':
      await handleDelete(row)
      break
  }
}

// 更新文章状态
const handleUpdateStatus = async (id, status, action) => {
  try {
    await updateArticleStatus(id, status)
    ElMessage.success(`${action}成功`)
    loadArticleList()
  } catch (error) {
    console.error(`${action}失败：`, error)
  }
}

// 删除文章
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除文章"${row.title}"吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteArticle(row.id)
      ElMessage.success('删除成功')
      loadArticleList()
    } catch (error) {
      console.error('删除失败：', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadArticleList()
  loadCategories()
  loadTags()
})
</script>

<style scoped lang="scss">
.article-manage {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h2 {
      margin: 0;
      font-size: 20px;
      font-weight: bold;
      color: #303133;
    }
  }

  .search-card {
    margin-bottom: 20px;

    :deep(.el-card__body) {
      padding: 20px;
    }

    .el-form {
      margin: 0;

      .el-form-item {
        margin-bottom: 0;
      }
    }
  }

  .table-card {
    :deep(.el-card__body) {
      padding: 20px;
    }

    .pagination-container {
      display: flex;
      justify-content: center;
      margin-top: 20px;
    }
  }
}

// 暗黑模式
:global(.dark) .article-manage {
  .page-header h2 {
    color: #e0e0e0;
  }
}
</style>
