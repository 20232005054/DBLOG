package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.common.exception.BusinessException;
import com.blog.entity.User;
import com.blog.mapper.UserMapper;
import com.blog.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public User getUserByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return userMapper.selectOne(wrapper);
    }
    
    @Override
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }
    
    @Override
    public User login(String username, String password) {
        User user = getUserByUsername(username);
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        
        log.debug("登录验证 - 用户名: {}", username);
        log.debug("登录验证 - 输入密码: {}", password);
        log.debug("登录验证 - 数据库密码: {}", user.getPassword());
        log.debug("登录验证 - PasswordEncoder类型: {}", passwordEncoder.getClass().getName());
        
        // 使用 BCrypt 验证密码
        boolean matches = passwordEncoder.matches(password, user.getPassword());
        log.debug("登录验证 - 密码匹配结果: {}", matches);
        
        if (!matches) {
            throw new BusinessException("用户名或密码错误");
        }
        
        log.info("用户登录成功：{}", username);
        return user;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createUser(User user) {
        // 检查用户名是否已存在
        if (getUserByUsername(user.getUsername()) != null) {
            throw new BusinessException("用户名已存在");
        }
        
        // 加密密码
        String encryptedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encryptedPassword);
        
        userMapper.insert(user);
        log.info("创建用户成功：{}", user.getUsername());
        return user.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePassword(Long userId, String newPassword) {
        User user = getUserById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 加密新密码
        String encryptedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(encryptedPassword);
        
        userMapper.updateById(user);
        log.info("用户 {} 修改密码成功", user.getUsername());
    }
    
    @Override
    public Page<User> pageUsers(Integer current, Integer size, String username, String nickname, String role) {
        Page<User> page = new Page<>(current, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        // 用户名模糊搜索
        if (username != null && !username.trim().isEmpty()) {
            wrapper.like(User::getUsername, username.trim());
        }
        
        // 昵称模糊搜索
        if (nickname != null && !nickname.trim().isEmpty()) {
            wrapper.like(User::getNickname, nickname.trim());
        }
        
        // 角色筛选
        if (role != null && !role.trim().isEmpty()) {
            wrapper.eq(User::getRole, role.trim());
        }
        
        wrapper.orderByDesc(User::getCreatedAt);
        return userMapper.selectPage(page, wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(User user) {
        User existingUser = getUserById(user.getId());
        if (existingUser == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 不允许修改用户名和密码（密码用专门的接口修改）
        user.setUsername(null);
        user.setPassword(null);
        
        userMapper.updateById(user);
        log.info("更新用户信息：{}", user.getId());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        User user = getUserById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        userMapper.deleteById(id);
        log.info("删除用户：{}", user.getUsername());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getUserById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }
        
        // 加密新密码
        String encryptedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(encryptedPassword);
        
        userMapper.updateById(user);
        log.info("用户 {} 修改密码成功", user.getUsername());
    }
}
