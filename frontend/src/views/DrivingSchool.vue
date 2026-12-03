<template>
  <div class="driving-school-page">
    <!-- 二级页面统一头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-button 
          :icon="ArrowLeft" 
          circle 
          @click="$router.back()"
          class="back-btn"
        />
        <span class="page-title">众诚驾校</span>
      </div>
      
      

      <div class="header-right">
        <el-button circle @click="goToProfile">
          <el-icon><User /></el-icon>
        </el-button>
        
        <el-button circle @click="goToAnnouncements">
          <el-icon><Notification /></el-icon>
        </el-button>
        
        <el-button circle @click="goToMessages">
          <el-icon><Message /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 驾校介绍横幅 -->
    <div class="hero-banner">
      <div class="banner-content">
        <h1>众诚驾校</h1>
        <p>万平训练场 总校直营 湖大双校区全覆盖</p>
      </div>
      <div class="banner-image">
        <img src="/images/driving-school-banner1.jpg" alt="驾校横幅" class="banner-image-content">
      </div>
    </div>

    <!-- 哔哩哔哩视频 -->
    <div class="video-section">
      <h3 class="section-title">驾校视频介绍</h3>
      <div class="video-container">
       <iframe src="//player.bilibili.com/player.html?isOutside=true&aid=114935153559091&bvid=BV1wJ8XzLESs&cid=31352162980&p=1" 
       border="0"
       framespacing="0" 
       allowfullscreen="true"
       title="众诚驾校官方视频"
       ></iframe>
      </div>
      <!-- 驾校位置介绍视频 -->
      <div class="video-location-section">
        <h4 class="section-title">驾校位置介绍</h4>
        <div class="video-location-wrapper">
          <video 
            controls 
            poster="/images/driving-school-banner1.jpg" 
            class="driving-location-video"
          >
            <source src="/images/driving-school-video.mp4" type="video/mp4">
            您的浏览器不支持视频播放。
          </video>
        </div>
      </div>
    </div>

    <!-- 路线指引视频 -->
    <div class="route-video-section">
      <h3 class="section-title">路线指引</h3>
      <div class="route-video-container">
        <!-- 优先显示HTML5视频 -->
        <video 
          ref="routeVideo"
          controls 
          preload="none"
          class="route-video"
          poster="/images/driving-school-banner1.jpg"
          @error="handleVideoError"
          @loadstart="handleVideoLoadStart"
          @canplay="handleVideoCanPlay"
          playsinline
          muted
        >
          <source src="/images/driving-school-video.mp4" type="video/mp4">
          您的浏览器不支持 HTML5 视频播放。
        </video>
        
        <!-- 错误处理显示 -->
        <div v-if="videoError" class="video-error">
          <el-alert
            title="视频加载失败"
            :description="videoErrorMessage"
            type="warning"
            show-icon
            :closable="false">
          </el-alert>
          <div class="video-fallback">
            <el-button type="primary" @click="retryVideo">重新加载视频</el-button>
            <el-button type="text" @click="downloadVideo">下载视频</el-button>
          </div>
        </div>
        
        <!-- 加载状态 -->
        <div v-if="videoLoading" class="video-loading">
          <el-icon class="is-loading"><Loading /></el-icon>
          <span>视频加载中...</span>
        </div>
        
        <p class="video-description">观看此视频了解如何到达众诚驾校的详细路线</p>
        
        <!-- 备用方案：直接下载链接 -->
        <div class="video-alternative">
          <p style="margin-top: 12px; font-size: 12px; color: #999; text-align: center;">
            如果视频无法播放，您可以 
            <el-button type="text" size="small" @click="downloadVideo">点击此处下载视频</el-button>
          </p>
        </div>
      </div>
    </div>

    <!-- 驾校特色 -->
    <div class="features-section">
      <h3 class="section-title">驾校特色</h3>
      <div class="features-grid">
        <div class="feature-item">
          <el-icon><Check /></el-icon>
          <span>数十台教练车+数十名教练</span>
        </div>
        <div class="feature-item">
          <el-icon><Check /></el-icon>
          <span>随到随学 无需预约练车时间</span>
        </div>
        <div class="feature-item">
          <el-icon><Check /></el-icon>
          <span>全天早中晚班开放</span>
        </div>
        <div class="feature-item">
          <el-icon><Check /></el-icon>
          <span>报名前接受试乘试驾</span>
        </div>
        <div class="feature-item">
          <el-icon><Check /></el-icon>
          <span>教练20岁出头，温柔细致</span>
        </div>
        <div class="feature-item">
          <el-icon><Check /></el-icon>
          <span>不收礼，不偏袒！最快一个月拿证</span>
        </div>
      </div>
    </div>

    

    <!-- 联系我们 -->
    <div class="contact-section">
      <h3 class="section-title">联系我们</h3>
      <div class="contact-info">
        <div class="contact-item">
          <el-icon class="contact-icon"><Phone /></el-icon>
          <div class="contact-details">
            <div class="contact-label">咨询电话</div>
            <div class="contact-value">000-0000-0000</div>
          </div>
        </div>
        
        <div class="contact-item">
          <el-icon class="contact-icon"><Message /></el-icon>
          <div class="contact-details">
            <div class="contact-label">微信</div>
            <div class="contact-value">000-0000-0000</div>
          </div>
        </div>
        
        <div class="contact-item">
          <el-icon class="contact-icon"><Message /></el-icon>
          <div class="contact-details">
            <div class="contact-label">QQ</div>
            <div class="contact-value">000000000</div>
          </div>
        </div>
        
        <div class="contact-item">
          <el-icon class="contact-icon"><Clock /></el-icon>
          <div class="contact-details">
            <div class="contact-label">营业时间</div>
            <div class="contact-value">周一至周日 8:00-18:00</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  ArrowLeft, 
  User,
  Notification,
  Message,
  Check,
  Phone,
  Clock,
  Loading
} from '@element-plus/icons-vue'

