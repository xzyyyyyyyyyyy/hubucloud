<template>
  <div class="events-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <el-button 
        :icon="ArrowLeft" 
        circle 
        class="back-btn"
        @click="$router.back()"
      />
      <h2 class="page-title">校园活动</h2>
      <div class="header-actions">
        <el-button :icon="Search" circle @click="showSearch = !showSearch" />
        <el-button :icon="CalendarIcon" circle @click="showCalendar = !showCalendar" />
      </div>
    </div>

    <!-- 搜索栏 -->
    <div v-if="showSearch" class="search-section">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索活动名称、主办方..."
        clearable
        @clear="clearSearch"
        @input="handleSearch"
      >
        <template #suffix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
    </div>

    <!-- 分类筛选 -->
    <div class="filter-section">
      <div class="filter-row">
        <span class="filter-label">分类：</span>
        <div class="filter-tags">
          <el-tag 
            v-for="category in categories"
            :key="category.value"
            :type="activeCategory === category.value ? 'primary' : 'info'"
            class="filter-tag"
            @click="switchCategory(category.value)"
          >
            {{ category.label }}
          </el-tag>
        </div>
      </div>
      <div class="filter-row">
        <span class="filter-label">时间：</span>
        <el-select v-model="timeFilter" size="small" @change="handleTimeFilter">
          <el-option label="全部" value="" />
          <el-option label="今天" value="today" />
          <el-option label="进行中" value="ongoing" />
          <el-option label="即将开始" value="upcoming" />
        </el-select>
      </div>
    </div>

    <!-- 轮播横幅 -->
    <div class="banner-section" v-if="featuredActivities.length > 0">
      <el-carousel height="200px" indicator-position="outside">
        <el-carousel-item v-for="activity in featuredActivities" :key="activity.id">
          <div class="banner-item" @click="openActivity(activity)">
            <img 
              :src="getImageUrl(activity.bannerImage) || '/images/default-activity.jpg'" 
              :alt="activity.title" 
            />
            <div class="banner-overlay">
              <h3>{{ activity.title }}</h3>
              <p>{{ activity.description }}</p>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </div>

    <!-- 今日活动 -->
    <div class="today-events" v-if="todayActivities.length">
      <div class="section-header">
        <h3>🎯 今日活动</h3>
        <p>今天有 {{ todayActivities.length }} 场精彩活动</p>
      </div>
      
      <div class="events-horizontal">
        <div 
          v-for="activity in todayActivities" 
          :key="activity.id"
          class="event-card horizontal"
          @click="openActivity(activity)"
        >
          <img 
            :src="getImageUrl(activity.bannerImage) || '/images/default-activity.jpg'" 
            :alt="activity.title" 
            class="event-image-small" 
          />
          <div class="event-info-compact">
            <h4>{{ activity.title }}</h4>
            <div class="event-time">{{ formatEventTime(activity.startTime) }}</div>
            <div class="event-location">📍 {{ activity.location }}</div>
          </div>
          <div class="event-status">
            <span :class="getActivityStatusClass(activity)">
              {{ getActivityStatusText(activity) }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <!-- 推荐活动 -->
    <div class="featured-events" v-if="hotActivities.length">
      <div class="section-header">
        <h3>🔥 热门推荐</h3>
        <p>精选校园热门活动</p>
      </div>
      
      <div class="events-grid">
        <div 
          v-for="activity in hotActivities" 
          :key="activity.id"
          class="event-card featured"
          @click="openActivity(activity)"
        >
          <div class="event-image">
            <img 
              :src="getImageUrl(activity.bannerImage) || '/images/default-activity.jpg'" 
              :alt="activity.title" 
            />
            <div class="event-badges">
              <span v-if="activity.isHot" class="hot-badge">热门</span>
              <span v-if="activity.isFree" class="free-badge">免费</span>
              <span v-if="activity.needsRegistration" class="register-badge">需报名</span>
            </div>
            <div class="event-date">
              <div class="month">{{ formatMonth(activity.startTime) }}</div>
              <div class="day">{{ formatDay(activity.startTime) }}</div>
            </div>
          </div>
          
          <div class="event-content">
            <h4>{{ activity.title }}</h4>
            <p class="event-description">{{ activity.description }}</p>
            
            <div class="event-details">
              <div class="detail-item">
                <el-icon><Clock /></el-icon>
                <span>{{ formatEventDateTime(activity.startTime) }}</span>
              </div>
              <div class="detail-item">
                <el-icon><Location /></el-icon>
                <span>{{ activity.location }}</span>
              </div>
              <div class="detail-item">
                <el-icon><User /></el-icon>
                <span>{{ activity.organizer }}</span>
              </div>
            </div>
            
            <div class="event-footer">
              <div class="participant-info">
                <span class="participant-count">{{ activity.participantCount }}人参与</span>
                <span v-if="activity.maxParticipants" class="max-participants">/ {{ activity.maxParticipants }}人</span>
              </div>
              <div class="event-tags">
                <el-tag 
                  v-for="tag in parseJsonArray(activity.tags).slice(0, 2)" 
                  :key="tag" 
                  size="small" 
                  type="info"
                >
                  {{ tag }}
                </el-tag>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 全部活动 -->
    <div class="all-events">
      <div class="section-header">
        <h3>全部活动</h3>
        <div class="sort-options">
          <el-select v-model="sortBy" size="small" @change="handleSort">
            <el-option label="时间排序" value="startTime" />
            <el-option label="热度排序" value="viewCount" />
            <el-option label="报名人数" value="participantCount" />
          </el-select>
        </div>
      </div>

      <div class="events-list" v-loading="loading">
        <div 
          v-for="activity in activities" 
          :key="activity.id"
          class="event-card list"
          @click="openActivity(activity)"
        >
          <img 
            :src="getImageUrl(activity.bannerImage) || '/images/default-activity.jpg'" 
            :alt="activity.title" 
            class="event-image-list" 
          />
          <div class="event-info">
            <div class="event-header">
              <h4>{{ activity.title }}</h4>
              <div class="event-badges">
                <span v-if="activity.isHot" class="hot-badge">热门</span>
                <span v-if="activity.isFree" class="free-badge">免费</span>
              </div>
            </div>
            
            <p class="event-description">{{ activity.description }}</p>
            
            <div class="event-meta">
              <span class="time">⏰ {{ formatEventDateTime(activity.startTime) }}</span>
              <span class="location">📍 {{ activity.location }}</span>
              <span class="organizer">👤 {{ activity.organizer }}</span>
            </div>
            
            <div class="event-footer">
              <div class="participant-info">
                <span>{{ activity.participantCount }}人已报名</span>
              </div>
              <div class="event-actions">
                <el-button 
                  v-if="activity.needsRegistration" 
                  size="small" 
                  type="primary"
                  @click.stop="registerForActivity(activity)"
                  :disabled="isActivityFull(activity)"
                >
                  {{ isActivityFull(activity) ? '已满员' : '立即报名' }}
                </el-button>
                <el-button size="small" @click.stop="shareActivity(activity)">分享</el-button>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 加载更多 -->
        <div class="load-more" v-if="hasMore">
          <el-button @click="loadMore" :loading="loadingMore">加载更多</el-button>
        </div>
        
        <!-- 空状态 -->
        <div v-if="!loading && activities.length === 0" class="empty-state">
          <el-empty description="暂无活动数据" />
        </div>
      </div>
    </div>

    <!-- 活动详情弹窗 -->
    <el-dialog
      v-model="showDetail"
      :title="selectedActivity?.title"
      width="90%"
      center
      class="activity-detail-dialog"
    >
      <div v-if="selectedActivity" class="event-detail">
        <div class="detail-banner">
          <img 
            :src="getImageUrl(selectedActivity.bannerImage) || '/images/default-activity.jpg'" 
            :alt="selectedActivity.title" 
          />
          <div class="detail-overlay">
            <h3>{{ selectedActivity.title }}</h3>
            <div class="detail-meta">
              <span>⏰ {{ formatEventDateTime(selectedActivity.startTime) }} - {{ formatEventDateTime(selectedActivity.endTime) }}</span>
              <span>📍 {{ selectedActivity.location }}</span>
              <span>👤 {{ selectedActivity.organizer }}</span>
            </div>
          </div>
        </div>
        
        <div class="detail-content">
          <div class="detail-section">
            <h4>活动介绍</h4>
            <p>{{ selectedActivity.description }}</p>
          </div>
          
          <div class="detail-section" v-if="selectedActivity.content">
            <h4>详细内容</h4>
            <div v-html="selectedActivity.content" class="html-content"></div>
          </div>
          
          <div class="detail-section" v-if="parseJsonArray(selectedActivity.agenda).length">
            <h4>活动议程</h4>
            <div class="agenda-list">
              <div 
                v-for="item in parseJsonArray(selectedActivity.agenda)" 
                :key="item.time" 
                class="agenda-item"
              >
                <span class="agenda-time">{{ item.time }}</span>
                <span class="agenda-content">{{ item.content }}</span>
              </div>
            </div>
          </div>
          
          <div class="detail-section" v-if="parseJsonArray(selectedActivity.requirements).length">
            <h4>参与要求</h4>
            <ul>
              <li v-for="req in parseJsonArray(selectedActivity.requirements)" :key="req">{{ req }}</li>
            </ul>
          </div>
          
          <div class="detail-section">
            <h4>报名信息</h4>
            <div class="registration-info">
              <div class="info-item">
                <span class="label">报名费用：</span>
                <span class="value">{{ selectedActivity.isFree ? '免费' : `¥${selectedActivity.fee}` }}</span>
              </div>
              <div class="info-item">
                <span class="label">报名人数：</span>
                <span class="value">{{ selectedActivity.participantCount }}人</span>
              </div>
              <div class="info-item" v-if="selectedActivity.maxParticipants">
                <span class="label">限制人数：</span>
                <span class="value">{{ selectedActivity.maxParticipants }}人</span>
              </div>
              <div class="info-item" v-if="selectedActivity.contact">
                <span class="label">联系方式：</span>
                <span class="value">{{ selectedActivity.contact }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="detail-actions">
          <el-button 
            v-if="selectedActivity.needsRegistration"
            type="primary" 
            size="large"
            :disabled="isActivityFull(selectedActivity)"
            @click="registerForActivity(selectedActivity)"
          >
            {{ isActivityFull(selectedActivity) ? '已满员' : '立即报名' }}
          </el-button>
          <el-button size="large" @click="shareActivity(selectedActivity)">分享活动</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft, Search, Calendar as CalendarIcon, Clock, Location, User } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { activityApi } from '@/api/activity'
import { buildImageUrl } from '@/utils/imageUtils'

const router = useRouter()

// 响应式数据
const loading = ref(false)
const loadingMore = ref(false)
const showSearch = ref(false)
const showDetail = ref(false)
const searchKeyword = ref('')
const activeCategory = ref('all')
const timeFilter = ref('')
const sortBy = ref('startTime')
const currentPage = ref(0)
const pageSize = ref(10)
const hasMore = ref(true)

// 活动数据
const activities = ref([])
const featuredActivities = ref([])
const hotActivities = ref([])
const todayActivities = ref([])
const selectedActivity = ref(null)

// 分类选项
const categories = ref([
  { value: 'all', label: '全部' },
  { value: 'academic', label: '学术讲座' },
  { value: 'cultural', label: '文化活动' },
  { value: 'sports', label: '体育竞赛' },
  { value: 'social', label: '社团活动' },
  { value: 'career', label: '就业指导' }
])

// 计算属性
const isSearching = computed(() => {
  return searchKeyword.value.trim() || activeCategory.value !== 'all' || timeFilter.value
})

// 方法
const fetchActivities = async (reset = true) => {
  try {
    if (reset) {
      loading.value = true
      currentPage.value = 0
      hasMore.value = true
    } else {
      loadingMore.value = true
    }
    
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      sortBy: sortBy.value,
      sortDir: 'desc'
    }
    
    if (searchKeyword.value.trim()) {
      params.keyword = searchKeyword.value.trim()
    }
    
    if (activeCategory.value !== 'all') {
      params.category = activeCategory.value
    }
    
    if (timeFilter.value) {
      params.timeFilter = timeFilter.value
    }
    
    const response = await activityApi.getActivities(params)
    const data = response.data
    
    if (reset) {
      activities.value = data.content
    } else {
      activities.value.push(...data.content)
    }
    
    // 检查是否还有更多数据
    hasMore.value = !data.last
    
    if (!reset) {
      currentPage.value++
    }
  } catch (error) {
    ElMessage.error('获取活动列表失败')
    console.error('获取活动列表失败:', error)
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

const fetchFeaturedActivities = async () => {
  try {
    const response = await activityApi.getFeaturedActivities()
    featuredActivities.value = response.data
  } catch (error) {
    console.error('获取精选活动失败:', error)
  }
}

const fetchHotActivities = async () => {
  try {
    const response = await activityApi.getHotActivities()
    hotActivities.value = response.data
  } catch (error) {
    console.error('获取热门活动失败:', error)
  }
}

const fetchTodayActivities = async () => {
  try {
    const response = await activityApi.getTodayActivities()
    todayActivities.value = response.data
  } catch (error) {
    console.error('获取今日活动失败:', error)
  }
}

const switchCategory = (category) => {
  activeCategory.value = category
  fetchActivities(true)
}

const handleTimeFilter = () => {
  fetchActivities(true)
}

const handleSort = () => {
  fetchActivities(true)
}

const handleSearch = debounce(() => {
  fetchActivities(true)
}, 500)

const clearSearch = () => {
  showSearch.value = false
  fetchActivities(true)
}

const loadMore = () => {
  currentPage.value++
  fetchActivities(false)
}

const openActivity = (activity) => {
  selectedActivity.value = activity
  showDetail.value = true
}

const registerForActivity = async (activity) => {
  try {
    const response = await activityApi.registerActivity(activity.id)
    ElMessage.success(response.data.message || '报名成功')
    
    // 更新本地数据
    activity.participantCount = response.data.participantCount || activity.participantCount + 1
    
    // 刷新数据
    fetchTodayActivities()
    fetchHotActivities()
  } catch (error) {
    const message = error.response?.data?.message || '报名失败'
    ElMessage.error(message)
  }
}

const shareActivity = (activity) => {
  if (navigator.share) {
    navigator.share({
      title: activity.title,
      text: activity.description,
      url: window.location.href
    }).catch(() => {
      copyToClipboard(`${activity.title} - ${window.location.href}`)
    })
  } else {
    copyToClipboard(`${activity.title} - ${window.location.href}`)
  }
}

const copyToClipboard = (text) => {
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success('已复制分享链接到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

const isActivityFull = (activity) => {
  return activity.maxParticipants && activity.participantCount >= activity.maxParticipants
}

const getActivityStatusClass = (activity) => {
  const now = new Date()
  const startTime = new Date(activity.startTime)
  const endTime = new Date(activity.endTime)
  
  if (now >= startTime && now <= endTime) {
    return 'status-ongoing'
  } else if (now < startTime) {
    return 'status-upcoming'
  } else {
    return 'status-ended'
  }
}

const getActivityStatusText = (activity) => {
  const now = new Date()
  const startTime = new Date(activity.startTime)
  const endTime = new Date(activity.endTime)
  
  if (now >= startTime && now <= endTime) {
    return '进行中'
  } else if (now < startTime) {
    return '即将开始'
  } else {
    return '已结束'
  }
}

const parseJsonArray = (jsonString) => {
  if (!jsonString) return []
  try {
    const parsed = JSON.parse(jsonString)
    return Array.isArray(parsed) ? parsed : []
  } catch (e) {
    return []
  }
}

const formatMonth = (dateString) => {
  const date = new Date(dateString)
  return (date.getMonth() + 1).toString().padStart(2, '0') + '月'
}

const formatDay = (dateString) => {
  const date = new Date(dateString)
  return date.getDate().toString().padStart(2, '0')
}

const formatEventTime = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleTimeString('zh-CN', { 
    hour: '2-digit', 
    minute: '2-digit',
    hour12: false 
  })
}

const formatEventDateTime = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    hour12: false
  })
}

