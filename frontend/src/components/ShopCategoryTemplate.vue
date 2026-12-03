<template>
  <div class="shop-category-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <h1 class="page-title">{{ categoryName }}</h1>
      <p class="page-description">{{ categoryDescription }}</p>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <div class="filter-section">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索商铺..."
          prefix-icon="Search"
          clearable
          @change="handleSearch"
          class="search-input"
        />
      </div>
      
      <div class="filter-section">
        <el-select v-model="sortBy" @change="handleSort" placeholder="排序方式">
          <el-option label="综合排序" value="default" />
          <el-option label="评分从高到低" value="rating_desc" />
          <el-option label="价格从低到高" value="price_asc" />
          <el-option label="价格从高到低" value="price_desc" />
          <el-option label="最新发布" value="newest" />
          <el-option label="销量排序" value="sales_desc" />
        </el-select>
      </div>

      <div class="filter-section">
        <el-select v-model="priceRange" @change="handlePriceFilter" placeholder="价格区间">
          <el-option label="不限" value="" />
          <el-option label="0-20元" value="0-20" />
          <el-option label="20-50元" value="20-50" />
          <el-option label="50-100元" value="50-100" />
          <el-option label="100元以上" value="100-" />
        </el-select>
      </div>

      <div class="filter-section">
        <el-rate
          v-model="minRating"
          @change="handleRatingFilter"
          :max="5"
          :allow-half="true"
          show-text
          :texts="['不限', '1分以上', '2分以上', '3分以上', '4分以上', '5分']"
        />
      </div>
    </div>

    <!-- 商铺网格 -->
    <div class="shops-grid" v-loading="loading">
      <div
        v-for="shop in shops"
        :key="shop.id"
        class="shop-card"
        @click="goToShopDetail(shop.id)"
      >
        <!-- 商铺图片 -->
        <div class="shop-image">
          <el-image
            :src="shop.mainImage || '/images/default-shop.jpg'"
            :alt="shop.name"
            fit="cover"
            loading="lazy"
          >
            <template #error>
              <div class="image-slot">
                <el-icon><Picture /></el-icon>
              </div>
            </template>
          </el-image>
          
          <!-- 营业状态标签 -->
          <div class="business-status" :class="getBusinessStatusClass(shop.businessStatus)">
            {{ getBusinessStatusText(shop.businessStatus) }}
          </div>
        </div>

        <!-- 商铺信息 -->
        <div class="shop-info">
          <h3 class="shop-name">{{ shop.name }}</h3>
          <p class="shop-description">{{ shop.description }}</p>
          
          <!-- 评分和评价数 -->
          <div class="rating-section">
            <el-rate
              :model-value="shop.avgRating"
              disabled
              :max="5"
              :allow-half="true"
              size="small"
            />
            <span class="rating-text">{{ shop.avgRating }}.0</span>
            <span class="review-count">({{ shop.totalReviews }}条评价)</span>
          </div>

          <!-- 价格和标签 -->
          <div class="price-tags">
            <div class="price-info">
              <span class="avg-price">￥{{ shop.avgPrice }}/人</span>
              <span v-if="shop.deliveryAvailable" class="delivery-info">
                配送费￥{{ shop.deliveryFee }}
              </span>
            </div>
            
            <div class="tags" v-if="shop.tags">
              <el-tag
                v-for="tag in parseShopTags(shop.tags)"
                :key="tag"
                size="small"
                type="info"
                class="shop-tag"
              >
                {{ tag }}
              </el-tag>
            </div>
          </div>

          <!-- 地址和营业时间 -->
          <div class="shop-details">
            <div class="address">
              <el-icon><Location /></el-icon>
              <span>{{ shop.address }}</span>
            </div>
            <div class="business-hours">
              <el-icon><Clock /></el-icon>
              <span>{{ shop.businessHours }}</span>
            </div>
          </div>

          <!-- 销量信息 -->
          <div class="sales-info">
            <span class="monthly-sales">月销{{ shop.monthlySales }}单</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-if="!loading && shops.length === 0" class="empty-state">
      <el-empty description="暂无商铺信息" />
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="totalPages > 1">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Picture, Location, Clock } from '@element-plus/icons-vue'
import { shopApi } from '@/api/shop'

// Props
interface Props {
  category: string
  categoryName: string
  categoryDescription: string
}

const props = defineProps<Props>()

// Router
const router = useRouter()

// 响应式数据
const loading = ref(false)
const shops = ref<any[]>([])
const searchKeyword = ref('')
const sortBy = ref('default')
const priceRange = ref('')
const minRating = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const totalPages = ref(0)

