package com.blog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.entity.Article;

/**
 * 文章收藏服务接口
 */
public interface ArticleFavoriteService {
    
    /**
     * 收藏文章
     * @param articleId 文章ID
     * @param userId 用户ID
     */
    void favoriteArticle(Long articleId, Long userId);
    
    /**
     * 取消收藏
     * @param articleId 文章ID
     * @param userId 用户ID
     */
    void unfavoriteArticle(Long articleId, Long userId);
    
    /**
     * 检查是否已收藏
     * @param articleId 文章ID
     * @param userId 用户ID
     * @return 是否已收藏
     */
    boolean isFavorited(Long articleId, Long userId);
    
    /**
     * 统计文章收藏数
     * @param articleId 文章ID
     * @return 收藏数
     */
    Integer countByArticleId(Long articleId);
    
    /**
     * 分页查询用户收藏的文章列表
     * @param userId 用户ID
     * @param current 当前页
     * @param size 每页数量
     * @return 文章分页列表
     */
    Page<Article> pageFavoriteArticles(Long userId, Integer current, Integer size);
}