const router = useRouter()

// 响应式数据
const searchKeyword = ref('')

// 视频相关状态
const routeVideo = ref<HTMLVideoElement>()
const videoError = ref(false)
const videoErrorMessage = ref('')
const videoLoading = ref(false)

// 课程套餐
const packages = ref([
  {
    id: 1,
    name: '标准班',
    price: 2000,
    isRecommended: false,
    features: [
      '科目一到科目四全程培训',
      '30学时理论+实操课程',
      '普通教练一对一指导',
      '2次免费补考机会',
      '6个月学车周期'
    ]
  },
  {
    id: 2,
    name: 'VIP班',
    price: 2800,
    isRecommended: true,
    features: [
      '科目一到科目四全程培训',
      '50学时理论+实操课程',
      '金牌教练一对一指导',
      '无限次免费补考机会',
      '4个月学车周期',
      '免费接送服务'
    ]
  },
  {
    id: 3,
    name: '快速班',
    price: 3500,
    isRecommended: false,
    features: [
      '科目一到科目四全程培训',
      '70学时强化课程',
      '首席教练专属指导',
      '无限次免费补考机会',
      '2个月学车周期',
      '专车接送服务',
      '模拟考试优先权'
    ]
  }
])

// 教练团队
const instructors = ref([
  {
    id: 1,
    name: '张教练',
    title: '首席教练',
    avatar: '/images/instructor1.jpg',
    experience: 5,
    students: 800,
    passRate: 98,
    rating: 4.9,
    isGold: true
  },
  {
    id: 2,
    name: '李教练',
    title: '金牌教练',
    avatar: '/images/instructor2.jpg',
    experience: 4,
    students: 600,
    passRate: 96,
    rating: 4.8,
    isGold: true
  },
  {
    id: 3,
    name: '王教练',
    title: '资深教练',
    avatar: '/images/instructor3.jpg',
    experience: 3,
    students: 400,
    passRate: 94,
    rating: 4.7,
    isGold: false
  }
])

// 学员评价
const reviews = ref([
  {
    id: 1,
    name: '张同学',
    avatar: '/images/student1.jpg',
    rating: 5,
    date: new Date('2024-01-15'),
    content: '张教练教得很仔细，每个动作都会反复指导直到我掌握为止。科目二一次过，很感谢！',
    tags: ['教学认真', '一次通过', '态度好']
  },
  {
    id: 2,
    name: '李同学',
    avatar: '/images/student2.jpg',
    rating: 5,
    date: new Date('2024-01-10'),
    content: 'VIP班的服务真的很好，接送很准时，教练也很专业，强烈推荐给想学车的同学！',
    tags: ['服务好', '专业', '值得推荐']
  },
  {
    id: 3,
    name: '王同学',
    avatar: '/images/student3.jpg',
    rating: 4,
    date: new Date('2024-01-05'),
    content: '整个学车过程很顺利，教练很有耐心，驾校环境也不错，价格合理。',
    tags: ['有耐心', '环境好', '价格合理']
  }
])

// 方法
const goToProfile = () => {
  router.push('/profile')
}

const goToAnnouncements = () => {
  router.push('/announcements')
}

const goToMessages = () => {
  router.push('/messages')
}

