# 个人博客系统 - API 接口文档

## 接口概述

**Base URL**：`http://localhost:8080/api`  
**认证方式**：JWT Token  
**请求格式**：JSON  
**响应格式**：JSON

## 通用响应格式

### 成功响应
```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### 失败响应
```json
{
  "code": 400,
  "message": "错误信息",
  "data": null
}
```

### 状态码说明
- 200：成功
- 400：请求参数错误
- 401：未授权
- 403：无权限
- 404：资源不存在
- 500：服务器错误

---

## 1. 认证接口

### 1.1 管理员登录
**接口**：`POST /auth/login`

**请求参数**：
```json
{
  "username": "admin",
  "password": "123456"
}
```

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "id": 1,
      "username": "admin",
      "nickname": "管理员",
      "role": "ADMIN"
    }
  }
}
```

---

### 1.2 退出登录
**接口**：`POST /auth/logout`

**请求头**：
```
Authorization: Bearer {token}
```

**响应**：
```json
{
  "code": 200,
  "message": "退出成功",
  "data": null
}
```

---

## 2. 文章接口

### 2.1 文章列表（前台）
**接口**：`GET /articles`

**请求参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码，默认 1 |
| size | int | 否 | 每页数量，默认 10 |
| categoryId | long | 否 | 分类 ID |
| tagId | long | 否 | 标签 ID |
| keyword | string | 否 | 搜索关键词 |
| orderBy | string | 否 | 排序字段（created_at/view_count/like_count） |

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 100,
    "list": [
      {
        "id": 1,
        "title": "文章标题",
        "summary": "文章摘要",
        "coverImage": "https://example.com/cover.jpg",
        "categoryName": "技术博客",
        "tags": ["Java", "Spring Boot"],
        "viewCount": 100,
        "likeCount": 10,
        "commentCount": 5,
        "createdAt": "2026-04-28 10:00:00",
        "publishedAt": "2026-04-28 10:00:00"
      }
    ]
  }
}
```

---

### 2.2 文章详情
**接口**：`GET /articles/{id}`

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "title": "文章标题",
    "content": "# 文章内容\n\n这是 Markdown 格式的内容",
    "summary": "文章摘要",
    "coverImage": "https://example.com/cover.jpg",
    "categoryId": 1,
    "categoryName": "技术博客",
    "tags": [
      {"id": 1, "name": "Java", "color": "#ff0000"},
      {"id": 2, "name": "Spring Boot", "color": "#00ff00"}
    ],
    "viewCount": 100,
    "likeCount": 10,
    "commentCount": 5,
    "wordCount": 1000,
    "readTime": 5,
    "createdAt": "2026-04-28 10:00:00",
    "publishedAt": "2026-04-28 10:00:00",
    "prevArticle": {
      "id": 0,
      "title": "上一篇文章"
    },
    "nextArticle": {
      "id": 2,
      "title": "下一篇文章"
    }
  }
}
```

---

### 2.3 创建文章（管理员）
**接口**：`POST /admin/articles`

**请求头**：
```
Authorization: Bearer {token}
```

**请求参数**：
```json
{
  "title": "文章标题",
  "content": "# 文章内容",
  "summary": "文章摘要",
  "coverImage": "https://example.com/cover.jpg",
  "categoryId": 1,
  "tagIds": [1, 2, 3],
  "status": 1
}
```

**响应**：
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 1
  }
}
```

---

### 2.4 更新文章（管理员）
**接口**：`PUT /admin/articles/{id}`

**请求头**：
```
Authorization: Bearer {token}
```

**请求参数**：同创建文章

**响应**：
```json
{
  "code": 200,
  "message": "更新成功",
  "data": null
}
```

---

### 2.5 删除文章（管理员）
**接口**：`DELETE /admin/articles/{id}`

**请求头**：
```
Authorization: Bearer {token}
```

**响应**：
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

---

### 2.6 文章归档
**接口**：`GET /articles/archive`

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "year": 2026,
      "months": [
        {
          "month": 4,
          "articles": [
            {
              "id": 1,
              "title": "文章标题",
              "createdAt": "2026-04-28"
            }
          ]
        }
      ]
    }
  ]
}
```

---

### 2.7 热门文章
**接口**：`GET /articles/hot`

