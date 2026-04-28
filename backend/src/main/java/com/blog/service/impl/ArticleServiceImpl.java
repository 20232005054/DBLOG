package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.common.exception.BusinessException;
import com.blog.entity.Article;
import com.blog.mapper.ArticleMapper;
import com.blog.service.ArticleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 文章服务实现类
 */
@Slf4j
@Service
public class ArticleServiceImpl implements ArticleService {
    
    @Autowired
    private ArticleMapper articleMapper;
    
    @Override
    public Page<Article> pageArticles(Integer current, Integer size, Long categoryId, String keyword) {
        Page<Article> page = new Page<>(current, size);
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询已发布的文章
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
}
