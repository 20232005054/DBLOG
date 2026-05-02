<template>
  <div class="message-manage">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>留言管理</h2>
      <el-tag type="info" size="large">
        共 {{ total }} 条留言
      </el-tag>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true">
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据列表 -->
    <el-card class="table-card" shadow="never">
      <div v-loading="loading" class="message-list">
        <el-empty v-if="!loading && messageList.length === 0" description="暂无留言" />
        
        <div v-for="message in messageList" :key="message.id" class="message-item">
          <!-- 主留言 -->
          <div class="message-main">
            <div class="message-header">
              <div class="user-info">
                <el-avatar :size="40" class="avatar">
                  {{ message.nickname.charAt(0) }}
                </el-avatar>
                <div class="info">
                  <div class="nickname">{{ message.nickname }}</div>
                  <div class="time">{{ formatDate(message.createdAt) }}</div>
                </div>
              </div>
              <el-button type="danger" link @click="handleDelete(message)">
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
            <div class="message-content">
              {{ message.content }}
            </div>
          </div>

          <!-- 回复列表 -->
          <div v-if="message.replies && message.replies.length > 0" class="reply-list">
            <div v-for="reply in message.replies" :key="reply.id" class="reply-item">
              <div class="reply-header">
                <div class="user-info">
                  <el-avatar :size="32" class="avatar">
                    {{ reply.nickname.charAt(0) }}
                  </el-avatar>
                  <div class="info">
                    <div class="nickname">{{ reply.nickname }}</div>
                    <div class="time">{{ formatDate(reply.createdAt) }}</div>
                  </div>
                </div>
                <el-button type="danger" link size="small" @click="handleDelete(reply)">
                  <el-icon><Delete /></el-icon>
                  删除
                </el-button>
              </div>
              <div class="reply-content">
                {{ reply.content }}
              </div>
            </div>
          </div>
        </div>
      </div>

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
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Delete } from '@element-plus/icons-vue'
import { getMessageList, deleteMessage } from '@/api/message'
import { formatDate } from '@/utils/format'

// 后端接口：GET /api/messages?current=1&size=20
// 返回类型：Result<PageResult<MessageBoardVO>>
// 响应拦截器返回：PageResult对象 {total: Long, list: List<MessageBoardVO>}

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 20
})

// 数据
const loading = ref(false)
const messageList = ref([])
const total = ref(0)

// 加载留言列表
const loadMessageList = async () => {
  loading.value = true
  try {
    const res = await getMessageList(queryParams)
    console.log('留言列表响应数据：', res)
    
    // 后端返回 PageResult 对象：{total: Long, list: List<MessageBoardVO>}
    if (res && typeof res === 'object' && 'list' in res) {
      messageList.value = res.list || []
      total.value = res.total || 0
    } else {
      console.error('响应数据格式错误，期望 PageResult 对象，实际：', res)
      messageList.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('加载留言列表失败：', error)
    ElMessage.error(error.message || '加载留言列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleQuery = () => {
  queryParams.current = 1
  loadMessageList()
}

// 删除留言
const handleDelete = (message) => {
  ElMessageBox.confirm(
    `确定要删除"${message.nickname}"的留言吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteMessage(message.id)
      ElMessage.success('删除成功')
      loadMessageList()
    } catch (error) {
      ElMessage.error(error.message || '删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  loadMessageList()
})
</script>

<style scoped lang="scss">
.message-manage {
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

    .message-list {
      min-height: 400px;

      .message-item {
        margin-bottom: 20px;
        padding: 20px;
        background: #f5f7fa;
        border-radius: 8px;

        &:last-child {
          margin-bottom: 0;
        }

        .message-main {
          .message-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 12px;

            .user-info {
              display: flex;
              align-items: center;
              gap: 12px;

              .avatar {
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                color: #fff;
                font-weight: bold;
              }

              .info {
                .nickname {
                  font-size: 14px;
                  font-weight: 600;
                  color: #303133;
                  margin-bottom: 4px;
                }

                .time {
                  font-size: 12px;
                  color: #909399;
                }
              }
            }
          }

          .message-content {
            padding-left: 52px;
            font-size: 14px;
            line-height: 1.6;
            color: #606266;
            white-space: pre-wrap;
            word-break: break-word;
          }
        }

        .reply-list {
          margin-top: 16px;
          padding-left: 52px;

          .reply-item {
            margin-bottom: 12px;
            padding: 12px;
            background: #fff;
            border-radius: 6px;
            border: 1px solid #e4e7ed;

            &:last-child {
              margin-bottom: 0;
            }

            .reply-header {
              display: flex;
              justify-content: space-between;
              align-items: center;
              margin-bottom: 8px;

              .user-info {
                display: flex;
                align-items: center;
                gap: 10px;

                .avatar {
                  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
                  color: #fff;
                  font-weight: bold;
                }

                .info {
                  .nickname {
                    font-size: 13px;
                    font-weight: 600;
                    color: #303133;
                    margin-bottom: 2px;
                  }

                  .time {
                    font-size: 11px;
                    color: #909399;
                  }
                }
              }
            }

            .reply-content {
              padding-left: 42px;
              font-size: 13px;
              line-height: 1.5;
              color: #606266;
              white-space: pre-wrap;
              word-break: break-word;
            }
          }
        }
      }
    }

    .pagination-container {
      display: flex;
      justify-content: center;
      margin-top: 20px;
    }
  }
}

// 暗黑模式
:global(.dark) .message-manage {
  .page-header h2 {
    color: #e0e0e0;
  }

  .table-card {
    .message-list {
      .message-item {
        background: #1a1a1a;

        .message-main {
          .message-header {
            .user-info {
              .info {
                .nickname {
                  color: #e0e0e0;
                }
              }
            }
          }

          .message-content {
            color: #b0b0b0;
          }
        }

        .reply-list {
          .reply-item {
            background: #2a2a2a;
            border-color: #3a3a3a;

            .reply-header {
              .user-info {
                .info {
                  .nickname {
                    color: #e0e0e0;
                  }
                }
              }
            }

            .reply-content {
              color: #b0b0b0;
            }
          }
        }
      }
    }
  }
}
</style>
