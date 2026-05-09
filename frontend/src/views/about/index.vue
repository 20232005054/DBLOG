<template>
  <div class="about-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <h1 class="page-title">关于</h1>
      <p class="page-subtitle">了解更多关于我和这个博客的信息</p>
    </div>

    <Loading v-if="loading" />
    <div v-else class="about-content">
      <!-- 个人信息卡片 -->
      <el-card class="profile-card" shadow="hover">
        <div class="profile-content">
          <div class="profile-avatar">
            <el-avatar :size="120" class="avatar">
              {{ siteConfig.authorName?.charAt(0) || 'A' }}
            </el-avatar>
          </div>
          <div class="profile-info">
            <h2 class="profile-name">{{ siteConfig.authorName || '博主' }}</h2>
            <p class="profile-title">{{ siteConfig.authorTitle || '全栈开发工程师' }}</p>
            <p class="profile-desc">{{ siteConfig.authorDesc || '热爱技术，热爱生活' }}</p>
            
            <!-- 社交链接 -->
            <div class="social-links">
              <el-button
                v-if="siteConfig.github"
                circle
                :icon="'link'"
                @click="openLink(siteConfig.github)"
                title="GitHub"
              >
                <el-icon><Link /></el-icon>
              </el-button>
              <el-button
                v-if="siteConfig.email"
                circle
                :icon="'message'"
                @click="openEmail(siteConfig.email)"
                title="Email"
              >
                <el-icon><Message /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 关于博客 -->
      <el-card class="section-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <el-icon class="header-icon"><Reading /></el-icon>
            <span>关于博客</span>
          </div>
        </template>
        <div class="section-content">
          <p class="about-text">
            {{ siteConfig.siteDescription || '这是一个记录技术、分享知识的个人博客。' }}
          </p>
          <div class="site-stats">
            <div class="stat-item">
              <div class="stat-value">{{ statistics.articleCount || 0 }}</div>
              <div class="stat-label">文章</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ statistics.categoryCount || 0 }}</div>
              <div class="stat-label">分类</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ statistics.tagCount || 0 }}</div>
              <div class="stat-label">标签</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ formatViewCount(statistics.totalViews) }}</div>
              <div class="stat-label">访问</div>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 技能特长 -->
      <el-card class="section-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <el-icon class="header-icon"><TrophyBase /></el-icon>
            <span>技能特长</span>
          </div>
        </template>
        <div class="section-content">
          <div class="skills-grid">
            <div
              v-for="skill in skills"
              :key="skill.name"
              class="skill-item"
            >
              <div class="skill-name">{{ skill.name }}</div>
              <el-progress
                :percentage="skill.level"
                :color="skill.color"
                :stroke-width="8"
              />
            </div>
          </div>
        </div>
      </el-card>

      <!-- 友情链接 -->
      <el-card class="section-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <el-icon class="header-icon"><Link /></el-icon>
            <span>友情链接</span>
          </div>
        </template>
        <div class="section-content">
          <Empty v-if="friendLinks.length === 0" description="暂无友情链接" />
          <div v-else class="friend-links-grid">
            <a
              v-for="link in friendLinks"
              :key="link.id"
              :href="link.url"
              target="_blank"
              rel="noopener noreferrer"
              class="friend-link-item"
            >
              <div class="link-avatar">
                <el-avatar :size="50" :src="link.avatar">
                  {{ link.name?.charAt(0) || 'L' }}
                </el-avatar>
              </div>
              <div class="link-info">
                <div class="link-name">{{ link.name }}</div>
                <div class="link-desc">{{ link.description }}</div>
              </div>
            </a>
          </div>
        </div>
      </el-card>

      <!-- 联系方式 -->
      <el-card class="section-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <el-icon class="header-icon"><ChatDotRound /></el-icon>
            <span>联系我</span>
          </div>
        </template>
        <div class="section-content">
          <div class="contact-info">
            <div v-if="siteConfig.email" class="contact-item">
              <el-icon class="contact-icon"><Message /></el-icon>
              <span class="contact-label">邮箱：</span>
              <a :href="`mailto:${siteConfig.email}`" class="contact-value">
                {{ siteConfig.email }}
              </a>
            </div>
            <div v-if="siteConfig.github" class="contact-item">
              <el-icon class="contact-icon"><Link /></el-icon>
              <span class="contact-label">GitHub：</span>
              <a :href="siteConfig.github" target="_blank" rel="noopener noreferrer" class="contact-value">
                {{ siteConfig.github }}
              </a>
            </div>
            <div class="contact-item">
              <el-icon class="contact-icon"><ChatLineRound /></el-icon>
              <span class="contact-label">留言板：</span>
              <router-link to="/message" class="contact-value">
                前往留言板
              </router-link>
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getSiteConfigMap } from '@/api/siteConfig'
import { getFriendLinkList } from '@/api/friendLink'
import { getStatistics } from '@/api/statistics'
import Loading from '@/components/common/Loading.vue'
import Empty from '@/components/common/Empty.vue'
import {
  Reading,
  TrophyBase,
  Link,
  Message,
  ChatDotRound,
  ChatLineRound
} from '@element-plus/icons-vue'

