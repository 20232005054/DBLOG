package com.blog.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.common.PageResult;
import com.blog.common.Result;
import com.blog.entity.Article;
import com.blog.service.ArticleFavoriteService;
import com.blog.vo.ArticleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 文章收藏控制器
 */
@io.swagger.v3.oas.annotations.tags.Tag(name = "文章收藏")
@RestController
@RequestMapping("/api/favorites")
public class ArticleFavoriteController {
    
    @Autowired
    private ArticleFavoriteService articleFavoriteService;
    
    @Autowired
    private com.blog.service.ArticleService articleService;
    
    @Autowired
    private com.blog.service.CategoryService categoryService;
    
    @Autowired
    private com.blog.service.TagService tagService;
    
    @Autowired
    private com.blog.service.CommentService commentService;
    
    @Operation(summary = "收藏文章")
    @PostMapping("/{articleId}")
    public Result<Void> favoriteArticle(
            @Parameter(description = "文章ID") @PathVariable Long articleId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        articleFavoriteService.favoriteArticle(articleId, userId);
        return Result.success(null);
    }
    
    @Operation(summary = "取消收藏")
    @DeleteMapping("/{articleId}")
    public Result<Void> unfavoriteArticle(
            @Parameter(description = "文章ID") @PathVariable Long articleId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        articleFavoriteService.unfavoriteArticle(articleId, userId);
        return Result.success(null);
    }
    
    @Operation(summary = "我的收藏列表")
    @GetMapping("/my")
    public Result<PageResult<ArticleVO>> getMyFavorites(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Page<Article> page = articleFavoriteService.pageFavoriteArticles(userId, current, size);
        
        // 转换为 VO
        List<ArticleVO> voList = page.getRecords().stream().map(article -> {
            ArticleVO vo = new ArticleVO();
            vo.setId(article.getId());
            vo.setTitle(article.getTitle());
            vo.setSummary(article.getSummary());
            vo.setCoverImage(article.getCoverImage());
            vo.setViewCount(article.getViewCount());
            vo.setLikeCount(article.getLikeCount());
            vo.setWordCount(article.getWordCount());
            vo.setReadTime(article.getReadTime());
            vo.setCreatedAt(article.getCreatedAt());
            vo.setPublishedAt(article.getPublishedAt());
            
            // 查询分类名称
            if (article.getCategoryId() != null) {
                com.blog.entity.Category category = categoryService.getCategoryById(article.getCategoryId());
                vo.setCategoryName(category.getName());
            }
            
            // 查询标签列表
            List<Long> tagIds = articleService.getTagIdsByArticleId(article.getId());
            if (tagIds != null && !tagIds.isEmpty()) {
                List<com.blog.vo.TagVO> tagVOs = tagIds.stream().map(tagId -> {
                    com.blog.entity.Tag tag = tagService.getTagById(tagId);
                    com.blog.vo.TagVO tagVO = new com.blog.vo.TagVO();
                    tagVO.setId(tag.getId());
                    tagVO.setName(tag.getName());
                    tagVO.setColor(tag.getColor());
                    return tagVO;
                }).collect(Collectors.toList());
                vo.setTags(tagVOs);
            } else {
                vo.setTags(new java.util.ArrayList<>());
            }
            
            // 统计评论数
            vo.setCommentCount(commentService.countByArticleId(article.getId()));
            
            // 收藏数和是否已收藏
            vo.setFavoriteCount(articleFavoriteService.countByArticleId(article.getId()));
            vo.setIsFavorited(true);  // 我的收藏列表中都是已收藏的
            
            return vo;
        }).collect(Collectors.toList());
        
        PageResult<ArticleVO> result = new PageResult<>(page.getTotal(), voList);
        return Result.success(result);
    }
}
