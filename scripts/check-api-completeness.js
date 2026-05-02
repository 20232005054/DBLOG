/**
 * 检查 API 文件完整性
 * 扫描所有 Vue 文件中导入的 API 函数，检查是否都在对应的 API 文件中定义
 */

const fs = require('fs')
const path = require('path')

// API 文件和 Vue 文件的根目录
const API_DIR = path.join(__dirname, '../frontend/src/api')
const VIEWS_DIR = path.join(__dirname, '../frontend/src/views')
const COMPONENTS_DIR = path.join(__dirname, '../frontend/src/components')
const LAYOUTS_DIR = path.join(__dirname, '../frontend/src/layouts')

// 存储结果
const apiExports = {} // { 'article': ['getArticleList', 'createArticle', ...] }
const apiImports = {} // { 'article': { 'getArticleList': ['home/index.vue', ...] } }
const missingFunctions = [] // [{ api: 'article', function: 'xxx', usedIn: ['xxx.vue'] }]

/**
 * 扫描 API 文件，提取导出的函数
 */
function scanApiFiles() {
  const files = fs.readdirSync(API_DIR)
  
  files.forEach(file => {
    if (!file.endsWith('.js')) return
    
    const apiName = file.replace('.js', '')
    const content = fs.readFileSync(path.join(API_DIR, file), 'utf-8')
    
    // 匹配 export function xxx 和 export const xxx
    const exportMatches = content.matchAll(/export\s+(?:function|const)\s+(\w+)/g)
    
    apiExports[apiName] = []
    for (const match of exportMatches) {
      apiExports[apiName].push(match[1])
    }
  })
}

/**
 * 扫描 Vue 文件，提取导入的 API 函数
 */
function scanVueFiles(dir, relativePath = '') {
  const files = fs.readdirSync(dir)
  
  files.forEach(file => {
    const fullPath = path.join(dir, file)
    const stat = fs.statSync(fullPath)
    
    if (stat.isDirectory()) {
      scanVueFiles(fullPath, path.join(relativePath, file))
    } else if (file.endsWith('.vue')) {
      const content = fs.readFileSync(fullPath, 'utf-8')
      const vueFile = path.join(relativePath, file)
      
      // 匹配 import { xxx, yyy } from '@/api/zzz'
      const importRegex = /import\s+\{([^}]+)\}\s+from\s+['"]@\/api\/(\w+)['"]/g
      const matches = content.matchAll(importRegex)
      
      for (const match of matches) {
        const apiName = match[2]
        const functions = match[1].split(',').map(f => f.trim())
        
        if (!apiImports[apiName]) {
          apiImports[apiName] = {}
        }
        
        functions.forEach(func => {
          if (!apiImports[apiName][func]) {
            apiImports[apiName][func] = []
          }
          apiImports[apiName][func].push(vueFile)
        })
      }
    }
  })
}

/**
 * 检查缺失的函数
 */
function checkMissingFunctions() {
  Object.keys(apiImports).forEach(apiName => {
    const exportedFunctions = apiExports[apiName] || []
    const importedFunctions = Object.keys(apiImports[apiName])
    
    importedFunctions.forEach(func => {
      if (!exportedFunctions.includes(func)) {
        missingFunctions.push({
          api: apiName,
          function: func,
          usedIn: apiImports[apiName][func]
        })
      }
    })
  })
}

/**
 * 生成报告
 */
function generateReport() {
  console.log('\n========================================')
  console.log('API 完整性检查报告')
  console.log('========================================\n')
  
  // 1. API 文件统计
  console.log('📁 API 文件统计：')
  Object.keys(apiExports).forEach(apiName => {
    console.log(`  - ${apiName}.js: ${apiExports[apiName].length} 个函数`)
  })
  
  // 2. Vue 文件统计
  console.log('\n📄 Vue 文件使用统计：')
  Object.keys(apiImports).forEach(apiName => {
    const funcCount = Object.keys(apiImports[apiName]).length
    console.log(`  - ${apiName}.js: 被 ${funcCount} 个函数引用`)
  })
  
  // 3. 缺失函数
  if (missingFunctions.length === 0) {
    console.log('\n✅ 所有 API 函数都已定义！')
  } else {
    console.log('\n❌ 缺失的 API 函数：')
    missingFunctions.forEach(item => {
      console.log(`\n  API: ${item.api}.js`)
      console.log(`  函数: ${item.function}`)
      console.log(`  使用位置:`)
      item.usedIn.forEach(file => {
        console.log(`    - ${file}`)
      })
    })
  }
  
  // 4. 详细的 API 使用情况
  console.log('\n📊 详细的 API 使用情况：')
  Object.keys(apiImports).forEach(apiName => {
    console.log(`\n  ${apiName}.js:`)
    Object.keys(apiImports[apiName]).forEach(func => {
      const isExported = apiExports[apiName]?.includes(func)
      const status = isExported ? '✅' : '❌'
      console.log(`    ${status} ${func} (使用次数: ${apiImports[apiName][func].length})`)
    })
  })
  
  console.log('\n========================================\n')
  
  // 返回是否有缺失
  return missingFunctions.length === 0
}

// 执行检查
console.log('开始扫描 API 文件...')
scanApiFiles()

console.log('开始扫描 Vue 文件...')
scanVueFiles(VIEWS_DIR, 'views')
scanVueFiles(COMPONENTS_DIR, 'components')
scanVueFiles(LAYOUTS_DIR, 'layouts')

console.log('开始检查缺失的函数...')
checkMissingFunctions()

const isComplete = generateReport()

// 退出码
process.exit(isComplete ? 0 : 1)
