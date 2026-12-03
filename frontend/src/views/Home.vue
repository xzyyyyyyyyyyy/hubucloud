<template>
  <div class="home-mobile">
    <!-- 登录推荐组件 -->
    <LoginRecommendation />
    
    <!-- 底部主题切换按钮 -->
    
    <!-- 头部信息区 -->
    <div class="top-bar-m">
      <div class="left" @click="goProfile">
        <el-avatar :size="40" :src="avatar" />
        <span class="nickname">{{ nickname }}</span>
        <span v-if="isVip" class="vip">VIP</span>
      </div>
      <div class="right">
        <el-button circle class="icon-btn" @click="goNotice">
          <el-icon><Notification /></el-icon>
        </el-button>
        <el-button circle class="icon-btn" @click="toggleTheme">
          <el-icon v-if="isDark"><Sunny /></el-icon>
          <el-icon v-else><Moon /></el-icon>
        </el-button>
      </div>
    </div>
    <!-- 搜索栏 -->
    <div class="search-bar-m">
      <el-input 
        v-model="searchText" 
        placeholder="搜索校内服务/资讯/功能" 
        prefix-icon="Search"
        @keyup.enter="handleSearch" 
        @focus="showSearchHint"
        clearable
      />
    </div>
    <!-- Banner轮播 -->
    <div class="banner-m">
      <div class="banner-container">
        <div 
          class="banner-slide"
          v-for="(slide, index) in bannerSlides" 
          :key="slide.id" 
          :class="{ active: index === currentBannerIndex }"
          :style="{ 'z-index': index === currentBannerIndex ? 1 : 0 }"
        >
          <div class="banner-content" @click="navigateTo(slide.link)">
            <img :src="slide.image" :alt="slide.title" class="banner-img-m" />
            <div class="banner-overlay">
              <h3>{{ slide.title }}</h3>
            </div>
          </div>
        </div>
        <div class="banner-indicators">
          <span 
            v-for="(slide, index) in bannerSlides"
            :key="`indicator-${slide.id}`"
            :class="['indicator', { active: index === currentBannerIndex }]"
            @click="goToBanner(index)"
          ></span>
        </div>
      </div>
    </div>
    <!-- 一级大按钮区 -->
    <div class="main-btns">
      <button class="main-btn forum-btn" @click="navigateTo('/forum')">湖大论坛</button>
      <button class="main-btn activity-btn" @click="navigateTo('/events')">热门活动</button>
    </div>
    <!-- Tab标签栏 -->
    <div class="tab-bar-m">
      <div :class="['tab-item', tabActive==='功能区'? 'active':'']" @click="tabActive='功能区'">功能区</div>
      <div :class="['tab-item', tabActive==='点餐区'? 'active':'']" @click="tabActive='点餐区'">点餐区</div>
    </div>
    <!-- Tab内容区 -->
    <div v-if="tabActive==='功能区'" class="icon-group-m">
      <div class="icon-grid">
        <FuncCard 
          v-for="f in funcList1.concat(funcList2)" 
          :key="f.title" 
          v-bind="f" 
          @click="handleFuncCardClick(f)" 
        />
      </div>
    </div>
    <div v-else class="icon-group-m">
      <div class="icon-grid">
        <FuncCard v-for="f in foodList1.concat(foodList2)" :key="f.title" v-bind="f" @click="navigateTo(f.path)" />
      </div>
    </div>
    <!-- 导航区 -->
    <div class="nav-section">
      <div class="nav-title">导航区</div>
      <div class="nav-cards">
        <div class="nav-card" v-for="nav in navList" :key="nav.title" @click="navigateTo(nav.path)">
          <NavCard v-bind="nav" />
        </div>
      </div>
    </div>
    <!-- 生活服务区 -->
    <div class="life-section">
      <div class="life-title">生活服务</div>
      <div class="life-list">
        <div class="life-item" v-for="item in lifeList" :key="item.title">
          <div class="life-item-main">
            <div class="life-item-title">{{item.title}}</div>
            <div class="life-item-desc">{{item.desc}}</div>
        </div>
          <el-button link class="life-detail-btn" @click="navigateTo(item.path)">点此查看详情</el-button>
        </div>
      </div>
    </div>
  </div>

  </template>

  <footer>

  </footer>

<script setup lang="ts">
import { useAppStore } from '@/stores'

