<template>
  <div class="tag-manage">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>标签管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新增标签
      </el-button>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="标签名称">
          <el-input
            v-model="queryParams.name"
            placeholder="请输入标签名称"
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
        :data="tagList"
        border
        stripe
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="标签名称" min-width="150">
          <template #default="{ row }">
            <el-tag 
              :style="{ 
                backgroundColor: row.color || '#409EFF',
                color: getContrastColor(row.color || '#409EFF'),
                borderColor: row.color || '#409EFF'
              }"
            >
              {{ row.name }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="color" label="颜色" width="150">
          <template #default="{ row }">
            <div class="color-display">
              <span 
                class="color-block" 
                :style="{ 
                  backgroundColor: row.color || '#409EFF',
                  color: getContrastColor(row.color || '#409EFF')
                }"
              >
                <span class="color-check">✓</span>
              </span>
              <span class="color-text">{{ row.color || '#409EFF' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="articleCount" label="文章数" width="120" align="center">
          <template #default="{ row }">
            <el-tag type="info">{{ row.articleCount || 0 }}</el-tag>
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
      width="500px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="标签名称" prop="name">
          <el-input
            v-model="formData.name"
            placeholder="请输入标签名称（2-20字符）"
            maxlength="20"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="标签颜色" prop="color">
          <div class="color-picker-wrapper">
            <el-color-picker
              v-model="formData.color"
              :predefine="predefineColors"
            />
            <span 
              class="color-preview" 
              :style="{ 
                backgroundColor: formData.color,
                color: getContrastColor(formData.color)
              }"
            >
              {{ formData.color }}
            </span>
          </div>
          <div class="color-tip">提示：选择标签的背景颜色，文字颜色会自动适配</div>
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
import { Plus, Search, Refresh, Edit, Delete } from '@element-plus/icons-vue'
import { getTagList, createTag, updateTag, deleteTag } from '@/api/tag'
import { formatDate } from '@/utils/format'
import { getContrastColor, isValidHexColor, normalizeHexColor } from '@/utils/color'

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 10,
  name: ''
})

// 数据
const loading = ref(false)
const tagList = ref([])
const total = ref(0)

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增标签')
const submitLoading = ref(false)
const formRef = ref(null)

// 表单数据
const formData = reactive({
  id: null,
  name: '',
  color: '#409EFF'  // 默认颜色
})

// 预定义颜色
const predefineColors = [
  '#409EFF',  // 蓝色
  '#67C23A',  // 绿色
  '#E6A23C',  // 橙色
  '#F56C6C',  // 红色
  '#909399',  // 灰色
  '#00D7FF',  // 青色
  '#FF00FF',  // 紫色
  '#FFD700',  // 金色
  '#FF69B4',  // 粉色
  '#8B4513'   // 棕色
]

// 表单验证规则
const formRules = {
  name: [
    { required: true, message: '请输入标签名称', trigger: 'blur' },
    { min: 2, max: 20, message: '标签名称长度为2-20个字符', trigger: 'blur' }
  ],
  color: [
    { required: true, message: '请选择标签颜色', trigger: 'change' }
  ]
}

// 加载标签列表
const loadTagList = async () => {
  loading.value = true
  try {
    const params = {
      current: queryParams.current,
      size: queryParams.size
    }
    if (queryParams.name) {
      params.name = queryParams.name
    }
    const res = await getTagList(params)
    // 后端返回的是数组，不是分页对象
    if (Array.isArray(res)) {
      tagList.value = res
      total.value = res.length
    } else {
      tagList.value = []
      total.value = 0
    }
  } catch (error) {
    ElMessage.error(error.message || '加载标签列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleQuery = () => {
  queryParams.current = 1
  loadTagList()
}

// 重置
const handleReset = () => {
  queryParams.current = 1
  queryParams.name = ''
  loadTagList()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增标签'
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑标签'
  formData.id = row.id
  formData.name = row.name
  formData.color = row.color || '#409EFF'  // 如果没有颜色，使用默认值
  dialogVisible.value = true
}

// 删除
const handleDelete = (row) => {
  if (row.articleCount > 0) {
    ElMessage.warning('该标签下还有文章，无法删除')
    return
  }

  ElMessageBox.confirm(
    `确定要删除标签"${row.name}"吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteTag(row.id)
      ElMessage.success('删除成功')
      loadTagList()
    } catch (error) {
      ElMessage.error(error.message || '删除失败')
    }
  }).catch(() => {})
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    // 验证颜色格式
    if (!isValidHexColor(formData.color)) {
      ElMessage.error('请选择有效的颜色')
      return
    }

    submitLoading.value = true
    try {
      const data = {
        name: formData.name,
        color: normalizeHexColor(formData.color)  // 标准化颜色值
      }

      if (formData.id) {
        // 编辑
        await updateTag(formData.id, data)
        ElMessage.success('更新成功')
      } else {
        // 新增
        await createTag(data)
        ElMessage.success('创建成功')
      }

      dialogVisible.value = false
      loadTagList()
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
  formData.color = '#409EFF'  // 重置为默认颜色
}

onMounted(() => {
  loadTagList()
})
</script>

<style scoped lang="scss">
.tag-manage {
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
:global(.dark) .tag-manage {
  .page-header h2 {
    color: #e0e0e0;
  }
  
  .color-display {
    .color-text {
      color: #e0e0e0;
    }
  }
}

.color-display {
  display: flex;
  align-items: center;
  gap: 10px;
  
  .color-block {
    position: relative;
    width: 40px;
    height: 24px;
    border-radius: 4px;
    border: 1px solid #dcdfe6;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .color-check {
      font-size: 14px;
      font-weight: bold;
      opacity: 0.8;
    }
  }
  
  .color-text {
    font-size: 12px;
    color: #606266;
    font-family: 'Courier New', monospace;
  }
}

.color-picker-wrapper {
  display: flex;
  align-items: center;
  gap: 15px;
}

.color-preview {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 6px 16px;
  border-radius: 4px;
  font-size: 13px;
  font-family: 'Courier New', monospace;
  font-weight: 500;
  border: 1px solid rgba(0, 0, 0, 0.1);
  min-width: 80px;
}

.color-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
  line-height: 1.5;
}
</style>
