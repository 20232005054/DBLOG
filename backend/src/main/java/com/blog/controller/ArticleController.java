package com.blog.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.common.PageResult;
import com.blog.common.Result;
import com.blog.dto.ArticleDTO;
import com.blog.dto.ArticleQueryDTO;
import com.blog.entity.Article;
import com.blog.service.ArticleService;
import com.blog.vo.ArticleDetailVO;
import com.blog.vo.ArticleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 文章控制器
 */
@Tag(name = "文章管理")
@RestController
@RequestMapping("/api/articles")
public class ArticleController {
    
    @Autowired
    private ArticleService articleService;
    
    @Operation(summary = "分页查询文章列表")
    @GetMapping
    public Result<PageResult<ArticleVO>> listArticles(ArticleQueryDTO queryDTO) {
        Page<Article> page = articleService.pageArticles(
                queryDTO.getCurrent(),
                queryDTO.getSize(),
                queryDTO.getCategoryId(),
                queryDTO.getKeyword()
        );
        // TODO: 转换为 VO
        PageResult<ArticleVO> result = new PageResult<>(page.getTotal(), null);
        return Result.success(result);
    }
    
    @Operation(summary = "获取文章详情")
    @GetMapping("/{id}")
    public Result<ArticleDetailVO> getArticle(@Parameter(description = "文章ID") @PathVariable Long id) {
        Article article = articleService.getArticleById(id);
        // 增加浏览量
        articleService.incrementViewCount(id);
        // TODO: 转换为 VO
        return Result.success(null);
    }
    
    @Operation(summary = "创建文章")
    @PostMapping("/admin")
    public Result<Long> createArticle(@Valid @RequestBody ArticleDTO dto) {
        Article article = new Article();
        article.setTitle(dto.getTitle());
        article.setContent(dto.getContent());
        article.setSummary(dto.getSummary());
        article.setCoverImage(dto.getCoverImage());
        article.setCategoryId(dto.getCategoryId());
        article.setStatus(dto.getStatus());
        article.setUserId(1L);  // TODO: 从 JWT 获取当前用户ID
        Long id = articleService.createArticle(article);
        // TODO: 处理标签关联
        return Result.success(id);
    }
    
    @Operation(summary = "更新文章")
    @PutMapping("/admin/{id}")
    public Result<Void> updateArticle(
            @Parameter(description = "文章ID") @PathVariable Long id,
            @Valid @RequestBody ArticleDTO dto) {
        Article article = new Article();
        article.setId(id);
        article.setTitle(dto.getTitle());
        article.setContent(dto.getContent());
        article.setSummary(dto.getSummary());
        article.setCoverImage(dto.getCoverImage());
        article.setCategoryId(dto.getCategoryId());
        article.setStatus(dto.getStatus());
        articleService.updateArticle(article);
        // TODO: 处理标签关联
        return Result.success(null);
    }
    
    @Operation(summary = "删除文章")
    @DeleteMapping("/admin/{id}")
    public Result<Void> deleteArticle(@Parameter(description = "文章ID") @PathVariable Long id) {
        articleService.deleteArticle(id);
        return Result.success(null);
    }
}
