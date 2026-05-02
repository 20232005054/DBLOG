package com.blog.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 标签 VO
 */
@Data
public class TagVO {
    
    private Long id;
    
    private String name;
    
    private String color;
    
    private Integer articleCount;
    
    private LocalDateTime createdAt;
}