// 防抖函数
function debounce(func, wait) {
  let timeout
  return function executedFunction(...args) {
    const later = () => {
      clearTimeout(timeout)
      func(...args)
    }
    clearTimeout(timeout)
    timeout = setTimeout(later, wait)
  }
}

// 获取图片URL，使用统一的URL转换工具
const getImageUrl = (imagePath) => {
  return buildImageUrl(imagePath)
}

// 监听路由变化，重新加载数据
watch(() => router.currentRoute.value.fullPath, () => {
  if (router.currentRoute.value.name === 'Events') {
    fetchActivities(true)
  }
})

// 生命周期
onMounted(() => {
  fetchActivities(true)
  fetchFeaturedActivities()
  fetchHotActivities()
  fetchTodayActivities()
})
</script>

<style scoped>
.events-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.search-section,
.calendar-section,
.filter-section {
  padding: 16px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
}

.calendar-cell {
  position: relative;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.event-indicator {
  position: absolute;
  top: 2px;
  right: 2px;
  background: #f56c6c;
  color: #fff;
  border-radius: 50%;
  width: 16px;
  height: 16px;
  font-size: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.filter-row {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.filter-row:last-child {
  margin-bottom: 0;
}

.filter-label {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
  margin-right: 12px;
  min-width: 50px;
}

.filter-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  flex: 1;
}

.filter-tag {
  cursor: pointer;
  transition: all 0.3s ease;
}

.banner-section {
  margin: 16px;
}

.banner-item {
  position: relative;
  height: 200px;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
}

.banner-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.banner-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.7));
  color: #fff;
  padding: 20px;
}

