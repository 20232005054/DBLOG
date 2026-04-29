<template>
  <footer class="app-footer">
    <div class="footer-container">
      <div class="footer-content">
        <p class="copyright">
          © {{ currentYear }} {{ siteConfig.siteName || '个人博客' }}. All Rights Reserved.
        </p>
        <p class="motto" v-if="siteConfig.motto">
          {{ siteConfig.motto }}
        </p>
        <div class="footer-links">
          <a href="https://github.com" target="_blank" rel="noopener">GitHub</a>
          <span class="divider">|</span>
          <router-link to="/about">关于</router-link>
          <span class="divider">|</span>
          <router-link to="/message">留言</router-link>
        </div>
      </div>
    </div>
  </footer>
</template>

<script setup>
import { computed } from 'vue'
import { useConfigStore } from '@/stores/config'

const configStore = useConfigStore()
const siteConfig = configStore.siteConfig

const currentYear = computed(() => new Date().getFullYear())
</script>

<style scoped lang="scss">
.app-footer {
  background-color: #f5f5f5;
  border-top: 1px solid #e0e0e0;
  padding: 40px 20px;
  margin-top: 60px;

  .footer-container {
    max-width: 1200px;
    margin: 0 auto;
  }

  .footer-content {
    text-align: center;

    .copyright {
      margin: 0 0 10px;
      font-size: 14px;
      color: #909399;
    }

    .motto {
      margin: 0 0 15px;
      font-size: 14px;
      color: #606266;
      font-style: italic;
    }

    .footer-links {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 10px;
      font-size: 14px;

      a {
        color: #606266;
        text-decoration: none;
        transition: color 0.3s;

        &:hover {
          color: #409EFF;
        }
      }

      .divider {
        color: #dcdfe6;
      }
    }
  }
}

// 暗黑模式
:global(.dark) .app-footer {
  background-color: #2d2d2d;
  border-top-color: #3a3a3a;

  .footer-content {
    .copyright {
      color: #909399;
    }

    .motto {
      color: #e0e0e0;
    }

    .footer-links {
      a {
        color: #e0e0e0;

        &:hover {
          color: #409EFF;
        }
      }

      .divider {
        color: #3a3a3a;
      }
    }
  }
}
</style>