const appStore = useAppStore()
const isDark = appStore.isDark

const toggleTheme = () => {
  appStore.toggleTheme()
}
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { Notification, Setting, Sunny, Moon } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { isAdminUser } from '@/utils/auth'
import FuncCard from '@/components/FuncCard.vue'
import NavCard from '@/components/NavCard.vue'
import LoginRecommendation from '@/components/LoginRecommendation.vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

// 用户信息相关
const userInfo = computed(() => userStore.userInfo)
const isLoggedIn = computed(() => userStore.isLoggedIn)
const avatar = computed(() => {
  // 如果未登录，显示默认头像
  if (!isLoggedIn.value) {
    return 'https://via.placeholder.com/40/007750/fff?text=H'
  }
  
  const rawUrl = userInfo.value?.avatar
  
  if (!rawUrl) {
    // 如果没有头像，使用占位图
    return 'https://via.placeholder.com/40/007750/fff?text=' + (userInfo.value?.nickname?.[0] || 'H')
  }
  
  // 如果是相对路径且以/files开头，需要加上API前缀
  if (rawUrl.startsWith('/files/')) {
    return `/api${rawUrl}`
  }
  
  return rawUrl
})
const nickname = computed(() => {
  if (!isLoggedIn.value) {
    return '点击登录'
  }
  return userInfo.value?.nickname || '用户'
})
const isVip = computed(() => userStore.isBlueCardMember)
const isAdmin = computed(() => {
  const adminStatus = isAdminUser(userInfo.value)
  console.log('Home.vue isAdmin检查:', {
    userType: userInfo.value?.userType,
    permissionStatus: userInfo.value?.permissionStatus,
    isAdmin: adminStatus,
    userInfo: userInfo.value
  })
  return adminStatus
})

// 搜索功能
const searchText = ref('')

// Tab切换
const tabActive = ref('功能区')

// PWA安装相关
const deferredPrompt = ref<any>(null)
const canInstall = ref(false)
const isInstalled = ref(false)

// 检查PWA是否已安装
const checkIfInstalled = () => {
  // 检查是否在standalone模式下运行
  if (window.matchMedia && window.matchMedia('(display-mode: standalone)').matches) {
    isInstalled.value = true
    return true
  }
  
  // 检查是否在TWA（Trusted Web Activity）模式下运行
  if (document.referrer.includes('android-app://')) {
    isInstalled.value = true
    return true
  }
  
  // 检查iOS Safari的standalone模式
  if ((window.navigator as any).standalone) {
    isInstalled.value = true
    return true
  }
  
  return false
}

// 监听PWA安装提示事件
if (typeof window !== 'undefined') {
  window.addEventListener('beforeinstallprompt', (e) => {
    console.log('收到PWA安装提示事件')
    // 阻止默认的安装提示
    e.preventDefault()
    // 保存事件，以便稍后触发
    deferredPrompt.value = e
    canInstall.value = true
    console.log('PWA可以安装')
  })
}

// Banner轮播相关
const bannerSlides = ref([
  { id: 1, title: '校园卡', image: '/images/unicom-card.jpg', link: '/card' },
  { id: 2, title: '萧云黑卡', image: '/card1.png', link: '/black-card' },
  { id: 3, title: '众诚驾校', image: '/images/driving-school-banner2.jpg', link: '/driving-school' }
])
const currentBannerIndex = ref(0)
let bannerTimer: number | null = null
const funcList1 = [
  { icon: 'school', title: '教务系统', desc: '成绩/选课/查课表', path: 'http://jwxt.hubu.edu.cn/jsxsd/' },
  { icon: 'briefcase', title: '校内兼职', desc: '校园兼职', path: '/parttime' },
  { icon: 'truck', title: '快递代拿', desc: '代拿快递', path: '/express' }
]
const funcList2 = computed(() => [
  { icon: 'vip', title: '萧云黑卡', desc: '专属权益一览', path: '/black-card' },
  { icon: 'search', title: '失物招领', desc: '寻物/寻主', path: '/lost-found' },
  { icon: 'shop', title: '跳蚤市场', desc: '二手交易', path: '/market' },
  { icon: 'book', title: 'WeLearn答案', desc: 'U校园答案', path: '/welearn' },
  { 
    icon: 'phone', 
    title: isInstalled.value ? '已安装应用' : '添加到桌面', 
    desc: isInstalled.value ? '应用已安装' : '快捷访问', 
    path: 'install-app', 
    special: true 
  }
])
const foodList1: any[] = [
  { 
    title: '校园餐厅', 
    desc: '校内各类餐厅', 
    icon: 'dish', 
    color: '#ff6b35', 
    path: '/restaurant/category/campusfood' 
  },
  { 
    title: '饮品店', 
    desc: '奶茶咖啡果汁', 
    icon: 'coffee-cup', 
    color: '#4ecdc4', 
    path: '/restaurant/category/drinks' 
  },
  { 
    title: '正餐', 
    desc: '各类正餐', 
    icon: 'food', 
    color: '#45b7d1', 
    path: '/restaurant/category/mainfood' 
  },
  { 
    title: '小食', 
    desc: '零食小点', 
    icon: 'ice-cream-round', 
    color: '#f9ca24', 
    path: '/restaurant/category/snacks' 
  }
]

