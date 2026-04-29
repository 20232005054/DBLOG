package com.blog.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.common.exception.BusinessException;
import com.blog.entity.Article;
import com.blog.entity.ArticleTag;
import com.blog.mapper.ArticleMapper;
import com.blog.mapper.ArticleTagMapper;
import com.blog.service.ArticleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文章服务实现类
 */
@Slf4j
@Service
public class ArticleServiceImpl implements ArticleService {
    
    @Autowired
    private ArticleMapper articleMapper;
    
    @Autowired
    private ArticleTagMapper articleTagMapper;
    
    @Autowired
    private com.blog.mapper.ArticleLikeMapper articleLikeMapper;
    
    @Override
    public Page<Article> pageArticles(Integer current, Integer size, Long categoryId, String keyword) {
        Page<Article> page = new Page<>(current, size);
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        
        // 前台只查询已发布的文章
        wrapper.eq(Article::getStatus, 1);
        
        // 分类筛选
        if (categoryId != null) {
            wrapper.eq(Article::getCategoryId, categoryId);
        }
        
        // 关键词搜索
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Article::getTitle, keyword)
                             .or()
                             .like(Article::getContent, keyword));
        }
        
        // 按发布时间倒序
        wrapper.orderByDesc(Article::getPublishedAt);
        
        return articleMapper.selectPage(page, wrapper);
    }
    
    @Override
    public Page<Article> pageArticlesAdmin(Integer current, Integer size, Integer status, Long categoryId, String keyword) {
        Page<Article> page = new Page<>(current, size);
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        
        // 状态筛选（null 表示查询所有状态）
        if (status != null) {
            wrapper.eq(Article::getStatus, status);
        }
        
        // 分类筛选
        if (categoryId != null) {
            wrapper.eq(Article::getCategoryId, categoryId);
        }
        
        // 关键词搜索
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Article::getTitle, keyword)
                             .or()
                             .like(Article::getContent, keyword));
        }
        
        // 按创建时间倒序
        wrapper.orderByDesc(Article::getCreatedAt);
        
        return articleMapper.selectPage(page, wrapper);
    }
    
    @Override
    public Article getArticleById(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        return article;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createArticle(Article article) {
        // 计算字数
        if (StringUtils.hasText(article.getContent())) {
            article.setWordCount(article.getContent().length());
            // 计算阅读时长（按 300 字/分钟）
            article.setReadTime((int) Math.ceil(article.getWordCount() / 300.0));
        }
        
        // 如果是发布状态，设置发布时间
        if (article.getStatus() == 1) {
            article.setPublishedAt(LocalDateTime.now());
        }
        
        articleMapper.insert(article);
        return article.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateArticle(Article article) {
        Article existArticle = getArticleById(article.getId());
        
        // 计算字数
        if (StringUtils.hasText(article.getContent())) {
            article.setWordCount(article.getContent().length());
            article.setReadTime((int) Math.ceil(article.getWordCount() / 300.0));
        }
        
        // 如果从草稿改为发布，设置发布时间
        if (existArticle.getStatus() == 0 && article.getStatus() == 1) {
            article.setPublishedAt(LocalDateTime.now());
        }
        
        articleMapper.updateById(article);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteArticle(Long id) {
        Article article = getArticleById(id);
        articleMapper.deleteById(id);
        log.info("删除文章：{}", article.getTitle());
    }
    
    @Override
    public void incrementViewCount(Long id) {
        Article article = getArticleById(id);
        article.setViewCount(article.getViewCount() + 1);
        articleMapper.updateById(article);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveArticleTags(Long articleId, List<Long> tagIds) {
        // 1. 删除旧的标签关联
        articleTagMapper.delete(
            new LambdaQueryWrapper<ArticleTag>()
                .eq(ArticleTag::getArticleId, articleId)
        );
        
        // 2. 保存新的标签关联
        if (CollUtil.isNotEmpty(tagIds)) {
            for (Long tagId : tagIds) {
                ArticleTag articleTag = new ArticleTag();
                articleTag.setArticleId(articleId);
                articleTag.setTagId(tagId);
                articleTagMapper.insert(articleTag);
            }
            log.info("保存文章标签关联：articleId={}, tagIds={}", articleId, tagIds);
        }
    }
    
    @Override
    public List<Long> getTagIdsByArticleId(Long articleId) {
        List<ArticleTag> articleTags = articleTagMapper.selectList(
            new LambdaQueryWrapper<ArticleTag>()
                .eq(ArticleTag::getArticleId, articleId)
        );
        return articleTags.stream()
            .map(ArticleTag::getTagId)
            .collect(Collectors.toList());
    }
    
    @Override
    public Integer countByCategoryId(Long categoryId) {
        Long count = articleMapper.selectCount(
            new LambdaQueryWrapper<Article>()
                .eq(Article::getCategoryId, categoryId)
                .eq(Article::getStatus, 1)  // 只统计已发布的文章
        );
        return count.intValue();
    }
    
    @Override
    public Integer countByTagId(Long tagId) {
        // 先查询该标签关联的所有文章ID
        List<ArticleTag> articleTags = articleTagMapper.selectList(
            new LambdaQueryWrapper<ArticleTag>()
                .eq(ArticleTag::getTagId, tagId)
        );
        
        if (articleTags.isEmpty()) {
            return 0;
        }
        
        List<Long> articleIds = articleTags.stream()
            .map(ArticleTag::getArticleId)
            .collect(Collectors.toList());
        
        // 统计这些文章中已发布的数量
        Long count = articleMapper.selectCount(
            new LambdaQueryWrapper<Article>()
                .in(Article::getId, articleIds)
                .eq(Article::getStatus, 1)  // 只统计已发布的文章
        );
        return count.intValue();
    }
    
    @Override
    public Article getPrevArticle(Long currentArticleId, java.time.LocalDateTime publishedAt) {
        if (publishedAt == null) {
            return null;
        }
        
        List<Article> articles = articleMapper.selectList(
            new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, 1)  // 只查询已发布的文章
                .lt(Article::getPublishedAt, publishedAt)  // 发布时间早于当前文章
                .orderByDesc(Article::getPublishedAt)  // 按发布时间降序
                .last("LIMIT 1")  // 只取一条
        );
        
        return articles.isEmpty() ? null : articles.get(0);
    }
    
    @Override
    public Article getNextArticle(Long currentArticleId, java.time.LocalDateTime publishedAt) {
        if (publishedAt == null) {
            return null;
        }
        
        List<Article> articles = articleMapper.selectList(
            new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, 1)  // 只查询已发布的文章
                .gt(Article::getPublishedAt, publishedAt)  // 发布时间晚于当前文章
                .orderByAsc(Article::getPublishedAt)  // 按发布时间升序
                .last("LIMIT 1")  // 只取一条
        );
        
        return articles.isEmpty() ? null : articles.get(0);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer likeArticle(Long articleId, String ipAddress) {
        // 检查文章是否存在
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        
        // 检查是否已点赞
        if (hasLiked(articleId, ipAddress)) {
            throw new BusinessException("您已经点赞过了");
        }
        
        // 创建点赞记录
        com.blog.entity.ArticleLike articleLike = new com.blog.entity.ArticleLike();
        articleLike.setArticleId(articleId);
        articleLike.setIpAddress(ipAddress);
        articleLike.setCreatedAt(LocalDateTime.now());
        articleLikeMapper.insert(articleLike);
        
        // 更新文章点赞数
        article.setLikeCount(article.getLikeCount() + 1);
        articleMapper.updateById(article);
        
        log.info("文章点赞成功：articleId={}, ip={}", articleId, ipAddress);
        return article.getLikeCount();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer unlikeArticle(Long articleId, String ipAddress) {
        // 检查文章是否存在
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        
        // 检查是否已点赞
        if (!hasLiked(articleId, ipAddress)) {
            throw new BusinessException("您还未点赞");
        }
        
        // 删除点赞记录
        articleLikeMapper.delete(
            new LambdaQueryWrapper<com.blog.entity.ArticleLike>()
                .eq(com.blog.entity.ArticleLike::getArticleId, articleId)
                .eq(com.blog.entity.ArticleLike::getIpAddress, ipAddress)
        );
        
        // 更新文章点赞数
        article.setLikeCount(Math.max(0, article.getLikeCount() - 1));
        articleMapper.updateById(article);
        
        log.info("取消点赞成功：articleId={}, ip={}", articleId, ipAddress);
        return article.getLikeCount();
    }
    
    @Override
    public boolean hasLiked(Long articleId, String ipAddress) {
        Long count = articleLikeMapper.selectCount(
            new LambdaQueryWrapper<com.blog.entity.ArticleLike>()
                .eq(com.blog.entity.ArticleLike::getArticleId, articleId)
                .eq(com.blog.entity.ArticleLike::getIpAddress, ipAddress)
        );
        return count > 0;
    }
    
    @Override
    public java.util.Map<Integer, java.util.Map<Integer, java.util.List<Article>>> getArchive() {
        // 查询所有已发布的文章，按发布时间降序
        List<Article> articles = articleMapper.selectList(
            new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, 1)
                .orderByDesc(Article::getPublishedAt)
        );
        
        // 按年月分组
        java.util.Map<Integer, java.util.Map<Integer, java.util.List<Article>>> archive = new java.util.LinkedHashMap<>();
        
        for (Article article : articles) {
            if (article.getPublishedAt() == null) {
                continue;
            }
            
            int year = article.getPublishedAt().getYear();
            int month = article.getPublishedAt().getMonthValue();
            
            archive.computeIfAbsent(year, k -> new java.util.LinkedHashMap<>())
                   .computeIfAbsent(month, k -> new java.util.ArrayList<>())
                   .add(article);
        }
        
        return archive;
    }
    
    @Override
    public java.util.List<Article> getHotArticles(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        
        return articleMapper.selectList(
            new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, 1)  // 只查询已发布的文章
                .orderByDesc(Article::getViewCount)  // 按浏览量降序
                .last("LIMIT " + limit)
        );
    }
}
