import axios, { AxiosInstance, AxiosResponse, InternalAxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'

// 创建axios实例
const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api', // API基础路径
  timeout: 10000, // 请求超时时间
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // 在请求发送前做一些处理
    const token = localStorage.getItem('token')
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    console.error('Request error:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data
    
    // 统一处理响应
    if (res.code && res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      
      // 处理特定错误码
      if (res.code === 401) {
        // 未授权，跳转到登录页
        localStorage.removeItem('token')
        window.location.href = '/login'
      }
      
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    
    return res
  },
  (error) => {
    console.error('Response error:', error)
    
    let message = '网络错误'
    if (error.response) {
      switch (error.response.status) {
        case 400:
          message = '请求参数错误'
          break
        case 401:
          message = '未授权，请登录'
          localStorage.removeItem('token')
          window.location.href = '/login'
          break
        case 403:
          message = '拒绝访问'
          break
        case 404:
          message = '请求资源不存在'
          break
        case 500:
          message = '服务器内部错误'
          break
        default:
          message = `连接错误${error.response.status}`
      }
    } else if (error.code === 'ECONNABORTED') {
      message = '请求超时'
    } else if (error.message) {
      message = error.message
    }
    
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default service

// 活动相关API
export interface Activity {
  id: number
  title: string
  description: string
  startTime: Date
  endTime: Date
  location: string
  maxParticipants: number
  currentParticipants: number
  status: 'active' | 'ended' | 'cancelled'
  coverImage?: string
  organizer: string
}

// 获取活动列表
export const getActivities = (params?: {
  current?: number
  size?: number
  status?: string
  keyword?: string
}) => {
  return service({
    url: '/activities',
    method: 'get',
    params
  })
}

// 报名活动
export const signUpActivity = (activityId: number) => {
  return service({
    url: `/activities/${activityId}/signup`,
    method: 'post'
  })
}

// 取消报名
export const cancelSignUp = (activityId: number) => {
  return service({
    url: `/activities/${activityId}/signup`,
    method: 'delete'
  })
}

// 获取活动详情
export const getActivityDetail = (id: number) => {
  return service({
    url: `/activities/${id}`,
    method: 'get'
  })
}