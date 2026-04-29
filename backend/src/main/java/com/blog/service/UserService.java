package com.blog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
    
    /**
     * 创建用户（密码会自动加密）
     */
    Long createUser(User user);
    
    /**
     * 修改密码（新密码会自动加密）
     */
    void updatePassword(Long userId, String newPassword);
    
    /**
     * 分页查询用户列表
     */
    Page<User> pageUsers(Integer current, Integer size, String username, String nickname, String role);
    
    /**
     * 更新用户信息
     */
    void updateUser(User user);
    
    /**
     * 删除用户
     */
    void deleteUser(Long id);
    
    /**
     * 修改个人密码（需要验证旧密码）
     */
    void changePassword(Long userId, String oldPassword, String newPassword);
}
