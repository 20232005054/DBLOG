package com.blog.dto;

import lombok.Data;

/**
 * 文章查询 DTO
 */
@Data
public class ArticleQueryDTO {
    
    private Integer current = 1;
    
    private Integer size = 10;
    
    private Long categoryId;
    
    private Long tagId;
    
    private String keyword;
    
    private String orderBy = "created_at";  // created_at, view_count, like_count
}
