<template>
  <div class="restaurant-detail" v-loading="loading">
    <div v-if="restaurant">
      <!-- 基本信息卡片 -->
      <el-card class="detail-card">
        <template #header>
          <div class="card-header">
            <span class="restaurant-title">
              {{ restaurant.name }}
              <el-tag v-if="restaurant.isRecommended" type="warning" size="small">推荐</el-tag>
            </span>
            <div class="header-actions">
              <el-button type="primary" @click="handleEdit">
                <el-icon><Edit /></el-icon>编辑
              </el-button>
            </div>
          </div>
        </template>
        
        <div class="restaurant-info">
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="info-item">
                <label>商铺分类：</label>
                <el-tag :type="getCategoryTagType(restaurant.category)">
                  {{ RESTAURANT_CATEGORIES[restaurant.category] || restaurant.category }}
                </el-tag>
              </div>
              
              <div class="info-item">
                <label>商铺位置：</label>
                <span>{{ restaurant.location }}</span>
              </div>
              
              <div class="info-item" v-if="restaurant.phone">
                <label>联系电话：</label>
                <span>{{ restaurant.phone }}</span>
              </div>
              
              <div class="info-item" v-if="restaurant.openingHours">
                <label>营业时间：</label>
                <span>{{ restaurant.openingHours }}</span>
              </div>
            </el-col>
            
            <el-col :span="12">
              <div class="info-item">
                <label>商铺状态：</label>
                <el-tag :type="getStatusTagType(restaurant.status)">
                  {{ RESTAURANT_STATUS[restaurant.status] }}
                </el-tag>
              </div>
              
              <div class="info-item">
                <label>评分评价：</label>
                <div class="rating-display">
                  <el-rate 
                    :model-value="restaurant.rating || 5.0" 
                    disabled 
                    show-score
                    score-template="{value} 分"
                  />
                  <span class="review-count">({{ restaurant.reviewCount || 0 }}条评价)</span>
                </div>
              </div>
              
              <div class="info-item" v-if="restaurant.averagePrice">
                <label>人均价格：</label>
                <span class="price-display">¥{{ (restaurant.averagePrice / 100).toFixed(0) }}</span>
              </div>
              
              <div class="info-item">
                <label>创建时间：</label>
                <span>{{ formatDateTime(restaurant.createTime) }}</span>
              </div>
            </el-col>
          </el-row>
          
          <div class="info-item" v-if="restaurant.description">
            <label>商铺描述：</label>
            <div class="description">{{ restaurant.description }}</div>
          </div>
          
          <div class="info-item" v-if="restaurant.blackCardBenefits">
            <label>黑卡权益：</label>
            <div class="black-card-benefits">
              <el-tag type="warning" effect="plain">
                <el-icon><CreditCard /></el-icon>
                {{ restaurant.blackCardBenefits }}
              </el-tag>
            </div>
          </div>
          
          <!-- 标签展示 -->
          <div class="info-item" v-if="tags.length">
            <label>商铺标签：</label>
            <div class="tags-display">
              <el-tag 
                v-for="tag in tags" 
                :key="tag" 
                size="small"
                effect="plain"
                style="margin-right: 8px; margin-bottom: 4px;"
              >
                {{ tag }}
              </el-tag>
            </div>
          </div>
        </div>
      </el-card>
      
      <!-- 商铺图片 -->
      <el-card class="detail-card" v-if="images.length">
        <template #header>
          <span>商铺图片</span>
        </template>
        
        <div class="images-gallery">
          <div 
            v-for="(image, index) in images" 
            :key="index"
            class="image-item"
            @click="handlePreviewImage(index)"
          >
            <el-image
              :src="image"
              :alt="`商铺图片${index + 1}`"
              fit="cover"
              lazy
              :preview-src-list="images"
              :initial-index="index"
            >
              <template #error>
                <div class="image-error">
                  <el-icon><Picture /></el-icon>
                  <span>加载失败</span>
                </div>
              </template>
            </el-image>
          </div>
        </div>
      </el-card>
      
      <!-- 用户评价 -->
      <el-card class="detail-card">
        <template #header>
          <div class="card-header">
            <span>用户评价 ({{ reviewTotal }})</span>
            <el-button @click="fetchReviews" :loading="reviewsLoading">
              <el-icon><Refresh /></el-icon>刷新
            </el-button>
          </div>
        </template>
        
        <div v-if="reviews.length === 0 && !reviewsLoading" class="no-reviews">
          <el-empty description="暂无用户评价" />
        </div>
        
        <div v-else class="reviews-list" v-loading="reviewsLoading">
          <div v-for="review in reviews" :key="review.id" class="review-item">
            <div class="review-header">
              <div class="user-info">
                <el-avatar :src="review.userAvatar" :size="32">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <div class="user-details">
                  <div class="username">{{ review.userName }}</div>
                  <div class="review-time">{{ formatDateTime(review.createTime) }}</div>
                </div>
              </div>
              
              <div class="review-actions">
                <el-button 
                  link 
                  type="danger" 
                  size="small"
                  @click="handleDeleteReview(review)"
                >
                  <el-icon><Delete /></el-icon>删除
                </el-button>
              </div>
            </div>
            
            <div class="review-content">
              <div class="review-rating">
                <el-rate :model-value="review.rating" disabled />
                <span class="rating-text">{{ review.rating }}分</span>
                <span v-if="review.averagePrice" class="price-text">
                  人均 ¥{{ (review.averagePrice / 100).toFixed(0) }}
                </span>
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
          
          <!-- 评论分页 -->
          <div class="reviews-pagination" v-if="reviewTotal > reviewPageSize">
            <el-pagination
              v-model:current-page="reviewCurrentPage"
              :page-size="reviewPageSize"
              :total="reviewTotal"
              layout="prev, pager, next"
              @current-change="fetchReviews"
            />
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Edit, Delete, Refresh, Picture, User, CreditCard 
} from '@element-plus/icons-vue'

