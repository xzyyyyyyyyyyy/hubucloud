<template>
  <div class="activity-management">
    <!-- 操作栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button type="primary" @click="showCreateDialog">
          <el-icon><Plus /></el-icon>
          新增活动
        </el-button>
        <el-button 
          type="success" 
          @click="batchPublish"
          :disabled="selectedIds.length === 0"
        >
          <el-icon><Check /></el-icon>
          批量发布
        </el-button>
        <el-button 
          type="warning" 
          @click="batchUnpublish"
          :disabled="selectedIds.length === 0"
        >
          <el-icon><Close /></el-icon>
          批量下架
        </el-button>
        <el-button 
          type="danger" 
          @click="batchDelete"
          :disabled="selectedIds.length === 0"
        >
          <el-icon><Delete /></el-icon>
          批量删除
        </el-button>
      </div>
      <div class="toolbar-right">
        <el-select v-model="filterStatus" placeholder="筛选状态" clearable @change="handleFilterChange">
          <el-option label="全部" value="" />
          <el-option label="草稿" value="0" />
          <el-option label="已发布" value="1" />
          <el-option label="已结束" value="2" />
          <el-option label="已取消" value="3" />
        </el-select>
        <el-select v-model="filterCategory" placeholder="筛选分类" clearable @change="handleFilterChange" style="margin-left: 10px">
          <el-option label="全部分类" value="" />
          <el-option label="学术讲座" value="academic" />
          <el-option label="文化活动" value="cultural" />
          <el-option label="体育竞赛" value="sports" />
          <el-option label="社团活动" value="social" />
          <el-option label="就业指导" value="career" />
        </el-select>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索活动标题、描述或主办方"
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

    <!-- 活动列表表格 -->
    <el-table
      :data="activities"
      style="width: 100%"
      @selection-change="handleSelectionChange"
      v-loading="loading"
    >
      <el-table-column type="selection" width="55" />
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="封面" width="100">
        <template #default="scope">
          <el-image
            v-if="scope.row.bannerImage"
            :src="getImageUrl(scope.row.bannerImage)"
            :alt="scope.row.title"
            style="width: 60px; height: 40px; border-radius: 4px"
            fit="cover"
          />
          <span v-else class="no-image">无图片</span>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="活动标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="description" label="活动描述" min-width="250" show-overflow-tooltip />
      <el-table-column label="分类" width="100">
        <template #default="scope">
          <el-tag :type="getCategoryTagType(scope.row.category)" size="small">
            {{ getCategoryDisplayName(scope.row.category) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="organizer" label="主办方" width="120" />
      <el-table-column prop="location" label="地点" width="150" show-overflow-tooltip />
      <el-table-column label="时间" width="180">
        <template #default="scope">
          <div class="time-info">
            <div>{{ formatDateTime(scope.row.startTime) }}</div>
            <div class="time-end">至 {{ formatDateTime(scope.row.endTime) }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="报名情况" width="100">
        <template #default="scope">
          <div v-if="scope.row.needsRegistration" class="registration-info">
            <div>{{ scope.row.participantCount }}人</div>
            <div v-if="scope.row.maxParticipants" class="max-info">
              /{{ scope.row.maxParticipants }}人
            </div>
          </div>
          <span v-else class="no-registration">无需报名</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusTagType(scope.row.status)" size="small">
            {{ getStatusDisplayName(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="标记" width="80">
        <template #default="scope">
          <div class="activity-badges">
            <el-icon v-if="scope.row.isHot" color="#f56c6c" title="热门">
              <Star />
            </el-icon>
            <el-icon v-if="scope.row.isFeatured" color="#409eff" title="精选">
              <Medal />
            </el-icon>
            <el-icon v-if="scope.row.isFree" color="#67c23a" title="免费">
              <Money />
            </el-icon>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="viewCount" label="浏览量" width="80" />
      <el-table-column prop="createdAt" label="创建时间" width="180">
        <template #default="scope">
          {{ formatDateTime(scope.row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="250" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="viewActivity(scope.row)">查看</el-button>
          <el-button size="small" @click="editActivity(scope.row)">编辑</el-button>
          <el-button 
            v-if="scope.row.status === 0"
            size="small" 
            type="success"
            @click="publishActivity(scope.row.id)"
          >
            发布
          </el-button>
          <el-button 
            v-else-if="scope.row.status === 1"
            size="small" 
            type="warning"
            @click="unpublishActivity(scope.row.id)"
          >
            下架
          </el-button>
          <el-button 
            size="small" 
            :type="scope.row.isFeatured ? 'warning' : 'primary'"
            @click="toggleFeatured(scope.row)"
          >
            {{ scope.row.isFeatured ? '取消精选' : '设为精选' }}
          </el-button>
          <el-popconfirm
            title="确定要删除这个活动吗？"
            @confirm="deleteActivity(scope.row.id)"
          >
            <template #reference>
              <el-button size="small" type="danger">删除</el-button>
            </template>
          </el-popconfirm>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog
      :title="isEditing ? '编辑活动' : '新增活动'"
      v-model="dialogVisible"
      width="80%"
      :close-on-click-modal="false"
      class="activity-dialog"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
        class="activity-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="活动标题" prop="title">
              <el-input v-model="formData.title" placeholder="请输入活动标题" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="活动分类" prop="category">
              <el-select v-model="formData.category" placeholder="请选择活动分类" style="width: 100%">
                <el-option label="学术讲座" value="academic" />
                <el-option label="文化活动" value="cultural" />
                <el-option label="体育竞赛" value="sports" />
                <el-option label="社团活动" value="social" />
                <el-option label="就业指导" value="career" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="主办方" prop="organizer">
              <el-input v-model="formData.organizer" placeholder="请输入主办方" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="活动地点" prop="location">
              <el-input v-model="formData.location" placeholder="请输入活动地点" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker
                v-model="formData.startTime"
                type="datetime"
                placeholder="选择开始时间"
                style="width: 100%"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DD HH:mm:ss"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker
                v-model="formData.endTime"
                type="datetime"
                placeholder="选择结束时间"
                style="width: 100%"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DD HH:mm:ss"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="活动描述" prop="description">
          <el-input 
            v-model="formData.description" 
            type="textarea" 
            :rows="3"
            placeholder="请输入活动简介描述" 
          />
        </el-form-item>

        <el-form-item label="封面图片">
          <SimpleImageUpload 
            v-model="formData.bannerImage" 
            :max-size="5"
            @change="handleBannerImageChange"
          />
          <div style="font-size: 12px; color: #909399; margin-top: 4px;">
            * 支持 JPG、PNG、GIF、WebP 格式，文件大小不超过 5MB
          </div>
        </el-form-item>

        <el-form-item label="图文内容">
          <RichTextEditor v-model="formData.content" placeholder="请输入活动详细内容" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="费用设置">
              <el-radio-group v-model="formData.isFree">
                <el-radio :value="true">免费活动</el-radio>
                <el-radio :value="false">收费活动</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item v-if="!formData.isFree" label="活动费用" prop="fee">
              <el-input-number 
                v-model="formData.fee" 
                :min="0" 
                :precision="2" 
                style="width: 100%"
                placeholder="请输入活动费用"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="报名设置">
              <el-checkbox v-model="formData.needsRegistration">需要报名</el-checkbox>
            </el-form-item>
            <el-form-item v-if="formData.needsRegistration" label="最大人数" prop="maxParticipants">
              <el-input-number 
                v-model="formData.maxParticipants" 
                :min="1" 
                style="width: 100%"
                placeholder="请输入最大参与人数"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系方式">
              <el-input v-model="formData.contact" placeholder="请输入联系方式" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="活动标签">
              <el-input v-model="tagsInput" placeholder="请输入标签，用逗号分隔" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="参与要求">
          <el-input 
            v-model="requirementsInput" 
            type="textarea" 
            :rows="3"
            placeholder="请输入参与要求，每行一条" 
          />
        </el-form-item>

        <el-form-item label="活动议程">
          <div class="agenda-editor">
            <div v-for="(item, index) in agendaList" :key="index" class="agenda-item">
              <el-input 
                v-model="item.time" 
                placeholder="时间" 
                style="width: 150px; margin-right: 10px"
              />
              <el-input 
                v-model="item.content" 
                placeholder="内容" 
                style="flex: 1; margin-right: 10px"
              />
              <el-button @click="removeAgendaItem(index)" type="danger" size="small">删除</el-button>
            </div>
            <el-button @click="addAgendaItem" type="primary" size="small">添加议程</el-button>
          </div>
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="活动状态">
              <el-radio-group v-model="formData.status">
                <el-radio :value="0">草稿</el-radio>
                <el-radio :value="1">发布</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="热门活动">
              <el-checkbox v-model="formData.isHot">设为热门</el-checkbox>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="精选活动">
              <el-checkbox v-model="formData.isFeatured">设为精选（轮播图显示）</el-checkbox>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="排序权重">
          <el-input-number 
            v-model="formData.sortOrder" 
            :min="0" 
            style="width: 200px"
            placeholder="数值越大排序越靠前"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            {{ isEditing ? '更新' : '创建' }}
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 活动详情对话框 -->
    <el-dialog
      title="活动详情"
      v-model="detailVisible"
      width="70%"
      class="activity-detail-dialog"
    >
      <div v-if="selectedActivity" class="activity-detail">
        <div class="detail-header">
          <img 
            v-if="selectedActivity.bannerImage" 
            :src="getImageUrl(selectedActivity.bannerImage)" 
            :alt="selectedActivity.title"
            class="detail-banner"
          />
          <div class="detail-info">
            <h3>{{ selectedActivity.title }}</h3>
            <p class="description">{{ selectedActivity.description }}</p>
            <div class="meta-info">
              <div class="meta-item">
                <span class="label">主办方：</span>
                <span>{{ selectedActivity.organizer }}</span>
              </div>
              <div class="meta-item">
                <span class="label">时间：</span>
                <span>{{ formatDateTime(selectedActivity.startTime) }} - {{ formatDateTime(selectedActivity.endTime) }}</span>
              </div>
              <div class="meta-item">
                <span class="label">地点：</span>
                <span>{{ selectedActivity.location }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <div v-if="selectedActivity.content" class="detail-content">
          <h4>活动详情</h4>
          <div v-html="selectedActivity.content"></div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Check, Close, Delete, Search, Star, Medal, Money } from '@element-plus/icons-vue'
import { activityAdminApi } from '@/api/activity'
import SimpleImageUpload from '@/components/common/SimpleImageUpload.vue'
import RichTextEditor from '@/components/common/RichTextEditor.vue'
import { buildImageUrl } from '@/utils/imageUtils'

// 响应式数据
const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const isEditing = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const filterStatus = ref('')
const filterCategory = ref('')
const selectedIds = ref([])

// 活动列表
const activities = ref([])
const selectedActivity = ref(null)

// 表单数据
const formData = reactive({
  id: null,
  title: '',
  description: '',
  content: '',
  bannerImage: '',
  startTime: '',
  endTime: '',
  location: '',
  organizer: '',
  category: '',
  maxParticipants: null,
  isFree: true,
  fee: 0,
  isHot: false,
  isFeatured: false,
  needsRegistration: false,
  contact: '',
  status: 0,
  sortOrder: 0
})

// 辅助表单数据
const tagsInput = ref('')
const requirementsInput = ref('')
const agendaList = ref([])

// 表单验证规则
const formRules = {
  title: [
    { required: true, message: '请输入活动标题', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入活动描述', trigger: 'blur' },
    { max: 500, message: '长度不能超过 500 个字符', trigger: 'blur' }
  ],
  organizer: [
    { required: true, message: '请输入主办方', trigger: 'blur' }
  ],
  location: [
    { required: true, message: '请输入活动地点', trigger: 'blur' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
  ],
  category: [
    { required: true, message: '请选择活动分类', trigger: 'change' }
  ],
  fee: [
    { required: true, message: '请输入活动费用', trigger: 'blur' }
  ]
}

const formRef = ref()

// 方法
const fetchActivities = async () => {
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
    
    if (filterStatus.value !== '') {
      params.status = parseInt(filterStatus.value)
    }
    
    if (filterCategory.value) {
      params.category = filterCategory.value
    }
    
    const response = await activityAdminApi.getActivities(params)
    activities.value = response.data.content
    total.value = response.data.totalElements
  } catch (error) {
    ElMessage.error('获取活动列表失败')
    console.error('获取活动列表失败:', error)
  } finally {
    loading.value = false
  }
}

const showCreateDialog = () => {
  isEditing.value = false
  resetForm()
  dialogVisible.value = true
}

const editActivity = (activity) => {
  isEditing.value = true
  Object.assign(formData, activity)
  
  // 解析JSON字段
  if (activity.tags) {
    try {
      const tags = JSON.parse(activity.tags)
      tagsInput.value = Array.isArray(tags) ? tags.join(', ') : ''
    } catch (e) {
      tagsInput.value = ''
    }
  }
  
  if (activity.requirements) {
    try {
      const requirements = JSON.parse(activity.requirements)
      requirementsInput.value = Array.isArray(requirements) ? requirements.join('\n') : ''
    } catch (e) {
      requirementsInput.value = ''
    }
  }
  
  if (activity.agenda) {
    try {
      agendaList.value = JSON.parse(activity.agenda) || []
    } catch (e) {
      agendaList.value = []
    }
  }
  
  dialogVisible.value = true
}

const viewActivity = (activity) => {
  selectedActivity.value = activity
  detailVisible.value = true
}

const resetForm = () => {
  Object.assign(formData, {
    id: null,
    title: '',
    description: '',
    content: '',
    bannerImage: '',
    startTime: '',
    endTime: '',
    location: '',
    organizer: '',
    category: '',
    maxParticipants: null,
    isFree: true,
    fee: 0,
    isHot: false,
    isFeatured: false,
    needsRegistration: false,
    contact: '',
    status: 0,
    sortOrder: 0
  })
  
  tagsInput.value = ''
  requirementsInput.value = ''
  agendaList.value = []
  formRef.value?.clearValidate()
}

// 图片处理方法
const handleBannerImageChange = (base64Image) => {
  formData.bannerImage = base64Image
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitting.value = true
    
    // 处理JSON字段
    const data = { ...formData }
    
    if (tagsInput.value) {
      data.tags = JSON.stringify(tagsInput.value.split(',').map(tag => tag.trim()).filter(tag => tag))
    }
    
    if (requirementsInput.value) {
      data.requirements = JSON.stringify(requirementsInput.value.split('\n').filter(req => req.trim()))
    }
    
    if (agendaList.value.length > 0) {
      data.agenda = JSON.stringify(agendaList.value.filter(item => item.time && item.content))
    }
    
    console.log('提交活动数据：', data)
    console.log('必填字段检查：', {
      title: data.title,
      description: data.description,
      startTime: data.startTime,
      endTime: data.endTime,
      location: data.location
    })
    
    if (isEditing.value) {
      await activityAdminApi.updateActivity(formData.id, data)
      ElMessage.success('更新成功')
    } else {
      await activityAdminApi.createActivity(data)
      ElMessage.success('创建成功')
    }
    
    dialogVisible.value = false
    fetchActivities()
  } catch (error) {
    console.error('提交活动失败：', error)
    if (error.message !== 'Validation failed') {
      ElMessage.error(isEditing.value ? '更新失败' : '创建失败')
    }
  } finally {
    submitting.value = false
  }
}

const publishActivity = async (id) => {
  try {
    await activityAdminApi.publishActivity(id)
    ElMessage.success('活动发布成功')
    fetchActivities()
  } catch (error) {
    ElMessage.error('发布失败')
  }
}

const unpublishActivity = async (id) => {
  try {
    await activityAdminApi.unpublishActivity(id)
    ElMessage.success('活动已下架')
    fetchActivities()
  } catch (error) {
    ElMessage.error('下架失败')
  }
}

const toggleFeatured = async (activity) => {
  try {
    await activityAdminApi.setFeatured(activity.id, !activity.isFeatured)
    ElMessage.success(activity.isFeatured ? '已取消精选' : '已设为精选')
    fetchActivities()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const deleteActivity = async (id) => {
  try {
    await activityAdminApi.deleteActivity(id)
    ElMessage.success('删除成功')
    fetchActivities()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const batchPublish = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要发布的活动')
    return
  }
  
  try {
    await ElMessageBox.confirm('确定要发布选中的活动吗？', '批量发布确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    
    await activityAdminApi.batchUpdateStatus({ ids: selectedIds.value, status: 1 })
    ElMessage.success('批量发布成功')
    selectedIds.value = []
    fetchActivities()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量发布失败')
    }
  }
}

const batchUnpublish = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要下架的活动')
    return
  }
  
  try {
    await ElMessageBox.confirm('确定要下架选中的活动吗？', '批量下架确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    
    await activityAdminApi.batchUpdateStatus({ ids: selectedIds.value, status: 0 })
    ElMessage.success('批量下架成功')
    selectedIds.value = []
    fetchActivities()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量下架失败')
    }
  }
}

const batchDelete = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要删除的活动')
    return
  }
  
  try {
    await ElMessageBox.confirm('确定要删除选中的活动吗？此操作不可恢复！', '批量删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error',
    })
    
    for (const id of selectedIds.value) {
      await activityAdminApi.deleteActivity(id)
    }
    
    ElMessage.success('批量删除成功')
    selectedIds.value = []
    fetchActivities()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量删除失败')
    }
  }
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const handleSearch = debounce(() => {
  currentPage.value = 1
  fetchActivities()
}, 500)

const handleFilterChange = () => {
  currentPage.value = 1
  fetchActivities()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  fetchActivities()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchActivities()
}

const addAgendaItem = () => {
  agendaList.value.push({ time: '', content: '' })
}

const removeAgendaItem = (index) => {
  agendaList.value.splice(index, 1)
}

const getCategoryDisplayName = (category) => {
  const categoryMap = {
    academic: '学术讲座',
    cultural: '文化活动',
    sports: '体育竞赛',
    social: '社团活动',
    career: '就业指导'
  }
  return categoryMap[category] || category
}

const getCategoryTagType = (category) => {
  const typeMap = {
    academic: 'primary',
    cultural: 'success',
    sports: 'warning',
    social: 'info',
    career: 'danger'
  }
  return typeMap[category] || 'info'
}

const getStatusDisplayName = (status) => {
  const statusMap = {
    0: '草稿',
    1: '已发布',
    2: '已结束',
    3: '已取消'
  }
  return statusMap[status] || '未知'
}

const getStatusTagType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'success',
    2: 'warning',
    3: 'danger'
  }
  return typeMap[status] || 'info'
}

const formatDateTime = (dateString) => {
  if (!dateString) return '-'
  return new Date(dateString).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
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

// 获取图片URL，使用统一的URL转换工具
const getImageUrl = (imagePath) => {
  return buildImageUrl(imagePath)
}

// 生命周期
onMounted(() => {
  fetchActivities()
})
</script>

<style scoped>
.activity-management {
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

.el-table {
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
  border-radius: 8px;
  overflow: hidden;
}

.no-image {
  color: #c0c4cc;
  font-size: 12px;
}

.time-info {
  font-size: 12px;
}

.time-end {
  color: #909399;
  margin-top: 2px;
}

.registration-info {
  text-align: center;
  font-size: 12px;
}

.max-info {
  color: #909399;
  margin-top: 2px;
}

.no-registration {
  color: #c0c4cc;
  font-size: 12px;
}

.activity-badges {
  display: flex;
  gap: 4px;
  justify-content: center;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.activity-dialog .el-dialog__body {
  max-height: 70vh;
  overflow-y: auto;
}

.activity-form {
  padding: 0 20px;
}

.banner-upload {
  width: 100%;
}

.agenda-editor {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 15px;
}

.agenda-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.agenda-item:last-child {
  margin-bottom: 15px;
}

.activity-detail-dialog .el-dialog__body {
  max-height: 70vh;
  overflow-y: auto;
}

.detail-header {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.detail-banner {
  width: 200px;
  height: 120px;
  border-radius: 8px;
  object-fit: cover;
}

.detail-info {
  flex: 1;
}

.detail-info h3 {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 10px 0;
}

.description {
  color: #606266;
  line-height: 1.6;
  margin-bottom: 15px;
}

.meta-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.meta-item {
  display: flex;
  font-size: 14px;
}

.meta-item .label {
  color: #909399;
  font-weight: 500;
  min-width: 80px;
}

.detail-content {
  border-top: 1px solid #ebeef5;
  padding-top: 20px;
}

.detail-content h4 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 15px 0;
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
  
  .detail-header {
    flex-direction: column;
  }
  
  .detail-banner {
    width: 100%;
    height: 200px;
  }
}
</style>
