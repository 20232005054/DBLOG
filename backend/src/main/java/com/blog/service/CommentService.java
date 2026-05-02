package com.blog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.entity.Comment;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * 评论服务接口
 */
public interface CommentService {
    
    /**
     * 分页查询评论列表（按文章）
     */
    Page<Comment> pageComments(Long articleId, Integer current, Integer size);
    
    /**
     * 分页查询所有评论（管理员）
     */
    Page<Comment> pageAllComments(Integer current, Integer size, Long articleId, String keyword);
    
    /**
     * 创建评论
     */
    Long createComment(Comment comment, HttpServletRequest request);
    
    /**
     * 删除评论
     */
    void deleteComment(Long id);
    
    /**
     * 统计文章评论数
     */
    Integer countByArticleId(Long articleId);
    
    /**
     * 查询评论的回复列表
     */
    List<Comment> listReplies(Long parentId);
}
