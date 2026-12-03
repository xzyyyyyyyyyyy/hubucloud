import { ref, onMounted, onUnmounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'
import { getAuthStatus } from '@/api/user'
import { ElMessage } from 'element-plus'

/**
 * 自动检测登录状态的组合式函数
 */
export function useAuthCheck() {
  const userStore = useUserStore()
  const router = useRouter()
  const isChecking = ref(false)
  const checkInterval = ref<number | null>(null)
  
  // 检查登录状态
  const checkAuthStatus = async () => {
    // 如果是游客模式或没有token，跳过检查
    if (userStore.isGuest || !userStore.token || userStore.token === 'guest-token') {
      return
    }
    
    // 避免重复检查
    if (isChecking.value) {
      return
    }
    
    isChecking.value = true
    
    try {
      await getAuthStatus()
      console.log('✅ 登录状态检查成功')
    } catch (error: any) {
      console.warn('❌ 登录状态检查失败:', error.message)
      
      // 检查错误类型
      const isNetworkError = error.code === 'ERR_NETWORK' || 
                           error.code === 'ECONNREFUSED' || 
                           error.message?.includes('ECONNREFUSED') ||
                           !error.response
      
      const is401Error = error.response?.status === 401
      
      if (isNetworkError || is401Error) {
        console.log('🔄 检测到登录状态失效，执行自动登出')
        
        // 显示提示信息
        if (isNetworkError) {
          ElMessage.warning('无法连接到服务器，请重新登录')
        } else {
          ElMessage.warning('登录状态已过期，请重新登录')
        }
        
        // 清除用户状态
        userStore.forceLogout()
        
        // 跳转到登录页面
        const currentPath = router.currentRoute.value.fullPath
        if (currentPath !== '/login') {
          router.push({
            name: 'Login',
            query: { redirect: currentPath }
          })
        }
      }
    } finally {
      isChecking.value = false
    }
  }
  
  // 开始定期检查
  const startAuthCheck = (intervalMs: number = 60000) => { // 默认60秒检查一次
    if (checkInterval.value) {
      clearInterval(checkInterval.value)
    }
    
    // 立即执行一次检查
    checkAuthStatus()
    
    // 设置定期检查
    checkInterval.value = window.setInterval(() => {
      checkAuthStatus()
    }, intervalMs)
  }
  
  // 停止检查
  const stopAuthCheck = () => {
    if (checkInterval.value) {
      clearInterval(checkInterval.value)
      checkInterval.value = null
    }
  }
  
  // 手动触发检查
  const triggerAuthCheck = () => {
    checkAuthStatus()
  }
  
  // 组件挂载时开始检查
  onMounted(() => {
    // 只有在登录状态下才开始检查
    if (userStore.isLoggedIn && !userStore.isGuest) {
      startAuthCheck()
    }
  })
  
  // 组件卸载时停止检查
  onUnmounted(() => {
    stopAuthCheck()
  })
  
  return {
    isChecking,
    checkAuthStatus,
    startAuthCheck,
    stopAuthCheck,
    triggerAuthCheck
  }
}

/**
 * 页面级别的认证守卫组合式函数
 * 用于需要登录的页面，在页面加载时检查登录状态
 */
export function useAuthGuard(options: {
  requireAuth?: boolean  // 是否需要登录
  adminOnly?: boolean    // 是否仅管理员
  redirectTo?: string    // 认证失败时跳转的路径
} = {}) {
  const userStore = useUserStore()
  const router = useRouter()
  const { checkAuthStatus } = useAuthCheck()
  
  const verifyAuth = async () => {
    const { requireAuth = true, adminOnly = false, redirectTo = '/login' } = options
    
    // 如果不需要认证，直接返回
    if (!requireAuth) {
      return true
    }
    
    // 检查是否已登录
    if (!userStore.isLoggedIn || userStore.isGuest) {
      ElMessage.warning('请先登录')
      router.push(redirectTo)
      return false
    }
    
    // 检查管理员权限
    if (adminOnly && !userStore.userInfo) {
      ElMessage.warning('需要管理员权限')
      router.push('/login')
      return false
    }
    
    if (adminOnly) {
      const isAdmin = userStore.userInfo?.permissionStatus === 1 || 
                     userStore.userInfo?.permissionStatus === 2 ||
                     userStore.userInfo?.userType === 'admin'
      
      if (!isAdmin) {
        ElMessage.warning('需要管理员权限')
        router.push('/')
        return false
      }
    }
    
    // 触发一次登录状态检查
    try {
      await checkAuthStatus()
      return true
    } catch (error) {
      console.error('登录状态验证失败:', error)
      return false
    }
  }
  
  return {
    verifyAuth
  }
}
