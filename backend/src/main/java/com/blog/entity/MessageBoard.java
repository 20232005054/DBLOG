package com.blog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 留言板实体
 */
@Data
@TableName("message_board")
public class MessageBoard {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long parentId;
    
    private Long userId;
    
    private String nickname;
    
    private String email;
    
    private String content;
    
    private String ipAddress;
    
    private Integer status;
    
    @TableLogic
    private Integer isDeleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
