// 登录请求
export interface LoginRequest {
  username: string;
  password: string;
}

// 登录响应
export interface LoginResponse {
  token: string;
  userId: number;
  username: string;
  email?: string;
  nickname?: string;
}

// 登录
export function login(data: LoginRequest) {
  return request.post<LoginResponse>('/auth/login', data);
}

// 登出
export function logout() {
  return request.post<string>('/auth/logout');
}

// 刷新Token
export function refreshToken() {
  return request.post<ApiResponse<LoginResponse>>('/auth/refresh');
}

// 获取当前用户信息

// 注册
export function register(data: UserRegisterRequest) {
  return request.post('/auth/register', data);
}
import { request } from '@/utils/request';
import type { ApiResponse } from '@/types/api';

// 用户信息类型
export interface UserProfile {
  id: number;
  username: string;
  email: string;
  phone?: string;
  avatar?: string;
  nickname?: string;
  studentId?: string;
  major?: string;
  gradeYear?: number;
  isStudentVerified?: boolean;
  isBlueCardMember?: boolean;
  permissionStatus?: number; // 权限状态：0-普通用户，1-管理员，2-超级管理员
}

// 用户注册请求
export interface UserRegisterRequest {
  username: string;
  password: string;
  confirmPassword: string;
  email?: string; // 改为可选
  nickname?: string;
  studentId?: string;
  major?: string;
  gradeYear?: number;
  phone?: string;
  captcha?: string;
}

// 学生认证请求
export interface StudentAuthRequest {
  studentId: string;
  realName: string;
  college: string;
  major: string;
  grade: string;
  idCard: File;
  studentCard: File;
}

// 黑卡认证请求
export interface BlueCardAuthRequest {
  identity: string;
  proofImage: File;
}

// 获取当前用户信息
export function getProfile() {
  return request.get<UserProfile>('/user/profile');
}

// 更新用户信息
export function updateProfile(data: Partial<UserProfile>) {
  return request.post<string>('/user/profile/update', data);
}

// 学生身份认证
export function studentAuth(data: FormData) {
  return request.post<string>('/user/student/auth', data, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  });
}

// 黑卡会员认证
export function blueCardAuth(data: FormData) {
  return request.post<string>('/user/blue-card/auth', data, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  });
}

// 头像上传
export function uploadAvatar(file: File) {
  const formData = new FormData();
  formData.append('file', file);
  return request.post<ApiResponse<{ url: string }>>('/user/avatar/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  });
}

// 修改密码
export interface ChangePasswordRequest {
  currentPassword: string;
  newPassword: string;
}

export function changePassword(data: ChangePasswordRequest) {
  return request.post<string>('/user/password/change', data);
}

// 认证状态接口
export interface AuthStatus {
  isStudent: boolean;
  isBlueCard: boolean;
  realName?: string;
  studentId?: string;
  phone?: string;
  studentAuth?: {
    status: number; // 0-待审核，1-通过，2-拒绝
    reason?: string;
    submittedAt?: string;
    approvedAt?: string;
  };
  blueCardAuth?: {
    status: number; // 0-待审核，1-通过，2-拒绝
    reason?: string;
    submittedAt?: string;
    approvedAt?: string;
  };
}

// 获取认证状态
export function getAuthStatus() {
  // 静默错误，交由页面降级处理
  return request.get<AuthStatus>('/user/auth/status', { showError: false });
}

// 用户管理 API
export const userApi = {
  // 获取用户列表
  getUserList(params: any) {
    return request.get('/admin/users', { params })
  },

  // 获取用户详情
  getUserDetail(id: number) {
    return request.get(`/admin/users/${id}`)
  },

  // 创建用户
  createUser(data: any) {
    return request.post('/admin/users', data)
  },

  // 更新用户信息
  updateUser(id: number, data: any) {
    return request.put(`/admin/users/${id}`, data)
  },

  // 更新用户状态
  updateUserStatus(id: number, status: number) {
    return request.put(`/admin/users/${id}/status`, { status })
  },

  // 批量更新用户状态
  batchUpdateUserStatus(data: any) {
    return request.put('/admin/users/batch/status', data)
  },

  // 删除用户
  deleteUser(id: number) {
    return request.delete(`/admin/users/${id}`)
  },

  // 重置用户密码
  resetUserPassword(id: number) {
    return request.post(`/admin/users/${id}/reset-password`)
  },

  // 获取用户统计信息
  getUserStatistics() {
    return request.get('/admin/users/statistics')
  },

  // 导出用户数据
  exportUsers(params: any) {
    return request.get('/admin/users/export', { 
      params, 
      responseType: 'blob' 
    })
  },

  // 导入用户数据
  importUsers(data: FormData) {
    return request.post('/admin/users/import', data, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }
}

// 认证审核 API
export const authApi = {
  // 获取待审核的认证申请列表
  getAuthApplications(params: any) {
    return request.get('/admin/auth-applications', { params })
  },

  // 获取认证申请详情
  getAuthApplicationDetail(id: number) {
    return request.get(`/admin/auth-applications/${id}`)
  },

  // 审核认证申请
  reviewAuthApplication(id: number, data: any) {
    return request.post(`/admin/auth-applications/${id}/review`, data)
  },

  // 批量审核
  batchReviewAuthApplications(data: any) {
    return request.post('/admin/auth-applications/batch/review', data)
  },

  // 获取审核统计
  getReviewStatistics() {
    return request.get('/admin/auth-applications/statistics')
  }
}

// 默认导出
export default {
  userApi,
  authApi
}
