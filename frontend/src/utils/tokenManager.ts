/**
 * Token管理和自动刷新系统
 */

import { refreshToken as refreshTokenApi } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import router from '@/router'

// Token刷新状态管理
let isRefreshing = false
let refreshPromise: Promise<string> | null = null
let authenticationFailed = false // 认证失败标志

// 导出认证失败状态相关函数
export const isAuthenticationFailed = (): boolean => authenticationFailed
export const setAuthenticationFailed = (failed: boolean): void => {
  authenticationFailed = failed
  console.log(failed ? '🚫 设置认证失败状态' : '✅ 重置认证失败状态')
}

// 重置认证状态（用于重新登录）
export const resetAuthenticationState = (): void => {
  setAuthenticationFailed(false)
  isRefreshing = false
  refreshPromise = null
  failedRequestsQueue.length = 0
  console.log('🔄 重置所有认证状态')
}
const failedRequestsQueue: Array<{
  resolve: (token: string) => void
  reject: (error: any) => void
}> = []

/**
 * 检查token是否即将过期（提前5分钟刷新）
 */
export const isTokenExpiringSoon = (token: string): boolean => {
  try {
    // 解析JWT token
    const parts = token.split('.')
    if (parts.length !== 3) {
      console.error('Token格式错误:', token.substring(0, 20))
      return true
    }
    
    const payload = JSON.parse(atob(parts[1]))
    console.log('📊 Token payload:', payload)
    
    const expirationTime = payload.exp * 1000 // 转换为毫秒
    const currentTime = Date.now()
    const timeUntilExpiry = expirationTime - currentTime
    
    console.log('⏰ Token时间信息:', {
      expirationTime: new Date(expirationTime).toLocaleString(),
      currentTime: new Date(currentTime).toLocaleString(),
      timeUntilExpiry: Math.floor(timeUntilExpiry / 1000 / 60) + ' 分钟',
      即将过期: timeUntilExpiry < 5 * 60 * 1000
    })
    
    // 如果token在5分钟内过期，返回true
    return timeUntilExpiry < 5 * 60 * 1000
  } catch (error) {
    console.error('解析token失败:', error)
    return true // 解析失败则认为需要刷新
  }
}

/**
 * 检查token是否已过期
 */
export const isTokenExpired = (token: string): boolean => {
  try {
    const parts = token.split('.')
    if (parts.length !== 3) {
      return true
    }
    
    const payload = JSON.parse(atob(parts[1]))
    const expirationTime = payload.exp * 1000
    const currentTime = Date.now()
    
    return currentTime >= expirationTime
  } catch (error) {
    console.error('解析token失败:', error)
    return true
  }
}

/**
 * 自动刷新token
 */
export const autoRefreshToken = async (): Promise<string> => {
  const userStore = useUserStore()
  
  if (!userStore.token) {
    throw new Error('没有可用的token')
  }
  
  // 如果正在刷新，返回现有的Promise
  if (isRefreshing && refreshPromise) {
    return refreshPromise
  }
  
  isRefreshing = true
  
  refreshPromise = new Promise(async (resolve, reject) => {
    try {
      console.log('🔄 正在刷新token...')
      
      const response = await refreshTokenApi()
      console.log('🔍 刷新token原始响应:', response)
      console.log('🔍 完整响应数据详情:', {
        responseData: response.data,
        responseDataType: typeof response.data,
        responseDataKeys: response.data ? Object.keys(response.data) : null,
        responseDataValues: response.data ? Object.values(response.data) : null,
        responseStatus: response.status,
        responseStatusText: response.statusText
      })
      
      // 后端返回 Result<LoginResponse> 格式，即ApiResponse<LoginResponse>
      let newToken: string
      
      // 首先检查响应的业务状态码
      if (response.data?.code === 200) {
        // 成功响应，从data字段获取LoginResponse
        if (response.data.data?.token) {
          newToken = response.data.data.token
          console.log('✅ 从ApiResponse成功格式解析到token:', newToken.substring(0, 20) + '...')
        } else {
          console.error('❌ 成功响应但缺少token:', response.data.data)
          throw new Error('刷新token成功但响应中缺少token字段')
        }
      } else {
        // 失败响应，抛出错误消息
        const errorMsg = response.data?.message || '未知错误'
        console.error('❌ 后端返回失败响应:', {
          code: response.data?.code,
          message: errorMsg,
          data: response.data?.data
        })
        throw new Error(errorMsg)
      }
      
      if (!newToken || typeof newToken !== 'string') {
        console.error('❌ token格式无效:', {
          newToken,
          type: typeof newToken
        })
        throw new Error(`无效的token格式: ${typeof newToken}`)
      }
      
      console.log('✅ 成功解析新token:', newToken.substring(0, 20) + '...')
      
      // 更新store中的token
      userStore.setToken(newToken)
      
      console.log('✅ Token刷新成功')
      
      // 处理排队的请求
      failedRequestsQueue.forEach(({ resolve: resolveRequest }) => {
        resolveRequest(newToken)
      })
      
      resolve(newToken)
      
    } catch (error) {
      console.error('❌ Token刷新失败:', error)
      
      // 处理排队的请求
      failedRequestsQueue.forEach(({ reject: rejectRequest }) => {
        rejectRequest(error)
      })
      
      // 检查是否是认证相关的错误
      let isAuthError = false
      
      if (error instanceof Error) {
        const errorMsg = error.message.toLowerCase()
        isAuthError = errorMsg.includes('token无效') || 
                     errorMsg.includes('用户不存在') ||
                     errorMsg.includes('token刷新失败') ||
                     errorMsg.includes('过期') ||
                     errorMsg.includes('401') ||
                     errorMsg.includes('403') ||
                     errorMsg.includes('unauthorized') ||
                     errorMsg.includes('forbidden')
      }
      
      if (isAuthError) {
        console.log('🚪 认证失败，立即清理状态并跳转登录页')
        
        // 设置认证失败标志，阻止后续token检查
        setAuthenticationFailed(true)
        
        // 立即清除用户信息和token，防止再次触发检查
        await userStore.logout(false)
        
        // 强制清理刷新状态，避免死循环
        isRefreshing = false
        refreshPromise = null
        failedRequestsQueue.length = 0
        
        ElMessage.warning('登录已过期，正在跳转到登录页...')
        
        // 强制跳转，使用多种方式确保成功
        const forceRedirect = () => {
          if (router.currentRoute.value.path !== '/login') {
            console.log('⚡ 强制跳转到登录页')
            router.push('/login').catch(() => {
              // 如果路由跳转失败，强制刷新到登录页
              console.log('⚡ 路由失败，强制页面跳转')
              window.location.href = window.location.origin + '/login'
            })
          }
        }
        
        // 立即跳转
        forceRedirect()
        
        // 确保跳转（防止被其他代码阻止）
        setTimeout(forceRedirect, 50)
        setTimeout(forceRedirect, 200)
        
      } else {
        console.log('⚠️ 网络或其他错误，保留用户状态')
        ElMessage.error('网络连接异常，请检查网络设置')
      }
      
      reject(error)
      
    } finally {
      isRefreshing = false
      refreshPromise = null
      failedRequestsQueue.length = 0
    }
  })
  
  return refreshPromise
}

