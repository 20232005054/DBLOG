<template>
  <div class="archive-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <h1 class="page-title">文章归档</h1>
      <p class="page-subtitle" v-if="!loading">
        共 {{ totalArticles }} 篇文章，跨越 {{ archiveData.length }} 年
      </p>
    </div>

    <!-- 归档内容 -->
    <div class="archive-content">
      <Loading v-if="loading" />
      <Empty v-else-if="!loading && archiveData.length === 0" description="暂无归档文章" />
      <div v-else class="timeline">
        <!-- 年份分组 -->
        <div
          v-for="yearData in archiveData"
          :key="yearData.year"
          class="year-section"
        >
          <!-- 年份标题 -->
          <div class="year-header">
            <div class="year-title">
              <el-icon class="year-icon"><Calendar /></el-icon>
              <span class="year-text">{{ yearData.year }}</span>
              <span class="year-count">{{ getYearArticleCount(yearData) }} 篇</span>
            </div>
          </div>

          <!-- 月份分组 -->
          <div class="months-container">
            <div
              v-for="monthData in yearData.months"
              :key="monthData.month"
              class="month-section"
            >
              <!-- 月份标题 -->
              <div class="month-header">
                <div class="month-dot"></div>
                <div class="month-title">
                  {{ getMonthName(monthData.month) }}
                  <span class="month-count">({{ monthData.articles.length }})</span>
                </div>
              </div>

              <!-- 文章列表 -->
              <div class="articles-list">
                <div
                  v-for="article in monthData.articles"
                  :key="article.id"
                  class="article-item"
                  @click="goToArticle(article.id)"
                >
                  <div class="article-dot"></div>
                  <div class="article-content">
                    <h3 class="article-title">{{ article.title }}</h3>
                    <div class="article-meta">
                      <span class="article-date">
                        <el-icon><Clock /></el-icon>
                        {{ formatDate(article.publishedAt) }}
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 统计信息 -->
    <div v-if="!loading && archiveData.length > 0" class="archive-stats">
      <el-card class="stats-card">
        <div class="stats-content">
          <div class="stat-item">
            <div class="stat-icon">
              <el-icon :size="32"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ totalArticles }}</div>
              <div class="stat-label">文章总数</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon">
              <el-icon :size="32"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ archiveData.length }}</div>
              <div class="stat-label">年份跨度</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon">
              <el-icon :size="32"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ averageArticlesPerYear }}</div>
              <div class="stat-label">年均文章</div>
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getArchive } from '@/api/article'
import Loading from '@/components/common/Loading.vue'
import Empty from '@/components/common/Empty.vue'
import { Calendar, Clock, Document, TrendCharts } from '@element-plus/icons-vue'

const router = useRouter()

const loading = ref(false)
const archiveData = ref([])

// 月份名称映射
const monthNames = [
  '一月', '二月', '三月', '四月', '五月', '六月',
  '七月', '八月', '九月', '十月', '十一月', '十二月'
]

