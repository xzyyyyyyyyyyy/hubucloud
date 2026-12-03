import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { isAdminUser } from '@/utils/auth'

// 认证相关路由（不需要登录）
const authRoutes: RouteRecordRaw[] = [
  { path: '/login', name: 'Login', component: () => import('@/views/auth/LoginView.vue'), meta: { guest: true } },
  { path: '/register', name: 'Register', component: () => import('@/views/auth/RegisterView.vue'), meta: { guest: true } },
]

// 公共访问路由（无需登录）
const publicRoutes: RouteRecordRaw[] = [
  { path: '/', name: 'Home', component: () => import('@/views/Home.vue'), meta: { recommendAuth: true } },
  { path: '/home-old', name: 'HomeOld', component: () => import('@/views/Home.vue'), meta: { recommendAuth: true } },
  { path: '/search', name: 'Search', component: () => import('@/views/Search.vue'), meta: { recommendAuth: true } },
  { path: '/announcements', name: 'Announcements', component: () => import('@/views/Announcements.vue'), meta: { recommendAuth: true } },
  { path: '/notice', name: 'Notice', component: () => import('@/views/Announcements.vue'), meta: { recommendAuth: true } },
  { path: '/events', name: 'Events', component: () => import('@/views/Events.vue'), meta: { recommendAuth: true } },
  { path: '/forum', name: 'Forum', component: () => import('@/views/Forum.vue'), meta: { recommendAuth: true } },
  { path: '/parttime', name: 'PartTime', component: () => import('@/views/PartTime.vue'), meta: { recommendAuth: true } },
  { path: '/express', name: 'Express', component: () => import('@/views/Express.vue'), meta: { recommendAuth: true } },
  { path: '/lost-found', name: 'LostFound', component: () => import('@/views/LostFound.vue'), meta: { recommendAuth: true } },
  { path: '/market', name: 'Market', component: () => import('@/views/Market.vue'), meta: { recommendAuth: true } },
  { path: '/welearn', name: 'WeLearn', component: () => import('@/views/WeLearn.vue'), meta: { recommendAuth: true } },
  { path: '/card', name: 'Card', component: () => import('@/views/Card.vue'), meta: { recommendAuth: true } },
  { path: '/driving-school', name: 'DrivingSchool', component: () => import('@/views/DrivingSchool.vue'), meta: { recommendAuth: true } },
  { path: '/black-card', name: 'BlackCard', component: () => import('@/views/BlackCard.vue'), meta: { recommendAuth: true } },
  // 商铺相关路由
  { path: '/restaurant/category/:category', name: 'RestaurantCategory', component: () => import('@/views/restaurant/RestaurantCategory.vue'), meta: { recommendAuth: true } },
  { path: '/restaurant/detail/:id', name: 'RestaurantDetail', component: () => import('@/views/restaurant/RestaurantDetail.vue'), meta: { recommendAuth: true } },
  { path: '/about', name: 'About', component: () => import('@/views/AboutView.vue') },
  { path: '/legal', name: 'LegalDocs', component: () => import('@/views/LegalDocs.vue') },
]

// 需要登录的路由
const protectedRoutes: RouteRecordRaw[] = [
  { path: '/profile', name: 'Profile', component: () => import('@/views/Profile.vue'), meta: { requiresAuth: true } },
  // 管理员路由
  { path: '/admin', name: 'AdminPanel', component: () => import('@/views/AdminPanel.vue'), meta: { requiresAuth: true, adminOnly: true } },
  { path: '/admin/dashboard', name: 'AdminDashboard', component: () => import('@/views/AdminPanel.vue'), meta: { requiresAuth: true, adminOnly: true } },
  { path: '/admin/jobs', name: 'JobManagement', component: () => import('@/views/admin/JobManagement.vue'), meta: { requiresAuth: true, adminOnly: true } },
  { path: '/admin/restaurants', name: 'RestaurantManagement', component: () => import('@/components/admin/RestaurantManagement.vue'), meta: { requiresAuth: true, adminOnly: true } },
]

