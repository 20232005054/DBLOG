<template>
  <div class="comment-manage">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>评论管理</h2>
      <el-tag type="info" size="large">
        共 {{ total }} 条评论
      </el-tag>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="文章筛选">
          <el-select
            v-model="queryParams.articleId"
            placeholder="全部文章"
            filterable
            clearable
            style="width: 300px"
            @change="handleQuery"
          >
            <el-option
              v-for="article in articleList"
              :key="article.id"
              :label="`[ID: ${article.id}] ${article.title}`"
              :value="article.id"
            >
              <span style="color: #67c23a; font-weight: 400;">ID:{{ article.id }} </span>
              <span style="margin-left: 8px;">{{ article.title }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="queryParams.keyword"
            placeholder="搜索昵称或内容"
            clearable
            style="width: 200px"
            @keyup.enter="handleQuery"
            @clear="handleQuery"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据列表 -->
    <el-card class="table-card" shadow="never">
      <div v-loading="loading" class="comment-list">
        <el-empty v-if="!loading && commentList.length === 0" description="暂无评论数据" />
        
        <div v-for="comment in commentList" :key="comment.id" class="comment-item">
          <!-- 主评论 -->
          <div class="comment-main">
            <div class="comment-header">
              <div class="user-info">
                <el-avatar :size="40" class="avatar">
                  {{ comment.nickname.charAt(0) }}
                </el-avatar>
                <div class="info">
                  <div class="nickname">{{ comment.nickname }}</div>
                  <div class="meta">
                    <span class="time">{{ formatDate(comment.createdAt) }}</span>
                    <el-divider direction="vertical" />
                    <span class="article-id">
                      ID: {{ comment.articleId }}
                    </span>
                    <el-divider direction="vertical" />
                    <span class="article-title">
                      文章：{{ comment.articleTitle || '未知' }}
                    </span>
                  </div>
                </div>
              </div>
              <el-button type="danger" link @click="handleDelete(comment)">
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
            <div class="comment-content">
              {{ comment.content }}
            </div>
          </div>

          <!-- 回复列表 -->
          <div v-if="comment.replies && comment.replies.length > 0" class="reply-list">
            <div class="reply-header-label">
              <el-icon><ChatDotRound /></el-icon>
              {{ comment.replies.length }} 条回复
            </div>
            <div v-for="reply in comment.replies" :key="reply.id" class="reply-item">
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
import { Search, Refresh, Delete, ChatDotRound } from '@element-plus/icons-vue'
import { getCommentListAdmin, deleteComment } from '@/api/comment'
import { getArticleListAdmin } from '@/api/article'
import { formatDate } from '@/utils/format'

// 后端接口：GET /api/comments/admin?current=1&size=20&articleId=1&keyword=test
// 返回类型：Result<PageResult<CommentVO>>
// 响应拦截器返回：PageResult对象 {total: Long, list: List<CommentVO>}
// CommentVO包含：id, nickname, content, createdAt, replies, articleId, articleTitle

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 20,
  articleId: null,  // 可选
  keyword: ''       // 可选
})

// 数据
const loading = ref(false)
const commentList = ref([])
const total = ref(0)
const articleList = ref([])

// 加载文章列表（用于筛选）
const loadArticleList = async () => {
  try {
    const res = await getArticleListAdmin({
      current: 1,
      size: 1000,  // 获取所有文章
      status: null  // 所有状态
    })
    if (res && typeof res === 'object' && 'list' in res) {
      articleList.value = res.list || []
    }
  } catch (error) {
    console.error('加载文章列表失败：', error)
  }
}

// 加载评论列表
const loadCommentList = async () => {
  loading.value = true
  try {
    // 构建请求参数
    const params = {
      current: queryParams.current,
      size: queryParams.size
    }
    
    // 添加可选参数
    if (queryParams.articleId) {
      params.articleId = queryParams.articleId
    }
    if (queryParams.keyword && queryParams.keyword.trim()) {
      params.keyword = queryParams.keyword.trim()
    }
    
    const res = await getCommentListAdmin(params)
    console.log('评论列表响应数据：', res)
    
    // 后端返回 PageResult 对象：{total: Long, list: List<CommentVO>}
    if (res && typeof res === 'object' && 'list' in res) {
      commentList.value = res.list || []
      total.value = res.total || 0
    } else {
      console.error('响应数据格式错误，期望 PageResult 对象，实际：', res)
      commentList.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('加载评论列表失败：', error)
    ElMessage.error(error.message || '加载评论列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleQuery = () => {
  queryParams.current = 1
  loadCommentList()
}

// 重置
const handleReset = () => {
  queryParams.articleId = null
  queryParams.keyword = ''
  queryParams.current = 1
  loadCommentList()
}

// 删除评论
const handleDelete = (comment) => {
  ElMessageBox.confirm(
    `确定要删除"${comment.nickname}"的评论吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteComment(comment.id)
      ElMessage.success('删除成功')
      loadCommentList()
    } catch (error) {
      ElMessage.error(error.message || '删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  loadArticleList()
  loadCommentList()  // 默认加载所有评论
})
</script>

<style scoped lang="scss">
.comment-manage {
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

    .comment-list {
      min-height: 400px;

      .comment-item {
        margin-bottom: 20px;
        padding: 20px;
        background: #f5f7fa;
        border-radius: 8px;

        &:last-child {
          margin-bottom: 0;
        }

        .comment-main {
          .comment-header {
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

                .meta {
                  display: flex;
                  align-items: center;
                  font-size: 12px;
                  color: #909399;

                  .time {
                    color: #909399;
                  }

                  .article-id {
                    color: #67c23a;
                    font-weight: 600;
                  }

                  .article-title {
                    color: #409eff;
                    max-width: 300px;
                    overflow: hidden;
                    text-overflow: ellipsis;
                    white-space: nowrap;
                  }

                  .el-divider {
                    margin: 0 8px;
                  }
                }
              }
            }
          }

          .comment-content {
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

          .reply-header-label {
            display: flex;
            align-items: center;
            gap: 6px;
            font-size: 13px;
            color: #909399;
            margin-bottom: 12px;
            font-weight: 500;

            .el-icon {
              font-size: 14px;
            }
          }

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
:global(.dark) .comment-manage {
  .page-header h2 {
    color: #e0e0e0;
  }

  .table-card {
    .comment-list {
      .comment-item {
        background: #1a1a1a;

        .comment-main {
          .comment-header {
            .user-info {
              .info {
                .nickname {
                  color: #e0e0e0;
                }

                .meta {
                  .article-title {
                    color: #79bbff;
                  }
                }
              }
            }
          }

          .comment-content {
            color: #b0b0b0;
          }
        }

        .reply-list {
          .reply-header-label {
            color: #909399;
          }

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
