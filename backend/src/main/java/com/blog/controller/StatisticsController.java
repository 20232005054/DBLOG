package com.blog.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.common.Result;
import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.entity.Comment;
import com.blog.entity.Tag;
import com.blog.mapper.ArticleMapper;
import com.blog.mapper.CategoryMapper;
import com.blog.mapper.CommentMapper;
import com.blog.mapper.TagMapper;
import com.blog.vo.SiteStatisticsVO;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 统计控制器
 */
@Slf4j
@io.swagger.v3.oas.annotations.tags.Tag(name = "统计管理")
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {
    
    @Autowired
    private ArticleMapper articleMapper;
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    @Autowired
    private TagMapper tagMapper;
    
    @Autowired
    private CommentMapper commentMapper;
    
    @Operation(summary = "站点统计")
    @GetMapping("/site")
    public Result<SiteStatisticsVO> getSiteStatistics() {
        // 统计文章总数（只统计已发布）
        Long articleCount = articleMapper.selectCount(
            new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, 1)
        );
        
        // 统计分类总数
        Long categoryCount = categoryMapper.selectCount(null);
        
        // 统计标签总数
        Long tagCount = tagMapper.selectCount(null);
        
        // 统计评论总数（只统计已通过）
        Long commentCount = commentMapper.selectCount(
            new LambdaQueryWrapper<Comment>()
                .eq(Comment::getStatus, 1)
        );
        
        // 统计总浏览量
        List<Article> articles = articleMapper.selectList(
            new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, 1)
                .select(Article::getViewCount)
        );
        Long viewCount = articles.stream()
            .mapToLong(article -> article.getViewCount() != null ? article.getViewCount() : 0)
            .sum();
        
        SiteStatisticsVO vo = new SiteStatisticsVO(
            articleCount,
            categoryCount,
            tagCount,
            commentCount,
            viewCount
        );
        
        return Result.success(vo);
    }
}
