import axios, { 
  AxiosInstance, 
  AxiosRequestConfig, 
  AxiosResponse, 
  InternalAxiosRequestConfig 
} from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { useAuthStore } from '@/stores/auth'
import { validateTokenLength, cleanupLargeStorageItems, printStorageStats } from './storageCleanup'
import router from '@/router'
import { 
  checkAndRefreshToken, 
  addRequestToQueue, 
  isTokenExpired,
  isAuthenticationFailed
} from '@/utils/tokenManager'

// 避免重复提示的标志
let isAuthExpiredDialogShowing = false

// 处理认证过期的统一函数
const handleAuthenticationExpired = async () => {
  // 避免重复弹框
  if (isAuthExpiredDialogShowing) {
    return
  }
  
  isAuthExpiredDialogShowing = true
  
  try {
    const userStore = useUserStore()
    const authStore = useAuthStore()
    
    // 先清除用户信息（不显示退出消息）
    await userStore.logout(false)
    
    // 显示友好的过期提示对话框
    authStore.showAuthExpired('您的登录已过期，请重新登录以继续使用')
    
  } catch (error) {
    console.error('处理认证过期失败:', error)
    // 发生错误时直接跳转
    if (router.currentRoute.value.path !== '/login') {
      router.push('/login')
    }
  } finally {
    // 重置标志，允许下次提示
    setTimeout(() => {
      isAuthExpiredDialogShowing = false
    }, 1000)
  }
}

// 响应数据类型
export interface ApiResponse<T = Record<string, unknown>> {
  code: number
  message: string
  data: T
}

// 创建axios实例
const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API || '/api', // 支持环境变量配置
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json;charset=utf-8'
  }
})

