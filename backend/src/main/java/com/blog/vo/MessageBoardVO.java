package com.blog.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 留言板 VO
 */
@Data
public class MessageBoardVO {
    
    private Long id;
    
    private String nickname;
    
    private String content;
    
    private LocalDateTime createdAt;
    
    private List<MessageBoardVO> replies;  // 回复列表
}
