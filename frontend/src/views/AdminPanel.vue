<template>
  <div class="admin-panel">
    <!-- 页面头部 -->
    <div class="panel-header">
      <h1>湖大萧云管理中心</h1>
      <p>统一管理平台 - 用户认证、兼职发布、商铺管理</p>
    </div>

    <!-- 导航标签页 -->
    <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="admin-tabs">
      <!-- 概览面板 -->
      <el-tab-pane label="数据概览" name="overview">
        <div class="overview-content">
          <!-- 统计卡片行1 - 用户相关 -->
          <el-row :gutter="20" class="stats-row">
            <el-col :span="6">
              <el-card class="stats-card users">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.totalUsers || 0 }}</div>
                  <div class="stats-label">总用户数</div>
                </div>
                <el-icon class="stats-icon"><User /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card students">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.totalStudents || 0 }}</div>
                  <div class="stats-label">学生用户</div>
                </div>
                <el-icon class="stats-icon"><UserFilled /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card blue-cards">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.totalBlueCardUsers || 0 }}</div>
                  <div class="stats-label">黑卡用户</div>
                </div>
                <el-icon class="stats-icon"><CreditCard /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card pending">
                <div class="stats-content">
                  <div class="stats-number">{{ pendingAuthTotal }}</div>
                  <div class="stats-label">待审核</div>
                </div>
                <el-icon class="stats-icon"><Clock /></el-icon>
              </el-card>
            </el-col>
          </el-row>

          <!-- 统计卡片行2 - 兼职相关 -->
          <el-row :gutter="20" class="stats-row">
            <el-col :span="6">
              <el-card class="stats-card jobs">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.totalJobs || 0 }}</div>
                  <div class="stats-label">总兼职数</div>
                </div>
                <el-icon class="stats-icon"><Briefcase /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card active-jobs">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.activeJobs || 0 }}</div>
                  <div class="stats-label">招聘中</div>
                </div>
                <el-icon class="stats-icon"><Check /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card applications">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.totalApplications || 0 }}</div>
                  <div class="stats-label">总申请数</div>
                </div>
                <el-icon class="stats-icon"><Document /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card pending-jobs">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.pendingJobs || 0 }}</div>
                  <div class="stats-label">待审核兼职</div>
                </div>
                <el-icon class="stats-icon"><Warning /></el-icon>
              </el-card>
            </el-col>
          </el-row>

          <!-- 统计卡片行3 - 商铺相关 -->
          <el-row :gutter="20" class="stats-row">
            <el-col :span="6">
              <el-card class="stats-card restaurants">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.totalRestaurants || 0 }}</div>
                  <div class="stats-label">总商铺数</div>
                </div>
                <el-icon class="stats-icon"><Shop /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card active-restaurants">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.activeRestaurants || 0 }}</div>
                  <div class="stats-label">营业中</div>
                </div>
                <el-icon class="stats-icon"><CircleCheck /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card categories">
                <div class="stats-content">
                  <div class="stats-number">{{ Object.keys(overviewStats.restaurantCategories || {}).length }}</div>
                  <div class="stats-label">商铺分类</div>
                </div>
                <el-icon class="stats-icon"><Menu /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card reviews">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.totalReviews || 0 }}</div>
                  <div class="stats-label">用户评价</div>
                </div>
                <el-icon class="stats-icon"><Star /></el-icon>
              </el-card>
            </el-col>
          </el-row>

          <!-- 统计卡片行4 - 活动相关 -->
          <el-row :gutter="20" class="stats-row">
            <el-col :span="6">
              <el-card class="stats-card activities">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.totalActivities || 0 }}</div>
                  <div class="stats-label">总活动数</div>
                </div>
                <el-icon class="stats-icon"><Calendar /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card published-activities">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.publishedActivities || 0 }}</div>
                  <div class="stats-label">已发布</div>
                </div>
                <el-icon class="stats-icon"><CircleCheck /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card draft-activities">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.draftActivities || 0 }}</div>
                  <div class="stats-label">草稿</div>
                </div>
                <el-icon class="stats-icon"><Document /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card featured-activities">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.featuredActivities || 0 }}</div>
                  <div class="stats-label">精选活动</div>
                </div>
                <el-icon class="stats-icon"><Star /></el-icon>
              </el-card>
            </el-col>
          </el-row>

          <!-- 统计卡片行5 - 公告相关 -->
          <el-row :gutter="20" class="stats-row">
            <el-col :span="6">
              <el-card class="stats-card announcements">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.totalAnnouncements || 0 }}</div>
                  <div class="stats-label">总公告数</div>
                </div>
                <el-icon class="stats-icon"><Bell /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card published-announcements">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.publishedAnnouncements || 0 }}</div>
                  <div class="stats-label">已发布</div>
                </div>
                <el-icon class="stats-icon"><CircleCheck /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card draft-announcements">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.draftAnnouncements || 0 }}</div>
                  <div class="stats-label">草稿</div>
                </div>
                <el-icon class="stats-icon"><Document /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card popup-announcements">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.popupAnnouncements || 0 }}</div>
                  <div class="stats-label">弹窗公告</div>
                </div>
                <el-icon class="stats-icon"><Warning /></el-icon>
              </el-card>
            </el-col>
          </el-row>

          <!-- 统计卡片行6 - 跳蚤市场相关 -->
          <el-row :gutter="20" class="stats-row">
            <el-col :span="6">
              <el-card class="stats-card market-items">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.totalMarketItems || 0 }}</div>
                  <div class="stats-label">总商品数</div>
                </div>
                <el-icon class="stats-icon"><Shop /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card active-market">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.activeMarketItems || 0 }}</div>
                  <div class="stats-label">在售中</div>
                </div>
                <el-icon class="stats-icon"><CircleCheck /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card offline-market">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.offlineMarketItems || 0 }}</div>
                  <div class="stats-label">已下架</div>
                </div>
                <el-icon class="stats-icon"><Warning /></el-icon>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stats-card sold-market">
                <div class="stats-content">
                  <div class="stats-number">{{ overviewStats.soldMarketItems || 0 }}</div>
                  <div class="stats-label">已售出</div>
                </div>
                <el-icon class="stats-icon"><Check /></el-icon>
              </el-card>
            </el-col>
          </el-row>
          <div class="quick-actions">
            <h3>快捷操作</h3>
            <el-row :gutter="15">
              <el-col :span="6">
                <el-card class="action-card" @click="activeTab = 'users'">
                  <div class="action-content">
                    <el-icon class="action-icon"><User /></el-icon>
                    <div class="action-text">
                      <div class="action-title">用户管理</div>
                      <div class="action-desc">管理所有用户账户</div>
                      <div class="action-badge">{{ overviewStats.totalUsers || 0 }} 个用户</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="action-card" @click="activeTab = 'auth'">
                  <div class="action-content">
                    <el-icon class="action-icon"><DocumentChecked /></el-icon>
                    <div class="action-text">
                      <div class="action-title">认证审核</div>
                      <div class="action-desc">审核学生和黑卡认证申请</div>
                      <div class="action-badge" v-if="pendingAuthTotal > 0">{{ pendingAuthTotal }} 条待处理</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="action-card" @click="activeTab = 'jobs'">
                  <div class="action-content">
                    <el-icon class="action-icon"><Briefcase /></el-icon>
                    <div class="action-text">
                      <div class="action-title">兼职管理</div>
                      <div class="action-desc">管理兼职发布和申请</div>
                      <div class="action-badge" v-if="overviewStats.pendingJobs > 0">{{ overviewStats.pendingJobs }} 条待审核</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="action-card" @click="activeTab = 'restaurants'">
                  <div class="action-content">
                    <el-icon class="action-icon"><Shop /></el-icon>
                    <div class="action-text">
                      <div class="action-title">商铺管理</div>
                      <div class="action-desc">管理餐厅和商铺信息</div>
                      <div class="action-badge">{{ overviewStats.totalRestaurants || 0 }} 家商铺</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="action-card" @click="activeTab = 'activities'">
                  <div class="action-content">
                    <el-icon class="action-icon"><Calendar /></el-icon>
                    <div class="action-text">
                      <div class="action-title">活动管理</div>
                      <div class="action-desc">管理校园活动发布</div>
                      <div class="action-badge">{{ overviewStats.totalActivities || 0 }} 个活动</div>
                      <div class="action-badge" v-if="overviewStats.draftActivities > 0" style="margin-left: 5px;">{{ overviewStats.draftActivities }} 草稿</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="action-card" @click="activeTab = 'announcements'">
                  <div class="action-content">
                    <el-icon class="action-icon"><Bell /></el-icon>
                    <div class="action-text">
                      <div class="action-title">公告管理</div>
                      <div class="action-desc">管理系统公告发布</div>
                      <div class="action-badge">{{ overviewStats.totalAnnouncements || 0 }} 条公告</div>
                      <div class="action-badge" v-if="overviewStats.draftAnnouncements > 0" style="margin-left: 5px;">{{ overviewStats.draftAnnouncements }} 草稿</div>
                      <div class="action-badge" v-if="overviewStats.popupAnnouncements > 0" style="margin-left: 5px; background: #e67e22;">{{ overviewStats.popupAnnouncements }} 弹窗</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
            <el-row :gutter="15" style="margin-top: 15px;">
              <el-col :span="6">
                <el-card class="action-card" @click="activeTab = 'lostfound'">
                  <div class="action-content">
                    <el-icon class="action-icon"><Search /></el-icon>
                    <div class="action-text">
                      <div class="action-title">失物招领管理</div>
                      <div class="action-desc">管理失物招领信息</div>
                      <div class="action-badge">{{ overviewStats.totalLostFound || 0 }} 条记录</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="action-card" @click="activeTab = 'market'">
                  <div class="action-content">
                    <el-icon class="action-icon"><Shop /></el-icon>
                    <div class="action-text">
                      <div class="action-title">跳蚤市场管理</div>
                      <div class="action-desc">管理二手商品交易</div>
                      <div class="action-badge">{{ overviewStats.totalMarketItems || 0 }} 个商品</div>
                      <div class="action-badge" v-if="overviewStats.activeMarketItems > 0" style="margin-left: 5px;">{{ overviewStats.activeMarketItems }} 在售</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>
        </div>
      </el-tab-pane>

      <!-- 用户管理 -->
      <el-tab-pane label="用户管理" name="users">
        <UserManagement />
      </el-tab-pane>

      <!-- 认证审核 -->
      <el-tab-pane label="认证审核" name="auth">
        <AuthManagement />
      </el-tab-pane>

      <!-- 兼职管理 -->
      <el-tab-pane label="兼职管理" name="jobs">
        <JobManagement />
      </el-tab-pane>

      <!-- 商铺管理 -->
      <el-tab-pane label="商铺管理" name="restaurants">
        <RestaurantManagement />
      </el-tab-pane>

      <!-- 活动管理 -->
      <el-tab-pane label="活动管理" name="activities">
        <ActivityManagement />
      </el-tab-pane>

      <!-- 公告管理 -->
      <el-tab-pane label="公告管理" name="announcements">
        <AnnouncementManagement />
      </el-tab-pane>

      <!-- 失物招领管理 -->
      <el-tab-pane label="失物招领管理" name="lostfound">
        <LostFoundManagement />
      </el-tab-pane>

      <!-- 跳蚤市场管理 -->
      <el-tab-pane label="跳蚤市场管理" name="market">
        <MarketManagement />
      </el-tab-pane>

      <!-- 系统工具 -->
      <el-tab-pane label="系统工具" name="system">
        <div class="system-tools">
          <el-card header="缓存管理">
            <div class="tool-section">
              <p>管理应用缓存，解决数据更新问题</p>
              <div class="tool-buttons">
                <el-button type="warning" @click="clearAllCaches" :loading="cacheLoading">
                  <el-icon><Delete /></el-icon>
                  清除所有缓存
                </el-button>
                <el-button type="danger" @click="unregisterSW" :loading="swLoading">
                  <el-icon><RefreshRight /></el-icon>
                  重置Service Worker
                </el-button>
                <el-button type="primary" @click="forceRefresh" :loading="refreshLoading">
                  <el-icon><Refresh /></el-icon>
                  强制刷新应用
                </el-button>
              </div>
            </div>
          </el-card>

          <el-card header="开发工具" v-if="isDev">
            <div class="tool-section">
              <p>开发环境调试工具</p>
              <div class="tool-buttons">
                <el-button @click="debugCache">
                  <el-icon><View /></el-icon>
                  查看缓存信息
                </el-button>
                <el-button @click="updateSW">
                  <el-icon><Upload /></el-icon>
                  更新Service Worker
                </el-button>
              </div>
            </div>
          </el-card>

          <el-card header="缓存状态">
            <div class="cache-status">
              <el-descriptions border :column="2">
                <el-descriptions-item label="Service Worker">
                  <el-tag :type="swStatus.active ? 'success' : 'danger'">
                    {{ swStatus.active ? '活跃' : '未激活' }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="缓存数量">
                  {{ cacheStatus.count }}
                </el-descriptions-item>
                <el-descriptions-item label="localStorage">
                  {{ localStorageSize }}
                </el-descriptions-item>
                <el-descriptions-item label="sessionStorage">
                  {{ sessionStorageSize }}
                </el-descriptions-item>
              </el-descriptions>
            </div>
          </el-card>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  User, UserFilled, CreditCard, Clock, Briefcase, Check, Document, Warning,
  Shop, CircleCheck, Menu, Star, DocumentChecked, Calendar, Bell, Search,
  Delete, RefreshRight, Refresh, View, Upload
} from '@element-plus/icons-vue'