// 视频处理方法
const handleVideoError = (event: Event) => {
  console.error('视频加载错误:', event)
  videoError.value = true
  videoLoading.value = false
  
  const target = event.target as HTMLVideoElement
  if (target && target.error) {
    switch (target.error.code) {
      case MediaError.MEDIA_ERR_ABORTED:
        videoErrorMessage.value = '视频播放被中断'
        break
      case MediaError.MEDIA_ERR_NETWORK:
        videoErrorMessage.value = '网络错误，无法加载视频'
        break
      case MediaError.MEDIA_ERR_DECODE:
        videoErrorMessage.value = '视频解码错误'
        break
      case MediaError.MEDIA_ERR_SRC_NOT_SUPPORTED:
        videoErrorMessage.value = '不支持的视频格式或文件不存在'
        break
      default:
        videoErrorMessage.value = '视频加载失败，请稍后重试'
    }
  } else {
    videoErrorMessage.value = '视频加载失败，请稍后重试'
  }
}

const handleVideoLoadStart = () => {
  videoLoading.value = true
  videoError.value = false
}

const handleVideoCanPlay = () => {
  videoLoading.value = false
  videoError.value = false
}

const retryVideo = () => {
  if (routeVideo.value) {
    videoError.value = false
    videoLoading.value = true
    routeVideo.value.load()
  }
}

