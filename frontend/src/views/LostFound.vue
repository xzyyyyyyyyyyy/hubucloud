<template>
  <div class="lost-found">
    <h2>失物招领</h2>
    
    <!-- 认证提示 -->
    <div v-if="!isAuthenticated" class="auth-warning">
      <el-alert
        title="需要学生认证"
        type="warning"
        show-icon
        :closable="false"
      >
        <template #default>
          <p>您需要完成学生认证后才能发布失物招领信息。</p>
          <el-button type="primary" size="small" @click="$router.push('/profile')">
            前往认证
          </el-button>
        </template>
      </el-alert>
    </div>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="物找人" name="findOwner">
        <div class="actions">
          <el-button 
            type="primary" 
            @click="openDialog(2)"
            :class="{ 'guest-btn': isGuest }"
          >
            {{ isGuest ? '登录后我要招领' : '我要招领' }}
          </el-button>
          <span v-if="!isAuthenticated && !isGuest" class="disabled-hint">需要完成学生认证</span>
        </div>
        <div v-for="item in findOwner" :key="item.id" class="lost-item">
          <div class="item-header">
            <div>物品名称：{{ item.itemName }}</div>
            <el-tag :type="getStatusType(item.status)" size="small">
              {{ getStatusText(item.status) }}
            </el-tag>
          </div>
          <div class="item-info">
            <div>描述：{{ item.description }}</div>
            <div>地点：{{ item.foundLocation }}</div>
            <div>时间：{{ item.foundTime }}</div>
            <div class="publisher-info">
              <span>发布人：{{ item.publisherName || '匿名用户' }}</span>
              <span class="contact-info">联系方式：{{ item.contactInfo }}</span>
            </div>
          </div>
          <div v-if="item.isUrgent" style="color: #f56c6c; font-weight: bold;">
            🚨 紧急
          </div>
          <div>
            <span>物品照片：</span>
            <div v-if="item.imageUrl" style="margin-top: 8px;">
              <el-image :src="getImageUrl(item.imageUrl)" class="lost-img" fit="cover" />
            </div>
            <span v-else style="color: #999;">暂无图片</span>
          </div>
          <!-- 发布人管理按钮 -->
          <div v-if="canManageItem(item)" class="item-actions">
            <el-button 
              size="small" 
              type="success" 
              v-if="item.status === 0"
              @click="markAsFound(item)"
            >
              标记为已找到
            </el-button>
            <el-button 
              size="small" 
              type="warning" 
              v-if="item.status === 0"
              @click="markAsReturnedItem(item)"
            >
              标记为已归还
            </el-button>
            <el-button 
              size="small" 
              type="danger" 
              @click="deleteItem(item)"
            >
              删除
            </el-button>
          </div>
        </div>
        <el-pagination
          v-if="findOwnerTotal > findOwnerSize"
          :current-page="findOwnerPage"
          :page-size="findOwnerSize"
          :total="findOwnerTotal"
          layout="prev, pager, next"
          @current-change="handleOwnerPageChange"
          style="margin: 16px 0; text-align: right;"
        />
      </el-tab-pane>
      
      <el-tab-pane label="人找物" name="findThing">
        <div class="actions">
          <el-button 
            type="primary" 
            @click="openDialog(1)"
            :class="{ 'guest-btn': isGuest }"
          >
            {{ isGuest ? '登录后我要找东西' : '我要找东西' }}
          </el-button>
          <span v-if="!isAuthenticated && !isGuest" class="disabled-hint">需要完成学生认证</span>
        </div>
        <div v-for="item in findThing" :key="item.id" class="lost-item">
          <div class="item-header">
            <div>物品名称：{{ item.itemName }}</div>
            <el-tag :type="getStatusType(item.status)" size="small">
              {{ getStatusText(item.status) }}
            </el-tag>
          </div>
          <div class="item-info">
            <div>描述：{{ item.description }}</div>
            <div>地点：{{ item.lostLocation }}</div>
            <div>时间：{{ item.lostTime }}</div>
            <div class="publisher-info">
              <span>发布人：{{ item.publisherName || '匿名用户' }}</span>
              <span class="contact-info">联系方式：{{ item.contactInfo }}</span>
            </div>
          </div>
          <div v-if="item.isUrgent" style="color: #f56c6c; font-weight: bold;">
            🚨 紧急
          </div>
          <div>
            <span>物品照片：</span>
            <div v-if="item.imageUrl" style="margin-top: 8px;">
              <el-image :src="getImageUrl(item.imageUrl)" class="lost-img" fit="cover" />
            </div>
            <span v-else style="color: #999;">暂无图片</span>
          </div>
          <!-- 发布人管理按钮 -->
          <div v-if="canManageItem(item)" class="item-actions">
            <el-button 
              size="small" 
              type="success" 
              v-if="item.status === 0"
              @click="markAsFound(item)"
            >
              标记为已找到
            </el-button>
            <el-button 
              size="small" 
              type="warning" 
              v-if="item.status === 0"
              @click="markAsReturnedItem(item)"
            >
              标记为已归还
            </el-button>
            <el-button 
              size="small" 
              type="danger" 
              @click="deleteItem(item)"
            >
              删除
            </el-button>
          </div>
        </div>
        <el-pagination
          v-if="findThingTotal > findThingSize"
          :current-page="findThingPage"
          :page-size="findThingSize"
          :total="findThingTotal"
          layout="prev, pager, next"
          @current-change="handleThingPageChange"
          style="margin: 16px 0; text-align: right;"
        />
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="dialogVisible" :title="dialogType === 1 ? '发布寻物启事' : '发布失物招领'">
      <el-form :model="form" label-width="80px" :rules="rules" ref="formRef">
        <el-form-item label="物品名称" prop="itemName">
          <el-input v-model="form.itemName" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
        <el-form-item v-if="dialogType === 1" label="丢失地点" prop="lostLocation">
          <el-input v-model="form.lostLocation" />
        </el-form-item>
        <el-form-item v-if="dialogType === 2" label="拾取地点" prop="foundLocation">
          <el-input v-model="form.foundLocation" />
        </el-form-item>
        <el-form-item v-if="dialogType === 1" label="丢失时间" prop="lostTime">
          <el-date-picker v-model="form.lostTime" type="datetime" placeholder="选择时间" />
        </el-form-item>
        <el-form-item v-if="dialogType === 2" label="拾取时间" prop="foundTime">
          <el-date-picker v-model="form.foundTime" type="datetime" placeholder="选择时间" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类">
            <el-option label="证件" value="证件" />
            <el-option label="电子产品" value="电子产品" />
            <el-option label="生活用品" value="生活用品" />
            <el-option label="书籍" value="书籍" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系方式" prop="contactInfo">
          <el-input v-model="form.contactInfo" />
        </el-form-item>
        <el-form-item label="图片">
          <div class="upload-container">
            <div class="image-preview-list">
              <div 
                v-if="form.imageUrl" 
                class="image-preview-item"
              >
                <img :src="getImageUrl(form.imageUrl)" alt="物品图片" class="preview-image" />
                <div class="image-overlay">
                  <el-button 
                    size="small" 
                    type="danger" 
                    @click="removeImage"
                    class="remove-btn"
                  >
                    删除
                  </el-button>
                </div>
              </div>
              <div 
                v-if="!form.imageUrl" 
                class="upload-placeholder"
                @click="triggerUpload"
              >
                <el-icon class="upload-icon"><Plus /></el-icon>
                <div class="upload-text">添加图片</div>
              </div>
            </div>
            <input
              ref="fileInputRef"
              type="file"
              accept="image/*"
              @change="handleImageUpload"
              style="display: none"
            />
            <div class="upload-hint">上传1张图片，不超过5MB</div>
          </div>
        </el-form-item>
        <el-form-item label="紧急">
          <el-switch v-model="form.isUrgent" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitForm">提交</el-button>
          <el-button @click="dialogVisible = false">取消</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive, computed } from 'vue'