// 计算属性
const businessStatusMap: Record<number, { text: string; class: string }> = {
  0: { text: '停业', class: 'closed' },
  1: { text: '营业中', class: 'open' },
  2: { text: '暂停营业', class: 'paused' }
}

// 方法
const getBusinessStatusText = (status: number) => {
  return businessStatusMap[status]?.text || '未知'
}

const getBusinessStatusClass = (status: number) => {
  return businessStatusMap[status]?.class || 'unknown'
}

const parseShopTags = (tags: string) => {
  try {
    return JSON.parse(tags) || []
  } catch {
    return tags ? tags.split(',') : []
  }
}

const fetchShops = async () => {
  loading.value = true
  try {
    const params: any = {
      category: props.category,
      page: currentPage.value - 1,
      size: pageSize.value
    }

    // 添加搜索参数
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }

    // 添加价格筛选
    if (priceRange.value) {
      const [min, max] = priceRange.value.split('-')
      params.minPrice = min
      if (max) params.maxPrice = max
    }

    // 添加评分筛选
    if (minRating.value > 0) {
      params.minRating = minRating.value
    }

    let response
    if (searchKeyword.value) {
      response = await shopApi.searchShops(params)
    } else if (sortBy.value === 'sales_desc') {
      response = await shopApi.getHotShops(params)
    } else if (minRating.value >= 4) {
      response = await shopApi.getRecommendedShops(params)
    } else {
      response = await shopApi.getShops(params)
    }

    shops.value = response.data.shops
    total.value = response.data.total
    totalPages.value = response.data.totalPages
  } catch (error) {
    console.error('获取商铺列表失败:', error)
    ElMessage.error('获取商铺列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  fetchShops()
}

const handleSort = () => {
  currentPage.value = 1
  fetchShops()
}

const handlePriceFilter = () => {
  currentPage.value = 1
  fetchShops()
}

const handleRatingFilter = () => {
  currentPage.value = 1
  fetchShops()
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  fetchShops()
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  fetchShops()
}

const goToShopDetail = (shopId: number) => {
  router.push(`/shop/${shopId}`)
}

// 生命周期
onMounted(() => {
  fetchShops()
})

// 监听分类变化
watch(() => props.category, () => {
  currentPage.value = 1
  fetchShops()
})
</script>

<style scoped>
.shop-category-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-title {
  font-size: 32px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 10px;
}

.page-description {
  font-size: 16px;
  color: #7f8c8d;
  line-height: 1.6;
}

.filter-bar {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
  padding: 20px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  flex-wrap: wrap;
  align-items: center;
}

.filter-section {
  flex: none;
}

.search-input {
  width: 300px;
}

.shops-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 24px;
  margin-bottom: 40px;
}

.shop-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  cursor: pointer;
}

.shop-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.15);
}

.shop-image {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.shop-image .el-image {
  width: 100%;
  height: 100%;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
  font-size: 30px;
}

.business-status {
  position: absolute;
  top: 12px;
  left: 12px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  color: #fff;
}

.business-status.open {
  background: linear-gradient(135deg, #67c23a, #85ce61);
}

.business-status.closed {
  background: linear-gradient(135deg, #f56c6c, #f78989);
}

.business-status.paused {
  background: linear-gradient(135deg, #e6a23c, #ebb563);
}

.shop-info {
  padding: 20px;
}

.shop-name {
  font-size: 20px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 8px;
  line-height: 1.3;
}

.shop-description {
  font-size: 14px;
  color: #7f8c8d;
  margin-bottom: 12px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.rating-section {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.rating-text {
  font-weight: 600;
  color: #f39c12;
}

.review-count {
  font-size: 12px;
  color: #95a5a6;
}

.price-tags {
  margin-bottom: 12px;
}

.price-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.avg-price {
  font-size: 18px;
  font-weight: 600;
  color: #e74c3c;
}

.delivery-info {
  font-size: 12px;
  color: #7f8c8d;
}

.tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.shop-tag {
  font-size: 11px;
}

.shop-details {
  margin-bottom: 12px;
}

.shop-details > div {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 6px;
  font-size: 13px;
  color: #7f8c8d;
}

.sales-info {
  text-align: right;
}

.monthly-sales {
  font-size: 12px;
  color: #95a5a6;
  background: #f8f9fa;
  padding: 2px 8px;
  border-radius: 10px;
}

.empty-state {
  margin: 60px 0;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .shop-category-page {
    padding: 15px;
  }
  
  .filter-bar {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-input {
    width: 100%;
  }
  
  .shops-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .page-title {
    font-size: 24px;
  }
}
</style>