const loading = ref(false)
const siteConfig = reactive({})
const friendLinks = ref([])
const statistics = reactive({})

// 技能列表（可以从配置中读取，这里先硬编码）
const skills = ref([
  { name: 'Java / Spring Boot', level: 90, color: '#67C23A' },
  { name: 'Vue.js / React', level: 85, color: '#409EFF' },
  { name: 'MySQL / Redis', level: 80, color: '#E6A23C' },
  { name: 'Docker / K8s', level: 75, color: '#F56C6C' },
  { name: 'Python / AI', level: 70, color: '#909399' }
])

// 格式化访问量
const formatViewCount = (count) => {
  if (!count) return '0'
  if (count < 10000) return count.toString()
  return (count / 10000).toFixed(1) + 'w'
}

// 打开链接
const openLink = (url) => {
  window.open(url, '_blank', 'noopener,noreferrer')
}

// 打开邮箱
const openEmail = (email) => {
  window.location.href = `mailto:${email}`
}

// 加载网站配置
const loadSiteConfig = async () => {
  try {
    const res = await getSiteConfigMap()
    console.log('网站配置响应数据：', res)
    
    // 后端返回 Map 对象
    if (res && typeof res === 'object') {
      Object.assign(siteConfig, res)
    } else {
      console.error('响应数据格式错误，期望对象，实际：', res)
    }
  } catch (error) {
    console.error('加载网站配置失败：', error)
  }
}

// 加载友情链接
const loadFriendLinks = async () => {
  try {
    const res = await getFriendLinkList()
    console.log('友情链接响应数据：', res)
    
    // 后端返回数组
    if (Array.isArray(res)) {
      // 后端已经过滤了启用的友情链接，直接使用
      friendLinks.value = res
    } else {
      console.error('响应数据格式错误，期望数组，实际：', res)
      friendLinks.value = []
    }
  } catch (error) {
    console.error('加载友情链接失败：', error)
  }
}

// 加载统计信息
const loadStatistics = async () => {
  try {
    const res = await getStatistics()
    console.log('统计信息响应数据：', res)
    
    // 后端返回对象
    if (res && typeof res === 'object') {
      Object.assign(statistics, res)
    } else {
      console.error('响应数据格式错误，期望对象，实际：', res)
    }
  } catch (error) {
    console.error('加载统计信息失败：', error)
  }
}

