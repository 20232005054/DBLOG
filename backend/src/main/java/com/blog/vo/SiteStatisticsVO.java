package com.blog.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 站点统计 VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SiteStatisticsVO {
    
    /**
     * 文章总数
     */
    private Long articleCount;
    
    /**
     * 分类总数
     */
    private Long categoryCount;
    
    /**
     * 标签总数
     */
    private Long tagCount;
    
    /**
     * 评论总数
     */
    private Long commentCount;
    
    /**
     * 总浏览量
     */
    private Long viewCount;
}
