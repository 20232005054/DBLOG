package com.blog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 友情链接实体
 */
@Data
@TableName("friend_link")
public class FriendLink {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private String url;
    
    private String avatar;
    
    private String description;
    
    private Integer sortOrder;
    
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
