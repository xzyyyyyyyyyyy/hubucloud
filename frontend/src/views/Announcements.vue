<template>
  <div class="announcements-page">
    <!-- 头部 -->
    <div class="page-header">
      <el-button 
        :icon="ArrowLeft" 
        circle 
        class="back-btn"
        @click="$router.back()"
      />
      <h2 class="page-title">校园公告</h2>
      <div class="header-actions">
        <el-button :icon="Search" circle @click="showSearch = true" />
      </div>
    </div>

    <!-- 搜索框 -->
    <div v-if="showSearch" class="search-section">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索公告..."
        clearable
        @clear="showSearch = false"
        @keyup.enter="performSearch"
      >
        <template #suffix>
          <el-icon @click="performSearch"><Search /></el-icon>
        </template>
      </el-input>
    </div>

    <!-- 筛选标签 -->
    <div class="filter-tabs">
      <el-tabs v-model="activeCategory" @tab-change="filterAnnouncements">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="重要通知" name="important" />
        <el-tab-pane label="学术活动" name="academic" />
        <el-tab-pane label="生活服务" name="life" />
        <el-tab-pane label="其他" name="other" />
      </el-tabs>
    </div>

    <!-- 公告列表 -->
    <div class="announcements-list">
      <div v-if="loading && announcements.length === 0" class="loading-section">
        <el-skeleton :rows="3" animated />
      </div>
      
      <div v-else-if="filteredAnnouncements.length === 0" class="empty-section">
        <el-empty description="暂无公告" />
      </div>
      
      <div v-else class="announcement-items">
        <div 
          v-for="announcement in filteredAnnouncements" 
          :key="announcement.id"
          class="announcement-item"
          @click="openAnnouncement(announcement)"
        >
          <div class="item-header">
            <div class="announcement-meta">
              <el-tag 
                :type="getCategoryTagType(announcement.type)"
                size="small"
              >
                {{ getCategoryText(announcement.type) }}
              </el-tag>
              <span v-if="announcement.isPinned" class="top-badge">置顶</span>
              <span v-if="announcement.priority === 'high'" class="important-badge">重要</span>
            </div>
            <span class="publish-time">{{ formatTime(getPublishTime(announcement)) }}</span>
          </div>
          
          <h3 class="announcement-title">{{ announcement.title }}</h3>
          <p v-if="announcement.summary" class="announcement-summary">{{ announcement.summary }}</p>
          
          <div class="item-footer">
            <div class="publisher">
              <el-icon><User /></el-icon>
              <span>{{ getPublisherName(announcement) }}</span>
            </div>
            <div class="stats">
              <span class="view-count">
                <el-icon><View /></el-icon>
                {{ announcement.viewCount || 0 }}
              </span>
            </div>
          </div>
        </div>
        
        <!-- 加载更多 -->
        <div v-if="!loading && pagination.page + 1 < pagination.totalPages" class="load-more">
          <el-button @click="loadMore" :loading="loading" type="primary" plain>
            加载更多
          </el-button>
        </div>
        
        <!-- 加载中 -->
        <div v-if="loading && announcements.length > 0" class="loading-more">
          <el-skeleton :rows="2" animated />
        </div>
      </div>
    </div>

    <!-- 公告详情弹窗 -->
    <el-dialog
      v-model="showDetail"
      :title="selectedAnnouncement?.title"
      width="90%"
      center
    >
      <div v-if="selectedAnnouncement" class="announcement-detail">
        <div class="detail-meta">
          <div class="meta-row">
            <span class="meta-label">发布时间：</span>
            <span>{{ formatFullTime(getPublishTime(selectedAnnouncement)) }}</span>
          </div>
          <div class="meta-row">
            <span class="meta-label">发布部门：</span>
            <span>{{ getPublisherName(selectedAnnouncement) }}</span>
          </div>
          <div class="meta-row">
            <span class="meta-label">阅读量：</span>
            <span>{{ selectedAnnouncement.viewCount }}</span>
          </div>
        </div>
        
        <div class="detail-content" v-html="selectedAnnouncement.content"></div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  ArrowLeft, 
  Search, 
  User, 
  View
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { announcementApi, type Announcement } from '@/api/announcement'

