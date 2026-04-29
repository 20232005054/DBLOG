package com.blog.service;

import com.blog.entity.FriendLink;

import java.util.List;

/**
 * 友情链接服务接口
 */
public interface FriendLinkService {
    
    /**
     * 查询所有友情链接（前台 - 只查启用的）
     */
    List<FriendLink> listFriendLinks();
    
    /**
     * 查询所有友情链接（后台 - 支持条件查询）
     * @param status 状态（可选）：0-禁用，1-启用，null-查询所有
     * @param name 名称（可选）：模糊搜索
     */
    List<FriendLink> listAllFriendLinks(Integer status, String name);
    
    /**
     * 根据 ID 查询友情链接
     */
    FriendLink getFriendLinkById(Long id);
    
    /**
     * 创建友情链接
     */
    Long createFriendLink(FriendLink friendLink);
    
    /**
     * 更新友情链接
     */
    void updateFriendLink(FriendLink friendLink);
    
    /**
     * 删除友情链接
     */
    void deleteFriendLink(Long id);
}
