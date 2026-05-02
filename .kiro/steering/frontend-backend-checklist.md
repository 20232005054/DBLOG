---
inclusion: auto
---

# 前后端对接强制检查清单

## ⚠️ 警告：写前端代码前必须完成以下检查

### 第一步：查看后端 Controller（必须！）

在编写任何前端代码之前，**必须**先查看对应的后端 Controller：

```bash
# 查看后端 Controller 文件
backend/src/main/java/com/blog/controller/XxxController.java
```

**必须确认的信息：**
1. ✅ 接口路径是什么？（如 `/api/categories`）
2. ✅ 请求方法是什么？（GET/POST/PUT/DELETE）
3. ✅ 返回类型是什么？
   - `Result<List<VO>>` → 返回数组
   - `Result<PageResult<VO>>` → 返回 `{list: [], total: 0}`
   - `Result<VO>` → 返回对象
   - `Result<Long>` → 返回 ID
   - `Result<Void>` → 无返回数据
4. ✅ 请求参数是什么？（路径参数、查询参数、请求体）

### 第二步：查看后端 VO/DTO（必须！）

查看返回的 VO 类，确认字段名：

```bash
# 查看 VO 文件
backend/src/main/java/com/blog/vo/XxxVO.java
```

**必须确认的信息：**
1. ✅ 字段名是什么？（`createdAt` 还是 `createTime`？）
2. ✅ 字段类型是什么？（String、Integer、LocalDateTime？）
3. ✅ 是否有嵌套对象？（如 `List<TagVO> tags`）

### 第三步：查看响应拦截器（必须！）

确认响应拦截器返回的数据结构：

```javascript
// frontend/src/utils/request.js
service.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      // 错误处理
    }
    return res.data  // ← 返回的是 res.data，不是 res
  }
)
```

**关键点：**
- 后端返回：`{code: 200, message: "success", data: {...}}`
- 拦截器返回：`data` 部分
- 所以前端拿到的就是 `data` 的内容

### 第四步：编写前端代码

根据后端返回类型编写代码：

#### 情况 1：后端返回 `Result<List<VO>>`

```java
// 后端
@GetMapping
public Result<List<CategoryVO>> listCategories() {
    return Result.success(voList);
}
```

```javascript
// 前端
const res = await getCategoryList(params)
// res 是数组 [{...}, {...}]
if (Array.isArray(res)) {
  categoryList.value = res
  total.value = res.length
}
```

#### 情况 2：后端返回 `Result<PageResult<VO>>`

```java
// 后端
@GetMapping("/admin")
public Result<PageResult<ArticleVO>> listArticlesAdmin() {
    PageResult<ArticleVO> result = new PageResult<>(total, list);
    return Result.success(result);
}
```

```javascript
// 前端
const res = await getArticleList(params)
// res 是对象 {list: [...], total: 10}
articleList.value = res.list || []
total.value = res.total || 0
```

#### 情况 3：后端返回 `Result<VO>`

```java
// 后端
@GetMapping("/{id}")
public Result<ArticleDetailVO> getArticle(@PathVariable Long id) {
    return Result.success(vo);
}
```

```javascript
// 前端
const res = await getArticleDetail(id)
// res 是对象 {id: 1, title: "...", ...}
article.value = res
```

## 🚫 禁止的行为

### ❌ 禁止 1：不看后端直接写前端
```javascript
// 错误示例：假设返回结构
const res = await getList()
list.value = res.records  // ← 没有查看后端，瞎猜的
```

### ❌ 禁止 2：不看 VO 直接用字段
```javascript
// 错误示例：假设字段名
{{ row.createTime }}  // ← 没有查看 VO，实际是 createdAt
```

### ❌ 禁止 3：复制粘贴其他页面代码
```javascript
// 错误示例：从文章列表复制到分类列表
const res = await getCategoryList()
list.value = res.list  // ← 文章返回 PageResult，分类返回 List
```

## ✅ 正确的开发流程

### 步骤 1：查看后端（5分钟）
1. 打开 Controller 文件
2. 找到对应的接口方法
3. 记录返回类型
4. 打开 VO 文件
5. 记录所有字段名和类型

### 步骤 2：编写前端（10分钟）
1. 根据返回类型编写数据处理代码
2. 使用正确的字段名
3. 添加类型检查（`Array.isArray`）
4. 添加错误处理

### 步骤 3：测试（2分钟）
1. 刷新页面
2. 查看控制台是否有错误
3. 查看数据是否正确显示

**总耗时：17分钟**

## 📋 代码审查清单

在提交代码前，必须检查：

- [ ] 我是否查看了后端 Controller？
- [ ] 我是否查看了后端 VO/DTO？
- [ ] 我是否确认了返回类型（List 还是 PageResult）？
- [ ] 我是否使用了正确的字段名？
- [ ] 我是否添加了类型检查？
- [ ] 我是否测试了数据显示？
- [ ] 控制台是否有错误？

**如果有任何一项是 NO，不要提交代码！**

## 🔍 快速检查命令

### 查看所有 Controller 的返回类型
```bash
# 在后端目录执行
grep -r "public Result<" src/main/java/com/blog/controller/
```

### 查看所有 VO 的字段
```bash
# 在后端目录执行
grep -r "private.*;" src/main/java/com/blog/vo/
```

## 📝 常见错误对照表

| 错误代码 | 错误原因 | 正确做法 |
|---------|---------|---------|
| `res.records is undefined` | 后端返回 List，不是 PageResult | 查看 Controller 返回类型 |
| `row.createTime is undefined` | 字段名是 createdAt | 查看 VO 字段定义 |
| `Cannot read property 'list' of undefined` | 后端返回数组，不是对象 | 使用 `Array.isArray(res)` 检查 |
| `No Data` | 数据处理错误 | 添加 `console.log` 调试 |

## 🎯 记住这句话

**"写前端前，先看后端。不看后端，不写代码。"**

## 📚 相关文档

- 后端 API 文档：`docs/API接口文档.md`
- 前端开发规范：`.kiro/steering/frontend-standards.md`
- 数据库设计：`docs/数据库设计.md`

## ⚡ 紧急修复流程

如果发现数据不显示：

1. **打开浏览器控制台**
   - 查看 Network 标签，确认请求是否成功
   - 查看 Console 标签，查看是否有错误

2. **添加调试日志**
   ```javascript
   const res = await getList()
   console.log('响应数据：', res)
   console.log('数据类型：', typeof res, Array.isArray(res))
   ```

3. **对比后端代码**
   - 打开对应的 Controller
   - 确认返回类型
   - 修改前端代码

4. **测试修复**
   - 刷新页面
   - 确认数据显示正常
   - 删除调试日志

## 🔒 强制规则

**从现在开始，编写任何前端页面前，必须：**

1. 在代码注释中写明后端接口信息：
```javascript
// 后端接口：GET /api/categories
// 返回类型：Result<List<CategoryVO>>
// 响应拦截器返回：List<CategoryVO>（数组）
const loadCategoryList = async () => {
  const res = await getCategoryList()
  if (Array.isArray(res)) {
    categoryList.value = res
  }
}
```

2. 在 PR 描述中说明：
```markdown
## 后端接口确认
- [x] 已查看 Controller
- [x] 已查看 VO
- [x] 已确认返回类型
- [x] 已测试数据显示
```

**违反此规则的代码将被拒绝！**
