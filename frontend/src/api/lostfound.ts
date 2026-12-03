import { request } from '@/utils/request';
import type { ApiResponse, PageRequest, PageResponse } from '@/types/api';

// 失物招领类型定义
export interface LostFound {
  id: number;
  publisherId: number;
  publisherName: string;
  publisherPhone: string;
  claimerId?: number;
  claimerName?: string;
  claimerPhone?: string;
  type: number; // 1-寻物启事 2-失物招领
  itemName: string;
  title?: string; // 兼容旧字段
  description: string;
  lostLocation?: string; // 丢失地点
  foundLocation?: string; // 拾取地点
  lostTime?: string; // 丢失时间
  foundTime?: string; // 拾取时间
  category: string; // 物品分类：证件、电子产品、生活用品、书籍、其他
  contactInfo: string;
  publishTime: string;
  claimTime?: string;
  status: number; // 0-待认领 1-已认领 2-已归还 3-已关闭
  imageUrl?: string; // 改为单个图片URL
  remark?: string;
  isUrgent: boolean;
}

// 发布失物招领信息
export function publishLostFound(data: {
  type: number;
  itemName: string;
  description: string;
  lostLocation?: string;
  foundLocation?: string;
  lostTime?: string;
  foundTime?: string;
  category: string;
  contactInfo: string;
  imageUrl?: string; // 改为单个图片URL
  remark?: string;
  isUrgent?: boolean;
}) {
  return request.post<ApiResponse<LostFound>>('/lostfound/publish', data);
}

// 获取失物招领列表（分页）
export function getLostFoundList(params: PageRequest & {
  type?: number;
  category?: string;
  keyword?: string;
  location?: string;
}) {
  // 兼容后端参数 current/size/type，返回结构直接为 PageResponse<LostFound>
  return request.get<PageResponse<LostFound>>('/lostfound/list', { params });
}

// 根据分类获取列表
export function getLostFoundByCategory(category: string) {
  return request.get<ApiResponse<LostFound[]>>(`/lostfound/byCategory/${category}`);
}

// 根据类型获取列表
export function getLostFoundByType(type: number) {
  return request.get<ApiResponse<LostFound[]>>(`/lostfound/byType/${type}`);
}

// 根据状态获取列表
export function getLostFoundByStatus(status: number) {
  return request.get<ApiResponse<LostFound[]>>(`/lostfound/byStatus/${status}`);
}

// 获取详情
export function getLostFoundById(id: number) {
  return request.get<ApiResponse<LostFound>>(`/lostfound/${id}`);
}

// 认领物品
export function claimLostFound(id: number) {
  return request.post<ApiResponse<LostFound>>(`/lostfound/claim/${id}`);
}

// 标记为已归还
export function markAsReturned(id: number) {
  return request.post<ApiResponse<LostFound>>(`/lostfound/return/${id}`);
}

// 关闭失物招领
export function closeLostFound(id: number) {
  return request.post<ApiResponse<LostFound>>(`/lostfound/close/${id}`);
}

// 更新失物招领信息
export function updateLostFound(id: number, data: {
  itemName?: string;
  description?: string;
  lostLocation?: string;
  foundLocation?: string;
  lostTime?: string;
  foundTime?: string;
  category?: string;
  contactInfo?: string;
  imageUrl?: string;
  remark?: string;
  isUrgent?: boolean;
  status?: number;
}) {
  return request.put<ApiResponse<LostFound>>(`/lostfound/update/${id}`, data);
}

// 删除失物招领信息
export function deleteLostFound(id: number) {
  return request.delete<ApiResponse<void>>(`/lostfound/delete/${id}`);
}

// 获取最新失物招领（首页展示）
export function getLatestLostFound(limit = 8) {
  return request.get<ApiResponse<LostFound[]>>('/lostfound/latest', { 
    params: { limit } 
  });
}

// 获取紧急失物招领
export function getUrgentLostFound(limit = 5) {
  return request.get<ApiResponse<LostFound[]>>('/lostfound/urgent', { 
    params: { limit } 
  });
}
