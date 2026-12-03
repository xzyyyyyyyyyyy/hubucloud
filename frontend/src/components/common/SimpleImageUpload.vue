<template>
  <div class="simple-image-upload">
    <el-upload
      ref="uploadRef"
      :show-file-list="false"
      :auto-upload="false"
      :on-change="handleFileChange"
      accept=".jpg,.jpeg,.png,.gif,.webp"
      :multiple="false"
      :disabled="uploading"
    >
      <el-button type="primary" :icon="Upload" :loading="uploading">
        {{ uploading ? '上传中...' : '选择图片' }}
      </el-button>
    </el-upload>
    
    <div v-if="previewUrl" class="preview-container">
      <el-image 
        :src="previewUrl" 
        :preview-src-list="[previewUrl]"
        class="preview-image"
        fit="cover"
      />
      <div class="preview-actions">
        <el-button size="small" @click="clearImage" type="danger">删除</el-button>
      </div>
    </div>
    
    <div v-if="errorMessage" class="error-message">
      <el-text type="danger">{{ errorMessage }}</el-text>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { Upload } from '@element-plus/icons-vue'
import type { UploadFile } from 'element-plus'

interface Props {
  modelValue?: string
  maxSize?: number // MB
  accept?: string
}

interface Emits {
  (e: 'update:modelValue', value: string): void
  (e: 'change', value: string): void
}

const props = withDefaults(defineProps<Props>(), {
  maxSize: 5,
  accept: '.jpg,.jpeg,.png,.gif,.webp'
})

const emit = defineEmits<Emits>()

const uploadRef = ref()
const previewUrl = ref<string>()
const errorMessage = ref<string>()
const uploading = ref(false)

// 监听外部值变化
watch(() => props.modelValue, (newValue) => {
  console.log('SimpleImageUpload modelValue changed:', newValue)
  if (newValue && newValue !== previewUrl.value) {
    // 使用统一的URL转换函数
    import('@/api/upload').then(({ buildFileUrl }) => {
      const displayUrl = buildFileUrl(newValue)
      console.log('Converted display URL:', displayUrl)
      previewUrl.value = displayUrl
    })
  } else if (!newValue) {
    previewUrl.value = undefined
  }
}, { immediate: true })

const handleFileChange = async (file: UploadFile) => {
  errorMessage.value = ''
  
  if (!file.raw) {
    return
  }
  
  // 验证文件大小
  const maxBytes = props.maxSize * 1024 * 1024
  if (file.raw.size > maxBytes) {
    errorMessage.value = `文件大小不能超过 ${props.maxSize}MB`
    return
  }
  
  // 验证文件类型
  const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp']
  if (!allowedTypes.includes(file.raw.type)) {
    errorMessage.value = '请选择有效的图片文件 (JPG, PNG, GIF, WebP)'
    return
  }
  
  try {
    uploading.value = true
    console.log('开始上传文件:', file.raw.name)
    
    // 使用统一的文件上传API
    const { uploadSingle } = await import('@/api/upload')
    const response = await uploadSingle(file.raw)
    console.log('上传响应:', response.data)
    
    if (response.data.success) {
      const fileUrl = response.data.url
      // 使用统一的URL转换函数
      const { buildFileUrl } = await import('@/api/upload')
      previewUrl.value = buildFileUrl(fileUrl)
      
      // 发出事件，传递原始文件URL
      emit('update:modelValue', fileUrl)
      emit('change', fileUrl)
      
      const { ElMessage } = await import('element-plus')
      ElMessage.success('图片上传成功')
    } else {
      errorMessage.value = response.data.message || '上传失败'
      const { ElMessage } = await import('element-plus')
      ElMessage.error('上传失败: ' + response.data.message)
    }
  } catch (error: any) {
    console.error('上传失败:', error)
    errorMessage.value = '上传失败，请重试'
    const { ElMessage } = await import('element-plus')
    ElMessage.error('上传失败: ' + (error.message || '请重试'))
  } finally {
    uploading.value = false
  }
}

const clearImage = () => {
  previewUrl.value = undefined
  errorMessage.value = ''
  emit('update:modelValue', '')
  emit('change', '')
  
  // 清空文件选择器
  if (uploadRef.value) {
    uploadRef.value.clearFiles()
  }
}

defineExpose({
  clearImage
})
</script>

<style scoped lang="scss">
.simple-image-upload {
  .preview-container {
    margin-top: 12px;
    position: relative;
    display: inline-block;
    
    .preview-image {
      width: 150px;
      height: 150px;
      border-radius: 8px;
      border: 1px solid #dcdfe6;
    }
    
    .preview-actions {
      margin-top: 8px;
      text-align: center;
    }
  }
  
  .error-message {
    margin-top: 8px;
  }
}
</style>
