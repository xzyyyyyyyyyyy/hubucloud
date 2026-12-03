import { request } from '@/utils/request';
import type { ApiResponse, PageRequest, PageResponse } from '@/types/api';

// 搜索结果类型定义
export interface SearchResult {
  id: number;
  title: string;
  description: string;
  type: 'function' | 'service' | 'content' | 'post' | 'activity' | 'announcement';
  category: 'function' | 'dining' | 'navigation' | 'forum' | 'activity' | 'announcement';
  path: string;
  hot: boolean;
  tags?: string[];
  createdTime?: string;
  author?: string;
  viewCount?: number;
  likeCount?: number;
}

// 搜索建议类型
export interface SearchSuggestion {
  keyword: string;
  count: number;
  type: 'hot' | 'history' | 'suggest';
}

// 搜索参数
export interface SearchParams extends PageRequest {
  keyword: string;
  category?: 'all' | 'function' | 'dining' | 'navigation' | 'forum' | 'activity' | 'announcement';
  type?: 'function' | 'service' | 'content' | 'post' | 'activity' | 'announcement';
  sortBy?: 'relevance' | 'time' | 'popularity';
  dateRange?: 'all' | 'week' | 'month' | 'year';
}

// 综合搜索API
export function searchAll(params: SearchParams) {
  return request.get<ApiResponse<PageResponse<SearchResult>>>('/search/all', { params });
}

// 搜索功能模块
export function searchFunctions(params: SearchParams) {
  return request.get<ApiResponse<PageResponse<SearchResult>>>('/search/functions', { params });
}

// 搜索论坛帖子
export function searchPosts(params: SearchParams) {
  return request.get<ApiResponse<PageResponse<SearchResult>>>('/search/posts', { params });
}

// 搜索活动
export function searchActivities(params: SearchParams) {
  return request.get<ApiResponse<PageResponse<SearchResult>>>('/search/activities', { params });
}

// 搜索公告
export function searchAnnouncements(params: SearchParams) {
  return request.get<ApiResponse<PageResponse<SearchResult>>>('/search/announcements', { params });
}

// 获取搜索建议
export function getSearchSuggestions(keyword: string) {
  return request.get<ApiResponse<SearchSuggestion[]>>('/search/suggestions', { 
    params: { keyword } 
  });
}

// 获取热门搜索
export function getHotSearches() {
  return request.get<ApiResponse<string[]>>('/search/hot');
}

// 保存搜索历史
export function saveSearchHistory(keyword: string) {
  return request.post<ApiResponse>('/search/history', { keyword });
}

// 获取搜索历史
export function getSearchHistory() {
  return request.get<ApiResponse<string[]>>('/search/history');
}

// 删除搜索历史
export function deleteSearchHistory(keyword?: string) {
  if (keyword) {
    return request.delete<ApiResponse>(`/search/history/${encodeURIComponent(keyword)}`);
  } else {
    return request.delete<ApiResponse>('/search/history');
  }
}

// 增加搜索计数
export function incrementSearchCount(keyword: string) {
  return request.post<ApiResponse>('/search/count', { keyword });
}
