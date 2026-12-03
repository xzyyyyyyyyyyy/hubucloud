<template>
  <div class="announcement-management">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>公告管理</span>
          <div class="header-actions">
            <el-button type="primary" @click="showCreateDialog">
              <el-icon><Plus /></el-icon>
              新建公告
            </el-button>
            <el-button 
              type="danger" 
              :disabled="selectedIds.length === 0"
              @click="batchDeleteAnnouncements">
              批量删除
            </el-button>
            <el-button 
              type="success" 
              :disabled="selectedIds.length === 0"
              @click="batchPublishAnnouncements">
              批量发布
            </el-button>
          </div>
        </div>
      </template>

      <!-- 搜索和筛选 -->
      <div class="filter-section">
        <el-row :gutter="16">
          <el-col :span="6">
            <el-input
              v-model="filterForm.keyword"
              placeholder="搜索公告标题或内容"
              @keyup.enter="searchAnnouncements">
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </el-col>
          <el-col :span="4">
            <el-select v-model="filterForm.status" placeholder="状态筛选" @change="loadAnnouncements" clearable>
              <el-option 
                v-for="(statusLabel, statusValue) in statusOptions" 
                :key="statusValue" 
                :label="statusLabel" 
                :value="Number(statusValue)">
              </el-option>
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-select v-model="filterForm.type" placeholder="类型筛选" @change="loadAnnouncements" clearable>
              <el-option 
                v-for="(typeLabel, typeValue) in typeOptions" 
                :key="typeValue" 
                :label="typeLabel" 
                :value="typeValue">
              </el-option>
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-button type="primary" @click="searchAnnouncements">搜索</el-button>
            <el-button @click="resetFilters">重置</el-button>
          </el-col>
        </el-row>
      </div>

      <!-- 公告表格 -->
      <el-table 
        v-loading="loading"
        :data="announcements" 
        @selection-change="handleSelectionChange"
        style="width: 100%; margin-top: 20px;">
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="{ row }">
            <div class="title-cell">
              <span class="title-text">{{ row.title }}</span>
              <el-tag v-if="row.isPinned" type="warning" size="small">置顶</el-tag>
              <el-tag v-if="row.isPopup" type="danger" size="small">弹窗</el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">
              {{ typeOptions[row.type || ''] || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="80">
          <template #default="{ row }">
            <el-tag 
              :type="getPriorityTagType(row.priority)" 
              size="small">
              {{ priorityOptions[row.priority || ''] || '未设置' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status || 0)">
              {{ statusOptions[row.status || 0] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="查看" width="80"></el-table-column>
        <el-table-column prop="readCount" label="已读" width="80"></el-table-column>
        <el-table-column prop="publishedAt" label="发布时间" width="160">
          <template #default="{ row }">
            {{ row.publishedAt ? formatDate(row.publishedAt) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewAnnouncement(row)">查看</el-button>
            <el-button size="small" type="primary" @click="editAnnouncement(row)">编辑</el-button>
            <el-button 
              v-if="row.status === 0" 
              size="small" 
              type="success" 
              @click="publishAnnouncement(row.id)">
              发布
            </el-button>
            <el-button 
              v-if="row.status === 1" 
              size="small" 
              type="warning" 
              @click="withdrawAnnouncement(row.id)">
              撤回
            </el-button>
            <el-popconfirm
              title="确定要删除这条公告吗？"
              @confirm="deleteAnnouncement(row.id)">
              <template #reference>
                <el-button size="small" type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          :layout="'total, sizes, prev, pager, next, jumper'"
          :small="false"
          :background="true"
          :hide-on-single-page="false"
        />
      </div>
    </el-card>

    <!-- 公告详情对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      :title="currentAnnouncement?.title"
      width="800px"
      destroy-on-close>
      <div v-if="currentAnnouncement" class="announcement-detail">
        <div class="detail-header">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="类型">
              <el-tag :type="getTypeTagType(currentAnnouncement.type)">
                {{ typeOptions[currentAnnouncement.type || ''] || '未知' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="优先级">
              <el-tag :type="getPriorityTagType(currentAnnouncement.priority)">
                {{ priorityOptions[currentAnnouncement.priority || ''] || '未设置' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="getStatusTagType(currentAnnouncement.status || 0)">
                {{ statusOptions[currentAnnouncement.status || 0] }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="目标受众">
              {{ targetAudienceOptions[currentAnnouncement.targetAudience || ''] || '全部' }}
            </el-descriptions-item>
            <el-descriptions-item label="查看次数">{{ currentAnnouncement.viewCount }}</el-descriptions-item>
            <el-descriptions-item label="已读次数">{{ currentAnnouncement.readCount }}</el-descriptions-item>
            <el-descriptions-item label="发布时间">
              {{ currentAnnouncement.publishedAt ? formatDate(currentAnnouncement.publishedAt) : '未发布' }}
            </el-descriptions-item>
            <el-descriptions-item label="创建时间">
              {{ currentAnnouncement.createdAt ? formatDate(currentAnnouncement.createdAt) : '' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
        
        <div class="detail-content">
          <h4>公告内容</h4>
          <div class="content-area" v-html="currentAnnouncement.content"></div>
        </div>

        <div v-if="currentAnnouncement.summary" class="detail-summary">
          <h4>公告摘要</h4>
          <p>{{ currentAnnouncement.summary }}</p>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
        <el-button 
          v-if="currentAnnouncement" 
          type="primary" 
          @click="editAnnouncement(currentAnnouncement)">
          编辑
        </el-button>
      </template>
    </el-dialog>

    <!-- 创建/编辑公告对话框 -->
    <el-dialog
      v-model="formDialogVisible"
      :title="isEditing ? '编辑公告' : '创建公告'"
      width="900px"
      destroy-on-close>
      <AnnouncementForm
        v-if="formDialogVisible"
        :announcement="editingAnnouncement"
        :is-editing="isEditing"
        @save="handleSaveAnnouncement"
        @cancel="formDialogVisible = false" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { announcementAdminApi, type Announcement } from '@/api/announcement'
import AnnouncementForm from './AnnouncementForm.vue'

// 类型定义
type TagType = 'success' | 'info' | 'warning' | 'danger' | 'primary'

// 响应式数据
const loading = ref(false)
const announcements = ref<Announcement[]>([])
const selectedIds = ref<number[]>([])
const viewDialogVisible = ref(false)
const formDialogVisible = ref(false)
const currentAnnouncement = ref<Announcement | null>(null)
const editingAnnouncement = ref<Announcement | null>(null)
const isEditing = ref(false)

// 筛选表单
const filterForm = reactive({
  keyword: '',
  status: undefined as number | undefined,
  type: undefined as string | undefined
})

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 选项数据
const statusOptions = ref<Record<number, string>>({})
const typeOptions = ref<Record<string, string>>({})
const priorityOptions = ref<Record<string, string>>({})
const targetAudienceOptions = ref<Record<string, string>>({})

// 计算属性 - 获取标签类型
const getStatusTagType = (status: number): TagType => {
  const types: Record<number, TagType> = {
    0: 'info',     // 草稿
    1: 'success',  // 已发布
    2: 'warning'   // 已撤回
  }
  return types[status] || 'info'
}

const getTypeTagType = (type?: string): TagType => {
  if (!type) return 'primary'
  const types: Record<string, TagType> = {
    'system': 'danger',
    'event': 'success',
    'notice': 'warning',
    'maintenance': 'info'
  }
  return types[type] || 'primary'
}

const getPriorityTagType = (priority?: string): TagType => {
  if (!priority) return 'info'
  const types: Record<string, TagType> = {
    'high': 'danger',
    'medium': 'warning',
    'low': 'success'
  }
  return types[priority] || 'info'
}

// 方法
const loadOptions = async () => {
  try {
    // 暂时使用本地数据，避免API调用错误
    statusOptions.value = {
      0: '草稿',
      1: '已发布',
      2: '已撤回'
    }
    
    typeOptions.value = {
      'system': '系统公告',
      'event': '活动通知',
      'notice': '重要通知',
      'maintenance': '维护公告'
    }
    
    priorityOptions.value = {
      'high': '高优先级',
      'medium': '中优先级',
      'low': '低优先级'
    }
    
    targetAudienceOptions.value = {
      'all': '全体用户',
      'students': '学生',
      'bluecard': '黑卡用户'
    }
    
    console.log('选项数据已设置:', { 
      statusOptions: statusOptions.value,
      typeOptions: typeOptions.value,
      priorityOptions: priorityOptions.value,
      targetAudienceOptions: targetAudienceOptions.value
    })
  } catch (error) {
    console.error('加载选项失败:', error)
    ElMessage.error('加载选项失败')
  }
}

const loadAnnouncements = async () => {
  loading.value = true
  try {
    console.log('开始加载公告列表，参数：', {
      page: pagination.page - 1,
      size: pagination.size,
      ...filterForm
    })
    
    const response = await announcementAdminApi.getAnnouncementsForAdmin({
      page: pagination.page - 1,
      size: pagination.size,
      ...filterForm
    })
    
    console.log('公告列表API响应：', response)
    
    // 检查响应数据结构并适配
    if (response.data && response.data.content !== undefined) {
      // 如果响应被包装在 data 中
      const data = response.data
      announcements.value = data.content || []
      pagination.total = data.totalElements || 0
      console.log('使用包装结构，公告数量：', announcements.value.length)
    } else if ((response as any).content !== undefined) {
      // 直接返回 Page 内容
      announcements.value = (response as any).content || []
      pagination.total = (response as any).totalElements || 0
      console.log('使用直接结构，公告数量：', announcements.value.length)
    } else {
      console.error('未知的响应结构：', response)
      announcements.value = []
      pagination.total = 0
    }
    
    console.log('最终公告列表：', announcements.value)
  } catch (error) {
    console.error('加载公告列表失败:', error)
    ElMessage.error('加载公告列表失败')
  } finally {
    loading.value = false
  }
}

const searchAnnouncements = () => {
  pagination.page = 1
  loadAnnouncements()
}

const resetFilters = () => {
  filterForm.keyword = ''
  filterForm.status = undefined
  filterForm.type = undefined
  pagination.page = 1
  loadAnnouncements()
}

const handleSelectionChange = (selection: Announcement[]) => {
  selectedIds.value = selection.map(item => item.id!).filter(Boolean)
}

const viewAnnouncement = (announcement: Announcement) => {
  currentAnnouncement.value = announcement
  viewDialogVisible.value = true
}

const showCreateDialog = () => {
  editingAnnouncement.value = null
  isEditing.value = false
  formDialogVisible.value = true
}

const editAnnouncement = (announcement: Announcement) => {
  editingAnnouncement.value = { ...announcement }
  isEditing.value = true
  formDialogVisible.value = true
  viewDialogVisible.value = false
}

const handleSaveAnnouncement = () => {
  formDialogVisible.value = false
  loadAnnouncements()
  ElMessage.success(isEditing.value ? '公告更新成功' : '公告创建成功')
}

const publishAnnouncement = async (id: number) => {
  try {
    await announcementAdminApi.publishAnnouncement(id)
    ElMessage.success('公告发布成功')
    loadAnnouncements()
  } catch (error) {
    console.error('发布公告失败:', error)
    ElMessage.error('发布公告失败')
  }
}

const withdrawAnnouncement = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要撤回这条公告吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await announcementAdminApi.withdrawAnnouncement(id)
    ElMessage.success('公告撤回成功')
    loadAnnouncements()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('撤回公告失败:', error)
      ElMessage.error('撤回公告失败')
    }
  }
}

const deleteAnnouncement = async (id: number) => {
  try {
    await announcementAdminApi.deleteAnnouncement(id)
    ElMessage.success('公告删除成功')
    loadAnnouncements()
  } catch (error) {
    console.error('删除公告失败:', error)
    ElMessage.error('删除公告失败')
  }
}

const batchDeleteAnnouncements = async () => {
  try {
    await ElMessageBox.confirm('确定要删除选中的公告吗？', '批量删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await announcementAdminApi.batchDeleteAnnouncements(selectedIds.value)
    ElMessage.success('批量删除成功')
    selectedIds.value = []
    loadAnnouncements()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }
}

const batchPublishAnnouncements = async () => {
  try {
    await ElMessageBox.confirm('确定要发布选中的公告吗？', '批量发布', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await announcementAdminApi.batchPublishAnnouncements(selectedIds.value)
    ElMessage.success('批量发布成功')
    selectedIds.value = []
    loadAnnouncements()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量发布失败:', error)
      ElMessage.error('批量发布失败')
    }
  }
}

const formatDate = (dateString: string) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

// 监听分页变化
watch(() => pagination.page, () => {
  loadAnnouncements()
})

watch(() => pagination.size, () => {
  pagination.page = 1
  loadAnnouncements()
})

// 生命周期
onMounted(() => {
  loadOptions()
  loadAnnouncements()
})
</script>

<style scoped>
.announcement-management {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.filter-section {
  margin-bottom: 20px;
  padding: 20px;
  background: #f5f5f5;
  border-radius: 4px;
}

.title-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-text {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.announcement-detail {
  max-height: 600px;
  overflow-y: auto;
}

.detail-header {
  margin-bottom: 20px;
}

.detail-content {
  margin-bottom: 20px;
}

.detail-content h4 {
  margin-bottom: 10px;
  color: #303133;
}

.content-area {
  padding: 15px;
  background: #f9f9f9;
  border-radius: 4px;
  min-height: 200px;
  line-height: 1.6;
}

.detail-summary {
  margin-bottom: 20px;
}

.detail-summary h4 {
  margin-bottom: 10px;
  color: #303133;
}

.detail-summary p {
  padding: 10px;
  background: #f0f9ff;
  border-left: 4px solid #409eff;
  margin: 0;
  line-height: 1.6;
}
</style>
