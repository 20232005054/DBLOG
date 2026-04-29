<template>
  <div class="comment-list">
    <div class="comment-header">
      <h3>评论 ({{ total }})</h3>
    </div>

    <!-- 评论列表 -->
    <div class="comment-items" v-if="comments.length">
      <div
        v-for="comment in comments"
        :key="comment.id"
        class="comment-item"
      >
        <div class="comment-avatar">
          <el-avatar :size="40">{{ comment.nickname?.charAt(0) }}</el-avatar>
        </div>
        <div class="comment-content">
          <div class="comment-info">
            <span class="nickname">{{ comment.nickname }}</span>
            <span class="date">{{ formatDateTime(comment.createdAt) }}</span>
          </div>
          <div class="comment-text">{{ comment.content }}</div>
          <div class="comment-actions">
            <el-button
              text
              size="small"
              @click="$emit('reply', comment)"
            >
              回复
            </el-button>
            <el-button
              v-if="canDelete(comment)"
              text
              size="small"
              type="danger"
              @click="$emit('delete', comment.id)"
            >
              删除
            </el-button>
          </div>

          <!-- 子评论 -->
          <div v-if="comment.children && comment.children.length" class="comment-replies">
            <div
              v-for="reply in comment.children"
              :key="reply.id"
              class="comment-item reply-item"
            >
              <div class="comment-avatar">
                <el-avatar :size="32">{{ reply.nickname?.charAt(0) }}</el-avatar>
              </div>
              <div class="comment-content">
                <div class="comment-info">
                  <span class="nickname">{{ reply.nickname }}</span>
                  <span class="date">{{ formatDateTime(reply.createdAt) }}</span>
                </div>
                <div class="comment-text">{{ reply.content }}</div>
                <div class="comment-actions">
                  <el-button
                    text
                    size="small"
                    @click="$emit('reply', reply)"
                  >
                    回复
                  </el-button>
                  <el-button
                    v-if="canDelete(reply)"
                    text
                    size="small"
                    type="danger"
                    @click="$emit('delete', reply.id)"
                  >
                    删除
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <Empty v-else description="暂无评论，快来抢沙发吧~" />

    <!-- 分页 -->
    <div class="comment-pagination" v-if="total > pageSize">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from '@/stores/user'
import { formatDateTime } from '@/utils/format'
import Empty from '@/components/common/Empty.vue'

const props = defineProps({
  comments: {
    type: Array,
    default: () => []
  },
  total: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['reply', 'delete', 'page-change'])

const userStore = useUserStore()
const currentPage = ref(1)
const pageSize = ref(10)

const canDelete = (comment) => {
  if (!userStore.isLogin) return false
  // 管理员可以删除所有评论，用户只能删除自己的评论
  return userStore.isAdmin || comment.userId === userStore.userInfo?.id
}

const handlePageChange = (page) => {
  emit('page-change', { current: page, size: pageSize.value })
}

const handleSizeChange = (size) => {
  emit('page-change', { current: 1, size })
}
</script>

<style scoped lang="scss">
.comment-list {
  .comment-header {
    margin-bottom: 20px;
    padding-bottom: 15px;
    border-bottom: 2px solid #ebeef5;

    h3 {
      margin: 0;
      font-size: 18px;
      color: #303133;
    }
  }

  .comment-items {
    .comment-item {
      display: flex;
      gap: 15px;
      padding: 20px 0;
      border-bottom: 1px solid #ebeef5;

      &:last-child {
        border-bottom: none;
      }

      .comment-avatar {
        flex-shrink: 0;
      }

      .comment-content {
        flex: 1;

        .comment-info {
          display: flex;
          align-items: center;
          gap: 15px;
          margin-bottom: 8px;

          .nickname {
            font-size: 14px;
            font-weight: bold;
            color: #303133;
          }

          .date {
            font-size: 12px;
            color: #909399;
          }
        }

        .comment-text {
          font-size: 14px;
          color: #606266;
          line-height: 1.6;
          margin-bottom: 10px;
          word-break: break-all;
        }

        .comment-actions {
          display: flex;
          gap: 10px;
        }

        .comment-replies {
          margin-top: 15px;
          padding-left: 20px;
          border-left: 2px solid #ebeef5;

          .reply-item {
            padding: 15px 0;
            border-bottom: 1px solid #f5f5f5;

            &:last-child {
              border-bottom: none;
            }
          }
        }
      }
    }
  }

  .comment-pagination {
    margin-top: 30px;
    display: flex;
    justify-content: center;
  }
}

// 暗黑模式
:global(.dark) .comment-list {
  .comment-header {
    border-bottom-color: #3a3a3a;

    h3 {
      color: #e0e0e0;
    }
  }

  .comment-items .comment-item {
    border-bottom-color: #3a3a3a;

    .comment-content {
      .comment-info .nickname {
        color: #e0e0e0;
      }

      .comment-text {
        color: #b0b0b0;
      }

      .comment-replies {
        border-left-color: #3a3a3a;

        .reply-item {
          border-bottom-color: #2d2d2d;
        }
      }
    }
  }
}
</style>