const foodList2: any[] = []
const navList = [
  { title: '学车报名', subtitle: '众诚驾校', icon: 'car', color: '#007750', path: '/driving-school' },
  { title: '校园卡', subtitle: '联通校园卡', icon: 'credit-card', color: '#26a77b', path: '/card' }
]
const lifeList: any[] = [
  { 
    title: '生活用品', 
    desc: '日用品超市', 
    path: '/restaurant/category/life' 
  },
  { 
    title: '夜市小摊', 
    desc: '夜宵小食', 
    path: '/restaurant/category/nightmarket' 
  },
  { 
    title: '娱乐休闲', 
    desc: '娱乐场所', 
    path: '/restaurant/category/entertainment' 
  }
]
function goProfile() { 
  if (isLoggedIn.value) {
    router.push('/profile')
  } else {
    router.push('/login')
  }
}
function goNotice() { router.push('/announcements') }
function goAdmin() { router.push('/adminpanel') }

// 搜索相关函数
function handleSearch() {
  if (!searchText.value.trim()) return
  router.push({ path: '/search', query: { q: searchText.value } })
}

function showSearchHint() {
  if (!searchText.value.trim()) {
    // 这里可以显示搜索建议或热门搜索
    console.log('显示搜索提示')
  }
}

// Banner轮播相关函数
function goToBanner(index: number) {
  currentBannerIndex.value = index
  resetBannerTimer()
}

function nextBanner() {
  currentBannerIndex.value = (currentBannerIndex.value + 1) % bannerSlides.value.length
}

function prevBanner() {
  currentBannerIndex.value = (currentBannerIndex.value - 1 + bannerSlides.value.length) % bannerSlides.value.length
}

function startBannerTimer() {
  bannerTimer = setInterval(nextBanner, 4000) // 每4秒自动切换
}

function resetBannerTimer() {
  if (bannerTimer) {
    clearInterval(bannerTimer)
  }
  startBannerTimer()
}

// 触摸滑动支持
let touchStartX = 0
let touchEndX = 0

function handleTouchStart(e: Event) {
  const touchEvent = e as TouchEvent
  touchStartX = touchEvent.changedTouches[0].screenX
}

function handleTouchEnd(e: Event) {
  const touchEvent = e as TouchEvent
  touchEndX = touchEvent.changedTouches[0].screenX
  handleSwipe()
}

function handleSwipe() {
  if (touchEndX < touchStartX - 50) {
    nextBanner()
  } else if (touchEndX > touchStartX + 50) {
    prevBanner()
  }
  resetBannerTimer()
}

// 生命周期
onMounted(() => {
  // 启动Banner轮播
  startBannerTimer()
  // 添加触摸事件监听
  const bannerContainer = document.querySelector('.banner-container')
  if (bannerContainer) {
    bannerContainer.addEventListener('touchstart', handleTouchStart)
    bannerContainer.addEventListener('touchend', handleTouchEnd)
  }
  
  // 检查PWA安装状态
  checkPWAInstallStatus()
})

onUnmounted(() => {
  if (bannerTimer) {
    clearInterval(bannerTimer)
  }
  // 移除触摸事件监听
  const bannerContainer = document.querySelector('.banner-container')
  if (bannerContainer) {
    bannerContainer.removeEventListener('touchstart', handleTouchStart)
    bannerContainer.removeEventListener('touchend', handleTouchEnd)
  }
  
  // 清理PWA事件监听
  window.removeEventListener('beforeinstallprompt', () => {})
  window.removeEventListener('appinstalled', () => {})
})

