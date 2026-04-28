package com.blog.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 标签请求 DTO
 */
@Data
public class TagDTO {
    
    @NotBlank(message = "标签名称不能为空")
    private String name;
    
    private String color = "#409EFF";
}
