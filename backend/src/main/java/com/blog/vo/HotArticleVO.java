package com.blog.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 热门文章 VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HotArticleVO {
    
    /**
     * 文章 ID
     */
    private Long id;
    
    /**
     * 文章标题
     */
    private String title;
    
    /**
     * 浏览量
     */
    private Integer viewCount;
}
