<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Message, Hide, View, School, Calendar } from '@element-plus/icons-vue'
import { register } from '@/api/user'

const router = useRouter()

const loading = ref(false)
const showPassword = ref(false)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  email: '',
  nickname: '',
  studentId: '',
  major: '',
  gradeYear: undefined as number | undefined,
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_!@#$%^&*()+=-]+$/, message: '用户名可包含字母、数字、下划线及常见符号（如!@#$%^&*()+=-）', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 8, max: 20, message: '密码长度在 8 到 20 个字符', trigger: 'blur' },
    { pattern: /^(?=.*[A-Za-z])(?=.*\d).{8,20}$/, message: '密码需包含字母和数字，长度8-20位，可包含符号', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: (rule: any, value: string, callback: any) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入的密码不一致'));
        } else {
          callback();
        }
      }, trigger: 'blur' }
  ],
  email: [
    { type: 'email' as const, message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  nickname: [
    { max: 50, message: '昵称长度不能超过50个字符', trigger: 'blur' }
  ],
  studentId: [
    { max: 20, message: '学号长度不能超过20个字符', trigger: 'blur' }
  ],
  major: [
    { max: 100, message: '专业长度不能超过100个字符', trigger: 'blur' }
  ]
}

const formRef = ref()

const handleRegister = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true
      try {
        // 准备提交数据，过滤空字符串
        const submitData = {
          username: registerForm.username,
          password: registerForm.password,
          confirmPassword: registerForm.confirmPassword,
          // 只有当邮箱不为空时才包含邮箱字段
          ...(registerForm.email.trim() && { email: registerForm.email.trim() }),
          // 只有当昵称不为空时才包含昵称字段
          ...(registerForm.nickname.trim() && { nickname: registerForm.nickname.trim() }),
          // 只有当学号不为空时才包含学号字段
          ...(registerForm.studentId.trim() && { studentId: registerForm.studentId.trim() }),
          // 只有当专业不为空时才包含专业字段
          ...(registerForm.major.trim() && { major: registerForm.major.trim() }),
          // 只有当年级不为空时才包含年级字段
          ...(registerForm.gradeYear && { gradeYear: registerForm.gradeYear }),
        }
        
        await register(submitData)
        ElMessage.success('注册成功，请登录')
        router.push('/login')
      } catch (error: any) {
        ElMessage.error(error.message || '注册失败')
      } finally {
        loading.value = false
      }
    }
  })
}

const goToLogin = () => {
  router.push('/login')
}

const browseAsGuest = () => {
  // 直接跳转到首页进行浏览
  router.replace('/')
}
</script>

<template>
  <div class="register-container">
    <div class="register-box">
      <div class="register-header">
        <img src="/logo.png" alt="湖大萧云云" class="logo" />
        <h1 class="title">注册账号</h1>
        <p class="subtitle">创建您的湖大萧云云账号</p>
      </div>

      <el-form
        ref="formRef"
        :model="registerForm"
        :rules="rules"
        class="register-form"
        size="large"
      >
        <el-form-item prop="username">
          <el-input
            v-model="registerForm.username"
            placeholder="请输入用户名"
            :prefix-icon="User"
            clearable
          />
        </el-form-item>

  <el-form-item prop="password">
          <el-input
            v-model="registerForm.password"
            :type="showPassword ? 'text' : 'password'"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            clearable
          >
            <template #suffix>
              <el-icon 
                class="password-icon" 
                @click="showPassword = !showPassword"
              >
                <View v-if="showPassword" />
                <Hide v-else />
              </el-icon>
            </template>

          </el-input>
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            :type="showPassword ? 'text' : 'password'"
            placeholder="请再次输入密码"
            :prefix-icon="Lock"
            clearable
          />
        </el-form-item>

        <el-form-item prop="email">
          <el-input
            v-model="registerForm.email"
            placeholder="请输入邮箱（可选）"
            :prefix-icon="Message"
            clearable
          />
        </el-form-item>

        <el-form-item prop="nickname">
          <el-input
            v-model="registerForm.nickname"
            placeholder="请输入昵称（可选）"
            :prefix-icon="User"
            clearable
          />
        </el-form-item>

        <el-form-item prop="studentId">
          <el-input
            v-model="registerForm.studentId"
            placeholder="请输入学号（可选）"
            :prefix-icon="School"
            clearable
          />
        </el-form-item>

        <el-form-item prop="major">
          <el-input
            v-model="registerForm.major"
            placeholder="请输入专业（可选）"
            :prefix-icon="School"
            clearable
          />
        </el-form-item>

        <el-form-item prop="gradeYear">
          <el-input
            v-model.number="registerForm.gradeYear"
            type="number"
            placeholder="请输入年级（可选，如2021）"
            :prefix-icon="Calendar"
            clearable
          />
        </el-form-item>

        <el-form-item>
          <el-button
            :loading="loading"
            type="primary"
            class="register-button"
            @click="handleRegister"
          >
            注册
          </el-button>
        </el-form-item>
      </el-form>

      <div class="register-footer">
        <!-- 仅浏览入口 -->
        <div class="guest-browse">
          <el-button 
            text 
            class="guest-browse-btn"
            @click="browseAsGuest"
          >
            <el-icon><View /></el-icon>
            <span>仅浏览，暂不注册</span>
          </el-button>
          <p class="guest-tip">注册后可享受个性化服务和更多功能</p>
        </div>

        <!-- 分割线 -->
        <div class="divider">
          <span class="divider-text">或</span>
        </div>

        <!-- 登录入口 -->
        <div class="login-section">
          已有账号？
          <el-button type="text" @click="goToLogin">立即登录</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #ffffff;
  padding: 20px;
}