const router = useRouter()

// 响应式数据
const loading = ref(false)
const showSearch = ref(false)
const showDetail = ref(false)
const searchKeyword = ref('')
const activeCategory = ref('all')
const announcements = ref<Announcement[]>([])
const selectedAnnouncement = ref<Announcement | null>(null)
const pagination = ref({
  page: 0,
  size: 10,
  totalElements: 0,
  totalPages: 0
})

// 计算属性
const filteredAnnouncements = computed(() => {
  let filtered = announcements.value

  // 按类型筛选
  if (activeCategory.value !== 'all') {
    filtered = filtered.filter(item => {
      const categoryMap = {
        'important': ['system', 'notice'],
        'academic': ['event'],
        'life': ['maintenance'],
        'other': ['other']
      }
      const types = categoryMap[activeCategory.value as keyof typeof categoryMap] || []
      return types.includes(item.type || '')
    })
  }

  // 按搜索关键词筛选
  if (searchKeyword.value.trim()) {
    const keyword = searchKeyword.value.toLowerCase()
    filtered = filtered.filter(item => 
      item.title.toLowerCase().includes(keyword) ||
      (item.summary && item.summary.toLowerCase().includes(keyword))
    )
  }

  // 置顶公告排前面，按发布时间排序
  return filtered.sort((a, b) => {
    if (a.isPinned && !b.isPinned) return -1
    if (!a.isPinned && b.isPinned) return 1
    
    const timeA = a.publishedAt || a.publishTime || a.createdAt || ''
    const timeB = b.publishedAt || b.publishTime || b.createdAt || ''
    
    return new Date(timeB).getTime() - new Date(timeA).getTime()
  })
})

// 方法
const filterAnnouncements = () => {
  // 切换分类时重新加载数据
  loadAnnouncements(true)
}

const performSearch = () => {
  // 执行搜索时重新加载数据
  loadAnnouncements(true)
}

const openAnnouncement = async (announcement: Announcement) => {
  selectedAnnouncement.value = announcement
  showDetail.value = true
  
  // 调用API增加阅读量
  try {
    if (announcement.id) {
      await announcementApi.getAnnouncementById(announcement.id)
      // 本地增加查看次数显示
      if (announcement.viewCount !== undefined) {
        announcement.viewCount++
      }
    }
  } catch (error) {
    console.error('获取公告详情失败:', error)
  }
}

const getCategoryTagType = (type?: string): "primary" | "success" | "warning" | "info" | "danger" => {
  const typeMap: Record<string, "primary" | "success" | "warning" | "info" | "danger"> = {
    system: 'danger',
    notice: 'danger',
    event: 'success',
    maintenance: 'warning',
    other: 'info'
  }
  return typeMap[type || ''] || 'info'
}

const getCategoryText = (type?: string) => {
  const textMap: Record<string, string> = {
    system: '系统公告',
    notice: '通知公告', 
    event: '活动公告',
    maintenance: '维护公告',
    other: '其他'
  }
  return textMap[type || ''] || '其他'
}

const formatTime = (timeStr?: string) => {
  if (!timeStr) return ''
  
  const time = new Date(timeStr)
  const now = new Date()
  const diff = now.getTime() - time.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (days === 0) {
    const hours = Math.floor(diff / (1000 * 60 * 60))
    if (hours === 0) {
      const minutes = Math.floor(diff / (1000 * 60))
      return `${minutes}分钟前`
    }
    return `${hours}小时前`
  } else if (days < 7) {
    return `${days}天前`
  } else {
    return time.toLocaleDateString('zh-CN')
  }
}

const formatFullTime = (timeStr?: string) => {
  if (!timeStr) return ''
  return new Date(timeStr).toLocaleString('zh-CN')
}

