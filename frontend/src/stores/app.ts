import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  // 应用状态
  const isNewStudentMode = ref<boolean>(true) // 新生模式/老生模式
  const sidebarCollapsed = ref<boolean>(false)
  const loading = ref<boolean>(false)
  
  // 设备检测
  const isMobile = ref<boolean>(false)
  
  // 主题 - 初始化时从localStorage或系统偏好获取
  const getInitialTheme = (): 'light' | 'dark' => {
    // 默认跟随系统主题
    return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light'
  }
  
  const theme = ref<'light' | 'dark'>(getInitialTheme())
  const isDark = ref(theme.value === 'dark')
  const isSystemTheme = ref(!localStorage.getItem('theme')) // 是否跟随系统主题

  // 主题切换方法
  const setTheme = (newTheme: 'light' | 'dark', saveToStorage = true) => {
    theme.value = newTheme
    isDark.value = newTheme === 'dark'
    document.documentElement.setAttribute('data-theme', newTheme)
    
    if (saveToStorage) {
      localStorage.setItem('theme', newTheme)
      isSystemTheme.value = false
    }
  }

  const toggleTheme = () => {
    const newTheme = theme.value === 'light' ? 'dark' : 'light'
    setTheme(newTheme, true)
  }

  // 启用系统主题跟随
  const enableSystemTheme = () => {
    localStorage.removeItem('theme')
    isSystemTheme.value = true
    const systemTheme = window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light'
    setTheme(systemTheme, false)
  }

  // 初始化主题
  const initTheme = () => {
    const initialTheme = getInitialTheme()
    setTheme(initialTheme, false)
    
    // 监听系统主题变化
    watchSystemTheme()
  }

  // 监听系统主题变化
  const watchSystemTheme = () => {
    const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)')
    
    const handleSystemThemeChange = (e: MediaQueryListEvent) => {
      // 只有在跟随系统主题时才自动切换
      if (isSystemTheme.value) {
        const systemTheme = e.matches ? 'dark' : 'light'
        setTheme(systemTheme, false)
      }
    }
    
    // 添加监听器
    mediaQuery.addEventListener('change', handleSystemThemeChange)
    
    // 返回清理函数
    return () => {
      mediaQuery.removeEventListener('change', handleSystemThemeChange)
    }
  }

  // 方法
  const toggleStudentMode = () => {
    isNewStudentMode.value = !isNewStudentMode.value
  }

  const toggleSidebar = () => {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  const setLoading = (status: boolean) => {
    loading.value = status
  }

  const setMobile = (status: boolean) => {
    isMobile.value = status
  }

  return {
    // 状态
    isNewStudentMode,
    sidebarCollapsed,
    loading,
    isMobile,
    theme,
    isDark,
    isSystemTheme,
    // 方法
    toggleStudentMode,
    toggleSidebar,
    setLoading,
    setMobile,
    setTheme,
    toggleTheme,
    enableSystemTheme,
    initTheme,
    watchSystemTheme
  }
}, {
  persist: {
    key: 'hubu-app',
    storage: localStorage
  }
})