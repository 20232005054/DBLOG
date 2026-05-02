#!/usr/bin/env node

/**
 * 前后端字段同步检查工具
 * 
 * 用途：在编写前端代码后，自动检查前端使用的字段是否与后端 VO 匹配
 * 
 * 使用方法：
 * node scripts/check-frontend-backend-sync.js
 */

const fs = require('fs');
const path = require('path');

// 颜色输出
const colors = {
  reset: '\x1b[0m',
  red: '\x1b[31m',
  green: '\x1b[32m',
  yellow: '\x1b[33m',
  blue: '\x1b[34m',
};

function log(message, color = 'reset') {
  console.log(`${colors[color]}${message}${colors.reset}`);
}

// 从后端 VO 文件中提取字段
function extractVOFields(voFilePath) {
  try {
    const content = fs.readFileSync(voFilePath, 'utf-8');
    const fields = [];
    
    // 匹配 private Type fieldName; 格式
    const fieldRegex = /private\s+(\w+(?:<[^>]+>)?)\s+(\w+);/g;
    let match;
    
    while ((match = fieldRegex.exec(content)) !== null) {
      fields.push({
        type: match[1],
        name: match[2]
      });
    }
    
    return fields;
  } catch (error) {
    return null;
  }
}

// 从前端 Vue 文件中提取使用的字段
function extractVueFields(vueFilePath) {
  try {
    const content = fs.readFileSync(vueFilePath, 'utf-8');
    const fields = new Set();
    
    // 匹配 row.fieldName 或 item.fieldName
    const fieldRegex = /(?:row|item|data)\.(\w+)/g;
    let match;
    
    while ((match = fieldRegex.exec(content)) !== null) {
      fields.add(match[1]);
    }
    
    return Array.from(fields);
  } catch (error) {
    return [];
  }
}

// 检查映射
const checkMappings = [
  {
    vo: 'backend/src/main/java/com/blog/vo/CategoryVO.java',
    vue: 'frontend/src/views/admin/category/index.vue',
    name: '分类管理'
  },
  {
    vo: 'backend/src/main/java/com/blog/vo/TagVO.java',
    vue: 'frontend/src/views/admin/tag/index.vue',
    name: '标签管理'
  },
  {
    vo: 'backend/src/main/java/com/blog/vo/FriendLinkVO.java',
    vue: 'frontend/src/views/admin/friendLink/index.vue',
    name: '友链管理'
  },
  {
    vo: 'backend/src/main/java/com/blog/vo/ArticleVO.java',
    vue: 'frontend/src/views/admin/article/list.vue',
    name: '文章管理'
  }
];

// 忽略的字段（这些是前端自己的字段，不需要后端返回）
const ignoreFields = new Set([
  'value', 'label', 'key', 'index', 'loading', 'visible', 
  'dialogVisible', 'formData', 'formRef', 'queryParams',
  'current', 'size', 'total', 'list', 'records'
]);

function checkSync() {
  log('\n=== 前后端字段同步检查 ===\n', 'blue');
  
  let hasError = false;
  
  for (const mapping of checkMappings) {
    log(`检查 ${mapping.name}...`, 'yellow');
    
    const voFields = extractVOFields(mapping.vo);
    const vueFields = extractVueFields(mapping.vue);
    
    if (!voFields) {
      log(`  ❌ 无法读取 VO 文件: ${mapping.vo}`, 'red');
      hasError = true;
      continue;
    }
    
    if (vueFields.length === 0) {
      log(`  ⚠️  未找到字段使用`, 'yellow');
      continue;
    }
    
    const voFieldNames = new Set(voFields.map(f => f.name));
    const missingFields = [];
    
    for (const field of vueFields) {
      if (!ignoreFields.has(field) && !voFieldNames.has(field)) {
        missingFields.push(field);
      }
    }
    
    if (missingFields.length > 0) {
      log(`  ❌ 前端使用了后端不存在的字段:`, 'red');
      missingFields.forEach(field => {
        log(`     - ${field}`, 'red');
      });
      hasError = true;
    } else {
      log(`  ✅ 字段匹配正确`, 'green');
    }
    
    // 显示 VO 中的所有字段
    log(`  📋 后端 VO 字段:`, 'blue');
    voFields.forEach(field => {
      log(`     - ${field.name}: ${field.type}`, 'blue');
    });
    
    log('');
  }
  
  if (hasError) {
    log('❌ 检查失败！请修复上述问题。\n', 'red');
    process.exit(1);
  } else {
    log('✅ 所有检查通过！\n', 'green');
  }
}

// 运行检查
checkSync();