// 检查PWA安装状态
function checkPWAInstallStatus() {
  // 检查是否已经在PWA模式下运行
  isInstalled.value = checkIfInstalled()
  
  if (isInstalled.value) {
    console.log('应用已安装并以PWA模式运行')
  } else {
    console.log('应用未安装，显示安装选项')
  }
  
  // 监听应用安装完成事件
  if (typeof window !== 'undefined') {
    window.addEventListener('appinstalled', () => {
      console.log('PWA安装完成事件触发')
      ElMessage.success('湖大萧云已成功安装到桌面！')
      isInstalled.value = true
      canInstall.value = false
      deferredPrompt.value = null
    })
    
    // 监听visibilitychange事件，检查是否从桌面图标启动
    document.addEventListener('visibilitychange', () => {
      if (!document.hidden) {
        // 页面变为可见时重新检查安装状态
        const wasInstalled = isInstalled.value
        isInstalled.value = checkIfInstalled()
        
        if (!wasInstalled && isInstalled.value) {
          console.log('检测到从桌面图标启动')
        }
      }
    })
  }
}

function navigateTo(path: string) {
  if (path.startsWith('http')) window.open(path, '_blank')
  else router.push(path)
}

// 处理功能卡片点击
function handleFuncCardClick(funcItem: any) {
  if (funcItem.special && funcItem.path === 'install-app') {
    installApp()
  } else {
    navigateTo(funcItem.path)
  }
}

// PWA安装应用到桌面
async function installApp() {
  try {
    console.log('尝试安装PWA应用')
    
    // 检查是否已经安装
    if (isInstalled.value) {
      ElMessage.info('应用已经安装到桌面了')
      return
    }

    // 检查是否支持安装
    if (!canInstall.value || !deferredPrompt.value) {
      console.log('没有安装提示或不支持安装，显示手动安装说明')
      showInstallInstructions()
      return
    }

    console.log('显示安装提示')
    // 显示安装提示
    const result = await deferredPrompt.value.prompt()
    console.log('安装提示结果:', result)

    // 等待用户响应
    const choiceResult = await deferredPrompt.value.userChoice
    console.log('用户选择:', choiceResult)

    if (choiceResult.outcome === 'accepted') {
      ElMessage.success('应用安装成功！请在桌面查找"萧云"图标')
      isInstalled.value = true
    } else {
      ElMessage.info('您取消了安装，可以随时通过浏览器菜单安装')
    }

    // 清除保存的事件
    deferredPrompt.value = null
    canInstall.value = false

  } catch (error) {
    console.error('安装过程出错:', error)
    showInstallInstructions()
  }
}

// 显示手动安装说明
function showInstallInstructions() {
  const userAgent = navigator.userAgent.toLowerCase()
  let instructions = ''
  let title = '安装应用到桌面'

  if (userAgent.includes('chrome') && !userAgent.includes('edg')) {
    instructions = '1. 点击地址栏右侧的"安装"图标\n2. 或点击菜单 ⋮ → "安装湖大萧云"\n3. 在弹出窗口中点击"安装"'
    title = 'Chrome浏览器安装指引'
  } else if (userAgent.includes('safari') && userAgent.includes('mobile')) {
    instructions = '1. 点击底部分享按钮 📤\n2. 向下滑动找到"添加到主屏幕"\n3. 点击"添加"完成安装'
    title = 'iPhone Safari安装指引'
  } else if (userAgent.includes('firefox')) {
    instructions = '1. 点击地址栏右侧的"安装"图标\n2. 或点击菜单 ☰ → "安装此站点为应用"\n3. 在弹出窗口中点击"安装"'
    title = 'Firefox浏览器安装指引'
  } else if (userAgent.includes('edg')) {
    instructions = '1. 点击地址栏右侧的"安装"图标\n2. 或点击菜单 ⋯ → "应用" → "安装此站点为应用"\n3. 在弹出窗口中点击"安装"'
    title = 'Edge浏览器安装指引'
  } else if (userAgent.includes('android')) {
    instructions = '1. 点击浏览器菜单\n2. 查找"添加到主屏幕"或"安装应用"选项\n3. 按照提示完成安装'
    title = 'Android安装指引'
  } else {
    instructions = '请在浏览器菜单中查找"安装应用"、"添加到主屏幕"或"安装到桌面"等选项'
    title = '通用安装指引'
  }

  ElMessage({
    message: `${title}\n\n${instructions}\n\n安装后可以像原生应用一样使用萧云！`,
    type: 'info',
    duration: 12000,
    showClose: true,
    dangerouslyUseHTMLString: false
  })
}
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.home-mobile {
  background: var(--background-color);
  min-height: 100vh;
  font-size: 15px;
  width: 100vw;
  margin: 0;
  padding: 0;
  
  @include mobile {
    font-size: 14px;
  }
  
  @include tablet {
    font-size: 16px;
  }
  
  @include desktop {
    font-size: 16px;
  }
}

