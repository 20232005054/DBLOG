package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.common.exception.BusinessException;
import com.blog.entity.Article;
import com.blog.entity.ArticleFavorite;
import com.blog.mapper.ArticleFavoriteMapper;
import com.blog.mapper.ArticleMapper;
import com.blog.service.ArticleFavoriteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文章收藏服务实现类
 */
@Slf4j
@Service
public class ArticleFavoriteServiceImpl implements ArticleFavoriteService {
    
    @Autowired
    private ArticleFavoriteMapper articleFavoriteMapper;
    
    @Autowired
    private ArticleMapper articleMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void favoriteArticle(Long articleId, Long userId) {
        // 检查文章是否存在
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        
        // 检查是否已收藏
        if (isFavorited(articleId, userId)) {
            throw new BusinessException("您已经收藏过该文章");
        }
        
        // 创建收藏记录
        ArticleFavorite favorite = new ArticleFavorite();
        favorite.setArticleId(articleId);
        favorite.setUserId(userId);
        favorite.setCreatedAt(LocalDateTime.now());
        articleFavoriteMapper.insert(favorite);
        
        log.info("收藏文章成功：articleId={}, userId={}", articleId, userId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfavoriteArticle(Long articleId, Long userId) {
        // 检查是否已收藏
        if (!isFavorited(articleId, userId)) {
            throw new BusinessException("您还未收藏该文章");
        }
        
        // 删除收藏记录
        articleFavoriteMapper.delete(
            new LambdaQueryWrapper<ArticleFavorite>()
                .eq(ArticleFavorite::getArticleId, articleId)
                .eq(ArticleFavorite::getUserId, userId)
        );
        
        log.info("取消收藏成功：articleId={}, userId={}", articleId, userId);
    }
    
    @Override
    public boolean isFavorited(Long articleId, Long userId) {
        Long count = articleFavoriteMapper.selectCount(
            new LambdaQueryWrapper<ArticleFavorite>()
                .eq(ArticleFavorite::getArticleId, articleId)
                .eq(ArticleFavorite::getUserId, userId)
        );
        return count > 0;
    }
    
    @Override
    public Integer countByArticleId(Long articleId) {
        Long count = articleFavoriteMapper.selectCount(
            new LambdaQueryWrapper<ArticleFavorite>()
                .eq(ArticleFavorite::getArticleId, articleId)
        );
        return count.intValue();
    }
    
    @Override
    public Page<Article> pageFavoriteArticles(Long userId, Integer current, Integer size) {
        // 1. 查询用户收藏的文章ID列表
        List<ArticleFavorite> favorites = articleFavoriteMapper.selectList(
            new LambdaQueryWrapper<ArticleFavorite>()
                .eq(ArticleFavorite::getUserId, userId)
                .orderByDesc(ArticleFavorite::getCreatedAt)
        );
        
        if (favorites.isEmpty()) {
            return new Page<>(current, size);
        }
        
        List<Long> articleIds = favorites.stream()
            .map(ArticleFavorite::getArticleId)
            .collect(Collectors.toList());
        
        // 2. 分页查询文章（只查询已发布的）
        Page<Article> page = new Page<>(current, size);
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Article::getId, articleIds)
               .eq(Article::getStatus, 1)  // 只查询已发布的文章
               .orderByDesc(Article::getPublishedAt);
        
        return articleMapper.selectPage(page, wrapper);
    }
}
