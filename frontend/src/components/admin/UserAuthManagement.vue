<template>
  <div class="user-auth-management">
    <!-- 审核区域标签切换 -->
    <div class="auth-tabs">
      <el-button 
        :type="authActiveTab === 'student' ? 'primary' : ''"
        @click="authActiveTab = 'student'"
        class="tab-button"
      >
        学生认证审核
        <el-badge v-if="stats.pendingStudentAuth > 0" :value="stats.pendingStudentAuth" class="tab-badge" />
      </el-button>
      <el-button 
        :type="authActiveTab === 'bluecard' ? 'primary' : ''"
        @click="authActiveTab = 'bluecard'"
        class="tab-button"
      >
        黑卡认证审核
        <el-badge v-if="stats.pendingBlueCardAuth > 0" :value="stats.pendingBlueCardAuth" class="tab-badge" />
      </el-button>
      <el-button 
        :type="authActiveTab === 'approved-student' ? 'primary' : ''"
        @click="switchToApprovedStudent"
        class="tab-button"
      >
        已通过学生认证
        <el-badge v-if="approvedStudentAuthList.length > 0" :value="approvedStudentAuthList.length" class="tab-badge" type="success" />
      </el-button>
      <el-button 
        :type="authActiveTab === 'approved-bluecard' ? 'primary' : ''"
        @click="switchToApprovedBlueCard"
        class="tab-button"
      >
        已通过黑卡认证
        <el-badge v-if="approvedBlueCardAuthList.length > 0" :value="approvedBlueCardAuthList.length" class="tab-badge" type="success" />
      </el-button>
    </div>

    <!-- 学生认证审核 -->
    <div v-if="authActiveTab === 'student'" class="auth-content">
      <div v-if="studentAuthList.length === 0" class="empty-state">
        <el-icon class="empty-icon"><DocumentRemove /></el-icon>
        <p>暂无待审核的学生认证申请</p>
      </div>
      
      <div v-else class="auth-list">
        <el-card 
          v-for="auth in studentAuthList" 
          :key="auth.id"
          class="auth-card"
          shadow="hover"
        >
          <div class="auth-header">
            <div class="user-info">
              <strong>{{ auth.username }}</strong>
              <span class="auth-id">ID: {{ auth.id }}</span>
            </div>
            <div class="auth-time">
              申请时间: {{ formatDateTime(auth.createTime) }}
            </div>
          </div>
          
          <div class="auth-details">
            <el-row :gutter="20">
              <el-col :span="12">
                <div class="detail-item">
                  <label>真实姓名:</label>
                  <span>{{ auth.realName }}</span>
                </div>
                <div class="detail-item">
                  <label>学号:</label>
                  <span>{{ auth.studentId }}</span>
                </div>
                <div class="detail-item">
                  <label>学院:</label>
                  <span>{{ auth.college }}</span>
                </div>
                <div class="detail-item">
                  <label>专业:</label>
                  <span>{{ auth.major }}</span>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="image-section">
                  <div class="image-item">
                    <label>学生证照片:</label>
                    <el-image
                      :src="getImageUrl(auth.studentCardImage)"
                      fit="cover"
                      class="auth-image"
                      @click="previewImage(auth.studentCardImage)"
                      lazy
                    >
                      <template #error>
                        <div class="image-error">
                          <el-icon><Picture /></el-icon>
                          <span>图片加载失败</span>
                        </div>
                      </template>
                    </el-image>
                  </div>
                </div>
              </el-col>
            </el-row>
          </div>
          
          <div class="auth-actions">
            <el-button 
              type="success" 
              @click="approveStudentAuth(auth.id, 1)"
              :loading="isProcessing"
            >
              <el-icon><Check /></el-icon>
              通过
            </el-button>
            <el-button 
              type="danger" 
              @click="showRejectDialog(auth.id, 'student')"
              :loading="isProcessing"
            >
              <el-icon><Close /></el-icon>
              拒绝
            </el-button>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 黑卡认证审核 -->
    <div v-if="authActiveTab === 'bluecard'" class="auth-content">
      <div v-if="blueCardAuthList.length === 0" class="empty-state">
        <el-icon class="empty-icon"><DocumentRemove /></el-icon>
        <p>暂无待审核的黑卡认证申请</p>
      </div>
      
      <div v-else class="auth-list">
        <el-card 
          v-for="auth in blueCardAuthList" 
          :key="auth.id"
          class="auth-card"
          shadow="hover"
        >
          <div class="auth-header">
            <div class="user-info">
              <strong>{{ auth.username }}</strong>
              <span class="auth-id">ID: {{ auth.id }}</span>
            </div>
            <div class="auth-time">
              申请时间: {{ formatDateTime(auth.createTime) }}
            </div>
          </div>
          
          <div class="auth-details">
            <el-row :gutter="20">
              <el-col :span="24">
                <div class="detail-item">
                  <label>真实姓名:</label>
                  <span>{{ auth.realName }}</span>
                </div>
                <div class="detail-item">
                  <label>黑卡编号:</label>
                  <span>{{ auth.blueCardNumber }}</span>
                </div>
                <div class="detail-item">
                  <label>部门:</label>
                  <span>{{ auth.department }}</span>
                </div>
                <div class="detail-item">
                  <label>职位:</label>
                  <span>{{ auth.position }}</span>
                </div>
                <div v-if="auth.remark" class="detail-item">
                  <label>备注:</label>
                  <span>{{ auth.remark }}</span>
                </div>
              </el-col>
            </el-row>
          </div>
          
          <div class="auth-actions">
            <el-button 
              type="success" 
              @click="approveBlueCardAuth(auth.id, 1)"
              :loading="isProcessing"
            >
              <el-icon><Check /></el-icon>
              通过
            </el-button>
            <el-button 
              type="danger" 
              @click="showRejectDialog(auth.id, 'bluecard')"
              :loading="isProcessing"
            >
              <el-icon><Close /></el-icon>
              拒绝
            </el-button>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 已通过学生认证 -->
    <div v-if="authActiveTab === 'approved-student'" class="auth-content">
      <div v-if="approvedStudentAuthList.length === 0" class="empty-state">
        <el-icon class="empty-icon"><DocumentRemove /></el-icon>
        <p>暂无已通过的学生认证</p>
      </div>
      
      <div v-else class="auth-list">
        <el-card 
          v-for="auth in approvedStudentAuthList" 
          :key="auth.id"
          class="auth-card approved-card"
          shadow="hover"
        >
          <div class="auth-header">
            <div class="user-info">
              <strong>{{ auth.username }}</strong>
              <span class="auth-id">ID: {{ auth.id }}</span>
              <el-tag type="success" size="small">已认证</el-tag>
            </div>
            <div class="auth-time">
              认证时间: {{ formatDateTime(auth.approvalTime) }}
            </div>
          </div>
          
          <div class="auth-details">
            <el-row :gutter="20">
              <el-col :span="12">
                <div class="detail-item">
                  <label>真实姓名:</label>
                  <span>{{ auth.realName }}</span>
                </div>
                <div class="detail-item">
                  <label>学号:</label>
                  <span>{{ auth.studentId }}</span>
                </div>
                <div class="detail-item">
                  <label>学院:</label>
                  <span>{{ auth.college }}</span>
                </div>
                <div class="detail-item">
                  <label>专业:</label>
                  <span>{{ auth.major }}</span>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="image-section">
                  <div class="image-item">
                    <label>学生证照片:</label>
                    <el-image
                      :src="getImageUrl(auth.studentCardImage)"
                      fit="cover"
                      class="auth-image"
                      @click="previewImage(auth.studentCardImage)"
                      lazy
                    >
                      <template #error>
                        <div class="image-error">
                          <el-icon><Picture /></el-icon>
                          <span>图片加载失败</span>
                        </div>
                      </template>
                    </el-image>
                  </div>
                </div>
              </el-col>
            </el-row>
          </div>
          
          <div class="auth-actions">
            <el-button 
              type="warning" 
              @click="showRevokeDialog(auth.id, 'student')"
              :loading="isProcessing"
            >
              <el-icon><Close /></el-icon>
              撤销认证
            </el-button>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 已通过黑卡认证 -->
    <div v-if="authActiveTab === 'approved-bluecard'" class="auth-content">
      <div v-if="approvedBlueCardAuthList.length === 0" class="empty-state">
        <el-icon class="empty-icon"><DocumentRemove /></el-icon>
        <p>暂无已通过的黑卡认证</p>
      </div>
      
      <div v-else class="auth-list">
        <el-card 
          v-for="auth in approvedBlueCardAuthList" 
          :key="auth.id"
          class="auth-card approved-card"
          shadow="hover"
        >
          <div class="auth-header">
            <div class="user-info">
              <strong>{{ auth.username }}</strong>
              <span class="auth-id">ID: {{ auth.id }}</span>
              <el-tag type="success" size="small">已认证</el-tag>
            </div>
            <div class="auth-time">
              认证时间: {{ formatDateTime(auth.approvalTime) }}
            </div>
          </div>
          
          <div class="auth-details">
            <el-row :gutter="20">
              <el-col :span="24">
                <div class="detail-item">
                  <label>真实姓名:</label>
                  <span>{{ auth.realName }}</span>
                </div>
                <div class="detail-item">
                  <label>黑卡编号:</label>
                  <span>{{ auth.blueCardNumber }}</span>
                </div>
                <div class="detail-item">
                  <label>部门:</label>
                  <span>{{ auth.department }}</span>
                </div>
                <div class="detail-item">
                  <label>职位:</label>
                  <span>{{ auth.position }}</span>
                </div>
                <div v-if="auth.remark" class="detail-item">
                  <label>备注:</label>
                  <span>{{ auth.remark }}</span>
                </div>
              </el-col>
            </el-row>
          </div>
          
          <div class="auth-actions">
            <el-button 
              type="warning" 
              @click="showRevokeDialog(auth.id, 'bluecard')"
              :loading="isProcessing"
            >
              <el-icon><Close /></el-icon>
              撤销认证
            </el-button>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 撤销对话框 -->
    <el-dialog
      v-model="revokeDialog.show"
      title="撤销认证"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form>
        <el-form-item label="撤销原因">
          <el-input
            v-model="revokeDialog.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入撤销原因..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="closeRevokeDialog">取消</el-button>
          <el-button 
            type="warning" 
            @click="confirmRevoke"
            :loading="isProcessing"
          >
            确认撤销
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 拒绝对话框 -->
    <el-dialog
      v-model="rejectDialog.show"
      title="拒绝申请"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form>
        <el-form-item label="拒绝原因">
          <el-input
            v-model="rejectDialog.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入拒绝原因..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="closeRejectDialog">取消</el-button>
          <el-button 
            type="danger" 
            @click="confirmReject"
            :loading="isProcessing"
          >
            确认拒绝
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 图片预览对话框 -->
    <el-dialog
      v-model="imagePreview.show"
      title="图片预览"
      width="80%"
      :close-on-click-modal="true"
    >
      <div class="image-preview-container">
        <el-image
          :src="imagePreview.url"
          fit="contain"
          style="width: 100%; max-height: 70vh;"
        >
          <template #error>
            <div class="image-error">
              <el-icon><Picture /></el-icon>
              <span>图片加载失败</span>
            </div>
          </template>
        </el-image>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Check, Close, DocumentRemove, Picture } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { buildImageUrl } from '@/utils/imageUtils'