// 获取发布者名称
const getPublisherName = (announcement: Announcement) => {
  return announcement.authorName || '系统管理员'
}

// 获取发布时间
const getPublishTime = (announcement: Announcement) => {
  return announcement.publishedAt || announcement.publishTime || announcement.createdAt
}

// 加载更多公告
const loadMore = () => {
  pagination.value.page += 1
  loadAnnouncements()
}

// 加载公告列表
const loadAnnouncements = async (reset = false) => {
  try {
    loading.value = true
    
    if (reset) {
      pagination.value.page = 0
    }

    const params = {
      page: pagination.value.page,
      size: pagination.value.size,
      keyword: searchKeyword.value.trim() || undefined
    }

    console.log('加载用户端公告，参数：', params)
    const response = await announcementApi.getAnnouncements(params)
    console.log('用户端公告API响应：', response)
    
    // 检查响应数据结构
    let content = []
    let responseData = response.data || response
    
    content = responseData.content || []
    console.log('解析的公告内容：', content)
    
    if (reset) {
      announcements.value = content
    } else {
      announcements.value = [...announcements.value, ...content]
    }
    
    pagination.value = {
      page: responseData.number || 0,
      size: responseData.size || 10,
      totalElements: responseData.totalElements || 0,
      totalPages: responseData.totalPages || 0
    }
    
    console.log('用户端公告列表更新完成，数量：', announcements.value.length)
    
  } catch (error) {
    console.error('加载公告失败:', error)
    ElMessage.error('加载公告失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 生命周期
onMounted(() => {
  loadAnnouncements(true)
})
</script>

<style scoped>
.announcements-page {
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

.search-section {
  padding: 16px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
}

.filter-tabs {
  background: #fff;
  border-bottom: 1px solid #ebeef5;
}

.announcements-list {
  padding: 16px;
}

.loading-section,
.empty-section {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
}

.announcement-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.announcement-item {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  border: 1px solid #ebeef5;
  cursor: pointer;
  transition: all 0.3s;
}

.announcement-item:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.announcement-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.top-badge {
  background: #f56c6c;
  color: #fff;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 11px;
}

.important-badge {
  background: #e6a23c;
  color: #fff;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 11px;
}

.publish-time {
  font-size: 12px;
  color: #909399;
}

.announcement-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
}

.announcement-summary {
  font-size: 14px;
  color: #606266;
  line-height: 1.4;
  margin: 0 0 12px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  line-clamp: 3;
  -webkit-box-orient: vertical;
}

.item-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.publisher {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
}

.stats {
  display: flex;
  align-items: center;
  gap: 12px;
}

.view-count {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
}

.load-more {
  display: flex;
  justify-content: center;
  padding: 20px;
  margin-top: 16px;
}

.loading-more {
  padding: 16px;
  background: #fff;
  border-radius: 8px;
  margin-top: 12px;
}

.announcement-detail {
  max-height: 60vh;
  overflow-y: auto;
}

.detail-meta {
  background: #f8f9fa;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 16px;
}

.meta-row {
  display: flex;
  margin-bottom: 8px;
}

.meta-row:last-child {
  margin-bottom: 0;
}

.meta-label {
  width: 80px;
  color: #606266;
  font-weight: 500;
}

.detail-content {
  line-height: 1.6;
  color: #303133;
  margin-bottom: 16px;
}

.detail-content :deep(p) {
  margin-bottom: 12px;
}

.detail-content :deep(ol),
.detail-content :deep(ul) {
  padding-left: 20px;
  margin-bottom: 12px;
}

.detail-attachments h4 {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.attachment-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.attachment-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: #f8f9fa;
  border-radius: 6px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.attachment-item:hover {
  background: #e9ecef;
}

.download-icon {
  margin-left: auto;
  color: #409eff;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .item-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .announcement-meta {
    flex-wrap: wrap;
  }
  
  .item-footer {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}
</style>
