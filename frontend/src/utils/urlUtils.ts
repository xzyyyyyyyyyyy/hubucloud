/**
 * URL处理工具函数
 */

/**
 * 转换后端返回的图片路径为完整的可访问URL
 * @param imagePath 后端返回的图片路径
 * @returns 完整的图片URL
 */
export function convertImageUrl(imagePath: string): string {
  if (!imagePath) return ''
  
  // 如果是Base64数据，直接返回
  if (imagePath.startsWith('data:image/')) {
    return imagePath
  }
  
  // 如果是完整的URL，直接返回
 if (imagePath.startsWith('http://') || imagePath.startsWith('https://')) return imagePath

  
 if (imagePath.startsWith('/api/upload/')) return imagePath
  
  // 如果是后端返回的文件路径 (/files/...)，添加API基础路径
 if (imagePath.startsWith('/upload/')) return imagePath.replace('/upload/', '/api/upload/')
  if (imagePath.startsWith('/uploads/')) return imagePath.replace('/uploads/', '/api/upload/')
  if (imagePath.startsWith('/files/')) return imagePath.replace('/files/', '/api/upload/')
  // 其他情况（如 "2025/09/03/xxx.png"）
  return `/api/upload/${imagePath.replace(/^\/+/, '')}`
}

/**
 * 批量转换图片URL
 * @param imagePaths 图片路径数组
 * @returns 转换后的URL数组
 */
export function convertImageUrls(imagePaths: string[]): string[] {
  return imagePaths.map(path => convertImageUrl(path))
}

/**
 * 检查URL是否为有效的图片URL
 * @param url 要检查的URL
 * @returns 是否为有效的图片URL
 */
export function isValidImageUrl(url: string): boolean {
  if (!url) return false
  
  // Base64图片
  if (url.startsWith('data:image/')) return true
  
  // HTTP/HTTPS URL
  if (url.startsWith('http')) {
    try {
      const urlObj = new URL(url)
      const pathname = urlObj.pathname.toLowerCase()
      return /\.(jpg|jpeg|png|gif|webp|svg)(\?.*)?$/.test(pathname)
    } catch {
      return false
    }
  }
  
  // 相对路径
  const path = url.toLowerCase()
  return /\.(jpg|jpeg|png|gif|webp|svg)(\?.*)?$/.test(path)
}

/**
 * 获取图片的占位符URL
 * @param width 宽度
 * @param height 高度
 * @param text 显示文本
 * @returns 占位符URL
 */
export function getImagePlaceholder(width = 300, height = 200, text = '暂无图片'): string {
  // 使用在线占位符服务或生成简单的SVG
  const svgContent = `<svg width="${width}" height="${height}" xmlns="http://www.w3.org/2000/svg">
      <rect width="100%" height="100%" fill="#f5f5f5"/>
      <text x="50%" y="50%" text-anchor="middle" dy=".35em" fill="#999" font-family="Arial, sans-serif" font-size="14">${text}</text>
    </svg>`
  
  return `data:image/svg+xml;base64,${btoa(svgContent)}`
}