.register-box {
  width: 100%;
  max-width: 420px;
  padding: 40px;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 1px solid #f0f0f0;

  @media (max-width: 480px) {
    padding: 30px 24px;
    max-width: 350px;
    box-shadow: none;
    border: none;
  }
}

.register-header {
  text-align: center;
  margin-bottom: 32px;

  .logo {
    width: 64px;
    height: 64px;
    margin-bottom: 16px;
  }

  .title {
    font-size: 28px;
    font-weight: 600;
    color: #333333;
    margin: 0 0 8px 0;
  }

  .subtitle {
    color: #666666;
    margin: 0;
    font-size: 14px;
  }
}

.register-form {
  .el-form-item {
    margin-bottom: 20px;
  }

  .password-icon {
    cursor: pointer;
    color: #999999;
    
    &:hover {
      color: #666666;
    }
  }
}

.register-button {
  width: 100%;
  height: 44px;
  font-size: 16px;
  font-weight: 500;
  background: #007750;
  border-color: #007750;
  
  &:hover {
    background: #005c3b;
    border-color: #005c3b;
  }
}

.register-footer {
  text-align: center;
  margin-top: 24px;
  color: #666666;
  
  .guest-browse {
    margin-bottom: 20px;

    .guest-browse-btn {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      width: 100%;
      padding: 12px 16px;
      background: #f8f9fa;
      border: 1px solid #e9ecef;
      border-radius: 8px;
      color: #6c757d !important;
      font-size: 14px;
      font-weight: 500;
      transition: all 0.3s ease;

      &:hover {
        background: #e9ecef;
        border-color: #007750;
        color: #007750 !important;
        transform: translateY(-1px);
      }

      &:active {
        transform: translateY(0);
      }

      .el-icon {
        font-size: 16px;
      }
    }

    .guest-tip {
      margin: 8px 0 0 0;
      font-size: 12px;
      color: #9ca3af;
      line-height: 1.4;
    }
  }

  .divider {
    position: relative;
    margin: 16px 0;
    
    &::before {
      content: '';
      position: absolute;
      top: 50%;
      left: 0;
      right: 0;
      height: 1px;
      background: linear-gradient(
        to right,
        transparent,
        #e9ecef,
        transparent
      );
      transform: translateY(-50%);
    }

    .divider-text {
      position: relative;
      background: #ffffff;
      padding: 4px 12px;
      font-size: 12px;
      color: #9ca3af;
    }
  }

  .login-section {
    font-size: 14px;
    color: #666666;
  }
  
  .el-button {
    margin-left: 4px;
    color: #007750;
    padding: 0 4px;
    
    &:hover {
      color: #005c3b;
      background: #f8f9fa;
    }
  }
}

/* 响应式设计 */
@media (max-width: 480px) {
  .register-container {
    padding: 0;
    background: #f8f9fa;
  }
  
  .register-box {
    margin: 0;
    border-radius: 0;
    min-height: 100vh;
    display: flex;
    flex-direction: column;
    justify-content: center;
  }
}
</style>
