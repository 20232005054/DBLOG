package com.blog.controller;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.common.PageResult;
import com.blog.common.Result;
import com.blog.dto.ArticleDTO;
import com.blog.dto.ArticleQueryDTO;
import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.entity.Tag;
import com.blog.service.ArticleService;
import com.blog.service.CategoryService;
import com.blog.service.CommentService;
import com.blog.service.TagService;
import com.blog.vo.ArticleDetailVO;
import com.blog.vo.ArticleVO;
import com.blog.vo.TagVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文章控制器
 */
@io.swagger.v3.oas.annotations.tags.Tag(name = "文章管理")
@RestController
@RequestMapping("/api/articles")
public class ArticleController {
    
    @Autowired
    private ArticleService articleService;
    
    @Autowired
    private CategoryService categoryService;
    
    @Autowired
    private TagService tagService;
    
    @Autowired
    private CommentService commentService;
    
    @Autowired
    private com.blog.service.ArticleFavoriteService articleFavoriteService;
    
    @Operation(summary = "分页查询文章列表（前台）")
    @GetMapping
    public Result<PageResult<ArticleVO>> listArticles(ArticleQueryDTO queryDTO, HttpServletRequest request) {
        Page<Article> page = articleService.pageArticles(
                queryDTO.getCurrent(),
                queryDTO.getSize(),
                queryDTO.getCategoryId(),
                queryDTO.getKeyword()
        );
        
        // 获取当前用户ID（可能为null，游客）
        Long currentUserId = (Long) request.getAttribute("userId");
        
        // 转换为 VO
        List<ArticleVO> voList = convertToArticleVOList(page.getRecords(), currentUserId);
        
        PageResult<ArticleVO> result = new PageResult<>(page.getTotal(), voList);
        return Result.success(result);
    }
    
    @Operation(summary = "分页查询文章列表（后台管理）")
    @GetMapping("/admin")
    public Result<PageResult<ArticleVO>> listArticlesAdmin(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "状态（0-草稿 1-已发布 2-已归档，不传查所有）") @RequestParam(required = false) Integer status,
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        
        Page<Article> page = articleService.pageArticlesAdmin(current, size, status, categoryId, keyword);
        
        // 获取当前用户ID
        Long currentUserId = (Long) request.getAttribute("userId");
        
        // 转换为 VO
        List<ArticleVO> voList = convertToArticleVOList(page.getRecords(), currentUserId);
        
