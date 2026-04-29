# 第二批功能 API 接口汇总

## 1. 友情链接管理 API

### 公开接口

#### 1.1 查询启用的友情链接
```
GET /api/friend-links
```
**说明**: 查询所有启用状态的友情链接，按排序字段排序  
**权限**: 公开  
**返回**: `Result<List<FriendLinkVO>>`

---

### 管理员接口

#### 1.2 查询所有友情链接
```
GET /api/friend-links/admin
```
**说明**: 查询所有友情链接（包括禁用的）  
**权限**: 管理员  
**返回**: `Result<List<FriendLinkVO>>`

#### 1.3 创建友情链接
```
POST /api/friend-links/admin
```
**说明**: 创建新的友情链接  
**权限**: 管理员  
**请求体**: `FriendLinkDTO`
```json
{
  "name": "友链名称",
  "url": "https://example.com",
  "logo": "https://example.com/logo.png",
  "description": "友链描述",
  "sortOrder": 1,
  "status": 1
}
```
**返回**: `Result<Long>` (返回创建的ID)

#### 1.4 更新友情链接
```
PUT /api/friend-links/admin/{id}
```
**说明**: 更新指定的友情链接  
**权限**: 管理员  
**路径参数**: `id` - 友情链接ID  
**请求体**: `FriendLinkDTO`  
**返回**: `Result<Void>`

#### 1.5 删除友情链接
```
DELETE /api/friend-links/admin/{id}
```
**说明**: 删除指定的友情链接  
**权限**: 管理员  
**路径参数**: `id` - 友情链接ID  
**返回**: `Result<Void>`

---

## 2. 留言板管理 API

### 公开接口

#### 2.1 分页查询留言列表
```
GET /api/messages?current=1&size=20
```
**说明**: 分页查询留言列表（只返回顶级留言和其回复）  
**权限**: 公开  
**查询参数**:
- `current`: 页码（默认1）
- `size`: 每页数量（默认20）

**返回**: `Result<PageResult<MessageBoardVO>>`
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 100,
    "records": [
      {
        "id": 1,
        "nickname": "游客12345",
        "content": "留言内容",
        "createdAt": "2026-04-29T10:00:00",
        "replies": [
          {
            "id": 2,
            "nickname": "管理员",
            "content": "回复内容",
            "createdAt": "2026-04-29T10:05:00",
            "replies": []
          }
        ]
      }
    ]
  }
}
```

#### 2.2 发表留言
```
POST /api/messages
```
**说明**: 发表留言（支持游客和登录用户）  
**权限**: 公开  
**请求体**: `MessageBoardDTO`
```json
{
  "content": "留言内容",
  "parentId": null
}
```
**说明**:
- 游客留言：自动基于IP生成昵称（如"游客12345"）
- 登录用户：从JWT获取用户信息
- `parentId` 为 null 表示顶级留言，否则为回复

**返回**: `Result<Long>` (返回创建的留言ID)

---

### 管理员接口

#### 2.3 删除留言
```
DELETE /api/admin/messages/{id}
```
**说明**: 删除指定的留言（逻辑删除）  
**权限**: 管理员  
**路径参数**: `id` - 留言ID  
**返回**: `Result<Void>`

---

## 3. 网站配置管理 API

### 公开接口

#### 3.1 获取所有配置（Map格式）
```
GET /api/site-config
```
**说明**: 获取所有网站配置，返回 Map 格式（key-value）  
**权限**: 公开  
**返回**: `Result<Map<String, String>>`
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "site_name": "我的博客",
    "site_description": "一个技术博客",
    "site_keywords": "Java,Spring Boot,Vue",
    "icp_number": "京ICP备12345678号",
    "github_url": "https://github.com/username",
    "email": "admin@example.com"
  }
}
```

#### 3.2 获取所有配置（List格式）
```
GET /api/site-config/list
```
**说明**: 获取所有网站配置，返回 List 格式（包含描述和更新时间）  
**权限**: 公开  
**返回**: `Result<List<SiteConfigVO>>`
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "configKey": "site_name",
      "configValue": "我的博客",
      "description": "网站名称",
      "updatedAt": "2026-04-29T10:00:00"
    }
  ]
}
```

#### 3.3 根据key获取配置值
```
GET /api/site-config/{key}
```
**说明**: 根据配置键获取配置值  
**权限**: 公开  
**路径参数**: `key` - 配置键（如 "site_name"）  
**返回**: `Result<String>` (返回配置值)

---

### 管理员接口

#### 3.4 创建或更新单个配置
```
POST /api/site-config/admin
```
**说明**: 创建或更新单个配置（自动判断是创建还是更新）  
**权限**: 管理员  
**请求体**: `SiteConfigDTO`
```json
{
  "configKey": "site_name",
  "configValue": "我的博客",
  "description": "网站名称"
}
```
**返回**: `Result<Void>`

#### 3.5 批量更新配置
```
PUT /api/site-config/admin/batch
```
**说明**: 批量更新多个配置  
**权限**: 管理员  
**请求体**: `List<SiteConfigDTO>`
```json
[
  {
    "configKey": "site_name",
    "configValue": "我的博客",
    "description": "网站名称"
  },
  {
    "configKey": "site_description",
    "configValue": "一个技术博客",
    "description": "网站描述"
  }
]
```
**返回**: `Result<Void>`

#### 3.6 删除配置
```
DELETE /api/site-config/admin/{id}
```
**说明**: 删除指定的配置  
**权限**: 管理员  
**路径参数**: `id` - 配置ID  
**返回**: `Result<Void>`

---

## 通用说明

### 认证方式
- 公开接口：无需认证
- 管理员接口：需要在请求头中携带 JWT Token
  ```
  Authorization: Bearer <token>
  ```

### 响应格式
所有接口统一返回格式：
```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### 错误码
- `200`: 成功
- `400`: 请求参数错误
- `401`: 未认证
- `403`: 无权限
- `404`: 资源不存在
- `500`: 服务器内部错误

### 常见配置键建议
网站配置模块使用 key-value 结构，以下是建议的配置键：

**基本信息**:
- `site_name`: 网站名称
- `site_description`: 网站描述
- `site_keywords`: 网站关键词
- `site_logo`: 网站Logo URL
- `site_favicon`: 网站图标 URL

**联系方式**:
- `email`: 联系邮箱
- `github_url`: GitHub 链接
- `weibo_url`: 微博链接
- `wechat_qrcode`: 微信二维码 URL

**备案信息**:
- `icp_number`: ICP备案号
- `police_number`: 公安备案号

**其他**:
- `about_me`: 关于我（支持 Markdown 或 HTML）
- `notice`: 公告信息
- `comment_audit`: 评论是否需要审核（true/false）
