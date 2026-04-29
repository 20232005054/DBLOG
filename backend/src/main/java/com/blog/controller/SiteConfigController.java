package com.blog.controller;

import com.blog.common.Result;
import com.blog.dto.SiteConfigDTO;
import com.blog.entity.SiteConfig;
import com.blog.service.SiteConfigService;
import com.blog.vo.SiteConfigVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 网站配置控制器
 */
@Tag(name = "网站配置管理")
@RestController
@RequestMapping("/api/site-config")
public class SiteConfigController {
    
    @Autowired
    private SiteConfigService siteConfigService;
    
    @Operation(summary = "获取所有网站配置（Map格式）")
    @GetMapping
    public Result<Map<String, String>> getAllConfigs() {
        Map<String, String> configs = siteConfigService.getAllConfigs();
        return Result.success(configs);
    }
    
    @Operation(summary = "获取所有网站配置（List格式）")
    @GetMapping("/list")
    public Result<List<SiteConfigVO>> listAllConfigs() {
        List<SiteConfig> configs = siteConfigService.listAllConfigs();
        
        // 转换为 VO
        List<SiteConfigVO> voList = configs.stream().map(config -> {
            SiteConfigVO vo = new SiteConfigVO();
            vo.setId(config.getId());
            vo.setConfigKey(config.getConfigKey());
            vo.setConfigValue(config.getConfigValue());
            vo.setDescription(config.getDescription());
            vo.setUpdatedAt(config.getUpdatedAt());
            return vo;
        }).collect(Collectors.toList());
        
        return Result.success(voList);
    }
    
    @Operation(summary = "根据key获取配置值")
    @GetMapping("/{key}")
    public Result<String> getConfigValue(@Parameter(description = "配置键") @PathVariable String key) {
        String value = siteConfigService.getConfigValue(key);
        return Result.success(value);
    }
    
    @Operation(summary = "创建或更新单个配置")
    @PostMapping("/admin")
    public Result<Void> saveOrUpdateConfig(@Valid @RequestBody SiteConfigDTO dto) {
        siteConfigService.saveOrUpdateConfig(dto.getConfigKey(), dto.getConfigValue(), dto.getDescription());
        return Result.success(null);
    }
    
    @Operation(summary = "批量更新配置")
    @PutMapping("/admin/batch")
    public Result<Void> batchUpdateConfigs(@RequestBody List<SiteConfigDTO> dtoList) {
        List<SiteConfig> configs = dtoList.stream().map(dto -> {
            SiteConfig config = new SiteConfig();
            config.setConfigKey(dto.getConfigKey());
            config.setConfigValue(dto.getConfigValue());
            config.setDescription(dto.getDescription());
            return config;
        }).collect(Collectors.toList());
        
        siteConfigService.batchUpdateConfigs(configs);
        return Result.success(null);
    }
    
    @Operation(summary = "删除配置")
    @DeleteMapping("/admin/{id}")
    public Result<Void> deleteConfig(@Parameter(description = "配置ID") @PathVariable Long id) {
        siteConfigService.deleteConfig(id);
        return Result.success(null);
    }
}
