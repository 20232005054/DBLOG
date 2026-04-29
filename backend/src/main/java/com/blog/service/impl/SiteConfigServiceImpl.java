package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.common.exception.BusinessException;
import com.blog.entity.SiteConfig;
import com.blog.mapper.SiteConfigMapper;
import com.blog.service.SiteConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 网站配置服务实现类
 */
@Slf4j
@Service
public class SiteConfigServiceImpl implements SiteConfigService {
    
    @Autowired
    private SiteConfigMapper siteConfigMapper;
    
    @Override
    public Map<String, String> getAllConfigs() {
        List<SiteConfig> configs = siteConfigMapper.selectList(null);
        Map<String, String> configMap = new HashMap<>();
        for (SiteConfig config : configs) {
            configMap.put(config.getConfigKey(), config.getConfigValue());
        }
        return configMap;
    }
    
    @Override
    public List<SiteConfig> listAllConfigs() {
        return siteConfigMapper.selectList(null);
    }
    
    @Override
    public String getConfigValue(String configKey) {
        LambdaQueryWrapper<SiteConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SiteConfig::getConfigKey, configKey);
        SiteConfig config = siteConfigMapper.selectOne(wrapper);
        return config != null ? config.getConfigValue() : null;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateConfig(String configKey, String configValue, String description) {
        LambdaQueryWrapper<SiteConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SiteConfig::getConfigKey, configKey);
        SiteConfig existingConfig = siteConfigMapper.selectOne(wrapper);
        
        if (existingConfig != null) {
            // 更新
            existingConfig.setConfigValue(configValue);
            if (description != null) {
                existingConfig.setDescription(description);
            }
            siteConfigMapper.updateById(existingConfig);
            log.info("更新配置：{} = {}", configKey, configValue);
        } else {
            // 创建
            SiteConfig newConfig = new SiteConfig();
            newConfig.setConfigKey(configKey);
            newConfig.setConfigValue(configValue);
            newConfig.setDescription(description);
            siteConfigMapper.insert(newConfig);
            log.info("创建配置：{} = {}", configKey, configValue);
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateConfigs(List<SiteConfig> configs) {
        for (SiteConfig config : configs) {
            saveOrUpdateConfig(config.getConfigKey(), config.getConfigValue(), config.getDescription());
        }
        log.info("批量更新配置：{} 项", configs.size());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteConfig(Long id) {
        SiteConfig config = siteConfigMapper.selectById(id);
        if (config == null) {
            throw new BusinessException("配置不存在");
        }
        siteConfigMapper.deleteById(id);
        log.info("删除配置：{}", config.getConfigKey());
    }
}
