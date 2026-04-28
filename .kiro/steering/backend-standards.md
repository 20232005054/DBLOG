---
inclusion: auto
---

# 后端开发规范

## 项目结构
```
backend/src/main/java/com/blog/
├── controller/      # 控制器
├── service/         # 业务逻辑
│   └── impl/
├── mapper/          # 数据访问
├── entity/          # 实体类
├── dto/             # 数据传输对象
├── vo/              # 视图对象
├── config/          # 配置类
├── common/          # 公共类
│   ├── constant/
│   ├── enums/
│   ├── exception/
│   └── utils/
└── interceptor/     # 拦截器
```

## 命名规范
- **类**：`XxxController`、`XxxService`、`XxxMapper`
- **方法**：`getXxx`、`listXxx`、`createXxx`、`updateXxx`、`deleteXxx`
- **变量**：`camelCase`（`userName`、`articleList`）
- **常量**：`UPPER_SNAKE_CASE`（`MAX_SIZE`）
- **布尔**：`isXxx`、`hasXxx`

## 代码规范

### Controller
```java
@RestController
@RequestMapping("/api/articles")
public class ArticleController {
    
    @Autowired
    private ArticleService articleService;
    
    @GetMapping
    public Result<PageResult<ArticleVO>> listArticles(ArticleQueryDTO queryDTO) {
        return Result.success(articleService.pageArticles(queryDTO));
    }
    
    @PostMapping
    public Result<Long> createArticle(@RequestBody @Valid ArticleDTO dto) {
        return Result.success(articleService.createArticle(dto));
    }
}
```

### Service
```java
@Service
public class ArticleServiceImpl implements ArticleService {
    
    @Autowired
    private ArticleMapper articleMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createArticle(ArticleDTO dto) {
        Article article = BeanUtil.copyProperties(dto, Article.class);
        articleMapper.insert(article);
        return article.getId();
    }
}
```

### Entity
```java
@Data
@TableName("article")
public class Article {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String content;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableLogic
    private Integer isDeleted;
}
```

### DTO / VO
```java
// DTO：接收参数
@Data
public class ArticleDTO {
    @NotBlank(message = "标题不能为空")
    private String title;
    
    @NotBlank(message = "内容不能为空")
    private String content;
}

// VO：返回数据
@Data
public class ArticleVO {
    private Long id;
    private String title;
    private String categoryName;
    private LocalDateTime createdAt;
}
```

### 统一响应
```java
@Data
public class Result<T> {
    private Integer code;
    private String message;
    private T data;
    
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        return result;
    }
}
```

### 全局异常
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(BusinessException.class)
    public Result<?> handleBusinessException(BusinessException e) {
        return Result.error(e.getMessage());
    }
}
```

## MyBatis-Plus
```java
// 简单查询
Article article = articleMapper.selectById(id);

// 条件查询
LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
wrapper.eq(Article::getCategoryId, categoryId)
       .like(StringUtils.isNotBlank(keyword), Article::getTitle, keyword)
       .orderByDesc(Article::getCreatedAt);
List<Article> list = articleMapper.selectList(wrapper);
```

## 配置
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/blog_db
    username: root
    password: ${DB_PASSWORD:123456}

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
  global-config:
    db-config:
      logic-delete-field: isDeleted
```

## 日志
```java
@Slf4j
@Service
public class ArticleServiceImpl {
    public void createArticle(ArticleDTO dto) {
        log.info("创建文章：{}", dto.getTitle());
        try {
            // 业务逻辑
        } catch (Exception e) {
            log.error("创建失败：{}", e.getMessage(), e);
            throw new BusinessException("创建失败");
        }
    }
}
```

## 代码检查
- [ ] 是否有重复代码？
- [ ] 方法是否过长（< 50 行）？
- [ ] 是否有魔法数字？
- [ ] 异常是否正确处理？
- [ ] 是否添加必要日志？
- [ ] 参数是否校验？

## Git 提交
```
feat: 新增功能
fix: 修复bug
refactor: 重构
test: 添加测试
```
