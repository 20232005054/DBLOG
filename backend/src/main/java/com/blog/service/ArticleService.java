package com.blog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.entity.Article;

import java.util.List;

/**
 * 文章服务接口
 */
public interface ArticleService {
    
    /**
     * 分页查询文章列表（前台 - 只查已发布）
     */
    Page<Article> pageArticles(Integer current, Integer size, Long categoryId, String keyword);
    
    /**
     * 分页查询文章列表（后台 - 查所有状态）
     */
    Page<Article> pageArticlesAdmin(Integer current, Integer size, Integer status, Long categoryId, String keyword);
    
    /**
     * 根据 ID 查询文章详情
     */
    Article getArticleById(Long id);
    
    /**
     * 创建文章
     */
    Long createArticle(Article article);
    
    /**
     * 更新文章
     */
    void updateArticle(Article article);
    
    /**
     * 删除文章
     */
    void deleteArticle(Long id);
    
    /**
     * 增加浏览量
     */
    void incrementViewCount(Long id);
    
    /**
     * 保存文章标签关联
     */
    void saveArticleTags(Long articleId, List<Long> tagIds);
    
    /**
     * 根据文章 ID 查询标签 ID 列表
     */
    List<Long> getTagIdsByArticleId(Long articleId);
    
    /**
     * 统计分类下的文章数（只统计已发布）
     */
    Integer countByCategoryId(Long categoryId);
    
    /**
     * 统计标签下的文章数（只统计已发布）
     */
    Integer countByTagId(Long tagId);
    
    /**
     * 查询上一篇文章（发布时间早于当前文章的最近一篇）
     */
    Article getPrevArticle(Long currentArticleId, java.time.LocalDateTime publishedAt);
    
    /**
     * 查询下一篇文章（发布时间晚于当前文章的最近一篇）
     */
    Article getNextArticle(Long currentArticleId, java.time.LocalDateTime publishedAt);
    
    /**
     * 文章点赞（基于 IP）
     */
    Integer likeArticle(Long articleId, String ipAddress);
    
    /**
     * 取消点赞
     */
    Integer unlikeArticle(Long articleId, String ipAddress);
    
    /**
     * 检查是否已点赞
     */
    boolean hasLiked(Long articleId, String ipAddress);
    
    /**
     * 文章归档（按年月分组）
     */
    java.util.Map<Integer, java.util.Map<Integer, java.util.List<Article>>> getArchive();
    
    /**
     * 热门文章列表
     */
    java.util.List<Article> getHotArticles(Integer limit);
}
