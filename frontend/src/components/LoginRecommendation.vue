<template>
  <div v-if="showRecommendation" class="login-recommendation">
    <el-card class="recommendation-card" shadow="hover">
      <div class="recommendation-content">
        <div class="icon">
          <el-icon size="24"><User /></el-icon>
        </div>
        <div class="text">
          <h4>{{ title }}</h4>
          <p>{{ message }}</p>
        </div>
        <div class="actions">
          <el-button type="primary" size="small" @click="goLogin">立即登录</el-button>
          <el-button size="small" @click="goRegister">注册账号</el-button>
          <el-button 
            text 
            size="small" 
            @click="dismissRecommendation"
            class="dismiss-btn"
          >
            暂时不需要
          </el-button>
        </div>
      </div>
      <el-button 
        text 
        class="close-btn" 
        @click="dismissRecommendation"
      >
        <el-icon><Close /></el-icon>
      </el-button>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { User, Close } from '@element-plus/icons-vue'
import { useAuth } from '@/composables/useAuth'

interface Props {
  // 是否显示推荐，如果不传则自动判断
  show?: boolean
  // 推荐类型：'banner' | 'popup' | 'inline'
  type?: 'banner' | 'popup' | 'inline'
  // 是否可关闭
  closable?: boolean
  // 自动隐藏时间（毫秒），0表示不自动隐藏
  autoHide?: number
  // 自定义标题和消息
  title?: string
  message?: string
}

const props = withDefaults(defineProps<Props>(), {
  show: undefined,
  type: 'banner',
  closable: true,
  autoHide: 0
})

const router = useRouter()
const route = useRoute()
const { isAuthenticated } = useAuth()

const dismissed = ref(false)

// 根据当前路由获取智能推荐信息
const getRecommendationForRoute = () => {
  const path = route.path
  const routeName = route.name as string
  
  if (path.includes('/restaurant')) {
    return {
      title: '登录后体验完整餐厅功能',
      message: '登录后可以发布餐厅评价、查看详细评分、收藏餐厅'
    }
  }
  
  if (path.includes('/market')) {
    return {
      title: '登录后畅享二手市场',
      message: '登录后可以发布商品、联系卖家、管理订单'
    }
  }
  
  if (path.includes('/lostfound')) {
    return {
      title: '登录后使用失物招领',
      message: '登录后可以发布失物信息、联系失主、帮助他人'
    }
  }
  
  if (path.includes('/express')) {
    return {
      title: '登录后享受代取服务',
      message: '登录后可以发布代取需求、提供代取服务、获得报酬'
    }
  }
  
  if (path.includes('/post')) {
    return {
      title: '登录后参与校园讨论',
      message: '登录后可以发布帖子、评论互动、关注感兴趣的话题'
    }
  }
  
  if (path.includes('/event')) {
    return {
      title: '登录后参与校园活动',
      message: '登录后可以报名活动、查看详情、与其他参与者交流'
    }
  }
  
  if (path.includes('/job')) {
    return {
      title: '登录后查看招聘信息',
      message: '登录后可以投递简历、收藏职位、查看企业详情'
    }
  }
  
  if (routeName === 'Home' || path === '/') {
    return {
      title: '登录开启校园生活',
      message: '登录后可以发布信息、参与讨论、享受个性化服务'
    }
  }
  
  // 默认通用信息
  return {
    title: '登录后体验更多功能',
    message: '登录后可以发布信息、参与讨论、享受个性化服务'
  }
}

const { title: defaultTitle, message: defaultMessage } = getRecommendationForRoute()

// 计算标题和消息
const title = computed(() => props.title || defaultTitle)
const message = computed(() => props.message || defaultMessage)

// 计算是否显示推荐
const showRecommendation = computed(() => {
  // 如果已登录，不显示
  if (isAuthenticated.value) return false
  
  // 如果用户手动关闭了，不显示
  if (dismissed.value) return false
  
  // 如果在登录或注册页面，不显示
  if (['/login', '/register'].includes(route.path)) return false
  
  // 如果手动传入了show参数，使用传入的值
  if (props.show !== undefined) return props.show
  
  // 默认在需要登录功能的页面显示
  const needsAuthPages = ['/restaurant', '/market', '/lostfound', '/express', '/post', '/event', '/job']
  const currentPath = route.path
  const showOnCurrentPage = needsAuthPages.some(path => currentPath.includes(path))
  
  return showOnCurrentPage || route.meta?.recommendAuth === true
})

const goLogin = () => {
  router.push({ 
    name: 'Login', 
    query: { redirect: route.fullPath } 
  })
}

const goRegister = () => {
  router.push({ 
    name: 'Register',
    query: { redirect: route.fullPath }
  })
}

const dismissRecommendation = () => {
  dismissed.value = true
  // 将关闭状态保存到sessionStorage，刷新页面后重新显示
  sessionStorage.setItem('loginRecommendationDismissed', 'true')
}

onMounted(() => {
  // 检查是否已经关闭过
  const wasDismissed = sessionStorage.getItem('loginRecommendationDismissed')
  if (wasDismissed === 'true') {
    dismissed.value = true
  }
  
  // 如果设置了自动隐藏时间
  if (props.autoHide > 0) {
    setTimeout(() => {
      dismissed.value = true
    }, props.autoHide)
  }
})
</script>

<style scoped>
.login-recommendation {
  position: sticky;
  top: 64px;
  z-index: 999;
  margin: 16px;
  animation: slideDown 0.3s ease-out;
}

@media (max-width: 768px) {
  .login-recommendation {
    top: 0;
    margin: 12px;
  }
}