        PageResult<ArticleVO> result = new PageResult<>(page.getTotal(), voList);
        return Result.success(result);
    }
    
    /**
     * 转换 Article 列表为 ArticleVO 列表
     * @param articles 文章列表
     * @param currentUserId 当前用户ID（可能为null）
     * @return ArticleVO列表
     */
    private List<ArticleVO> convertToArticleVOList(List<Article> articles, Long currentUserId) {
        return articles.stream().map(article -> {
            ArticleVO vo = new ArticleVO();
            vo.setId(article.getId());
            vo.setTitle(article.getTitle());
            vo.setSummary(article.getSummary());
            vo.setCoverImage(article.getCoverImage());
            vo.setStatus(article.getStatus());
            vo.setViewCount(article.getViewCount());
            vo.setLikeCount(article.getLikeCount());
            vo.setWordCount(article.getWordCount());
            vo.setReadTime(article.getReadTime());
            vo.setCreatedAt(article.getCreatedAt());
            vo.setPublishedAt(article.getPublishedAt());
            
            // 查询分类名称
            if (article.getCategoryId() != null) {
                Category category = categoryService.getCategoryById(article.getCategoryId());
                vo.setCategoryName(category.getName());
            }
            
            // 查询标签列表
            List<Long> tagIds = articleService.getTagIdsByArticleId(article.getId());
            if (CollUtil.isNotEmpty(tagIds)) {
                List<TagVO> tagVOs = tagIds.stream().map(tagId -> {
                    Tag tag = tagService.getTagById(tagId);
                    TagVO tagVO = new TagVO();
                    tagVO.setId(tag.getId());
                    tagVO.setName(tag.getName());
                    tagVO.setColor(tag.getColor());
                    return tagVO;
                }).collect(Collectors.toList());
                vo.setTags(tagVOs);
            } else {
                vo.setTags(new ArrayList<>());
            }
            
            // 统计评论数
            vo.setCommentCount(commentService.countByArticleId(article.getId()));
            
            // 收藏数
            vo.setFavoriteCount(articleFavoriteService.countByArticleId(article.getId()));
            
            // 是否已收藏（需要登录）
            if (currentUserId != null) {
                vo.setIsFavorited(articleFavoriteService.isFavorited(article.getId(), currentUserId));
            } else {
                vo.setIsFavorited(false);
            }
            
            return vo;
        }).collect(Collectors.toList());
    }
    
    @Operation(summary = "获取文章详情")
    @GetMapping("/{id}")
    public Result<ArticleDetailVO> getArticle(@Parameter(description = "文章ID") @PathVariable Long id) {
        Article article = articleService.getArticleById(id);
        // 增加浏览量
        articleService.incrementViewCount(id);
        
        // 转换为 VO
        ArticleDetailVO vo = new ArticleDetailVO();
        vo.setId(article.getId());
        vo.setTitle(article.getTitle());
        vo.setContent(article.getContent());
        vo.setSummary(article.getSummary());
        vo.setCoverImage(article.getCoverImage());
        vo.setCategoryId(article.getCategoryId());
        vo.setViewCount(article.getViewCount());
        vo.setLikeCount(article.getLikeCount());
        vo.setWordCount(article.getWordCount());
        vo.setReadTime(article.getReadTime());
        vo.setCreatedAt(article.getCreatedAt());
        vo.setPublishedAt(article.getPublishedAt());
        
        // 查询分类名称
        if (article.getCategoryId() != null) {
            Category category = categoryService.getCategoryById(article.getCategoryId());
            vo.setCategoryName(category.getName());
        }
        
        // 查询标签列表
        List<Long> tagIds = articleService.getTagIdsByArticleId(article.getId());
        if (CollUtil.isNotEmpty(tagIds)) {
            List<TagVO> tagVOs = tagIds.stream().map(tagId -> {
                Tag tag = tagService.getTagById(tagId);
                TagVO tagVO = new TagVO();
                tagVO.setId(tag.getId());
                tagVO.setName(tag.getName());
                tagVO.setColor(tag.getColor());
                return tagVO;
            }).collect(Collectors.toList());
            vo.setTags(tagVOs);
        } else {
            vo.setTags(new ArrayList<>());
        }
        
        // 统计评论数
        vo.setCommentCount(commentService.countByArticleId(article.getId()));
        
        // 查询上一篇/下一篇
        Article prevArticle = articleService.getPrevArticle(article.getId(), article.getPublishedAt());
        if (prevArticle != null) {
            com.blog.vo.ArticleSimpleVO prevVO = new com.blog.vo.ArticleSimpleVO();
            prevVO.setId(prevArticle.getId());
            prevVO.setTitle(prevArticle.getTitle());
            vo.setPrevArticle(prevVO);
        }
        
        Article nextArticle = articleService.getNextArticle(article.getId(), article.getPublishedAt());
        if (nextArticle != null) {
            com.blog.vo.ArticleSimpleVO nextVO = new com.blog.vo.ArticleSimpleVO();
            nextVO.setId(nextArticle.getId());
            nextVO.setTitle(nextArticle.getTitle());
            vo.setNextArticle(nextVO);
        }
        
        return Result.success(vo);
    }
    
    @Operation(summary = "获取文章详情（管理员）")
    @GetMapping("/admin/{id}")
    public Result<ArticleDetailVO> getArticleAdmin(@Parameter(description = "文章ID") @PathVariable Long id) {
        Article article = articleService.getArticleById(id);
        
        // 转换为 VO
        ArticleDetailVO vo = new ArticleDetailVO();
        vo.setId(article.getId());
        vo.setTitle(article.getTitle());
        vo.setContent(article.getContent());
        vo.setSummary(article.getSummary());
        vo.setCoverImage(article.getCoverImage());
        vo.setCategoryId(article.getCategoryId());
        vo.setStatus(article.getStatus());
        vo.setViewCount(article.getViewCount());
        vo.setLikeCount(article.getLikeCount());
        vo.setWordCount(article.getWordCount());
        vo.setReadTime(article.getReadTime());
        vo.setCreatedAt(article.getCreatedAt());
        vo.setPublishedAt(article.getPublishedAt());
        
        // 查询分类名称
        if (article.getCategoryId() != null) {
            Category category = categoryService.getCategoryById(article.getCategoryId());
            vo.setCategoryName(category.getName());
        }
        
        // 查询标签列表
        List<Long> tagIds = articleService.getTagIdsByArticleId(article.getId());
        if (CollUtil.isNotEmpty(tagIds)) {
            List<TagVO> tagVOs = tagIds.stream().map(tagId -> {
                Tag tag = tagService.getTagById(tagId);
                TagVO tagVO = new TagVO();
                tagVO.setId(tag.getId());
                tagVO.setName(tag.getName());
                tagVO.setColor(tag.getColor());
                return tagVO;
            }).collect(Collectors.toList());
            vo.setTags(tagVOs);
        } else {
            vo.setTags(new ArrayList<>());
        }
        
        return Result.success(vo);
    }
    
    @Operation(summary = "创建文章")
    @PostMapping("/admin")
    public Result<Long> createArticle(@Valid @RequestBody ArticleDTO dto, HttpServletRequest request) {
        Article article = new Article();
        article.setTitle(dto.getTitle());
        article.setContent(dto.getContent());
        article.setSummary(dto.getSummary());
        article.setCoverImage(dto.getCoverImage());
        article.setCategoryId(dto.getCategoryId());
        article.setStatus(dto.getStatus());
        
        // 从 JWT 获取当前用户ID
        Long userId = (Long) request.getAttribute("userId");
        article.setUserId(userId != null ? userId : 1L);
        
        Long id = articleService.createArticle(article);
        
        // 保存标签关联
        if (CollUtil.isNotEmpty(dto.getTagIds())) {
            articleService.saveArticleTags(id, dto.getTagIds());
        }
        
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
        
        // 更新标签关联
        articleService.saveArticleTags(id, dto.getTagIds());
        
        return Result.success(null);
    }
    
    @Operation(summary = "删除文章")
    @DeleteMapping("/admin/{id}")
    public Result<Void> deleteArticle(@Parameter(description = "文章ID") @PathVariable Long id) {
        articleService.deleteArticle(id);
        return Result.success(null);
    }
    
    @Operation(summary = "文章点赞")
    @PostMapping("/{id}/like")
    public Result<java.util.Map<String, Integer>> likeArticle(
            @Parameter(description = "文章ID") @PathVariable Long id,
            HttpServletRequest request) {
        String ipAddress = com.blog.common.utils.IpUtil.getClientIp(request);
        Integer likeCount = articleService.likeArticle(id, ipAddress);
        return Result.success(java.util.Map.of("likeCount", likeCount));
    }
    
    @Operation(summary = "取消点赞")
    @DeleteMapping("/{id}/like")
    public Result<java.util.Map<String, Integer>> unlikeArticle(
            @Parameter(description = "文章ID") @PathVariable Long id,
            HttpServletRequest request) {
        String ipAddress = com.blog.common.utils.IpUtil.getClientIp(request);
        Integer likeCount = articleService.unlikeArticle(id, ipAddress);
        return Result.success(java.util.Map.of("likeCount", likeCount));
    }
    
    @Operation(summary = "文章归档")
    @GetMapping("/archive")
    public Result<List<com.blog.vo.ArchiveVO>> getArchive() {
        java.util.Map<Integer, java.util.Map<Integer, List<Article>>> archiveMap = articleService.getArchive();
        
        // 转换为 VO
        List<com.blog.vo.ArchiveVO> archiveList = archiveMap.entrySet().stream()
            .map(this::convertToArchiveVO)
            .collect(Collectors.toList());
        
        return Result.success(archiveList);
    }
    
    /**
     * 转换为归档 VO
     */
    private com.blog.vo.ArchiveVO convertToArchiveVO(
            java.util.Map.Entry<Integer, java.util.Map<Integer, List<Article>>> yearEntry) {
        Integer year = yearEntry.getKey();
        
        List<com.blog.vo.ArchiveVO.MonthArchive> months = yearEntry.getValue().entrySet().stream()
            .map(this::convertToMonthArchive)
            .collect(Collectors.toList());
        
        return new com.blog.vo.ArchiveVO(year, months);
    }
    
    /**
     * 转换为月份归档
     */
    private com.blog.vo.ArchiveVO.MonthArchive convertToMonthArchive(
            java.util.Map.Entry<Integer, List<Article>> monthEntry) {
        Integer month = monthEntry.getKey();
        
        List<com.blog.vo.ArticleSimpleVO> articles = monthEntry.getValue().stream()
            .map(this::convertToArticleSimpleVO)
            .collect(Collectors.toList());
        
        return new com.blog.vo.ArchiveVO.MonthArchive(month, articles);
    }
    
    /**
     * 转换为简单文章 VO
     */
    private com.blog.vo.ArticleSimpleVO convertToArticleSimpleVO(Article article) {
        com.blog.vo.ArticleSimpleVO vo = new com.blog.vo.ArticleSimpleVO();
        vo.setId(article.getId());
        vo.setTitle(article.getTitle());
        return vo;
    }
    
    @Operation(summary = "热门文章")
    @GetMapping("/hot")
    public Result<List<com.blog.vo.HotArticleVO>> getHotArticles(
            @Parameter(description = "数量") @RequestParam(defaultValue = "10") Integer limit) {
        List<Article> articles = articleService.getHotArticles(limit);
        
        // 转换为 VO
        List<com.blog.vo.HotArticleVO> voList = articles.stream()
            .map(article -> new com.blog.vo.HotArticleVO(
                article.getId(),
                article.getTitle(),
                article.getViewCount()
            ))
            .collect(Collectors.toList());
        
        return Result.success(voList);
    }
}
