<template>
  <div class="job-management">
    <div class="page-header">
      <div class="header-left">
        <el-button 
          :icon="ArrowLeft" 
          circle 
          @click="$router.back()"
          class="back-btn"
        />
        <span class="page-title">兼职管理</span>
      </div>
      
      <div class="header-right">
        <el-button type="primary" @click="showAddDialog = true">
          <el-icon><Plus /></el-icon>
          发布兼职
        </el-button>
      </div>
    </div>

    <!-- 兼职列表 -->
    <div class="job-list-container">
      <el-table 
        :data="jobList" 
        v-loading="loading"
        style="width: 100%"
        @row-click="handleRowClick"
      >
        <el-table-column prop="title" label="职位标题" width="200" />
        <el-table-column prop="merchantName" label="招聘方" width="150" />
        <el-table-column prop="workLocation" label="工作地点" width="150" />
        <el-table-column prop="salary" label="薪资" width="120" />
        <el-table-column prop="currentApplicants" label="申请人数" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag 
              :type="getStatusType(row.status)"
              size="small"
            >
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.publishTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click.stop="editJob(row)">编辑</el-button>
            <el-button 
              size="small" 
              :type="row.status === 1 ? 'warning' : 'success'"
              @click.stop="toggleJobStatus(row)"
            >
              {{ row.status === 1 ? '下架' : '上架' }}
            </el-button>
            <el-button 
              size="small" 
              type="danger" 
              @click.stop="deleteJob(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <!-- 添加/编辑兼职对话框 -->
    <el-dialog
      v-model="showAddDialog"
      :title="editingJob ? '编辑兼职' : '发布兼职'"
      width="600px"
      :before-close="handleClose"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        label-position="left"
      >
        <el-form-item label="职位标题" prop="title">
          <el-input
            v-model="form.title"
            placeholder="请输入职位标题"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="招聘方名称" prop="merchantName">
          <el-input
            v-model="form.merchantName"
            placeholder="请输入招聘方名称"
            maxlength="50"
          />
        </el-form-item>

        <el-form-item label="工作地点" prop="workLocation">
          <el-input
            v-model="form.workLocation"
            placeholder="请输入工作地点"
            maxlength="100"
          />
        </el-form-item>

        <el-form-item label="薪资待遇" prop="salary">
          <el-input
            v-model="form.salary"
            placeholder="例：20-25元/小时 或 3000-4000元/月"
            maxlength="50"
          />
        </el-form-item>

        <el-form-item label="工作时间" prop="workTime">
          <el-input
            v-model="form.workTime"
            type="textarea"
            :rows="2"
            placeholder="请输入工作时间安排"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="联系方式" prop="contactInfo">
          <el-input
            v-model="form.contactInfo"
            placeholder="请输入联系电话或微信号"
            maxlength="50"
          />
        </el-form-item>

        <el-form-item label="职位描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述工作内容、要求等"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="工作类型" prop="category">
          <el-select v-model="form.category" placeholder="请选择工作类型" style="width: 100%">
            <el-option label="服务员" value="waiter" />
            <el-option label="家教" value="tutor" />
            <el-option label="销售" value="sales" />
            <el-option label="客服" value="service" />
            <el-option label="校园工作" value="campus" />
            <el-option label="线上工作" value="online" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>

        <el-form-item label="招聘人数" prop="maxApplicants">
          <el-input-number
            v-model="form.maxApplicants"
            :min="1"
            :max="100"
            placeholder="最大招聘人数"
          />
        </el-form-item>

        <el-form-item label="紧急程度" prop="isUrgent">
          <el-switch
            v-model="form.isUrgent"
            active-text="紧急招聘"
            inactive-text="普通招聘"
          />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">立即上架</el-radio>
            <el-radio :label="2">暂不上架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleClose">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">
            {{ editingJob ? '更新' : '发布' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { ArrowLeft, Plus } from '@element-plus/icons-vue'
import { getJobList, publishJob, updateJob as updateJobApi, deleteJob as deleteJobApi, updateJobStatus as updateJobStatusApi, type Job } from '@/api/job'
import type { PageRequest } from '@/types/api'

const router = useRouter()

// 响应式数据
const loading = ref(false)
const submitting = ref(false)
const showAddDialog = ref(false)
const editingJob = ref<Job | null>(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const jobList = ref<Job[]>([])
const formRef = ref<FormInstance>()

// 表单数据
const form = reactive({
  title: '',
  merchantName: '',
  workLocation: '',
  salary: '',
  workTime: '',
  contactInfo: '',
  description: '',
  category: '',
  maxApplicants: 5,
  isUrgent: false,
  status: 1
})

// 表单验证规则
const rules: FormRules = {
  title: [
    { required: true, message: '请输入职位标题', trigger: 'blur' },
    { min: 2, max: 50, message: '标题长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  merchantName: [
    { required: true, message: '请输入招聘方名称', trigger: 'blur' }
  ],
  workLocation: [
    { required: true, message: '请输入工作地点', trigger: 'blur' }
  ],
  salary: [
    { required: true, message: '请输入薪资待遇', trigger: 'blur' }
  ],
  workTime: [
    { required: true, message: '请输入工作时间', trigger: 'blur' }
  ],
  contactInfo: [
    { required: true, message: '请输入联系方式', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入职位描述', trigger: 'blur' },
    { min: 10, max: 500, message: '描述长度在 10 到 500 个字符', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择工作类型', trigger: 'change' }
  ]
}

// 方法
const loadJobs = async () => {
  try {
    loading.value = true
    const params: PageRequest = {
      current: currentPage.value,
      size: pageSize.value
    }

    const response = await getJobList(params)
    const responseData = response.data as any
    
    if (responseData.code === 200) {
      const pageData = responseData.data
      jobList.value = pageData.records || []
      total.value = pageData.total || 0
    } else {
      ElMessage.error(responseData.message || '加载失败')
    }
  } catch (error) {
    console.error('加载兼职列表失败:', error)
    ElMessage.error('加载失败，请检查网络连接')
  } finally {
    loading.value = false
  }
}

const getStatusType = (status: number) => {
  switch (status) {
    case 0: return 'info'     // 待审核
    case 1: return 'success'  // 招聘中
    case 2: return 'warning'  // 已暂停
    case 3: return 'danger'   // 已结束
    default: return 'info'
  }
}

const getStatusText = (status: number) => {
  switch (status) {
    case 0: return '待审核'
    case 1: return '招聘中'
    case 2: return '已暂停'
    case 3: return '已结束'
    default: return '未知'
  }
}

const formatDateTime = (dateString: string) => {
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}

const handleRowClick = (row: Job) => {
  console.log('点击行:', row)
}

const editJob = (job: Job) => {
  editingJob.value = job
  Object.assign(form, {
    title: job.title,
    merchantName: job.merchantName,
    workLocation: job.workLocation,
    salary: job.salary,
    workTime: job.workTime,
    contactInfo: job.contactInfo,
    description: job.description,
    category: job.category || '',
    maxApplicants: job.maxApplicants || 5,
    isUrgent: job.isUrgent,
    status: job.status
  })
  showAddDialog.value = true
}

const toggleJobStatus = async (job: Job) => {
  const newStatus = job.status === 1 ? 2 : 1
  const action = newStatus === 1 ? '上架' : '下架'
  
  try {
    await ElMessageBox.confirm(
      `确定要${action}这个兼职职位吗？`,
      '确认操作',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await updateJobStatusApi(job.id, newStatus)
    
    job.status = newStatus
    ElMessage.success(`${action}成功`)
  } catch (error) {
    if (error !== 'cancel') {
      console.error(`${action}失败:`, error)
      ElMessage.error(`${action}失败`)
    }
  }
}

const deleteJob = async (job: Job) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这个兼职职位吗？删除后无法恢复。',
      '确认删除',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await deleteJobApi(job.id)
    
    await loadJobs()
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

const handleClose = () => {
  showAddDialog.value = false
  editingJob.value = null
  resetForm()
}

const resetForm = () => {
  formRef.value?.resetFields()
  Object.assign(form, {
    title: '',
    merchantName: '',
    workLocation: '',
    salary: '',
    workTime: '',
    contactInfo: '',
    description: '',
    category: '',
    maxApplicants: 5,
    isUrgent: false,
    status: 1
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    submitting.value = true

    const jobData = {
      title: form.title,
      description: form.description,
      merchantName: form.merchantName,
      workLocation: form.workLocation,
      workTime: form.workTime,
      salary: form.salary,
      contactInfo: form.contactInfo,
      category: form.category,
      maxApplicants: form.maxApplicants,
      isUrgent: form.isUrgent,
      type: form.category // API需要的字段
    }

    if (editingJob.value) {
      // 编辑模式
      await updateJobApi(editingJob.value.id, jobData)
      ElMessage.success('兼职信息更新成功！')
    } else {
      // 新增模式
      await publishJob(jobData)
      ElMessage.success('兼职发布成功！')
    }
    
    handleClose()
    await loadJobs()
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error('操作失败，请重试')
  } finally {
    submitting.value = false
  }
}

const handleSizeChange = (val: number) => {
  pageSize.value = val
  currentPage.value = 1
  loadJobs()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  loadJobs()
}

onMounted(() => {
  loadJobs()
})
</script>

<style scoped>
.job-management {
  padding: 0;
  background: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  position: sticky;
  top: 0;
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: white;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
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

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.job-list-container {
  padding: 20px;
  background: white;
  margin: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

:deep(.el-dialog__body) {
  padding: 20px 20px 0;
}

:deep(.el-form-item__label) {
  font-weight: 500;
}

:deep(.el-textarea__inner) {
  resize: vertical;
}
</style>
