package com.blog.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 网站配置 VO
 */
@Data
public class SiteConfigVO {
    
    private Long id;
    
    private String configKey;
    
    private String configValue;
    
    private String description;
    
    private LocalDateTime updatedAt;
}
