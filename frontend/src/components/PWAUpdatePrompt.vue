<template>
  <div v-if="showUpdatePrompt" class="pwa-update-prompt">
    <div class="update-content">
      <div class="update-icon">🔄</div>
      <div class="update-text">
        <h4>发现新版本</h4>
        <p>湖大萧云有新功能和优化，立即更新获得更佳体验</p>
      </div>
      <div class="update-actions">
        <el-button size="small" @click="dismissUpdate">稍后更新</el-button>
        <el-button type="primary" size="small" @click="updateApp">立即更新</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'

const showUpdatePrompt = ref(false)
let registration: ServiceWorkerRegistration | null = null

const updateApp = async () => {
  if (registration && registration.waiting) {
    registration.waiting.postMessage({ action: 'skipWaiting' })
    showUpdatePrompt.value = false
    ElMessage.success('正在更新应用...')
    
    // 监听 Service Worker 控制权变更
    navigator.serviceWorker.addEventListener('controllerchange', () => {
      window.location.reload()
    })
  }
}

const dismissUpdate = () => {
  showUpdatePrompt.value = false
}

onMounted(() => {
  if ('serviceWorker' in navigator) {
    navigator.serviceWorker.ready.then(reg => {
      registration = reg
      
      // 监听Service Worker更新
      reg.addEventListener('updatefound', () => {
        const newWorker = reg.installing
        if (newWorker) {
          newWorker.addEventListener('statechange', () => {
            if (newWorker.state === 'installed' && navigator.serviceWorker.controller) {
              // 新版本可用
              showUpdatePrompt.value = true
            }
          })
        }
      })
    })
  }
})

onUnmounted(() => {
  showUpdatePrompt.value = false
})
</script>

<style scoped lang="scss">
.pwa-update-prompt {
  position: fixed;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 9999;
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
  padding: 16px;
  max-width: 360px;
  width: 90vw;
  animation: slideUp 0.3s ease-out;
  
  @keyframes slideUp {
    from {
      transform: translateX(-50%) translateY(100%);
      opacity: 0;
    }
    to {
      transform: translateX(-50%) translateY(0);
      opacity: 1;
    }
  }
}

.update-content {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.update-icon {
  font-size: 24px;
  margin-top: 4px;
}

.update-text {
  flex: 1;
  
  h4 {
    margin: 0 0 4px 0;
    font-size: 16px;
    font-weight: 600;
    color: var(--el-text-color-primary);
  }
  
  p {
    margin: 0;
    font-size: 14px;
    color: var(--el-text-color-regular);
    line-height: 1.4;
  }
}

.update-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-left: 8px;
}

@media (max-width: 640px) {
  .update-content {
    flex-direction: column;
    text-align: center;
  }
  
  .update-actions {
    flex-direction: row;
    margin-left: 0;
    justify-content: center;
  }
}
</style>
