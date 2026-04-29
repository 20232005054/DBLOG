package com.blog.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 友情链接 VO
 */
@Data
public class FriendLinkVO {
    
    /**
     * 主键 ID
     */
    private Long id;
    
    /**
     * 链接名称
     */
    private String name;
    
    /**
     * 链接地址
     */
    private String url;
    
    /**
     * 头像/Logo
     */
    private String avatar;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * 排序
     */
    private Integer sortOrder;
    
    /**
     * 状态（0-禁用 1-启用）
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