**请求参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| limit | int | 否 | 数量，默认 10 |

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "title": "文章标题",
      "viewCount": 1000
    }
  ]
}
```

---

### 2.8 文章点赞
**接口**：`POST /articles/{id}/like`

**响应**：
```json
{
  "code": 200,
  "message": "点赞成功",
  "data": {
    "likeCount": 11
  }
}
```

---

### 2.9 取消点赞
**接口**：`DELETE /articles/{id}/like`

**响应**：
```json
{
  "code": 200,
  "message": "取消点赞成功",
  "data": {
    "likeCount": 10
  }
}
```

---

## 3. 分类接口

### 3.1 分类列表
**接口**：`GET /categories`

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "技术博客",
      "description": "技术学习与分享",
      "articleCount": 50
    }
  ]
}
```

---

### 3.2 创建分类（管理员）
**接口**：`POST /admin/categories`

**请求头**：
```
Authorization: Bearer {token}
```

**请求参数**：
```json
{
  "name": "分类名称",
  "description": "分类描述",
  "sortOrder": 1
}
```

**响应**：
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 1
  }
}
```

---

### 3.3 更新分类（管理员）
**接口**：`PUT /admin/categories/{id}`

**请求头**：
```
Authorization: Bearer {token}
```

**请求参数**：同创建分类

---

### 3.4 删除分类（管理员）
**接口**：`DELETE /admin/categories/{id}`

**请求头**：
```
Authorization: Bearer {token}
```

---

## 4. 标签接口

### 4.1 标签列表
**接口**：`GET /tags`

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "Java",
      "color": "#ff0000",
      "articleCount": 20
    }
  ]
}
```

---

### 4.2 标签云
**接口**：`GET /tags/cloud`

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "Java",
      "articleCount": 50,
      "size": "large"
    },
    {
      "id": 2,
      "name": "Python",
      "articleCount": 20,
      "size": "medium"
    }
  ]
}
```

---

### 4.3 创建标签（管理员）
**接口**：`POST /admin/tags`

**请求头**：
```
Authorization: Bearer {token}
```

**请求参数**：
```json
{
  "name": "标签名称",
  "color": "#ff0000"
}
```

---

### 4.4 更新标签（管理员）
**接口**：`PUT /admin/tags/{id}`

---

### 4.5 删除标签（管理员）
**接口**：`DELETE /admin/tags/{id}`

---

## 5. 评论接口

### 5.1 评论列表
**接口**：`GET /articles/{articleId}/comments`

**请求参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码，默认 1 |
| size | int | 否 | 每页数量，默认 20 |

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 50,
    "list": [
      {
        "id": 1,
        "nickname": "游客12345",
        "content": "评论内容",
        "createdAt": "2026-04-28 10:00:00",
        "replies": [
          {
            "id": 2,
            "nickname": "管理员",
            "content": "回复内容",
            "createdAt": "2026-04-28 10:05:00"
          }
        ]
      }
    ]
  }
}
```

---

### 5.2 发表评论
**接口**：`POST /articles/{articleId}/comments`

**请求参数**：
```json
{
  "content": "评论内容",
  "parentId": null
}
```

**说明**：
- 游客评论：昵称基于 IP 自动生成（如"游客12345"），同一 IP 昵称固定
- 登录用户：使用账号昵称
- 评论会经过 AI 自动审查（阶段 3）

**响应**：
```json
{
  "code": 200,
  "message": "评论成功",
  "data": {
    "id": 1,
    "nickname": "游客12345",
    "status": 1
  }
}
```

---

### 5.3 删除评论（管理员）
**接口**：`DELETE /admin/comments/{id}`

**请求头**：
```
Authorization: Bearer {token}
```

---

## 6. 留言板接口

### 6.1 留言列表
**接口**：`GET /messages`

**请求参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码，默认 1 |
| size | int | 否 | 每页数量，默认 20 |

**响应**：类似评论列表

---

### 6.2 发表留言
**接口**：`POST /messages`

**请求参数**：
```json
{
  "content": "留言内容",
  "parentId": null
}
```

**说明**：
- 游客留言：昵称基于 IP 自动生成（如"游客12345"）
- 登录用户：使用账号昵称

---

## 7. 友情链接接口

