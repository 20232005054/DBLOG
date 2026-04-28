package com.blog.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 分类请求 DTO
 */
@Data
public class CategoryDTO {
    
    @NotBlank(message = "分类名称不能为空")
    private String name;
    
    private String description;
    
    private Integer sortOrder = 0;
}
