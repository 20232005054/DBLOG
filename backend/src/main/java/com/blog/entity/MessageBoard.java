package com.blog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 留言板实体类
 */
@Data
@TableName("message_board")
public class MessageBoard {
    
    /**
     * 主键 ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 父留言 ID（回复）
     */
    private Long parentId;
    
    /**
     * 用户 ID（登录用户）
     */
    private Long userId;
    
    /**
     * 昵称
     */
    private String nickname;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 留言内容
     */
    private String content;
    
    /**
     * IP 地址
     */
    private String ipAddress;
    
    /**
     * 状态（0-待审核 1-已通过）
     */
    private Integer status;
    
    /**
     * 是否删除（0-否 1-是）
     */
    @TableLogic
    private Integer isDeleted;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
