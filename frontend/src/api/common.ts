import { request } from '@/utils/request';
import type { ApiResponse } from '@/types/api';

// 系统信息
export interface SystemInfo {
  application: string;
  description: string;
  version: string;
  timestamp: string;
  links: Record<string, string>;
}

// 健康检查响应
export interface HealthStatus {
  status: string;
  timestamp: string;
  uptime: number;
  environment: string;
  version: string;
}

// 文件上传响应
export interface UploadResponse {
  url: string;
  filename: string;
  size: number;
  type: string;
}

// 获取系统信息
export function getSystemInfo() {
  return request.get<ApiResponse<SystemInfo>>('/');
}

// 健康检查
export function healthCheck() {
  return request.get<ApiResponse<HealthStatus>>('/health');
}

// 文件上传 - 统一使用新的上传接口
export function uploadFile(file: File, type?: string) {
  // 导入统一的上传函数
  return import('./upload').then(({ uploadSingle }) => uploadSingle(file))
}

// 批量文件上传 - 统一使用新的上传接口
export function uploadFiles(files: File[], type?: string) {
  // 导入统一的上传函数
  return import('./upload').then(({ uploadMultiple }) => uploadMultiple(files))
}

// 图片上传（带压缩） - 统一使用新的上传接口
export function uploadImage(file: File, options?: {
  maxWidth?: number;
  maxHeight?: number;
  quality?: number;
}) {
  // 统一使用新的上传接口，忽略压缩选项（由后端处理）
  return import('./upload').then(({ uploadSingle }) => uploadSingle(file))
}

// 获取地区列表
export function getRegions() {
  return request.get<ApiResponse<any[]>>('/common/regions');
}

// 获取分类列表
export function getCategories(type: string) {
  return request.get<ApiResponse<any[]>>(`/common/categories/${type}`);
}

// 搜索建议
export function getSearchSuggestions(keyword: string, type?: string) {
  return request.get<ApiResponse<string[]>>('/common/search/suggestions', {
    params: { keyword, type }
  });
}

// 举报内容
export function reportContent(data: {
  targetType: string; // 举报类型：post, comment, user, item等
  targetId: number;
  reason: string;
  description?: string;
}) {
  return request.post<ApiResponse>('/common/report', data);
}

// 获取通知设置
export function getNotificationSettings(userId: number) {
  return request.get<ApiResponse<any>>(`/common/notification/settings/${userId}`);
}

// 更新通知设置
export function updateNotificationSettings(userId: number, settings: any) {
  return request.put<ApiResponse>(`/common/notification/settings/${userId}`, settings);
}