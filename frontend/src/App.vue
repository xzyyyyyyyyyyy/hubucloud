<script setup lang="ts">
import { RouterView } from 'vue-router';
import TopBar from '@/components/layout/TopBar.vue';
import MobileThemeFab from '@/components/MobileThemeFab.vue';
import AuthExpiredDialog from '@/components/AuthExpiredDialog.vue';

import { useAppStore } from '@/stores';
import { useAuthStore } from '@/stores/auth';
import { checkAndCleanToken } from '@/utils/emergencyCleanup';

// 启动时立即执行紧急清理，避免431错误
console.log('🚀 应用启动，执行紧急清理...')
checkAndCleanToken()

const appStore = useAppStore()
const authStore = useAuthStore()

// 初始化主题
appStore.initTheme()

// 处理认证过期对话框事件
const handleAuthExpiredLogin = () => {
  console.log('用户选择立即登录')
  authStore.hideAuthExpired()
}

const handleAuthExpiredCancel = () => {
  console.log('用户选择稍后登录')
  authStore.hideAuthExpired()
}
</script>

<template>
  <TopBar />
  <RouterView />
  <MobileThemeFab />
  
  <!-- 全局认证过期对话框 -->
  <AuthExpiredDialog
    v-model="authStore.showAuthExpiredDialog"
    :message="authStore.authExpiredMessage"
    @login="handleAuthExpiredLogin"
    @cancel="handleAuthExpiredCancel"
  />
</template>

<style scoped>
html, body {
  background: var(--background-color);
  color: var(--text-color);
  transition: background-color 0.3s ease, color 0.3s ease;
}
</style>
