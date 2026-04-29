package com.blog.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 标签云 VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TagCloudVO {
    
    /**
     * 标签 ID
     */
    private Long id;
    
    /**
     * 标签名称
     */
    private String name;
    
    /**
     * 标签颜色
     */
    private String color;
    
    /**
     * 文章数量
     */
    private Integer articleCount;
    
    /**
     * 大小（small/medium/large）
     */
    private String size;
}
