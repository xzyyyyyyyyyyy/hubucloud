<template>
  <div class="func-card" @click="handleClick">
    <div class="func-icon">
      <el-icon :size="32">
        <component :is="iconComponent" />
      </el-icon>
    </div>
    <div class="func-content">
      <div class="func-title">{{ title }}</div>
      <div class="func-desc">{{ desc }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { 
  Calendar,
  School,
  Briefcase,
  Van,
  Search,
  Shop,
  Reading,
  Grid,
  Medal,
  Iphone
} from '@element-plus/icons-vue'

interface Props {
  icon: string
  title: string
  desc: string
  path: string
}

const props = defineProps<Props>()
const emit = defineEmits<{
  click: []
}>()

// 图标映射
const iconMap = {
  calendar: Calendar,
  school: School,
  briefcase: Briefcase,
  truck: Van,
  search: Search,
  shop: Shop,
  book: Reading,
  grid: Grid,
  vip: Medal,
  phone: Iphone
}

const iconComponent = computed(() => {
  return iconMap[props.icon as keyof typeof iconMap] || Grid
})

const handleClick = () => {
  emit('click')
}
</script>

<style scoped>
.func-card {
  display: flex;
  align-items: center;
  padding: 16px;
  background: #fff;
  border-radius: 12px;
  border: 1px solid #e0e0e0;
  cursor: pointer;
  transition: background 0.2s, box-shadow 0.2s;
  margin-bottom: 12px;
}
.func-card:hover {
  background: #e6f4ef;
  box-shadow: none;
}
.func-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 48px;
  height: 48px;
  background: #007750;
  color: #fff;
  border-radius: 12px;
  margin-right: 12px;
  transition: background 0.2s;
}
.func-card:hover .func-icon {
  background: #005c3b;
}
.func-content {
  flex: 1;
}
.func-title {
  font-size: 16px;
  font-weight: 600;
  color: #007750;
  margin-bottom: 4px;
}
.func-desc {
  font-size: 13px;
  color: #666;
  line-height: 1.4;
}
@media (max-width: 768px) {
  .func-card {
    padding: 12px;
  }
  .func-icon {
    width: 40px;
    height: 40px;
  }
  .func-title {
    font-size: 14px;
  }
  .func-desc {
    font-size: 12px;
  }
}
</style>
