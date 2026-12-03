<template>
  <el-header class="top-bar">
    <div class="logo" @click="goHome">
      <img src="/logo.png" alt="logo" class="logo-img" />
      <span class="title">湖大萧云</span>
    </div>
    <el-menu mode="horizontal" :default-active="activeMenu" class="nav-menu" @select="handleMenuSelect">
      <el-menu-item index="/">首页</el-menu-item>
      <el-menu-item index="/forum">论坛</el-menu-item>
      <el-menu-item index="/events">活动</el-menu-item>
      <el-menu-item index="/express">快递</el-menu-item>
      <el-menu-item index="/market">跳蚤市场</el-menu-item>
      <el-menu-item index="/lost-found">失物招领</el-menu-item>
      <el-menu-item index="/parttime">兼职</el-menu-item>
      <el-menu-item v-if="!userStore.isGuest" index="/profile">个人中心</el-menu-item>
    </el-menu>
    
    <!-- 右侧工具栏 -->
    <div class="toolbar">
      <!-- 游客模式退出按钮 -->
      <el-button 
        v-if="userStore.isGuest" 
        type="primary" 
        plain 
        size="small"
        @click="exitGuestMode"
        class="exit-guest-btn"
      >
        <el-icon><SwitchButton /></el-icon>
        退出游客模式
      </el-button>
      
      <!-- 主题切换器 -->
      
      <!-- 未登录状态：显示登录/注册按钮 -->
      <template v-if="!userStore.isLoggedIn">
        <div class="auth-buttons">
          <el-button size="small" @click="goLogin">登录</el-button>
          <el-button type="primary" size="small" @click="goRegister">注册</el-button>
        </div>
      </template>
      
      <!-- 已登录状态：用户头像和菜单 -->
      <template v-else>
        <el-dropdown @command="handleUserAction" class="user-dropdown">
          <div class="user-avatar-container">
            <el-avatar 
              :size="32" 
              :src="avatarUrl" 
              class="user-avatar"
            />
            <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
          </div>
          
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon>
                <span>个人中心</span>
              </el-dropdown-item>
              <el-dropdown-item v-if="isAdmin" command="admin">
                <el-icon><Setting /></el-icon>
                <span>管理后台</span>
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <el-icon><SwitchButton /></el-icon>
                <span>退出登录</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </template>
    </div>
  </el-header>
</template>

<script setup lang="ts">
import { useRouter, useRoute } from 'vue-router';
import { computed } from 'vue';
import { ElMessageBox } from 'element-plus';
import { 
  ArrowDown, 
  User, 
  Setting, 
  SwitchButton 
} from '@element-plus/icons-vue';
import { useUserStore } from '@/stores/user';
import { isAdminUser } from '@/utils/auth';
import { buildAvatarUrl } from '@/utils/imageUtils';

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();

// 监听头像URL变化
const avatarUrl = computed(() => {
  // 游客模式使用默认头像
  if (userStore.isGuest) {
    return '/images/guest-avatar.svg'
  }
  
  // 使用统一的头像URL构建函数
  return buildAvatarUrl(userStore.userInfo?.avatar, '/images/default-avatar.png')
})

// 添加管理员权限检查
const isAdmin = computed(() => {
  return isAdminUser(userStore.userInfo);
});

const activeMenu = computed(() => {
  // 只高亮主路由
  const path = route.path.split('/')[1];
  return path ? `/${path}` : '/';
});

function goHome() {
  router.push('/');
}

function goLogin() {
  router.push('/login');
}

function goRegister() {
  router.push('/register');
}

const handleMenuSelect = (index: string) => {
  console.log('Menu selected:', index)
  try {
    router.push(index)
    console.log('Navigation attempted to:', index)
  } catch (error) {
    console.error('Navigation failed:', error)
  }
}

const handleUserAction = async (command: string) => {
  console.log('用户操作:', command)
  console.log('用户信息:', userStore.userInfo)
  
  switch (command) {
    case 'profile':
      router.push('/profile');
      break;
    case 'login':
      router.push('/login');
      break;
    case 'admin':
      console.log('跳转到管理后台');
      router.push('/admin');
      break;
    case 'settings':
      router.push('/settings');
      break;
    case 'logout':
      await exitGuestMode();
      break;
  }
};

// 退出游客模式的方法
const exitGuestMode = async () => {
  try {
    const message = userStore.isGuest ? '确定要退出游客模式吗？' : '确定要退出登录吗？'
    await ElMessageBox.confirm(message, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await userStore.logout();
    router.push('/login');
  } catch {
    // 用户取消退出
  }
};
</script>

<style scoped>
.top-bar {
  position: sticky;
  top: 0;
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--card-bg);
  box-shadow: 0 2px 8px var(--shadow-color);
  border-bottom: 1px solid var(--border-color-split);
  padding: 0 32px;
  height: 64px;
  transition: all 0.3s ease;
}

@media (max-width: 768px) {
  .top-bar {
  position: sticky;
  top: 0;
  z-index: 1000;
    display: none !important;
  }
}

.logo {
  display: flex;
  align-items: center;
  cursor: pointer;
  transition: opacity 0.3s ease;
}

.logo:hover {
  opacity: 0.8;
}

.logo-img {
  width: 32px;
  height: 32px;
  margin-right: 12px;
}

.title {
  font-size: 20px;
  font-weight: bold;
  color: #007750;
}

.nav-menu {
  flex: 1;
  margin-left: 48px;
  background: transparent;
  border-bottom: none;
}

.nav-menu :deep(.el-menu-item) {
  font-size: 16px;
  padding: 0 20px;
  color: var(--text-color-secondary);
  transition: all 0.3s ease;
}

.nav-menu :deep(.el-menu-item:hover) {
  background-color: var(--accent-color);
  color: var(--text-color);
}

.nav-menu :deep(.el-menu-item.is-active) {
  color: #409eff;
  border-bottom-color: #409eff;
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 16px;
}

.auth-buttons {
  display: flex;
  align-items: center;
  gap: 8px;
}

.auth-buttons :deep(.el-button) {
  font-weight: 500;
}

.user-dropdown {
  .user-avatar-container {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 4px 8px;
    border-radius: 20px;
    cursor: pointer;
    transition: all 0.3s ease;
    position: relative; /* 为游客标签定位 */
    
    &:hover {
      background: var(--accent-color);
    }
  }
  
  .user-avatar {
    border: 2px solid var(--border-color);
    transition: border-color 0.3s ease;
  }
  
  .guest-tag {
    position: absolute;
    top: -8px;
    right: 16px;
    font-size: 10px;
    padding: 2px 4px;
    background: #909399;
    color: white;
    border: none;
    z-index: 1;
  }
  
  .dropdown-arrow {
    font-size: 12px;
    color: var(--text-color-secondary);
    transition: transform 0.3s ease;
  }
  
  &.is-active {
    .dropdown-arrow {
      transform: rotate(180deg);
    }
    
    .user-avatar {
      border-color: #409eff;
    }
  }
}

:deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  
  .el-icon {
    font-size: 16px;
  }
  
  &:hover {
    background-color: var(--accent-color);
    color: #409eff;
  }
}
</style>
