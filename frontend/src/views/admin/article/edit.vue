<template>
  <div class="article-edit">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>编辑文章</h2>
      <div class="header-actions">
        <el-button @click="$router.back()">
          <el-icon><Back /></el-icon>
          返回
        </el-button>
        <el-button @click="handleSaveDraft" :loading="draftLoading">
          <el-icon><Document /></el-icon>
          保存草稿
        </el-button>
        <el-button type="primary" @click="handlePublish" :loading="publishLoading">
          <el-icon><Check /></el-icon>
          发布文章
        </el-button>
      </div>
    </div>

    <!-- 加载状态 -->
    <el-card v-if="loading" class="loading-card" shadow="never">
      <div class="loading-content">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>加载文章数据中...</span>
      </div>
    </el-card>

    <!-- 文章表单 -->
    <el-card v-else class="form-card" shadow="never">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="文章标题" prop="title">
          <el-input
            v-model="formData.title"
            placeholder="请输入文章标题"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="文章摘要" prop="summary">
          <el-input
            v-model="formData.summary"
            type="textarea"
            :rows="3"
            placeholder="请输入文章摘要（选填，不填则自动截取正文前200字）"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="文章分类" prop="categoryId">
          <el-select
            v-model="formData.categoryId"
            placeholder="请选择分类"
            style="width: 200px"
          >
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="文章标签" prop="tagIds">
          <el-select
            v-model="formData.tagIds"
            multiple
            placeholder="请选择标签（可多选）"
            style="width: 400px"
          >
            <el-option
              v-for="tag in tags"
              :key="tag.id"
              :label="tag.name"
              :value="tag.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="封面图片">
          <el-upload
            class="cover-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleCoverSuccess"
            :before-upload="beforeCoverUpload"
          >
            <img v-if="formData.coverImage" :src="formData.coverImage" class="cover-image" />
            <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">建议尺寸：800x450，支持 jpg、png 格式，大小不超过 2MB</div>
        </el-form-item>

        <el-form-item label="文章内容" prop="content" class="editor-item">
          <div id="vditor" class="vditor-container"></div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Document, Check, Plus, Loading } from '@element-plus/icons-vue'
import Vditor from 'vditor'
import 'vditor/dist/index.css'
import { getArticleById, updateArticle } from '@/api/article'
import { getCategoryList } from '@/api/category'
import { getTagList } from '@/api/tag'
import { getToken } from '@/utils/auth'

const router = useRouter()
const route = useRoute()

// 文章ID
const articleId = ref(route.params.id)

// 上传配置
const uploadUrl = import.meta.env.VITE_APP_UPLOAD_URL
const uploadHeaders = {
  Authorization: `Bearer ${getToken()}`
}

// 表单引用
const formRef = ref(null)
const loading = ref(true)
const draftLoading = ref(false)
const publishLoading = ref(false)

// Vditor 实例
let vditor = null

// 表单数据
const formData = reactive({
  title: '',
  summary: '',
  content: '',
  coverImage: '',
  categoryId: null,
  tagIds: [],
  status: 0 // 0-草稿 1-发布 2-归档
})

