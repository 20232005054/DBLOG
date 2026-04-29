import DefaultLayout from '@/layouts/DefaultLayout.vue'
import AdminLayout from '@/layouts/AdminLayout.vue'
import BlankLayout from '@/layouts/BlankLayout.vue'

export default [
  // 前台路由（使用 DefaultLayout）
  {
    path: '/',
    component: DefaultLayout,
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/home/index.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'article/:id',
        name: 'ArticleDetail',
        component: () => import('@/views/article/detail.vue'),
        meta: { title: '文章详情' }
      },
      {
        path: 'articles',
        name: 'ArticleList',
        component: () => import('@/views/article/list.vue'),
        meta: { title: '文章列表' }
      },
      {
        path: 'archive',
        name: 'Archive',
        component: () => import('@/views/archive/index.vue'),
        meta: { title: '归档' }
      },
      {
        path: 'category/:id?',
        name: 'Category',
        component: () => import('@/views/category/index.vue'),
        meta: { title: '分类' }
      },
      {
        path: 'tag/:id?',
        name: 'Tag',
        component: () => import('@/views/tag/index.vue'),
        meta: { title: '标签' }
      },
      {
        path: 'message',
        name: 'Message',
        component: () => import('@/views/message/index.vue'),
        meta: { title: '留言板' }
      },
      {
        path: 'about',
        name: 'About',
        component: () => import('@/views/about/index.vue'),
        meta: { title: '关于' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/user/profile.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      }
    ]
  },

  // 后台管理路由（使用 AdminLayout）
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        redirect: '/admin/dashboard'
      },
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/dashboard.vue'),
        meta: { title: '仪表盘' }
      },
      {
        path: 'article/list',
        name: 'AdminArticleList',
        component: () => import('@/views/admin/article/list.vue'),
        meta: { title: '文章列表' }
      },
      {
        path: 'article/create',
        name: 'AdminArticleCreate',
        component: () => import('@/views/admin/article/create.vue'),
        meta: { title: '创建文章' }
      },
      {
        path: 'article/edit/:id',
        name: 'AdminArticleEdit',
        component: () => import('@/views/admin/article/edit.vue'),
        meta: { title: '编辑文章' }
      },
      {
        path: 'category',
        name: 'AdminCategory',
        component: () => import('@/views/admin/category/index.vue'),
        meta: { title: '分类管理' }
      },
      {
        path: 'tag',
        name: 'AdminTag',
        component: () => import('@/views/admin/tag/index.vue'),
        meta: { title: '标签管理' }
      },
      {
        path: 'comment',
        name: 'AdminComment',
        component: () => import('@/views/admin/comment/index.vue'),
        meta: { title: '评论管理' }
      },
      {
        path: 'message',
        name: 'AdminMessage',
        component: () => import('@/views/admin/message/index.vue'),
        meta: { title: '留言管理' }
      },
      {
        path: 'friendLink',
        name: 'AdminFriendLink',
        component: () => import('@/views/admin/friendLink/index.vue'),
        meta: { title: '友情链接' }
      },
      {
        path: 'config',
        name: 'AdminConfig',
        component: () => import('@/views/admin/config/index.vue'),
        meta: { title: '网站配置' }
      },
      {
        path: 'user',
        name: 'AdminUser',
        component: () => import('@/views/admin/user/index.vue'),
        meta: { title: '用户管理' }
      }
    ]
  },

  // 独立页面路由（使用 BlankLayout）
  {
    path: '/login',
    component: BlankLayout,
    children: [
      {
        path: '',
        name: 'Login',
        component: () => import('@/views/user/login.vue'),
        meta: { title: '登录' }
      }
    ]
  },
  {
    path: '/register',
    component: BlankLayout,
    children: [
      {
        path: '',
        name: 'Register',
        component: () => import('@/views/user/register.vue'),
        meta: { title: '注册' }
      }
    ]
  },

  // 404 页面
  {
    path: '/:pathMatch(.*)*',
    component: BlankLayout,
    children: [
      {
        path: '',
        name: 'NotFound',
        component: () => import('@/views/error/404.vue'),
        meta: { title: '页面不存在' }
      }
    ]
  }
]