import { getLostFoundList, publishLostFound, markAsReturned, closeLostFound, deleteLostFound } from '@/api/lostfound'
import { uploadAvatar, type AuthStatus } from '@/api/user'
import { useAuth } from '@/composables/useAuth'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { buildImageUrl } from '@/utils/imageUtils'

// 用户认证状态
const userStore = useUserStore()
const { isGuest, requireAuth, checkAuthStatus } = useAuth()

// 认证状态
const authStatus = ref<AuthStatus | null>(null)

// 计算用户是否已完成学生认证（使用最新的认证状态）
const isAuthenticated = computed(() => {
  // 优先使用 authStatus 的数据（更准确）
  if (authStatus.value !== null) {
    return authStatus.value.isStudent === true
  }
  // 降级使用 userStore 中的数据
  return userStore.isLoggedIn && userStore.userInfo?.isStudentVerified === true
})

const isLoggedIn = computed(() => userStore.isLoggedIn)
const isStudentVerified = computed(() => isAuthenticated.value)
const canPublish = computed(() => isLoggedIn.value && isStudentVerified.value)

const activeTab = ref('findOwner')
const findOwner = ref<any[]>([])
const findThing = ref<any[]>([])
const dialogVisible = ref(false)
const dialogType = ref(1) // 1-寻物启事 2-失物招领
const form = reactive<any>({
  type: 1,
  itemName: '',
  description: '',
  lostLocation: '',
  foundLocation: '',
  lostTime: '',
  foundTime: '',
  category: '',
  contactInfo: '',
  imageUrl: '', // 改为单个图片URL
  isUrgent: false
})
const fileList = ref<any[]>([])
const formRef = ref()
const fileInputRef = ref<HTMLInputElement>()
const uploading = ref(false)
const rules = {
  itemName: [{ required: true, message: '请输入物品名称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入描述', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  contactInfo: [{ required: true, message: '请输入联系方式', trigger: 'blur' }]
}

const findOwnerPage = ref(1)
const findOwnerSize = ref(10)
const findOwnerTotal = ref(0)
const findThingPage = ref(1)
const findThingSize = ref(10)
const findThingTotal = ref(0)

const fetchOwner = async () => {
  const res = await getLostFoundList({ current: findOwnerPage.value, size: findOwnerSize.value, type: 2 })
  console.log('📦 物找人数据:', res.data)
  findOwner.value = res.data.records || []
  findOwnerTotal.value = res.data.total || 0
  
  // 调试发布人信息
  if (findOwner.value.length > 0) {
    console.log('🔍 第一条物找人数据详情:', findOwner.value[0])
    console.log('🏷️ 发布人信息:', {
      publisherId: findOwner.value[0].publisherId,
      publisherName: findOwner.value[0].publisherName,
      publisherPhone: findOwner.value[0].publisherPhone
    })
  }
}
const fetchThing = async () => {
  const res = await getLostFoundList({ current: findThingPage.value, size: findThingSize.value, type: 1 })
  console.log('📦 人找物数据:', res.data)
  findThing.value = res.data.records || []
  findThingTotal.value = res.data.total || 0
  
  // 调试发布人信息
  if (findThing.value.length > 0) {
    console.log('🔍 第一条人找物数据详情:', findThing.value[0])
    console.log('🏷️ 发布人信息:', {
      publisherId: findThing.value[0].publisherId,
      publisherName: findThing.value[0].publisherName,
      publisherPhone: findThing.value[0].publisherPhone
    })
  }
}
const fetchData = async () => {
  await Promise.all([fetchThing(), fetchOwner()])
}

// 加载用户认证状态
async function loadAuthStatus() {
  try {
    console.log('🔍 失物招领页面：获取认证状态...')
    const authStatusData = await checkAuthStatus()
    
    if (authStatusData) {
      authStatus.value = authStatusData
      console.log('✅ 失物招领页面：认证状态数据加载成功:', authStatus.value)
    } else {
      console.warn('⚠️ 失物招领页面：认证状态响应格式异常:', authStatusData)
      authStatus.value = {
        isStudent: false,
        isBlueCard: false
      } as AuthStatus
    }
  } catch (error: any) {
    console.error('❌ 失物招领页面：获取认证状态失败:', error)
    // 设置默认的认证状态，不影响页面正常显示
    authStatus.value = {
      isStudent: false,
      isBlueCard: false
    } as AuthStatus
  }
}

onMounted(async () => {
  // 并行加载数据和认证状态
  await Promise.all([
    fetchData(),
    loadAuthStatus()
  ])
})

async function openDialog(type: number) {
  // 检查认证状态
  if (isGuest.value) {
    // 游客用户，提示登录
    const actionText = type === 1 ? '发布寻物启事' : '发布失物招领'
    const success = await requireAuth(actionText)
    if (!success) return
  } else if (!isAuthenticated.value) {
    ElMessage.warning('请先完成学生认证')
    return
  }
  
  dialogType.value = type
  form.type = type
  Object.assign(form, {
    itemName: '',
    description: '',
    lostLocation: '',
    foundLocation: '',
    lostTime: '',
    foundTime: '',
    category: '',
    contactInfo: userStore.userInfo?.phone || '', // 自动填充联系方式
    imageUrl: '', // 改为单个图片
    isUrgent: false
  })
  fileList.value = []
  dialogVisible.value = true
}

// 处理发布按钮点击
function handlePublishClick(type: number) {
  if (!canPublish.value) {
    ElMessage.warning(getAuthTipMessage())
    return
  }
  openDialog(type)
}

// 获取认证提示信息
function getAuthTipMessage(): string {
  if (!isLoggedIn.value) {
    return '请先登录后再发布信息'
  }
  if (isGuest.value) {
    return '游客模式无法发布信息，请登录账号'
  }
  if (!isStudentVerified.value) {
    return '需要完成学生认证后才能发布信息，请前往个人资料页面进行认证'
  }
  return '暂无发布权限'
}

async function submitForm() {
  // 校验
  try {
    await formRef.value.validate()
    await publishLostFound({
      ...form,
      imageUrl: form.imageUrl // 改为单个图片URL
    })
    ElMessage.success('发布成功')
    dialogVisible.value = false
    // 发布后刷新当前 tab 的数据
    if (dialogType.value === 1) {
      findThingPage.value = 1
      await fetchThing()
    } else {
      findOwnerPage.value = 1
      await fetchOwner()
    }
  } catch (e: any) {
    ElMessage.error('发布失败: ' + (e?.message || '未知错误'))
  }
}
function handleOwnerPageChange(page: number) {
  findOwnerPage.value = page
  fetchOwner()
}
function handleThingPageChange(page: number) {
  findThingPage.value = page
  fetchThing()
}

// 图片处理相关方法
const getImageUrl = (imagePath?: string) => {
  return buildImageUrl(imagePath || '')
}

// 状态处理方法
const getStatusText = (status: number) => {
  const statusMap: Record<number, string> = {
    0: '待认领',
    1: '已认领',
    2: '已归还',
    3: '已关闭'
  }
  return statusMap[status] || '未知状态'
}

const getStatusType = (status: number): 'success' | 'info' | 'warning' | 'danger' => {
  const typeMap: Record<number, 'success' | 'info' | 'warning' | 'danger'> = {
    0: 'warning',
    1: 'info',
    2: 'success',
    3: 'info'
  }
  return typeMap[status] || 'info'
}

const triggerUpload = () => {
  fileInputRef.value?.click()
}

const removeImage = () => {
  form.imageUrl = ''
}

const handleImageUpload = async (event: Event) => {
  const target = event.target as HTMLInputElement
  const files = target.files
  
  if (!files || files.length === 0) return
  
  // 只处理第一个文件
  const file = files[0]
  
  try {
    uploading.value = true
    
    // 验证文件类型
    if (!file.type.startsWith('image/')) {
      ElMessage.error(`${file.name} 不是图片文件`)
      return
    }
    
    // 验证文件大小 (5MB)
    if (file.size > 5 * 1024 * 1024) {
      ElMessage.error(`${file.name} 文件大小不能超过5MB`)
      return
    }
    
    const response = await uploadAvatar(file)
    
    // 统一处理响应格式
    const responseData = response.data as any
    let imageUrl: string | null = null
    
    // 新的统一接口响应格式
    if (responseData && responseData.success) {
      imageUrl = responseData.url
    } else if (responseData?.data?.url) {
      // 兼容旧格式 Result<{url: string}>
      imageUrl = responseData.data.url
    } else if (responseData?.url) {
      // 兼容旧格式 {url: string}
      imageUrl = responseData.url
    }
    
    if (imageUrl) {
      form.imageUrl = imageUrl
      ElMessage.success('图片上传成功')
    } else {
      ElMessage.error('图片上传响应格式异常')
    }
  } catch (error) {
    console.error('图片上传失败:', error)
    ElMessage.error('图片上传失败，请重试')
  } finally {
    uploading.value = false
    // 清空文件输入框
    target.value = ''
  }
}

// 检查当前用户是否可以管理该条目
const canManageItem = (item: any) => {
  if (!userStore.userInfo) {
    console.log('❌ canManageItem: 用户未登录')
    return false
  }
  
  console.log('🔍 canManageItem检查:', {
    'item.publisherId': item.publisherId,
    'item.publisherId类型': typeof item.publisherId,
    'userStore.userInfo.id': userStore.userInfo.id,
    'userStore.userInfo.id类型': typeof userStore.userInfo.id,
    '转换比较': Number(userStore.userInfo.id) === item.publisherId,
    '物品信息': { id: item.id, itemName: item.itemName, publisherName: item.publisherName }
  })
  
  // 检查是否为该条目的发布人（处理数字和字符串类型不匹配的问题）
  const userIdAsNumber = Number(userStore.userInfo.id)
  const result = item.publisherId === userIdAsNumber
  
  console.log(result ? '✅ 可以管理此条目' : '❌ 不能管理此条目')
  return result
}

// 标记为已找到
const markAsFound = async (item: any) => {
  try {
    await closeLostFound(item.id)
    ElMessage.success('已标记为已找到')
    fetchData() // 刷新列表
  } catch (error) {
    console.error('标记失败:', error)
    ElMessage.error('操作失败，请重试')
  }
}

// 标记为已归还
const markAsReturnedItem = async (item: any) => {
  try {
    await markAsReturned(item.id)
    ElMessage.success('已标记为已归还')
    fetchData() // 刷新列表
  } catch (error) {
    console.error('标记失败:', error)
    ElMessage.error('操作失败，请重试')
  }
}

// 删除条目
const deleteItem = async (item: any) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这条失物招领信息吗？删除后无法恢复。',
      '确认删除',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    await deleteLostFound(item.id)
    ElMessage.success('删除成功')
    fetchData() // 刷新列表
  } catch (error: any) {
    if (error === 'cancel') {
      return // 用户取消删除
    }
    console.error('删除失败:', error)
    ElMessage.error('删除失败，请重试')
  }
}
</script>

