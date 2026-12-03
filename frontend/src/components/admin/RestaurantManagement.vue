<template>
  <div class="restaurant-management">
    <!-- 操作工具栏 -->
    <div class="toolbar">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加商铺
      </el-button>
      
      <!-- 筛选条件 -->
      <div class="filter-bar">
        <el-select v-model="filters.category" placeholder="选择分类" clearable @change="handleSearch">
          <el-option label="全部分类" value="" />
          <el-option v-for="(label, value) in RESTAURANT_CATEGORIES" 
                     :key="value" :label="label" :value="value" />
        </el-select>
        
        <el-select v-model="filters.status" placeholder="商铺状态" clearable @change="handleSearch">
          <el-option label="全部状态" value="" />
          <el-option v-for="(label, value) in RESTAURANT_STATUS" 
                     :key="value" :label="label" :value="value" />
        </el-select>
        
        <el-input
          v-model="filters.keyword"
          placeholder="搜索商铺名称或描述"
          clearable
          @clear="handleSearch"
          @keyup.enter="handleSearch"
          style="width: 250px;"
        >
          <template #append>
            <el-button @click="handleSearch">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>
    </div>

    <!-- 商铺列表 -->
    <el-table 
      :data="restaurants" 
      v-loading="loading"
      stripe
      border
      style="width: 100%">
      
      <el-table-column prop="id" label="ID" width="80" />
      
      <el-table-column prop="name" label="商铺名称" width="200">
        <template #default="{ row }">
          <div class="restaurant-name">
            <span>{{ row.name }}</span>
            <el-tag v-if="row.isRecommended" type="warning" size="small">推荐</el-tag>
          </div>
        </template>
      </el-table-column>
      
      <el-table-column prop="category" label="分类" width="120">
        <template #default="{ row }">
          <el-tag :type="getCategoryTagType(row.category)">
            {{ RESTAURANT_CATEGORIES[row.category] || row.category }}
          </el-tag>
        </template>
      </el-table-column>
      
      <el-table-column prop="location" label="位置" width="180" show-overflow-tooltip />
      
      <el-table-column label="评分/评论" width="120" align="center">
        <template #default="{ row }">
          <div class="rating-info">
            <div>
              <el-icon><Star /></el-icon>
              {{ row.rating || 5.0 }}
            </div>
            <div class="review-count">{{ row.reviewCount || 0 }}条评价</div>
          </div>
        </template>
      </el-table-column>
      
      <el-table-column prop="averagePrice" label="人均价格" width="100" align="center">
        <template #default="{ row }">
          <span v-if="row.averagePrice">¥{{ (row.averagePrice / 100).toFixed(0) }}</span>
          <span v-else class="text-muted">-</span>
        </template>
      </el-table-column>
      
      <el-table-column prop="status" label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="getStatusTagType(row.status)">
            {{ RESTAURANT_STATUS[row.status] }}
          </el-tag>
        </template>
      </el-table-column>
      
      <el-table-column label="创建时间" width="160">
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
        </template>
      </el-table-column>
      
      <el-table-column label="操作" width="300" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleView(row)">
            <el-icon><View /></el-icon>详情
          </el-button>
          
          <el-button link type="primary" @click="handleEdit(row)">
            <el-icon><Edit /></el-icon>编辑
          </el-button>
          
          <el-button 
            link 
            :type="row.isRecommended ? 'warning' : 'success'"
            @click="handleToggleRecommend(row)">
            <el-icon><Star /></el-icon>
            {{ row.isRecommended ? '取消推荐' : '设为推荐' }}
          </el-button>
          
          <el-button link type="danger" @click="handleDelete(row)">
            <el-icon><Delete /></el-icon>删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      @close="handleDialogClose">
      
      <RestaurantForm
        v-if="dialogVisible"
        :restaurant="currentRestaurant"
        :mode="dialogMode"
        @success="handleFormSuccess"
        @cancel="dialogVisible = false"
      />
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="商铺详情"
      width="900px">
      
      <RestaurantDetail
        v-if="detailDialogVisible"
        :restaurant="currentRestaurant"
        @edit="handleEdit"
        @close="detailDialogVisible = false"
      />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, Search, Edit, Delete, View, Star 
} from '@element-plus/icons-vue'

