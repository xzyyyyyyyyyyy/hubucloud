import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { login as loginApi, logout as logoutApi, type LoginRequest, type LoginResponse } from '@/api/user'
import { getProfile as getProfileApi, getAuthStatus as getAuthStatusApi, type AuthStatus as AuthStatusResponse } from '@/api/user'
import type { UserInfo } from '@/types/user'
import { UserType, AuthStatus } from '@/types/user'
import { resetAuthenticationState } from '@/utils/tokenManager'

// 根据用户资料确定用户类型的辅助函数
const getUserTypeFromProfile = (userProfile: any): UserType => {
  console.log('🎯 权限类型判断:', {
    permissionStatus: userProfile.permissionStatus,
    permissionStatusType: typeof userProfile.permissionStatus,
    userType: userProfile.userType
  })
  
  // 优先根据 permission_status 判断
  if (userProfile.permissionStatus === 1 || userProfile.permissionStatus === 2) {
    console.log('✅ 根据permissionStatus判断为管理员')
    return UserType.ADMIN
  }
  
  // 如果直接有 userType 字段
  if (userProfile.userType) {
    switch (userProfile.userType.toLowerCase()) {
      case 'admin':
        console.log('✅ 根据userType字段判断为管理员')
        return UserType.ADMIN
      case 'teacher':
        console.log('📚 根据userType字段判断为教师')
        return UserType.TEACHER
      case 'student':
      default:
        console.log('🎓 根据userType字段判断为学生')
        return UserType.STUDENT
    }
  }
  
  console.log('⚠️ 默认设置为学生')
  // 默认为学生
  return UserType.STUDENT
}

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref<string>('')
  const userInfo = ref<UserInfo | null>(null)
  const permissions = ref<string[]>([])
  const authStatus = ref<AuthStatusResponse | null>(null)

  // 计算属性
  const isLoggedIn = computed(() => !!token.value)
  const isStudent = computed(() => userInfo.value?.userType === 'student')
  const isBlueCardMember = computed(() => userInfo.value?.isBlueCardMember === true)
  const isGuest = computed(() => !isLoggedIn.value || !authStatus.value)
  const canPost = computed(() => isLoggedIn.value && authStatus.value)
  const canEdit = computed(() => canPost.value)
  const isStudentVerified = computed(() => userInfo.value?.isStudentVerified === true || authStatus.value?.isStudent === true)
  const canPublish = computed(() => isLoggedIn.value && isStudentVerified.value)
  
  // 为了兼容性，添加user别名
  const user = computed(() => userInfo.value)

  // 方法
  const setToken = (newToken: string) => {
    token.value = newToken
    // 设置新token时重置认证失败状态
    if (newToken) {
      resetAuthenticationState()
    }
  }

  const setUserInfo = (info: UserInfo) => {
    userInfo.value = info
  }

  const setPermissions = (perms: string[]) => {
    permissions.value = perms
  }

  const setAuthStatus = (status: AuthStatusResponse | null) => {
    authStatus.value = status
  }

  const hasPermission = (permission: string) => {
    return permissions.value.includes(permission)
  }

  // 登录
  const login = async (loginData: LoginRequest) => {
    try {
      // 尝试真实API登录
      const response = await loginApi(loginData)
      
      // 检查响应结构
      let loginResponse: LoginResponse
      if ((response as any).data?.data) {
        // 如果是标准的ApiResponse格式
        loginResponse = (response as any).data.data as LoginResponse
      } else if ((response as any).data) {
        // 如果直接返回数据
        loginResponse = response.data
      } else {
        // 如果response本身就是数据
        loginResponse = response.data || (response as unknown as LoginResponse)
      }
      
      console.log('解析后的登录响应:', loginResponse)
      
      // 验证必要字段
      if (!loginResponse?.token) {
        console.error('登录响应缺少token:', loginResponse)
        throw new Error('登录响应数据不完整：缺少token')
      }
      
      if (!loginResponse?.username && !loginResponse?.userId) {
        console.error('登录响应缺少用户信息:', loginResponse)
        throw new Error('登录响应数据不完整：缺少用户信息')
      }
      
      // 存储token
      setToken(loginResponse.token)
      
      // 构造用户信息
      const user: UserInfo = {
        id: loginResponse.userId ? loginResponse.userId.toString() : '1',
        username: loginResponse.username || '',
        email: loginResponse.email || '',
        phone: '',
        nickname: loginResponse.nickname || loginResponse.username || '用户',
        avatar: '',
        userType: UserType.STUDENT, // 临时设置，会在fetchUserProfile中更新
        isStudentVerified: false,
        isBlueCardMember: false,
        authStatus: AuthStatus.PENDING,
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString(),
      }
      
      setUserInfo(user)
      
      // 登录成功后立即获取完整的用户信息，包括正确的权限类型
      try {
        await fetchUserProfile()
        await fetchAuthStatus() // 同时获取认证状态
        console.log('登录成功，用户类型已更新:', userInfo.value?.userType)
      } catch (profileError) {
        console.warn('获取用户详细信息失败，使用默认权限:', profileError)
      }
      
      ElMessage.success('登录成功')
      console.log('登录成功，用户信息已设置:', user)
      return true
    } catch (error: any) {
      console.error('真实API登录失败:', error)
      ElMessage.error(error.response?.data?.message || error.message || '登录失败，请检查用户名和密码')
      throw error
    }
  }

  // 获取认证状态
  const fetchAuthStatus = async () => {
    try {
      console.log('🔍 开始获取认证状态...')
      const response = await getAuthStatusApi()
      
      let authStatusData: AuthStatusResponse
      if ((response as any).data?.data) {
        // 标准的ApiResponse格式
        authStatusData = (response as any).data.data
      } else if ((response as any).data) {
        // 直接返回数据
        authStatusData = (response as any).data
      } else {
        // response本身就是数据 - 需要从data字段获取
        authStatusData = (response as any).data || response.data
      }
      
      console.log('📊 获取到的认证状态:', authStatusData)
      setAuthStatus(authStatusData)
      
      return authStatusData
    } catch (error) {
      console.error('获取认证状态失败:', error)
      // 失败时设置为null，表示未认证状态
      setAuthStatus(null)
      return null
    }
  }

  // 检查认证状态（含缓存）
  const checkAuthStatus = async () => {
    // 如果已有认证状态且用户已登录，直接返回
    if (authStatus.value && isLoggedIn.value) {
      return authStatus.value
    }
    
    // 重新获取认证状态
    return await fetchAuthStatus()
  }
  const fetchUserProfile = async () => {
    try {
      console.log('🔍 开始获取用户信息...')
      const response = await getProfileApi()
      console.log('📡 后端API返回原始数据:', response)
      
      // 正确解析API响应结构
      let userProfile
      if ((response as any).data?.data) {
        // 如果是标准的ApiResponse格式：{code, message, data, timestamp}
        userProfile = (response as any).data.data
      } else if ((response as any).data) {
        // 如果直接返回用户数据
        userProfile = (response as any).data
      } else {
        // 如果response本身就是用户数据
        userProfile = response
      }
      
      console.log('📊 解析后的用户资料:', userProfile)
      
      // 检查必要字段
      if (!userProfile?.username) {
        throw new Error('用户资料数据不完整')
      }
      
      // 检查 permissionStatus 字段
      console.log('🔐 权限状态检查:', {
        permissionStatus: userProfile.permissionStatus,
        permissionStatusType: typeof userProfile.permissionStatus
      })
      
      const user: UserInfo = {
        id: userProfile.id?.toString() || '1',
        username: userProfile.username || '',
        email: userProfile.email || '',
        phone: userProfile.phone || '',
        avatar: userProfile.avatar || '',
        nickname: userProfile.nickname || userProfile.username || '用户',
        userType: getUserTypeFromProfile(userProfile), // 使用辅助函数正确设置用户类型
        studentId: userProfile.studentId,
        major: userProfile.major,
        grade: userProfile.gradeYear?.toString(),
        isStudentVerified: userProfile.isStudentVerified || false,
        isBlueCardMember: userProfile.isBlueCardMember || false,
        authStatus: AuthStatus.APPROVED,
        permissionStatus: userProfile.permissionStatus, // 确保包含权限状态
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString(),
      }
      
      console.log('✅ 用户权限信息:', {
        permissionStatus: userProfile.permissionStatus,
        userType: user.userType,
        username: user.username,
        原始userProfile: userProfile,
        处理后的user: user
      })
      
      setUserInfo(user)
      
      return userProfile
    } catch (error: any) {
      console.error('获取用户信息失败:', error)
      
      // 如果有token但没有用户信息，使用模拟数据
      if (token.value && !userInfo.value) {
        const mockUser: UserInfo = {
          id: '1',
          username: 'test',
          email: 'test@hubu.edu.cn',
          phone: '13800138000',
          avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
          nickname: '测试用户',
          userType: UserType.STUDENT,
          studentId: '2021001001',
          major: '计算机科学与技术',
          grade: '2021级',
          className: '计科01班',
          isStudentVerified: true,
          isBlueCardMember: false,
          authStatus: AuthStatus.APPROVED,
          createdAt: new Date().toISOString(),
          updatedAt: new Date().toISOString(),
        }
        
        setUserInfo(mockUser)
        
        return mockUser
      }
      
      return null
    }
  }

  // 登出
  const logout = async (showMessage: boolean = true) => {
    try {
      if (token.value) {
        await logoutApi()
      }
    } catch (error) {
      console.error('登出请求失败:', error)
    } finally {
      // 无论如何都清除本地数据
      token.value = ''
      userInfo.value = null
      permissions.value = []
      authStatus.value = null
      
      // 根据参数决定是否显示消息
      if (showMessage) {
        ElMessage.success('已退出登录')
      }
    }
  }

  // 游客模式：不登录直接浏览（未登录即游客，可浏览但不能发布）
  const loginAsGuest = async () => {
    forceLogout()
    ElMessage.success('已进入游客模式，您可以浏览内容但无法发布')
    return true
  }

  // 强制登出：仅清除本地状态，不请求后端
  const forceLogout = () => {
    token.value = ''
    userInfo.value = null
    permissions.value = []
    authStatus.value = null
    localStorage.removeItem('hubu-user')
  }

  return {
    // 状态
    token,
    userInfo,
    permissions,
    authStatus,
    // 计算属性
    isLoggedIn,
    isStudent,
    isBlueCardMember,
    isGuest,
    canPost,
    canEdit,
    isStudentVerified,
    canPublish,
    loginAsGuest,
    forceLogout,
    user,
    // 方法
    setToken,
    setUserInfo,
    setPermissions,
    setAuthStatus,
    hasPermission,
    login,
    logout,
    fetchUserProfile,
    fetchAuthStatus,
    checkAuthStatus,
  }
}, {
  persist: {
    key: 'hubu-user',
    storage: localStorage
  }
})