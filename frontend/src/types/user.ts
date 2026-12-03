// 用户类型枚举
export enum UserType {
  STUDENT = 'student',
  TEACHER = 'teacher',
  ADMIN = 'admin'
}

// 认证状态枚举
export enum AuthStatus {
  PENDING = 'pending',
  APPROVED = 'approved',
  REJECTED = 'rejected'
}

// 用户信息接口
export interface UserInfo {
  id: string
  username: string
  email: string
  phone: string
  avatar: string
  nickname: string
  userType: UserType
  
  // 学生特有信息
  studentId?: string
  major?: string
  grade?: string
  className?: string
  
  // 认证信息
  isStudentVerified: boolean
  isBlueCardMember: boolean
  authStatus: AuthStatus
  
  // 权限状态：0-普通用户，1-管理员，2-超级管理员
  permissionStatus?: number
  
  // 时间戳
  createdAt: string
  updatedAt: string
}

// 登录请求
export interface LoginRequest {
  username: string
  password: string
  captcha?: string
}

// 注册请求
export interface RegisterRequest {
  username: string
  email: string
  password: string
  confirmPassword: string
  phone: string
  captcha: string
}

// 学生认证请求
export interface StudentAuthRequest {
  realName: string
  studentId: string
  major: string
  grade: string
  className: string
  classGroupImage: File
  qqNumber: string
}