// 引入API和常量
import { 
  getRestaurantList, 
  deleteRestaurant,
  toggleRestaurantRecommended,
  RESTAURANT_CATEGORIES,
  RESTAURANT_STATUS
} from '@/api/food'

// 引入子组件
import RestaurantForm from './RestaurantForm.vue'
import RestaurantDetail from './RestaurantDetail.vue'

// 响应式数据
const loading = ref(false)
const restaurants = ref([])
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const dialogMode = ref('add') // 'add' | 'edit' | 'view'
const currentRestaurant = ref(null)

// 筛选条件
const filters = reactive({
  category: '',
  status: '',
  keyword: ''
})

// 分页配置
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 计算属性
const dialogTitle = computed(() => {
  switch (dialogMode.value) {
    case 'add': return '添加商铺'
    case 'edit': return '编辑商铺'
    case 'view': return '商铺详情'
    default: return '商铺管理'
  }
})

// 方法
const fetchRestaurants = async () => {
  try {
    loading.value = true
    const params = {
      current: pagination.current - 1, // 后端从0开始
      size: pagination.size,
      category: filters.category || undefined,
      keyword: filters.keyword || undefined
    }
    
    const response = await getRestaurantList(params)
    restaurants.value = response.data.content || []
    pagination.total = response.data.totalElements || 0
  } catch (error) {
    console.error('获取商铺列表失败:', error)
    ElMessage.error('获取商铺列表失败')
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  currentRestaurant.value = null
  dialogMode.value = 'add'
  dialogVisible.value = true
}

const handleEdit = (restaurant) => {
  currentRestaurant.value = { ...restaurant }
  dialogMode.value = 'edit'
  dialogVisible.value = true
}

const handleView = (restaurant) => {
  currentRestaurant.value = restaurant
  detailDialogVisible.value = true
}

const handleDelete = async (restaurant) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除商铺 "${restaurant.name}" 吗？此操作不可恢复。`,
      '确认删除',
      {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await deleteRestaurant(restaurant.id)
    ElMessage.success('删除成功')
    await fetchRestaurants()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除商铺失败:', error)
      ElMessage.error('删除商铺失败')
    }
  }
}

const handleToggleRecommend = async (restaurant) => {
  try {
    await toggleRestaurantRecommended(restaurant.id)
    const action = restaurant.isRecommended ? '取消推荐' : '设为推荐'
    ElMessage.success(`${action}成功`)
    await fetchRestaurants()
  } catch (error) {
    console.error('更新推荐状态失败:', error)
    ElMessage.error('更新推荐状态失败')
  }
}

const handleSearch = () => {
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

const handleDialogClose = () => {
  currentRestaurant.value = null
}

const handleFormSuccess = () => {
  dialogVisible.value = false
  fetchRestaurants()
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
  fetchRestaurants()
})
</script>

<style scoped lang="scss">
.restaurant-management {
  padding: 20px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 16px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.filter-bar {
  display: flex;
  gap: 12px;
  align-items: center;
}

.restaurant-name {
  display: flex;
  align-items: center;
  gap: 8px;
}

.rating-info {
  text-align: center;
}

.rating-info .review-count {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}

.text-muted {
  color: #999;
}

.pagination {
  margin-top: 20px;
  text-align: center;
}

.upload-text {
  font-size: 14px;
  margin-bottom: 4px;
}

.upload-count {
  font-size: 12px;
  color: #909399;
}

.hidden-file-input {
  display: none;
}

/* 对话框样式 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .toolbar {
    flex-direction: column;
    gap: 12px;
  }
  
  .filter-bar {
    width: 100%;
    justify-content: center;
    flex-wrap: wrap;
  }
}</style>
