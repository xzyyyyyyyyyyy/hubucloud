<template>
  <div class="restaurant-category-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">{{ categoryTitle }}</h1>
        <p class="page-subtitle">{{ categorySubtitle }}</p>
      </div>
      
      <!-- 搜索栏 -->
      <div class="search-section">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索商铺名称..."
          clearable
          @clear="handleSearch"
          @keyup.enter="handleSearch"
          size="large"
          class="search-input"
        >
          <template #append>
            <el-button @click="handleSearch" :icon="Search">搜索</el-button>
          </template>
        </el-input>
      </div>
    </div>

    <!-- 筛选和排序 -->
    <div class="filter-section">
      <div class="filter-left">
        <el-radio-group v-model="sortBy" @change="handleSortChange">
          <el-radio-button label="rating">评分最高</el-radio-button>
          <el-radio-button label="reviews">评价最多</el-radio-button>
          <el-radio-button label="price_asc">价格最低</el-radio-button>
        </el-radio-group>
      </div>
      
      <div class="filter-right">
        <el-select v-model="priceRange" placeholder="价格区间" clearable @change="handlePriceFilter">
          <el-option label="不限价格" value="" />
          <el-option label="20元以下" value="0-20" />
          <el-option label="20-50元" value="20-50" />
          <el-option label="50-100元" value="50-100" />
          <el-option label="100元以上" value="100-999" />
        </el-select>
      </div>
    </div>

    <!-- 商铺列表 -->
    <div class="restaurants-grid" v-loading="loading">
      <div 
        v-for="restaurant in restaurants" 
        :key="restaurant.id"
        class="restaurant-card"
        @click="goToRestaurantDetail(restaurant.id)"
      >
        <!-- 商铺图片 -->
        <div class="restaurant-image">
          <el-image
            :src="getRestaurantCover(restaurant)"
            :alt="restaurant.name"
            fit="cover"
            lazy
          >
            <template #error>
              <div class="image-error">
                <el-icon><Picture /></el-icon>
                <span>暂无图片</span>
              </div>
            </template>
          </el-image>
          
          <!-- 推荐标签 -->
          <div v-if="restaurant.isRecommended" class="recommend-tag">
            <el-icon><Star /></el-icon>
            推荐
          </div>
          
          <!-- 状态标签 -->
          <div v-if="restaurant.status !== 1" class="status-tag" :class="getStatusClass(restaurant.status)">
            {{ RESTAURANT_STATUS[restaurant.status] }}
          </div>
        </div>
        
        <!-- 商铺信息 -->
        <div class="restaurant-info">
          <div class="restaurant-header">
            <h3 class="restaurant-name">{{ restaurant.name }}</h3>
            <div class="restaurant-rating">
              <el-rate
                :model-value="restaurant.rating || 5.0"
                disabled
                show-score
                text-color="#ff9900"
                score-template="{value}"
              />
            </div>
          </div>
          
          <p class="restaurant-description">{{ restaurant.description || '暂无描述' }}</p>
          
          <div class="restaurant-meta">
            <div class="meta-item">
              <el-icon><Location /></el-icon>
              <span>{{ restaurant.location }}</span>
            </div>
            
            <div v-if="restaurant.averagePrice" class="meta-item price">
              <el-icon><Coin /></el-icon>
              <span>人均 ¥{{ (restaurant.averagePrice / 100).toFixed(0) }}</span>
            </div>
          </div>
          
          <div class="restaurant-footer">
            <div class="review-count">
              {{ restaurant.reviewCount || 0 }}条评价
            </div>
            
            <!-- 黑卡权益 -->
            <div v-if="restaurant.blackCardBenefits && userStore.user?.isBlueCard" class="black-card-benefits">
              <el-tag type="warning" size="small" effect="plain">
                <el-icon><CreditCard /></el-icon>
                黑卡特权
              </el-tag>
            </div>
            
            <!-- 商铺标签 -->
            <div v-if="getRestaurantTags(restaurant).length" class="restaurant-tags">
              <el-tag 
                v-for="tag in getRestaurantTags(restaurant).slice(0, 2)" 
                :key="tag"
                size="small"
                effect="plain"
              >
                {{ tag }}
              </el-tag>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-if="!loading && restaurants.length === 0" class="empty-state">
      <el-empty description="暂无商铺信息">
        <el-button type="primary" @click="goBack">返回上一页</el-button>
      </el-empty>
    </div>

    <!-- 分页 -->
    <div v-if="restaurants.length > 0" class="pagination-section">
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :page-sizes="[12, 24, 36, 48]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  Search, Picture, Star, Location, Coin, CreditCard 
} from '@element-plus/icons-vue'

// 引入API和store
import { getRestaurantsByCategory, RESTAURANT_CATEGORIES, RESTAURANT_STATUS } from '@/api/food'
import { useUserStore } from '@/stores/user'

// 路由和store
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const loading = ref(false)
const restaurants = ref([])
const searchKeyword = ref('')
const sortBy = ref('rating')
const priceRange = ref('')

// 分页配置
const pagination = reactive({
  current: 1,
  size: 12,
  total: 0
})

// 计算属性
const categoryTitle = computed(() => {
  return RESTAURANT_CATEGORIES[route.params.category] || '商铺列表'
})

