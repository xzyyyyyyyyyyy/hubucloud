import { request } from '@/utils/request';
import type { ApiResponse, PageRequest, PageResponse } from '@/types/api';

// 公告相关的 TypeScript 类型定义
export interface Announcement {
  id?: number
  title: string
  content: string
  summary?: string
  coverImage?: string
  type?: 'system' | 'event' | 'notice' | 'maintenance'
  priority?: 'high' | 'medium' | 'low'
  isPopup?: boolean
  isPinned?: boolean
  popupDuration?: number
  targetAudience?: 'all' | 'students' | 'bluecard'
  effectiveStart?: string
  effectiveEnd?: string
  status?: number // 0=草稿，1=已发布，2=已撤回
  viewCount?: number
  readCount?: number
  sortOrder?: number
  createdBy?: number
  publishedAt?: string
  createdAt?: string
  updatedAt?: string
  // 保持向后兼容
  publishTime?: string
  authorId?: number
  authorName?: string
  isTop?: boolean
}

export interface AnnouncementListResponse {
  content: Announcement[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
}

export interface AnnouncementStatistics {
  published: number
  drafts: number
  popup: number
  total: number
}

// 用户端API
export const announcementApi = {
  // 获取公告列表
  getAnnouncements: (params: {
    page?: number
    size?: number
    type?: string
    priority?: string
    keyword?: string
  } = {}) => {
    return request.get<AnnouncementListResponse>('/announcements', {
      params: {
        page: 0,
        size: 10,
        ...params
      }
    })
  },

  // 获取公告详情
  getAnnouncementById: (id: number) => {
    return request.get<Announcement>(`/announcements/${id}`)
  },

  // 获取置顶公告
  getPinnedAnnouncements: () => {
    return request.get<Announcement[]>('/announcements/pinned')
  },

  // 获取弹窗公告
  getPopupAnnouncements: () => {
    return request.get<Announcement[]>('/announcements/popup')
  },

  // 获取最新弹窗公告
  getRecentPopupAnnouncements: (hours: number = 24) => {
    return request.get<Announcement[]>('/announcements/popup/recent', {
      params: { hours }
    })
  },

  // 标记公告为已读
  markAsRead: (id: number) => {
    return request.post(`/announcements/${id}/read`)
  },

  // 获取公告类型列表
  getTypes: () => {
    return request.get<string[]>('/announcements/types')
  },

  // 获取优先级列表
  getPriorities: () => {
    return request.get<string[]>('/announcements/priorities')
  }
}

// 管理端API
export const announcementAdminApi = {
  // 获取公告管理列表
  getAnnouncementsForAdmin: (params: {
    page?: number
    size?: number
    status?: number
    keyword?: string
  } = {}) => {
    return request.get<AnnouncementListResponse>('/admin/announcements', {
      params: {
        page: 0,
        size: 10,
        ...params
      }
    })
  },

  // 获取公告详情
  getAnnouncementById: (id: number) => {
    return request.get<Announcement>(`/admin/announcements/${id}`)
  },

  // 创建公告
  createAnnouncement: (data: Omit<Announcement, 'id'>) => {
    return request.post<Announcement>('/admin/announcements', data)
  },

  // 更新公告
  updateAnnouncement: (id: number, data: Omit<Announcement, 'id'>) => {
    return request.put<Announcement>(`/admin/announcements/${id}`, data)
  },

  // 删除公告
  deleteAnnouncement: (id: number) => {
    return request.delete(`/admin/announcements/${id}`)
  },

  // 发布公告
  publishAnnouncement: (id: number) => {
    return request.post(`/admin/announcements/${id}/publish`)
  },

  // 撤回公告
  withdrawAnnouncement: (id: number) => {
    return request.post(`/admin/announcements/${id}/withdraw`)
  },

  // 批量删除公告
  batchDeleteAnnouncements: (ids: number[]) => {
    return request.delete('/admin/announcements/batch', { data: ids })
  },

  // 批量更新状态
  batchUpdateStatus: (ids: number[], status: number) => {
    return request.put(`/admin/announcements/batch/status?status=${status}`, ids)
  },

  // 批量发布公告
  batchPublishAnnouncements: (ids: number[]) => {
    return request.post('/admin/announcements/batch/publish', ids)
  },

  // 获取公告统计
  getStatistics: () => {
    return request.get<AnnouncementStatistics>('/admin/announcements/statistics')
  },

  // 获取状态列表
  getStatuses: () => {
    return request.get<Record<number, string>>('/admin/announcements/statuses') 
  },

  // 获取类型列表
  getTypes: () => {
    return request.get<Record<string, string>>('/admin/announcements/types')
  },

  // 获取优先级列表
  getPriorities: () => {
    return request.get<Record<string, string>>('/admin/announcements/priorities')
  },

  // 获取目标受众列表
  getTargetAudiences: () => {
    return request.get<Record<string, string>>('/admin/announcements/target-audiences')
  }
}

// 保持向后兼容的API
export function getAnnouncementList(params: PageRequest) {
  return request.get<ApiResponse<PageResponse<Announcement>>>('/announcement/list', { params });
}

export function getAnnouncementById(id: number) {
  return request.get<ApiResponse<Announcement>>(`/announcement/${id}`);
}

export function createAnnouncement(data: Omit<Announcement, 'id' | 'publishTime' | 'authorId' | 'authorName' | 'viewCount'>) {
  return request.post<ApiResponse<Announcement>>('/announcement', data);
}

export function updateAnnouncement(data: Announcement) {
  return request.put<ApiResponse<Announcement>>('/announcement', data);
}

export function deleteAnnouncement(id: number) {
  return request.delete<ApiResponse>(`/announcement/${id}`);
}

export function searchAnnouncements(params: PageRequest & { keyword: string }) {
  return request.get<ApiResponse<PageResponse<Announcement>>>('/announcement/search', { params });
}

export function getLatestAnnouncements(limit = 5) {
  return request.get<ApiResponse<Announcement[]>>('/announcement/latest', { 
    params: { limit } 
  });
}