// 引入缓存管理工具
import {
  clearAllCaches as utilClearAllCaches,
  unregisterServiceWorker,
  forceRefreshApp,
  isServiceWorkerActive,
  updateServiceWorker,
  debugCache as utilDebugCache
} from '@/utils/cache'

// 引入子组件
import UserManagement from '@/components/admin/UserManagement.vue'
import AuthManagement from '@/components/admin/UserAuthManagement.vue'
import JobManagement from '@/components/admin/JobManagement.vue'
import RestaurantManagement from '@/components/admin/RestaurantManagement.vue'
import ActivityManagement from '@/components/admin/ActivityManagement.vue'
import AnnouncementManagement from '@/components/admin/AnnouncementManagement.vue'
import LostFoundManagement from '@/components/admin/LostFoundManagement.vue'
import MarketManagement from '@/components/admin/MarketManagement.vue'

// 引入API
import { userApi, authApi } from '@/api/user'
import { getJobStatistics } from '@/api/job'
import { activityAdminApi } from '@/api/activity'
import { announcementAdminApi } from '@/api/announcement'
import { getLostFoundList } from '@/api/lostfound'
import { getFleaItemList } from '@/api/market'
import { getRestaurantStatistics } from '@/api/food'

// 响应式数据
const activeTab = ref('overview')