const categorySubtitle = computed(() => {
  const subtitles = {
    campusfood: '发现校园周边的美味佳肴',
    drinks: '精选饮品与茶点推荐',
    mainfood: '正餐美食，满足您的味蕾',
    snacks: '休闲零食与小食推荐',
    life: '便民生活服务推荐',
    nightmarket: '夜市风情，感受烟火气息',
    entertainment: '娱乐休闲，放松身心好去处'
  }
  return subtitles[route.params.category] || '精选商铺推荐'
})

// 方法
const fetchRestaurants = async () => {
  try {
    loading.value = true
    
    const params = {
      current: pagination.current - 1, // 后端从0开始
      size: pagination.size
    }
    
    // 添加搜索条件
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }
    
    // 添加价格筛选
    if (priceRange.value) {
      const [min, max] = priceRange.value.split('-').map(Number)
      params.minPrice = min * 100 // 转换为分
      params.maxPrice = max * 100
    }
    
    // 添加排序
    params.sortBy = sortBy.value
    
    const response = await getRestaurantsByCategory(route.params.category, params)
    restaurants.value = response.data.content || []
    pagination.total = response.data.totalElements || 0
  } catch (error) {
    console.error('获取商铺列表失败:', error)
    ElMessage.error('获取商铺列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  fetchRestaurants()
}

const handleSortChange = () => {
  pagination.current = 1
  fetchRestaurants()
}

const handlePriceFilter = () => {
  pagination.current = 1
  fetchRestaurants()
}

const handleSizeChange = (size) => {
  pagination.size = size
  fetchRestaurants()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  fetchRestaurants()
}

const goToRestaurantDetail = (restaurantId) => {
  router.push({
    name: 'RestaurantDetail',
    params: { id: restaurantId }
  })
}

const goBack = () => {
  router.back()
}

// 工具方法
const getRestaurantCover = (restaurant) => {
  if (!restaurant.images) return ''
  
  try {
    const images = typeof restaurant.images === 'string' 
      ? JSON.parse(restaurant.images) 
      : restaurant.images
    return images.length > 0 ? images[0] : ''
  } catch (e) {
    return ''
  }
}

const getRestaurantTags = (restaurant) => {
  if (!restaurant.tags) return []
  
  try {
    return typeof restaurant.tags === 'string'
      ? JSON.parse(restaurant.tags)
      : restaurant.tags
  } catch (e) {
    return []
  }
}

const getStatusClass = (status) => {
  const classMap = {
    0: 'status-closed',    // 停业
    2: 'status-maintenance' // 维护中
  }
  return classMap[status] || ''
}

// 监听路由变化
watch(() => route.params.category, () => {
  pagination.current = 1
  fetchRestaurants()
}, { immediate: true })

// 生命周期
onMounted(() => {
  fetchRestaurants()
})
</script>

<style scoped>
.restaurant-category-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.page-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 40px 0;
  text-align: center;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.page-title {
  font-size: 36px;
  font-weight: bold;
  margin: 0 0 10px 0;
}

.page-subtitle {
  font-size: 16px;
  opacity: 0.9;
  margin: 0 0 30px 0;
}

.search-section {
  max-width: 600px;
  margin: 0 auto;
  padding: 0 20px;
}

.search-input {
  width: 100%;
}

.filter-section {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  border-radius: 8px;
  padding: 16px 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.restaurants-grid {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
  margin-bottom: 40px;
}

.restaurant-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  cursor: pointer;
  transition: all 0.3s ease;
}

.restaurant-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0,0,0,0.15);
}

.restaurant-image {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.restaurant-image .el-image {
  width: 100%;
  height: 100%;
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

.recommend-tag {
  position: absolute;
  top: 12px;
  left: 12px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 2px;
}

.status-tag {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.status-closed {
  background: #f56565;
  color: white;
}

.status-maintenance {
  background: #ed8936;
  color: white;
}

.restaurant-info {
  padding: 16px;
}

.restaurant-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.restaurant-name {
  font-size: 18px;
  font-weight: bold;
  color: #2d3748;
  margin: 0;
  flex: 1;
  margin-right: 12px;
}

.restaurant-rating {
  flex-shrink: 0;
}

.restaurant-description {
  color: #718096;
  font-size: 14px;
  line-height: 1.5;
  margin: 0 0 12px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-clamp: 2;
  overflow: hidden;
}

.restaurant-meta {
  display: flex;
  gap: 16px;
  margin-bottom: 12px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #718096;
}

.meta-item.price {
  color: #e53e3e;
  font-weight: 500;
}

.restaurant-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.review-count {
  font-size: 13px;
  color: #a0aec0;
}

.black-card-benefits,
.restaurant-tags {
  display: flex;
  gap: 4px;
}

.empty-state,
.pagination-section {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  text-align: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-title {
    font-size: 28px;
  }
  
  .filter-section {
    flex-direction: column;
    gap: 12px;
  }
  
  .restaurants-grid {
    grid-template-columns: 1fr;
    padding: 0 16px;
    gap: 16px;
  }
  
  .restaurant-header {
    flex-direction: column;
    gap: 8px;
  }
  
  .restaurant-name {
    margin-right: 0;
  }
  
  .restaurant-meta {
    flex-direction: column;
    gap: 8px;
  }
}
</style>
