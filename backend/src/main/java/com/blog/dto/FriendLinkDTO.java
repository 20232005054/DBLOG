package com.blog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 友情链接 DTO
 */
@Data
public class FriendLinkDTO {
    
    /**
     * 链接名称
     */
    @NotBlank(message = "链接名称不能为空")
    private String name;
    
    /**
     * 链接地址
     */
    @NotBlank(message = "链接地址不能为空")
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
    @NotNull(message = "排序不能为空")
    private Integer sortOrder;
    
    /**
     * 状态（0-禁用 1-启用）
     */
    @NotNull(message = "状态不能为空")
    private Integer status;
}