const downloadVideo = () => {
  const link = document.createElement('a')
  link.href = '/images/driving-school-video.mp4'
  link.download = '众诚驾校路线指引.mp4'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

const handleSearch = () => {
  // 搜索逻辑
}

const goToAllPackages = () => {
  router.push('/driving-school/packages')
}

const goToAllInstructors = () => {
  router.push('/driving-school/instructors')
}

const goToAllReviews = () => {
  router.push('/driving-school/reviews')
}

const selectPackage = (id: number) => {
  const pkg = packages.value.find(p => p.id === id)
  if (pkg) {
    router.push(`/driving-school/package/${id}`)
  }
}

const enrollPackage = (id: number) => {
  const pkg = packages.value.find(p => p.id === id)
  if (pkg) {
    ElMessage.success(`已提交${pkg.name}报名申请！我们将尽快联系您`)
  }
}

const goToInstructorDetail = (id: number) => {
  router.push(`/driving-school/instructor/${id}`)
}

const startChat = () => {
  ElMessage.success('正在为您接入在线客服...')
}

const formatDate = (date: Date) => {
  return date.toLocaleDateString('zh-CN')
}

onMounted(() => {
  // 初始化数据
})
</script>

<style scoped>
.video-section {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto 3rem;
  padding: 0 1rem;
}

.video-container {
  width: 100%;
  height: 0;
  padding-bottom: 56.25%; /* 16:9 比例 */
  position: relative;
  overflow: hidden;
}

.video-container iframe {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

.route-video-section {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto 3rem;
  padding: 0 1rem;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.route-video-container {
  padding: 20px;
}

.route-video {
  width: 100%;
  height: auto;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.video-description {
  margin-top: 12px;
  text-align: center;
  color: #666;
  font-size: 14px;
  line-height: 1.5;
}

.video-error {
  margin-top: 16px;
}

.video-fallback {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 12px;
}

.video-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-top: 16px;
  color: #409eff;
  font-size: 14px;
}

.video-loading .el-icon {
  font-size: 16px;
}
.driving-school-page {
  padding: 0;
  background: #f5f7fa;
  min-height: 100vh;
  max-width: 100%;
  overflow-x: hidden;
}

@media (max-width: 1024px) {
  .driving-school-page {
    padding: 0 16px;
  }
  .hero-banner {
  position: relative;
  width: 100%;
  height: 400px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  text-align: center;
  color: #fff;
  background: linear-gradient(rgba(0, 0, 0, 0.5), rgba(0, 0, 0, 0.5));
  margin-bottom: 2rem;
  }
  .features-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .route-video-section {
    margin: 0 auto 2rem;
  }
  
  .route-video-container {
    padding: 16px;
  }
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 2rem;
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 2rem;
  position: sticky;
  top: 0;
  z-index: 100;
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

.hero-banner {
  position: relative;
  width: 100%;
  height: 400px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  text-align: center;
  color: #fff;
  background: linear-gradient(rgba(0, 0, 0, 0.5), rgba(0, 0, 0, 0.5));
  margin-bottom: 2rem;
  overflow: hidden;
}

.banner-content {
  text-align: center;
  color: white;
  z-index: 2;
}

.banner-content h1 {
  font-size: 36px;
  font-weight: bold;
  margin: 0 0 8px 0;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.3);
}

.banner-content p {
  font-size: 16px;
  margin: 0;
  opacity: 0.9;
}

.banner-image {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

.banner-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.placeholder-image {
  width: 100%;
  height: 100%;
  background: rgba(255,255,255,0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255,255,255,0.8);
  font-size: 16px;
}

.features-section {
  padding: 20px;
  background: white;
  margin-top: 12px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 16px;
}



.process-section,
.packages-section,
.instructors-section,
.reviews-section,
.contact-section {
  padding: 20px;
  background: white;
  margin-top: 12px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #333;
  margin-bottom: 1.5rem;
  padding-bottom: 0.5rem;
  border-bottom: 2px solid #f0f0f0;
}

.process-steps {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.step-item {
  display: flex;
  align-items: center;
  gap: 16px;
}

.step-number {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #409eff;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  flex-shrink: 0;
}

.step-content {
  flex: 1;
}

.step-title {
  margin: 0 0 4px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.step-desc {
  margin: 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.4;
}

.packages-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
}

.package-card {
  position: relative;
  border: 2px solid #ebeef5;
  border-radius: 12px;
  padding: 24px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.package-card:hover {
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
  transform: translateY(-2px);
}

.package-card.recommended {
  border-color: #409eff;
  background: linear-gradient(135deg, #f0f7ff 0%, #ffffff 100%);
}

.recommend-badge {
  position: absolute;
  top: -1px;
  right: 20px;
  background: #409eff;
  color: white;
  padding: 4px 12px;
  border-radius: 0 0 8px 8px;
  font-size: 12px;
  font-weight: 600;
}

.package-header {
  text-align: center;
  margin-bottom: 20px;
}

.package-name {
  margin: 0 0 8px 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.package-price {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 2px;
}

.price-symbol {
  font-size: 16px;
  color: #e6a23c;
}

.price-amount {
  font-size: 32px;
  font-weight: 600;
  color: #e6a23c;
}

.package-features {
  margin-bottom: 24px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  font-size: 14px;
  color: #606266;
}

.feature-icon {
  color: #67c23a;
  font-size: 16px;
}

.package-footer .full-width {
  width: 100%;
}

.instructors-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.instructor-card {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.instructor-card:hover {
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
  transform: translateY(-2px);
}

.instructor-avatar {
  position: relative;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  overflow: hidden;
  margin: 0 auto 16px;
}

.instructor-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.gold-badge {
  position: absolute;
  bottom: -2px;
  right: -2px;
  background: #f1c40f;
  color: white;
  padding: 2px 6px;
  border-radius: 8px;
  font-size: 10px;
  font-weight: 600;
}

.instructor-info {
  text-align: center;
}

.instructor-name {
  margin: 0 0 4px 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.instructor-title {
  margin: 0 0 16px 0;
  font-size: 14px;
  color: #909399;
}

.instructor-stats {
  display: flex;
  justify-content: space-around;
  margin-bottom: 16px;
}

.stat-item {
  text-align: center;
}

.stat-label {
  display: block;
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.reviews-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.review-card {
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  padding: 16px;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.reviewer-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.reviewer-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.reviewer-name {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
}

.review-date {
  font-size: 12px;
  color: #909399;
}

.review-content {
  margin-bottom: 12px;
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
}

.review-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.contact-info {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
}

.contact-icon {
  font-size: 24px;
  color: #409eff;
}

.contact-details {
  flex: 1;
}

.contact-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 4px;
}

.contact-value {
  font-size: 15px;
  color: #303133;
  font-weight: 500;
}

/* Element Plus 样式覆盖 */
:deep(.el-rate) {
  height: auto;
}

:deep(.el-rate__text) {
  font-size: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .hero-banner {
  position: relative;
  width: 100%;
  height: 400px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  text-align: center;
  color: #fff;
  background: linear-gradient(rgba(0, 0, 0, 0.5), rgba(0, 0, 0, 0.5));
  margin-bottom: 2rem;
  }
  
  .banner-content h1 {
    font-size: 28px;
  }
  
  .packages-grid {
    grid-template-columns: 1fr;
  }
  
  .instructors-grid {
    grid-template-columns: 1fr;
  }
  
  .contact-info {
    grid-template-columns: 1fr;
  }
  
  .instructor-stats {
    flex-direction: column;
    gap: 8px;
  }
}
.video-location-wrapper {
  width: 100%;
  max-width: 800px;
  margin: 0 auto;
  aspect-ratio: 16/9;
  background: #000;
  border-radius: 16px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}
.driving-location-video {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 16px;
  background: #000;
  display: block;
}
</style>