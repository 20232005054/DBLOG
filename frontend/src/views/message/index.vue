<template>
  <div class="message-board-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <h1 class="page-title">留言板</h1>
      <p class="page-subtitle">欢迎留下您的足迹，分享您的想法</p>
    </div>

    <!-- 发表留言区域 -->
    <div class="message-form-section">
      <el-card class="form-card">
        <template #header>
          <div class="card-header">
            <el-icon class="header-icon"><EditPen /></el-icon>
            <span>发表留言</span>
          </div>
        </template>
        
        <el-form :model="messageForm" :rules="messageRules" ref="messageFormRef">
          <el-form-item prop="content">
            <el-input
              v-model="messageForm.content"
              type="textarea"
              :rows="4"
              placeholder="说点什么吧..."
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
          
          <el-form-item>
            <el-button
              type="primary"
              :loading="submitting"
              @click="handleSubmit"
            >
              <el-icon><Position /></el-icon>
              发表留言
            </el-button>
            <el-button @click="handleReset">
              <el-icon><RefreshLeft /></el-icon>
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>

    <!-- 留言列表 -->
    <div class="message-list-section">
      <div class="section-header">
        <h2 class="section-title">
          <el-icon><ChatDotRound /></el-icon>
          留言列表
          <span class="count">({{ total }})</span>
        </h2>
      </div>

      <Loading v-if="loading" />
      <Empty v-else-if="!loading && messageList.length === 0" description="还没有留言，快来抢沙发吧~" />
      <div v-else class="message-list">
        <div
          v-for="message in messageList"
          :key="message.id"
          class="message-item"
        >
          <!-- 留言头像 -->
          <div class="message-avatar">
            <el-avatar :size="50">
              {{ message.nickname?.charAt(0) || 'U' }}
            </el-avatar>
          </div>

          <!-- 留言内容 -->
          <div class="message-content">
            <div class="message-header">
              <span class="message-nickname">{{ message.nickname || '匿名用户' }}</span>
              <span class="message-time">{{ formatTime(message.createdAt) }}</span>
            </div>
            
            <div class="message-text">{{ message.content }}</div>

            <div class="message-actions">
              <el-button text size="small" @click="handleReply(message)">
                <el-icon><ChatLineRound /></el-icon>
                回复
              </el-button>
            </div>

            <!-- 回复列表 -->
            <div v-if="message.replies && message.replies.length > 0" class="reply-list">
              <div
                v-for="reply in message.replies"
                :key="reply.id"
                class="reply-item"
              >
                <div class="reply-avatar">
                  <el-avatar :size="36">
                    {{ reply.nickname?.charAt(0) || 'U' }}
                  </el-avatar>
                </div>
                <div class="reply-content">
                  <div class="reply-header">
                    <span class="reply-nickname">{{ reply.nickname || '匿名用户' }}</span>
                    <span class="reply-time">{{ formatTime(reply.createdAt) }}</span>
                  </div>
                  <div class="reply-text">{{ reply.content }}</div>
                </div>
              </div>
            </div>

            <!-- 回复表单 -->
            <div v-if="replyingTo === message.id" class="reply-form">
              <el-input
                v-model="replyForm.content"
                type="textarea"
                :rows="3"
                placeholder="写下你的回复..."
                maxlength="500"
                show-word-limit
              />
              <div class="reply-form-actions">
                <el-button
                  type="primary"
                  size="small"
                  :loading="replySubmitting"
                  @click="handleSubmitReply(message.id)"
                >
                  发送回复
                </el-button>
                <el-button size="small" @click="handleCancelReply">
                  取消
                </el-button>
              </div>
            </div>
          </div>
        </div>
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
import { ElMessage } from 'element-plus'
import { getMessageList, createMessage } from '@/api/message'
import Loading from '@/components/common/Loading.vue'
import Empty from '@/components/common/Empty.vue'
import Pagination from '@/components/common/Pagination.vue'
import {
  EditPen,
  Position,
  RefreshLeft,
  ChatDotRound,
  ChatLineRound
} from '@element-plus/icons-vue'

