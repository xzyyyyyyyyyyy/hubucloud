/**
 * 缓存清理工具
 * 用于解决HTTP 431 Request Header Fields Too Large错误
 */

/**
 * 清理过大的本地存储数据
 */
export function cleanupLargeStorageItems() {
  console.log('开始清理本地存储...')
  
  let cleaned = false
  
  try {
    // 清理localStorage中的大数据项
    const localKeys = Object.keys(localStorage)
    for (const key of localKeys) {
      const value = localStorage.getItem(key)
      if (value && value.length > 8192) { // 8KB
        console.warn(`清理localStorage过大项: ${key} (${value.length} 字符)`)
        localStorage.removeItem(key)
        cleaned = true
      }
    }
    
    // 清理sessionStorage中的大数据项
    const sessionKeys = Object.keys(sessionStorage)
    for (const key of sessionKeys) {
      const value = sessionStorage.getItem(key)
      if (value && value.length > 8192) { // 8KB
        console.warn(`清理sessionStorage过大项: ${key} (${value.length} 字符)`)
        sessionStorage.removeItem(key)
        cleaned = true
      }
    }
    
    if (cleaned) {
      console.log('缓存清理完成')
      return true
    } else {
      console.log('未发现需要清理的大数据项')
      return false
    }
  } catch (error) {
    console.error('清理缓存时出错:', error)
    return false
  }
}

/**
 * 检查token长度是否合理
 */
export function validateTokenLength(token: string): boolean {
  const maxLength = 4096 // 4KB
  if (token.length > maxLength) {
    console.error(`Token过长: ${token.length} 字符 (最大允许: ${maxLength})`)
    return false
  }
  return true
}

/**
 * 获取存储使用情况统计
 */
export function getStorageStats() {
  const stats = {
    localStorage: {
      totalSize: 0,
      itemCount: 0,
      largestItem: { key: '', size: 0 }
    },
    sessionStorage: {
      totalSize: 0,
      itemCount: 0,
      largestItem: { key: '', size: 0 }
    }
  }
  
  // 统计localStorage
  for (const key of Object.keys(localStorage)) {
    const value = localStorage.getItem(key) || ''
    const size = value.length
    stats.localStorage.totalSize += size
    stats.localStorage.itemCount++
    
    if (size > stats.localStorage.largestItem.size) {
      stats.localStorage.largestItem = { key, size }
    }
  }
  
  // 统计sessionStorage
  for (const key of Object.keys(sessionStorage)) {
    const value = sessionStorage.getItem(key) || ''
    const size = value.length
    stats.sessionStorage.totalSize += size
    stats.sessionStorage.itemCount++
    
    if (size > stats.sessionStorage.largestItem.size) {
      stats.sessionStorage.largestItem = { key, size }
    }
  }
  
  return stats
}

/**
 * 格式化字节大小
 */
export function formatBytes(bytes: number): string {
  if (bytes === 0) return '0 Bytes'
  
  const k = 1024
  const sizes = ['Bytes', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

/**
 * 打印存储使用情况
 */
export function printStorageStats() {
  const stats = getStorageStats()
  
  console.group('📊 存储使用情况')
  console.log('localStorage:')
  console.log(`  - 项目数: ${stats.localStorage.itemCount}`)
  console.log(`  - 总大小: ${formatBytes(stats.localStorage.totalSize)}`)
  if (stats.localStorage.largestItem.key) {
    console.log(`  - 最大项: ${stats.localStorage.largestItem.key} (${formatBytes(stats.localStorage.largestItem.size)})`)
  }
  
  console.log('sessionStorage:')
  console.log(`  - 项目数: ${stats.sessionStorage.itemCount}`)
  console.log(`  - 总大小: ${formatBytes(stats.sessionStorage.totalSize)}`)
  if (stats.sessionStorage.largestItem.key) {
    console.log(`  - 最大项: ${stats.sessionStorage.largestItem.key} (${formatBytes(stats.sessionStorage.largestItem.size)})`)
  }
  console.groupEnd()
}
