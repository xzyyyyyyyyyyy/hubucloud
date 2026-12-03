/**
 * 紧急修复431错误的脚本
 * 立即执行token检查和清理
 */

// 检查并清理大的token
function checkAndCleanToken() {
  try {
    // 检查localStorage中的所有项目
    console.log('🔍 检查localStorage...')
    for (let i = 0; i < localStorage.length; i++) {
      const key = localStorage.key(i)
      if (key) {
        const value = localStorage.getItem(key) || ''
        const sizeKB = (value.length / 1024).toFixed(2)
        console.log(`📦 ${key}: ${sizeKB}KB`)
        
        // 如果是token相关的键且过大
        if (key.toLowerCase().includes('token') && value.length > 4096) {
          console.warn(`⚠️  Token过大: ${key} (${sizeKB}KB)`)
          console.log('Token前100字符:', value.substring(0, 100))
          
          // 删除过大的token
          localStorage.removeItem(key)
          console.log(`🗑️  已删除过大的token: ${key}`)
        }
        
        // 如果任何项目超过10KB也删除
        if (value.length > 10240) {
          console.warn(`⚠️  项目过大: ${key} (${sizeKB}KB)`)
          localStorage.removeItem(key)
          console.log(`🗑️  已删除过大项目: ${key}`)
        }
      }
    }
    
    // 检查sessionStorage
    console.log('🔍 检查sessionStorage...')
    for (let i = 0; i < sessionStorage.length; i++) {
      const key = sessionStorage.key(i)
      if (key) {
        const value = sessionStorage.getItem(key) || ''
        const sizeKB = (value.length / 1024).toFixed(2)
        console.log(`📦 ${key}: ${sizeKB}KB`)
        
        if (value.length > 8192) {
          console.warn(`⚠️  SessionStorage项目过大: ${key} (${sizeKB}KB)`)
          sessionStorage.removeItem(key)
          console.log(`🗑️  已删除: ${key}`)
        }
      }
    }
    
    console.log('✅ 清理完成')
    return true
  } catch (error) {
    console.error('❌ 清理失败:', error)
    return false
  }
}

// 立即执行
checkAndCleanToken()

// 导出给其他模块使用
export { checkAndCleanToken }
