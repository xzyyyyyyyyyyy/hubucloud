<template>
  <div class="simple-image-upload">
    <!-- 图片预览区域 -->
    <div v-if="imageUrls.length > 0" class="image-preview-area">
      <div 
        v-for="(url, index) in imageUrls" 
        :key="index" 
        class="image-preview-item"
      >
        <img :src="getFullImageUrl(url)" :alt="`图片${index + 1}`" />
        <div class="image-overlay">
          <el-button 
            type="danger" 
            size="small" 
            circle 
            @click="removeImage(index)"
          >
            <el-icon><Delete /></el-icon>
          </el-button>
        </div>
      </div>
    </div>

    <!-- 上传按钮 -->
    <div v-if="imageUrls.length < limit" class="upload-button">
      <input 
        ref="fileInputRef"
        type="file" 
        :accept="accept" 
        :multiple="multiple"
        @change="handleFileSelect"
        style="display: none"
      />
      <el-button 
        type="primary" 
        @click="triggerFileInput"
        :loading="uploading"
      >
        <el-icon><Plus /></el-icon>
        {{ uploadText }}
      </el-button>
    </div>

    <!-- 上传提示 -->
    <div v-if="showTip" class="upload-tip">
      <p>{{ tipText }}</p>
      <p class="tip-detail">
        支持 JPG、PNG、GIF 格式，单个文件大小不超过 {{ maxSizeMB }}MB
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage, ElButton } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

// Props
const props = defineProps({
  modelValue: {
    type: [String, Array],
    default: () => []
  },
  multiple: {
    type: Boolean,
    default: false
  },
  limit: {
    type: Number,
    default: 5
  },
  maxSizeMB: {
    type: Number,
    // 默认提升到30MB (原 10MB)，可通过 :max-size-m-b 覆盖
    default: 30
  },
  accept: {
    type: String,
    default: 'image/*'
  },
  uploadText: {
    type: String,
    default: '上传图片'
  },
  showTip: {
    type: Boolean,
    default: true
  },
  tipText: {
    type: String,
    default: '点击上传图片'
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'upload-success', 'upload-error'])

// 响应式数据
const userStore = useUserStore()
const fileInputRef = ref(null)
const uploading = ref(false)
const imageUrls = ref([])

// 计算属性
const getFullImageUrl = computed(() => {
  return (url) => {
    if (!url) return ''
    // 如果是完整URL，直接返回
    if (url.startsWith('http://') || url.startsWith('https://')) {
      return url
    }
    // 如果是相对路径，加上基础路径
    if (url.startsWith('/api/')) {
      return url
    }
    // 其他情况，加上/api前缀
    return url.startsWith('/') ? url : `/${url}`
  }
})

// 监听props变化
watch(() => props.modelValue, (newValue) => {
  if (!newValue) {
    imageUrls.value = []
    return
  }

  if (typeof newValue === 'string') {
    try {
      // 尝试解析JSON字符串
      const parsed = JSON.parse(newValue)
      imageUrls.value = Array.isArray(parsed) ? parsed : [newValue]
    } catch {
      // 如果不是JSON，当作单个URL处理
      imageUrls.value = newValue ? [newValue] : []
    }
  } else if (Array.isArray(newValue)) {
    imageUrls.value = [...newValue]
  }
}, { immediate: true })

// 方法
const triggerFileInput = () => {
  fileInputRef.value?.click()
}

const handleFileSelect = async (event) => {
  const files = Array.from(event.target.files)
  if (!files.length) return

  // 验证文件
  for (const file of files) {
    if (!validateFile(file)) {
      return
    }
  }

  // 上传文件
  await uploadFiles(files)
  
  // 清空input值，允许重新选择相同文件
  event.target.value = ''
}

const validateFile = (file) => {
  // 检查文件类型
  if (!file.type.startsWith('image/')) {
    ElMessage.error(`不支持的文件格式: ${file.name}`)
    return false
  }

  // 检查文件大小
  const maxSizeBytes = props.maxSizeMB * 1024 * 1024
  if (file.size > maxSizeBytes) {
    ElMessage.error(`文件大小不能超过 ${props.maxSizeMB}MB: ${file.name}`)
    return false
  }

  return true
}

const uploadFiles = async (files) => {
  uploading.value = true
  
  try {
    const formData = new FormData()
    
    // 根据是否支持多文件选择不同的参数名和接口
    if (props.multiple) {
      files.forEach(file => {
        formData.append('files', file)
      })
    } else {
      formData.append('file', files[0])
    }

    // 构建请求头
    const headers = {}
    
    // 添加认证头
    if (userStore.token) {
      headers.Authorization = `Bearer ${userStore.token}`
    }

    // 选择上传接口
    const uploadUrl = props.multiple ? '/api/upload/multiple' : '/api/upload/single'
    
    // 使用原生fetch上传
    const response = await fetch(uploadUrl, {
      method: 'POST',
      headers: headers,
      body: formData
    })

    if (!response.ok) {
      throw new Error(`上传失败: ${response.status} ${response.statusText}`)
    }

    const result = await response.json()
    console.log('上传响应:', result)

    // 处理上传结果
    if (result.success) {
      let newUrls = []
      
      if (props.multiple && result.uploadedFiles) {
        // 多文件上传
        newUrls = result.uploadedFiles.map(file => file.url)
      } else if (result.url) {
        // 单文件上传
        newUrls = [result.url]
      }

      // 更新图片列表
      if (props.multiple) {
        imageUrls.value = [...imageUrls.value, ...newUrls].slice(0, props.limit)
      } else {
        imageUrls.value = newUrls
      }

      // 更新v-model
      updateModelValue()

      ElMessage.success(`成功上传 ${newUrls.length} 张图片`)
      emit('upload-success', newUrls)
    } else {
      throw new Error(result.message || '上传失败')
    }

  } catch (error) {
    console.error('上传失败:', error)
    ElMessage.error(error.message || '上传失败，请重试')
    emit('upload-error', error)
  } finally {
    uploading.value = false
  }
}

const removeImage = (index) => {
  imageUrls.value.splice(index, 1)
  updateModelValue()
}

const updateModelValue = () => {
  if (props.multiple) {
    emit('update:modelValue', imageUrls.value)
  } else {
    emit('update:modelValue', imageUrls.value.length > 0 ? imageUrls.value[0] : '')
  }
}

// 暴露方法
defineExpose({
  clearImages: () => {
    imageUrls.value = []
    updateModelValue()
  },
  getImageUrls: () => imageUrls.value
})
</script>

<style scoped>
.simple-image-upload {
  width: 100%;
}

.image-preview-area {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 15px;
}

.image-preview-item {
  position: relative;
  width: 120px;
  height: 120px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  overflow: hidden;
  transition: all 0.3s ease;
}

.image-preview-item:hover {
  border-color: #409eff;
  transform: scale(1.05);
}

.image-preview-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.image-preview-item:hover .image-overlay {
  opacity: 1;
}

.upload-button {
  margin-bottom: 15px;
}

.upload-tip {
  color: #606266;
  font-size: 12px;
  line-height: 1.4;
}

.tip-detail {
  color: #909399;
  margin-top: 4px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .image-preview-item {
    width: 100px;
    height: 100px;
  }
}
</style>
