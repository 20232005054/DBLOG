package com.blog.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 留言板请求 DTO
 */
@Data
public class MessageBoardDTO {
    
    @NotBlank(message = "留言内容不能为空")
    private String content;
    
    private Long parentId;  // 父留言ID，顶级留言为null
}
