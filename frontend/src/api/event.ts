import { request } from '@/utils/request';
import type { ApiResponse, PageRequest, PageResponse } from '@/types/api';

// 活动类型定义
export interface Event {
  id: number;
  title: string;
  description: string;
  organizerId: number;
  organizerName: string;
  startTime: string;
  endTime: string;
  location: string;
  maxParticipants?: number;
  currentParticipants: number;
  category?: string;
  tags?: string[];
  images?: string[];
  status: number; // 0-草稿 1-报名中 2-进行中 3-已结束 4-已取消
  isPublic: boolean;
  requireApproval: boolean; // 是否需要审核报名
  publishTime: string;
}

// 活动报名记录
export interface EventSignup {
  id: number;
  eventId: number;
  userId: number;
  userName: string;
  signupTime: string;
  status: number; // 0-待审核 1-已通过 2-已拒绝 3-已取消
  remark?: string;
}

// 发布活动
export function publishEvent(data: {
  title: string;
  description: string;
  startTime: string;
  endTime: string;
  location: string;
  maxParticipants?: number;
  category?: string;
  tags?: string[];
  images?: string[];
  isPublic?: boolean;
  requireApproval?: boolean;
}) {
  return request.post<ApiResponse<Event>>('/event/publish', data);
}

// 获取活动列表（分页）
export function getEventList(params: PageRequest & {
  category?: string;
  keyword?: string;
  status?: number;
}) {
  return request.get<ApiResponse<PageResponse<Event>>>('/event/list', { params });  
}

// 获取活动详情
export function getEventById(id: number) {
  return request.get<ApiResponse<Event>>(`/event/${id}`);
}

// 报名参加活动
export function signupEvent(data: {
  eventId: number;
  remark?: string;
}) {
  return request.post<ApiResponse<EventSignup>>('/event/signup', data);
}

// 获取活动报名列表
export function getEventSignups(eventId: number) {
  return request.get<ApiResponse<EventSignup[]>>(`/event/signup/byEvent/${eventId}`);
}

// 获取用户报名的活动
export function getUserSignups(userId: number) {
  return request.get<ApiResponse<EventSignup[]>>(`/event/signup/byUser/${userId}`);
}

// 获取活动报名人数
export function getEventSignupCount(eventId: number) {
  return request.get<ApiResponse<number>>(`/event/signup/count/${eventId}`);
}

// 取消报名
export function cancelSignup(signupId: number) {
  return request.delete<ApiResponse>(`/event/signup/${signupId}`);
}

// 获取推荐活动（首页展示）
export function getRecommendEvents(limit = 6) {
  return request.get<ApiResponse<Event[]>>('/event/recommend', { 
    params: { limit } 
  });
}
