package com.blog.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.common.PageResult;
import com.blog.common.Result;
import com.blog.dto.MessageBoardDTO;
import com.blog.entity.MessageBoard;
import com.blog.service.MessageBoardService;
import com.blog.vo.MessageBoardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 留言板控制器
 */
@Tag(name = "留言板管理")
@RestController
@RequestMapping("/api/messages")
@Slf4j
public class MessageBoardController {
    
    @Autowired
    private MessageBoardService messageBoardService;
    
    @Autowired
    private com.blog.common.utils.JwtUtil jwtUtil;
    
    @Operation(summary = "分页查询留言列表")
    @GetMapping
    public Result<PageResult<MessageBoardVO>> listMessages(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer size) {
        Page<MessageBoard> page = messageBoardService.pageMessages(current, size);
        
        // 转换为 VO
        List<MessageBoardVO> voList = page.getRecords().stream().map(message -> {
            MessageBoardVO vo = new MessageBoardVO();
            vo.setId(message.getId());
            vo.setNickname(message.getNickname());
            vo.setContent(message.getContent());
            vo.setCreatedAt(message.getCreatedAt());
            
            // 查询回复列表
            List<MessageBoard> replies = messageBoardService.listReplies(message.getId());
            List<MessageBoardVO> replyVOs = replies.stream().map(reply -> {
                MessageBoardVO replyVO = new MessageBoardVO();
                replyVO.setId(reply.getId());
                replyVO.setNickname(reply.getNickname());
                replyVO.setContent(reply.getContent());
                replyVO.setCreatedAt(reply.getCreatedAt());
                return replyVO;
            }).collect(Collectors.toList());
            vo.setReplies(replyVOs);
            
            return vo;
        }).collect(Collectors.toList());
        
        PageResult<MessageBoardVO> result = new PageResult<>(page.getTotal(), voList);
        return Result.success(result);
    }
    
    @Operation(summary = "发表留言", description = "支持游客和登录用户，登录用户需在请求头携带Token")
    @PostMapping
    public Result<Long> createMessage(@Valid @RequestBody MessageBoardDTO dto, HttpServletRequest request) {
        MessageBoard messageBoard = new MessageBoard();
        messageBoard.setContent(dto.getContent());
        messageBoard.setParentId(dto.getParentId());
        
        // 尝试从 JWT 获取用户ID（如果已登录）
        Long userId = extractUserIdFromToken(request);
        if (userId != null) {
            messageBoard.setUserId(userId);
        }
        // 如果未登录，createMessage 方法会自动生成游客昵称
        
        Long id = messageBoardService.createMessage(messageBoard, request);
        return Result.success(id);
    }
    
    /**
     * 从请求头的Token中提取用户ID（可选认证）
     */
    private Long extractUserIdFromToken(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        log.debug("Authorization header: {}", token);
        
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            log.debug("Extracted token: {}", token);
            try {
                if (jwtUtil.validateToken(token)) {
                    Long userId = jwtUtil.getUserIdFromToken(token);
                    log.info("成功从Token中提取用户ID: {}", userId);
                    return userId;
                } else {
                    log.warn("Token验证失败");
                }
            } catch (Exception e) {
                // Token无效，当作游客处理
                log.warn("Token解析异常: {}", e.getMessage());
                return null;
            }
        } else {
            log.debug("未找到有效的Authorization header");
        }
        return null;
    }
    
    @Operation(summary = "删除留言")
    @DeleteMapping("/admin/{id}")
    public Result<Void> deleteMessage(@Parameter(description = "留言ID") @PathVariable Long id) {
        messageBoardService.deleteMessage(id);
        return Result.success(null);
    }
}
