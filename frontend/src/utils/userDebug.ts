/**
 * 用户调试工具，用于在控制台查看用户权限信息
 */

export function debugCurrentUser() {
  console.log('=== 用户权限调试信息 ===')
  
  // 从localStorage获取持久化的用户数据
  const storedUser = localStorage.getItem('hubu-user')
  if (storedUser) {
    try {
      const userData = JSON.parse(storedUser)
      console.log('📦 localStorage中的用户数据:', userData)
      
      if (userData.userInfo) {
        console.log('👤 用户基本信息:', {
          username: userData.userInfo.username,
          nickname: userData.userInfo.nickname,
          userType: userData.userInfo.userType,
          permissionStatus: userData.userInfo.permissionStatus,
          permissionStatusType: typeof userData.userInfo.permissionStatus
        })
        
        console.log('🎓 认证状态:', {
          isStudentVerified: userData.userInfo.isStudentVerified,
          isBlueCardMember: userData.userInfo.isBlueCardMember,
          authStatus: userData.userInfo.authStatus
        })
      }
    } catch (e) {
      console.error('解析localStorage用户数据失败:', e)
    }
  }
  
  // 如果在Vue环境中，也显示Pinia store中的数据
  if (typeof window !== 'undefined' && (window as any).__VUE_DEVTOOLS__) {
    console.log('🔧 请在Vue DevTools中查看Pinia store中的用户数据')
  }
  
  console.log('=== 调试信息结束 ===')
}

// 在window对象上暴露调试函数，方便在控制台直接调用
if (typeof window !== 'undefined') {
  (window as any).debugUser = debugCurrentUser
}