// 表单验证规则
const formRules = {
  title: [
    { required: true, message: '请输入文章标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度为2-100个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择文章分类', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入文章内容', trigger: 'blur' }
  ]
}

// 分类和标签
const categories = ref([])
const tags = ref([])

// 初始化 Vditor
const initVditor = () => {
  vditor = new Vditor('vditor', {
    height: 600,
    placeholder: '请输入文章内容...',
    theme: 'classic',
    mode: 'wysiwyg', // 所见即所得模式
    toolbarConfig: {
      pin: true
    },
    cache: {
      enable: false
    },
    upload: {
      url: uploadUrl,
      headers: uploadHeaders,
      fieldName: 'file',
      format(files, responseText) {
        const response = JSON.parse(responseText)
        if (response.code === 200) {
          return JSON.stringify({
            code: 0,
            data: {
              errFiles: [],
              succMap: {
                [files[0].name]: response.data
              }
            }
          })
        }
        return JSON.stringify({
          code: 1,
          msg: response.message || '上传失败'
        })
      }
    },
    after: () => {
      // 编辑器初始化完成后，设置内容
      if (formData.content) {
        vditor.setValue(formData.content)
      }
    }
  })
}

// 加载文章数据
const loadArticle = async () => {
  try {
    loading.value = true
    const article = await getArticleById(articleId.value)
    
    // 填充表单数据
    formData.title = article.title || ''
    formData.summary = article.summary || ''
    formData.content = article.content || ''
    formData.coverImage = article.coverImage || ''
    formData.categoryId = article.categoryId || null
    formData.status = article.status || 0
    
    // 填充标签ID列表
    if (article.tags && article.tags.length > 0) {
      formData.tagIds = article.tags.map(tag => tag.id)
    } else {
      formData.tagIds = []
    }
    
    // 如果编辑器已初始化，设置内容
    if (vditor) {
      vditor.setValue(formData.content)
    }
  } catch (error) {
    console.error('加载文章失败：', error)
    ElMessage.error('加载文章失败')
    router.back()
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

// 封面上传成功
const handleCoverSuccess = (response) => {
  if (response.code === 200) {
    formData.coverImage = response.data
    ElMessage.success('封面上传成功')
  } else {
    ElMessage.error(response.message || '封面上传失败')
  }
}

// 封面上传前校验
const beforeCoverUpload = (file) => {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('封面图片只能是 JPG 或 PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('封面图片大小不能超过 2MB!')
    return false
  }
  return true
}

// 保存草稿
const handleSaveDraft = async () => {
  if (!formRef.value) return

  // 获取编辑器内容
  formData.content = vditor.getValue()

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    draftLoading.value = true
    try {
      const data = {
        ...formData,
        status: 0 // 草稿状态
      }
      await updateArticle(articleId.value, data)
      ElMessage.success('草稿保存成功')
      router.push('/admin/article/list')
    } catch (error) {
      console.error('保存草稿失败：', error)
    } finally {
      draftLoading.value = false
    }
  })
}

// 发布文章
const handlePublish = async () => {
  if (!formRef.value) return

  // 获取编辑器内容
  formData.content = vditor.getValue()

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    publishLoading.value = true
    try {
      const data = {
        ...formData,
        status: 1 // 发布状态
      }
      await updateArticle(articleId.value, data)
      ElMessage.success('文章更新成功')
      router.push('/admin/article/list')
    } catch (error) {
      console.error('更新文章失败：', error)
    } finally {
      publishLoading.value = false
    }
  })
}

onMounted(async () => {
  // 先加载分类和标签
  await Promise.all([
    loadCategories(),
    loadTags()
  ])
  
  // 初始化编辑器
  initVditor()
  
  // 加载文章数据
  await loadArticle()
})

onBeforeUnmount(() => {
  if (vditor) {
    vditor.destroy()
  }
})
</script>

<style scoped lang="scss">
.article-edit {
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

    .header-actions {
      display: flex;
      gap: 10px;
    }
  }

  .loading-card {
    :deep(.el-card__body) {
      padding: 60px 30px;
    }

    .loading-content {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 16px;
      color: #909399;

      .el-icon {
        font-size: 32px;
      }

      span {
        font-size: 14px;
      }
    }
  }

  .form-card {
    :deep(.el-card__body) {
      padding: 30px;
    }

    .editor-item {
      :deep(.el-form-item__content) {
        line-height: normal;
      }
    }

    .vditor-container {
      border: 1px solid #dcdfe6;
      border-radius: 4px;
    }

    .cover-uploader {
      :deep(.el-upload) {
        border: 1px dashed #d9d9d9;
        border-radius: 6px;
        cursor: pointer;
        position: relative;
        overflow: hidden;
        transition: all 0.3s;

        &:hover {
          border-color: #409eff;
        }
      }

      .cover-image {
        width: 400px;
        height: 225px;
        display: block;
        object-fit: cover;
      }

      .cover-uploader-icon {
        font-size: 28px;
        color: #8c939d;
        width: 400px;
        height: 225px;
        text-align: center;
        line-height: 225px;
      }
    }

    .upload-tip {
      font-size: 12px;
      color: #909399;
      margin-top: 8px;
    }
  }
}

// 暗黑模式
:global(.dark) .article-edit {
  .page-header h2 {
    color: #e0e0e0;
  }

  .vditor-container {
    border-color: #4a4a4a;
  }

  .loading-content {
    color: #a0a0a0;
  }
}
</style>