// 响应式数据
const authActiveTab = ref('student')
const isProcessing = ref(false)
const studentAuthList = ref([])
const blueCardAuthList = ref([])
const approvedStudentAuthList = ref([])
const approvedBlueCardAuthList = ref([])

// 统计数据
const stats = reactive({
  pendingStudentAuth: 0,
  pendingBlueCardAuth: 0
})

// 拒绝对话框
const rejectDialog = reactive({
  show: false,
  id: null,
  type: '',
  reason: ''
})

// 撤销对话框
const revokeDialog = reactive({
  show: false,
  id: null,
  type: '',
  reason: ''
})

// 图片预览
const imagePreview = reactive({
  show: false,
  url: ''
})

// 方法
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return new Date(dateTime).toLocaleString('zh-CN')
}

const getImageUrl = (imagePath) => {
  if (!imagePath) return ''
  
  console.log('UserAuth - getImageUrl 输入:', imagePath)
  
  // 使用统一的图片处理函数
  const result = buildImageUrl(imagePath)
  console.log('UserAuth - getImageUrl 输出:', result)
  
  return result
}

const previewImage = (imagePath) => {
  imagePreview.url = getImageUrl(imagePath)
  imagePreview.show = true
}

// 查看认证材料（查看所有相关图片）
const viewMaterials = (application) => {
  const imagePath = application.studentCardImage
  if (imagePath) {
    previewImage(imagePath)
  }
}

