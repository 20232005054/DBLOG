<template>
  <div class="friendlink-manage">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>友情链接管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新增链接
      </el-button>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="链接名称">
          <el-input
            v-model="queryParams.name"
            placeholder="请输入链接名称"
            clearable
            @clear="handleQuery"
          />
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
        :data="linkList"
        border
        stripe
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="链接名称" min-width="150" />
        <el-table-column prop="url" label="链接地址" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <el-link :href="row.url" target="_blank" type="primary">
              {{ row.url }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="链接描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="100" align="center">
          <template #default="{ row }">
            <el-tag type="info">{{ row.sortOrder || 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="danger" link @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="链接名称" prop="name">
          <el-input
            v-model="formData.name"
            placeholder="请输入链接名称"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="链接地址" prop="url">
          <el-input
            v-model="formData.url"
            placeholder="请输入链接地址（如：https://example.com）"
          />
        </el-form-item>
        <el-form-item label="图标地址" prop="avatar">
          <el-input
            v-model="formData.avatar"
            placeholder="请输入图标URL（选填，如：https://example.com/favicon.ico）"
          >
            <template #append>
              <el-button @click="handleAutoFillAvatar">
                <el-icon><MagicStick /></el-icon>
                自动填充
              </el-button>
            </template>
          </el-input>
          <div class="form-tip">
            可以填写网站的 favicon 地址，或点击"自动填充"尝试获取
          </div>
        </el-form-item>
        <el-form-item label="链接描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入链接描述（选填）"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number
            v-model="formData.sortOrder"
            :min="0"
            :max="9999"
            placeholder="数字越小越靠前"
          />
          <span class="form-tip">数字越小越靠前</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, Edit, Delete, MagicStick } from '@element-plus/icons-vue'
import { getFriendLinkList, createFriendLink, updateFriendLink, deleteFriendLink } from '@/api/friendLink'
import { formatDate } from '@/utils/format'
import { validateUrl } from '@/utils/validate'

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 10,
  name: ''
})

// 数据
const loading = ref(false)
const linkList = ref([])
const total = ref(0)

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增链接')
const submitLoading = ref(false)
const formRef = ref(null)

// 表单数据
const formData = reactive({
  id: null,
  name: '',
  url: '',
  avatar: '',
  description: '',
  sortOrder: 0,
  status: 1  // 默认启用
})

// 表单验证规则
const formRules = {
  name: [
    { required: true, message: '请输入链接名称', trigger: 'blur' },
    { min: 2, max: 50, message: '链接名称长度为2-50个字符', trigger: 'blur' }
  ],
  url: [
    { required: true, message: '请输入链接地址', trigger: 'blur' },
    { validator: validateUrl, trigger: 'blur' }
  ],
  sortOrder: [
    { required: true, message: '请输入排序', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 加载友情链接列表
const loadLinkList = async () => {
  loading.value = true
  try {
    const params = {
      current: queryParams.current,
      size: queryParams.size
    }
    if (queryParams.name) {
      params.name = queryParams.name
    }
    const res = await getFriendLinkList(params)
    // 后端返回的是数组，不是分页对象
    if (Array.isArray(res)) {
      linkList.value = res
      total.value = res.length
    } else {
      linkList.value = []
      total.value = 0
    }
  } catch (error) {
    ElMessage.error(error.message || '加载友情链接列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleQuery = () => {
  queryParams.current = 1
  loadLinkList()
}

// 重置
const handleReset = () => {
  queryParams.current = 1
  queryParams.name = ''
  loadLinkList()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增链接'
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑链接'
  formData.id = row.id
  formData.name = row.name
  formData.url = row.url
  formData.avatar = row.avatar || ''
  formData.description = row.description || ''
  formData.sortOrder = row.sortOrder || 0
  formData.status = row.status !== undefined ? row.status : 1
  dialogVisible.value = true
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除友情链接"${row.name}"吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteFriendLink(row.id)
      ElMessage.success('删除成功')
      loadLinkList()
    } catch (error) {
      ElMessage.error(error.message || '删除失败')
    }
  }).catch(() => {})
}

// 自动填充图标地址
const handleAutoFillAvatar = () => {
  if (!formData.url) {
    ElMessage.warning('请先填写链接地址')
    return
  }
  
  try {
    const url = new URL(formData.url)
    const faviconUrl = `${url.protocol}//${url.host}/favicon.ico`
    formData.avatar = faviconUrl
    ElMessage.success('已自动填充图标地址')
  } catch (error) {
    ElMessage.error('链接地址格式不正确')
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      const data = {
        name: formData.name,
        url: formData.url,
        avatar: formData.avatar || null,
        description: formData.description,
        sortOrder: formData.sortOrder,
        status: formData.status
      }

      if (formData.id) {
        // 编辑
        await updateFriendLink(formData.id, data)
        ElMessage.success('更新成功')
      } else {
        // 新增
        await createFriendLink(data)
        ElMessage.success('创建成功')
      }

      dialogVisible.value = false
      loadLinkList()
    } catch (error) {
      ElMessage.error(error.message || '操作失败')
    } finally {
      submitLoading.value = false
    }
  })
}

// 对话框关闭
const handleDialogClose = () => {
  formRef.value?.resetFields()
  formData.id = null
  formData.name = ''
  formData.url = ''
  formData.avatar = ''
  formData.description = ''
  formData.sortOrder = 0
  formData.status = 1
}

onMounted(() => {
  loadLinkList()
})
</script>

<style scoped lang="scss">
.friendlink-manage {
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

  .form-tip {
    margin-left: 10px;
    font-size: 12px;
    color: #909399;
  }
}

// 暗黑模式
:global(.dark) .friendlink-manage {
  .page-header h2 {
    color: #e0e0e0;
  }
}
</style>
