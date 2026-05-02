<template>
  <div class="config-manage">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>网站配置</h2>
      <div class="header-actions">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增配置
        </el-button>
        <el-button type="success" @click="handleBatchSave">
          <el-icon><Check /></el-icon>
          批量保存
        </el-button>
      </div>
    </div>

    <!-- 配置列表 -->
    <el-card class="config-card" shadow="never">
      <div v-loading="loading" class="config-list">
        <el-empty v-if="!loading && configList.length === 0" description="暂无配置数据" />
        
        <div v-for="(config, index) in configList" :key="config.id || `new-${index}`" class="config-item">
          <div class="config-header">
            <div class="config-info">
              <el-tag v-if="!config.id" type="success" size="small">新增</el-tag>
              <span class="config-key">{{ config.configKey || '未设置' }}</span>
              <span v-if="config.updatedAt" class="update-time">
                更新于 {{ formatDate(config.updatedAt) }}
              </span>
            </div>
            <div class="config-actions">
              <el-button type="primary" link @click="handleEdit(config, index)">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button type="danger" link @click="handleDelete(config, index)">
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </div>
          
          <div class="config-content">
            <div class="config-row">
              <span class="label">配置键：</span>
              <span class="value">{{ config.configKey || '-' }}</span>
            </div>
            <div class="config-row">
              <span class="label">配置值：</span>
              <span class="value">{{ config.configValue || '-' }}</span>
            </div>
            <div v-if="config.description" class="config-row">
              <span class="label">描述：</span>
              <span class="value description">{{ config.description }}</span>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 编辑对话框 -->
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
        <el-form-item label="配置键" prop="configKey">
          <el-input
            v-model="formData.configKey"
            placeholder="请输入配置键，如：site_name"
            :disabled="isEdit && formData.id"
          />
          <div class="form-tip">配置键一旦创建不可修改</div>
        </el-form-item>
        
        <el-form-item label="配置值" prop="configValue">
          <el-input
            v-model="formData.configValue"
            type="textarea"
            :rows="4"
            placeholder="请输入配置值"
          />
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入配置描述（可选）"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Check, Edit, Delete } from '@element-plus/icons-vue'
import { getSiteConfigList, saveOrUpdateConfig, batchUpdateConfigs, deleteConfig } from '@/api/siteConfig'
import { formatDate } from '@/utils/format'

// 后端接口：GET /api/site-config/list
// 返回类型：Result<List<SiteConfigVO>>
// 响应拦截器返回：List<SiteConfigVO>（数组）
// SiteConfigVO字段：id, configKey, configValue, description, updatedAt

// 数据
const loading = ref(false)
const configList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增配置')
const isEdit = ref(false)
const currentIndex = ref(-1)
const formRef = ref(null)

// 表单数据
const formData = reactive({
  id: null,
  configKey: '',
  configValue: '',
  description: ''
})

// 表单验证规则
const formRules = {
  configKey: [
    { required: true, message: '请输入配置键', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '配置键只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  configValue: [
    { required: true, message: '请输入配置值', trigger: 'blur' }
  ]
}

// 加载配置列表
const loadConfigList = async () => {
  loading.value = true
  try {
    const res = await getSiteConfigList()
    console.log('配置列表响应数据：', res)
    
    // 后端返回 List<SiteConfigVO>（数组）
    if (Array.isArray(res)) {
      configList.value = res
    } else {
      console.error('响应数据格式错误，期望数组，实际：', res)
      configList.value = []
    }
  } catch (error) {
    console.error('加载配置列表失败：', error)
    ElMessage.error(error.message || '加载配置列表失败')
  } finally {
    loading.value = false
  }
}

// 新增配置
const handleAdd = () => {
  dialogTitle.value = '新增配置'
  isEdit.value = false
  currentIndex.value = -1
  resetForm()
  dialogVisible.value = true
}

// 编辑配置
const handleEdit = (config, index) => {
  dialogTitle.value = '编辑配置'
  isEdit.value = true
  currentIndex.value = index
  
  formData.id = config.id
  formData.configKey = config.configKey
  formData.configValue = config.configValue
  formData.description = config.description || ''
  
  dialogVisible.value = true
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      const data = {
        configKey: formData.configKey,
        configValue: formData.configValue,
        description: formData.description || undefined
      }
      
      await saveOrUpdateConfig(data)
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      loadConfigList()
    } catch (error) {
      ElMessage.error(error.message || '操作失败')
    }
  })
}

