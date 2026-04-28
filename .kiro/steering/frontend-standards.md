---
inclusion: auto
---

# 前端开发规范

## 项目结构
```
frontend/src/
├── api/             # API 接口
├── assets/          # 静态资源
├── components/      # 公共组件
├── composables/     # 组合式函数
├── layouts/         # 布局组件
├── pages/           # 页面组件
├── router/          # 路由配置
├── stores/          # 状态管理
├── styles/          # 全局样式
├── types/           # TypeScript 类型
└── utils/           # 工具函数
```

## 命名规范
- **组件**：`PascalCase`（`ArticleCard.vue`）
- **文件夹**：`kebab-case`（`article-list/`）
- **变量/函数**：`camelCase`（`articleList`、`fetchArticles`）
- **常量**：`UPPER_SNAKE_CASE`（`API_BASE_URL`）
- **CSS 类**：`kebab-case`（`article-card`）

## Vue 3 组件规范

### 组合式 API
```vue
<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'

const count = ref(0)
const doubleCount = computed(() => count.value * 2)

const increment = () => {
  count.value++
}

onMounted(() => {
  console.log('组件已挂载')
})
</script>

<template>
  <div class="counter">
    <p>{{ count }}</p>
    <button @click="increment">+1</button>
  </div>
</template>

<style scoped>
.counter {
  padding: 20px;
}
</style>
```

### Props 和 Emits
```vue
<script setup lang="ts">
interface Props {
  title: string
  count?: number
}

const props = withDefaults(defineProps<Props>(), {
  count: 0
})

const emit = defineEmits<{
  update: [value: number]
  delete: []
}>()
</script>
```

## API 调用
```typescript
// api/article.ts
import request from '@/utils/request'

export const getArticles = (params: ArticleQuery) => {
  return request.get<PageResult<Article>>('/articles', { params })
}

export const createArticle = (data: ArticleDTO) => {
  return request.post<number>('/admin/articles', data)
}
```

## 状态管理 (Pinia)
```typescript
// stores/article.ts
import { defineStore } from 'pinia'

export const useArticleStore = defineStore('article', () => {
  const articles = ref<Article[]>([])
  
  const fetchArticles = async () => {
    const res = await getArticles({ page: 1, size: 10 })
    articles.value = res.data.list
  }
  
  return { articles, fetchArticles }
})
```

## 路由配置
```typescript
// router/index.ts
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    component: () => import('@/layouts/DefaultLayout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/pages/Home.vue')
      }
    ]
  }
]

export const router = createRouter({
  history: createWebHistory(),
  routes
})
```

## TypeScript 类型
```typescript
// types/article.ts
export interface Article {
  id: number
  title: string
  content: string
  createdAt: string
}

export interface ArticleQuery {
  page: number
  size: number
  keyword?: string
}
```

## 样式规范
```scss
// 使用 scoped 避免样式污染
<style scoped lang="scss">
.article-card {
  padding: 20px;
  
  &__title {
    font-size: 18px;
    font-weight: bold;
  }
  
  &__content {
    margin-top: 10px;
    color: #666;
  }
}
</style>
```

## 代码检查
- [ ] 组件是否拆分合理？
- [ ] 是否使用 TypeScript 类型？
- [ ] API 调用是否有错误处理？
- [ ] 是否有内存泄漏（未清理的定时器、监听器）？
- [ ] 样式是否使用 scoped？
- [ ] 是否有无用的 console.log？

## Git 提交
```
feat: 新增功能
fix: 修复bug
style: 样式调整
refactor: 重构
perf: 性能优化
```
