<template>
  <div class="restaurant-detail-page">
    <div v-if="restaurant" class="page-content">
      <!-- 商铺头部信息 -->
      <div class="restaurant-header">
        <div class="header-background">
          <el-image
            v-if="getCoverImage()"
            :src="getCoverImage()"
            :alt="restaurant.name"
            fit="cover"
            class="header-bg-image"
          />
          <div class="header-overlay"></div>
        </div>
        
        <div class="header-content">
          <div class="restaurant-basic-info">
            <div class="basic-left">
              <h1 class="restaurant-title">{{ restaurant.name }}</h1>
              <div class="restaurant-subtitle">{{ restaurant.description || '暂无描述' }}</div>
              
              <div class="restaurant-tags" v-if="getRestaurantTags().length">
                <el-tag 
                  v-for="tag in getRestaurantTags()" 
                  :key="tag"
                  effect="light"
                  size="small"
                >
                  {{ tag }}
                </el-tag>
              </div>
            </div>
            
            <div class="basic-right">
              <div class="rating-section">
                <div class="rating-score">{{ restaurant.rating || 5.0 }}</div>
                <div class="rating-details">
                  <el-rate 
                    :model-value="restaurant.rating || 5.0" 
                    disabled 
                    show-score 
                    score-template="{value} 分"
                  />
                  <div class="review-count">{{ restaurant.reviewCount || 0 }}条评价</div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 商铺信息卡片 -->
          <div class="info-cards">
            <div class="info-card">
              <el-icon class="card-icon"><Location /></el-icon>
              <div class="card-content">
                <div class="card-label">位置</div>
                <div class="card-value">{{ restaurant.location }}</div>
              </div>
            </div>
            
            <div class="info-card" v-if="restaurant.phone">
              <el-icon class="card-icon"><Phone /></el-icon>
              <div class="card-content">
                <div class="card-label">电话</div>
                <div class="card-value">{{ restaurant.phone }}</div>
              </div>
            </div>
            
            <div class="info-card" v-if="restaurant.openingHours">
              <el-icon class="card-icon"><Clock /></el-icon>
              <div class="card-content">
                <div class="card-label">营业时间</div>
                <div class="card-value">{{ restaurant.openingHours }}</div>
              </div>
            </div>
            
            <div class="info-card" v-if="restaurant.averagePrice">
              <el-icon class="card-icon"><Coin /></el-icon>
              <div class="card-content">
                <div class="card-label">人均消费</div>
                <div class="card-value price">¥{{ (restaurant.averagePrice / 100).toFixed(0) }}</div>
              </div>
            </div>
          </div>
          
          <!-- 黑卡权益 -->
          <div v-if="restaurant.blackCardBenefits && userStore.user?.isBlueCard" class="black-card-section">
            <div class="black-card-header">
              <el-icon><CreditCard /></el-icon>
              <span>黑卡专享权益</span>
            </div>
            <div class="black-card-content">{{ restaurant.blackCardBenefits }}</div>
          </div>
        </div>
      </div>
      
      <!-- 主要内容区域 -->
      <div class="main-content">
        <div class="content-container">
          <!-- 左侧内容 -->
          <div class="left-content">
            <!-- 商铺图片展示 -->
            <div v-if="getRestaurantImages().length" class="section-card">
              <h3 class="section-title">商铺环境</h3>
              <div class="images-gallery">
                <div 
                  v-for="(image, index) in getRestaurantImages()" 
                  :key="index"
                  class="gallery-item"
                >
                  <el-image
                    :src="image"
                    :alt="`商铺图片${index + 1}`"
                    fit="cover"
                    lazy
                    :preview-src-list="getRestaurantImages()"
                    :initial-index="index"
                    preview-teleported
                  >
                    <template #error>
                      <div class="image-error">
                        <el-icon><Picture /></el-icon>
                      </div>
                    </template>
                  </el-image>
                </div>
              </div>
            </div>
            
            <!-- 用户评价区域 -->
            <div class="section-card">
              <div class="section-header">
                <h3 class="section-title">用户评价 ({{ reviewTotal }})</h3>
                <el-button 
                  v-if="userStore.userInfo" 
                  type="primary" 
                  @click="handleReviewClick"
                >
                  写评价
                </el-button>
                <el-button 
                  v-else
                  type="primary" 
                  @click="() => { ElMessage.info('请先登录才能发表评价'); router.push('/login') }"
                >
                  登录评价
                </el-button>
              </div>
              
              <!-- 评价统计 -->
              <div class="review-stats" v-if="reviewTotal > 0">
                <div class="stats-left">
                  <div class="overall-rating">
                    <div class="rating-number">{{ restaurant.rating || 5.0 }}</div>
                    <div class="rating-stars">
                      <el-rate :model-value="restaurant.rating || 5.0" disabled />
                      <span class="total-reviews">共{{ reviewTotal }}条评价</span>
                    </div>
                  </div>
                </div>
                
                <div class="stats-right" v-if="restaurant.averagePrice">
                  <div class="average-price-stat">
                    <div class="price-number">¥{{ (restaurant.averagePrice / 100).toFixed(0) }}</div>
                    <div class="price-label">人均消费</div>
                  </div>
                </div>
              </div>
              
              <!-- 评价列表 -->
              <div class="reviews-list" v-loading="reviewsLoading">
                <div v-if="reviews.length === 0 && !reviewsLoading" class="no-reviews">
                  <el-empty description="暂无评价，来写第一条评价吧～" />
                </div>
                
                <div v-else>
                  <div v-for="review in reviews" :key="review.id" class="review-item">
                    <div class="review-header">
                      <div class="user-info">
                        <el-avatar :src="review.userAvatar" :size="40">
                          <el-icon><User /></el-icon>
                        </el-avatar>
                        <div class="user-details">
                          <div class="username">{{ review.userName }}</div>
                          <div class="review-time">{{ formatDateTime(review.createTime) }}</div>
                        </div>
                      </div>
                      
                      <div class="review-rating">
                        <el-rate :model-value="review.rating" disabled size="small" />
                        <span class="rating-text">{{ review.rating }}分</span>
                      </div>
                    </div>
                    
                    <div class="review-content">
                      <div v-if="review.averagePrice" class="review-price">
                        人均消费：¥{{ (review.averagePrice / 100).toFixed(0) }}
                      </div>
                      
                      <div v-if="review.comment" class="review-comment">
                        {{ review.comment }}
                      </div>
                      
                      <!-- 评价图片 -->
                      <div v-if="getReviewImages(review).length" class="review-images">
                        <el-image
                          v-for="(img, index) in getReviewImages(review)"
                          :key="index"
                          :src="img"
                          class="review-image"
                          fit="cover"
                          :preview-src-list="getReviewImages(review)"
                          :initial-index="index"
                        >
                          <template #error>
                            <div class="image-error-small">
                              <el-icon><Picture /></el-icon>
                            </div>
                          </template>
                        </el-image>
                      </div>
                    </div>
                  </div>
                  
                  <!-- 加载更多 -->
                  <div class="load-more" v-if="reviewTotal > reviews.length">
                    <el-button @click="loadMoreReviews" :loading="reviewsLoading">
                      加载更多评价
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 右侧侧边栏 -->
          <div class="right-sidebar">
            <!-- 商铺状态 -->
            <div class="sidebar-card">
              <div class="status-section">
                <div class="status-header">营业状态</div>
                <el-tag 
                  :type="getStatusTagType(restaurant.status)"
                  size="large"
                >
                  {{ RESTAURANT_STATUS[restaurant.status] }}
                </el-tag>
              </div>
            </div>
            
            <!-- 快捷操作 -->
            <div class="sidebar-card">
              <div class="quick-actions">
                <h4>快捷操作</h4>
                
                <el-button 
                  v-if="restaurant.phone" 
                  type="success" 
                  :icon="Phone" 
                  @click="callRestaurant"
                  block
                >
                  拨打电话
                </el-button>
                
                <el-button 
                  type="primary" 
                  :icon="Location" 
                  @click="showLocation"
                  block
                >
                  查看位置
                </el-button>
                
                <el-button 
                  v-if="userStore.userInfo"
                  type="warning" 
                  :icon="Star" 
                  @click="handleReviewClick"
                  block
                >
                  写评价
                </el-button>
              </div>
            </div>
            
            <!-- 分享 -->
            <div class="sidebar-card">
              <div class="share-section">
                <h4>分享给朋友</h4>
                <div class="share-buttons">
                  <el-button :icon="Share" circle @click="shareRestaurant" />
                  <el-button :icon="Link" circle @click="copyLink" />
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 加载状态 -->
    <div v-else-if="loading" class="loading-state">
      <el-skeleton :rows="8" animated />
    </div>
    
    <!-- 错误状态 -->
    <div v-else class="error-state">
      <el-result
        icon="error"
        title="商铺不存在"
        sub-title="抱歉，您访问的商铺信息不存在或已被删除"
      >
        <template #extra>
          <el-button type="primary" @click="goBack">返回上一页</el-button>
        </template>
      </el-result>
    </div>
    
    <!-- 评价对话框 -->
    <ReviewDialog
      v-model="showReviewDialog"
      :restaurant="restaurant"
      @success="handleReviewSuccess"
    />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  Location, Phone, Clock, Coin, CreditCard, Picture, User, Star, Share, Link
} from '@element-plus/icons-vue'

