# OPTIONS 请求 500 错误修复

## 问题描述

**错误信息：**
```
获取文章列表失败：
请求 URL: http://localhost:8080/api/articles/admin?current=1&size=10
请求方法: OPTIONS
状态代码: 500 Internal Server Error
```

## 问题原因

### 1. 拦截器路径模式问题

**原配置：**
```java
registry.addInterceptor(jwtInterceptor)
    .addPathPatterns(
        "/api/*/admin/**",      // 使用通配符 *
        "/api/*/admin",
        ...
    )
```

**问题：**
- Spring MVC 的路径模式 `/api/*/admin/**` 可能在某些情况下无法正确匹配
- 通配符 `*` 只匹配一个路径段，但可能导致匹配不准确
- OPTIONS 预检请求可能在拦截器处理前就出错

### 2. CORS 预检请求流程

1. 浏览器发送 OPTIONS 预检请求（无 Token）
2. 请求到达 Spring MVC
3. CORS 配置应该处理 OPTIONS 请求
4. 但拦截器可能在 CORS 处理之前执行
5. 拦截器检查 Token，发现没有 Token
6. 虽然有代码放行 OPTIONS，但可能执行顺序有问题

## 解决方案

### 修改拦截器路径模式

**新配置：**
```java
registry.addInterceptor(jwtInterceptor)
    .addPathPatterns(
        "/api/articles/admin/**",      // 明确指定路径
        "/api/articles/admin",
        "/api/categories/admin/**",
        "/api/categories/admin",
        "/api/tags/admin/**",
        "/api/tags/admin",
        "/api/friend-links/admin/**",
        "/api/friend-links/admin",
        "/api/comments/admin/**",
        "/api/comments/admin",
        "/api/message-board/admin/**",
        "/api/message-board/admin",
        "/api/site-config/**",
        "/api/users/admin/**",
        "/api/users/admin",
        "/api/users/me/**",
        "/api/users/me",
        "/api/favorites/**"
    )
```

**优点：**
- 明确指定每个需要拦截的路径
- 避免通配符匹配问题
- 更容易调试和维护
- 减少意外拦截的可能性

## 验证步骤

### 1. 重启后端服务

```bash
# 在 IDEA 中重启 Spring Boot 应用
# 或者如果配置了热部署，保存文件后自动重启
```

### 2. 检查后端日志

启动后应该看到：
```
Mapped "{[/api/articles/admin],methods=[GET]}" onto ...
```

### 3. 测试前端请求

1. 打开浏览器开发者工具（F12）
2. 切换到 Network 标签
3. 刷新前端页面
4. 查看请求：

**预期结果：**
```
OPTIONS /api/articles/admin?current=1&size=10
Status: 200 OK  ← 应该是 200，不是 500

GET /api/articles/admin?current=1&size=10
Status: 200 OK
```

### 4. 检查响应头

OPTIONS 请求应该返回：
```
Access-Control-Allow-Origin: http://localhost:5173
Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS
Access-Control-Allow-Headers: *
Access-Control-Allow-Credentials: true
```

## 其他可能的问题

### 问题 1：JWT 拦截器仍然拦截 OPTIONS

**检查：** `JwtInterceptor.java`

```java
@Override
public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
    // 放行 OPTIONS 预检请求
    if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
        return true;  // ← 确保这行代码存在
    }
    // ...
}
```

### 问题 2：CORS 配置不正确

**检查：** `WebConfig.java`

```java
@Override
public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/**")
            .allowedOriginPatterns("*")
            .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")  // ← 包含 OPTIONS
            .allowedHeaders("*")
            .allowCredentials(true)
            .maxAge(3600);
}
```

### 问题 3：全局异常处理器捕获了异常

**检查：** `GlobalExceptionHandler.java`

如果 OPTIONS 请求抛出异常，会被全局异常处理器捕获并返回 500。

**解决方案：** 确保 JWT 拦截器正确放行 OPTIONS 请求。

## 测试清单

- [ ] 后端服务已重启
- [ ] 浏览器缓存已清除（Ctrl+Shift+Delete）
- [ ] OPTIONS 请求返回 200
- [ ] GET 请求返回 200
- [ ] 文章列表正确显示
- [ ] 控制台无错误信息

## 如果问题仍然存在

### 1. 添加调试日志

在 `JwtInterceptor.java` 中添加：

```java
@Override
public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
    String method = request.getMethod();
    String uri = request.getRequestURI();
    log.info("拦截器收到请求：{} {}", method, uri);
    
    // 放行 OPTIONS 预检请求
    if ("OPTIONS".equalsIgnoreCase(method)) {
        log.info("放行 OPTIONS 请求：{}", uri);
        return true;
    }
    // ...
}
```

### 2. 检查拦截器顺序

确保 JWT 拦截器的 `order` 值合适，不要太小（太小会在 CORS 处理之前执行）。

### 3. 临时禁用 JWT 拦截器

在 `WebConfig.java` 中注释掉拦截器配置，测试是否是拦截器的问题：

```java
@Override
public void addInterceptors(InterceptorRegistry registry) {
    // 临时注释掉，测试是否是拦截器问题
    // registry.addInterceptor(jwtInterceptor)
    //     .addPathPatterns(...)
}
```

如果注释后问题消失，说明确实是拦截器的问题。

### 4. 使用 Filter 代替 Interceptor

如果拦截器无法解决问题，可以考虑使用 Filter：

```java
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)  // 在 CORS Filter 之后
public class JwtFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        
        // 放行 OPTIONS 请求
        if ("OPTIONS".equalsIgnoreCase(httpRequest.getMethod())) {
            chain.doFilter(request, response);
            return;
        }
        
        // JWT 验证逻辑
        // ...
    }
}
```

## 总结

**核心修改：**
1. 将拦截器路径模式从 `/api/*/admin/**` 改为明确的路径列表
2. 确保 JWT 拦截器正确放行 OPTIONS 请求
3. 确保 CORS 配置包含 OPTIONS 方法

**预期效果：**
- OPTIONS 请求返回 200
- GET 请求正常执行
- 文章列表正确显示

**修改文件：**
- `backend/src/main/java/com/blog/config/WebConfig.java`

**下一步：**
1. 重启后端服务
2. 刷新前端页面
3. 检查是否还有 500 错误
4. 如果仍有问题，按照"如果问题仍然存在"部分进行调试

---

**修复时间：** 2026-04-30  
**修复人：** AI Assistant  
**状态：** 待验证
