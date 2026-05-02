package com.blog.controller;

import com.blog.common.Result;
import com.blog.dto.CategoryDTO;
import com.blog.entity.Category;
import com.blog.service.CategoryService;
import com.blog.vo.CategoryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 分类控制器
 */
@Tag(name = "分类管理")
@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    
    @Autowired
    private CategoryService categoryService;
    
    @Autowired
    private com.blog.service.ArticleService articleService;
    
    @Operation(summary = "获取分类列表")
    @GetMapping
    public Result<List<CategoryVO>> listCategories() {
        List<Category> categories = categoryService.listCategories();
        
        // 转换为 VO
        List<CategoryVO> voList = categories.stream().map(category -> {
            CategoryVO vo = new CategoryVO();
            vo.setId(category.getId());
            vo.setName(category.getName());
            vo.setDescription(category.getDescription());
            vo.setSortOrder(category.getSortOrder());
            vo.setCreatedAt(category.getCreatedAt());
            // 统计文章数
            vo.setArticleCount(articleService.countByCategoryId(category.getId()));
            return vo;
        }).collect(Collectors.toList());
        
        return Result.success(voList);
    }
    
    @Operation(summary = "创建分类")
    @PostMapping("/admin")
    public Result<Long> createCategory(@Valid @RequestBody CategoryDTO dto) {
        Category category = new Category();
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setSortOrder(dto.getSortOrder());
        Long id = categoryService.createCategory(category);
        return Result.success(id);
    }
    
    @Operation(summary = "更新分类")
    @PutMapping("/admin/{id}")
    public Result<Void> updateCategory(
            @Parameter(description = "分类ID") @PathVariable Long id,
            @Valid @RequestBody CategoryDTO dto) {
        Category category = new Category();
        category.setId(id);
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setSortOrder(dto.getSortOrder());
        categoryService.updateCategory(category);
        return Result.success(null);
    }
    
    @Operation(summary = "删除分类")
    @DeleteMapping("/admin/{id}")
    public Result<Void> deleteCategory(@Parameter(description = "分类ID") @PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success(null);
    }
}