// 获取月份名称
const getMonthName = (month) => {
  return monthNames[month - 1] || month + '月'
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${month}-${day}`
}

// 计算某年的文章总数
const getYearArticleCount = (yearData) => {
  return yearData.months.reduce((total, month) => {
    return total + month.articles.length
  }, 0)
}

// 计算文章总数
const totalArticles = computed(() => {
  return archiveData.value.reduce((total, yearData) => {
    return total + getYearArticleCount(yearData)
  }, 0)
})

// 计算年均文章数
const averageArticlesPerYear = computed(() => {
  if (archiveData.value.length === 0) return 0
  return Math.round(totalArticles.value / archiveData.value.length)
})

// 加载归档数据
// 后端接口：GET /api/articles/archive
// 返回类型：Result<List<ArchiveVO>>
// 响应拦截器返回：List<ArchiveVO>（数组）
// ArchiveVO 结构：{ year: Integer, months: [{ month: Integer, articles: [{ id, title, publishedAt }] }] }
const loadArchive = async () => {
  loading.value = true
  try {
    const res = await getArchive()
    console.log('归档数据响应：', res)
    
    // 后端返回数组
    if (Array.isArray(res)) {
      archiveData.value = res
    } else {
      console.error('响应数据格式错误，期望数组，实际：', res)
      archiveData.value = []
    }
  } catch (error) {
    console.error('加载归档数据失败：', error)
  } finally {
    loading.value = false
  }
}

// 跳转到文章详情
const goToArticle = (articleId) => {
  router.push(`/article/${articleId}`)
}

onMounted(() => {
  loadArchive()
})
</script>

<style scoped lang="scss">
.archive-page {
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

  .archive-content {
    margin-bottom: 40px;

    .timeline {
      position: relative;
      padding-left: 20px;

      .year-section {
        margin-bottom: 50px;

        &:last-child {
          margin-bottom: 0;
        }

        .year-header {
          margin-bottom: 30px;

          .year-title {
            display: inline-flex;
            align-items: center;
            gap: 10px;
            padding: 12px 24px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: #fff;
            border-radius: 30px;
            font-size: 24px;
            font-weight: bold;
            box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);

            .year-icon {
              font-size: 28px;
            }

            .year-count {
              font-size: 16px;
              opacity: 0.9;
              font-weight: normal;
            }
          }
        }

        .months-container {
          position: relative;
          padding-left: 40px;

          // 时间轴竖线
          &::before {
            content: '';
            position: absolute;
            left: 0;
            top: 0;
            bottom: 0;
            width: 2px;
            background: linear-gradient(to bottom, #e4e7ed, transparent);
          }

          .month-section {
            margin-bottom: 40px;

            &:last-child {
              margin-bottom: 0;
            }

            .month-header {
              display: flex;
              align-items: center;
              gap: 15px;
              margin-bottom: 20px;

              .month-dot {
                position: absolute;
                left: -6px;
                width: 14px;
                height: 14px;
                background: #409EFF;
                border: 3px solid #fff;
                border-radius: 50%;
                box-shadow: 0 0 0 2px #409EFF;
              }

              .month-title {
                font-size: 18px;
                font-weight: 600;
                color: #409EFF;

                .month-count {
                  font-size: 14px;
                  color: #909399;
                  font-weight: normal;
                }
              }
            }

            .articles-list {
              .article-item {
                position: relative;
                margin-bottom: 15px;
                padding: 15px 20px;
                background: #fff;
                border-radius: 8px;
                box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
                cursor: pointer;
                transition: all 0.3s;

                &:hover {
                  transform: translateX(5px);
                  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);

                  .article-title {
                    color: #409EFF;
                  }
                }

                .article-dot {
                  position: absolute;
                  left: -46px;
                  top: 50%;
                  transform: translateY(-50%);
                  width: 8px;
                  height: 8px;
                  background: #909399;
                  border-radius: 50%;
                  transition: all 0.3s;
                }

                &:hover .article-dot {
                  background: #409EFF;
                  transform: translateY(-50%) scale(1.5);
                }

                .article-content {
                  .article-title {
                    font-size: 16px;
                    font-weight: 500;
                    margin: 0 0 8px;
                    color: #303133;
                    transition: color 0.3s;
                  }

                  .article-meta {
                    display: flex;
                    align-items: center;
                    gap: 15px;
                    font-size: 13px;
                    color: #909399;

                    .article-date {
                      display: flex;
                      align-items: center;
                      gap: 4px;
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

  .archive-stats {
    margin-top: 60px;

    .stats-card {
      .stats-content {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 30px;

        .stat-item {
          display: flex;
          align-items: center;
          gap: 20px;
          padding: 20px;
          background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
          border-radius: 12px;

          .stat-icon {
            display: flex;
            align-items: center;
            justify-content: center;
            width: 60px;
            height: 60px;
            background: #fff;
            border-radius: 50%;
            color: #409EFF;
          }

          .stat-info {
            flex: 1;

            .stat-value {
              font-size: 28px;
              font-weight: bold;
              color: #303133;
              margin-bottom: 5px;
            }

            .stat-label {
              font-size: 14px;
              color: #606266;
            }
          }
        }
      }
    }
  }
}

// 暗黑模式
:global(.dark) .archive-page {
  .page-header {
    .page-title {
      color: #e0e0e0;
    }
  }

  .archive-content {
    .timeline {
      .year-section {
        .months-container {
          .month-section {
            .articles-list {
              .article-item {
                background: #2d2d2d;

                .article-content {
                  .article-title {
                    color: #e0e0e0;
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  .archive-stats {
    .stats-card {
      :deep(.el-card__body) {
        background: #2d2d2d;
      }

      .stats-content {
        .stat-item {
          background: linear-gradient(135deg, #3a3a3a 0%, #2d2d2d 100%);

          .stat-icon {
            background: #3a3a3a;
          }

          .stat-info {
            .stat-value {
              color: #e0e0e0;
            }

            .stat-label {
              color: #b0b0b0;
            }
          }
        }
      }
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .archive-page {
    .page-header {
      .page-title {
        font-size: 24px;
      }
    }

    .archive-content {
      .timeline {
        padding-left: 10px;

        .year-section {
          .year-header {
            .year-title {
              padding: 10px 20px;
              font-size: 20px;

              .year-icon {
                font-size: 24px;
              }

              .year-count {
                font-size: 14px;
              }
            }
          }

          .months-container {
            padding-left: 30px;

            .month-section {
              .month-header {
                .month-dot {
                  left: -5px;
                  width: 12px;
                  height: 12px;
                }

                .month-title {
                  font-size: 16px;
                }
              }

              .articles-list {
                .article-item {
                  padding: 12px 15px;

                  .article-dot {
                    left: -36px;
                    width: 6px;
                    height: 6px;
                  }

                  .article-content {
                    .article-title {
                      font-size: 15px;
                    }
                  }
                }
              }
            }
          }
        }
      }
    }

    .archive-stats {
      .stats-card {
        .stats-content {
          grid-template-columns: 1fr;
          gap: 15px;

          .stat-item {
            padding: 15px;

            .stat-icon {
              width: 50px;
              height: 50px;

              :deep(.el-icon) {
                font-size: 24px;
              }
            }

            .stat-info {
              .stat-value {
                font-size: 24px;
              }
            }
          }
        }
      }
    }
  }
}
</style>
