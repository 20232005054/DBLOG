package com.blog.service.impl;

import com.blog.common.exception.BusinessException;
import com.blog.entity.Tag;
import com.blog.mapper.TagMapper;
import com.blog.service.TagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 标签服务实现类
 */
@Slf4j
@Service
public class TagServiceImpl implements TagService {
    
    @Autowired
    private TagMapper tagMapper;
    
    @Autowired
    private com.blog.service.ArticleService articleService;
    
    @Override
    public List<Tag> listTags() {
        return tagMapper.selectList(null);
    }
    
    @Override
    public Tag getTagById(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new BusinessException("标签不存在");
        }
        return tag;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTag(Tag tag) {
        tagMapper.insert(tag);
        return tag.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTag(Tag tag) {
        getTagById(tag.getId());
        tagMapper.updateById(tag);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTag(Long id) {
        Tag tag = getTagById(id);
        tagMapper.deleteById(id);
        log.info("删除标签：{}", tag.getName());
    }
    
    @Override
    public List<com.blog.vo.TagCloudVO> getTagCloud() {
        List<Tag> tags = tagMapper.selectList(null);
        
        // 统计每个标签的文章数
        List<com.blog.vo.TagCloudVO> tagCloudList = tags.stream()
            .map(tag -> {
                Integer articleCount = articleService.countByTagId(tag.getId());
                
                // 根据文章数量确定大小
                String size;
                if (articleCount >= 20) {
                    size = "large";
                } else if (articleCount >= 10) {
                    size = "medium";
                } else {
                    size = "small";
                }
                
                return new com.blog.vo.TagCloudVO(
                    tag.getId(),
                    tag.getName(),
                    tag.getColor(),
                    articleCount,
                    size
                );
            })
            .filter(vo -> vo.getArticleCount() > 0)  // 过滤掉没有文章的标签
            .sorted((a, b) -> b.getArticleCount().compareTo(a.getArticleCount()))  // 按文章数降序
            .collect(java.util.stream.Collectors.toList());
        
        return tagCloudList;
    }
}