@keyframes slideDown {
  from {
    transform: translateY(-100%);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.recommendation-card {
  position: relative;
  border: none;
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
  
  /* 使用CSS变量，自动适配主题 */
  background: linear-gradient(135deg, var(--el-color-primary) 0%, var(--el-color-primary-dark-2) 100%);
  color: white;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

/* 深色模式：使用更柔和的渐变，确保文字对比度 */
[data-theme='dark'] .recommendation-card {
  background: var(--card-bg);
  color: var(--text-color-primary);
  border: 1px solid var(--border-color);
  box-shadow: 0 4px 12px var(--shadow-color);
}

.recommendation-card :deep(.el-card__body) {
  padding: 16px 20px;
  background: transparent;
}

.recommendation-content {
  display: flex;
  align-items: center;
  gap: 16px;
  padding-right: 32px;
}

.icon {
  flex-shrink: 0;
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  
  /* 浅色模式：半透明白色背景 */
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

/* 深色模式：使用主色调背景 */
[data-theme='dark'] .icon {
  background: var(--el-color-primary);
  color: white;
}

.text {
  flex: 1;
  min-width: 0;
}

.text h4 {
  margin: 0 0 4px 0;
  font-size: 16px;
  font-weight: 600;
  transition: color 0.3s ease;
  
  /* 浅色模式：白色文字 */
  color: white;
}

.text p {
  margin: 0;
  font-size: 14px;
  line-height: 1.4;
  transition: color 0.3s ease;
  
  /* 浅色模式：半透明白色 */
  color: rgba(255, 255, 255, 0.9);
}

/* 深色模式：使用系统文字颜色 */
[data-theme='dark'] .text h4 {
  color: var(--text-color-primary);
}

[data-theme='dark'] .text p {
  color: var(--text-color-secondary);
}

.actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  align-items: center;
}

.actions :deep(.el-button) {
  border-radius: 6px;
  font-weight: 500;
  transition: all 0.3s ease;
}

/* 浅色模式按钮样式 */
.actions :deep(.el-button--primary) {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.3);
  color: white;
}

.actions :deep(.el-button--primary:hover) {
  background: rgba(255, 255, 255, 0.3);
  border-color: rgba(255, 255, 255, 0.4);
  color: white;
}

.actions :deep(.el-button:not(.el-button--primary)) {
  background: transparent;
  border-color: rgba(255, 255, 255, 0.3);
  color: white;
}

.actions :deep(.el-button:not(.el-button--primary):hover) {
  background: rgba(255, 255, 255, 0.1);
  border-color: rgba(255, 255, 255, 0.4);
  color: white;
}

/* 深色模式按钮样式 */
[data-theme='dark'] .actions :deep(.el-button--primary) {
  background: var(--el-color-primary);
  border-color: var(--el-color-primary);
  color: white;
}

[data-theme='dark'] .actions :deep(.el-button--primary:hover) {
  background: var(--el-color-primary-light-3);
  border-color: var(--el-color-primary-light-3);
  color: white;
}

[data-theme='dark'] .actions :deep(.el-button:not(.el-button--primary)) {
  background: transparent;
  border-color: var(--border-color);
  color: var(--text-color-primary);
}

[data-theme='dark'] .actions :deep(.el-button:not(.el-button--primary):hover) {
  background: var(--surface-bg);
  border-color: var(--border-color);
  color: var(--text-color-primary);
}

.dismiss-btn {
  font-size: 12px !important;
  opacity: 0.8;
  transition: opacity 0.3s ease;
}

.dismiss-btn:hover {
  opacity: 1;
}

/* 深色模式下确保文本按钮颜色正确 */
[data-theme='dark'] .dismiss-btn {
  color: var(--text-color-secondary) !important;
}

[data-theme='dark'] .dismiss-btn:hover {
  color: var(--text-color-primary) !important;
}

.close-btn {
  position: absolute;
  top: 8px;
  right: 8px;
  padding: 4px;
  min-height: auto;
  height: auto;
  transition: all 0.3s ease;
  
  /* 浅色模式：半透明白色 */
  color: rgba(255, 255, 255, 0.8);
}

.close-btn:hover {
  color: white;
  background: rgba(255, 255, 255, 0.1);
}

/* 深色模式：使用系统颜色 */
[data-theme='dark'] .close-btn {
  color: var(--text-color-secondary);
}

[data-theme='dark'] .close-btn:hover {
  color: var(--text-color-primary);
  background: var(--surface-bg);
}

/* 移动端适配 */
@media (max-width: 768px) {
  .recommendation-content {
    flex-direction: column;
    text-align: center;
    padding-right: 0;
    gap: 12px;
  }
  
  .icon {
    align-self: center;
  }
  
  .actions {
    justify-content: center;
    width: 100%;
  }
  
  .actions :deep(.el-button) {
    flex: 1;
    min-width: 80px;
  }
  
  .dismiss-btn {
    flex: none !important;
    width: 100% !important;
    margin-top: 8px;
  }
}

/* 内联模式样式 */
.login-recommendation.inline {
  position: relative;
  top: 0;
  margin: 0;
}

.login-recommendation.inline .recommendation-card {
  background: var(--el-bg-color-page);
  color: var(--el-text-color-primary);
  border: 1px solid var(--el-border-color);
}

.login-recommendation.inline .icon {
  background: var(--el-color-primary);
  color: white;
}

.login-recommendation.inline .text h4 {
  color: var(--el-text-color-primary);
}

.login-recommendation.inline .text p {
  color: var(--el-text-color-regular);
}

/* 内联模式在深色主题下的样式调整 */
[data-theme='dark'] .login-recommendation.inline .recommendation-card {
  background: var(--card-bg);
  color: var(--el-text-color-primary);
  border: 1px solid var(--el-border-color);
}
</style>