.banner-overlay h3 {
  font-size: 20px;
  font-weight: 600;
  margin: 0 0 8px 0;
}

.banner-overlay p {
  font-size: 14px;
  margin: 0;
  opacity: 0.9;
}

.today-events,
.featured-events,
.all-events {
  padding: 16px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.section-header p {
  font-size: 14px;
  color: #909399;
  margin: 4px 0 0 0;
}

.events-horizontal {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 8px;
}

.events-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 16px;
}

.events-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.event-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: all 0.3s ease;
}

.event-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.event-card.featured {
  border: 2px solid #409eff;
}

.event-card.horizontal {
  display: flex;
  min-width: 280px;
  padding: 12px;
}

.event-card.list {
  display: flex;
  gap: 16px;
  padding: 16px;
}

.event-image {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.event-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.event-image-small {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.event-image-list {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.event-badges {
  position: absolute;
  top: 12px;
  left: 12px;
  display: flex;
  gap: 8px;
}

.hot-badge {
  background: #f56c6c;
  color: #fff;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 500;
}

.free-badge {
  background: #67c23a;
  color: #fff;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 500;
}

.register-badge {
  background: #409eff;
  color: #fff;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 500;
}

.event-date {
  position: absolute;
  top: 12px;
  right: 12px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 8px;
  padding: 8px;
  text-align: center;
  color: #303133;
}

.month {
  font-size: 12px;
  font-weight: 500;
}

.day {
  font-size: 18px;
  font-weight: 600;
}

.event-content {
  padding: 16px;
}

.event-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.event-info-compact {
  flex: 1;
  margin-left: 12px;
}

.event-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.event-content h4,
.event-info h4,
.event-info-compact h4 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.event-description {
  font-size: 14px;
  color: #606266;
  margin: 0 0 12px 0;
  line-height: 1.5;
}

.event-details {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 16px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #606266;
}

.event-time,
.event-location {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.event-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-bottom: 12px;
}

.event-meta span {
  font-size: 14px;
  color: #606266;
}

.event-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
}

.participant-info {
  font-size: 12px;
  color: #909399;
}

.participant-count {
  font-weight: 500;
}

.event-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.event-actions {
  display: flex;
  gap: 8px;
}

.event-status {
  display: flex;
  align-items: center;
}

.status-ongoing {
  background: #67c23a;
  color: #fff;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 500;
}

.status-upcoming {
  background: #409eff;
  color: #fff;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 500;
}

.status-ended {
  background: #909399;
  color: #fff;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 500;
}

.event-detail {
  max-height: 70vh;
  overflow-y: auto;
}

.detail-banner {
  position: relative;
  height: 250px;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 20px;
}

.detail-banner img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detail-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.8));
  color: #fff;
  padding: 20px;
}