// 缓存管理相关状态
const cacheLoading = ref(false)
const swLoading = ref(false)
const refreshLoading = ref(false)
const isDev = import.meta.env.DEV

// 缓存状态监控
const swStatus = reactive({
  active: false
})

const cacheStatus = reactive({
  count: 0
})

const localStorageSize = computed(() => {
  try {
    return Object.keys(localStorage).length + ' 项'
  } catch {
    return '无法访问'
  }
})

const sessionStorageSize = computed(() => {
  try {
    return Object.keys(sessionStorage).length + ' 项'
  } catch {
    return '无法访问'
  }
})

// 概览统计数据
const overviewStats = reactive({
  // 用户相关
  totalUsers: 0,
  totalStudents: 0,
  totalBlueCardUsers: 0,
  pendingStudentAuth: 0,
  pendingBlueCardAuth: 0,
  
  // 兼职相关
  totalJobs: 0,
  activeJobs: 0,
  totalApplications: 0,
  pendingJobs: 0,
  
  // 商铺相关
  totalRestaurants: 0,
  activeRestaurants: 0,
  restaurantCategories: {},
  totalReviews: 0,
  
  // 活动相关
  totalActivities: 0,
  publishedActivities: 0,
  draftActivities: 0,
  featuredActivities: 0,
  
  // 公告相关
  totalAnnouncements: 0,
  publishedAnnouncements: 0,
  draftAnnouncements: 0,
  popupAnnouncements: 0,
  
  // 失物招领相关
  totalLostFound: 0,
  
  // 跳蚤市场相关
  totalMarketItems: 0,
  activeMarketItems: 0,
  offlineMarketItems: 0,
  soldMarketItems: 0
})

