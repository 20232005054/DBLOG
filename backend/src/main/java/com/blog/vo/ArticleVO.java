package com.blog.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章列表 VO
 */
@Data
public class ArticleVO {
    
    private Long id;
    
    private String title;
    
    private String summary;
    
    private String coverImage;
    
    private String categoryName;
    
    private List<TagVO> tags;
    
    private Integer viewCount;
    
    private Integer likeCount;
    
    private Integer commentCount;
    
    private Integer wordCount;
    
    private Integer readTime;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime publishedAt;
}