// 合并所有路由
const routes: RouteRecordRaw[] = [
  ...authRoutes,
  ...publicRoutes,
  ...protectedRoutes,
  // 404路由
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { allowGuest: true }
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

// 路由守卫：登录与权限校验
router.beforeEach((to, from, next) => {
  console.log('=== 路由守卫开始 ===')
  console.log('从:', from.path, '到:', to.path)
  
  // 直接从localStorage检查token，使用persist插件的存储key
  const userStoreData = localStorage.getItem('hubu-user')
  let isLoggedIn = false
  let isGuest = false
  let tokenValue = null
  let userInfo = null
  
  if (userStoreData) {
    try {
      const userData = JSON.parse(userStoreData)
      tokenValue = userData.token
      userInfo = userData.userInfo
      // 检查是否是游客模式
      isGuest = userData.token === 'guest-token' || userData.userInfo?.userType === 'guest'
      // 检查token是否存在且有效（非游客）
      isLoggedIn = !!(userData.token?.trim() && userData.token !== 'null' && userData.token !== 'undefined' && userData.token !== 'guest-token')
    } catch (error) {
      console.error('解析用户数据失败:', error)
      localStorage.removeItem('hubu-user')
    }
  }
  
  console.log('路由守卫检查:', {
    to: to.path,
    userStoreData: userStoreData ? 'exists' : 'null',
    tokenValue: tokenValue,
    isLoggedIn: isLoggedIn,
    isGuest: isGuest,
    requiresAuth: to.meta.requiresAuth,
    recommendAuth: to.meta.recommendAuth,
    adminOnly: to.meta.adminOnly,
    guest: to.meta.guest
  })
  
  // 如果访问的是访客页面（如登录、注册），且已登录，则跳转到首页
  if (to.meta.guest === true && (isLoggedIn || isGuest)) {
    console.log('已登录用户或游客访问访客页面，重定向到首页')
    return next({ name: 'Home' })
  }
  
  // 如果访问需要强制登录的页面，但未登录，则跳转到登录页
  if (to.meta.requiresAuth === true && !isLoggedIn) {
    console.log('未登录用户访问需要登录的页面，重定向到登录页')
    return next({ name: 'Login', query: { redirect: to.fullPath } })
  }
  
  // 如果访问允许游客的页面，游客和登录用户都可以访问
  if (to.meta.allowGuest === true) {
    console.log('访问公开页面，检查用户状态')
    // 如果既未登录也不是游客，必须选择登录或游客模式
    if (!isLoggedIn && !isGuest) {
      console.log('未登录用户访问公开页面，重定向到登录页')
      return next({ name: 'Login', query: { redirect: to.fullPath } })
    }
    console.log('已登录用户或游客访问公开页面，允许访问')
    return next()
  }
  
  // 检查管理员权限
  if (to.meta.adminOnly === true) {
    console.log('管理员权限检查:', {
      userInfo: userInfo,
      permissionStatus: userInfo?.permissionStatus,
      userType: userInfo?.userType
    })
    
    // 必须先登录才能检查管理员权限
    if (!isLoggedIn) {
      console.log('未登录用户访问管理页面，重定向到登录页')
      return next({ name: 'Login', query: { redirect: to.fullPath } })
    }
    
    // 使用统一的权限判断函数
    const adminStatus = userInfo && (
      (typeof userInfo.permissionStatus === 'number' && (userInfo.permissionStatus === 1 || userInfo.permissionStatus === 2)) ||
      (userInfo.userType === 'admin')
    )
    
    console.log('权限判断结果:', {
      isAdmin: adminStatus
    })
    
    if (!adminStatus) {
      console.log('非管理员用户访问管理页面，重定向到首页')
      return next({ name: 'Home' })
    }
  }
  
  console.log('路由守卫放行')
  next()
})

export default router
