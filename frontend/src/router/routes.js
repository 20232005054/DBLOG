export default [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/home/index.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/article/:id',
    name: 'ArticleDetail',
    component: () => import('@/views/article/detail.vue'),
    meta: { title: '文章详情' }
  },
  {
    path: '/articles',
    name: 'ArticleList',
    component: () => import('@/views/article/list.vue'),
    meta: { title: '文章列表' }
  },
  {
    path: '/archive',
    name: 'Archive',
    component: () => import('@/views/archive/index.vue'),
    meta: { title: '归档' }
  },
  {
    path: '/category/:id?',
    name: 'Category',
    component: () => import('@/views/category/index.vue'),
    meta: { title: '分类' }
  },
  {
    path: '/tag/:id?',
    name: 'Tag',
    component: () => import('@/views/tag/index.vue'),
    meta: { title: '标签' }
  },
  {
    path: '/message',
    name: 'Message',
    component: () => import('@/views/message/index.vue'),
    meta: { title: '留言板' }
  },
  {
    path: '/about',
    name: 'About',
    component: () => import('@/views/about/index.vue'),
    meta: { title: '关于' }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/user/login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/user/register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/user/profile.vue'),
    meta: { title: '个人中心', requiresAuth: true }
  },
  // 后台管理路由
  {
    path: '/admin',
    name: 'Admin',
    redirect: '/admin/dashboard',
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/dashboard',
    name: 'AdminDashboard',
    component: () => import('@/views/admin/dashboard.vue'),
    meta: { title: '仪表盘', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/article/list',
    name: 'AdminArticleList',
    component: () => import('@/views/admin/article/list.vue'),
    meta: { title: '文章管理', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/article/create',
    name: 'AdminArticleCreate',
    component: () => import('@/views/admin/article/create.vue'),
    meta: { title: '创建文章', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/article/edit/:id',
    name: 'AdminArticleEdit',
    component: () => import('@/views/admin/article/edit.vue'),
    meta: { title: '编辑文章', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/category',
    name: 'AdminCategory',
    component: () => import('@/views/admin/category/index.vue'),
    meta: { title: '分类管理', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/tag',
    name: 'AdminTag',
    component: () => import('@/views/admin/tag/index.vue'),
    meta: { title: '标签管理', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/comment',
    name: 'AdminComment',
    component: () => import('@/views/admin/comment/index.vue'),
    meta: { title: '评论管理', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/message',
    name: 'AdminMessage',
    component: () => import('@/views/admin/message/index.vue'),
    meta: { title: '留言管理', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/friendLink',
    name: 'AdminFriendLink',
    component: () => import('@/views/admin/friendLink/index.vue'),
    meta: { title: '友情链接', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/config',
    name: 'AdminConfig',
    component: () => import('@/views/admin/config/index.vue'),
    meta: { title: '网站配置', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/admin/user',
    name: 'AdminUser',
    component: () => import('@/views/admin/user/index.vue'),
    meta: { title: '用户管理', requiresAuth: true, requiresAdmin: true }
  },
  // 404 页面
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在' }
  }
]
