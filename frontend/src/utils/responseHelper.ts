/**
 * API响应数据处理工具
 */

export interface ApiResponseWrapper<T = any> {
  code?: number
  message?: string
  data?: T
  timestamp?: string
}

/**
 * 从API响应中提取数据
 * 处理不同的响应格式：
 * 1. 标准格式：{ code: 200, data: {...}, message: "success" }
 * 2. 直接数据：{ content: [...], total: 100 }
 * 3. Axios响应：{ data: { data: {...} } }
 * 
 * @param response API响应对象
 * @param fallback 默认值
 * @returns 提取的数据
 */
export function extractResponseData<T = any>(response: any, fallback: T | null = null): T | null {
  console.log('🔧 提取响应数据:', response)
  
  // 如果响应为空
  if (!response) {
    console.warn('⚠️ 空响应')
    return fallback
  }
  
  // 情况1：Axios响应格式 - response.data.data (标准ApiResponse)
  if (response.data?.data !== undefined) {
    console.log('✅ 标准ApiResponse格式')
    return response.data.data as T
  }
  
  // 情况2：Axios响应格式 - response.data (直接数据)
  if (response.data !== undefined) {
    console.log('✅ 直接数据格式')
    return response.data as T
  }
  
  // 情况3：已经是数据对象
  console.log('✅ 纯数据对象')
  return response as T
}

/**
 * 安全地访问嵌套对象属性
 * @param obj 对象
 * @param path 属性路径，如 'data.content'
 * @param fallback 默认值
 * @returns 属性值或默认值
 */
export function safeGet(obj: any, path: string, fallback: any = null): any {
  try {
    const keys = path.split('.')
    let result = obj
    
    for (const key of keys) {
      if (result?.[key] !== undefined) {
        result = result[key]
      } else {
        return fallback
      }
    }
    
    return result
  } catch (error) {
    console.warn('安全属性访问失败:', error)
    return fallback
  }
}

/**
 * 处理分页数据响应
 * @param response API响应
 * @returns 处理后的分页数据
 */
export function extractPaginatedData(response: any) {
  const data = extractResponseData(response, {}) as any
  
  if (!data) {
    return {
      items: [],
      total: 0,
      page: 0,
      size: 10,
      totalPages: 0
    }
  }
  
  const items = data.content || data.shops || data.list || data.data || []
  const total = data.totalElements || data.total || 0
  const size = data.size || 10
  
  return {
    items,
    total,
    page: data.number || data.page || 0,
    size,
    totalPages: data.totalPages || Math.ceil(total / size)
  }
}

/**
 * 检查API响应是否成功
 * @param response API响应
 * @returns 是否成功
 */
export function isResponseSuccess(response: any): boolean {
  // 检查HTTP状态码
  if (response?.status && (response.status < 200 || response.status >= 300)) {
    return false
  }
  
  // 检查业务状态码
  const data = extractResponseData(response) as any
  if (data?.code && data.code !== 200) {
    return false
  }
  
  return true
}