<style scoped>
.lost-found {
  max-width: 700px;
  margin: 0 auto;
  padding: 32px;
}

.auth-warning {
  margin-bottom: 20px;
}

.lost-item {
  background: #f6f8fa;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-weight: bold;
}

.item-info > div {
  margin-bottom: 4px;
}

.publisher-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid #e1e4e8;
  font-size: 14px;
  color: #666;
}

.contact-info {
  font-weight: 500;
  color: #409eff;
}

.lost-img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
  margin-right: 8px;
}

.actions {
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.disabled-hint {
  font-size: 12px;
  color: #999;
}

/* 条目管理按钮样式 */
.item-actions {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #e1e4e8;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.item-actions .el-button {
  padding: 4px 8px;
  font-size: 12px;
  height: 28px;
}

.auth-warning {
  margin-bottom: 20px;
}

.auth-warning .el-alert {
  border-radius: 8px;
}

.auth-warning .el-link {
  margin-left: 8px;
  font-weight: 600;
}

/* 图片上传样式 */
.upload-container {
  width: 100%;
}

.image-preview-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 8px;
}

.image-preview-item {
  position: relative;
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #ebeef5;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.image-preview-item:hover .image-overlay {
  opacity: 1;
}

.remove-btn {
  padding: 4px 8px;
  font-size: 12px;
}

.upload-placeholder {
  width: 80px;
  height: 80px;
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #909399;
}

.upload-placeholder:hover {
  border-color: #409eff;
  color: #409eff;
}

/* 游客发布按钮样式 */
.guest-btn {
  background: var(--el-color-info) !important;
  border-color: var(--el-color-info) !important;
  opacity: 0.8;
}

.guest-btn:hover {
  background: var(--el-color-info-light-3) !important;
  border-color: var(--el-color-info-light-3) !important;
  opacity: 1;
}

.upload-icon {
  font-size: 24px;
  margin-bottom: 4px;
}

.upload-text {
  font-size: 12px;
}

.upload-hint {
  font-size: 12px;
  color: #c0c4cc;
  margin-top: 4px;
}
</style>
