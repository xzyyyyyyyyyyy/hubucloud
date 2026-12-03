<template>
  <img :src="src" :alt="alt" class="user-avatar" />
</template>
<script setup lang="ts">
defineProps({
  src: { type: String, required: true },
  alt: { type: String, default: '用户头像' }
})
</script>
<style scoped>
.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid #eee;
}
</style>
