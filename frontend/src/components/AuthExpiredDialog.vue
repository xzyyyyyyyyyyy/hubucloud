<template>
  <el-dialog
    v-model="visible"
    title="登录状态过期"
    width="400px"
    :before-close="handleClose"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    center
    class="auth-expired-dialog"
  >
    <div class="dialog-content">
      <el-icon class="warning-icon" color="#E6A23C" size="48">
        <WarningFilled />
      </el-icon>
      
      <div class="message">
        <h3>登录已过期</h3>
        <p>{{ message }}</p>
      </div>
      
      <div class="actions">
        <el-button 
          type="primary" 
          size="large" 
          @click="handleLogin"
          :loading="loading"
          class="login-btn"
        >
          立即登录
        </el-button>
        <el-button 
          size="large" 
          @click="handleCancel"
          :disabled="loading"
          class="cancel-btn"
        >
          稍后登录
        </el-button>
      </div>
      
      <div class="tips">
        <p>💡 为了保护您的账户安全，请定期重新登录</p>
      </div>
    </div>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { WarningFilled } from '@element-plus/icons-vue'

interface Props {
  modelValue: boolean
  message?: string
}

interface Emits {
  (e: 'update:modelValue', value: boolean): void
  (e: 'login'): void
  (e: 'cancel'): void
}

const props = withDefaults(defineProps<Props>(), {
  message: '为了保护您的账户安全，请重新登录以继续使用'
})

const emit = defineEmits<Emits>()

const router = useRouter()
const loading = ref(false)

const visible = computed({
  get: () => props.modelValue,
  set: (value: boolean) => emit('update:modelValue', value)
})

const handleLogin = async () => {
  loading.value = true
  try {
    emit('login')
    await router.push('/login')
    visible.value = false
  } catch (error) {
    console.error('跳转登录页失败:', error)
  } finally {
    loading.value = false
  }
}

const handleCancel = () => {
  emit('cancel')
  visible.value = false
}

const handleClose = () => {
  if (!loading.value) {
    handleCancel()
  }
}
</script>

<style scoped lang="scss">
.auth-expired-dialog {
  .dialog-content {
    text-align: center;
    padding: 20px 0;
    
    .warning-icon {
      margin-bottom: 20px;
    }
    
    .message {
      margin-bottom: 30px;
      
      h3 {
        color: #303133;
        font-size: 20px;
        font-weight: 600;
        margin: 0 0 12px 0;
      }
      
      p {
        color: #606266;
        font-size: 14px;
        line-height: 1.5;
        margin: 0;
      }
    }
    
    .actions {
      display: flex;
      justify-content: center;
      gap: 12px;
      margin-bottom: 20px;
      
      .el-button {
        min-width: 100px;
      }
      
      .login-btn {
        background: linear-gradient(135deg, #409eff 0%, #67c23a 100%);
        border: none;
        
        &:hover {
          opacity: 0.9;
        }
      }
    }
    
    .tips {
      padding: 15px;
      background: #f8f9fa;
      border-radius: 8px;
      margin-top: 15px;
      
      p {
        color: #909399;
        font-size: 12px;
        margin: 0;
        line-height: 1.4;
      }
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .auth-expired-dialog {
    :deep(.el-dialog) {
      width: 90vw !important;
      margin: 0 auto;
    }
    
    .dialog-content {
      padding: 15px 0;
      
      .actions {
        flex-direction: column;
        align-items: center;
        
        .el-button {
          width: 200px;
        }
      }
    }
  }
}
</style>
