package com.blog.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论 VO
 */
@Data
public class CommentVO {
    
    private Long id;
    
    private String nickname;
    
    private String content;
    
    private LocalDateTime createdAt;
    
    private List<CommentVO> replies;  // 回复列表
}