// 引入API、store和组件
import { 
  getRestaurantById, 
  getRestaurantReviews,
  RESTAURANT_STATUS
} from '@/api/food'
import { useUserStore } from '@/stores/user'
import { getAuthStatus } from '@/api/user'
import ReviewDialog from '@/components/restaurant/ReviewDialog.vue'
import { processImageArray, getCoverImageUrl } from '@/utils/image'

// 路由和store
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const loading = ref(true)
const restaurant = ref(null)
const reviews = ref([])
const reviewsLoading = ref(false)
const reviewTotal = ref(0)
const reviewCurrentPage = ref(1)
const reviewPageSize = ref(10)
const showReviewDialog = ref(false)
// 认证状态
const authStatus = ref(null)

// 计算用户是否已完成学生认证（使用最新的认证状态）
const isStudentVerified = computed(() => {
  // 优先使用 authStatus 的数据（更准确）
  if (authStatus.value !== null) {
    return authStatus.value.isStudent === true
  }
  // 降级使用 userStore 中的数据
  return userStore.userInfo?.isStudentVerified === true
})

// 方法
// 加载用户认证状态
const loadAuthStatus = async () => {
  try {
    console.log('🔍 RestaurantDetail页面：获取认证状态...')
    const response = await getAuthStatus()
    
    // 解析响应数据 
    let responseData
    if (response.data?.data) {
      responseData = response.data
    } else if (response.data) {
      responseData = response.data
    } else {
      responseData = response
    }
    
    if (responseData && responseData.code === 200) {
      authStatus.value = responseData.data
      console.log('✅ RestaurantDetail页面：认证状态数据加载成功:', authStatus.value)
    } else {
      console.warn('⚠️ RestaurantDetail页面：认证状态响应格式异常:', responseData)
      authStatus.value = {
        isStudent: false,
        isBlueCard: false
      }
    }
  } catch (error) {
    console.error('❌ RestaurantDetail页面：获取认证状态失败:', error)
    // 设置默认的认证状态，不影响页面正常显示
    authStatus.value = {
      isStudent: false,
      isBlueCard: false
    }
  }
}