// 引入API和常量
import { 
  getRestaurantReviews,
  deleteRestaurantReview,
  RESTAURANT_CATEGORIES,
  RESTAURANT_STATUS
} from '@/api/food'

// Props
const props = defineProps({
  restaurant: {
    type: Object,
    required: true
  }
})

// Emits
const emit = defineEmits(['edit', 'close'])

// 响应式数据
const loading = ref(false)
const reviewsLoading = ref(false)
const reviews = ref([])
const reviewTotal = ref(0)
const reviewCurrentPage = ref(1)
const reviewPageSize = ref(10)

// 计算属性
const images = computed(() => {
  if (!props.restaurant?.images) return []
  try {
    return typeof props.restaurant.images === 'string' 
      ? JSON.parse(props.restaurant.images) 
      : props.restaurant.images
  } catch (e) {
    return []
  }
})

const tags = computed(() => {
  if (!props.restaurant?.tags) return []
  try {
    return typeof props.restaurant.tags === 'string'
      ? JSON.parse(props.restaurant.tags)
      : props.restaurant.tags
  } catch (e) {
    return []
  }
})

// 方法
const fetchReviews = async () => {
  if (!props.restaurant?.id) return
  
  try {
    reviewsLoading.value = true
    const response = await getRestaurantReviews(props.restaurant.id, {
      current: reviewCurrentPage.value - 1,
      size: reviewPageSize.value
    })
    
    reviews.value = response.data.content || []
    reviewTotal.value = response.data.totalElements || 0
  } catch (error) {
    console.error('获取评价失败:', error)
    ElMessage.error('获取评价失败')
  } finally {
    reviewsLoading.value = false
  }
}

const handleDeleteReview = async (review) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除用户 "${review.userName}" 的评价吗？`,
      '确认删除',
      {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await deleteRestaurantReview(review.id)
    ElMessage.success('删除评价成功')
    await fetchReviews()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除评价失败:', error)
      ElMessage.error('删除评价失败')
    }
  }
}

const handleEdit = () => {
  emit('edit', props.restaurant)
}

const handlePreviewImage = (index) => {
  // 图片预览由el-image组件自动处理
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

// 工具方法
const getCategoryTagType = (category) => {
  const typeMap = {
    campusfood: 'primary',
    drinks: 'success',
    mainfood: 'warning',
    snacks: 'info',
    life: 'primary',
    nightmarket: 'warning',
    entertainment: 'success'
  }
  return typeMap[category] || ''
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
  if (!dateTime) return '-'
  return new Date(dateTime).toLocaleString('zh-CN')
}

// 生命周期
onMounted(() => {
  fetchReviews()
})
</script>

<style scoped>
.restaurant-detail {
  max-height: 70vh;
  overflow-y: auto;
}

.detail-card {
  margin-bottom: 20px;
}

.detail-card:last-child {
  margin-bottom: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.restaurant-title {
  font-size: 18px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 10px;
}

.restaurant-info {
  line-height: 1.6;
}

.info-item {
  margin-bottom: 16px;
}

.info-item:last-child {
  margin-bottom: 0;
}

.info-item label {
  font-weight: 500;
  color: #666;
  margin-right: 8px;
  min-width: 80px;
  display: inline-block;
}

.description {
  margin-top: 4px;
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 4px;
  line-height: 1.5;
}

.black-card-benefits {
  margin-top: 4px;
}

.tags-display {
  margin-top: 4px;
}

.rating-display {
  display: flex;
  align-items: center;
  gap: 8px;
}

.review-count {
  font-size: 14px;
  color: #999;
}

.price-display {
  color: #e6a23c;
  font-weight: bold;
  font-size: 16px;
}

/* 图片展示 */
.images-gallery {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px;
}

.image-item {
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
}

.image-item .el-image {
  width: 100%;
  height: 150px;
  transition: transform 0.3s;
}

.image-item:hover .el-image {
  transform: scale(1.05);
}

.image-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #999;
  background: #f5f7fa;
}

/* 评价列表 */
.no-reviews {
  padding: 40px 0;
}

.review-item {
  padding: 16px;
  border: 1px solid #eee;
  border-radius: 8px;
  margin-bottom: 12px;
}

.review-item:last-child {
  margin-bottom: 0;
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
  margin-bottom: 8px;
}

.rating-text {
  font-weight: 500;
}

.price-text {
  color: #e6a23c;
  font-size: 14px;
}

.review-comment {
  color: #666;
  line-height: 1.5;
  margin-bottom: 8px;
}

.review-images {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.review-image {
  width: 60px;
  height: 60px;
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

.reviews-pagination {
  margin-top: 20px;
  text-align: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .images-gallery {
    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  }
  
  .review-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .review-actions {
    align-self: flex-end;
  }
}
</style>
