<template>
  <div class="auth-management">
    <!-- 调试区域 -->
    <div class="debug-section" style="margin-bottom: 20px; padding: 10px; background: #f0f0f0; border-radius: 4px;">
      <el-button type="primary" @click="debugAuthData" size="small">调试认证数据</el-button>
      <span style="margin-left: 15px; font-size: 14px; color: #666;">
        当前数据：{{ applications.length }} 条申请，总计：{{ total }}
      </span>
    </div>
    
    <!-- 操作栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button 
          type="success" 
          @click="batchReview(1)"
          :disabled="selectedIds.length === 0"
        >
          <el-icon><Check /></el-icon>
          批量通过
        </el-button>
        <el-button 
          type="danger" 
          @click="batchReview(2)"
          :disabled="selectedIds.length === 0"
        >
          <el-icon><Close /></el-icon>
          批量拒绝
        </el-button>
      </div>
      <div class="toolbar-right">
        <el-select v-model="statusFilter" placeholder="筛选状态" clearable @change="handleFilterChange">
          <el-option label="全部申请" value="" />
          <el-option label="待审核" value="0" />
          <el-option label="已通过" value="1" />
          <el-option label="已拒绝" value="2" />
        </el-select>
        <el-select v-model="typeFilter" placeholder="认证类型" clearable @change="handleFilterChange" style="margin-left: 10px">
          <el-option label="全部类型" value="" />
          <el-option label="学生认证" value="student" />
          <el-option label="黑卡认证" value="bluecard" />
        </el-select>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索用户名或学号"
          style="width: 250px; margin-left: 10px"
          clearable
          @input="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-cards">
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-number">{{ statistics.pending || 0 }}</div>
          <div class="stat-label">待审核</div>
        </div>
        <el-icon class="stat-icon pending"><Clock /></el-icon>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-number">{{ statistics.approved || 0 }}</div>
          <div class="stat-label">已通过</div>
        </div>
        <el-icon class="stat-icon approved"><Check /></el-icon>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-number">{{ statistics.rejected || 0 }}</div>
          <div class="stat-label">已拒绝</div>
        </div>
        <el-icon class="stat-icon rejected"><Close /></el-icon>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-number">{{ statistics.total || 0 }}</div>
          <div class="stat-label">总申请数</div>
        </div>
        <el-icon class="stat-icon total"><Document /></el-icon>
      </el-card>
    </div>

    <!-- 认证申请列表表格 -->
    <el-table
      :data="applications"
      style="width: 100%"
      @selection-change="handleSelectionChange"
      v-loading="loading"
    >
      <el-table-column type="selection" width="55" />
      <el-table-column prop="id" label="申请ID" width="80" />
      <el-table-column prop="username" label="用户名" min-width="120" />
      <el-table-column prop="nickname" label="昵称" min-width="120" />
      <el-table-column prop="studentId" label="学号" width="120" />
      <el-table-column prop="realName" label="真实姓名" min-width="100" />
      <el-table-column label="认证类型" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.type === 'student'" type="primary" size="small">学生认证</el-tag>
          <el-tag v-if="scope.row.type === 'bluecard'" type="warning" size="small">黑卡认证</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="major" label="专业" min-width="150" />
      <el-table-column prop="gradeYear" label="年级" width="80" />
      <el-table-column label="认证材料" width="120">
        <template #default="scope">
          <el-button 
            size="small" 
            type="primary" 
            @click="viewMaterials(scope.row)"
            v-if="hasAnyMaterials(scope.row)"
          >
            查看材料
          </el-button>
          <span v-else class="text-muted">暂无材料</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="审核状态" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 0" type="warning" size="small">待审核</el-tag>
          <el-tag v-if="scope.row.status === 1" type="success" size="small">已通过</el-tag>
          <el-tag v-if="scope.row.status === 2" type="danger" size="small">已拒绝</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="reviewComment" label="审核意见" min-width="150">
        <template #default="scope">
          <span v-if="scope.row.reviewComment">{{ scope.row.reviewComment }}</span>
          <span v-else class="text-muted">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="reviewTime" label="审核时间" width="180">
        <template #default="scope">
          <span v-if="scope.row.reviewTime">{{ formatDate(scope.row.reviewTime) }}</span>
          <span v-else class="text-muted">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="申请时间" width="180">
        <template #default="scope">
          {{ formatDate(scope.row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="scope">
          <el-button 
            v-if="scope.row.status === 0" 
            size="small" 
            type="success" 
            @click="reviewApplication(scope.row, 1)"
          >
            通过
          </el-button>
          <el-button 
            v-if="scope.row.status === 0" 
            size="small" 
            type="danger" 
            @click="reviewApplication(scope.row, 2)"
          >
            拒绝
          </el-button>
          <el-button size="small" @click="viewDetail(scope.row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="[10, 20, 50, 100]"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      class="pagination"
    />

    <!-- 审核对话框 -->
    <el-dialog
      :title="`${reviewData.status === 1 ? '通过' : '拒绝'}认证申请`"
      v-model="reviewDialogVisible"
      width="500px"
    >
      <el-form
        ref="reviewFormRef"
        :model="reviewData"
        label-width="80px"
      >
        <el-form-item label="审核意见" prop="comment">
          <el-input
            v-model="reviewData.comment"
            type="textarea"
            :rows="4"
            :placeholder="reviewData.status === 1 ? '请输入通过理由（可选）' : '请输入拒绝理由'"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="reviewDialogVisible = false">取消</el-button>
          <el-button 
            :type="reviewData.status === 1 ? 'success' : 'danger'" 
            @click="handleReviewSubmit"
            :loading="reviewing"
          >
            确认{{ reviewData.status === 1 ? '通过' : '拒绝' }}
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 材料查看对话框 -->
    <el-dialog
      title="认证材料"
      v-model="materialsDialogVisible"
      width="90%"
      :close-on-click-modal="true"
    >
      <div class="materials-container">
        <div v-if="currentMaterials.length === 0" class="no-materials">
          <el-icon class="no-materials-icon"><Picture /></el-icon>
          <p>暂无认证材料</p>
        </div>
        
        <div v-else class="materials-grid">
          <div v-for="(material, index) in currentMaterials" :key="index" class="material-item">
            <div class="material-label">材料 {{ index + 1 }}</div>
            <div class="image-wrapper">
              <el-image
                :src="material.url"
                :alt="`材料${index + 1}`"
                fit="contain"
                class="material-image"
                @click="openImageViewer(material.url)"
                lazy
                :preview-src-list="currentMaterials.map(m => m.url)"
                :initial-index="index"
              >
                <template #error>
                  <div class="image-error">
                    <el-icon><Picture /></el-icon>
                    <span>图片加载失败</span>
                  </div>
                </template>
                <template #placeholder>
                  <div class="image-loading">
                    <el-icon class="is-loading"><Loading /></el-icon>
                    <span>加载中...</span>
                  </div>
                </template>
              </el-image>
            </div>
            <div class="material-type">{{ material.type }}</div>
          </div>
        </div>
      </div>
      
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="materialsDialogVisible = false">关闭</el-button>
          <el-button type="primary" @click="downloadAllMaterials" v-if="currentMaterials.length > 0">
            <el-icon><Download /></el-icon>
            下载全部
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog
      title="申请详情"
      v-model="detailDialogVisible"
      width="600px"
    >
      <div v-if="currentDetail" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="申请ID">{{ currentDetail.id }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ currentDetail.username }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ currentDetail.nickname }}</el-descriptions-item>
          <el-descriptions-item label="真实姓名">{{ currentDetail.realName }}</el-descriptions-item>
          <el-descriptions-item label="学号">{{ currentDetail.studentId }}</el-descriptions-item>
          <el-descriptions-item label="专业">{{ currentDetail.major }}</el-descriptions-item>
          <el-descriptions-item label="年级">{{ currentDetail.gradeYear }}</el-descriptions-item>
          <el-descriptions-item label="认证类型">
            <el-tag v-if="currentDetail.type === 'student'" type="primary" size="small">学生认证</el-tag>
            <el-tag v-if="currentDetail.type === 'bluecard'" type="warning" size="small">黑卡认证</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="申请时间" :span="2">
            {{ formatDate(currentDetail.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="审核状态" :span="2">
            <el-tag v-if="currentDetail.status === 0" type="warning" size="small">待审核</el-tag>
            <el-tag v-if="currentDetail.status === 1" type="success" size="small">已通过</el-tag>
            <el-tag v-if="currentDetail.status === 2" type="danger" size="small">已拒绝</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="审核意见" :span="2" v-if="currentDetail.reviewComment">
            {{ currentDetail.reviewComment }}
          </el-descriptions-item>
          <el-descriptions-item label="审核时间" :span="2" v-if="currentDetail.reviewTime">
            {{ formatDate(currentDetail.reviewTime) }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, ElImageViewer } from 'element-plus'
import { Check, Close, Search, Clock, Document, Picture, Loading, Download } from '@element-plus/icons-vue'
import { authApi } from '@/api/user'

// 响应式数据
const loading = ref(false)
const reviewing = ref(false)
const reviewDialogVisible = ref(false)
const materialsDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const statusFilter = ref('')
const typeFilter = ref('')
const selectedIds = ref([])

// 申请列表
const applications = ref([])
const statistics = ref({})
const currentMaterials = ref([])
const currentDetail = ref(null)

// 审核数据
const reviewData = reactive({
  id: null,
  status: null,
  comment: ''
})

const reviewFormRef = ref()

// 调试函数
const debugAuthData = async () => {
  try {
    console.log('=== 开始调试AuthManagement数据 ===')
    console.log('当前applications:', applications.value)
    console.log('当前statistics:', statistics.value)
    console.log('当前分页信息:', { currentPage: currentPage.value, pageSize: pageSize.value, total: total.value })
    
    // 尝试直接调用API
    const params = {
      page: 0,
      size: 20,
      sortBy: 'createdAt',
      sortDir: 'desc'
    }
    
    console.log('调试API参数:', params)
    const response = await authApi.getAuthApplications(params)
    console.log('调试API响应:', response)
    
  } catch (error) {
    console.error('调试失败:', error)
  }
}

// 方法
const fetchApplications = async () => {
  try {
    loading.value = true
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value,
      sortBy: 'createdAt',
      sortDir: 'desc'
    }
    
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }
    
    if (statusFilter.value !== '') {
      params.status = parseInt(statusFilter.value)
    }
    
    if (typeFilter.value) {
      params.type = typeFilter.value
    }
    
    console.log('开始获取认证申请列表...', params)
    const response = await authApi.getAuthApplications(params)
    console.log('认证申请列表响应:', response)
    
    // 处理直接返回的Page对象数据结构
    if (response.data && response.data.content !== undefined) {
      // Spring Boot Page对象结构：直接从response.data获取
      applications.value = response.data.content || []
      total.value = response.data.totalElements || 0
      console.log('成功获取认证申请数据:', applications.value.length, '条记录')
    } else {
      console.error('未知的响应数据结构:', response)
      applications.value = []
      total.value = 0
    }
    
    console.log('认证申请列表数据:', applications.value)
  } catch (error) {
    ElMessage.error('获取申请列表失败')
    console.error('获取申请列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchStatistics = async () => {
  try {
    console.log('开始获取统计信息...')
    const response = await authApi.getReviewStatistics()
    console.log('统计信息响应:', response)
    
    // 处理直接返回的统计数据结构
    if (response.data) {
      statistics.value = response.data || {}
      console.log('成功获取统计信息:', statistics.value)
    } else {
      console.error('未知的统计信息响应结构:', response)
      statistics.value = {}
    }
    
    console.log('统计信息数据:', statistics.value)
  } catch (error) {
    console.error('获取统计信息失败:', error)
  }
}

const reviewApplication = (application, status) => {
  reviewData.id = application.id
  reviewData.status = status
  reviewData.comment = ''
  reviewDialogVisible.value = true
}

const handleReviewSubmit = async () => {
  try {
    reviewing.value = true
    await authApi.reviewAuthApplication(reviewData.id, {
      status: reviewData.status,
      comment: reviewData.comment
    })
    
    ElMessage.success('审核完成')
    reviewDialogVisible.value = false
    fetchApplications()
    fetchStatistics()
  } catch (error) {
    ElMessage.error('审核失败')
    console.error('审核失败:', error)
  } finally {
    reviewing.value = false
  }
}

const batchReview = async (status) => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要操作的申请')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要${status === 1 ? '通过' : '拒绝'}选中的申请吗？`,
      '批量审核确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    await authApi.batchReviewAuthApplications({
      ids: selectedIds.value,
      status: status,
      comment: status === 2 ? '批量拒绝' : '批量通过'
    })
    
    ElMessage.success('批量审核完成')
    selectedIds.value = []
    fetchApplications()
    fetchStatistics()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量审核失败')
    }
  }
}