.top-bar-m {
  position: sticky;
  top: 0;
  z-index: 1000;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0 0 0;
  background: var(--card-bg);
  
  @include mobile {
    padding: 12px $spacing-md 0 $spacing-md;
  }
  
  @include tablet {
    padding: 16px 0 0 0;
    background: var(--background-color);
  }
  
  @include desktop {
    padding: 16px 0 0 0;
    background: var(--background-color);
  }
  
  .left {
    display: flex;
    align-items: center;
    gap: 10px;
    cursor: pointer;
  }
  
  .nickname {
    color: var(--el-color-primary);
    font-weight: 600;
  }
  
  .vip {
    background: var(--el-color-primary);
    color: #fff;
    font-size: 12px;
    padding: 2px 8px;
    border-radius: 8px;
    margin-left: 4px;
    font-weight: 600;
  }
  
  .right {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}

.icon-btn {
  background: var(--background-color);
  color: var(--el-color-primary);
  border: none;
  box-shadow: none;
  transition: all 0.2s ease;
  
  &:hover {
    background: var(--accent-color);
    color: var(--el-color-primary-dark-2);
  }
  
  &.admin-btn {
    background: var(--el-color-warning-light-9);
    color: var(--el-color-warning);
    
    &:hover {
      background: var(--el-color-warning-light-8);
      color: var(--el-color-warning-dark-2);
    }
  }
}

.search-bar-m {
  width: 100%;
  max-width: 600px;
  margin: 0 auto;
  padding: 10px;
  border-radius: 20px;
  background-color: var(--el-bg-color);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  }
  position: sticky;
  top: 0;
  z-index: 10;
}

.banner-m {
  width: 100%;
  padding: 10px 0;
  margin: 0 auto;
  overflow: hidden;

  @include mobile {
    padding: 10px $spacing-md;
  }

  @include tablet {
    max-width: 800px;
    padding: 20px 0;
  }

  @include desktop {
    max-width: 1200px;
    padding: 20px 0;
  }
  background: var(--card-bg);
}

.banner-container {
  position: relative;
  height: 200px;
  border-radius: 12px;
  overflow: hidden;
  background: #f5f5f5;
  
  @include tablet {
    height: 420px;
  }
  
  @include desktop {
    height: 600px;
  }
}

.banner-slide {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
  transition: opacity 0.5s ease;
  cursor: pointer;
  
  &.active {
    opacity: 1;
  }
}

.banner-img-m {
  width: 100%;
  height: 100%;
  object-fit: contain;
  object-position: center;
}

.banner-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.6));
  color: white;
  padding: 20px;
  
  h3 {
    margin: 0;
    font-size: 16px;
    font-weight: 600;
    
    @include tablet {
      font-size: 18px;
    }
    
    @include desktop {
      font-size: 20px;
    }
  }
}

.banner-indicators {
  position: absolute;
  bottom: 10px;
  right: 20px;
  display: flex;
  gap: 8px;
  
  .indicator {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.5);
    cursor: pointer;
    transition: background 0.3s ease;
    
    &.active {
      background: white;
    }
  }
}

.main-btns {
  display: flex;
  gap: 12px;
  padding: 12px 0 0 0;
  
  @include mobile {
    padding: 12px $spacing-md 0 $spacing-md;
  }
  
  @include tablet {
    gap: 18px;
    padding: 18px 0 0 0;
  }
  
  @include desktop {
    gap: 24px;
    padding: 24px 0 0 0;
  }
}

