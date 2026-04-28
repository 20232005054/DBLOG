package com.blog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 文章请求 DTO
 */
@Data
public class ArticleDTO {
    
    @NotBlank(message = "标题不能为空")
    private String title;
    
    @NotBlank(message = "内容不能为空")
    private String content;
    
    private String summary;
    
    private String coverImage;
    
    @NotNull(message = "分类不能为空")
    private Long categoryId;
    
    private List<Long> tagIds;
    
    @NotNull(message = "状态不能为空")
    private Integer status;  // 0-草稿 1-已发布
}
