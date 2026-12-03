import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAuthStore = defineStore('auth', () => {
  // 认证过期对话框状态
  const showAuthExpiredDialog = ref(false)
  const authExpiredMessage = ref('为了保护您的账户安全，请重新登录以继续使用')

  // 显示认证过期对话框
  const showAuthExpired = (message?: string) => {
    if (message) {
      authExpiredMessage.value = message
    }
    showAuthExpiredDialog.value = true
  }

  // 隐藏认证过期对话框
  const hideAuthExpired = () => {
    showAuthExpiredDialog.value = false
  }

  return {
    showAuthExpiredDialog,
    authExpiredMessage,
    showAuthExpired,
    hideAuthExpired
  }
})