const fetchRestaurant = async () => {
  try {
    loading.value = true
    const response = await getRestaurantById(route.params.id)
    restaurant.value = response.data
  } catch (error) {
    console.error('获取商铺详情失败:', error)
    ElMessage.error('获取商铺详情失败')
  } finally {
    loading.value = false
  }
}

const fetchReviews = async (append = false) => {
  if (!restaurant.value?.id) return
  
  try {
    reviewsLoading.value = true
    const response = await getRestaurantReviews(restaurant.value.id, {
      current: reviewCurrentPage.value - 1,
      size: reviewPageSize.value
    })
    
    const newReviews = response.data.content || []
    
    if (append) {
      reviews.value.push(...newReviews)
    } else {
      reviews.value = newReviews
    }
    
    reviewTotal.value = response.data.totalElements || 0
  } catch (error) {
    console.error('获取评价失败:', error)
    ElMessage.error('获取评价失败')
  } finally {
    reviewsLoading.value = false
  }
}

const loadMoreReviews = async () => {
  reviewCurrentPage.value++
  await fetchReviews(true)
}

const handleReviewSuccess = () => {
  showReviewDialog.value = false
  reviewCurrentPage.value = 1
  fetchReviews()
  fetchRestaurant() // 重新获取商铺信息以更新统计数据
}