// 请求拦截器
service.interceptors.request.use(
  async (config: InternalAxiosRequestConfig) => {
    const userStore = useUserStore()
    
    // 如果是刷新token的请求，直接添加当前token，不做任何检查
    if (config.url?.includes('/auth/refresh')) {
      if (userStore.token) {
        config.headers.Authorization = `Bearer ${userStore.token}`
      }
      console.log('🔄 刷新token请求，直接使用现有token')
      return config
    }
    
    // 如果认证已失败，不添加token头
    if (isAuthenticationFailed()) {
      delete config.headers.Authorization
      console.log('🚫 认证已失败，不添加token头')
      return config
    }
    
    // 如果没有token，直接放行
    if (!userStore.token) {
      return config
    }
    
    try {
      // 智能检查和刷新token（但不要造成死循环）
      const validToken = await checkAndRefreshToken()
      
      if (validToken) {
        config.headers.Authorization = `Bearer ${validToken}`
      } else {
        // token无效，清除authorization，但不阻止请求
        delete config.headers.Authorization
        console.log('⚠️ Token无效，清除Authorization头')
      }
    } catch (error) {
      console.error('Token检查失败，使用原token:', error)
      // 如果token检查失败，尝试使用原token（避免完全阻止请求）
      if (userStore.token && !isTokenExpired(userStore.token)) {
        config.headers.Authorization = `Bearer ${userStore.token}`
      } else {
        delete config.headers.Authorization
      }
    }
    
    // 添加缓存控制头，确保获取最新数据
    config.headers['Cache-Control'] = 'no-cache, no-store, must-revalidate'
    config.headers['Pragma'] = 'no-cache'
    config.headers['Expires'] = '0'
    
    // 为GET请求添加时间戳参数，防止浏览器缓存
    if (config.method?.toLowerCase() === 'get') {
      const separator = config.url?.includes('?') ? '&' : '?'
      config.url += `${separator}_t=${Date.now()}`
    }
    
    // 添加一些减少请求头大小的配置
    config.headers['Cache-Control'] = 'no-cache'
    
    return config
  },
  (error) => {
    console.error('请求错误:', error)
    return Promise.reject(error instanceof Error ? error : new Error('请求错误'))
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse) => {
    console.log('响应拦截器收到:', response)
    
    // 对于刷新token的请求，特殊处理
    if (response.config?.url?.includes('/auth/refresh')) {
      console.log('🔄 刷新token响应处理:', {
        status: response.status,
        data: response.data,
        dataType: typeof response.data
      })
      
      // 只要HTTP状态码是200，就认为请求成功，让tokenManager处理具体的业务逻辑
      if (response.status === 200) {
        return response
      }
    }
    
    // 检查是否是标准的ApiResponse格式
    if (response.data && typeof response.data === 'object' && 'code' in response.data) {
      const { code, message } = response.data
      
      if (code === 200) {
        // 正确返回完整的response，让前端能访问response.data
        return response
      } else {
        // 根据请求配置决定是否展示错误
        const cfg = response.config as unknown as RequestConfig
        if (cfg?.showError !== false) {
          ElMessage.error(message || '请求失败')
        }
        return Promise.reject(new Error(message || '请求失败'))
      }
    } else {
      // 直接返回数据的情况
      return response
    }
  },
  (error) => {
    let errorMessage = '网络错误'
    // 读取请求级别的错误提示开关（默认显示）
    const cfg = (error && error.config) as RequestConfig | undefined
    const shouldShow = cfg?.showError !== false
    
    if (error.response) {
      const { status, data } = error.response
      
      switch (status) {
        case 401: {
          errorMessage = '登录已过期，请重新登录'
          handleAuthenticationExpired()
          break
        }
        case 403: {
          // JWT过期也可能返回403，检查错误消息判断是否为认证过期
          if (data?.message?.includes('expired') || 
              data?.message?.includes('过期') || 
              data?.message?.includes('token') ||
              data?.message?.includes('认证') ||
              error.config?.url?.includes('/api/')) {
            errorMessage = '登录已过期，正在跳转到登录页面...'
            handleAuthenticationExpired()
          } else {
            errorMessage = '没有权限访问'
          }
          break
        }
        case 404:
          errorMessage = '请求的资源不存在'
          break
        case 431: {
          errorMessage = '请求头过大，正在清理缓存...'
          console.warn('HTTP 431 - Request Header Fields Too Large')
          printStorageStats()
          
          // 清理可能过大的token和缓存
          const userStore = useUserStore()
          const currentToken = userStore.token
          
          if (currentToken && !validateTokenLength(currentToken)) {
            console.warn('Token过长，执行强制登出')
            userStore.forceLogout()
            // 延迟跳转到登录页
            setTimeout(() => {
              window.location.href = '/login'
            }, 1500)
          } else {
            // 清理可能过大的缓存数据
            const cleaned = cleanupLargeStorageItems()
            
            if (cleaned) {
              ElMessage.warning('已清理缓存，请刷新页面重试')
              setTimeout(() => {
                window.location.reload()
              }, 2000)
            } else {
              // 如果清理后仍然有问题，强制重新登录
              console.warn('清理缓存后仍有431错误，强制重新登录')
              userStore.forceLogout()
              setTimeout(() => {
                window.location.href = '/login'
              }, 1500)
            }
          }
          break
        }
        case 500:
          errorMessage = '服务器内部错误'
          break
        default:
          errorMessage = data?.message || `请求失败(${status})`
      }
    } else if (error.code === 'ECONNREFUSED' || error.message?.includes('ECONNREFUSED')) {
      // 处理连接被拒绝的情况（服务器未启动）
      errorMessage = '无法连接到服务器，请检查服务器状态'
      
      // 如果是认证状态检查失败，自动退出登录
      if (error.config?.url?.includes('/user/auth/status') || error.config?.url?.includes('/auth/')) {
        console.warn('认证状态检查失败，自动退出登录')
        const userStore = useUserStore()
        userStore.forceLogout()
        // 跳转到登录页面
        if (window.location.pathname !== '/login') {
          setTimeout(() => {
            window.location.href = '/login'
          }, 1000)
        }
      }
    } else if (error.code === 'ERR_NETWORK' || !error.response) {
      // 网络错误或无响应
      errorMessage = '网络连接异常，请检查网络设置'
      
      // 如果是认证相关的请求失败，也执行自动退出逻辑
      if (error.config?.url?.includes('/user/auth/status') || 
          error.config?.url?.includes('/auth/') ||
          error.config?.url?.includes('/user/profile')) {
        console.warn('认证相关请求失败，自动退出登录')
        const userStore = useUserStore()
        userStore.logout()
        // 延迟跳转，避免频繁跳转
        if (window.location.pathname !== '/login') {
          setTimeout(() => {
            window.location.href = '/login'
          }, 1000)
        }
      }
    }
    
    if (shouldShow) {
      ElMessage.error(errorMessage)
    }
    return Promise.reject(error instanceof Error ? error : new Error(errorMessage))
  }
)

export default service

// 导出请求方法的类型定义
export interface RequestConfig extends AxiosRequestConfig {
  showLoading?: boolean
  showError?: boolean
}

// 封装常用的请求方法
export const request = {
  get<T = Record<string, unknown>>(url: string, config?: RequestConfig): Promise<AxiosResponse<T>> {
    return service.get(url, config)
  },
  
  post<T = Record<string, unknown>>(url: string, data?: any, config?: RequestConfig): Promise<AxiosResponse<T>> {
    return service.post(url, data, config)
  },
  
  put<T = Record<string, unknown>>(url: string, data?: any, config?: RequestConfig): Promise<AxiosResponse<T>> {
    return service.put(url, data, config)
  },
  
  delete<T = Record<string, unknown>>(url: string, config?: RequestConfig): Promise<AxiosResponse<T>> {
    return service.delete(url, config)
  }
}