// 检查是否有任何认证材料
const hasAnyMaterials = (application) => {
  return application.studentCardImage || 
         (application.materialUrls && application.materialUrls.length > 0)
}

const getPendingStudentAuth = async () => {
  try {
    const response = await request.get('/admin/student-auth/pending', {
      params: { page: 0, size: 20 }
    })
    if (response.data && response.data.code === 200) {
      studentAuthList.value = response.data.data.content || []
      stats.pendingStudentAuth = studentAuthList.value.length
    }
  } catch (error) {
    console.error('获取学生认证列表失败:', error)
  }
}

const getPendingBlueCardAuth = async () => {
  try {
    const response = await request.get('/admin/blue-card-auth/pending', {
      params: { page: 0, size: 20 }
    })
    if (response.data && response.data.code === 200) {
      blueCardAuthList.value = response.data.data.content || []
      stats.pendingBlueCardAuth = blueCardAuthList.value.length
    }
  } catch (error) {
    console.error('获取黑卡认证列表失败:', error)
  }
}

const getApprovedStudentAuth = async () => {
  try {
    const response = await request.get('/admin/student-auth/approved', {
      params: { page: 0, size: 20 }
    })
    if (response.data && response.data.code === 200) {
      approvedStudentAuthList.value = response.data.data.content || []
    }
  } catch (error) {
    console.error('获取已通过学生认证列表失败:', error)
  }
}

