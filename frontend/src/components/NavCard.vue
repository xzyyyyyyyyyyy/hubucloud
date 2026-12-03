<template>
  <div class="nav-card" :style="{ backgroundColor: color + '20', borderColor: color }">
    <div class="nav-icon">
      <el-icon :size="24" :color="color">
        <component :is="iconComponent" />
      </el-icon>
    </div>
    <div class="nav-content">
      <div class="nav-title">{{ title }}</div>
      <div class="nav-subtitle">{{ subtitle }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { 
  Odometer as Car, 
  CreditCard, 
  Calendar,
  School,
  Briefcase,
  Van as Truck,
  Search,
  Shop,
  Reading as Book,
  Grid as GridIcon
} from '@element-plus/icons-vue'

const props = defineProps<{
  title: string
  subtitle?: string
  icon: string
  color: string
}>()

const iconMap = {
  'car': Car,
  'credit-card': CreditCard,
  'calendar': Calendar,
  'school': School,
  'briefcase': Briefcase,
  'truck': Truck,
  'search': Search,
  'shop': Shop,
  'book': Book,
  'grid': GridIcon
}

const iconComponent = computed(() => iconMap[props.icon as keyof typeof iconMap] || GridIcon)
</script>

<style scoped>
.nav-card {
  display: flex;
  align-items: center;
  padding: 16px;
  border-radius: 12px;
  border: 2px solid transparent;
  transition: all 0.3s ease;
  cursor: pointer;
  min-height: 80px;
  background: rgba(0, 119, 80, 0.1);
  border-color: #007750;
  box-sizing: border-box;
  flex: 1;
}

.nav-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 119, 80, 0.15);
}

.nav-icon {
  margin-right: 12px;
  flex-shrink: 0;
}

.nav-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.nav-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
  line-height: 1.3;
  word-break: keep-all;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.nav-subtitle {
  font-size: 13px;
  color: #666;
  line-height: 1.2;
  word-break: keep-all;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 响应式适配 */
@media (min-width: 481px) and (max-width: 900px) {
  .nav-title {
    font-size: 16px;
  }
  
  .nav-subtitle {
    font-size: 14px;
  }
}

@media (min-width: 901px) {
  .nav-title {
    font-size: 17px;
  }
  
  .nav-subtitle {
    font-size: 14px;
  }
  
  .nav-card {
    min-height: 90px;
    padding: 18px;
  }
}

/* 小屏幕优化 */
@media (max-width: 360px) {
  .nav-title {
    font-size: 14px;
  }
  
  .nav-subtitle {
    font-size: 12px;
  }
}
</style>