// 处理评价按钮点击
const handleReviewClick = () => {
  // 检查用户是否已登录
  if (!userStore.userInfo?.id) {
    ElMessage.info('请先登录才能发表评价')
    router.push('/login')
    return
  }
  
  // 检查用户是否已完成学生认证
  if (!isStudentVerified.value) {
    ElMessage.warning('请先完成学生身份认证后才能发表评价')
    router.push('/profile')
    return
  }
  
  // 打开评价对话框
  showReviewDialog.value = true
}

// 工具方法
const getCoverImage = () => {
  if (!restaurant.value?.images) return ''
  return getCoverImageUrl(restaurant.value.images)
}

const getRestaurantImages = () => {
  if (!restaurant.value?.images) return []
  return processImageArray(restaurant.value.images)
}

const getRestaurantTags = () => {
  if (!restaurant.value?.tags) return []
  
  try {
    return typeof restaurant.value.tags === 'string'
      ? JSON.parse(restaurant.value.tags)
      : restaurant.value.tags
  } catch (e) {
    return []
  }
}

const getReviewImages = (review) => {
  if (!review.reviewImages) return []
  try {
    return typeof review.reviewImages === 'string'
      ? JSON.parse(review.reviewImages)
      : review.reviewImages
  } catch (e) {
    return []
  }
}

const getStatusTagType = (status) => {
  const typeMap = {
    0: 'danger',  // 停业
    1: 'success', // 营业
    2: 'warning'  // 维护中
  }
  return typeMap[status] || ''
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return new Date(dateTime).toLocaleString('zh-CN')
}

// 交互方法
const callRestaurant = () => {
  if (restaurant.value?.phone) {
    window.location.href = `tel:${restaurant.value.phone}`
  }
}

const showLocation = () => {
  ElMessage.info(`位置：${restaurant.value.location}`)
  // 这里可以集成地图API显示具体位置
}

const shareRestaurant = () => {
  if (navigator.share) {
    navigator.share({
      title: restaurant.value.name,
      text: restaurant.value.description,
      url: window.location.href
    })
  } else {
    copyLink()
  }
}