/**
 * 添加失败的请求到队列，等待token刷新后重试
 */
export const addRequestToQueue = (resolve: (token: string) => void, reject: (error: any) => void): void => {
  failedRequestsQueue.push({ resolve, reject })
}

/**
 * 智能token检查和刷新
 */
export const checkAndRefreshToken = async (): Promise<string | null> => {
  const userStore = useUserStore()
  
  // 如果认证已经失败，不再尝试任何操作
  if (isAuthenticationFailed()) {
    console.log('🚫 认证已失败，停止token检查')
    return null
  }
  
  if (!userStore.token) {
    console.log('❌ 没有token，无法检查')
    return null
  }
  
  // 如果正在刷新，等待刷新结果而不是开始新的刷新
  if (isRefreshing) {
    console.log('⏳ Token正在刷新中，等待结果...')
    try {
      return await new Promise((resolve, reject) => {
        addRequestToQueue(resolve, reject)
      })
    } catch (error) {
      console.log('⏳ 等待刷新失败，返回null')
      return null
    }
  }
  
  try {
    // 首先检查token是否已经过期
    if (isTokenExpired(userStore.token)) {
      console.log('⚠️ Token已过期，尝试刷新...')
      return await autoRefreshToken()
    }
    
    // 然后检查token是否即将过期
    if (isTokenExpiringSoon(userStore.token)) {
      console.log('⏰ Token即将过期，自动刷新...')
      return await autoRefreshToken()
    }
    
    // token仍然有效
    console.log('✅ Token仍然有效，无需刷新')
    return userStore.token
    
  } catch (error) {
    console.error('Token检查失败:', error)
    return null
  }
}

/**
 * 启动定时token检查任务
 */
export const startTokenRefreshScheduler = (): (() => void) => {
  // 每分钟检查一次token状态
  const intervalId = setInterval(async () => {
    try {
      await checkAndRefreshToken()
    } catch (error) {
      console.error('定时token检查失败:', error)
    }
  }, 60000) // 60秒检查一次
  
  console.log('🕒 Token自动刷新调度器已启动')
  
  // 返回清理函数
  return () => {
    clearInterval(intervalId)
    console.log('🛑 Token自动刷新调度器已停止')
  }
}

/**
 * 页面可见性改变时检查token
 */
export const setupVisibilityChangeListener = (): (() => void) => {
  const handleVisibilityChange = () => {
    if (!document.hidden) {
      // 页面变为可见时检查token
      checkAndRefreshToken().catch(error => {
        console.error('页面激活时token检查失败:', error)
      })
    }
  }
  
  document.addEventListener('visibilitychange', handleVisibilityChange)
  
  // 返回清理函数
  return () => {
    document.removeEventListener('visibilitychange', handleVisibilityChange)
  }
}
