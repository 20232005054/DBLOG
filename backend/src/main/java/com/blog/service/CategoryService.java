package com.blog.service;

import com.blog.entity.Category;

import java.util.List;

/**
 * 分类服务接口
 */
public interface CategoryService {
    
    /**
     * 查询所有分类
     */
    List<Category> listCategories();
    
    /**
     * 根据 ID 查询分类
     */
    Category getCategoryById(Long id);
    
    /**
     * 创建分类
     */
    Long createCategory(Category category);
    
    /**
     * 更新分类
     */
    void updateCategory(Category category);
    
    /**
     * 删除分类
     */
    void deleteCategory(Long id);
}
