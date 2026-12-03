<template>
  <div class="market-management">
    <!-- 数据概览 -->
    <div class="overview-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stats-card">
            <div class="stats-content">
              <div class="stats-number">{{ totalItems }}</div>
              <div class="stats-label">总商品数</div>
            </div>
            <el-icon class="stats-icon"><Shop /></el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stats-card active">
            <div class="stats-content">
              <div class="stats-number">{{ activeItems }}</div>
              <div class="stats-label">在售中</div>
            </div>
            <el-icon class="stats-icon"><CircleCheck /></el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stats-card offline">
            <div class="stats-content">
              <div class="stats-number">{{ offlineItems }}</div>
              <div class="stats-label">已下架</div>
            </div>
            <el-icon class="stats-icon"><CircleClose /></el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stats-card sold">
            <div class="stats-content">
              <div class="stats-number">{{ soldItems }}</div>
              <div class="stats-label">已售出</div>
            </div>
            <el-icon class="stats-icon"><Check /></el-icon>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 筛选和搜索 -->
    <div class="filter-section">
      <el-card>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索商品标题、描述..."
              clearable
              @keyup.enter="handleSearch"
              @clear="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </el-col>
          <el-col :span="4">
            <el-select v-model="filterStatus" placeholder="状态筛选" clearable>
              <el-option label="全部状态" value="" />
              <el-option label="在售" value="1" />
              <el-option label="已下架" value="0" />
              <el-option label="已售出" value="3" />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-select v-model="filterCategory" placeholder="分类筛选" clearable>
              <el-option label="全部分类" value="" />
              <el-option label="电子产品" value="电子产品" />
              <el-option label="书籍教材" value="书籍教材" />
              <el-option label="生活用品" value="生活用品" />
              <el-option label="服装鞋帽" value="服装鞋帽" />
              <el-option label="运动用品" value="运动用品" />
              <el-option label="其他" value="其他" />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-select v-model="sortBy" placeholder="排序方式">
              <el-option label="最新发布" value="time_desc" />
              <el-option label="价格从低到高" value="price_asc" />
              <el-option label="价格从高到低" value="price_desc" />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-button type="primary" @click="handleSearch" :icon="Search">搜索</el-button>
            <el-button @click="resetFilters" :icon="Refresh">重置</el-button>
          </el-col>
        </el-row>
      </el-card>
    </div>

    <!-- 商品列表 -->
    <div class="table-section">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>商品管理</span>
            <el-button type="primary" @click="refreshData" :icon="Refresh" size="small">
              刷新数据
            </el-button>
          </div>
        </template>

        <el-table 
          :data="items" 
          v-loading="loading" 
          stripe 
          style="width: 100%"
          :row-class-name="getRowClassName"
        >
          <el-table-column prop="id" label="ID" width="80" sortable />
          
          <el-table-column label="商品图片" width="120">
            <template #default="{ row }">
              <div class="item-image">
                <el-image
                  v-if="row.images && row.images.length > 0"
                  :src="buildImageUrl(row.images[0])"
                  fit="cover"
                  style="width: 80px; height: 80px; border-radius: 8px;"
                  :preview-src-list="row.images.map((img: string) => buildImageUrl(img))"
                  @error="handleImageError"
                  lazy
                  :loading="'lazy'"
                  placeholder="加载中..."
                >
                  <template #error>
                    <div class="image-error">
                      <el-icon><Picture /></el-icon>
                    </div>
                  </template>
                </el-image>
                <div v-else class="no-image">
                  <el-icon><Picture /></el-icon>
                </div>
              </div>
            </template>
          </el-table-column>
          
          <el-table-column prop="title" label="商品标题" min-width="200" show-overflow-tooltip />
          
          <el-table-column prop="category" label="分类" width="100">
            <template #default="{ row }">
              <el-tag size="small" type="info">{{ row.category }}</el-tag>
            </template>
          </el-table-column>
          
          <el-table-column label="价格" width="120" sortable="custom">
            <template #default="{ row }">
              <div class="price-info">
                <div class="current-price">¥{{ (row.currentPrice / 100).toFixed(2) }}</div>
                <div v-if="row.originalPrice !== row.currentPrice" class="original-price">
                  原价: ¥{{ (row.originalPrice / 100).toFixed(2) }}
                </div>
              </div>
            </template>
          </el-table-column>
          
          <el-table-column prop="condition" label="成色" width="100">
            <template #default="{ row }">
              <el-tag size="small" :type="getConditionType(row.condition)">
                {{ row.condition }}
              </el-tag>
            </template>
          </el-table-column>
          
          <el-table-column prop="sellerName" label="卖家" width="120" show-overflow-tooltip />
          
          <el-table-column prop="publishTime" label="发布时间" width="180" sortable>
            <template #default="{ row }">
              {{ formatDateTime(row.publishTime) }}
            </template>
          </el-table-column>
          
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button-group>
                <el-button size="small" @click="viewItem(row)" :icon="View">查看</el-button>
                
                <el-button
                  v-if="row.status === 1"
                  size="small"
                  type="warning"
                  @click="toggleItemStatus(row.id, 0)"
                  :icon="CircleClose"
                >
                  下架
                </el-button>
                
                <el-button
                  v-if="row.status === 0"
                  size="small"
                  type="success"
                  @click="toggleItemStatus(row.id, 1)"
                  :icon="CircleCheck"
                >
                  上架
                </el-button>
                
                <el-popconfirm
                  title="确定要删除这个商品吗？"
                  @confirm="deleteItem(row.id)"
                >
                  <template #reference>
                    <el-button size="small" type="danger" :icon="Delete">删除</el-button>
                  </template>
                </el-popconfirm>
              </el-button-group>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            background
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </el-card>
    </div>

    <!-- 商品详情对话框 -->
    <el-dialog
      v-model="showDetailDialog"
      title="商品详情"
      width="800px"
      @close="selectedItem = null"
    >
      <div v-if="selectedItem" class="item-detail">
        <!-- 基本信息 -->
        <div class="detail-section">
          <h4>基本信息</h4>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="商品ID">{{ selectedItem.id }}</el-descriptions-item>
            <el-descriptions-item label="标题">{{ selectedItem.title }}</el-descriptions-item>
            <el-descriptions-item label="分类">{{ selectedItem.category }}</el-descriptions-item>
            <el-descriptions-item label="成色">{{ selectedItem.condition }}</el-descriptions-item>
            <el-descriptions-item label="现价">¥{{ (selectedItem.currentPrice / 100).toFixed(2) }}</el-descriptions-item>
            <el-descriptions-item label="原价">¥{{ (selectedItem.originalPrice / 100).toFixed(2) }}</el-descriptions-item>
            <el-descriptions-item label="是否可议价">{{ selectedItem.isNegotiable ? '是' : '否' }}</el-descriptions-item>
            <el-descriptions-item label="交易地点">{{ selectedItem.location || '未设置' }}</el-descriptions-item>
            <el-descriptions-item label="交易方式">{{ selectedItem.deliveryMethod?.join('、') || '未设置' }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="getStatusType(selectedItem.status)">
                {{ getStatusText(selectedItem.status) }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 商品描述 -->
        <div class="detail-section">
          <h4>商品描述</h4>
          <p class="description">{{ selectedItem.description }}</p>
        </div>

        <!-- 卖家信息 -->
        <div class="detail-section">
          <h4>卖家信息</h4>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="卖家姓名">{{ selectedItem.sellerName }}</el-descriptions-item>
            <el-descriptions-item label="联系方式">{{ selectedItem.contactInfo }}</el-descriptions-item>
            <el-descriptions-item label="发布时间">{{ formatDateTime(selectedItem.publishTime) }}</el-descriptions-item>
            <el-descriptions-item label="更新时间">{{ formatDateTime(selectedItem.updateTime || '') }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 商品图片 -->
        <div v-if="selectedItem.images && selectedItem.images.length > 0" class="detail-section">
          <h4>商品图片</h4>
          <div class="image-gallery">
            <el-image
              v-for="(image, index) in selectedItem.images"
              :key="index"
              :src="buildImageUrl(image)"
              fit="cover"
              class="gallery-image"
              :preview-src-list="selectedItem.images.map(img => buildImageUrl(img))"
              :initial-index="index"
              lazy
              placeholder="加载中..."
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

      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
        <el-button 
          v-if="selectedItem && selectedItem.status === 1" 
          type="warning" 
          @click="toggleItemStatus(selectedItem.id, 0)"
        >
          下架商品
        </el-button>
        <el-button 
          v-if="selectedItem && selectedItem.status === 0" 
          type="success" 
          @click="toggleItemStatus(selectedItem.id, 1)"
        >
          上架商品
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Shop, CircleCheck, CircleClose, Check, Search, Refresh, View, Delete, Picture
} from '@element-plus/icons-vue'
import {
  getFleaItemList,
  updateFleaItem,
  deleteFleaItem,
  type FleaItem
} from '@/api/market'
import { buildImageUrl } from '@/utils/imageUtils'

// 防抖函数
const debounce = (func: Function, wait: number) => {
  let timeout: number
  return function executedFunction(...args: any[]) {
    const later = () => {
      clearTimeout(timeout)
      func(...args)
    }
    clearTimeout(timeout)
    timeout = window.setTimeout(later, wait)
  }
}

// 响应式数据
const loading = ref(false)
const items = ref<FleaItem[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)

// 筛选条件
const searchKeyword = ref('')
const filterStatus = ref('')
const filterCategory = ref('')
const sortBy = ref('time_desc')

// 对话框
const showDetailDialog = ref(false)
const selectedItem = ref<FleaItem | null>(null)

// 统计数据 - 使用缓存避免频繁计算
const totalItems = computed(() => total.value)
const activeItems = ref(0)
const offlineItems = ref(0) 
const soldItems = ref(0)

// 更新统计数据的函数
const updateStats = () => {
  activeItems.value = items.value.filter(item => item.status === 1).length
  offlineItems.value = items.value.filter(item => item.status === 0).length
  soldItems.value = items.value.filter(item => item.status === 3).length
}

// 加载商品列表
const loadItems = async () => {
  try {
    loading.value = true
    const params = {
      current: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value || undefined,
      category: filterCategory.value || undefined,
      sortBy: sortBy.value
    }

    const response = await getFleaItemList(params)
    
    // 处理返回数据
    let rawItems = response.data.content || []
    total.value = response.data.totalElements || 0

    // 处理图片字段 - 从字符串转换为数组
    let allItems = rawItems.map((item: any) => ({
      ...item,
      images: processImageField(item.images),
      tags: processTagsField(item.tags),
      deliveryMethod: processDeliveryMethodField(item.deliveryMethod)
    }))

    // 如果有状态筛选，进一步过滤
    if (filterStatus.value) {
      allItems = allItems.filter(item => item.status.toString() === filterStatus.value)
    }

    items.value = allItems
    
    // 更新统计数据
    updateStats()
  } catch (error) {
    console.error('加载商品列表失败:', error)
    ElMessage.error('加载商品列表失败')
  } finally {
    loading.value = false
  }
}

// 防抖加载数据
const debouncedLoadItems = debounce(loadItems, 300)

// 重置筛选条件
const resetFilters = () => {
  searchKeyword.value = ''
  filterStatus.value = ''
  filterCategory.value = ''
  sortBy.value = 'time_desc'
  currentPage.value = 1
  debouncedLoadItems()
}

// 刷新数据
const refreshData = () => {
  currentPage.value = 1
  loadItems()
}

// 处理分页大小变化
const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  loadItems()
}

// 处理页码变化
const handleCurrentChange = (page: number) => {
  currentPage.value = page
  loadItems()
}

// 处理搜索
const handleSearch = () => {
  currentPage.value = 1
  debouncedLoadItems()
}

// 查看商品详情
const viewItem = (item: FleaItem) => {
  selectedItem.value = item
  showDetailDialog.value = true
}

// 切换商品状态
const toggleItemStatus = async (id: number, status: number) => {
  try {
    const item = items.value.find(item => item.id === id)
    if (!item) return

    const updatedItem = { ...item, status }
    await updateFleaItem(updatedItem)

    ElMessage.success(status === 0 ? '下架成功' : '上架成功')
    
    // 更新本地数据
    const index = items.value.findIndex(item => item.id === id)
    if (index !== -1) {
      items.value[index].status = status
    }
    
    // 如果是在详情对话框中操作，更新选中项状态
    if (selectedItem.value && selectedItem.value.id === id) {
      selectedItem.value.status = status
    }
    
    // 更新统计数据
    updateStats()
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败')
  }
}

// 删除商品
const deleteItem = async (id: number) => {
  try {
    await deleteFleaItem(id)
    ElMessage.success('删除成功')
    
    // 从本地数据中移除
    const index = items.value.findIndex(item => item.id === id)
    if (index !== -1) {
      items.value.splice(index, 1)
      total.value--
    }
    
    // 关闭详情对话框（如果正在查看被删除的商品）
    if (selectedItem.value && selectedItem.value.id === id) {
      showDetailDialog.value = false
      selectedItem.value = null
    }
    
    // 更新统计数据
    updateStats()
  } catch (error) {
    console.error('删除失败:', error)
    ElMessage.error('删除失败')
  }
}

// 处理图片字段 - 从字符串或数组转换为字符串数组
const processImageField = (images: any): string[] => {
  if (!images) return []
  
  // 如果已经是数组，直接返回（过滤空值）
  if (Array.isArray(images)) {
    return images.filter(img => !!img && img.length > 0)
  }
  
  // 如果是字符串
  if (typeof images === 'string') {
    // 如果是空字符串，返回空数组
    if (!images.trim()) return []
    
    // 如果是单个 Base64 图片，直接返回
    if (images.startsWith('data:image/')) {
      return [images]
    }
    
    // 对于多个图片，使用正则表达式来分割，保持 Base64 数据完整
    const base64Regex = /data:image\/[^;]+;base64,[A-Za-z0-9+/=]+/g
    const matches = images.match(base64Regex)
    
    if (matches && matches.length > 0) {
      return matches
    }
    
    // 如果没有 Base64 数据，按逗号分割处理普通URL
    return images
      .split(',')
      .map(img => img.trim())
      .filter(img => !!img && img.length > 0)
  }
  
  return []
}

// 处理标签字段
const processTagsField = (tags: any): string[] => {
  if (Array.isArray(tags)) {
    return tags
  }
  if (tags && typeof tags === 'string') {
    return tags.split(',').map((tag: string) => tag.trim()).filter(Boolean)
  }
  return []
}

// 处理交易方式字段
const processDeliveryMethodField = (deliveryMethod: any): string[] => {
  if (Array.isArray(deliveryMethod)) {
    return deliveryMethod
  }
  if (deliveryMethod && typeof deliveryMethod === 'string') {
    return deliveryMethod.split(',').map((method: string) => method.trim()).filter(Boolean)
  }
  return ['面交'] // 默认值
}

const getStatusType = (status: number) => {
  switch (status) {
    case 0: return 'info'     // 下架
    case 1: return 'success'  // 在售
    case 2: return 'warning'  // 已预定
    case 3: return 'danger'   // 已售出
    default: return 'info'
  }
}

const getStatusText = (status: number) => {
  switch (status) {
    case 0: return '已下架'
    case 1: return '在售'
    case 2: return '已预定'
    case 3: return '已售出'
    default: return '未知'
  }
}

const getConditionType = (condition: string): 'success' | 'warning' | 'info' | 'danger' => {
  switch (condition) {
    case '全新': return 'success'
    case '九成新': return 'success'
    case '八成新': return 'info'
    case '七成新': return 'warning'
    case '六成新及以下': return 'danger'
    default: return 'info'
  }
}

const getRowClassName = ({ row }: { row: FleaItem }) => {
  if (row.status === 0) return 'row-offline'
  if (row.status === 3) return 'row-sold'
  return ''
}

const formatDateTime = (dateString: string) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const handleImageError = (event: Event) => {
  const target = event.target as HTMLImageElement
  // 避免无限循环 - 如果已经是placeholder，不再设置
  if (!target.src.includes('placeholder.jpg') && !target.src.includes('no-image')) {
    console.warn('图片加载失败:', target.src)
    target.src = '/images/placeholder.jpg'
  }
}

// 生命周期
onMounted(() => {
  loadItems()
})
</script>

<style scoped>
.market-management {
  padding: 20px;
}

/* 概览统计样式 */
.overview-section {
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
  color: #3498db;
}

.stats-label {
  font-size: 14px;
  opacity: 0.8;
  color: #606266;
}

.stats-icon {
  position: absolute;
  right: 15px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 35px;
  opacity: 0.3;
  color: #3498db;
}

.stats-card.active .stats-number,
.stats-card.active .stats-icon {
  color: #67c23a;
}

.stats-card.offline .stats-number,
.stats-card.offline .stats-icon {
  color: #f56c6c;
}

.stats-card.sold .stats-number,
.stats-card.sold .stats-icon {
  color: #e6a23c;
}

/* 筛选区域样式 */
.filter-section {
  margin-bottom: 20px;
}

/* 表格样式 */
.table-section {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.item-image {
  display: flex;
  align-items: center;
  justify-content: center;
}

.no-image {
  width: 80px;
  height: 80px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
}

.image-error {
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
}

.price-info {
  .current-price {
    font-weight: bold;
    color: #f56c6c;
  }
  
  .original-price {
    font-size: 12px;
    color: #909399;
    text-decoration: line-through;
  }
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 行样式 */
:deep(.row-offline) {
  background-color: #fdf6ec;
}

:deep(.row-sold) {
  background-color: #f0f9ff;
}

/* 详情对话框样式 */
.item-detail {
  .detail-section {
    margin-bottom: 20px;
    
    h4 {
      margin-bottom: 10px;
      color: #303133;
      border-bottom: 2px solid #409eff;
      padding-bottom: 5px;
    }
    
    .description {
      line-height: 1.6;
      color: #606266;
      background: #f8f9fa;
      padding: 15px;
      border-radius: 4px;
      border-left: 4px solid #409eff;
    }
  }
  
  .image-gallery {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
    gap: 10px;
    
    .gallery-image {
      width: 120px;
      height: 120px;
      border-radius: 8px;
      cursor: pointer;
      transition: transform 0.3s ease;
      
      &:hover {
        transform: scale(1.05);
      }
    }
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .market-management {
    padding: 10px;
  }
  
  .overview-section .el-col {
    margin-bottom: 15px;
  }
  
  .filter-section .el-col {
    margin-bottom: 10px;
  }
  
  .image-gallery {
    grid-template-columns: repeat(auto-fill, minmax(80px, 1fr)) !important;
    
    .gallery-image {
      width: 80px !important;
      height: 80px !important;
    }
  }
}
</style>
