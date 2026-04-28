package com.blog.controller;

import com.blog.common.Result;
import com.blog.dto.TagDTO;
import com.blog.entity.Tag;
import com.blog.service.TagService;
import com.blog.vo.TagVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 标签控制器
 */
@Tag(name = "标签管理")
@RestController
@RequestMapping("/api/tags")
public class TagController {
    
    @Autowired
    private TagService tagService;
    
    @Operation(summary = "获取标签列表")
    @GetMapping
    public Result<List<TagVO>> listTags() {
        List<Tag> tags = tagService.listAll();
        // TODO: 转换为 VO 并统计文章数
        return Result.success(null);
    }
    
    @Operation(summary = "创建标签")
    @PostMapping("/admin")
    public Result<Long> createTag(@Valid @RequestBody TagDTO dto) {
        Tag tag = new Tag();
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
        Tag tag = new Tag();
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
}
