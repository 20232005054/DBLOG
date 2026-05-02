<template>
  <div class="dashboard">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <h1>欢迎回来！</h1>
      <p class="welcome-text">这是您的博客管理仪表盘</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :md="12" :lg="6">
        <el-card class="stat-card article-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="40"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.articleCount || 0 }}</div>
              <div class="stat-label">文章总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="12" :lg="6">
        <el-card class="stat-card category-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="40"><Folder /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.categoryCount || 0 }}</div>
              <div class="stat-label">分类总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="12" :lg="6">
        <el-card class="stat-card tag-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="40"><PriceTag /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.tagCount || 0 }}</div>
              <div class="stat-label">标签总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="12" :lg="6">
        <el-card class="stat-card comment-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="40"><ChatDotRound /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.commentCount || 0 }}</div>
              <div class="stat-label">评论总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 浏览量卡片 -->
    <el-row :gutter="20" class="view-row">
      <el-col :span="24">
        <el-card class="view-card" shadow="hover">
          <div class="view-content">
            <div class="view-icon">
              <el-icon :size="50"><View /></el-icon>
            </div>
            <div class="view-info">
              <div class="view-value">{{ formatNumber(statistics.viewCount || 0) }}</div>
              <div class="view-label">总浏览量</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快捷操作 -->
    <el-row :gutter="20" class="action-row">
      <el-col :span="24">
        <el-card class="action-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>快捷操作</span>
            </div>
          </template>
          <div class="action-buttons">
            <el-button type="primary" size="large" @click="goToPage('/admin/article/create')">
              <el-icon><EditPen /></el-icon>
              写文章
            </el-button>
            <el-button type="success" size="large" @click="goToPage('/admin/article/list')">
              <el-icon><Document /></el-icon>
              文章管理
            </el-button>
            <el-button type="info" size="large" @click="goToPage('/admin/category')">
              <el-icon><Folder /></el-icon>
              分类管理
            </el-button>
            <el-button type="warning" size="large" @click="goToPage('/admin/tag')">
              <el-icon><PriceTag /></el-icon>
              标签管理
            </el-button>
            <el-button type="danger" size="large" @click="goToPage('/admin/comment')">
              <el-icon><ChatDotRound /></el-icon>
              评论管理
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 系统信息 -->
    <el-row :gutter="20" class="info-row">
      <el-col :xs="24" :md="12">
        <el-card class="info-card" shadow="never">
          <template #header>
            <div class="card-header">
              <el-icon><InfoFilled /></el-icon>
              <span>系统信息</span>
            </div>
          </template>
          <div class="info-list">
            <div class="info-item">
              <span class="info-label">系统版本：</span>
              <span class="info-value">v1.0.0</span>
            </div>
            <div class="info-item">
              <span class="info-label">前端框架：</span>
              <span class="info-value">Vue 3 + Element Plus</span>
            </div>
            <div class="info-item">
              <span class="info-label">后端框架：</span>
              <span class="info-value">Spring Boot 3</span>
            </div>
            <div class="info-item">
              <span class="info-label">数据库：</span>
              <span class="info-value">MySQL 8.0</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :md="12">
        <el-card class="info-card" shadow="never">
          <template #header>
            <div class="card-header">
              <el-icon><Link /></el-icon>
              <span>快速链接</span>
            </div>
          </template>
          <div class="link-list">
            <el-link type="primary" :underline="false" @click="goToPage('/admin/config')">
              <el-icon><Setting /></el-icon>
              网站配置
            </el-link>
            <el-link type="success" :underline="false" @click="goToPage('/admin/friendLink')">
              <el-icon><Link /></el-icon>
              友情链接
            </el-link>
            <el-link type="info" :underline="false" @click="goToPage('/admin/message')">
              <el-icon><Message /></el-icon>
              留言管理
            </el-link>
            <el-link type="warning" :underline="false" @click="goToPage('/admin/user')">
              <el-icon><User /></el-icon>
              用户管理
            </el-link>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Document,
  Folder,
  PriceTag,
  ChatDotRound,
  View,
  EditPen,
  InfoFilled,
  Link,
  Setting,
  Message,
  User
} from '@element-plus/icons-vue'
import { getSiteStatistics } from '@/api/statistics'

// 后端接口：GET /api/statistics/site
// 返回类型：Result<SiteStatisticsVO>
// 响应拦截器返回：SiteStatisticsVO 对象
// SiteStatisticsVO字段：articleCount, categoryCount, tagCount, commentCount, viewCount

const router = useRouter()

// 统计数据
const statistics = reactive({
  articleCount: 0,
  categoryCount: 0,
  tagCount: 0,
  commentCount: 0,
  viewCount: 0
})

// 加载统计数据
const loadStatistics = async () => {
  try {
    const res = await getSiteStatistics()
    console.log('统计数据响应：', res)
    
    // 后端返回 SiteStatisticsVO 对象
    if (res && typeof res === 'object') {
      statistics.articleCount = res.articleCount || 0
      statistics.categoryCount = res.categoryCount || 0
      statistics.tagCount = res.tagCount || 0
      statistics.commentCount = res.commentCount || 0
      statistics.viewCount = res.viewCount || 0
    } else {
      console.error('响应数据格式错误，期望对象，实际：', res)
    }
  } catch (error) {
    console.error('加载统计数据失败：', error)
    ElMessage.error(error.message || '加载统计数据失败')
  }
}

