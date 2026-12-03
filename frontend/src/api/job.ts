import { request } from '@/utils/request';
import type { ApiResponse, PageRequest, PageResponse } from '@/types/api';

// 兼职工作类型定义
export interface Job {
  id: number;
  title: string;
  description: string;
  merchantId: number;
  merchantName: string;
  merchantDesc?: string; // 新增：商家描述
  companyLogo?: string; // 新增：公司logo图片路径
  workLocation: string;
  workTime: string;
  salary: string;
  requirements?: string;
  benefits?: string; // 新增：福利待遇
  contactInfo: string;
  category?: string;
  tags?: string[];
  publishTime: string;
  deadline?: string;
  status: number; // 0-待审核 1-招聘中 2-已暂停 3-已结束
  maxApplicants?: number;
  currentApplicants: number;
  isUrgent: boolean;
}

// 发布兼职请求数据结构
export interface JobPublishRequest {
  title: string;
  type: string;
  salary: string;
  workLocation: string;
  contactInfo: string;
  workTime: string;
  description: string;
  merchantName: string;
  merchantDesc?: string;
  companyLogo?: string; // 新增：公司logo图片路径
  benefits?: string;
  maxApplicants?: number;
  deadline?: string;
  isUrgent: boolean;
}

// 兼职申请记录
export interface JobApplication {
  id: number;
  jobId: number;
  jobTitle: string;
  userId: number;
  userName: string;
  userPhone: string;
  userEmail: string;
  resume?: string;
  coverLetter?: string;
  applyTime: string;
  status: number; // 0-待审核 1-面试邀请 2-已录用 3-已拒绝 4-已撤回
  remark?: string;
}

// 发布兼职工作
export function publishJob(data: JobPublishRequest & {
  requirements?: string;
  category?: string;
  tags?: string[];
}) {
  return request.post<ApiResponse<Job>>('/job/publish', data);
}

// 获取兼职工作列表（分页）
export function getJobList(params: PageRequest & {
  category?: string;
  keyword?: string;
  workLocation?: string;
  salaryRange?: string;
  isUrgent?: boolean;
}) {
  return request.get<ApiResponse<PageResponse<Job>>>('/job/list', { params });
}

// 获取兼职工作详情
export function getJobById(id: number) {
  return request.get<ApiResponse<Job>>(`/job/${id}`);
}

// 申请兼职工作
export function applyJob(data: {
  jobId: number;
  resume?: string;
  coverLetter?: string;
}) {
  return request.post<ApiResponse<JobApplication>>('/job/apply', data);
}

// 获取工作的申请列表
export function getJobApplications(jobId: number) {
  return request.get<ApiResponse<JobApplication[]>>(`/job/apply/byJob/${jobId}`);
}

// 获取用户的申请记录
export function getUserApplications(userId: number) {
  return request.get<ApiResponse<JobApplication[]>>(`/job/apply/byUser/${userId}`);
}

// 撤回申请
export function withdrawApplication(applicationId: number) {
  return request.delete<ApiResponse>(`/job/apply/${applicationId}`);
}

// 获取热门兼职（首页展示）
export function getHotJobs(limit = 8) {
  return request.get<ApiResponse<Job[]>>('/job/hot', { 
    params: { limit } 
  });
}

// 获取推荐兼职
export function getRecommendJobs(userId?: number, limit = 10) {
  return request.get<ApiResponse<Job[]>>('/job/recommend', { 
    params: { userId, limit } 
  });
}

// 管理员API
// 更新兼职信息
export function updateJob(id: number, data: Partial<JobPublishRequest>) {
  return request.put<ApiResponse<Job>>(`/job/${id}`, data);
}

// 删除兼职
export function deleteJob(id: number) {
  return request.delete<ApiResponse<string>>(`/job/${id}`);
}

// 更新兼职状态
export function updateJobStatus(id: number, status: number) {
  return request.put<ApiResponse<string>>(`/job/${id}/status`, null, {
    params: { status }
  });
}

// 管理员兼职统计API
export function getJobStatistics() {
  return request.get<ApiResponse<{
    totalJobs: number;
    activeJobs: number;
    pendingJobs: number;
    pausedJobs: number;
    endedJobs: number;
    totalApplications: number;
    categories: Record<string, number>;
  }>>('/admin/jobs/statistics');
}

// 获取管理员兼职列表
export function getAdminJobList(params: PageRequest & {
  category?: string;
  keyword?: string;
  workLocation?: string;
  salaryRange?: string;
}) {
  return request.get<ApiResponse<PageResponse<Job>>>('/admin/jobs', { params });
}