const viewMaterials = (application) => {
  // 收集所有可能的材料图片
  const materials = []
  
  if (application.studentIdImage) {
    materials.push({
      url: getImageUrl(application.studentIdImage),
      type: '学生证'
    })
  }
  
  if (application.idCardImage) {
    materials.push({
      url: getImageUrl(application.idCardImage),
      type: '身份证'
    })
  }
  
  if (application.workProofImage) {
    materials.push({
      url: getImageUrl(application.workProofImage),
      type: '工作证明'
    })
  }
  
  // 如果还有其他材料URLs
  if (application.materialUrls && application.materialUrls.length > 0) {
    application.materialUrls.forEach((url, index) => {
      materials.push({
        url: getImageUrl(url),
        type: `其他材料${index + 1}`
      })
    })
  }
  
  console.log('查看材料:', materials)
  currentMaterials.value = materials
  materialsDialogVisible.value = true
}

// 检查是否有任何认证材料
const hasAnyMaterials = (application) => {
  return application.studentIdImage || 
         application.idCardImage || 
         application.workProofImage || 
         (application.materialUrls && application.materialUrls.length > 0)
}

// 获取正确的图片URL
const getImageUrl = (imagePath) => {
  if (!imagePath) return ''
  if (imagePath.startsWith('http')) {
    return imagePath
  }
  if (imagePath.startsWith('classpath:/static/')) {
    return imagePath.replace('classpath:/static/', '/api/static/')
  }
  if (imagePath.startsWith('/static/')) {
    return '/api' + imagePath
  }
  if (imagePath.startsWith('/files/')) {
    return '/api' + imagePath
  }
  return '/api' + imagePath
}

