package com.blog.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.common.PageResult;
import com.blog.common.Result;
import com.blog.dto.CommentDTO;
import com.blog.entity.Comment;
import com.blog.service.CommentService;
import com.blog.vo.CommentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 评论控制器
 */
@Tag(name = "评论管理")
@RestController
@RequestMapping("/api/comments")
public class CommentController {
    
    @Autowired
    private CommentService commentService;
    
    @Autowired
    private com.blog.common.utils.JwtUtil jwtUtil;
    
    @Autowired
    private com.blog.mapper.ArticleMapper articleMapper;
    
    @Operation(summary = "分页查询评论列表")
    @GetMapping("/article/{articleId}")
    public Result<PageResult<CommentVO>> listComments(
            @Parameter(description = "文章ID") @PathVariable Long articleId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer size) {
        Page<Comment> page = commentService.pageComments(articleId, current, size);
        
        // 转换为 VO
        List<CommentVO> voList = page.getRecords().stream().map(comment -> {
            CommentVO vo = new CommentVO();
            vo.setId(comment.getId());
            vo.setNickname(comment.getNickname());
            vo.setContent(comment.getContent());
            vo.setCreatedAt(comment.getCreatedAt());
            
            // 查询回复列表
            List<Comment> replies = commentService.listReplies(comment.getId());
            List<CommentVO> replyVOs = replies.stream().map(reply -> {
                CommentVO replyVO = new CommentVO();
                replyVO.setId(reply.getId());
                replyVO.setNickname(reply.getNickname());
                replyVO.setContent(reply.getContent());
                replyVO.setCreatedAt(reply.getCreatedAt());
                return replyVO;
            }).collect(Collectors.toList());
            vo.setReplies(replyVOs);
            
            return vo;
        }).collect(Collectors.toList());
        
        PageResult<CommentVO> result = new PageResult<>(page.getTotal(), voList);
        return Result.success(result);
    }
    
    @Operation(summary = "发表评论", description = "支持游客和登录用户，登录用户需在请求头携带Token")
    @PostMapping
    public Result<Long> createComment(@Valid @RequestBody CommentDTO dto, HttpServletRequest request) {
        Comment comment = new Comment();
        comment.setArticleId(dto.getArticleId());
        comment.setContent(dto.getContent());
        comment.setParentId(dto.getParentId());
        
        // 尝试从 JWT 获取用户ID（如果已登录）
        Long userId = extractUserIdFromToken(request);
        if (userId != null) {
            comment.setUserId(userId);
        }
        // 如果未登录，createComment 方法会自动生成游客昵称
        
        Long id = commentService.createComment(comment, request);
        return Result.success(id);
    }
    
    /**
     * 从请求头的Token中提取用户ID（可选认证）
     */
    private Long extractUserIdFromToken(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            try {
                if (jwtUtil.validateToken(token)) {
                    return jwtUtil.getUserIdFromToken(token);
                }
            } catch (Exception e) {
                // Token无效，当作游客处理
                return null;
            }
        }
        return null;
    }
    
    @Operation(summary = "管理员分页查询所有评论")
    @GetMapping("/admin")
    public Result<PageResult<CommentVO>> listCommentsAdmin(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer size,
            @Parameter(description = "文章ID（可选）") @RequestParam(required = false) Long articleId,
            @Parameter(description = "关键词（可选）") @RequestParam(required = false) String keyword) {
        Page<Comment> page = commentService.pageAllComments(current, size, articleId, keyword);
        
        // 转换为 VO
        List<CommentVO> voList = page.getRecords().stream().map(comment -> {
            CommentVO vo = new CommentVO();
            vo.setId(comment.getId());
            vo.setNickname(comment.getNickname());
            vo.setContent(comment.getContent());
            vo.setCreatedAt(comment.getCreatedAt());
            vo.setArticleId(comment.getArticleId());
            
            // 查询文章标题
            com.blog.entity.Article article = articleMapper.selectById(comment.getArticleId());
            if (article != null) {
                vo.setArticleTitle(article.getTitle());
            }
            
            // 查询回复列表
            List<Comment> replies = commentService.listReplies(comment.getId());
            List<CommentVO> replyVOs = replies.stream().map(reply -> {
                CommentVO replyVO = new CommentVO();
                replyVO.setId(reply.getId());
                replyVO.setNickname(reply.getNickname());
                replyVO.setContent(reply.getContent());
                replyVO.setCreatedAt(reply.getCreatedAt());
                return replyVO;
            }).collect(Collectors.toList());
            vo.setReplies(replyVOs);
            
            return vo;
        }).collect(Collectors.toList());
        
        PageResult<CommentVO> result = new PageResult<>(page.getTotal(), voList);
        return Result.success(result);
    }
    
    @Operation(summary = "删除评论")
    @DeleteMapping("/admin/{id}")
    public Result<Void> deleteComment(@Parameter(description = "评论ID") @PathVariable Long id) {
        commentService.deleteComment(id);
        return Result.success(null);
    }
}