const loading = ref(false)
const submitting = ref(false)
const replySubmitting = ref(false)
const messageList = ref([])
const total = ref(0)
const replyingTo = ref(null)

const messageFormRef = ref(null)

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 20
})

// 留言表单
const messageForm = reactive({
  content: ''
})

// 回复表单
const replyForm = reactive({
  content: ''
})

// 表单验证规则
const messageRules = {
  content: [
    { required: true, message: '请输入留言内容', trigger: 'blur' },
    { min: 1, max: 500, message: '留言内容长度在 1 到 500 个字符', trigger: 'blur' }
  ]
}

// 格式化时间
const formatTime = (dateStr) => {
  if (!dateStr) return ''
  
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now - date
  
  // 1分钟内
  if (diff < 60000) {
    return '刚刚'
  }
  // 1小时内
  if (diff < 3600000) {
    return Math.floor(diff / 60000) + '分钟前'
  }
  // 24小时内
  if (diff < 86400000) {
    return Math.floor(diff / 3600000) + '小时前'
  }
  // 7天内
  if (diff < 604800000) {
    return Math.floor(diff / 86400000) + '天前'
  }
  
  // 超过7天显示具体日期
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hour = String(date.getHours()).padStart(2, '0')
  const minute = String(date.getMinutes()).padStart(2, '0')
  
  // 如果是今年，不显示年份
  if (year === now.getFullYear()) {
    return `${month}-${day} ${hour}:${minute}`
  }
  
  return `${year}-${month}-${day} ${hour}:${minute}`
}

// 加载留言列表
// 后端接口：GET /api/messages?current=1&size=20
// 返回类型：Result<PageResult<MessageBoardVO>>
// 响应拦截器返回：PageResult对象 {total: Long, list: List<MessageBoardVO>}
const loadMessages = async () => {
  loading.value = true
  try {
    const res = await getMessageList(queryParams)
    console.log('留言列表响应数据：', res)
    
    // 后端返回 PageResult：{total, list}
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
    ElMessage.error('加载留言列表失败')
  } finally {
    loading.value = false
  }
}

// 发表留言
const handleSubmit = async () => {
  if (!messageFormRef.value) return
  
  await messageFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitting.value = true
    try {
      await createMessage({
        content: messageForm.content,
        parentId: null
      })
      
      ElMessage.success('留言发表成功')
      
      // 重置表单
      messageForm.content = ''
      messageFormRef.value.resetFields()
      
      // 重新加载第一页
      queryParams.current = 1
      await loadMessages()
    } catch (error) {
      console.error('发表留言失败：', error)
      ElMessage.error('发表留言失败')
    } finally {
      submitting.value = false
    }
  })
}

// 重置表单
const handleReset = () => {
  if (messageFormRef.value) {
    messageFormRef.value.resetFields()
  }
  messageForm.content = ''
}

// 回复留言
const handleReply = (message) => {
  replyingTo.value = message.id
  replyForm.content = ''
}

// 取消回复
const handleCancelReply = () => {
  replyingTo.value = null
  replyForm.content = ''
}