const copyLink = () => {
  navigator.clipboard.writeText(window.location.href).then(() => {
    ElMessage.success('链接已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

const goBack = () => {
  router.back()
}

// 生命周期
onMounted(async () => {
  // 同时加载认证状态和商铺信息
  await Promise.all([
    loadAuthStatus(),
    fetchRestaurant()
  ])
  if (restaurant.value) {
    await fetchReviews()
  }
})

// 设置页面标题
computed(() => {
  if (restaurant.value) {
    document.title = `${restaurant.value.name} - 湖大萧云`
  }
})
</script>

<style scoped>
.restaurant-detail-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.restaurant-header {
  position: relative;
  background: white;
  margin-bottom: 20px;
}

.header-background {
  position: relative;
  height: 300px;
  overflow: hidden;
}

.header-bg-image {
  width: 100%;
  height: 100%;
}

.header-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to bottom, rgba(0,0,0,0.3), rgba(0,0,0,0.6));
}

.header-content {
  position: relative;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.restaurant-basic-info {
  position: absolute;
  bottom: 80px;
  left: 20px;
  right: 20px;
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
}

.restaurant-title {
  font-size: 36px;
  font-weight: bold;
  margin: 0 0 8px 0;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.5);
}

.restaurant-subtitle {
  font-size: 16px;
  opacity: 0.9;
  margin-bottom: 12px;
  text-shadow: 1px 1px 2px rgba(0,0,0,0.5);
}

.restaurant-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.rating-section {
  text-align: right;
}

.rating-score {
  font-size: 48px;
  font-weight: bold;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.5);
}

.rating-details {
  margin-top: 8px;
}

.review-count {
  font-size: 14px;
  opacity: 0.9;
  margin-top: 4px;
}

.info-cards {
  position: absolute;
  bottom: -60px;
  left: 20px;
  right: 20px;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  z-index: 10;
}

.info-card {
  background: white;
  padding: 16px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  display: flex;
  align-items: center;
  gap: 12px;
}

.card-icon {
  font-size: 24px;
  color: #409eff;
}

.card-content {
  flex: 1;
}

.card-label {
  font-size: 12px;
  color: #999;
  margin-bottom: 2px;
}

.card-value {
  font-size: 14px;
  font-weight: 500;
  color: #2d3748;
}

.card-value.price {
  color: #e53e3e;
  font-size: 16px;
  font-weight: bold;
}

.black-card-section {
  position: absolute;
  bottom: -140px;
  left: 20px;
  right: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 16px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.black-card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: bold;
  margin-bottom: 8px;
}

.black-card-content {
  font-size: 14px;
  opacity: 0.9;
}

.main-content {
  margin-top: 140px; /* 为悬浮卡片留出空间 */
}

.content-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 20px;
}