// 计算属性
const pendingAuthTotal = computed(() => {
  return (overviewStats.pendingStudentAuth || 0) + (overviewStats.pendingBlueCardAuth || 0)
})

// 方法
// 缓存管理方法
const clearAllCaches = async () => {
  cacheLoading.value = true
  try {
    await utilClearAllCaches()
    ElMessage.success('缓存清除成功')
    await updateCacheStatus()
  } catch (error) {
    console.error('清除缓存失败:', error)
    ElMessage.error('清除缓存失败: ' + error.message)
  } finally {
    cacheLoading.value = false
  }
}

const unregisterSW = async () => {
  swLoading.value = true
  try {
    await unregisterServiceWorker()
    ElMessage.success('Service Worker 已重置')
    await updateCacheStatus()
  } catch (error) {
    console.error('重置Service Worker失败:', error)
    ElMessage.error('重置失败: ' + error.message)
  } finally {
    swLoading.value = false
  }
}

const forceRefresh = async () => {
  refreshLoading.value = true
  try {
    ElMessage.info('正在强制刷新应用...')
    await forceRefreshApp()
  } catch (error) {
    console.error('强制刷新失败:', error)
    ElMessage.error('刷新失败: ' + error.message)
    refreshLoading.value = false
  }
}

const debugCache = async () => {
  try {
    await utilDebugCache()
    ElMessage.success('缓存信息已输出到控制台')
  } catch (error) {
    console.error('调试缓存失败:', error)
    ElMessage.error('调试失败: ' + error.message)
  }
}