### 7.1 友情链接列表
**接口**：`GET /friend-links`

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "GitHub",
      "url": "https://github.com",
      "avatar": "https://github.com/logo.png",
      "description": "代码托管平台"
    }
  ]
}
```

---

### 7.2 创建友情链接（管理员）
**接口**：`POST /admin/friend-links`

**请求头**：
```
Authorization: Bearer {token}
```

**请求参数**：
```json
{
  "name": "链接名称",
  "url": "https://example.com",
  "avatar": "https://example.com/logo.png",
  "description": "描述",
  "sortOrder": 1
}
```

---

## 8. 站点配置接口

### 8.1 获取站点配置
**接口**：`GET /site/config`

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "siteName": "我的博客",
    "siteDescription": "记录生活，分享技术",
    "welcomeMessage": "欢迎来到我的博客",
    "motto": "代码改变世界",
    "backgroundImage": "https://example.com/bg.jpg",
    "backgroundMusic": "https://example.com/music.mp3",
    "theme": "light"
  }
}
```

---

### 8.2 更新站点配置（管理员）
**接口**：`PUT /admin/site/config`

**请求头**：
```
Authorization: Bearer {token}
```

**请求参数**：
```json
{
  "siteName": "我的博客",
  "welcomeMessage": "欢迎来到我的博客"
}
```

---

## 9. 统计接口

### 9.1 站点统计
**接口**：`GET /statistics/site`

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "articleCount": 100,
    "categoryCount": 5,
    "tagCount": 50,
    "commentCount": 500,
    "viewCount": 10000
  }
}
```

---

### 9.2 文章统计
**接口**：`GET /statistics/articles`

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "totalWords": 100000,
    "totalReadTime": 500,
    "hotArticles": [
      {
        "id": 1,
        "title": "文章标题",
        "viewCount": 1000
      }
    ]
  }
}
```

---

## 10. 文件上传接口

### 10.1 上传图片
**接口**：`POST /upload/image`

**请求头**：
```
Content-Type: multipart/form-data
Authorization: Bearer {token}
```

**请求参数**：
- file: 图片文件

**响应**：
```json
{
  "code": 200,
  "message": "上传成功",
  "data": {
    "url": "https://example.com/uploads/image.jpg"
  }
}
```

---

## 11. 搜索接口

### 11.1 全站搜索
**接口**：`GET /search`

**请求参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| keyword | string | 是 | 搜索关键词 |
| page | int | 否 | 页码，默认 1 |
| size | int | 否 | 每页数量，默认 10 |

**响应**：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 10,
    "list": [
      {
        "id": 1,
        "title": "文章标题",
        "summary": "文章摘要",
        "highlight": "...关键词..."
      }
    ]
  }
}
```

---

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 1001 | 用户名或密码错误 |
| 1002 | Token 无效或已过期 |
| 1003 | 无权限访问 |
| 2001 | 文章不存在 |
| 2002 | 分类不存在 |
| 2003 | 标签不存在 |
| 3001 | 参数校验失败 |
| 3002 | 文件上传失败 |
| 9999 | 系统错误 |

---

## 接口调用示例

### 使用 curl
```bash
# 登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'

# 获取文章列表
curl -X GET http://localhost:8080/api/articles?page=1&size=10

# 创建文章（需要 token）
curl -X POST http://localhost:8080/api/admin/articles \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {token}" \
  -d '{"title":"文章标题","content":"文章内容","categoryId":1,"tagIds":[1,2],"status":1}'
```

### 使用 JavaScript (Axios)
```javascript
// 登录
const login = async () => {
  const response = await axios.post('/api/auth/login', {
    username: 'admin',
    password: '123456'
  });
  const token = response.data.data.token;
  localStorage.setItem('token', token);
};

// 获取文章列表
const getArticles = async () => {
  const response = await axios.get('/api/articles', {
    params: { page: 1, size: 10 }
  });
  return response.data.data;
};

// 创建文章
const createArticle = async (article) => {
  const token = localStorage.getItem('token');
  const response = await axios.post('/api/admin/articles', article, {
    headers: { Authorization: `Bearer ${token}` }
  });
  return response.data;
};
```

---

## 更新日志

| 日期 | 版本 | 更新内容 |
|------|------|---------|
| 2026-04-28 | v1.0 | 初始版本，完成 API 接口设计 |
