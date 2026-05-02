package com.blog.controller;

import com.blog.common.Result;
import com.blog.dto.TagDTO;
import com.blog.service.TagService;
import com.blog.vo.TagVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 标签控制器
 */
@Tag(name = "标签管理")
@RestController
@RequestMapping("/api/tags")
public class TagController {
    
    @Autowired
    private TagService tagService;
    
    @Autowired
    private com.blog.service.ArticleService articleService;
    
    @Operation(summary = "获取标签列表")
    @GetMapping
    public Result<List<TagVO>> listTags() {
        List<com.blog.entity.Tag> tags = tagService.listTags();
        
        // 转换为 VO
        List<TagVO> voList = tags.stream().map(tag -> {
            TagVO vo = new TagVO();
            vo.setId(tag.getId());
            vo.setName(tag.getName());
            vo.setColor(tag.getColor());
            vo.setCreatedAt(tag.getCreatedAt());
            // 统计文章数
            vo.setArticleCount(articleService.countByTagId(tag.getId()));
            return vo;
        }).collect(Collectors.toList());
        
        return Result.success(voList);
    }
    
    @Operation(summary = "创建标签")
    @PostMapping("/admin")
    public Result<Long> createTag(@Valid @RequestBody TagDTO dto) {
        com.blog.entity.Tag tag = new com.blog.entity.Tag();
        tag.setName(dto.getName());
        tag.setColor(dto.getColor());
        Long id = tagService.createTag(tag);
        return Result.success(id);
    }
    
    @Operation(summary = "更新标签")
    @PutMapping("/admin/{id}")
    public Result<Void> updateTag(
            @Parameter(description = "标签ID") @PathVariable Long id,
            @Valid @RequestBody TagDTO dto) {
        com.blog.entity.Tag tag = new com.blog.entity.Tag();
        tag.setId(id);
        tag.setName(dto.getName());
        tag.setColor(dto.getColor());
        tagService.updateTag(tag);
        return Result.success(null);
    }
    
    @Operation(summary = "删除标签")
    @DeleteMapping("/admin/{id}")
    public Result<Void> deleteTag(@Parameter(description = "标签ID") @PathVariable Long id) {
        tagService.deleteTag(id);
        return Result.success(null);
    }
    
    @Operation(summary = "标签云")
    @GetMapping("/cloud")
    public Result<List<com.blog.vo.TagCloudVO>> getTagCloud() {
        List<com.blog.vo.TagCloudVO> tagCloud = tagService.getTagCloud();
        return Result.success(tagCloud);
    }
}
