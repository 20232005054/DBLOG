package com.blog.common.enums;

import lombok.Getter;

/**
 * 文章状态枚举
 */
@Getter
public enum ArticleStatus {
    
    DRAFT(0, "草稿"),
    PUBLISHED(1, "已发布"),
    ARCHIVED(2, "已归档");
    
    private final Integer code;
    private final String desc;
    
    ArticleStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
