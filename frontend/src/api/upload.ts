import { request } from '@/utils/request'
import type { ApiResponse } from '@/types/api'
import type { AxiosResponse } from 'axios'

// 上传响应类型
export interface UploadResponse {
  success: boolean
  message: string
  originalName: string
  fileName: string
  url: string
  size: number
  uploadTime: string
}

// 多文件上传响应类型
export interface MultipleUploadResponse {
  success: boolean
  message: string
  uploadedFiles: Array<{
    originalName: string
    fileName: string
    url: string
    size: string
  }>
  totalCount: number
  errors?: string[]
}

// 上传配置类型
export interface UploadConfig {
  maxFileSize: number
  maxFileSizeMB: number
  allowedExtensions: string[]
  uploadPath: string
}

/**
 * 单文件上传 - 统一接口
 */
export function uploadSingle(file: File): Promise<AxiosResponse<UploadResponse>> {
  const formData = new FormData()
  formData.append('file', file)
  
  return request.post('/upload/single', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 多文件上传 - 统一接口
 */
export function uploadMultiple(files: File[]): Promise<AxiosResponse<MultipleUploadResponse>> {
  const formData = new FormData()
  files.forEach(file => {
    formData.append('files', file)
  })
  
  return request.post('/upload/multiple', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 删除文件 - 统一接口
 */
export function deleteFile(fileUrl: string): Promise<AxiosResponse<ApiResponse<{ success: boolean; message: string }>>> {
  return request.delete('/upload/delete', {
    params: { url: fileUrl }
  })
}

/**
 * 获取上传配置 - 统一接口
 */
export function getUploadConfig(): Promise<AxiosResponse<ApiResponse<UploadConfig>>> {
  return request.get('/upload/config')
}

/**
 * 构建完整的文件访问URL - 统一URL处理
 */
export function buildFileUrl(relativePath: string): string {
  if (!relativePath) return ''
  
  // 如果已经是完整URL，直接返回
  if (relativePath.startsWith('http://') || relativePath.startsWith('https://')) {
    return relativePath
  }
  
  // 如果是base64数据，直接返回
  if (relativePath.startsWith('data:')) {
    return relativePath
  }
  
  // 统一使用 /upload/ 前缀
  if (relativePath.startsWith('/upload/')) {
    return relativePath
  }
  
  // 兼容旧的路径格式
  if (relativePath.startsWith('/api/upload/') || relativePath.startsWith('/api/files/')) {
    return relativePath.replace('/api/upload/', '/upload/').replace('/api/files/', '/upload/')
  }
  
  // 添加默认前缀
  return `/upload/${relativePath.replace(/^\/+/, '')}`
}

// 兼容性别名 - 统一旧接口
export const uploadFile = uploadSingle
export const uploadFiles = uploadMultiple
export const uploadAvatar = uploadSingle
export const uploadImage = uploadSingle
export function getFileUrl(relativePath: string): string {
  if (!relativePath) return ''
  
  // 如果已经是完整URL，直接返回
  if (relativePath.startsWith('http://') || relativePath.startsWith('https://')) {
    return relativePath
  }
  
  // 如果已经包含/api/files/前缀，直接返回
  if (relativePath.startsWith('/api/upload/')) {
    return relativePath
  }
  
  // 否则添加前缀
  return `/api/upload/${relativePath}`
}
