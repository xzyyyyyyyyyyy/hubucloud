<template>
  <div class="guest-placeholder" :class="type">
    <div class="placeholder-content">
      <div class="icon">
        <el-icon size="32"><component :is="iconComponent" /></el-icon>
      </div>
      <div class="text">
        <h3>{{ title }}</h3>
        <p>{{ description }}</p>
      </div>
      <div class="actions" v-if="showActions">
        <el-button type="primary" @click="goLogin" size="small">立即登录</el-button>
        <el-button @click="goRegister" size="small">注册账号</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { 
  User, 
  Lock,
  MessageBox,
  Document,
  Star,
  ShoppingCart,
  ChatDotRound
} from '@element-plus/icons-vue'

interface Props {
  // 显示类型
  type?: 'card' | 'inline' | 'banner'
  // 标题
  title?: string
  // 描述
  description?: string
  // 图标名称
  icon?: 'user' | 'lock' | 'message' | 'document' | 'star' | 'shop' | 'chat'
  // 是否显示操作按钮
  showActions?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  type: 'card',
  title: '需要登录',
  description: '登录后即可使用此功能',
  icon: 'user',
  showActions: true
})

const router = useRouter()
const route = useRoute()

// 图标映射
const iconComponents = {
  user: User,
  lock: Lock,
  message: MessageBox,
  document: Document,
  star: Star,
  shop: ShoppingCart,
  chat: ChatDotRound
}

const iconComponent = computed(() => iconComponents[props.icon] || User)

const goLogin = () => {
  router.push({ 
    name: 'Login', 
    query: { redirect: route.fullPath } 
  })
}

const goRegister = () => {
  router.push({ 
    name: 'Register',
    query: { redirect: route.fullPath }
  })
}
</script>

<style scoped>
.guest-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px 16px;
  text-align: center;
}

.guest-placeholder.card {
  background: var(--el-bg-color-page);
  border: 1px dashed var(--el-border-color);
  border-radius: 8px;
  margin: 16px;
}

.guest-placeholder.inline {
  background: transparent;
  padding: 16px;
}

.guest-placeholder.banner {
  background: linear-gradient(135deg, var(--el-color-primary-light-9) 0%, var(--el-color-primary-light-8) 100%);
  border-radius: 12px;
  margin: 16px;
}

.placeholder-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  max-width: 400px;
}

.icon {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: var(--el-color-primary-light-9);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--el-color-primary);
}

.banner .icon {
  background: var(--el-color-primary-light-8);
}

.text h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.text p {
  margin: 0;
  font-size: 14px;
  color: var(--el-text-color-regular);
  line-height: 1.5;
}

.actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  justify-content: center;
}

@media (max-width: 768px) {
  .guest-placeholder {
    padding: 24px 12px;
  }
  
  .actions {
    width: 100%;
  }
  
  .actions :deep(.el-button) {
    flex: 1;
    min-width: 100px;
  }
}
</style>
