import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import pinia from './stores'

// Element Plus 及其样式 - 先加载
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

// 我们的自定义样式 - 后加载以覆盖Element Plus
import '@/styles/index.scss'

// Element Plus 图标
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

// 版本信息
import { printVersionInfo } from '@/config/version'

// Token管理系统
import { 
  startTokenRefreshScheduler, 
  setupVisibilityChangeListener 
} from '@/utils/tokenManager'

const app = createApp(App)

// 注册Element Plus图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(ElementPlus)
app.use(pinia)
app.use(router)

// 清理无效的用户数据
const cleanupInvalidUserData = () => {
  try {
    const savedData = localStorage.getItem('hubu-user')
    if (savedData) {
      const data = JSON.parse(savedData)
      // 如果有token但没有有效的用户信息，清理数据
      if (data.token && (!data.userInfo || !data.userInfo.id)) {
        console.warn('检测到无效的用户数据，正在清理...')
        localStorage.removeItem('hubu-user')
      }
    }
  } catch (error) {
    console.warn('清理用户数据时出错:', error)
    localStorage.removeItem('hubu-user')
  }
}

// 预初始化主题系统
const initTheme = () => {
  // 检查是否有保存的主题偏好
  const savedTheme = localStorage.getItem('theme')
  
  let theme: 'light' | 'dark'
  
  if (savedTheme === 'light' || savedTheme === 'dark') {
    // 使用保存的主题
    theme = savedTheme
  } else {
    // 检查系统偏好
    theme = window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light'
  }
  
  // 立即应用主题，避免闪烁
  document.documentElement.setAttribute('data-theme', theme)
  
  // 添加主题变化的平滑过渡
  document.documentElement.style.setProperty('--theme-transition', 'all 0.3s ease')
}

// 在应用挂载前进行初始化
cleanupInvalidUserData()
initTheme()

// 注册Service Worker (PWA支持)
const registerServiceWorker = async () => {
  if ('serviceWorker' in navigator) {
    try {
      // 检查是否在开发环境
      if (import.meta.env.DEV) {
        console.log('开发环境，跳过Service Worker注册')
        return
      }
      
      const registration = await navigator.serviceWorker.register('/sw.js', {
        scope: '/',
        updateViaCache: 'none' // 禁用Service Worker缓存，确保总是检查更新
      })
      
      console.log('Service Worker注册成功:', registration)
      
      // 立即检查更新
      await registration.update()
      
      // 监听更新
      registration.addEventListener('updatefound', () => {
        const newWorker = registration.installing
        if (newWorker) {
          newWorker.addEventListener('statechange', () => {
            if (newWorker.state === 'installed' && navigator.serviceWorker.controller) {
              console.log('新版本可用')
              // 自动激活新的Service Worker
              newWorker.postMessage({ action: 'skipWaiting' })
            }
          })
        }
      })
      
      // 监听Service Worker控制权变化
      navigator.serviceWorker.addEventListener('controllerchange', () => {
        console.log('Service Worker已更新，重新加载页面')
        window.location.reload()
      })
      
    } catch (error) {
      console.warn('Service Worker注册失败:', error)
    }
  } else {
    console.warn('当前浏览器不支持Service Worker')
  }
}

app.mount('#app')

// 启动Token管理系统
const stopTokenScheduler = startTokenRefreshScheduler()
const removeVisibilityListener = setupVisibilityChangeListener()

// 挂载完成后注册Service Worker
registerServiceWorker()

// 打印版本信息
printVersionInfo()

// 在应用卸载时清理
window.addEventListener('beforeunload', () => {
  stopTokenScheduler()
  removeVisibilityListener()
})
