package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.common.exception.BusinessException;
import com.blog.common.utils.IpUtil;
import com.blog.entity.Comment;
import com.blog.mapper.CommentMapper;
import com.blog.service.CommentService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 评论服务实现类
 */
@Slf4j
@Service
public class CommentServiceImpl implements CommentService {
    
    @Autowired
    private CommentMapper commentMapper;
    
    @Autowired
    private com.blog.mapper.UserMapper userMapper;
    
    @Autowired
    private com.blog.mapper.ArticleMapper articleMapper;
    
    @Override
    public Page<Comment> pageComments(Long articleId, Integer current, Integer size) {
        Page<Comment> page = new Page<>(current, size);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getArticleId, articleId)
               .eq(Comment::getStatus, 1)  // 只查询已通过的评论
               .isNull(Comment::getParentId)  // 只查询顶级评论
               .orderByDesc(Comment::getCreatedAt);
        return commentMapper.selectPage(page, wrapper);
    }
    
    @Override
    public Page<Comment> pageAllComments(Integer current, Integer size, Long articleId, String keyword) {
        Page<Comment> page = new Page<>(current, size);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        
        // 可选的文章ID过滤
        if (articleId != null) {
            wrapper.eq(Comment::getArticleId, articleId);
        }
        
        // 可选的关键词搜索（搜索昵称或内容）
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(Comment::getNickname, keyword)
                             .or()
                             .like(Comment::getContent, keyword));
        }
        
        // 只查询顶级评论（不包括回复）
        wrapper.isNull(Comment::getParentId)
               .orderByDesc(Comment::getCreatedAt);
        
        return commentMapper.selectPage(page, wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createComment(Comment comment, HttpServletRequest request) {
        // 获取 IP 地址
        String ip = IpUtil.getClientIp(request);
        comment.setIpAddress(ip);
        
        // 如果是登录用户，从数据库查询用户昵称
        if (comment.getUserId() != null) {
            com.blog.entity.User user = userMapper.selectById(comment.getUserId());
            if (user != null) {
                comment.setNickname(user.getNickname());
                comment.setEmail(user.getEmail());
            }
        } else {
            // 如果是游客评论，基于 IP 生成昵称
            comment.setNickname(IpUtil.generateVisitorNickname(ip));
            comment.setEmail(null);
        }
        
        // 获取 User-Agent
        comment.setUserAgent(request.getHeader("User-Agent"));
        
        // 默认状态为已通过（阶段 3 会加 AI 审查）
        comment.setStatus(1);
        
        commentMapper.insert(comment);
        log.info("创建评论：{} - {}", comment.getNickname(), comment.getContent());
        return comment.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        commentMapper.deleteById(id);
        log.info("删除评论：{}", id);
    }
    
    @Override
    public Integer countByArticleId(Long articleId) {
        Long count = commentMapper.selectCount(
            new LambdaQueryWrapper<Comment>()
                .eq(Comment::getArticleId, articleId)
                .eq(Comment::getStatus, 1)  // 只统计已通过的评论
        );
        return count.intValue();
    }
    
    @Override
    public java.util.List<Comment> listReplies(Long parentId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getParentId, parentId)
               .eq(Comment::getStatus, 1)
               .orderByAsc(Comment::getCreatedAt);
        return commentMapper.selectList(wrapper);
    }
}
