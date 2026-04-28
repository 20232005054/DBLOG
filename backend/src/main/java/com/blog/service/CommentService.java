package com.blog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.entity.Comment;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 评论服务接口
 */
public interface CommentService {
    
    /**
     * 分页查询评论列表
     */
    Page<Comment> pageComments(Long articleId, Integer current, Integer size);
    
    /**
     * 创建评论
     */
    Long createComment(Comment comment, HttpServletRequest request);
    
    /**
     * 删除评论
     */
    void deleteComment(Long id);
}
