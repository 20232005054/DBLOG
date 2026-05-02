package com.blog.config;

import com.blog.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Autowired
    private JwtInterceptor jwtInterceptor;
    
    /**
     * 跨域配置
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
    
    /**
     * 拦截器配置
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns(
                        "/api/articles/admin/**",   // 拦截文章管理接口
                        "/api/articles/admin",      // 拦截文章管理接口
                        "/api/categories/admin/**", // 拦截分类管理接口
                        "/api/categories/admin",    // 拦截分类管理接口
                        "/api/tags/admin/**",       // 拦截标签管理接口
                        "/api/tags/admin",          // 拦截标签管理接口
                        "/api/friend-links/admin/**", // 拦截友链管理接口
                        "/api/friend-links/admin",    // 拦截友链管理接口
                        "/api/comments/admin/**",   // 拦截评论管理接口
                        "/api/comments/admin",      // 拦截评论管理接口
                        "/api/message-board/admin/**", // 拦截留言管理接口
                        "/api/message-board/admin",    // 拦截留言管理接口
                        "/api/site-config/**",      // 拦截网站配置接口
                        "/api/users/admin/**",      // 拦截用户管理接口
                        "/api/users/admin",         // 拦截用户管理接口
                        "/api/users/me/**",         // 拦截用户个人信息接口
                        "/api/users/me",            // 拦截用户个人信息接口
                        "/api/favorites/**"         // 拦截收藏接口（需要登录）
                )
                .excludePathPatterns(
                        "/doc.html",            // Knife4j 文档不拦截
                        "/swagger-resources/**",
                        "/v3/api-docs/**",
                        "/webjars/**"
                );
    }
}
