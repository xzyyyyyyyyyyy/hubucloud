import { ref, onMounted, onUnmounted, computed } from 'vue'

interface BeforeInstallPromptEvent extends Event {
  readonly platforms: ReadonlyArray<string>
  readonly userChoice: Promise<{
    outcome: 'accepted' | 'dismissed'
    platform: string
  }>
  prompt(): Promise<void>
}

export function usePWA() {
  const isInstallable = ref(false)
  const isInstalled = ref(false)
  const isSupported = ref(false)
  let deferredPrompt: BeforeInstallPromptEvent | null = null

  // 检查PWA是否已安装
  const checkInstallStatus = () => {
    // 检查是否在独立模式运行（已安装）
    isInstalled.value = window.matchMedia('(display-mode: standalone)').matches ||
      (window.navigator as any).standalone === true ||
      document.referrer.includes('android-app://')
  }

  // 检查PWA支持
  const checkPWASupport = () => {
    isSupported.value = 'serviceWorker' in navigator && 'PushManager' in window
  }

  // 安装PWA应用
  const install = async (): Promise<{success: boolean, reason?: string}> => {
    if (isInstalled.value) {
      return { success: false, reason: 'already-installed' }
    }

    if (!deferredPrompt) {
      return { success: false, reason: 'not-installable' }
    }

    try {
      await deferredPrompt.prompt()
      const choiceResult = await deferredPrompt.userChoice
      
      deferredPrompt = null
      isInstallable.value = false

      if (choiceResult.outcome === 'accepted') {
        return { success: true }
      } else {
        return { success: false, reason: 'user-dismissed' }
      }
    } catch (error) {
      console.error('PWA安装失败:', error)
      return { success: false, reason: 'install-error' }
    }
  }

  // 获取安装指南
  const getInstallInstructions = (): string => {
    const userAgent = navigator.userAgent.toLowerCase()
    
    if (userAgent.includes('iphone') || userAgent.includes('ipad')) {
      return `📱 iPhone/iPad 用户请按照以下步骤：
      
1. 点击底部分享按钮 📤
2. 向下滑动找到"添加到主屏幕" 📱
3. 点击"添加"按钮
4. 应用图标将出现在桌面上`
    }
    
    if (userAgent.includes('android')) {
      if (userAgent.includes('chrome')) {
        return `📱 Android Chrome 用户请按照以下步骤：
        
1. 点击浏览器右上角三个点 ⋮
2. 选择"添加到主屏幕"
3. 确认应用名称后点击"添加"
4. 应用图标将出现在桌面上`
      } else if (userAgent.includes('firefox')) {
        return `📱 Android Firefox 用户请按照以下步骤：
        
1. 点击浏览器右上角菜单 ☰
2. 选择"安装"或"添加到主屏幕"
3. 确认安装应用`
      }
    }

    // 桌面端
    return `💻 桌面端用户请按照以下步骤：
    
• Chrome：地址栏右侧安装图标 → 安装
• Edge：地址栏右侧应用图标 → 安装  
• Firefox：地址栏右侧安装按钮 → 安装`
  }

  onMounted(() => {
    checkPWASupport()
    checkInstallStatus()

    // 监听beforeinstallprompt事件
    const handleBeforeInstallPrompt = (e: Event) => {
      e.preventDefault()
      deferredPrompt = e as BeforeInstallPromptEvent
      isInstallable.value = true
      console.log('PWA安装提示事件触发')
    }

    // 监听appinstalled事件
    const handleAppInstalled = () => {
      console.log('PWA应用已安装')
      isInstalled.value = true
      isInstallable.value = false
      deferredPrompt = null
    }

    window.addEventListener('beforeinstallprompt', handleBeforeInstallPrompt)
    window.addEventListener('appinstalled', handleAppInstalled)

    // 监听显示模式变化（离线/在线状态）
    const handleDisplayModeChange = () => {
      checkInstallStatus()
    }

    window.matchMedia('(display-mode: standalone)').addEventListener('change', handleDisplayModeChange)

    // 清理函数
    onUnmounted(() => {
      window.removeEventListener('beforeinstallprompt', handleBeforeInstallPrompt)
      window.removeEventListener('appinstalled', handleAppInstalled)
      window.matchMedia('(display-mode: standalone)').removeEventListener('change', handleDisplayModeChange)
    })
  })

  return {
    isInstallable: computed(() => isInstallable.value),
    isInstalled: computed(() => isInstalled.value),
    isSupported: computed(() => isSupported.value),
    install,
    getInstallInstructions
  }
}

// 删除只读包装器函数，直接使用computed
