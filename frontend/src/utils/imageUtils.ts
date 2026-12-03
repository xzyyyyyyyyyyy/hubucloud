/**
 * 图片处理工具类
 * 用于压缩图片、处理图片URL和相关功能
 */

export interface ImageCompressOptions {
  maxWidth?: number
  maxHeight?: number
  quality?: number
  maxSize?: number // KB
}

/**
 * 构建完整的图片访问URL - 统一URL处理
 * @param imagePath 图片路径
 * @param baseUrl API基础URL，默认从环境变量获取
 * @returns 完整的图片URL
 */
export function buildImageUrl(imagePath: string | undefined | null, baseUrl?: string): string {
  if (!imagePath) {
    return ''
  }

  // 如果是Base64数据，直接返回
  if (imagePath.startsWith('data:image/')) {
    return imagePath
  }

  // 如果是完整的URL，直接返回
  if (imagePath.startsWith('http://') || imagePath.startsWith('https://')) {
    return imagePath
  }

  const apiBaseUrl = baseUrl || import.meta.env.VITE_UPLOAD_BASE_URL || 'http://localhost:8080'

  // 统一使用 /api/upload/ 前缀的新格式（注意加上/api前缀）
  if (imagePath.startsWith('/upload/')) {
    // 替换成 /api/upload/ 前缀
  return imagePath.replace('/upload/', '/api/upload/')
}

  // 如果已经包含/api前缀，直接使用
  if (imagePath.startsWith('/api/upload/') || imagePath.startsWith('/api/files/')) {
    return `${apiBaseUrl}${imagePath}`
  }

  // 兼容旧的文件路径格式，转换为新格式
  if (imagePath.startsWith('/files/') || imagePath.startsWith('/uploads/')) {
    const newPath = imagePath.replace('/files/', '/api/upload/').replace('/uploads/', '/api/upload/')
    return `${apiBaseUrl}${newPath}`
  }

  // 处理Windows路径格式或其他路径格式
  let cleanPath = imagePath.replace(/\\/g, '/') // 转换反斜杠为正斜杠
  
  // 检查是否包含uploads路径
  if (cleanPath.includes('/uploads/')) {
    const uploadsIndex = cleanPath.indexOf('/uploads/')
    cleanPath = cleanPath.substring(uploadsIndex + '/uploads/'.length)
  }
  
  // 移除开头的斜杠
  cleanPath = cleanPath.replace(/^\/+/, '')
  
  // 其他情况，假设是相对路径，添加 /api/upload/ 前缀
  return `${apiBaseUrl}/api/upload/${cleanPath}`
}

/**
 * 构建默认头像URL
 * @param avatar 头像路径
 * @param defaultAvatar 默认头像路径
 * @returns 头像URL
 */
export function buildAvatarUrl(avatar: string | undefined | null, defaultAvatar = '/images/default-avatar.png'): string {
  if (!avatar) {
    return defaultAvatar
  }
  return buildImageUrl(avatar)
}

/**
 * 构建商品/商铺图片URL
 * @param image 图片路径
 * @param defaultImage 默认图片路径
 * @returns 图片URL
 */
export function buildProductImageUrl(image: string | undefined | null, defaultImage = '/images/default-product.jpg'): string {
  if (!image) {
    return defaultImage
  }
  return buildImageUrl(image)
}

/**
 * 验证图片文件类型和大小
 * @param file 文件对象
 * @returns 验证结果
 */
export function validateImageFile(file: File): { valid: boolean; message?: string } {
  const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp']
  
  if (!allowedTypes.includes(file.type)) {
    return {
      valid: false,
      message: '不支持的文件格式，仅支持 JPG、PNG、GIF、WebP 格式'
    }
  }

  // 10MB 限制
  const maxSize = 10 * 1024 * 1024
  if (file.size > maxSize) {
    return {
      valid: false,
      message: '文件大小不能超过 10MB'
    }
  }

  return { valid: true }
}

/**
 * 压缩图片
 * @param file 原始文件
 * @param options 压缩选项
 * @returns Promise<string> Base64字符串
 */
export function compressImage(
  file: File, 
  options: ImageCompressOptions = {}
): Promise<string> {
  return new Promise((resolve, reject) => {
    const {
      maxWidth = 800,
      maxHeight = 600,
      quality = 0.8,
      maxSize = 500 // 500KB
    } = options

    const canvas = document.createElement('canvas')
    const ctx = canvas.getContext('2d')
    const img = new Image()

    img.onload = () => {
      try {
        // 计算新的尺寸
        let { width, height } = calculateNewDimensions(
          img.width, 
          img.height, 
          maxWidth, 
          maxHeight
        )

        canvas.width = width
        canvas.height = height

        // 绘制压缩后的图片
        ctx?.drawImage(img, 0, 0, width, height)

        // 转换为Base64
        let compressedBase64 = canvas.toDataURL('image/jpeg', quality)
        
        // 检查大小，如果还是太大，继续压缩
        let currentQuality = quality
        while (getBase64Size(compressedBase64) > maxSize && currentQuality > 0.1) {
          currentQuality -= 0.1
          compressedBase64 = canvas.toDataURL('image/jpeg', currentQuality)
        }

        // 如果质量压缩后还是太大，减小尺寸
        if (getBase64Size(compressedBase64) > maxSize) {
          width = Math.floor(width * 0.8)
          height = Math.floor(height * 0.8)
          canvas.width = width
          canvas.height = height
          ctx?.drawImage(img, 0, 0, width, height)
          compressedBase64 = canvas.toDataURL('image/jpeg', 0.7)
        }

        console.log('Image compressed:', {
          originalSize: Math.round(file.size / 1024) + 'KB',
          compressedSize: getBase64Size(compressedBase64) + 'KB',
          dimensions: `${width}x${height}`,
          quality: currentQuality
        })

        resolve(compressedBase64)
      } catch (error) {
        reject(error instanceof Error ? error : new Error(String(error)))
      }
    }

    img.onerror = () => {
      reject(new Error('图片加载失败'))
    }

    // 读取文件
    const reader = new FileReader()
    reader.onload = (e) => {
      img.src = e.target?.result as string
    }
    reader.onerror = () => {
      reject(new Error('文件读取失败'))
    }
    reader.readAsDataURL(file)
  })
}

/**
 * 计算新的图片尺寸（保持宽高比）
 */
function calculateNewDimensions(
  originalWidth: number,
  originalHeight: number,
  maxWidth: number,
  maxHeight: number
): { width: number; height: number } {
  let width = originalWidth
  let height = originalHeight

  // 如果宽度超出限制
  if (width > maxWidth) {
    height = (height * maxWidth) / width
    width = maxWidth
  }

  // 如果高度超出限制
  if (height > maxHeight) {
    width = (width * maxHeight) / height
    height = maxHeight
  }

  return { width: Math.floor(width), height: Math.floor(height) }
}

/**
 * 获取Base64字符串的大小（KB）
 */
function getBase64Size(base64: string): number {
  // Base64编码会增加约33%的大小
  const base64Length = base64.length - (base64.indexOf(',') + 1)
  return Math.round((base64Length * 3) / 4 / 1024)
}

/**
 * 批量压缩图片
 */
export async function compressImages(
  files: File[],
  options: ImageCompressOptions = {}
): Promise<string[]> {
  const promises = files.map(file => compressImage(file, options))
  return Promise.all(promises)
}

/**
 * 验证文件是否为图片
 */
export function isValidImageFile(file: File): boolean {
  const validTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp']
  return validTypes.includes(file.type)
}

/**
 * 格式化文件大小
 */
export function formatFileSize(bytes: number): string {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}