const getApprovedBlueCardAuth = async () => {
  try {
    const response = await request.get('/admin/blue-card-auth/approved', {
      params: { page: 0, size: 20 }
    })
    if (response.data && response.data.code === 200) {
      approvedBlueCardAuthList.value = response.data.data.content || []
    }
  } catch (error) {
    console.error('获取已通过黑卡认证列表失败:', error)
  }
}

const approveStudentAuth = async (id, status) => {
  isProcessing.value = true
  try {
    const response = await request.post('/admin/student-auth/approve', {
      id,
      status
    })
    if (response.data && response.data.code === 200) {
      ElMessage.success('审核成功')
      await getPendingStudentAuth()
    }
  } catch (error) {
    ElMessage.error('审核失败: ' + (error.response?.data?.message || error.message))
  } finally {
    isProcessing.value = false
  }
}

const approveBlueCardAuth = async (id, status) => {
  isProcessing.value = true
  try {
    const response = await request.post('/admin/blue-card-auth/approve', {
      id,
      status
    })
    if (response.data && response.data.code === 200) {
      ElMessage.success('审核成功')
      await getPendingBlueCardAuth()
    }
  } catch (error) {
    ElMessage.error('审核失败: ' + (error.response?.data?.message || error.message))
  } finally {
    isProcessing.value = false
  }
}

const showRejectDialog = (id, type) => {
  rejectDialog.show = true
  rejectDialog.id = id
  rejectDialog.type = type
  rejectDialog.reason = ''
}

const switchToApprovedStudent = () => {
  authActiveTab.value = 'approved-student'
  getApprovedStudentAuth()
}

const switchToApprovedBlueCard = () => {
  authActiveTab.value = 'approved-bluecard'
  getApprovedBlueCardAuth()
}

const closeRejectDialog = () => {
  rejectDialog.show = false
  rejectDialog.id = null
  rejectDialog.type = ''
  rejectDialog.reason = ''
}

const showRevokeDialog = (id, type) => {
  revokeDialog.show = true
  revokeDialog.id = id
  revokeDialog.type = type
  revokeDialog.reason = ''
}