// 加载所有数据
const loadData = async () => {
  loading.value = true
  try {
    await Promise.all([
      loadSiteConfig(),
      loadFriendLinks(),
      loadStatistics()
    ])
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.about-page {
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

  .about-content {
    display: flex;
    flex-direction: column;
    gap: 30px;

    .section-card {
      .card-header {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 18px;
        font-weight: 600;

        .header-icon {
          color: #409EFF;
          font-size: 20px;
        }
      }
    }

    .profile-card {
      .profile-content {
        display: flex;
        align-items: center;
        gap: 40px;
        padding: 20px;

        .profile-avatar {
          flex-shrink: 0;

          .avatar {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            font-size: 48px;
            font-weight: bold;
          }
        }

        .profile-info {
          flex: 1;

          .profile-name {
            font-size: 28px;
            font-weight: bold;
            margin: 0 0 10px;
            color: #303133;
          }

          .profile-title {
            font-size: 16px;
            color: #409EFF;
            margin: 0 0 15px;
          }

          .profile-desc {
            font-size: 15px;
            color: #606266;
            line-height: 1.8;
            margin: 0 0 20px;
          }

          .social-links {
            display: flex;
            gap: 15px;
          }
        }
      }
    }

    .section-content {
      .about-text {
        font-size: 15px;
        color: #606266;
        line-height: 1.8;
        margin: 0 0 30px;
      }

      .site-stats {
        display: grid;
        grid-template-columns: repeat(4, 1fr);
        gap: 20px;

        .stat-item {
          text-align: center;
          padding: 20px;
          background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
          border-radius: 12px;

          .stat-value {
            font-size: 32px;
            font-weight: bold;
            color: #409EFF;
            margin-bottom: 8px;
          }

          .stat-label {
            font-size: 14px;
            color: #606266;
          }
        }
      }

      .skills-grid {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 25px;

        .skill-item {
          .skill-name {
            font-size: 15px;
            color: #303133;
            margin-bottom: 10px;
            font-weight: 500;
          }
        }
      }

      .friend-links-grid {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
        gap: 20px;

        .friend-link-item {
          display: flex;
          align-items: center;
          gap: 15px;
          padding: 20px;
          background: #fff;
          border: 1px solid #e4e7ed;
          border-radius: 12px;
          text-decoration: none;
          transition: all 0.3s;
          box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

          &:hover {
            border-color: #409EFF;
            transform: translateY(-5px);
            box-shadow: 0 8px 20px rgba(64, 158, 255, 0.15);
          }

          .link-avatar {
            flex-shrink: 0;

            :deep(.el-avatar) {
              background: #fff;
              border: 2px solid #e4e7ed;
              
              img {
                width: 100%;
                height: 100%;
                object-fit: contain;
                padding: 5px;
              }
            }
          }

          .link-info {
            flex: 1;
            min-width: 0;

            .link-name {
              font-size: 16px;
              font-weight: 600;
              color: #303133;
              margin-bottom: 8px;
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;
            }

            .link-desc {
              font-size: 13px;
              color: #909399;
              line-height: 1.5;
              overflow: hidden;
              text-overflow: ellipsis;
              display: -webkit-box;
              -webkit-line-clamp: 2;
              -webkit-box-orient: vertical;
            }
          }
        }
      }

      .contact-info {
        display: flex;
        flex-direction: column;
        gap: 20px;

        .contact-item {
          display: flex;
          align-items: center;
          gap: 10px;
          font-size: 15px;

          .contact-icon {
            color: #409EFF;
            font-size: 20px;
          }

          .contact-label {
            color: #606266;
            font-weight: 500;
          }

          .contact-value {
            color: #409EFF;
            text-decoration: none;

            &:hover {
              text-decoration: underline;
            }
          }
        }
      }
    }
  }
}

// 暗黑模式
:global(.dark) .about-page {
  .page-header {
    .page-title {
      color: #e0e0e0;
    }
  }

  .about-content {
    .profile-card {
      .profile-content {
        .profile-info {
          .profile-name {
            color: #e0e0e0;
          }

          .profile-desc {
            color: #b0b0b0;
          }
        }
      }
    }

    .section-content {
      .about-text {
        color: #b0b0b0;
      }

      .site-stats {
        .stat-item {
          background: linear-gradient(135deg, #3a3a3a 0%, #2d2d2d 100%);

          .stat-label {
            color: #b0b0b0;
          }
        }
      }

      .skills-grid {
        .skill-item {
          .skill-name {
            color: #e0e0e0;
          }
        }
      }

      .friend-links-grid {
        .friend-link-item {
          background: #2d2d2d;
          border-color: #3a3a3a;

          &:hover {
            border-color: #409EFF;
            background: #2d2d2d;
          }

          .link-avatar {
            :deep(.el-avatar) {
              background: #3a3a3a;
              border-color: #4a4a4a;
            }
          }

          .link-info {
            .link-name {
              color: #e0e0e0;
            }
          }
        }
      }

      .contact-info {
        .contact-item {
          .contact-label {
            color: #b0b0b0;
          }
        }
      }
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .about-page {
    .page-header {
      .page-title {
        font-size: 24px;
      }
    }

    .about-content {
      .profile-card {
        .profile-content {
          flex-direction: column;
          text-align: center;
          gap: 20px;

          .profile-info {
            .profile-name {
              font-size: 24px;
            }

            .social-links {
              justify-content: center;
            }
          }
        }
      }

      .section-content {
        .site-stats {
          grid-template-columns: repeat(2, 1fr);
        }

        .skills-grid {
          grid-template-columns: 1fr;
        }

        .friend-links-grid {
          grid-template-columns: 1fr;
        }
      }
    }
  }
}
</style>
