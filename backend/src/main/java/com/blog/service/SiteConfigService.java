package com.blog.service;

import com.blog.entity.SiteConfig;

import java.util.List;
import java.util.Map;

/**
 * 网站配置服务接口
 */
public interface SiteConfigService {
    
    /**
     * 获取所有配置（返回 Map 格式）
     */
    Map<String, String> getAllConfigs();
    
    /**
     * 获取所有配置（返回 List 格式）
     */
    List<SiteConfig> listAllConfigs();
    
    /**
     * 根据 key 获取配置值
     */
    String getConfigValue(String configKey);
    
    /**
     * 更新或创建配置
     */
    void saveOrUpdateConfig(String configKey, String configValue, String description);
    
    /**
     * 批量更新配置
     */
    void batchUpdateConfigs(List<SiteConfig> configs);
    
    /**
     * 删除配置
     */
    void deleteConfig(Long id);
}