// 删除配置
const handleDelete = (config, index) => {
  // 如果是新增的未保存配置，直接从列表移除
  if (!config.id) {
    configList.value.splice(index, 1)
    ElMessage.success('已移除')
    return
  }
  
  ElMessageBox.confirm(
    `确定要删除配置"${config.configKey}"吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteConfig(config.id)
      ElMessage.success('删除成功')
      loadConfigList()
    } catch (error) {
      ElMessage.error(error.message || '删除失败')
    }
  }).catch(() => {})
}

// 批量保存
const handleBatchSave = () => {
  if (configList.value.length === 0) {
    ElMessage.warning('没有可保存的配置')
    return
  }
  
  ElMessageBox.confirm(
    '确定要批量保存所有配置吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(async () => {
    try {
      const dataList = configList.value.map(config => ({
        configKey: config.configKey,
        configValue: config.configValue,
        description: config.description || undefined
      }))
      
      await batchUpdateConfigs(dataList)
      ElMessage.success('批量保存成功')
      loadConfigList()
    } catch (error) {
      ElMessage.error(error.message || '批量保存失败')
    }
  }).catch(() => {})
}

// 重置表单
const resetForm = () => {
  formData.id = null
  formData.configKey = ''
  formData.configValue = ''
  formData.description = ''
  
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

// 对话框关闭
const handleDialogClose = () => {
  resetForm()
}

onMounted(() => {
  loadConfigList()
})
</script>

<style scoped lang="scss">
.config-manage {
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
      gap: 12px;
    }
  }

  .config-card {
    :deep(.el-card__body) {
      padding: 20px;
    }

    .config-list {
      min-height: 400px;

      .config-item {
        margin-bottom: 16px;
        padding: 20px;
        background: #f5f7fa;
        border-radius: 8px;
        border: 1px solid #e4e7ed;
        transition: all 0.3s;

        &:hover {
          border-color: #409eff;
          box-shadow: 0 2px 12px rgba(64, 158, 255, 0.1);
        }

        &:last-child {
          margin-bottom: 0;
        }

        .config-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 16px;
          padding-bottom: 12px;
          border-bottom: 1px solid #e4e7ed;

          .config-info {
            display: flex;
            align-items: center;
            gap: 12px;

            .config-key {
              font-size: 16px;
              font-weight: 600;
              color: #303133;
            }

            .update-time {
              font-size: 12px;
              color: #909399;
            }
          }

          .config-actions {
            display: flex;
            gap: 8px;
          }
        }

        .config-content {
          .config-row {
            display: flex;
            margin-bottom: 8px;
            font-size: 14px;

            &:last-child {
              margin-bottom: 0;
            }

            .label {
              min-width: 80px;
              color: #909399;
              font-weight: 500;
            }

            .value {
              flex: 1;
              color: #606266;
              word-break: break-all;

              &.description {
                color: #909399;
                font-style: italic;
              }
            }
          }
        }
      }
    }
  }

  .form-tip {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
  }
}

// 暗黑模式
:global(.dark) .config-manage {
  .page-header h2 {
    color: #e0e0e0;
  }

  .config-card {
    .config-list {
      .config-item {
        background: #1a1a1a;
        border-color: #3a3a3a;

        &:hover {
          border-color: #79bbff;
          box-shadow: 0 2px 12px rgba(121, 187, 255, 0.1);
        }

        .config-header {
          border-bottom-color: #3a3a3a;

          .config-info {
            .config-key {
              color: #e0e0e0;
            }
          }
        }

        .config-content {
          .config-row {
            .value {
              color: #b0b0b0;

              &.description {
                color: #909399;
              }
            }
          }
        }
      }
    }
  }

  .form-tip {
    color: #909399;
  }
}
</style>
