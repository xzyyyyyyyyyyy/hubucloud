/**
 * 图片URL处理工具函数
 */

/**
 * 处理图片URL，确保能够正确访问
 * @param url 图片URL
 * @returns 处理后的URL
 */
export const processImageUrl = (url: string): string => {
  if (!url) return ''
  
  // 如果已经是完整的URL（http/https开头），直接返回
  if (url.startsWith('http://') || url.startsWith('https://')) {
    return url
  }
  
  // 如果是以/api/开头的相对路径，直接使用
  if (url.startsWith('/api/')) {
    return url
  }
  
  // 其他情况，直接返回原URL
  return url
}

/**
 * 处理图片数组，解析JSON并处理每个URL
 * @param images 图片数据（可能是JSON字符串或数组）
 * @returns 处理后的图片URL数组
 */
export const processImageArray = (images: string | string[]): string[] => {
  if (!images) return []
  
  try {
    let imageArray: string[]
    
    if (typeof images === 'string') {
      // 尝试解析JSON字符串
      try {
        imageArray = JSON.parse(images)
      } catch {
        // 如果不是JSON，当作单个URL处理
        imageArray = [images]
      }
    } else if (Array.isArray(images)) {
      imageArray = images
    } else {
      return []
    }

    if (!Array.isArray(imageArray)) return []
    
    return imageArray
      .filter(url => url && typeof url === 'string')
      .map(url => processImageUrl(url))
  } catch (e) {
    console.warn('解析图片数组失败:', e, images)
    return []
  }
}

/**
 * 获取封面图片URL
 * @param images 图片数据
 * @returns 封面图片URL
 */
export const getCoverImageUrl = (images: string | string[]): string => {
  const imageArray = processImageArray(images)
  return imageArray.length > 0 ? processImageUrl(imageArray[0]) : ''
}
