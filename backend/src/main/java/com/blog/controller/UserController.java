package com.blog.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.common.PageResult;
import com.blog.common.Result;
import com.blog.dto.UpdatePasswordDTO;
import com.blog.dto.UpdateUserDTO;
import com.blog.dto.UserDTO;
import com.blog.entity.User;
import com.blog.service.UserService;
import com.blog.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户管理控制器
 */
@Tag(name = "用户管理")
@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    // ==================== 管理员接口 ====================
    
    @Operation(summary = "分页查询用户列表（管理员）")
    @GetMapping("/admin")
    public Result<PageResult<UserVO>> listUsers(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer size,
            @Parameter(description = "用户名（模糊搜索）") @RequestParam(required = false) String username,
            @Parameter(description = "昵称（模糊搜索）") @RequestParam(required = false) String nickname,
            @Parameter(description = "角色") @RequestParam(required = false) String role) {
        Page<User> page = userService.pageUsers(current, size, username, nickname, role);
        
        // 转换为 VO（不返回密码）
        List<UserVO> voList = page.getRecords().stream().map(user -> {
            UserVO vo = new UserVO();
            BeanUtils.copyProperties(user, vo);
            return vo;
        }).collect(Collectors.toList());
        
        PageResult<UserVO> result = new PageResult<>(page.getTotal(), voList);
        return Result.success(result);
    }
    
    @Operation(summary = "查询用户详情（管理员）")
    @GetMapping("/admin/{id}")
    public Result<UserVO> getUserById(@Parameter(description = "用户ID") @PathVariable Long id) {
        User user = userService.getUserById(id);
        
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return Result.success(vo);
    }
    
    @Operation(summary = "创建用户（管理员）")
    @PostMapping("/admin")
    public Result<Long> createUser(@Valid @RequestBody UserDTO dto) {
        User user = new User();
        BeanUtils.copyProperties(dto, user);
        
        Long id = userService.createUser(user);
        return Result.success(id);
    }
    
    @Operation(summary = "更新用户信息（管理员）")
    @PutMapping("/admin/{id}")
    public Result<Void> updateUser(
            @Parameter(description = "用户ID") @PathVariable Long id,
            @Valid @RequestBody UpdateUserDTO dto) {
        User user = new User();
        BeanUtils.copyProperties(dto, user);
        user.setId(id);
        
        userService.updateUser(user);
        return Result.success(null);
    }
    
    @Operation(summary = "删除用户（管理员）")
    @DeleteMapping("/admin/{id}")
    public Result<Void> deleteUser(@Parameter(description = "用户ID") @PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success(null);
    }
    
    @Operation(summary = "重置用户密码（管理员）")
    @PutMapping("/admin/{id}/password")
    public Result<Void> resetPassword(
            @Parameter(description = "用户ID") @PathVariable Long id,
            @Parameter(description = "新密码") @RequestParam String newPassword) {
        userService.updatePassword(id, newPassword);
        return Result.success(null);
    }
    
    // ==================== 用户自己的接口 ====================
    
    @Operation(summary = "获取当前用户信息")
    @GetMapping("/me")
    public Result<UserVO> getCurrentUser(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getUserById(userId);
        
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return Result.success(vo);
    }
    
    @Operation(summary = "修改个人信息")
    @PutMapping("/me")
    public Result<Void> updateCurrentUser(
            @Valid @RequestBody UpdateUserDTO dto,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        
        User user = new User();
        BeanUtils.copyProperties(dto, user);
        user.setId(userId);
        user.setRole(null);  // 不允许修改自己的角色
        
        userService.updateUser(user);
        return Result.success(null);
    }
    
    @Operation(summary = "修改个人密码")
    @PutMapping("/me/password")
    public Result<Void> changePassword(
            @Valid @RequestBody UpdatePasswordDTO dto,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        
        userService.changePassword(userId, dto.getOldPassword(), dto.getNewPassword());
        return Result.success(null);
    }
}
