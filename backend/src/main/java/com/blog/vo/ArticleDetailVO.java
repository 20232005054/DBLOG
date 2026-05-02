package com.blog.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章详情 VO
 */
@Data
public class ArticleDetailVO {
    
    private Long id;
    
    private String title;
    
    private String content;
    
    private String summary;
    
    private String coverImage;
    
    private Long categoryId;
    
    private String categoryName;
    
    private List<TagVO> tags;
    
    private Integer status;
    
    private Integer viewCount;
    
    private Integer likeCount;
    
    private Integer commentCount;
    
    private Integer wordCount;
    
    private Integer readTime;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime publishedAt;
    
    private ArticleSimpleVO prevArticle;
    
    private ArticleSimpleVO nextArticle;
}