const closeRevokeDialog = () => {
  revokeDialog.show = false
  revokeDialog.id = null
  revokeDialog.type = ''
  revokeDialog.reason = ''
}

const confirmRevoke = async () => {
  if (!revokeDialog.reason.trim()) {
    ElMessage.warning('请输入撤销原因')
    return
  }

  isProcessing.value = true
  try {
    const endpoint = revokeDialog.type === 'student' 
      ? '/admin/student-auth/revoke' 
      : '/admin/blue-card-auth/revoke'
    
    const response = await request.post(endpoint, {
      id: revokeDialog.id,
      status: 0, // 撤销状态设置为0
      reason: revokeDialog.reason
    })

    if (response.data && response.data.code === 200) {
      ElMessage.success('认证撤销成功')
      closeRevokeDialog()
      
      // 刷新数据
      if (revokeDialog.type === 'student') {
        await getApprovedStudentAuth()
      } else {
        await getApprovedBlueCardAuth()
      }
    }
  } catch (error) {
    ElMessage.error('撤销失败: ' + (error.response?.data?.message || error.message))
  } finally {
    isProcessing.value = false
  }
}

const confirmReject = async () => {
  if (!rejectDialog.reason.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }

  isProcessing.value = true
  try {
    const endpoint = rejectDialog.type === 'student' 
      ? '/admin/student-auth/approve' 
      : '/admin/blue-card-auth/approve'
    
    const response = await request.post(endpoint, {
      id: rejectDialog.id,
      status: 2,
      reason: rejectDialog.reason
    })

    if (response.data && response.data.code === 200) {
      ElMessage.success('拒绝成功')
      closeRejectDialog()
      
      if (rejectDialog.type === 'student') {
        await getPendingStudentAuth()
      } else {
        await getPendingBlueCardAuth()
      }
    }
  } catch (error) {
    ElMessage.error('拒绝失败: ' + (error.response?.data?.message || error.message))
  } finally {
    isProcessing.value = false
  }
}

// 暴露统计数据给父组件
defineExpose({
  stats,
  refreshData: () => {
    getPendingStudentAuth()
    getPendingBlueCardAuth()
    getApprovedStudentAuth()
    getApprovedBlueCardAuth()
  }
})

// 生命周期
onMounted(() => {
  getPendingStudentAuth()
  getPendingBlueCardAuth()
  getApprovedStudentAuth()
  getApprovedBlueCardAuth()
})
</script>

<style scoped>
.user-auth-management {
  padding: 20px 0;
}

.auth-tabs {
  margin-bottom: 20px;
  display: flex;
  gap: 10px;
}

.tab-button {
  position: relative;
}

.tab-badge {
  margin-left: 8px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #909399;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.auth-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.auth-card {
  transition: all 0.3s ease;
}

.auth-card:hover {
  transform: translateY(-2px);
}

.approved-card {
  border-left: 4px solid #67c23a;
}

.approved-card .auth-header {
  background-color: #f0f9ff;
}

.auth-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.auth-id {
  color: #909399;
  font-size: 12px;
}

.auth-time {
  color: #606266;
  font-size: 13px;
}

.auth-details {
  margin-bottom: 20px;
}

.detail-item {
  margin-bottom: 8px;
  display: flex;
  align-items: center;
}

.detail-item label {
  min-width: 80px;
  font-weight: 500;
  color: #606266;
}

.image-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.image-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.image-item label {
  font-weight: 500;
  color: #606266;
  font-size: 13px;
}

.auth-image {
  width: 120px;
  height: 80px;
  border-radius: 6px;
  cursor: pointer;
  border: 1px solid #e4e7ed;
  transition: all 0.3s;
}

.auth-image:hover {
  border-color: #409eff;
  transform: scale(1.02);
}

.image-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
  font-size: 12px;
}

.auth-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.image-preview-container {
  display: flex;
  justify-content: center;
  align-items: center;
}

@media (max-width: 768px) {
  .auth-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .auth-details .el-row {
    flex-direction: column;
  }
  
  .image-section {
    flex-direction: row;
    justify-content: center;
    gap: 20px;
    margin-top: 16px;
  }
}
</style>