// 打开图片查看器
const openImageViewer = (url) => {
  console.log('打开图片查看器:', url)
}

// 下载所有材料
const downloadAllMaterials = async () => {
  try {
    for (let i = 0; i < currentMaterials.value.length; i++) {
      const material = currentMaterials.value[i]
      const link = document.createElement('a')
      link.href = material.url
      link.download = `${material.type}_${i + 1}.jpg`
      link.target = '_blank'
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      
      // 避免同时下载过多文件
      if (i < currentMaterials.value.length - 1) {
        await new Promise(resolve => setTimeout(resolve, 500))
      }
    }
    ElMessage.success('材料下载已开始')
  } catch (error) {
    console.error('下载失败:', error)
    ElMessage.error('下载失败')
  }
}

const viewDetail = (application) => {
  currentDetail.value = application
  detailDialogVisible.value = true
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const handleSearch = debounce(() => {
  currentPage.value = 1
  fetchApplications()
}, 500)

const handleFilterChange = () => {
  currentPage.value = 1
  fetchApplications()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  fetchApplications()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchApplications()
}

const formatDate = (dateString) => {
  if (!dateString) return '-'
  return new Date(dateString).toLocaleString('zh-CN')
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

// 生命周期
onMounted(() => {
  fetchApplications()
  fetchStatistics()
})
</script>

<style scoped>
.auth-management {
  padding: 20px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
}

.toolbar-left {
  display: flex;
  gap: 10px;
}

.toolbar-right {
  display: flex;
  align-items: center;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  position: relative;
  padding: 20px;
  overflow: hidden;
}

.stat-content {
  position: relative;
  z-index: 2;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.stat-icon {
  position: absolute;
  top: 20px;
  right: 20px;
  font-size: 40px;
  opacity: 0.3;
}

.stat-icon.pending {
  color: #E6A23C;
}

.stat-icon.approved {
  color: #67C23A;
}

.stat-icon.rejected {
  color: #F56C6C;
}

.stat-icon.total {
  color: #409EFF;
}

.el-table {
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
  border-radius: 8px;
  overflow: hidden;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.text-muted {
  color: #909399;
}

.materials-container {
  min-height: 200px;
}

.no-materials {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #909399;
}

.no-materials-icon {
  font-size: 64px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.materials-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  padding: 10px 0;
}

.material-item {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s ease;
  background: #fff;
}

.material-item:hover {
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
  transform: translateY(-2px);
}

.material-label {
  background: #f5f7fa;
  padding: 8px 12px;
  font-size: 13px;
  font-weight: 600;
  color: #606266;
  border-bottom: 1px solid #e4e7ed;
}

.image-wrapper {
  position: relative;
  height: 200px;
  background: #fafafa;
}

.material-image {
  width: 100%;
  height: 100%;
  cursor: pointer;
  transition: all 0.3s ease;
}

.material-image:hover {
  transform: scale(1.02);
}

.image-error,
.image-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
  font-size: 14px;
  gap: 8px;
}

.image-error .el-icon,
.image-loading .el-icon {
  font-size: 32px;
}

.material-type {
  padding: 8px 12px;
  font-size: 12px;
  color: #909399;
  background: #f8f9fa;
  text-align: center;
  border-top: 1px solid #e4e7ed;
}

.dialog-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.detail-content {
  padding: 10px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .toolbar {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }
  
  .toolbar-right {
    flex-direction: column;
    gap: 10px;
  }
  
  .stats-cards {
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  }
}
</style>
