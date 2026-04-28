package com.blog.vo;

import lombok.Data;

/**
 * 文章简单信息 VO（用于上一篇/下一篇）
 */
@Data
public class ArticleSimpleVO {
    
    private Long id;
    
    private String title;
}