const updateSW = async () => {
  try {
    await updateServiceWorker()
    ElMessage.success('Service Worker 更新检查完成')
    await updateCacheStatus()
  } catch (error) {
    console.error('更新Service Worker失败:', error)
    ElMessage.error('更新失败: ' + error.message)
  }
}

// 更新缓存状态
const updateCacheStatus = async () => {
  try {
    // 检查Service Worker状态
    swStatus.active = isServiceWorkerActive()
    
    // 检查缓存数量
    if ('caches' in window) {
      const cacheNames = await caches.keys()
      cacheStatus.count = cacheNames.length
    }
  } catch (error) {
    console.error('更新缓存状态失败:', error)
  }
}

const fetchOverviewStats = async () => {
  try {
    // 获取用户统计
    const userStatsResponse = await userApi.getUserStatistics()
    overviewStats.totalUsers = userStatsResponse.data.totalUsers
    overviewStats.totalStudents = userStatsResponse.data.totalStudents
    overviewStats.totalBlueCardUsers = userStatsResponse.data.totalBlueCardUsers
    
    // 获取认证审核统计
    try {
      const authStatsResponse = await authApi.getReviewStatistics()
      overviewStats.pendingStudentAuth = authStatsResponse.data.pending || 0
      overviewStats.pendingBlueCardAuth = 0 // 暂时设为0，如果需要可以分类统计
    } catch (authError) {
      console.warn('获取认证统计失败:', authError)
      overviewStats.pendingStudentAuth = 0
      overviewStats.pendingBlueCardAuth = 0
    }
    
    // 获取商铺统计
    try {
      const restaurantStatsResponse = await getRestaurantStatistics()
      overviewStats.totalRestaurants = restaurantStatsResponse.data.total || 0
      overviewStats.activeRestaurants = restaurantStatsResponse.data.active || 0
      overviewStats.restaurantCategories = restaurantStatsResponse.data.categories || {}
      overviewStats.totalReviews = restaurantStatsResponse.data.totalReviews || 0
    } catch (restaurantError) {
      console.warn('获取商铺统计失败:', restaurantError)
      overviewStats.totalRestaurants = 0
      overviewStats.activeRestaurants = 0
      overviewStats.restaurantCategories = {}
      overviewStats.totalReviews = 0
    }
    
    // 获取兼职统计
    try {
      const jobStatsResponse = await getJobStatistics()
      overviewStats.totalJobs = jobStatsResponse.data.totalJobs || 0
      overviewStats.activeJobs = jobStatsResponse.data.activeJobs || 0
      overviewStats.pendingJobs = jobStatsResponse.data.pendingJobs || 0
      overviewStats.totalApplications = jobStatsResponse.data.totalApplications || 0
    } catch (jobError) {
      console.warn('获取兼职统计失败:', jobError)
      // 如果兼职API失败，使用合理的默认值
      overviewStats.totalJobs = 0
      overviewStats.activeJobs = 0
      overviewStats.totalApplications = 0
      overviewStats.pendingJobs = 0
    }
    
    // 获取活动统计
    try {
      const activityStatsResponse = await activityAdminApi.getAdminStatistics()
      overviewStats.totalActivities = activityStatsResponse.data.totalCount || 0
      overviewStats.publishedActivities = activityStatsResponse.data.publishedCount || 0
      overviewStats.draftActivities = activityStatsResponse.data.draftCount || 0
      overviewStats.featuredActivities = activityStatsResponse.data.featuredCount || 0
    } catch (activityError) {
      console.warn('获取活动统计失败:', activityError)
      overviewStats.totalActivities = 0
      overviewStats.publishedActivities = 0
      overviewStats.draftActivities = 0
      overviewStats.featuredActivities = 0
    }
    
    // 获取公告统计
    try {
      const announcementStatsResponse = await announcementAdminApi.getStatistics()
      overviewStats.totalAnnouncements = announcementStatsResponse.data.total || 0
      overviewStats.publishedAnnouncements = announcementStatsResponse.data.published || 0
      overviewStats.draftAnnouncements = announcementStatsResponse.data.drafts || 0
      overviewStats.popupAnnouncements = announcementStatsResponse.data.popup || 0
    } catch (announcementError) {
      console.warn('获取公告统计失败:', announcementError)
      overviewStats.totalAnnouncements = 0
      overviewStats.publishedAnnouncements = 0
      overviewStats.draftAnnouncements = 0
      overviewStats.popupAnnouncements = 0
    }
    
    // 获取失物招领统计
    try {
      const lostFoundStatsResponse = await getLostFoundList({ current: 1, size: 1 })
      overviewStats.totalLostFound = lostFoundStatsResponse.data.total || 0
    } catch (lostFoundError) {
      console.warn('获取失物招领统计失败:', lostFoundError)
      overviewStats.totalLostFound = 0
    }
    
    // 获取跳蚤市场统计
    try {
      const marketStatsResponse = await getFleaItemList({ current: 1, size: 100 }) // 获取足够多的数据用于统计
      const marketItems = marketStatsResponse.data.content || []
      overviewStats.totalMarketItems = marketStatsResponse.data.totalElements || 0
      overviewStats.activeMarketItems = marketItems.filter(item => item.status === 1).length
      overviewStats.offlineMarketItems = marketItems.filter(item => item.status === 0).length
      overviewStats.soldMarketItems = marketItems.filter(item => item.status === 3).length
    } catch (marketError) {
      console.warn('获取跳蚤市场统计失败:', marketError)
      overviewStats.totalMarketItems = 0
      overviewStats.activeMarketItems = 0
      overviewStats.offlineMarketItems = 0
      overviewStats.soldMarketItems = 0
    }
  } catch (error) {
    console.error('获取概览统计失败:', error)
    ElMessage.error('获取统计数据失败')
  }
}

