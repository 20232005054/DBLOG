package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.common.exception.BusinessException;
import com.blog.entity.FriendLink;
import com.blog.mapper.FriendLinkMapper;
import com.blog.service.FriendLinkService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 友情链接服务实现类
 */
@Slf4j
@Service
public class FriendLinkServiceImpl implements FriendLinkService {
    
    @Autowired
    private FriendLinkMapper friendLinkMapper;
    
    @Override
    public List<FriendLink> listFriendLinks() {
        // 前台只查询启用的友情链接，按排序升序
        return friendLinkMapper.selectList(
            new LambdaQueryWrapper<FriendLink>()
                .eq(FriendLink::getStatus, 1)
                .orderByAsc(FriendLink::getSortOrder)
        );
    }
    
    @Override
    public List<FriendLink> listAllFriendLinks(Integer status, String name) {
        // 后台查询友情链接，支持条件筛选
        LambdaQueryWrapper<FriendLink> wrapper = new LambdaQueryWrapper<>();
        
        // 状态筛选（可选）
        if (status != null) {
            wrapper.eq(FriendLink::getStatus, status);
        }
        
        // 名称模糊搜索（可选）
        if (name != null && !name.trim().isEmpty()) {
            wrapper.like(FriendLink::getName, name.trim());
        }
        
        // 按排序升序
        wrapper.orderByAsc(FriendLink::getSortOrder);
        
        return friendLinkMapper.selectList(wrapper);
    }
    
    @Override
    public FriendLink getFriendLinkById(Long id) {
        FriendLink friendLink = friendLinkMapper.selectById(id);
        if (friendLink == null) {
            throw new BusinessException("友情链接不存在");
        }
        return friendLink;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFriendLink(FriendLink friendLink) {
        friendLinkMapper.insert(friendLink);
        log.info("创建友情链接：{}", friendLink.getName());
        return friendLink.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFriendLink(FriendLink friendLink) {
        getFriendLinkById(friendLink.getId());
        friendLinkMapper.updateById(friendLink);
        log.info("更新友情链接：{}", friendLink.getName());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFriendLink(Long id) {
        FriendLink friendLink = getFriendLinkById(id);
        friendLinkMapper.deleteById(id);
        log.info("删除友情链接：{}", friendLink.getName());
    }
}