.detail-overlay h3 {
  font-size: 20px;
  font-weight: 600;
  margin: 0 0 8px 0;
}

.detail-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 14px;
  opacity: 0.9;
}

.detail-content {
  margin-bottom: 20px;
}

.detail-section {
  margin-bottom: 20px;
}

.detail-section h4 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px 0;
}

.detail-section p {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin: 0;
}

.detail-section ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.detail-section li {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
  position: relative;
  padding-left: 16px;
}

.detail-section li::before {
  content: '•';
  color: #409eff;
  position: absolute;
  left: 0;
}

.agenda-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.agenda-item {
  display: flex;
  gap: 16px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
}

.agenda-time {
  font-size: 14px;
  color: #409eff;
  font-weight: 500;
  min-width: 100px;
}

.agenda-content {
  font-size: 14px;
  color: #606266;
}

.registration-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f0f2f5;
}

.label {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.value {
  font-size: 14px;
  color: #303133;
}

.detail-actions {
  display: flex;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.detail-actions .el-button {
  flex: 1;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .events-grid {
    grid-template-columns: 1fr;
  }
  
  .event-card.list {
    flex-direction: column;
    gap: 12px;
  }
  
  .event-image-list {
    width: 100%;
    height: 160px;
  }
  
  .filter-row {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .filter-label {
    margin-right: 0;
  }
  
  .detail-meta {
    flex-direction: column;
  }
  
  .detail-actions {
    flex-direction: column;
  }
}

.html-content {
  line-height: 1.6;
}

.html-content img {
  max-width: 100%;
  height: auto;
  border-radius: 4px;
  margin: 10px 0;
}

.load-more {
  text-align: center;
  padding: 20px 0;
}

.empty-state {
  text-align: center;
  padding: 40px 0;
}
</style>
