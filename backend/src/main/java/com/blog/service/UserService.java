package com.blog.service;

import com.blog.entity.User;

/**
 * 用户服务接口
 */
public interface UserService {
    
    /**
     * 根据用户名查询用户
     */
    User getUserByUsername(String username);
    
    /**
     * 根据 ID 查询用户
     */
    User getUserById(Long id);
    
    /**
     * 用户登录验证
     */
    User login(String username, String password);
}