.section-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.section-title {
  font-size: 20px;
  font-weight: bold;
  color: #2d3748;
  margin: 0 0 20px 0;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.images-gallery {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px;
}

.gallery-item {
  aspect-ratio: 16/9;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
}

.gallery-item .el-image {
  width: 100%;
  height: 100%;
  transition: transform 0.3s;
}

.gallery-item:hover .el-image {
  transform: scale(1.05);
}

.image-error {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #ccc;
  background: #f5f7fa;
}

.review-stats {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 20px;
}

.overall-rating {
  display: flex;
  align-items: center;
  gap: 16px;
}

.rating-number {
  font-size: 48px;
  font-weight: bold;
  color: #f4b400;
}

.rating-stars .total-reviews {
  display: block;
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.average-price-stat {
  text-align: center;
}

.price-number {
  font-size: 24px;
  font-weight: bold;
  color: #e53e3e;
}

.price-label {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.review-item {
  padding: 20px;
  border-bottom: 1px solid #eee;
}

.review-item:last-child {
  border-bottom: none;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-details {
  line-height: 1.4;
}

.username {
  font-weight: 500;
}

.review-time {
  font-size: 12px;
  color: #999;
}

.review-rating {
  display: flex;
  align-items: center;
  gap: 8px;
}

.rating-text {
  font-weight: 500;
  color: #f4b400;
}

.review-content {
  padding-left: 52px;
}

.review-price {
  color: #e53e3e;
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 8px;
}

.review-comment {
  color: #4a5568;
  line-height: 1.6;
  margin-bottom: 12px;
}

.review-images {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.review-image {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  cursor: pointer;
}

.image-error-small {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: #ccc;
  background: #f5f7fa;
}

.load-more {
  text-align: center;
  margin-top: 20px;
}

.no-reviews {
  padding: 40px 0;
}

.sidebar-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.status-section .status-header {
  font-size: 16px;
  font-weight: 500;
  color: #2d3748;
  margin-bottom: 12px;
}

.quick-actions h4,
.share-section h4 {
  font-size: 16px;
  font-weight: 500;
  color: #2d3748;
  margin: 0 0 16px 0;
}

.quick-actions .el-button {
  margin-bottom: 8px;
}

.share-buttons {
  display: flex;
  gap: 8px;
}

.loading-state,
.error-state {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .content-container {
    grid-template-columns: 1fr;
  }
  
  .right-sidebar {
    order: -1;
  }
  
  .info-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .restaurant-title {
    font-size: 24px;
  }
  
  .restaurant-basic-info {
    flex-direction: column;
    align-items: flex-start;
    bottom: 40px;
  }
  
  .rating-section {
    text-align: left;
    margin-top: 16px;
  }
  
  .rating-score {
    font-size: 32px;
  }
  
  .info-cards {
    grid-template-columns: repeat(2, 1fr);
    bottom: -200px;
    gap: 8px;
  }
  
  .info-card {
    padding: 10px;
    border-radius: 6px;
    flex-direction: column;
    text-align: center;
    gap: 6px;
  }
  
  .card-icon {
    font-size: 18px;
    align-self: center;
  }
  
  .card-content {
    font-size: 12px;
    text-align: center;
  }
  
  .card-label {
    font-size: 10px;
    margin-bottom: 2px;
    color: #999;
  }
  
  .card-value {
    font-size: 12px;
    font-weight: 600;
  }
  
  .card-value.price {
    font-size: 13px;
    color: #e53e3e;
  }
  
  .main-content {
    margin-top: 220px;
  }
  
  .images-gallery {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .review-stats {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }
  
  .review-content {
    padding-left: 0;
    margin-top: 12px;
  }
  
  /* 移动端侧边栏优化 */
  .sidebar-card {
    padding: 12px;
    margin-bottom: 8px;
  }
  
  .sidebar-card h4 {
    font-size: 14px;
    margin-bottom: 10px;
  }
  
  .status-section .status-header {
    font-size: 14px;
    margin-bottom: 8px;
  }
  
  .status-section .el-tag {
    font-size: 12px;
    padding: 2px 8px;
  }
  
  /* 快捷操作按钮紧凑化 */
  .quick-actions .el-button {
    font-size: 12px;
    padding: 6px 12px;
    margin-bottom: 6px;
    height: auto;
  }
  
  .quick-actions .el-button .el-icon {
    font-size: 14px;
    margin-right: 4px;
  }
  
  /* 分享按钮紧凑化 */
  .share-buttons .el-button {
    width: 32px;
    height: 32px;
    padding: 0;
  }
  
  .share-buttons .el-button .el-icon {
    font-size: 16px;
  }
  
  /* 商铺环境和评价区域优化 */
  .section-card {
    padding: 16px;
    margin-bottom: 12px;
  }
  
  .section-title {
    font-size: 18px;
    margin-bottom: 16px;
  }
  
  .section-header {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }
  
  .section-header .el-button {
    font-size: 14px;
    padding: 8px 16px;
  }
}

/* 更小屏幕的进一步优化 */
@media (max-width: 480px) {
  .info-cards {
    bottom: -120px;
    grid-template-columns: repeat(2, 1fr);
    gap: 6px;
  }
  
  .info-card {
    padding: 8px;
    min-height: 60px;
    justify-content: center;
  }
  
  .card-icon {
    font-size: 16px;
  }
  
  .card-content {
    font-size: 11px;
  }
  
  .card-label {
    font-size: 9px;
    margin-bottom: 1px;
  }
  
  .card-value {
    font-size: 11px;
  }
  
  .card-value.price {
    font-size: 12px;
  }
  
  .main-content {
    margin-top: 140px;
  }
  
  .images-gallery {
    grid-template-columns: 1fr;
    gap: 8px;
  }
  
  /* 进一步压缩侧边栏 */
  .right-sidebar {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 8px;
  }
  
  .sidebar-card {
    padding: 10px;
  }
  
  .quick-actions {
    display: grid;
    grid-template-columns: 1fr;
    gap: 4px;
  }
  
  .quick-actions h4 {
    margin-bottom: 8px;
  }
  
  .quick-actions .el-button {
    font-size: 11px;
    padding: 4px 8px;
    margin-bottom: 4px;
  }
  
  /* 分享区域横向排列 */
  .share-section {
    display: flex;
    flex-direction: column;
    align-items: center;
  }
  
  .share-section h4 {
    margin-bottom: 6px;
    font-size: 12px;
  }
  
  .share-buttons {
    justify-content: center;
  }
  
  .share-buttons .el-button {
    width: 28px;
    height: 28px;
  }
}
</style>
