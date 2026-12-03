import { computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

/**
 * 认证状态管理组合函数
 * 提供统一的认证状态检查和用户体验管理
 */
export function useAuth() {
  const userStore = useUserStore()
  const router = useRouter()

  // 认证状态计算属性
  const isAuthenticated = computed(() => userStore.isLoggedIn)
  const isGuest = computed(() => userStore.isGuest)
  const canPost = computed(() => userStore.canPost)
  const canEdit = computed(() => userStore.canEdit)
  const authStatus = computed(() => userStore.authStatus)

  /**
   * 检查认证状态
   * @param refresh 是否强制刷新状态
   */
  const checkAuthStatus = async (refresh = false) => {
    if (refresh || !userStore.authStatus) {
      return await userStore.checkAuthStatus()
    }
    return userStore.authStatus
  }

  /**
   * 要求用户认证
   * 如果用户未登录，显示友好提示并提供登录选项
   * @param action 用户尝试执行的操作描述
   * @param redirect 登录后是否重定向到当前页面
   */
  const requireAuth = async (action = '执行此操作', redirect = true) => {
    if (isAuthenticated.value && await checkAuthStatus()) {
      return true
    }

    try {
      await ElMessageBox.confirm(
        `需要登录才能${action}，是否前往登录？`,
        '需要登录',
        {
          confirmButtonText: '去登录',
          cancelButtonText: '取消',
          type: 'info',
          center: true
        }
      )
      
      // 用户同意登录，跳转到登录页面
      const currentPath = router.currentRoute.value.fullPath
      await router.push({
        name: 'Login',
        query: redirect ? { redirect: currentPath } : undefined
      })
      
      return false
    } catch {
      // 用户取消登录
      return false
    }
  }

  /**
   * 显示登录推荐提示（不强制）
   * @param message 提示信息
   */
  const showLoginRecommendation = (message = '登录后可享受更多功能') => {
    ElMessage.info({
      message,
      showClose: true,
      duration: 3000
    })
  }

  /**
   * 检查是否可以执行写操作（发布、编辑、删除等）
   * @param action 操作描述
   * @param showPrompt 是否显示登录提示
   */
  const canPerformWriteOperation = async (action = '执行此操作', showPrompt = true) => {
    if (!isAuthenticated.value) {
      if (showPrompt) {
        return await requireAuth(action)
      }
      return false
    }

    // 已登录，检查认证状态
    const status = await checkAuthStatus()
    if (!status) {
      if (showPrompt) {
        ElMessage.warning('账户状态异常，请重新登录')
      }
      return false
    }

    return true
  }

  /**
   * 初始化认证状态（应用启动时调用）
   */
  const initializeAuth = async () => {
    if (userStore.isLoggedIn) {
      try {
        await userStore.fetchUserProfile()
        await userStore.fetchAuthStatus()
        console.log('认证状态初始化完成')
      } catch (error) {
        console.error('初始化认证状态失败:', error)
        // 可能token过期，清除登录状态
        userStore.logout(false)
      }
    } else {
      // 游客状态，仍可获取基本认证状态
      try {
        await userStore.fetchAuthStatus()
      } catch (error) {
        console.warn('获取游客认证状态失败:', error)
      }
    }
  }

  return {
    // 状态
    isAuthenticated,
    isGuest,
    canPost,
    canEdit,
    authStatus,
    
    // 方法
    checkAuthStatus,
    requireAuth,
    showLoginRecommendation,
    canPerformWriteOperation,
    initializeAuth,
  }
}