const handleTabChange = (tabName) => {
  console.log('切换到标签:', tabName)
}

// 生命周期
onMounted(() => {
  fetchOverviewStats()
  updateCacheStatus()
})
</script>

<style scoped>
.admin-panel {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.panel-header {
  margin-bottom: 30px;
  text-align: center;
}

.panel-header h1 {
  color: #2c3e50;
  margin: 0 0 8px 0;
  font-size: 32px;
  font-weight: 600;
}

.panel-header p {
  color: #7f8c8d;
  margin: 0;
  font-size: 18px;
}

/* 标签页样式 */
.admin-tabs {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
  padding: 20px;
}

/* 统计卡片样式 */
.stats-row {
  margin-bottom: 20px;
}

.stats-card {
  position: relative;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  height: 120px;
}

.stats-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(0,0,0,0.15);
}

.stats-content {
  position: relative;
  z-index: 2;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.stats-number {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 5px;
}

.stats-label {
  font-size: 14px;
  opacity: 0.8;
}

.stats-icon {
  position: absolute;
  right: 15px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 35px;
  opacity: 0.3;
}

/* 不同类型统计卡片的颜色 */
.stats-card.users .stats-number { color: #3498db; }
.stats-card.users .stats-icon { color: #3498db; }

.stats-card.students .stats-number { color: #2ecc71; }
.stats-card.students .stats-icon { color: #2ecc71; }

.stats-card.blue-cards .stats-number { color: #9b59b6; }
.stats-card.blue-cards .stats-icon { color: #9b59b6; }

.stats-card.pending .stats-number { color: #e74c3c; }
.stats-card.pending .stats-icon { color: #e74c3c; }

.stats-card.jobs .stats-number { color: #f39c12; }
.stats-card.jobs .stats-icon { color: #f39c12; }

.stats-card.active-jobs .stats-number { color: #27ae60; }
.stats-card.active-jobs .stats-icon { color: #27ae60; }

.stats-card.applications .stats-number { color: #8e44ad; }
.stats-card.applications .stats-icon { color: #8e44ad; }

.stats-card.pending-jobs .stats-number { color: #e67e22; }
.stats-card.pending-jobs .stats-icon { color: #e67e22; }

.stats-card.restaurants .stats-number { color: #1abc9c; }
.stats-card.restaurants .stats-icon { color: #1abc9c; }

.stats-card.active-restaurants .stats-number { color: #2ecc71; }
.stats-card.active-restaurants .stats-icon { color: #2ecc71; }

.stats-card.categories .stats-number { color: #34495e; }
.stats-card.categories .stats-icon { color: #34495e; }

.stats-card.reviews .stats-number { color: #f1c40f; }
.stats-card.reviews .stats-icon { color: #f1c40f; }

.stats-card.activities .stats-number { color: #8e44ad; }
.stats-card.activities .stats-icon { color: #8e44ad; }

.stats-card.published-activities .stats-number { color: #27ae60; }
.stats-card.published-activities .stats-icon { color: #27ae60; }

.stats-card.draft-activities .stats-number { color: #95a5a6; }
.stats-card.draft-activities .stats-icon { color: #95a5a6; }

.stats-card.featured-activities .stats-number { color: #f39c12; }
.stats-card.featured-activities .stats-icon { color: #f39c12; }

.stats-card.announcements .stats-number { color: #16a085; }
.stats-card.announcements .stats-icon { color: #16a085; }

.stats-card.published-announcements .stats-number { color: #27ae60; }
.stats-card.published-announcements .stats-icon { color: #27ae60; }

.stats-card.draft-announcements .stats-number { color: #95a5a6; }
.stats-card.draft-announcements .stats-icon { color: #95a5a6; }

.stats-card.popup-announcements .stats-number { color: #e74c3c; }
.stats-card.popup-announcements .stats-icon { color: #e74c3c; }

.stats-card.market-items .stats-number { color: #3498db; }
.stats-card.market-items .stats-icon { color: #3498db; }

.stats-card.active-market .stats-number { color: #27ae60; }
.stats-card.active-market .stats-icon { color: #27ae60; }

.stats-card.offline-market .stats-number { color: #e67e22; }
.stats-card.offline-market .stats-icon { color: #e67e22; }

.stats-card.sold-market .stats-number { color: #9b59b6; }
.stats-card.sold-market .stats-icon { color: #9b59b6; }

/* 快捷操作样式 */
.quick-actions {
  margin-top: 30px;
}

.quick-actions h3 {
  color: #2c3e50;
  margin-bottom: 20px;
  font-size: 20px;
}

.action-card {
  cursor: pointer;
  transition: all 0.3s ease;
  height: 120px;
}

.action-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(0,0,0,0.15);
}

.action-content {
  display: flex;
  align-items: center;
  height: 100%;
}

.action-icon {
  font-size: 40px;
  margin-right: 15px;
  color: #409eff;
}

.action-text {
  flex: 1;
}

.action-title {
  font-size: 16px;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 5px;
}

.action-desc {
  font-size: 13px;
  color: #7f8c8d;
  margin-bottom: 8px;
}

.action-badge {
  display: inline-block;
  background: #e74c3c;
  color: white;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 12px;
}

/* 设置页面样式 */
.settings-content {
  max-width: 600px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .admin-panel {
    padding: 10px;
  }
  
  .panel-header h1 {
    font-size: 24px;
  }
  
  .stats-row {
    flex-direction: column;
  }
  
  .stats-row .el-col {
    margin-bottom: 15px;
  }
  
  .quick-actions .el-col {
    margin-bottom: 15px;
  }
}

/* 系统工具样式 */
.system-tools {
  .el-card {
    margin-bottom: 20px;
  }
  
  .tool-section {
    p {
      margin-bottom: 15px;
      color: #666;
    }
    
    .tool-buttons {
      display: flex;
      gap: 12px;
      flex-wrap: wrap;
      
      .el-button {
        min-width: 120px;
      }
    }
  }
  
  .cache-status {
    .el-descriptions {
      margin-top: 10px;
    }
  }
}

@media (max-width: 768px) {
  .system-tools {
    .tool-buttons {
      flex-direction: column;
      
      .el-button {
        width: 100%;
        min-width: auto;
      }
    }
  }
}
</style>
