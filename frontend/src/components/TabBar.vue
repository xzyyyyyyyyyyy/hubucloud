<template>
  <div class="tab-bar">
    <div v-for="tab in tabs" :key="tab" :class="['tab-item', {active: modelValue===tab}]" @click="$emit('update:modelValue', tab)">
      {{ tab }}
    </div>
  </div>
</template>
<script setup lang="ts">
defineProps<{ tabs: string[], modelValue: string }>()
</script>
<style scoped>
.tab-bar {
  display: flex;
  gap: 16px;
  margin: 18px 0;
}
.tab-item {
  flex: 1;
  text-align: center;
  padding: 8px 0;
  border-radius: 8px;
  background: #f5f7fa;
  cursor: pointer;
  font-weight: 500;
  color: #007750;
  transition: background 0.2s;
}
.tab-item.active {
  background: #007750;
  color: #fff;
}
</style>