// 格式化数字（添加千分位）
const formatNumber = (num) => {
  return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

// 跳转页面
const goToPage = (path) => {
  router.push(path)
}

onMounted(() => {
  loadStatistics()
})
</script>

<style scoped lang="scss">
.dashboard {
  .welcome-section {
    margin-bottom: 30px;
    padding: 30px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 12px;
    color: #fff;

    h1 {
      margin: 0 0 10px 0;
      font-size: 32px;
      font-weight: bold;
    }

    .welcome-text {
      margin: 0;
      font-size: 16px;
      opacity: 0.9;
    }
  }

  .stats-row {
    margin-bottom: 20px;

    .stat-card {
      margin-bottom: 20px;
      border-radius: 12px;
      transition: all 0.3s;

      &:hover {
        transform: translateY(-5px);
      }

      :deep(.el-card__body) {
        padding: 20px;
      }

      .stat-content {
        display: flex;
        align-items: center;
        gap: 20px;

        .stat-icon {
          display: flex;
          align-items: center;
          justify-content: center;
          width: 70px;
          height: 70px;
          border-radius: 12px;
          color: #fff;
        }

        .stat-info {
          flex: 1;

          .stat-value {
            font-size: 32px;
            font-weight: bold;
            color: #303133;
            margin-bottom: 5px;
          }

          .stat-label {
            font-size: 14px;
            color: #909399;
          }
        }
      }

      &.article-card .stat-icon {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }

      &.category-card .stat-icon {
        background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      }

      &.tag-card .stat-icon {
        background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
      }

      &.comment-card .stat-icon {
        background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
      }
    }
  }

  .view-row {
    margin-bottom: 20px;

    .view-card {
      border-radius: 12px;
      background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
      border: none;

      :deep(.el-card__body) {
        padding: 30px;
      }

      .view-content {
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 30px;

        .view-icon {
          display: flex;
          align-items: center;
          justify-content: center;
          width: 80px;
          height: 80px;
          background: rgba(255, 255, 255, 0.3);
          border-radius: 50%;
          color: #fff;
        }

        .view-info {
          .view-value {
            font-size: 48px;
            font-weight: bold;
            color: #fff;
            margin-bottom: 5px;
          }

          .view-label {
            font-size: 18px;
            color: #fff;
            opacity: 0.9;
          }
        }
      }
    }
  }

  .action-row {
    margin-bottom: 20px;

    .action-card {
      border-radius: 12px;

      .card-header {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
      }

      .action-buttons {
        display: flex;
        flex-wrap: wrap;
        gap: 15px;

        .el-button {
          flex: 1;
          min-width: 140px;
        }
      }
    }
  }

  .info-row {
    .info-card {
      border-radius: 12px;
      margin-bottom: 20px;

      .card-header {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 16px;
        font-weight: 600;
        color: #303133;
      }

      .info-list {
        .info-item {
          display: flex;
          justify-content: space-between;
          padding: 12px 0;
          border-bottom: 1px solid #f0f0f0;

          &:last-child {
            border-bottom: none;
          }

          .info-label {
            color: #909399;
            font-size: 14px;
          }

          .info-value {
            color: #303133;
            font-size: 14px;
            font-weight: 500;
          }
        }
      }

      .link-list {
        display: flex;
        flex-direction: column;
        gap: 15px;

        .el-link {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 14px;
          padding: 8px 12px;
          border-radius: 6px;
          transition: all 0.3s;

          &:hover {
            background: #f5f7fa;
          }
        }
      }
    }
  }
}

// 暗黑模式
:global(.dark) .dashboard {
  .welcome-section {
    background: linear-gradient(135deg, #434343 0%, #000000 100%);
  }

  .stats-row {
    .stat-card {
      .stat-content {
        .stat-info {
          .stat-value {
            color: #e0e0e0;
          }
        }
      }
    }
  }

  .action-row {
    .action-card {
      .card-header {
        color: #e0e0e0;
      }
    }
  }

  .info-row {
    .info-card {
      .card-header {
        color: #e0e0e0;
      }

      .info-list {
        .info-item {
          border-bottom-color: #3a3a3a;

          .info-value {
            color: #e0e0e0;
          }
        }
      }

      .link-list {
        .el-link {
          &:hover {
            background: #2a2a2a;
          }
        }
      }
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .dashboard {
    .welcome-section {
      padding: 20px;

      h1 {
        font-size: 24px;
      }

      .welcome-text {
        font-size: 14px;
      }
    }

    .view-row {
      .view-card {
        .view-content {
          flex-direction: column;
          gap: 20px;

          .view-info {
            text-align: center;

            .view-value {
              font-size: 36px;
            }

            .view-label {
              font-size: 16px;
            }
          }
        }
      }
    }

    .action-row {
      .action-card {
        .action-buttons {
          .el-button {
            flex: 1 1 100%;
          }
        }
      }
    }
  }
}
</style>
