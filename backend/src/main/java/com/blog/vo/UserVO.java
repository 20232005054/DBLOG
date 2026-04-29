package com.blog.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户 VO
 */
@Data
public class UserVO {
    
    private Long id;
    
    private String username;
    
    private String nickname;
    
    private String email;
    
    private String role;
    
    private LocalDateTime createdAt;
}
