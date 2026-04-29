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
            // TODO: 查询回复列表
            return vo;
        }).collect(Collectors.toList());
        
        PageResult<CommentVO> result = new PageResult<>(page.getTotal(), voList);
        return Result.success(result);
    }
    
    @Operation(summary = "发表评论")
    @PostMapping
    public Result<Long> createComment(@Valid @RequestBody CommentDTO dto, HttpServletRequest request) {
        Comment comment = new Comment();
        comment.setArticleId(dto.getArticleId());
        comment.setContent(dto.getContent());
        comment.setParentId(dto.getParentId());
        // TODO: 从 JWT 获取用户ID（如果已登录）
        Long id = commentService.createComment(comment, request);
        return Result.success(id);
    }
    
    @Operation(summary = "删除评论")
    @DeleteMapping("/admin/{id}")
    public Result<Void> deleteComment(@Parameter(description = "评论ID") @PathVariable Long id) {
        commentService.deleteComment(id);
        return Result.success(null);
    }
}
