import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

/**
 * 检查用户是否可以发布内容
 * @returns boolean 是否可以发布
 */
export const canPublishContent = (): boolean => {
  const userStore = useUserStore()
  return userStore.isLoggedIn && !userStore.isGuest
}

/**
 * 检查发布权限，如果是游客则显示提示
 * @param action 操作名称，如"发布帖子"、"评论"等
 * @returns Promise<boolean> 是否可以继续操作
 */
export const checkPublishPermission = async (action: string = '发布内容'): Promise<boolean> => {
  const userStore = useUserStore()
  
  if (userStore.isGuest) {
    try {
      await ElMessageBox.confirm(
        `游客模式下无法${action}，是否前往登录？`,
        '需要登录',
        {
          confirmButtonText: '去登录',
          cancelButtonText: '取消',
          type: 'info',
        }
      )
      
      // 用户确认后跳转到登录页
      const router = (await import('vue-router')).useRouter()
      router.push('/login')
      return false
    } catch {
      // 用户取消
      return false
    }
  }
  
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    const router = (await import('vue-router')).useRouter()
    router.push('/login')
    return false
  }
  
  return true
}

/**
 * 权限装饰器，用于需要登录才能执行的操作
 * @param action 操作名称
 */
export const requireAuth = (action: string = '执行此操作') => {
  return function (target: any, propertyKey: string, descriptor: PropertyDescriptor) {
    const originalMethod = descriptor.value
    
    descriptor.value = async function (...args: any[]) {
      const hasPermission = await checkPublishPermission(action)
      if (hasPermission) {
        return originalMethod.apply(this, args)
      }
    }
    
    return descriptor
  }
}

/**
 * 检查是否是游客模式
 */
export const isGuestMode = (): boolean => {
  const userStore = useUserStore()
  return userStore.isGuest
}

/**
 * 获取用户权限状态文本
 */
export const getUserStatusText = (): string => {
  const userStore = useUserStore()
  
  if (userStore.isGuest) {
    return '游客模式'
  } else if (userStore.isLoggedIn) {
    return '已登录'
  } else {
    return '未登录'
  }
}
