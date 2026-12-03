<template>
  <div class="parttime-page">
    <!-- 二级页面统一头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-button 
          :icon="ArrowLeft" 
          circle 
          @click="$router.back()"
          class="back-btn"
        />
        <span class="page-title">校园兼职</span>
      </div>
      
      <div class="header-center">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索兼职职位、公司..."
          clearable
          class="search-input"
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" />
          </template>
        </el-input>
      </div>

      <div class="header-right">
        <el-button circle @click="goToProfile">
          <el-icon><User /></el-icon>
        </el-button>
        
        <el-button circle @click="goToAnnouncements">
          <el-icon><Notification /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <div class="filter-options">
        <el-select v-model="filters.category" placeholder="工作类型" clearable @change="handleFilterChange">
          <el-option label="全部" value="" />
          <el-option label="服务员" value="waiter" />
          <el-option label="家教" value="tutor" />
          <el-option label="销售" value="sales" />
          <el-option label="客服" value="service" />
          <el-option label="其他" value="other" />
        </el-select>
        
        <el-select v-model="filters.workTime" placeholder="工作时间" clearable @change="handleFilterChange">
          <el-option label="全部" value="" />
          <el-option label="周末" value="weekend" />
          <el-option label="工作日" value="weekday" />
          <el-option label="灵活时间" value="flexible" />
        </el-select>
        
        <el-select v-model="filters.salary" placeholder="薪资范围" clearable @change="handleFilterChange">
          <el-option label="全部" value="" />
          <el-option label="15-20元/时" value="15-20" />
          <el-option label="20-25元/时" value="20-25" />
          <el-option label="25-30元/时" value="25-30" />
          <el-option label="30元以上/时" value="30+" />
        </el-select>
        
        <div class="filter-tip">
          <el-icon><InfoFilled /></el-icon>
          <span>兼职信息由管理员审核发布，如有意向请直接联系招聘方</span>
        </div>
      </div>
    </div>

    <!-- 兼职列表 -->
    <div class="job-list-container">
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="5" animated />
      </div>
      
      <div v-else-if="filteredJobs.length === 0 && !loading" class="empty-container">
        <el-empty>
          <template #description>
            <span v-if="searchKeyword.trim() || filters.category || filters.workTime || filters.salary">
              没有找到符合条件的兼职信息
            </span>
            <span v-else>
              暂无兼职信息
            </span>
          </template>
          <el-button 
            v-if="searchKeyword.trim() || filters.category || filters.workTime || filters.salary"
            type="primary" 
            @click="clearFilters"
          >
            清除筛选条件
          </el-button>
        </el-empty>
      </div>
      
      <div v-else class="job-list">
        <div 
          v-for="job in filteredJobs" 
          :key="job.id"
          class="job-card"
          :class="{ 'no-logo': !hasValidLogo(job.companyLogo) }"
          @click="showJobDetail(job)"
        >
          <!-- 左边：公司logo，只有当有真实logo时才显示 -->
          <div v-if="hasValidLogo(job.companyLogo)" class="job-logo">
            <img :src="getImageUrl(job.companyLogo)!" :alt="job.companyName" />
          </div>

          <!-- 右边：招聘信息，当没有logo时占满宽度 -->
          <div class="job-info"
               :class="{ 'full-width': !hasValidLogo(job.companyLogo) }"
          >
            <div class="job-header">
              <h3 class="job-title">{{ job.title }}</h3>
              <div class="job-salary">{{ job.salary }}</div>
            </div>
            
            <div class="job-company">
              <span class="company-name">{{ job.companyName }}</span>
              <el-tag v-if="job.isVerified" type="success" size="small">已认证</el-tag>
            </div>
            
            <div class="job-details">
              <div class="detail-item">
                <el-icon><LocationFilled /></el-icon>
                <span>{{ job.location }}</span>
              </div>
              <div class="detail-item">
                <el-icon><Clock /></el-icon>
                <span>{{ job.workTime }}</span>
              </div>
              <div class="detail-item">
                <el-icon><Calendar /></el-icon>
                <span>{{ job.duration }}</span>
              </div>
            </div>
            
            <div class="job-description">
              {{ job.description }}
            </div>
            
            <div class="job-footer">
              <div class="job-meta">
                <span class="publish-time">{{ formatTime(job.publishTime) }}</span>
              </div>
              <div class="job-actions">
                <el-button 
                  size="small" 
                  type="primary" 
                  @click.stop="showContactInfo(job)"
                >
                  联系方式
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div v-if="!loading && filteredJobs.length > 0" class="load-more">
        <el-button 
          v-if="hasMore" 
          @click="loadMoreJobs" 
          :loading="loadingMore"
          :disabled="loadingMore"
        >
          {{ loadingMore ? '加载中...' : '加载更多' }}
        </el-button>
        <div v-else class="no-more-tip">
          <el-divider>
            <span class="no-more-text">已显示全部 {{ total }} 条职位</span>
          </el-divider>
        </div>
      </div>
    </div>

    <!-- 兼职详情对话框 -->
    <el-dialog
      v-model="showDetailDialog"
      title="兼职详情"
      width="600px"
      destroy-on-close
      class="job-detail-dialog"
    >
      <div v-if="selectedJob" class="job-detail-content">
        <!-- 职位头部信息 -->
        <div class="detail-header">
          <div class="header-left">
            <div v-if="hasValidLogo(selectedJob.companyLogo)" class="company-logo">
              <img :src="getImageUrl(selectedJob.companyLogo)!" :alt="selectedJob.companyName" />
            </div>
            <div class="header-info">
              <h2 class="job-title">{{ selectedJob.title }}</h2>
              <div class="company-info">
                <span class="company-name">{{ selectedJob.companyName }}</span>
                <el-tag v-if="selectedJob.isVerified" type="success" size="small">
                  <el-icon><Check /></el-icon>
                  已认证
                </el-tag>
              </div>
            </div>
          </div>
          <div class="salary-info">
            <span class="salary">{{ selectedJob.salary }}</span>
          </div>
        </div>

        <!-- 职位详细信息 -->
        <div class="detail-sections">
          <!-- 基本信息 -->
          <div class="info-section">
            <h3 class="section-title">
              <el-icon><InfoFilled /></el-icon>
              基本信息
            </h3>
            <div class="info-grid">
              <div class="info-item">
                <el-icon><LocationFilled /></el-icon>
                <span class="label">工作地点：</span>
                <span class="value">{{ selectedJob.location }}</span>
              </div>
              <div class="info-item">
                <el-icon><Clock /></el-icon>
                <span class="label">工作时间：</span>
                <span class="value">{{ selectedJob.workTime }}</span>
              </div>
              <div class="info-item">
                <el-icon><Calendar /></el-icon>
                <span class="label">工作期限：</span>
                <span class="value">{{ selectedJob.duration }}</span>
              </div>
            </div>
          </div>

          <!-- 职位描述 -->
          <div class="info-section">
            <h3 class="section-title">
              <el-icon><Document /></el-icon>
              职位描述
            </h3>
            <div class="job-description-full">
              {{ selectedJob.description || '暂无详细描述' }}
            </div>
          </div>

          <!-- 联系方式 -->
          <div class="info-section">
            <h3 class="section-title">
              <el-icon><Phone /></el-icon>
              联系方式
            </h3>
            <div class="contact-section">
              <div class="contact-item">
                <el-icon><Phone /></el-icon>
                <span class="contact-text">{{ selectedJob.contactInfo || '暂未提供' }}</span>
                <el-button 
                  v-if="selectedJob.contactInfo"
                  size="small" 
                  type="primary"
                  :loading="copyingContactInfo"
                  class="copy-btn"
                  :style="copySuccessContactInfo ? {
                    background: '#67c23a !important',
                    borderColor: '#67c23a !important',
                    color: 'white !important'
                  } : {}"
                  @click="copyToClipboard(selectedJob.contactInfo)"
                >
                  <template v-if="copySuccessContactInfo">
                    <el-icon><Check /></el-icon>
                    已复制
                  </template>
                  <template v-else-if="copyingContactInfo">
                    复制中...
                  </template>
                  <template v-else>
                    复制
                  </template>
                </el-button>
              </div>
            </div>
          </div>

          <!-- 发布信息 -->
          <div class="info-section">
            <h3 class="section-title">
              <el-icon><Calendar /></el-icon>
              发布信息
            </h3>
            <div class="publish-info">
              <span class="publish-time">发布时间：{{ formatTime(selectedJob.publishTime) }}</span>
            </div>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="detail-actions">
          <el-button 
            type="primary" 
            size="large"
            @click="showContactInfo(selectedJob)"
          >
            <el-icon><Phone /></el-icon>
            查看联系方式
          </el-button>
          <el-button 
            size="large"
            @click="showDetailDialog = false"
          >
            关闭
          </el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 联系方式对话框 -->
    <el-dialog
      v-model="showContactDialog"
      title="联系方式"
      width="400px"
      destroy-on-close
      custom-class="contact-dialog"
    >
      <div v-if="selectedJob" class="contact-info">
        <div class="contact-header">
          <h3 class="job-title">{{ selectedJob.title }}</h3>
          <div class="merchant-name">{{ selectedJob.companyName }}</div>
        </div>
        
        <div class="contact-details">
          <div v-if="selectedJob.contactInfo" class="contact-item">
            <el-icon><Phone /></el-icon>
            <span class="contact-text">{{ selectedJob.contactInfo }}</span>
            <el-button 
              size="small" 
              type="primary"
              :loading="copyingContactInfo"
              class="copy-btn"
              :style="copySuccessContactInfo ? {
                background: '#67c23a !important',
                borderColor: '#67c23a !important',
                color: 'white !important'
              } : {}"
              @click="copyToClipboard(selectedJob.contactInfo)"
            >
              <template v-if="copySuccessContactInfo">
                <el-icon><Check /></el-icon>
                已复制
              </template>
              <template v-else-if="copyingContactInfo">
                复制中...
              </template>
              <template v-else>
                复制
              </template>
            </el-button>
          </div>
          
          <div v-else class="no-contact">
            <el-icon><InfoFilled /></el-icon>
            <span>暂未提供联系方式</span>
          </div>
          
          <div class="contact-note">
            <el-icon><InfoFilled /></el-icon>
            <span>请直接联系招聘方咨询具体岗位信息，面试时请说明来自湖大萧云</span>
          </div>

          <div class="contact-tips">
            <h4>联系提醒：</h4>
            <ul>
              <li>联系时请说明您是通过湖大萧云看到的招聘信息</li>
              <li>面试时注意个人安全，建议在公共场所进行</li>
              <li>如遇到虚假招聘或欺诈行为，请及时举报</li>
            </ul>
          </div>
        </div>

        <div class="contact-actions">
          <el-button @click="showContactDialog = false; showDetailDialog = true">
            返回详情
          </el-button>
          <el-button type="primary" @click="showContactDialog = false">
            关闭
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  ArrowLeft, 
  Search, 
  User,
  Notification,
  LocationFilled,
  Clock,
  Calendar,
  Phone,
  InfoFilled,
  Check,
  Document
} from '@element-plus/icons-vue'
import { getJobList, type Job } from '@/api/job'
import { useUserStore } from '@/stores/user'
import type { PageRequest } from '@/types/api'
import { buildImageUrl } from '@/utils/imageUtils'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const loading = ref(false)
const loadingMore = ref(false)
const searchKeyword = ref('')
const showContactDialog = ref(false)
const showDetailDialog = ref(false)
const selectedJob = ref<ExtendedJob | null>(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const hasMore = ref(true)

// 筛选条件
const filters = ref({
  category: '',
  workTime: '',
  salary: ''
})

// 兼职数据
const jobList = ref<Job[]>([])

// 扩展Job类型以适配模板需求
interface ExtendedJob extends Job {
  companyLogo?: string
  companyName?: string
  location?: string
  duration?: string
  applicants?: number
  isVerified?: boolean
}

// 计算属性
const filteredJobs = computed((): ExtendedJob[] => {
  let jobs = jobList.value
  
  // 关键词搜索已通过API处理
  // 本地筛选（如果需要额外筛选）
  if (filters.value.workTime) {
    jobs = jobs.filter(job => {
      switch (filters.value.workTime) {
        case 'weekend':
          return job.workTime.includes('周末')
        case 'weekday':
          return job.workTime.includes('工作日')
        case 'flexible':
          return job.workTime.includes('灵活')
        default:
          return true
      }
    })
  }
  
  if (filters.value.salary) {
    jobs = jobs.filter(job => {
      const salary = job.salary
      switch (filters.value.salary) {
        case '15-20':
          return /1[5-9]|20/.test(salary)
        case '20-25':
          return /2[0-5]/.test(salary)
        case '25-30':
          return /2[5-9]|30/.test(salary)
        case '30+':
          return /3\d|[4-9]\d/.test(salary)
        default:
          return true
      }
    })
  }
  
  return jobs.map(job => ({
    ...job,
    companyLogo: job.companyLogo && !job.companyLogo.includes('default-company') ? job.companyLogo : undefined,
    companyName: job.merchantName,
    location: job.workLocation,
    duration: '长期', // 可以从job数据中获取
    applicants: job.currentApplicants,
    isVerified: job.status === 1 // 根据状态判断是否已验证
  }))
})

// 方法
const goToProfile = () => {
  router.push('/profile')
}

const goToAnnouncements = () => {
  router.push('/announcements')
}

const handleSearch = async () => {
  console.log('执行搜索，关键词:', searchKeyword.value)
  await loadJobs(true)
}

// 显示工作详情
const showJobDetail = (job: ExtendedJob) => {
  selectedJob.value = job
  showDetailDialog.value = true
}

const goToJobDetail = (jobId: number) => {
  router.push(`/part-time/job/${jobId}`)
}

// 加载兼职列表
const loadJobs = async (reset = false) => {
  try {
    if (reset) {
      loading.value = true
      jobList.value = []
      currentPage.value = 1
      hasMore.value = true
    } else {
      if (!hasMore.value) {
        return
      }
      loadingMore.value = true
    }

    const params: PageRequest & {
      category?: string
      keyword?: string
      workLocation?: string
      salaryRange?: string
      isUrgent?: boolean
    } = {
      current: currentPage.value,
      size: pageSize.value
    }

    // 添加搜索和筛选条件
    if (searchKeyword.value.trim()) {
      params.keyword = searchKeyword.value.trim()
    }
    if (filters.value.category) {
      params.category = filters.value.category
    }

    console.log('发送请求参数:', params)
    const response = await getJobList(params)
    console.log('收到响应:', response)
    
    // 兼容不同的响应结构
    const responseData = response.data as any
    if (responseData.code === 200 || responseData.records) {
      const pageData = responseData.data || responseData
      const newJobs = pageData.records || pageData || []
      
      console.log('解析的工作列表:', newJobs)
      
      // 防止重复数据
      if (reset) {
        jobList.value = newJobs
      } else {
        // 过滤重复的工作
        const existingIds = new Set(jobList.value.map(job => job.id))
        const uniqueNewJobs = newJobs.filter((job: Job) => !existingIds.has(job.id))
        jobList.value.push(...uniqueNewJobs)
      }
      
      total.value = pageData.total || (pageData.total === 0 ? 0 : jobList.value.length)
      
      // 更新分页状态
      if (newJobs.length < pageSize.value) {
        hasMore.value = false
      } else {
        hasMore.value = jobList.value.length < total.value
      }
      
      // 只有在成功加载数据后才增加页码
      if (!reset && newJobs.length > 0) {
        currentPage.value++
      }
      
      console.log(`已加载 ${jobList.value.length}/${total.value} 条记录，hasMore: ${hasMore.value}`)
    } else {
      console.error('响应格式错误:', responseData)
      ElMessage.error((responseData as any).message || '加载失败')
    }
  } catch (error) {
    console.error('加载兼职列表失败:', error)
    ElMessage.error('加载失败，请检查网络连接')
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

// 显示联系方式
const showContactInfo = (job: ExtendedJob) => {
  selectedJob.value = job
  showDetailDialog.value = false // 关闭详情对话框
  showContactDialog.value = true
}

// 复制状态
const copyingContactInfo = ref(false)
const copySuccessContactInfo = ref(false)

// 复制到剪贴板（改进版）
const copyToClipboard = async (text: string) => {
  if (!text) {
    ElMessage.warning('暂无联系方式')
    return
  }

  copyingContactInfo.value = true
  
  try {
    // 优先使用现代 Clipboard API
    if (navigator.clipboard && window.isSecureContext) {
      await navigator.clipboard.writeText(text)
    } else {
      // 降级到 document.execCommand
      const textArea = document.createElement('textarea')
      textArea.value = text
      textArea.style.position = 'fixed'
      textArea.style.left = '-9999px'
      textArea.style.top = '-9999px'
      document.body.appendChild(textArea)
      textArea.focus()
      textArea.select()
      
      try {
        const successful = document.execCommand('copy')
        if (!successful) throw new Error('execCommand failed')
      } finally {
        document.body.removeChild(textArea)
      }
    }
    
    // 显示成功状态
    copySuccessContactInfo.value = true
    ElMessage.success('联系方式已复制到剪贴板')
    
    // 2秒后重置状态
    setTimeout(() => {
      copySuccessContactInfo.value = false
    }, 2000)
    
  } catch (error) {
    console.error('复制失败:', error)
    ElMessage.error('复制失败，请手动选择并复制')
  } finally {
    copyingContactInfo.value = false
  }
}

const loadMoreJobs = async () => {
  if (!hasMore.value) {
    ElMessage.info('已加载全部职位')
    return
  }
  if (loadingMore.value) {
    return // 防止重复点击
  }
  await loadJobs(false)
}

const formatTime = (timeString: string) => {
  const time = new Date(timeString)
  const now = new Date()
  const diff = now.getTime() - time.getTime()
  const minutes = Math.floor(diff / (1000 * 60))
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (minutes < 60) {
    return `${minutes}分钟前`
  } else if (hours < 24) {
    return `${hours}小时前`
  } else {
    return `${days}天前`
  }
}

// 处理图片URL
const getImageUrl = (imagePath?: string) => {
  console.log('PartTime getImageUrl 输入:', imagePath)
  
  // 如果没有图片路径或者是默认图片，返回null
  if (!imagePath || 
      imagePath === '/images/default-company.png' || 
      imagePath.includes('default-company') ||
      imagePath.trim() === '') {
    console.log('PartTime getImageUrl 无有效图片')
    return null
  }
  
  if (imagePath.startsWith('http') || imagePath.startsWith('data:')) {
    console.log('PartTime getImageUrl 返回原始路径:', imagePath)
    return imagePath
  }
  
  const result = imagePath.startsWith('/api') ? imagePath : `/api${imagePath}`
  console.log('PartTime getImageUrl 返回处理后路径:', result)
  return result
}

// 检查是否有有效的logo
const hasValidLogo = (imagePath?: string) => {
  return imagePath && 
         imagePath !== '/images/default-company.png' && 
         !imagePath.includes('default-company') &&
         imagePath.trim() !== ''
}

// 监听筛选条件变化
const handleFilterChange = async () => {
  console.log('筛选条件变化:', filters.value)
  await loadJobs(true)
}

// 清除所有筛选条件
const clearFilters = async () => {
  searchKeyword.value = ''
  filters.value = {
    category: '',
    workTime: '',
    salary: ''
  }
  await loadJobs(true)
}

onMounted(() => {
  // 初始化加载数据
  loadJobs(true)
})

// 监听筛选条件变化
watch(() => filters.value, () => {
  handleFilterChange()
}, { deep: true })

// 监听搜索关键词变化（防抖）
let searchTimer: number | null = null
watch(() => searchKeyword.value, (newValue, oldValue) => {
  if (searchTimer) {
    clearTimeout(searchTimer)
  }
  
  // 如果清空搜索框，立即重新加载
  if (newValue.trim() === '' && oldValue && oldValue.trim() !== '') {
    handleSearch()
    return
  }
  
  // 如果有内容，防抖搜索
  if (newValue.trim() !== '') {
    searchTimer = setTimeout(() => {
      handleSearch()
    }, 800) // 增加防抖时间到800ms
  }
})
</script>

<style scoped>
/* 确保按钮颜色在所有环境下一致 */
:deep(.el-button--primary.copy-btn) {
  --el-color-primary: #409eff;
  --el-color-primary-light-3: #79bbff;
  --el-color-primary-light-5: #a0cfff;
  --el-color-primary-light-7: #c6e2ff;
  --el-color-primary-light-8: #d9ecff;
  --el-color-primary-light-9: #ecf5ff;
  --el-color-primary-dark-2: #337ecc;
}

:deep(.el-button--primary.copy-btn[style*="background"]) {
  /* 当按钮有内联样式时，确保绿色生效 */
  background-color: #67c23a !important;
  border-color: #67c23a !important;
  color: white !important;
}

.parttime-page {
  padding: 0;
  background: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  position: sticky;
  top: 0;
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: white;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.back-btn {
  color: #606266;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.header-center {
  flex: 1;
  display: flex;
  justify-content: center;
  max-width: 400px;
  margin: 0 20px;
}

.search-input {
  width: 100%;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-bar {
  padding: 16px 20px;
  background: white;
  border-bottom: 1px solid #ebeef5;
}

.filter-options {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.filter-options .el-select {
  width: 140px;
}

.job-list-container {
  padding: 20px;
}

.loading-container,
.empty-container {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px 20px;
}

.job-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 20px;
}

.job-card {
  display: flex;
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.job-card:hover {
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
  transform: translateY(-2px);
  border-color: #409eff;
}

/* 左边：公司logo (30%) */
.job-logo {
  width: 30%;
  max-width: 120px;
  margin-right: 20px;
  display: flex;
  align-items: flex-start;
  justify-content: center;
}

.job-logo img {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  border: 1px solid #ebeef5;
}

/* 右边：招聘信息，根据是否有logo调整宽度 */
.job-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.job-info.full-width {
  width: 100%;
}

/* 没有logo时的卡片样式 */
.job-card.no-logo {
  padding: 20px;
}

.job-card.no-logo .job-info {
  width: 100%;
}

.job-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.job-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  flex: 1;
}

.job-salary {
  font-size: 16px;
  font-weight: 600;
  color: #e6a23c;
  margin-left: 12px;
}

.job-company {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.company-name {
  font-size: 14px;
  color: #606266;
}

.job-details {
  display: flex;
  gap: 16px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #909399;
}

.detail-item .el-icon {
  font-size: 14px;
}

.job-description {
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  margin-bottom: 16px;
  display: -webkit-box;
  line-clamp: 2;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.job-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
}

.job-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #909399;
}

.click-hint {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #409eff;
  opacity: 0.7;
  transition: opacity 0.3s ease;
}

.job-card:hover .click-hint {
  opacity: 1;
}

.load-more {
  text-align: center;
  margin-top: 20px;
}

.no-more-tip {
  margin: 20px 0;
}

.no-more-text {
  color: #909399;
  font-size: 13px;
}

/* 联系方式对话框样式 */
:deep(.contact-dialog .el-dialog__header) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 8px 8px 0 0;
  padding: 20px 24px;
}

:deep(.contact-dialog .el-dialog__title) {
  color: white;
  font-weight: 600;
}

:deep(.contact-dialog .el-dialog__headerbtn .el-dialog__close) {
  color: white;
  font-size: 18px;
}

:deep(.contact-dialog .el-dialog__body) {
  padding: 0;
}

.contact-info {
  padding: 8px 0;
}

.contact-header {
  margin-bottom: 20px;
  text-align: center;
  border-bottom: 1px solid #ebeef5;
  padding: 16px 24px;
  background: #f8f9fa;
}

.contact-info .job-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.merchant-name {
  font-size: 14px;
  color: #606266;
}

.contact-details {
  margin: 20px 0;
  padding: 0 24px;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px;
  background: linear-gradient(135deg, #f8fffe 0%, #f0f9ff 100%);
  border-radius: 12px;
  margin-bottom: 12px;
  border: 1px solid #e1f3ff;
  position: relative;
  transition: all 0.3s ease;
}

.contact-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, #409eff, #67c23a);
  border-radius: 12px 12px 0 0;
}

.contact-item:hover {
  background: linear-gradient(135deg, #ecf5ff 0%, #e6f7ff 100%);
  border-color: #409eff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

.contact-item .el-icon {
  color: #409eff;
  font-size: 18px;
  flex-shrink: 0;
}

.no-contact {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px;
  background: linear-gradient(135deg, #fef0f0 0%, #fde2e2 100%);
  border-radius: 12px;
  margin-bottom: 12px;
  color: #f56c6c;
  border: 1px solid #fbc4c4;
}

.contact-text {
  flex: 1;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.contact-note {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 16px 24px;
  background: linear-gradient(135deg, #e1f3d8 0%, #f0f9ff 100%);
  border-radius: 12px;
  font-size: 13px;
  color: #67c23a;
  line-height: 1.4;
  margin-bottom: 16px;
  border-left: 4px solid #67c23a;
}

.contact-note .el-icon {
  color: #67c23a;
  font-size: 16px;
  flex-shrink: 0;
  margin-top: 2px;
}

.contact-tips {
  background: linear-gradient(135deg, #f0f9ff 0%, #e6f7ff 100%);
  padding: 16px 24px;
  border-radius: 12px;
  margin-bottom: 16px;
  border-left: 4px solid #409eff;
}

.contact-tips h4 {
  margin: 0 0 8px 0;
  font-size: 14px;
  color: #409eff;
  font-weight: 600;
}

.contact-tips ul {
  margin: 0;
  padding-left: 16px;
  font-size: 13px;
  color: #606266;
  line-height: 1.5;
}

.contact-tips li {
  margin-bottom: 4px;
}

.contact-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  padding: 16px 24px;
  border-top: 1px solid #ebeef5;
  background: #fafafa;
}

.filter-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #909399;
  font-size: 13px;
  margin-left: 16px;
}

/* 兼职详情对话框样式 */
:deep(.job-detail-dialog .el-dialog__body) {
  padding: 0;
}

.job-detail-content {
  max-height: 70vh;
  overflow-y: auto;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 24px;
  border-bottom: 1px solid #ebeef5;
  background: #f8f9fa;
}

.header-left {
  display: flex;
  gap: 16px;
  flex: 1;
}

.company-logo {
  flex-shrink: 0;
}

.company-logo img {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  object-fit: cover;
  border: 1px solid #ebeef5;
}

.header-info {
  flex: 1;
}

.job-title {
  margin: 0 0 8px 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  line-height: 1.4;
}

.company-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.company-name {
  font-size: 14px;
  color: #606266;
}

.salary-info {
  text-align: right;
}

.salary {
  font-size: 20px;
  font-weight: 600;
  color: #e6a23c;
}

.detail-sections {
  padding: 0 24px 24px;
}

.info-section {
  margin-bottom: 24px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 12px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
}

.info-item .el-icon {
  color: #909399;
  font-size: 16px;
  flex-shrink: 0;
}

.info-item .label {
  color: #606266;
  font-size: 14px;
  min-width: 80px;
}

.info-item .value {
  color: #303133;
  font-size: 14px;
  font-weight: 500;
}

.job-description-full {
  line-height: 1.6;
  color: #606266;
  font-size: 14px;
  white-space: pre-wrap;
  background: #f8f9fa;
  padding: 16px;
  border-radius: 8px;
  border-left: 4px solid #409eff;
}

.contact-section {
  background: #f8f9fa;
  padding: 16px;
  border-radius: 8px;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.contact-item .el-icon {
  color: #409eff;
  font-size: 18px;
}

.contact-text {
  flex: 1;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.publish-info {
  color: #909399;
  font-size: 14px;
}

.detail-actions {
  padding: 16px 24px;
  border-top: 1px solid #ebeef5;
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

.detail-actions .el-button {
  min-width: 100px;
}

/* 联系方式对话框增强样式 */
.copy-btn {
  min-width: 60px;
  height: 32px;
  padding: 0 8px !important;
  border-radius: 4px !important;
  font-size: 12px !important;
  transition: all 0.3s ease !important;
}

.copy-btn.success {
  background: #67c23a !important;
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%) !important;
  border-color: #67c23a !important;
  color: white !important;
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.3) !important;
}

.copy-btn.success:hover {
  background: #85ce61 !important;
  border-color: #85ce61 !important;
  color: white !important;
}

.copy-btn:not(.success):hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.contact-item {
  position: relative;
  transition: all 0.3s ease;
}

.contact-item:hover {
  background: #ecf5ff;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .filter-options {
    flex-direction: column;
    gap: 8px;
    align-items: stretch;
  }
  
  .filter-options .el-select {
    width: 100%;
  }
  
  .job-card {
    flex-direction: column;
    padding: 16px;
  }
  
  .job-logo {
    width: 100%;
    max-width: none;
    margin-right: 0;
    margin-bottom: 16px;
    justify-content: flex-start;
  }
  
  .job-logo img {
    width: 60px;
    height: 60px;
  }
  
  .job-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .job-salary {
    margin-left: 0;
  }
  
  .job-details {
    flex-direction: column;
    gap: 8px;
  }
  
  .job-footer {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }
  
  .job-meta {
    justify-content: space-between;
  }

  /* 详情对话框移动端样式 */
  :deep(.job-detail-dialog) {
    width: 95% !important;
    margin: 5vh auto !important;
  }

  .detail-header {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }

  .header-left {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .detail-actions {
    flex-direction: column;
  }

  .detail-actions .el-button {
    width: 100%;
  }

  /* 联系方式对话框移动端适配 */
  :deep(.contact-dialog) {
    width: 95% !important;
    margin: 10vh auto !important;
  }

  .contact-info {
    padding: 4px 0;
  }

  .contact-header {
    margin-bottom: 16px;
    padding-bottom: 12px;
  }

  .contact-header .job-title {
    font-size: 16px;
    margin-bottom: 6px;
  }

  .merchant-name {
    font-size: 13px;
  }

  .contact-details {
    margin: 16px 0;
  }

  .contact-item {
    flex-direction: column;
    align-items: stretch;
    gap: 8px;
    padding: 10px;
    margin-bottom: 10px;
  }

  .contact-item .contact-text {
    font-size: 14px;
    text-align: center;
    margin-bottom: 8px;
  }

  .copy-btn {
    width: 100%;
    min-width: auto;
    height: 36px;
    font-size: 14px;
  }

  .contact-note {
    flex-direction: column;
    align-items: flex-start;
    gap: 6px;
    padding: 10px;
    font-size: 12px;
    margin-bottom: 12px;
  }

  .contact-tips {
    padding: 12px;
    margin-bottom: 12px;
  }

  .contact-tips h4 {
    font-size: 13px;
    margin-bottom: 6px;
  }

  .contact-tips ul {
    font-size: 12px;
    padding-left: 14px;
  }

  .contact-actions {
    flex-direction: column;
    gap: 8px;
    padding-top: 12px;
  }

  .contact-actions .el-button {
    width: 100%;
    height: 40px;
  }
}
</style>
