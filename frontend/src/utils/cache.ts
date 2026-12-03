/**
 * 缓存管理工具
 */

// 清除所有缓存
export const clearAllCaches = async (): Promise<void> => {
  try {
    // 清除 CacheStorage
    if ('caches' in window) {
      const cacheNames = await caches.keys()
      await Promise.all(
        cacheNames.map(name => caches.delete(name))
      )
      console.log('已清除所有 CacheStorage 缓存')
    }
    
    // 清除 localStorage
    if ('localStorage' in window) {
      localStorage.clear()
      console.log('已清除 localStorage')
    }
    
    // 清除 sessionStorage
    if ('sessionStorage' in window) {
      sessionStorage.clear()
      console.log('已清除 sessionStorage')
    }
    
  } catch (error) {
    console.error('清除缓存失败:', error)
    throw error
  }
}

// 注销 Service Worker
export const unregisterServiceWorker = async (): Promise<void> => {
  try {
    if ('serviceWorker' in navigator) {
      const registrations = await navigator.serviceWorker.getRegistrations()
      await Promise.all(
        registrations.map(registration => registration.unregister())
      )
      console.log('已注销所有 Service Worker')
    }
  } catch (error) {
    console.error('注销 Service Worker 失败:', error)
    throw error
  }
}

// 强制刷新应用（清除缓存并重新加载）
export const forceRefreshApp = async (): Promise<void> => {
  try {
    await clearAllCaches()
    await unregisterServiceWorker()
    
    // 强制刷新页面，绕过缓存
    window.location.reload()
  } catch (error) {
    console.error('强制刷新应用失败:', error)
    // 即使清除缓存失败，也尝试刷新页面
    window.location.reload()
  }
}

// 检查 Service Worker 是否活跃
export const isServiceWorkerActive = (): boolean => {
  return 'serviceWorker' in navigator && !!navigator.serviceWorker.controller
}

// 更新 Service Worker
export const updateServiceWorker = async (): Promise<void> => {
  try {
    if ('serviceWorker' in navigator) {
      const registration = await navigator.serviceWorker.getRegistration()
      if (registration) {
        await registration.update()
        console.log('Service Worker 已更新')
      }
    }
  } catch (error) {
    console.error('更新 Service Worker 失败:', error)
  }
}

// 开发环境下的缓存调试工具
export const debugCache = async (): Promise<void> => {
  if (import.meta.env.DEV) {
    console.group('🔍 缓存调试信息')
    
    // 检查 CacheStorage
    if ('caches' in window) {
      const cacheNames = await caches.keys()
      console.log('📦 CacheStorage:', cacheNames)
      
      for (const name of cacheNames) {
        const cache = await caches.open(name)
        const keys = await cache.keys()
        console.log(`  - ${name}:`, keys.map(req => req.url))
      }
    }
    
    // 检查 localStorage
    console.log('💾 localStorage keys:', Object.keys(localStorage))
    
    // 检查 sessionStorage
    console.log('🔄 sessionStorage keys:', Object.keys(sessionStorage))
    
    // 检查 Service Worker
    if ('serviceWorker' in navigator) {
      const registration = await navigator.serviceWorker.getRegistration()
      console.log('⚙️ Service Worker:', {
        active: !!navigator.serviceWorker.controller,
        registration: !!registration,
        state: registration?.active?.state
      })
    }
    
    console.groupEnd()
  }
}