// 提交回复
const handleSubmitReply = async (parentId) => {
  if (!replyForm.content.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  
  replySubmitting.value = true
  try {
    await createMessage({
      content: replyForm.content,
      parentId: parentId
    })
    
    ElMessage.success('回复发表成功')
    
    // 重置回复表单
    replyingTo.value = null
    replyForm.content = ''
    
    // 重新加载当前页
    await loadMessages()
  } catch (error) {
    console.error('发表回复失败：', error)
    ElMessage.error('发表回复失败')
  } finally {
    replySubmitting.value = false
  }
}

// 分页切换
const handlePageChange = (page) => {
  queryParams.current = page
  loadMessages()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(() => {
  loadMessages()
})
</script>

<style scoped lang="scss">
.message-board-page {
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

  .message-form-section {
    margin-bottom: 40px;

    .form-card {
      .card-header {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 16px;
        font-weight: 600;

        .header-icon {
          color: #409EFF;
        }
      }

      :deep(.el-card__body) {
        padding: 20px;
      }
    }
  }

  .message-list-section {
    .section-header {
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

    .message-list {
      .message-item {
        display: flex;
        gap: 15px;
        padding: 20px;
        background: #fff;
        border-radius: 8px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
        margin-bottom: 20px;

        .message-avatar {
          flex-shrink: 0;
        }

        .message-content {
          flex: 1;
          min-width: 0;

          .message-header {
            display: flex;
            align-items: center;
            justify-content: space-between;
            margin-bottom: 10px;

            .message-nickname {
              font-size: 16px;
              font-weight: 600;
              color: #303133;
            }

            .message-time {
              font-size: 13px;
              color: #909399;
            }
          }

          .message-text {
            font-size: 15px;
            color: #606266;
            line-height: 1.8;
            margin-bottom: 15px;
            word-break: break-word;
          }

          .message-actions {
            display: flex;
            gap: 15px;
          }

          .reply-list {
            margin-top: 20px;
            padding-top: 20px;
            border-top: 1px solid #ebeef5;

            .reply-item {
              display: flex;
              gap: 12px;
              margin-bottom: 15px;

              &:last-child {
                margin-bottom: 0;
              }

              .reply-avatar {
                flex-shrink: 0;
              }

              .reply-content {
                flex: 1;
                min-width: 0;

                .reply-header {
                  display: flex;
                  align-items: center;
                  justify-content: space-between;
                  margin-bottom: 8px;

                  .reply-nickname {
                    font-size: 14px;
                    font-weight: 600;
                    color: #606266;
                  }

                  .reply-time {
                    font-size: 12px;
                    color: #909399;
                  }
                }

                .reply-text {
                  font-size: 14px;
                  color: #606266;
                  line-height: 1.6;
                  word-break: break-word;
                }
              }
            }
          }

          .reply-form {
            margin-top: 15px;
            padding: 15px;
            background: #f5f7fa;
            border-radius: 8px;

            .reply-form-actions {
              display: flex;
              gap: 10px;
              margin-top: 10px;
            }
          }
        }
      }
    }
  }
}

// 暗黑模式
:global(.dark) .message-board-page {
  .page-header {
    .page-title {
      color: #e0e0e0;
    }
  }

  .message-form-section {
    .form-card {
      :deep(.el-card__body) {
        background: #2d2d2d;
      }
    }
  }

  .message-list-section {
    .section-header {
      .section-title {
        color: #e0e0e0;
      }
    }

    .message-list {
      .message-item {
        background: #2d2d2d;

        .message-content {
          .message-header {
            .message-nickname {
              color: #e0e0e0;
            }
          }

          .message-text {
            color: #b0b0b0;
          }

          .reply-list {
            border-top-color: #3a3a3a;

            .reply-item {
              .reply-content {
                .reply-header {
                  .reply-nickname {
                    color: #b0b0b0;
                  }
                }

                .reply-text {
                  color: #b0b0b0;
                }
              }
            }
          }

          .reply-form {
            background: #3a3a3a;
          }
        }
      }
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .message-board-page {
    .page-header {
      .page-title {
        font-size: 24px;
      }
    }

    .message-list-section {
      .section-header {
        .section-title {
          font-size: 20px;
        }
      }

      .message-list {
        .message-item {
          padding: 15px;

          .message-avatar {
            :deep(.el-avatar) {
              width: 40px;
              height: 40px;
            }
          }

          .message-content {
            .message-header {
              flex-direction: column;
              align-items: flex-start;
              gap: 5px;
            }

            .reply-list {
              .reply-item {
                .reply-avatar {
                  :deep(.el-avatar) {
                    width: 32px;
                    height: 32px;
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
</style>
