package com.blog.controller;

import com.blog.common.Result;
import com.blog.dto.FriendLinkDTO;
import com.blog.entity.FriendLink;
import com.blog.service.FriendLinkService;
import com.blog.vo.FriendLinkVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 友情链接控制器
 */
@Slf4j
@Tag(name = "友情链接管理")
@RestController
@RequestMapping("/api/friend-links")
public class FriendLinkController {
    
    @Autowired
    private FriendLinkService friendLinkService;
    
    @Operation(summary = "友情链接列表（前台）")
    @GetMapping
    public Result<List<FriendLinkVO>> listFriendLinks() {
        List<FriendLink> friendLinks = friendLinkService.listFriendLinks();
        
        // 转换为 VO
        List<FriendLinkVO> voList = friendLinks.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
        
        return Result.success(voList);
    }
    
    @Operation(summary = "友情链接列表（后台）", description = "支持按状态和名称筛选")
    @GetMapping("/admin")
    public Result<List<FriendLinkVO>> listAllFriendLinks(
            @Parameter(description = "状态（0-禁用，1-启用，不传则查询所有）") @RequestParam(required = false) Integer status,
            @Parameter(description = "名称（模糊搜索）") @RequestParam(required = false) String name) {
        List<FriendLink> friendLinks = friendLinkService.listAllFriendLinks(status, name);
        
        // 转换为 VO
        List<FriendLinkVO> voList = friendLinks.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
        
        return Result.success(voList);
    }
    
    @Operation(summary = "创建友情链接")
    @PostMapping("/admin")
    public Result<Long> createFriendLink(@Valid @RequestBody FriendLinkDTO dto) {
        FriendLink friendLink = new FriendLink();
        BeanUtils.copyProperties(dto, friendLink);
        
        Long id = friendLinkService.createFriendLink(friendLink);
        return Result.success(id);
    }
    
    @Operation(summary = "更新友情链接")
    @PutMapping("/admin/{id}")
    public Result<Void> updateFriendLink(
            @Parameter(description = "友情链接ID") @PathVariable Long id,
            @Valid @RequestBody FriendLinkDTO dto) {
        FriendLink friendLink = new FriendLink();
        BeanUtils.copyProperties(dto, friendLink);
        friendLink.setId(id);
        
        friendLinkService.updateFriendLink(friendLink);
        return Result.success(null);
    }
    
    @Operation(summary = "删除友情链接")
    @DeleteMapping("/admin/{id}")
    public Result<Void> deleteFriendLink(
            @Parameter(description = "友情链接ID") @PathVariable Long id) {
        friendLinkService.deleteFriendLink(id);
        return Result.success(null);
    }
    
    /**
     * 转换为 VO
     */
    private FriendLinkVO convertToVO(FriendLink friendLink) {
        FriendLinkVO vo = new FriendLinkVO();
        BeanUtils.copyProperties(friendLink, vo);
        return vo;
    }
}
