<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useUserStore } from '@/stores/user'
import { useRouter, useRoute } from 'vue-router'
import { User, Lock, Hide, View } from '@element-plus/icons-vue'

const userStore = useUserStore()
const router = useRouter()
const route = useRoute()

const loading = ref(false)
const showPassword = ref(false)

const loginForm = reactive({
  username: '',
  password: '',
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
}

const formRef = ref()

const handleLogin = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true
      try {
        await userStore.login(loginForm)
        // 登录成功后跳转
        const redirect = (route.query.redirect as string) || '/'
        router.replace(redirect)
      } catch (error: any) {
        console.error('登录失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}

const handleGuestLogin = async () => {
  loading.value = true
  try {
    await userStore.loginAsGuest()
    // 游客登录成功后跳转
    const redirect = (route.query.redirect as string) || '/'
    router.replace(redirect)
  } catch (error: any) {
    console.error('游客登录失败:', error)
  } finally {
    loading.value = false
  }
}

const goToRegister = () => {
  router.push('/register')
}

const browseAsGuest = () => {
  // 获取重定向目标，如果没有则跳转到首页
  const redirect = (route.query.redirect as string) || '/'
  router.replace(redirect)
}

const handleImageError = (event: Event) => {
  const img = event.target as HTMLImageElement
  img.style.display = 'none'
}
</script>

<template>
  <div class="login-container">
    <!-- 登录卡片 -->
    <div class="glass-component login-card">
      <div class="glass-content">
        <!-- 登录头部 -->
        <div class="login-header">
          <img src="/logo.png" alt="湖大萧云云" class="logo" @error="handleImageError" />
          <h1 class="title">湖大萧云</h1>
          <p class="subtitle">请登录您的账号</p>
        </div>

        <!-- 登录表单 -->
        <el-form
          ref="formRef"
          :model="loginForm"
          :rules="rules"
          class="glass-form"
          size="large"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username">
            <div class="glass-input-wrapper">
              <el-input
                v-model="loginForm.username"
                placeholder="请输入用户名"
                :prefix-icon="User"
                clearable
                class="glass-input"
              />
            </div>
          </el-form-item>
          
          <el-form-item prop="password">
            <div class="glass-input-wrapper">
              <el-input
                v-model="loginForm.password"
                :type="showPassword ? 'text' : 'password'"
                placeholder="请输入密码"
                :prefix-icon="Lock"
                clearable
                class="glass-input"
              >
                <template #suffix>
                  <el-icon 
                    class="password-icon" 
                    @click="showPassword = !showPassword"
                  >
                    <Hide v-if="showPassword" />
                    <View v-else />
                  </el-icon>
                </template>
              </el-input>
            </div>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              class="glass-button"
              :loading="loading"
              :disabled="loading"
              @click="handleLogin"
            >
              {{ loading ? '登录中...' : '登录' }}
            </el-button>
          </el-form-item>
          
          <!-- 游客模式小文字链接 -->
          <div class="guest-login-section">
            <el-text 
              type="info" 
              style="cursor: pointer; font-size: 12px; color: #909399; text-decoration: underline;"
              @click="handleGuestLogin"
            >
              {{ loading ? '进入中...' : '游客模式' }}
            </el-text>
          </div>
        </el-form>

        <!-- 登录底部 -->
        <div class="login-footer">
          <!-- 仅浏览入口 -->
          <div class="guest-browse">
            <el-button 
              text 
              class="guest-browse-btn"
              @click="browseAsGuest"
            >
              <el-icon><View /></el-icon>
              <span>仅浏览，暂不登录</span>
            </el-button>
            <p class="guest-tip">登录后可享受更多个性化服务</p>
          </div>

          <!-- 分割线 -->
          <div class="divider">
            <span class="divider-text">或</span>
          </div>

          <!-- 注册入口 -->
          <div class="register-section">
            <span>还没有账号？</span>
            <el-button link @click="goToRegister" class="register-link">立即注册</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
// 主题色变量
$theme-color: #007750;
$theme-light: rgba(0, 119, 80, 0.1);
$theme-medium: rgba(0, 119, 80, 0.3);

.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  padding: 20px;
  /* 简化背景，避免动画冲突 */
  background: linear-gradient(135deg, #ffffff 0%, $theme-color 100%);
}

.login-card {
  width: 100%;
  max-width: 420px;
  position: relative;
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 
    0 8px 32px 0 rgba(0, 119, 80, 0.2),
    0 2px 8px 0 rgba(0, 0, 0, 0.1);
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(15px);
  -webkit-backdrop-filter: blur(15px);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.glass-content {
  position: relative;
  z-index: 3;
  padding: 2.5rem;
  color: white;
}

.login-header {
  text-align: center;
  margin-bottom: 2rem;

  .logo {
    width: 80px;
    height: 80px;
    margin: 0 auto 16px auto;
    border-radius: 50%;
    background: rgba(0, 119, 80, 0.2);
    backdrop-filter: blur(10px);
    display: flex;
    align-items: center;
    justify-content: center;
    border: 1px solid rgba(255, 255, 255, 0.3);
    box-shadow: 0 4px 16px rgba(0, 119, 80, 0.3);

    img {
      width: 60%;
      height: 60%;
      object-fit: contain;
    }
  }

  .title {
    font-size: 2rem;
    font-weight: 700;
    color: #fff;
    margin: 0 0 8px 0;
    text-shadow: 0 2px 8px rgba(0, 119, 80, 0.5);
  }

  .subtitle {
    color: rgba(255, 255, 255, 0.8);
    font-size: 1rem;
    margin: 0;
    text-shadow: 0 1px 4px rgba(0, 0, 0, 0.3);
  }
}

.glass-form {
  .el-form-item {
    margin-bottom: 1.5rem;

    :deep(.el-form-item__error) {
      color: #ff6b6b;
      background: rgba(255, 107, 107, 0.1);
      padding: 4px 8px;
      border-radius: 6px;
      backdrop-filter: blur(5px);
      font-size: 0.875rem;
    }
  }
}

.glass-input-wrapper {
  position: relative;
}

.glass-input {
  :deep(.el-input__wrapper) {
    background: rgba(255, 255, 255, 0.15);
    border: 1px solid rgba(255, 255, 255, 0.2);
    border-radius: 12px;
    padding: 12px 16px;
    backdrop-filter: blur(10px);
    transition: all 0.3s ease;
    box-shadow: inset 0 1px 4px rgba(0, 0, 0, 0.1);

    &:hover {
      background: rgba(255, 255, 255, 0.2);
      border-color: rgba(0, 119, 80, 0.4);
      box-shadow: 
        inset 0 1px 4px rgba(0, 0, 0, 0.1),
        0 0 12px rgba(0, 119, 80, 0.3);
    }

    &.is-focus {
      background: rgba(255, 255, 255, 0.25);
      border-color: $theme-color;
      box-shadow: 
        inset 0 1px 4px rgba(0, 0, 0, 0.1),
        0 0 16px rgba(0, 119, 80, 0.4);
    }
  }

  :deep(.el-input__inner) {
    color: #fff;
    font-size: 1rem;
    font-weight: 500;

    &::placeholder {
      color: rgba(255, 255, 255, 0.6);
    }
  }

  :deep(.el-input__prefix-inner) {
    color: rgba(255, 255, 255, 0.8);
  }

  :deep(.el-input__suffix-inner) {
    color: rgba(255, 255, 255, 0.8);
  }
}

.password-icon {
  cursor: pointer;
  transition: all 0.3s ease;

  &:hover {
    color: $theme-color !important;
    transform: scale(1.1);
  }
}

.glass-button {
  width: 100%;
  height: 48px;
  border: none;
  border-radius: 12px;
  background: linear-gradient(135deg, $theme-color 0%, #00a766 100%);
  color: #fff;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
  position: relative;
  overflow: hidden;
  box-shadow: 
    0 4px 16px rgba(0, 119, 80, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.2);

  &:hover {
    transform: translateY(-2px);
    box-shadow: 
      0 6px 20px rgba(0, 119, 80, 0.5),
      inset 0 1px 0 rgba(255, 255, 255, 0.3);
    background: linear-gradient(135deg, #008855 0%, #00bb77 100%);
  }

  &:active {
    transform: translateY(0);
  }

  &.is-loading {
    background: rgba(0, 119, 80, 0.7);
  }

  :deep(.el-button__text) {
    color: #fff;
    font-weight: 600;
  }

  :deep(.el-loading-spinner) {
    .path {
      stroke: #fff;
    }
  }
}

.login-footer {
  text-align: center;
  margin-top: 1.5rem;
  color: rgba(255, 255, 255, 0.8);
  font-size: 0.9rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;

  .guest-browse {
    margin-bottom: 1.5rem;

    .guest-browse-btn {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      width: 100%;
      padding: 12px 16px;
      background: rgba(255, 255, 255, 0.1);
      border: 1px solid rgba(255, 255, 255, 0.2);
      border-radius: 12px;
      color: rgba(255, 255, 255, 0.9) !important;
      font-size: 0.95rem;
      font-weight: 500;
      backdrop-filter: blur(10px);
      transition: all 0.3s ease;

      &:hover {
        background: rgba(255, 255, 255, 0.15);
        border-color: rgba(255, 255, 255, 0.3);
        color: #fff !important;
        transform: translateY(-1px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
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
      font-size: 0.8rem;
      color: rgba(255, 255, 255, 0.6);
      line-height: 1.4;
    }
  }

  .divider {
    position: relative;
    margin: 1.5rem 0;
    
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
        rgba(255, 255, 255, 0.3),
        transparent
      );
      transform: translateY(-50%);
    }

    .divider-text {
      position: relative;
      background: rgba(255, 255, 255, 0.1);
      padding: 4px 12px;
      border-radius: 12px;
      font-size: 0.8rem;
      color: rgba(255, 255, 255, 0.7);
      backdrop-filter: blur(5px);
    }
  }

  .register-section {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 4px;
    font-size: 0.9rem;
  }

  .register-link {
    color: $theme-color !important;
    font-weight: 600;
    border-radius: 8px;
    box-shadow: 0 4px 12px rgba(0, 119, 80, 0.3);
    transition: all 0.3s ease;
    padding: 0 4px;
    border-radius: 4px;

    &:hover {
      color: #00a766 !important;
      text-shadow: 0 2px 8px rgba(0, 119, 80, 0.5);
      background: rgba(255, 255, 255, 0.1);
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .login-container {
    padding: 16px;
  }

  .glass-content {
    padding: 2rem;
  }

  .login-header {
    .logo {
      width: 70px;
      height: 70px;
    }

    .title {
      font-size: 1.75rem;
    }

    .subtitle {
      font-size: 0.9rem;
    }
  }

  .glass-button {
    height: 44px;
    font-size: 0.95rem;
  }

  .login-footer {
    .guest-browse {
      .guest-browse-btn {
        padding: 10px 14px;
        font-size: 0.9rem;
      }

      .guest-tip {
        font-size: 0.75rem;
      }
    }

    .register-section {
      font-size: 0.85rem;
    }
  }
}

@media (max-width: 480px) {
  .glass-content {
    padding: 1.5rem;
  }

  .login-card {
    max-width: 100%;
    border-radius: 16px;
  }
}
</style>
