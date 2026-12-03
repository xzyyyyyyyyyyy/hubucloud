import type { UserInfo } from '@/types/user'

/**
 * 统一的权限判断工具函数
 */

/**
 * 判断用户是否为管理员
 * @param userInfo 用户信息
 * @returns 是否为管理员
 */
export function isAdminUser(userInfo: UserInfo | null | undefined): boolean {
  if (!userInfo) return false
  
  // 优先使用 permissionStatus 判断（数字型权限状态）
  if (typeof userInfo.permissionStatus === 'number') {
    return userInfo.permissionStatus === 1 || userInfo.permissionStatus === 2
  }
  
  // 备用方案：使用 userType 判断（字符串型用户类型）
  if (userInfo.userType) {
    return userInfo.userType === 'admin'
  }
  
  return false
}

/**
 * 判断用户是否为普通用户
 * @param userInfo 用户信息
 * @returns 是否为普通用户
 */
export function isRegularUser(userInfo: UserInfo | null | undefined): boolean {
  if (!userInfo) return false
  
  // 优先使用 permissionStatus 判断
  if (typeof userInfo.permissionStatus === 'number') {
    return userInfo.permissionStatus === 0
  }
  
  // 备用方案：使用 userType 判断
  if (userInfo.userType) {
    return userInfo.userType === 'student' || userInfo.userType === 'teacher'
  }
  
  return true // 默认为普通用户
}

/**
 * 获取用户权限描述
 * @param userInfo 用户信息
 * @returns 权限描述
 */
export function getUserPermissionDescription(userInfo: UserInfo | null | undefined): string {
  if (!userInfo) return '未登录'
  
  if (isAdminUser(userInfo)) {
    if (userInfo.permissionStatus === 2) {
      return '超级管理员'
    }
    return '管理员'
  }
  
  if (userInfo.userType === 'teacher') {
    return '教师'
  }
  
  if (userInfo.userType === 'student') {
    return '学生'
  }
  
  return '普通用户'
}

/**
 * 检查用户是否有特定权限
 * @param userInfo 用户信息
 * @param requiredPermission 需要的权限级别 ('admin' | 'user')
 * @returns 是否有权限
 */
export function hasPermission(
  userInfo: UserInfo | null | undefined, 
  requiredPermission: 'admin' | 'user'
): boolean {
  if (!userInfo) return false
  
  if (requiredPermission === 'admin') {
    return isAdminUser(userInfo)
  }
  
  if (requiredPermission === 'user') {
    return true // 只要是登录用户就有基本权限
  }
  
  return false
}