.main-btn {
  flex: 1;
  padding: 16px 0;
  border-radius: 12px;
  font-size: 18px;
  font-weight: 700;
  border: none;
  color: #fff;
  background: var(--el-color-primary) !important;
  transition: all 0.2s ease;
  cursor: pointer;
  
  @include mobile {
    font-size: 16px;
    padding: 12px 0;
  }
  
  &.activity-btn {
    background: var(--el-color-primary-light-3) !important;
  }
  
  &:hover {
    opacity: 0.9;
    transform: translateY(-1px);
  }
  
  &:active {
    opacity: 0.85;
  }
}

.tab-bar-m {
  display: flex;
  background: var(--card-bg);
  margin: 16px 0 0 0;
  border-bottom: 1px solid var(--border-color);
  
  .tab-item {
    flex: 1;
    text-align: center;
    padding: 12px 0;
    font-size: 16px;
    color: var(--text-color-secondary);
    cursor: pointer;
    font-weight: 600;
    border-bottom: 2px solid transparent;
    transition: all 0.2s ease;
    
    &.active {
      color: var(--el-color-primary);
      border-bottom: 2.5px solid var(--el-color-primary);
      background: var(--accent-color);
    }
  }
}

.icon-group-m {
  background: var(--card-bg);
  padding: 12px 0 0 0;
}

.icon-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px 12px;
  padding: 0 0 8px 0;
  
  @include mobile {
    padding: 0 $spacing-md 8px $spacing-md;
  }
  
  @include tablet {
    grid-template-columns: repeat(3, 1fr);
    gap: 14px 16px;
    padding: 0 0 12px 0;
  }
  
  @include desktop {
    grid-template-columns: repeat(4, 1fr);
    gap: 18px 20px;
    padding: 0 0 16px 0;
  }
}

.nav-section {
  margin: 18px 0 0 0;
  background: var(--card-bg);
  padding: 12px 0 0 0;
  
  .nav-title {
    font-size: 16px;
    font-weight: 700;
    color: var(--el-color-primary);
    padding: 0 0 8px 0;
    
    @include mobile {
      padding: 0 $spacing-md 8px $spacing-md;
    }
  }
  
  .nav-cards {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
    padding: 0 0 12px 0;
    
    @include mobile {
      padding: 0 $spacing-md 12px $spacing-md;
    }
    
    @include desktop {
      padding: 0 0 16px 0;
      gap: 18px;
    }
  }
  
  .nav-card {
    cursor: pointer;
    display: flex;
    align-items: stretch;
  }
}

.life-section {
  margin: 18px 0 0 0;
  background: var(--card-bg);
  padding: 12px 0 0 0;
  
  .life-title {
    font-size: 16px;
    font-weight: 700;
    color: var(--el-color-primary);
    padding: 0 0 8px 0;
    
    @include mobile {
      padding: 0 $spacing-md 8px $spacing-md;
    }
  }
  
  .life-list {
    display: flex;
    flex-direction: column;
    gap: 10px;
    padding: 0 0 12px 0;
    
    @include mobile {
      padding: 0 $spacing-md 12px $spacing-md;
    }
    
    @include desktop {
      padding: 0 0 16px 0;
      gap: 14px;
    }
  }
  
  .life-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    background: var(--background-color);
    border-radius: 10px;
    padding: 10px 12px;
    
    .life-item-main {
      display: flex;
      flex-direction: column;
      gap: 2px;
    }
    
    .life-item-title {
      font-size: 15px;
      font-weight: 600;
      color: var(--el-color-primary);
    }
    
    .life-item-desc {
      font-size: 13px;
      color: var(--text-color-secondary);
    }
    
    .life-detail-btn {
      color: var(--el-color-primary);
      font-size: 13px;
      font-weight: 600;
      padding: 0 6px;
    }
  }
}
  /* 底部主题切换按钮样式 */
  .theme-toggle-footer {
    position: fixed;
    bottom: 20px;
    right: 20px;
    z-index: 100;
    background: var(--el-color-primary-light-9);
    border-radius: 20px;
    padding: 8px 12px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    
    .theme-toggle-btn {
      color: var(--el-color-primary);
      font-size: 14px;
      font-weight: 500;
      padding: 0 8px;
    }
  }
</style>
