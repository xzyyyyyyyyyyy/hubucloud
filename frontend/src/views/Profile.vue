<template>
  <div class="profile-page">
    <!-- 返回按钮 -->
    <div class="header-nav">
      <el-button :icon="ArrowLeft" circle @click="$router.back()" class="back-btn" />
      <h1 class="page-title">个人中心</h1>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="8" animated />
    </div>

    <div v-else class="profile-content">
      <!-- 个人信息头部 -->
      <div class="profile-header">
        <div class="avatar-section">
          <div class="avatar" @click="triggerAvatarUpload">
            <img :src="avatarUrl" alt="头像" />
            <div class="avatar-overlay">
              <el-icon><Edit /></el-icon>
              <span>更换头像</span>
            </div>
            <input 
              ref="avatarInputRef" 
              type="file" 
              accept="image/*" 
              style="display: none" 
              @change="handleAvatarUpload"
            />
          </div>
          <div class="user-basic-info">
            <h2>{{ userInfo?.nickname || userInfo?.username || '用户' }}</h2>
            <p class="user-email">{{ userInfo?.email || '暂未设置邮箱' }}</p>
            <div class="user-badges">
              <el-tag v-if="userInfo?.isStudentVerified" type="success" size="small">
                <el-icon><UserFilled /></el-icon>
                学生认证
              </el-tag>
              <el-tag v-if="userInfo?.isBlueCardMember" type="primary" size="small">
                <el-icon><Star /></el-icon>
                黑卡会员
              </el-tag>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 认证状态区域 -->
      <div class="section certification-section">
        <h3>
          <el-icon><User /></el-icon>
          身份认证
        </h3>
        <div class="certification-cards">
          <!-- 学生认证 -->
          <div class="cert-card" :class="{ verified: authStatus?.isStudent }">
            <div class="cert-header">
              <div class="cert-icon">
                <el-icon><UserFilled /></el-icon>
              </div>
              <div class="cert-info">
                <h4>学生认证</h4>
                <p v-if="authStatus?.isStudent" class="cert-status verified">已认证</p>
                <p v-else-if="authStatus?.studentAuth?.status === 0" class="cert-status pending">审核中</p>
                <p v-else-if="authStatus?.studentAuth?.status === 2" class="cert-status rejected">审核被拒</p>
                <p v-else class="cert-status">未认证</p>
              </div>
            </div>
            <div class="cert-details" v-if="authStatus?.isStudent">
              <p><span class="label">学号：</span>{{ authStatus.studentId || '暂未设置' }}</p>
              <p><span class="label">真实姓名：</span>{{ authStatus.realName || '暂未设置' }}</p>
            </div>
            <div v-if="authStatus?.studentAuth?.status === 2" class="cert-reject-reason">
              <p><span class="label">拒绝原因：</span>{{ authStatus.studentAuth.reason || '无' }}</p>
            </div>
            <el-button 
              v-if="!authStatus?.isStudent && authStatus?.studentAuth?.status !== 0" 
              type="primary" 
              size="small"
              @click="showStudentCertDialog = true"
            >
              立即认证
            </el-button>
          </div>

          <!-- 黑卡会员认证 -->
          <div class="cert-card" :class="{ verified: authStatus?.isBlueCard, disabled: !authStatus?.isStudent }">
            <div class="cert-header">
              <div class="cert-icon">
                <el-icon><Star /></el-icon>
              </div>
              <div class="cert-info">
                <h4>黑卡会员认证</h4>
                <p v-if="authStatus?.isBlueCard" class="cert-status verified">已认证</p>
                <p v-else-if="!authStatus?.isStudent" class="cert-status disabled">需先完成学生认证</p>
                <p v-else-if="authStatus?.blueCardAuth?.status === 0" class="cert-status pending">审核中</p>
                <p v-else-if="authStatus?.blueCardAuth?.status === 2" class="cert-status rejected">审核被拒</p>
                <p v-else class="cert-status">未认证</p>
              </div>
            </div>
            <div v-if="authStatus?.blueCardAuth?.status === 2" class="cert-reject-reason">
              <p><span class="label">拒绝原因：</span>{{ authStatus.blueCardAuth.reason || '无' }}</p>
            </div>
            <el-button 
              v-if="authStatus?.isStudent && !authStatus.isBlueCard && authStatus.blueCardAuth?.status !== 0" 
              type="primary" 
              size="small"
              @click="showBlueCardCertDialog = true"
            >
              立即认证
            </el-button>
          </div>
        </div>
      </div>

      <!-- 个人信息区域 -->
      <div class="section">
        <h3>
          <el-icon><User /></el-icon>
          个人信息
        </h3>
        <div class="info-list">
          <div class="info-item">
            <span class="info-label">用户名：</span>
            <span>{{ userInfo?.username || '暂未设置' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">邮箱：</span>
            <span>{{ userInfo?.email || '暂未设置' }}</span>
          </div>
          <div class="info-item" v-if="userInfo?.studentId">
            <span class="info-label">学号：</span>
            <span>{{ userInfo.studentId }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">手机号：</span>
            <span>{{ userInfo?.phone || '暂未设置' }}</span>
          </div>
        </div>
      </div>

      <!-- 账户设置区域 -->
      <div class="section">
        <h3>
          <el-icon><Setting /></el-icon>
          账户设置
        </h3>
        <div class="setting-list">
          <div class="setting-item" @click="showEditProfileDialog = true">
            <div class="setting-info">
              <el-icon><Edit /></el-icon>
              <span>编辑资料</span>
            </div>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
          <div class="setting-item" @click="showChangePasswordDialog = true">
            <div class="setting-info">
              <el-icon><Lock /></el-icon>
              <span>修改密码</span>
            </div>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
          <div class="setting-item" @click="toggleTheme">
            <div class="setting-info">
              <el-icon><Moon v-if="isDark" /><Sunny v-else /></el-icon>
              <span>{{ isDark ? '浅色模式' : '深色模式' }}</span>
            </div>
            <el-switch 
              v-model="isDark" 
              @change="toggleTheme"
              :active-icon="Moon"
              :inactive-icon="Sunny"
            />
          </div>
          <div class="setting-item" @click="showAboutDialog = true">
            <div class="setting-info">
              <el-icon><InfoFilled /></el-icon>
              <span>关于我们</span>
            </div>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
          <div class="setting-item" @click="navigateToLegal">
            <div class="setting-info">
              <el-icon><Document /></el-icon>
              <span>隐私政策与条款</span>
            </div>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
          <div class="setting-item danger" @click="handleLogout">
            <div class="setting-info">
              <el-icon><SwitchButton /></el-icon>
              <span>退出登录</span>
            </div>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
        </div>
      </div>
    </div>

    <!-- 编辑资料对话框 -->
    <el-dialog 
      v-model="showEditProfileDialog" 
      title="编辑资料"
      width="90%"
      :before-close="handleDialogClose"
    >
      <el-form 
        ref="editProfileFormRef"
        :model="editProfileForm" 
        :rules="editProfileRules"
        label-width="80px"
      >
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="editProfileForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editProfileForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editProfileForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="个人简介">
          <el-input 
            v-model="editProfileForm.bio" 
            type="textarea" 
            :rows="3"
            placeholder="请输入个人简介"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditProfileDialog = false">取消</el-button>
        <el-button type="primary" @click="saveProfile" :loading="profileSaving">保存</el-button>
      </template>
    </el-dialog>

    <!-- 修改密码对话框 -->
    <el-dialog 
      v-model="showChangePasswordDialog" 
      title="修改密码"
      width="90%"
      :before-close="handleDialogClose"
    >
      <el-form 
        ref="changePasswordFormRef"
        :model="changePasswordForm" 
        :rules="changePasswordRules"
        label-width="80px"
      >
        <el-form-item label="当前密码" prop="currentPassword">
          <el-input 
            v-model="changePasswordForm.currentPassword" 
            type="password" 
            placeholder="请输入当前密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input 
            v-model="changePasswordForm.newPassword" 
            type="password" 
            placeholder="请输入新密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input 
            v-model="changePasswordForm.confirmPassword" 
            type="password" 
            placeholder="请再次输入新密码"
            show-password
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showChangePasswordDialog = false">取消</el-button>
        <el-button type="primary" @click="changePassword" :loading="passwordChanging">确认修改</el-button>
      </template>
    </el-dialog>

    <!-- 关于我们对话框 -->
    <el-dialog 
      v-model="showAboutDialog" 
      title="关于我们"
      width="90%"
      :before-close="handleDialogClose"
    >
      <div class="about-content">
        <div class="about-section">
          <h4>湖大萧云云平台</h4>
          <p>为湖大萧云师生提供便捷的校园生活服务平台</p>
        </div>
        <div class="about-section">
          <h4>版本信息</h4>
          <p>版本号：v1.1.0</p>
          <p>更新时间：2025年7月</p>
        </div>
        <div class="about-section">
          <h4>联系我们</h4>
          <p>邮箱：contact@example.com</p>
          <p>QQ群：000000000</p>
        </div>
        <div class="about-section">
          <h4>开发团队</h4>
          <p>湖大萧云信息技术团队</p>
        </div>
      </div>
    </el-dialog>

    <!-- 学生认证对话框 -->
    <el-dialog 
      v-model="showStudentCertDialog" 
      title="学生认证"
      width="90%"
      :before-close="handleDialogClose"
    >
      <el-form 
        ref="studentCertFormRef"
        :model="studentCertForm" 
        :rules="studentCertRules"
        label-width="80px"
      >
        <el-form-item label="学号" prop="studentId">
          <el-input v-model="studentCertForm.studentId" placeholder="请输入学号" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="studentCertForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="专业" prop="major">
          <el-input v-model="studentCertForm.major" placeholder="请输入专业" />
        </el-form-item>
        <el-form-item label="班级" prop="className">
          <el-input v-model="studentCertForm.className" placeholder="请输入班级" />
        </el-form-item>
        <el-form-item label="学生证照片" prop="studentCardImage">
          <el-upload
            class="upload-demo"
            drag
            :auto-upload="false"
            :on-change="handleStudentCardUpload"
            :limit="1"
            accept="image/*"
          >
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              将学生证照片拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                只能上传jpg/png文件，且不超过2MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showStudentCertDialog = false">取消</el-button>
        <el-button type="primary" @click="submitStudentCert" :loading="certSubmitting">提交认证</el-button>
      </template>
    </el-dialog>

    <!-- 黑卡会员认证对话框 -->
    <el-dialog 
      v-model="showBlueCardCertDialog" 
      title="黑卡会员认证"
      width="90%"
      :before-close="handleDialogClose"
    >
      <div class="blue-card-info">
        <div class="blue-card-benefits">
          <h4>黑卡会员特权</h4>
          <ul>
            <li>专属客服支持</li>
            <li>优先参与活动</li>
            <li>专属折扣优惠</li>
            <li>高级功能使用权</li>
          </ul>
        </div>
        <div class="blue-card-requirements">
          <h4>认证方式</h4>
          <p>请填写您的黑卡编号和姓名进行验证：</p>
          <el-form 
            ref="blueCardCertFormRef"
            :model="blueCardCertForm" 
            :rules="blueCardCertRules"
            label-width="80px"
          >
            <el-form-item label="黑卡编号" prop="blueCardNumber">
              <el-input 
                v-model="blueCardCertForm.blueCardNumber" 
                placeholder="请输入黑卡编号（如：BC2024001）"
                maxlength="20"
              />
            </el-form-item>
            <el-form-item label="姓名" prop="realName">
              <el-input 
                v-model="blueCardCertForm.realName" 
                placeholder="请输入真实姓名"
                maxlength="50"
              />
            </el-form-item>
          </el-form>
        </div>
      </div>
      <template #footer>
        <el-button @click="showBlueCardCertDialog = false">取消</el-button>
        <el-button type="primary" @click="submitBlueCardCert" :loading="certSubmitting">提交认证</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, FormInstance } from 'element-plus'
import { 
  ArrowLeft, 
  UserFilled, 
  Star, 
  User, 
  Setting, 
  Edit, 
  Lock, 
  SwitchButton,
  ArrowRight,
  Moon,
  Sunny,
  InfoFilled,
  UploadFilled,
  Document
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { updateProfile, changePassword as changePasswordApi, type ChangePasswordRequest, studentAuth, blueCardAuth, getAuthStatus, type AuthStatus, uploadAvatar } from '@/api/user'
import { buildImageUrl } from '@/utils/imageUtils'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const loading = ref(true)
const showStudentCertDialog = ref(false)
const showBlueCardCertDialog = ref(false)
const showEditProfileDialog = ref(false)
const showChangePasswordDialog = ref(false)
const showAboutDialog = ref(false)
const profileSaving = ref(false)
const passwordChanging = ref(false)
const certSubmitting = ref(false)

// 认证状态数据
const authStatus = ref<AuthStatus | null>(null)

// 主题相关
const isDark = ref(false)

// 头像上传相关
const avatarInputRef = ref<HTMLInputElement>()
const avatarUploading = ref(false)

// 表单引用
const editProfileFormRef = ref<FormInstance>()
const changePasswordFormRef = ref<FormInstance>()
const studentCertFormRef = ref<FormInstance>()
const blueCardCertFormRef = ref<FormInstance>()

// 编辑资料表单
const editProfileForm = ref({
  nickname: '',
  email: '',
  phone: '',
  bio: ''
})

// 修改密码表单
const changePasswordForm = ref({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 学生认证表单
const studentCertForm = ref({
  studentId: '',
  realName: '',
  major: '',
  className: '',
  studentCardImage: null as File | null
})

// 黑卡认证表单
const blueCardCertForm = ref({
  blueCardNumber: '',
  realName: ''
})

// 表单验证规则
const editProfileRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 20, message: '昵称长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email' as const, message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const changePasswordRules = {
  currentPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule: any, value: string, callback: Function) => {
        if (value !== changePasswordForm.value.newPassword) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const studentCertRules = {
  studentId: [
    { required: true, message: '请输入学号', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  major: [
    { required: true, message: '请输入专业', trigger: 'blur' }
  ],
  className: [
    { required: true, message: '请输入班级', trigger: 'blur' }
  ]
}

const blueCardCertRules = {
  blueCardNumber: [
    { required: true, message: '请输入黑卡编号', trigger: 'blur' },
    { pattern: /^BC\d{7}$/, message: '黑卡编号格式不正确，应为BC开头的9位编号', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 10, message: '姓名长度在 2 到 10 个字符', trigger: 'blur' }
  ]
}

// 计算属性 - 从 store 获取用户信息
const userInfo = computed(() => userStore.userInfo)

// 计算头像URL
const avatarUrl = computed(() => {
  const rawUrl = userInfo.value?.avatar || '/default-avatar.png'
  return buildImageUrl(rawUrl)
})

// 初始化主题
function initTheme() {
  const theme = document.documentElement.getAttribute('data-theme')
  isDark.value = theme === 'dark'
}

// 切换主题
function toggleTheme() {
  const newTheme = isDark.value ? 'dark' : 'light'
  document.documentElement.setAttribute('data-theme', newTheme)
  localStorage.setItem('theme', newTheme)
}

// 保存资料
async function saveProfile() {
  if (!editProfileFormRef.value) return
  
  try {
    await editProfileFormRef.value.validate()
    profileSaving.value = true
    
    // 调用API保存用户资料
    await updateProfile(editProfileForm.value)
    
    // 更新本地用户信息
    if (userStore.userInfo) {
      Object.assign(userStore.userInfo, editProfileForm.value)
    }
    
    ElMessage.success('资料保存成功')
    showEditProfileDialog.value = false
  } catch (error: any) {
    console.error('保存资料失败:', error)
    if (error?.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('保存资料失败，请稍后重试')
    }
  } finally {
    profileSaving.value = false
  }
}

// 修改密码
async function changePassword() {
  if (!changePasswordFormRef.value) return
  
  try {
    await changePasswordFormRef.value.validate()
    passwordChanging.value = true
    
    // 调用后端API修改密码
    const requestData: ChangePasswordRequest = {
      currentPassword: changePasswordForm.value.currentPassword,
      newPassword: changePasswordForm.value.newPassword
    }
    
    await changePasswordApi(requestData)
    
    ElMessage.success('密码修改成功')
    showChangePasswordDialog.value = false
    
    // 清空表单
    changePasswordForm.value = {
      currentPassword: '',
      newPassword: '',
      confirmPassword: ''
    }
  } catch (error: any) {
    console.error('修改密码失败:', error)
    // 根据错误类型显示不同的错误信息
    if (error?.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else if (error?.response?.status === 400) {
      ElMessage.error('当前密码不正确')
    } else {
      ElMessage.error('修改密码失败，请稍后重试')
    }
  } finally {
    passwordChanging.value = false
  }
}

// 提交学生认证
async function submitStudentCert() {
  if (!studentCertFormRef.value) return
  
  try {
    await studentCertFormRef.value.validate()
    
    // 检查是否已上传学生证照片
    if (!studentCertForm.value.studentCardImage) {
      ElMessage.error('请上传学生证照片')
      return
    }
    
    certSubmitting.value = true
    
    // 构建FormData
    const formData = new FormData()
    formData.append('studentId', studentCertForm.value.studentId)
    formData.append('realName', studentCertForm.value.realName)
    formData.append('major', studentCertForm.value.major)
    formData.append('className', studentCertForm.value.className)
    formData.append('studentCard', studentCertForm.value.studentCardImage)
    
    // 调用API提交学生认证
    await studentAuth(formData)
    
    ElMessage.success('学生认证申请已提交，请等待审核')
    showStudentCertDialog.value = false
    
    // 重新加载认证状态
    await loadAuthStatus()
    
    // 重新获取用户资料以更新Store中的认证状态
    await userStore.fetchUserProfile()
    
    // 清空表单
    studentCertForm.value = {
      studentId: '',
      realName: '',
      major: '',
      className: '',
      studentCardImage: null
    }
  } catch (error: any) {
    console.error('提交学生认证失败:', error)
    if (error?.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('提交认证失败，请稍后重试')
    }
  } finally {
    certSubmitting.value = false
  }
}

// 提交黑卡会员认证
async function submitBlueCardCert() {
  try {
    // 先验证表单
    if (!blueCardCertFormRef.value) return
    
    await blueCardCertFormRef.value.validate()
    
    certSubmitting.value = true
    
    // 构建FormData，使用编号+姓名验证
    const formData = new FormData()
    formData.append('blueCardNumber', blueCardCertForm.value.blueCardNumber)
    formData.append('realName', blueCardCertForm.value.realName)
    
    // 调用API提交黑卡会员认证
    await blueCardAuth(formData)
    
    ElMessage.success('黑卡会员认证申请已提交，请等待审核')
    showBlueCardCertDialog.value = false
    
    // 重置表单
    blueCardCertForm.value = {
      blueCardNumber: '',
      realName: ''
    }
    
    // 刷新认证状态
    await loadAuthStatus()
    
    // 重新获取用户资料以更新Store中的认证状态
    await userStore.fetchUserProfile()
  } catch (error: any) {
    console.error('提交黑卡会员认证失败:', error)
    if (error?.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('提交认证失败，请稍后重试')
    }
  } finally {
    certSubmitting.value = false
  }
}

// 头像上传相关方法
function triggerAvatarUpload() {
  if (avatarInputRef.value) {
    avatarInputRef.value.click()
  }
}

async function handleAvatarUpload(event: Event) {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  
  if (!file) return
  
  // 验证文件类型
  if (!file.type.startsWith('image/')) {
    ElMessage.error('请选择图片文件')
    return
  }
  
  // 验证文件大小 (最大30MB, 原10MB 已提升)
  if (file.size > 30 * 1024 * 1024) {
    ElMessage.error('图片文件过大，最大支持30MB')
    return
  }
  
  avatarUploading.value = true
  
  try {
    const response = await uploadAvatar(file)
    
    // 统一处理响应格式
    let avatarUrl = null
    if (response && typeof response === 'object') {
      // 新的统一接口响应格式
      const responseData = response.data as any
      if (responseData && responseData.success) {
        avatarUrl = responseData.url
      } else if (responseData && responseData.data) {
        // 兼容旧格式
        avatarUrl = responseData.data.url || responseData.url
      } else {
        // 最后的兼容性处理
        avatarUrl = responseData?.url
      }
    }
    
    // 更新用户头像
    if (userStore.userInfo && avatarUrl) {
      userStore.userInfo.avatar = avatarUrl
    }
    
    // 重新获取用户信息以确保数据同步
    await userStore.fetchUserProfile()
    
    ElMessage.success('头像上传成功')
  } catch (error: any) {
    console.error('头像上传失败:', error)
    if (error?.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('头像上传失败，请稍后重试')
    }
  } finally {
    avatarUploading.value = false
    // 清空input值，允许重复选择同一文件
    if (target) {
      target.value = ''
    }
  }
}

// 处理学生证上传
function handleStudentCardUpload(file: any) {
  studentCertForm.value.studentCardImage = file.raw
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await userStore.logout()
    router.push('/login')
  } catch {
    // 用户取消退出
  }
}

function handleDialogClose(done: () => void) {
  done()
}

// 跳转到法律文档页面
function navigateToLegal() {
  router.push('/legal')
}

// 加载认证状态
async function loadAuthStatus() {
  try {
    console.log('🔍 开始获取认证状态...')
    const response = await getAuthStatus()
    console.log('认证状态响应:', response)
    
    // 解析响应数据
    let responseData
    if ((response as any).data?.data) {
      responseData = (response as any).data
    } else if ((response as any).data) {
      responseData = (response as any).data
    } else {
      responseData = response
    }
    
    if (responseData && responseData.code === 200) {
      authStatus.value = responseData.data
      console.log('✅ 认证状态数据加载成功:', authStatus.value)
    } else {
      console.warn('⚠️ 认证状态响应格式异常:', responseData)
      // 设置默认的认证状态
      authStatus.value = {
        isStudent: false,
        isBlueCard: false,
        studentAuth: undefined,
        blueCardAuth: undefined
      }
    }
  } catch (error: any) {
    console.error('❌ 获取认证状态失败:', error)
    // 设置默认的认证状态，不影响页面正常显示
    authStatus.value = {
      isStudent: false,
      isBlueCard: false,
      studentAuth: undefined,
      blueCardAuth: undefined
    }
    
    // 只有在不是404和403错误时才显示错误消息
    if (error?.response?.status !== 404 && error?.response?.status !== 403) {
      ElMessage.warning('获取认证状态失败，部分功能可能不可用')
    }
  }
}

// 初始化编辑表单
function initEditForm() {
  if (userInfo.value) {
    editProfileForm.value = {
      nickname: userInfo.value.nickname || '',
      email: userInfo.value.email || '',
      phone: userInfo.value.phone || '',
      bio: '' // 用户信息中暂时没有bio字段，使用空字符串
    }
  }
}

// 页面挂载时加载数据
onMounted(async () => {
  try {
    // 初始化主题
    initTheme()
    
    // 确保用户已登录，如果没有用户信息先获取
    if (!userStore.userInfo) {
      console.log('🔍 用户信息为空，尝试获取...')
      try {
        await userStore.fetchUserProfile()
        console.log('✅ 用户信息获取成功')
      } catch (profileError) {
        console.error('❌ 获取用户信息失败:', profileError)
        ElMessage.error('获取用户信息失败，请重新登录')
        router.push('/login')
        return
      }
    } else {
      // 如果已经有用户信息，直接显示
    }
    
    // 初始化编辑表单
    initEditForm()
    
    // 并行加载其他数据，不阻塞主要功能
    const loadTasks = [
      loadAuthStatus().catch((error: any) => {
        console.warn('获取认证状态失败:', error)
      })
    ]
    
    await Promise.allSettled(loadTasks)
    console.log('✅ 页面数据加载完成')
    
  } catch (error) {
    console.error('❌ 页面初始化失败:', error)
    ElMessage.error('页面加载失败，请刷新重试')
  } finally {
    loading.value = false
  }
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.profile-page {
  background: var(--background-color);
  min-height: 100vh;
  padding-bottom: 20px;
  
  @include mobile {
    @include mobile-container;
  }
  
  @include tablet {
    @include container;
  }
  
  @include desktop {
    @include container;
  }
}

.header-nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: var(--card-bg);
  border-bottom: 1px solid var(--border-color);
  position: sticky;
  top: 0;
  z-index: 10;
  
  @include mobile {
    padding: 12px $spacing-md;
  }
  
  @include tablet {
    padding: 16px 0;
  }
  
  @include desktop {
    padding: 20px 0;
  }
  
  .back-btn {
    background: var(--background-color);
    border: 1px solid var(--border-color);
    color: var(--el-color-primary);
    
    &:hover {
      background: var(--accent-color);
    }
  }
  
  .page-title {
    font-size: 18px;
    font-weight: 600;
    color: var(--text-color-primary);
    margin: 0;
    
    @include tablet {
      font-size: 20px;
    }
    
    @include desktop {
      font-size: 22px;
    }
  }
  
  .header-actions {
    .el-button {
      color: var(--text-color-secondary);
      
      &:hover {
        color: var(--el-color-primary);
      }
    }
    
    .message-badge {
      :deep(.el-badge__content) {
        top: -8px;
        right: -8px;
      }
    }
  }
}

.loading-container {
  padding: 20px;
  
  @include mobile {
    padding: 20px $spacing-md;
  }
  
  @include tablet {
    padding: 24px 0;
  }
}

.profile-content {
  max-width: 600px;
  margin: 0 auto;
  padding: 0 16px;
}

.profile-header {
  background: var(--card-bg);
  border-radius: 12px;
  padding: 24px;
  margin: 16px 0;
  box-shadow: var(--shadow-sm);
  
  @include mobile {
    padding: 20px;
  }
  
  @include tablet {
    padding: 32px;
    margin: 24px 0;
  }

  .avatar-section {
    display: flex;
    align-items: center;
    gap: 16px;
    
    @include mobile {
      flex-direction: column;
      text-align: center;
    }
    
    @include tablet {
      gap: 24px;
    }

    .avatar {
      position: relative;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        .avatar-overlay {
          opacity: 1;
        }
      }
      
      img {
        width: 80px;
        height: 80px;
        border-radius: 50%;
        object-fit: cover;
        border: 3px solid var(--el-color-primary-light-8);
        transition: all 0.3s ease;
        
        @include tablet {
          width: 96px;
          height: 96px;
        }
        
        @include desktop {
          width: 110px;
          height: 110px;
        }
      }
      
      .avatar-overlay {
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: rgba(0, 0, 0, 0.6);
        border-radius: 50%;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        opacity: 0;
        transition: all 0.3s ease;
        color: white;
        font-size: 12px;
        
        @include tablet {
          font-size: 14px;
        }
        
        .el-icon {
          font-size: 20px;
          margin-bottom: 4px;
          
          @include tablet {
            font-size: 24px;
          }
        }
        
        span {
          font-weight: 500;
        }
      }
    }

    .user-basic-info {
      flex: 1;

      h2 {
        margin: 0 0 8px 0;
        font-size: 24px;
        font-weight: 600;
        color: var(--text-color-primary);
        
        @include mobile {
          font-size: 20px;
        }
        
        @include tablet {
          font-size: 28px;
        }
      }

      .user-email {
        margin: 0 0 12px 0;
        color: var(--text-color-secondary);
        font-size: 14px;
        
        @include tablet {
          font-size: 16px;
        }
      }

      .user-badges {
        display: flex;
        gap: 8px;
        flex-wrap: wrap;
        
        @include mobile {
          justify-content: center;
        }
        
        .el-tag {
          :deep(.el-tag__content) {
            align-items: center;
            gap: 4px;
          }
        }
      }
    }
  }
}

.section {
  background: var(--card-bg);
  border-radius: 12px;
  padding: 20px;
  margin: 16px 0;
  box-shadow: var(--shadow-sm);
  
  @include mobile {
    padding: 16px;
  }
  
  @include tablet {
    padding: 24px;
    margin: 24px 0;
  }

  h3 {
    display: flex;
    align-items: center;
    gap: 8px;
    margin: 0 0 16px 0;
    font-size: 16px;
    font-weight: 600;
    color: var(--text-color-primary);
    
    @include mobile {
      font-size: 15px;
    }
    
    @include tablet {
      font-size: 18px;
    }

    .el-icon {
      color: var(--el-color-primary);
    }
  }
}

.certification-cards {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.cert-card {
  border: 2px solid var(--border-color);
  border-radius: 12px;
  padding: 16px;
  transition: all 0.3s ease;
  background: var(--background-color);
  
  @include mobile {
    padding: 14px;
  }
  
  @include tablet {
    padding: 20px;
  }

  &.verified {
    border-color: var(--el-color-success);
    background: var(--el-color-success-light-9);
  }

  &.disabled {
    opacity: 0.6;
    cursor: not-allowed;
  }
  
  &:hover:not(.disabled) {
    border-color: var(--el-color-primary-light-5);
    background: var(--accent-color);
  }

  .cert-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 12px;

    .cert-icon {
      width: 40px;
      height: 40px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      background: var(--el-color-primary-light-8);
      
      @include tablet {
        width: 48px;
        height: 48px;
      }
      
      .el-icon {
        color: var(--el-color-primary);
        font-size: 20px;
        
        @include tablet {
          font-size: 24px;
        }
      }
    }

    .cert-info {
      flex: 1;

      h4 {
        margin: 0 0 4px 0;
        font-size: 16px;
        font-weight: 600;
        color: var(--text-color-primary);
        
        @include mobile {
          font-size: 15px;
        }
        
        @include tablet {
          font-size: 18px;
        }
      }

      .cert-status {
        margin: 0;
        font-size: 14px;
        color: var(--text-color-secondary);
        
        @include mobile {
          font-size: 13px;
        }
        
        @include tablet {
          font-size: 15px;
        }
        
        &.verified {
          color: var(--el-color-success);
        }

        &.pending {
          color: var(--el-color-warning);
        }

        &.rejected {
          color: var(--el-color-danger);
        }

        &.disabled {
          color: var(--text-color-placeholder);
        }
      }
    }
  }

  .cert-details {
    margin: 12px 0;
    padding: 12px;
    background: var(--background-color);
    border-radius: 8px;

    p {
      margin: 4px 0;
      font-size: 14px;
      color: var(--el-text-color-regular);

      .label {
        color: var(--el-text-color-secondary);
        font-weight: 500;
      }
    }
  }

  .cert-reject-reason {
    margin: 12px 0;
    padding: 12px;
    background: #fef0f0;
    border: 1px solid #fbc4c4;
    border-radius: 8px;

    p {
      margin: 0;
      color: var(--el-color-danger);
      font-size: 14px;

      .label {
        font-weight: 500;
      }
    }
  }
}

.info-list, .setting-list {
  .info-item, .setting-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 0;
    border-bottom: 1px solid var(--el-border-color-lighter);

    &:last-child {
      border-bottom: none;
    }
    
    &:hover {
      background: var(--accent-color);
    }
  }

  .info-item {
    .info-label {
      color: var(--text-color-secondary);
      font-weight: 500;
    }
  }

  .setting-item {
    cursor: pointer;
    transition: all 0.2s ease;

    &.danger {
      .setting-info span {
        color: var(--el-color-danger);
      }

      .el-icon {
        color: var(--el-color-danger);
      }
    }

    .setting-info {
      display: flex;
      align-items: center;
      gap: 12px;

      .el-icon {
        color: var(--text-color-secondary);
        font-size: 18px;
        
        @include tablet {
          font-size: 20px;
        }
      }

      span {
        color: var(--text-color-primary);
        font-weight: 500;
        font-size: 14px;
        
        @include tablet {
          font-size: 16px;
        }
      }
    }

    .arrow {
      color: var(--text-color-placeholder);
      font-size: 14px;
    }
  }
}

.cert-form {
  padding: 20px;
  text-align: center;
  color: var(--text-color-regular);
  
  @include tablet {
    padding: 32px;
  }
}

// 新增样式
.about-content {
  .about-section {
    margin-bottom: 24px;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    h4 {
      color: var(--text-color-primary);
      font-size: 16px;
      font-weight: 600;
      margin-bottom: 8px;
    }
    
    p {
      color: var(--text-color-secondary);
      font-size: 14px;
      margin: 4px 0;
      line-height: 1.5;
    }
  }
}

.blue-card-info {
  .blue-card-benefits, .blue-card-requirements {
    margin-bottom: 24px;
    
    h4 {
      color: var(--text-color-primary);
      font-size: 16px;
      font-weight: 600;
      margin-bottom: 12px;
    }
    
    p {
      color: var(--text-color-secondary);
      font-size: 14px;
      margin-bottom: 8px;
      line-height: 1.5;
    }
    
    ul {
      margin: 8px 0;
      padding-left: 20px;
      
      li {
        color: var(--text-color-regular);
        font-size: 14px;
        margin: 6px 0;
        line-height: 1.4;
      }
    }
  }
}

.upload-demo {
  width: 100%;
  
  :deep(.el-upload-dragger) {
    border: 2px dashed var(--border-color);
    border-radius: 8px;
    padding: 40px;
    
    &:hover {
      border-color: var(--el-color-primary);
    }
  }
}
</style>
