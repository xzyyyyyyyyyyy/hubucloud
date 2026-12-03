import request from '@/utils/request'

export interface Activity {
  id: number
  title: string
  description: string
  content?: string // 图文内容
  bannerImage?: string
  startTime: string
  endTime: string
  location: string
  organizer: string
  category: string
  maxParticipants?: number
  participantCount: number
  isFree: boolean
  fee?: number
  isHot: boolean
  needsRegistration: boolean
  contact?: string
  requirements?: string // JSON字符串
  agenda?: string // JSON字符串
  tags?: string // JSON字符串
  status: number
  viewCount: number
  isFeatured: boolean
  sortOrder: number
  createdBy: number
  createdAt: string
  updatedAt: string
  deleted: number
}

export interface ActivityListParams {
  page?: number
  size?: number
  sortBy?: string
  sortDir?: string
  category?: string
  keyword?: string
  timeFilter?: string
}

export interface ActivityCreateParams {
  title: string
  description: string
  content?: string
  bannerImage?: string
  startTime: string
  endTime: string
  location: string
  organizer: string
  category?: string
  maxParticipants?: number
  isFree?: boolean
  fee?: number
  isHot?: boolean
  needsRegistration?: boolean
  contact?: string
  requirements?: string
  agenda?: string
  tags?: string
  isFeatured?: boolean
  sortOrder?: number
}

// 前端用户接口
export const activityApi = {
  // 获取活动列表
  getActivities: (params: ActivityListParams = {}) => 
    request.get<any>('/activities', { params }),

  // 获取精选活动
  getFeaturedActivities: () => 
    request.get<Activity[]>('/activities/featured'),

  // 获取热门活动
  getHotActivities: () => 
    request.get<Activity[]>('/activities/hot'),

  // 获取今日活动
  getTodayActivities: () => 
    request.get<Activity[]>('/activities/today'),

  // 获取活动详情
  getActivity: (id: number) => 
    request.get<Activity>(`/activities/${id}`),

  // 活动报名
  registerActivity: (id: number) => 
    request.post<any>(`/activities/${id}/register`),

  // 获取活动统计
  getStatistics: () => 
    request.get<any>('/activities/statistics')
}

// 管理员接口
export const activityAdminApi = {
  // 获取活动列表（管理员）
  getActivities: (params: ActivityListParams & { status?: number } = {}) => 
    request.get<any>('/admin/activities', { params }),

  // 获取活动详情
  getActivity: (id: number) => 
    request.get<Activity>(`/admin/activities/${id}`),

  // 创建活动
  createActivity: (data: ActivityCreateParams) => 
    request.post<Activity>('/admin/activities', data),

  // 更新活动
  updateActivity: (id: number, data: Partial<ActivityCreateParams>) => 
    request.put<Activity>(`/admin/activities/${id}`, data),

  // 发布活动
  publishActivity: (id: number) => 
    request.put<any>(`/admin/activities/${id}/publish`),

  // 取消发布活动
  unpublishActivity: (id: number) => 
    request.put<any>(`/admin/activities/${id}/unpublish`),

  // 删除活动
  deleteActivity: (id: number) => 
    request.delete<any>(`/admin/activities/${id}`),

  // 批量更新状态
  batchUpdateStatus: (data: { ids: number[], status: number }) => 
    request.put<any>('/admin/activities/batch/status', data),

  // 设置精选
  setFeatured: (id: number, isFeatured: boolean) => 
    request.put<any>(`/admin/activities/${id}/featured`, { isFeatured }),

  // 获取管理统计
  getAdminStatistics: () => 
    request.get<any>('/admin/activities/statistics')
}
