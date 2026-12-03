<template>
  <div class="image-upload-container">
    <!-- 上传区域 -->
    <div class="upload-area">
      <el-upload
        name="files"
        ref="uploadRef"
        :action="uploadAction"
        :headers="uploadHeaders"
        :file-list="fileList"
        :multiple="multiple"
        :limit="limit"
        :accept="accept"
        :before-upload="beforeUpload"
        :on-success="onUploadSuccess"
        :on-error="onUploadError"
        :on-remove="onFileRemove"
        :on-preview="onPreview"
        :auto-upload="autoUpload"
        list-type="picture-card"
        class="image-uploader"
      >
        <div class="upload-trigger">
          <el-icon class="upload-icon"><Plus /></el-icon>
          <div class="upload-text">{{ uploadText }}</div>
        </div>
      </el-upload>
      
      <!-- 上传提示 -->
      <div class="upload-tip" v-if="showTip">
        <p>{{ tipText }}</p>
        <p class="tip-detail">
          支持 {{ allowedFormats.join(', ') }} 格式，
          单个文件大小不超过 {{ maxSizeMB }}MB
        </p>
      </div>
    </div>

    <!-- 图片预览对话框 -->
    <el-dialog
      v-model="previewDialogVisible"
      title="图片预览"
      width="50%"
      append-to-body
    >
      <div class="preview-container">
        <el-image
          :src="previewImageUrl"
          fit="contain"
          style="width: 100%; max-height: 60vh"
          :preview-src-list="[previewImageUrl]"
        />
        <div class="preview-info">
          <p><strong>文件名:</strong> {{ previewImageName }}</p>
          <p><strong>文件大小:</strong> {{ previewImageSize }}</p>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { ElMessage, ElUpload } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import type { UploadFile, UploadFiles, UploadRawFile } from 'element-plus'
import { deleteFile, getUploadConfig } from '@/api/upload'
import type { UploadConfig } from '@/api/upload'
import { useUserStore } from '@/stores/user'

// Props
interface Props {
  modelValue?: string | string[]  // v-model绑定的值
  multiple?: boolean              // 是否支持多选
  limit?: number                  // 最大上传数量
  maxSize?: number               // 最大文件大小(MB)
  accept?: string                // 接受的文件类型
  autoUpload?: boolean           // 是否自动上传
  uploadText?: string            // 上传按钮文字
  showTip?: boolean              // 是否显示提示
  tipText?: string               // 自定义提示文字
}

const props = withDefaults(defineProps<Props>(), {
  multiple: false,
  limit: 5,
  maxSize: 10,
  accept: '.jpg,.jpeg,.png,.gif,.webp,.bmp',
  autoUpload: true,
  uploadText: '上传图片',
  showTip: true,
  tipText: '点击上传图片'
})

// Emits
const emit = defineEmits<{
  'update:modelValue': [value: string | string[]]
  'upload-success': [urls: string | string[]]
  'upload-error': [error: any]
}>()

// 响应式数据
const userStore = useUserStore()
const uploadRef = ref<InstanceType<typeof ElUpload>>()
const fileList = ref<UploadFiles>([])
const previewDialogVisible = ref(false)
const previewImageUrl = ref('')
const previewImageName = ref('')
const previewImageSize = ref('')
const uploadConfig = ref<UploadConfig | null>(null)

// 计算属性
const uploadAction = computed(() => {
  // 统一使用新的上传端点
  return props.multiple ? '/api/upload/multiple' : '/api/upload/single'
})

const uploadHeaders = computed(() => {
  const headers: Record<string, string> = {}
  
  // 添加认证头
  if (userStore.token) {
    headers.Authorization = `Bearer ${userStore.token}`
  }
  
  return headers
})

const maxSizeMB = computed(() => {
  return uploadConfig.value?.maxFileSizeMB || props.maxSize
})

const allowedFormats = computed(() => {
  if (uploadConfig.value?.allowedExtensions) {
    return uploadConfig.value.allowedExtensions
  }
  return props.accept.split(',').map(ext => ext.replace('.', '').toUpperCase())
})

// 监听props变化，同步fileList
watch(() => props.modelValue, (newValue) => {
  if (!newValue) {
    fileList.value = []
    return
  }

  if (typeof newValue === 'string') {
    if (newValue && fileList.value.length === 0) {
      fileList.value = [{
        name: 'image.jpg',
        url: newValue,
        uid: Date.now(),
        status: 'success'
      }]
    }
  } else if (Array.isArray(newValue)) {
    const newFileList = newValue.map((url, index) => ({
      name: `image-${index + 1}.jpg`,
      url: url,
      uid: Date.now() + index,
      status: 'success' as const
    }))
    
    if (JSON.stringify(newFileList.map(f => f.url)) !== JSON.stringify(fileList.value.map(f => f.url))) {
      fileList.value = newFileList
    }
  }
}, { immediate: true })

// 方法
const beforeUpload = (file: UploadRawFile) => {
  // 检查文件类型
  const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp', 'image/bmp']
  if (!allowedTypes.includes(file.type)) {
    ElMessage.error(`不支持的文件格式: ${file.name}`)
    return false
  }

  // 检查文件大小
  const maxSizeBytes = maxSizeMB.value * 1024 * 1024
  if (file.size > maxSizeBytes) {
    ElMessage.error(`文件大小不能超过 ${maxSizeMB.value}MB`)
    return false
  }

  return true
}

const onUploadSuccess = (response: any, file: UploadFile, files: UploadFiles) => {
  if (response.success) {
    // 更新文件列表中的URL
    const fileIndex = fileList.value.findIndex(f => f.uid === file.uid)
    if (fileIndex >= 0) {
      fileList.value[fileIndex].url = response.url
      fileList.value[fileIndex].name = response.originalName
      fileList.value[fileIndex].status = 'success'
    }

    // 触发更新
    updateModelValue()
    
    ElMessage.success('上传成功')
    emit('upload-success', getUrls())
  } else {
    ElMessage.error(response.message || '上传失败')
    emit('upload-error', response)
  }
}

const onUploadError = (error: any, file: UploadFile) => {
  console.error('上传失败详情:', {
    error,
    file,
    uploadAction: uploadAction.value,
    uploadHeaders: uploadHeaders.value
  })
  
  // 尝试解析错误信息
  let errorMessage = '上传失败，请重试'
  if (error.response) {
    console.error('HTTP错误响应:', error.response)
    if (error.response.status === 403) {
      errorMessage = '上传权限被拒绝，请检查登录状态'
    } else if (error.response.status === 413) {
      errorMessage = '文件过大，请选择较小的文件'
    } else if (error.response.data && error.response.data.message) {
      errorMessage = error.response.data.message
    }
  } else if (error.message) {
    errorMessage = error.message
  }
  
  ElMessage.error(errorMessage)
  emit('upload-error', error)
}

const onFileRemove = async (file: UploadFile) => {
  // 如果是已上传的文件，尝试删除服务器上的文件
  if (file.url && file.url.startsWith('/api/files/')) {
    try {
      await deleteFile(file.url)
    } catch (error) {
      console.warn('删除服务器文件失败:', error)
    }
  }
  
  // 更新v-model
  updateModelValue()
}

const onPreview = (file: UploadFile) => {
  if (file.url) {
    previewImageUrl.value = file.url
    previewImageName.value = file.name
    previewImageSize.value = formatFileSize(file.size || 0)
    previewDialogVisible.value = true
  }
}

const updateModelValue = () => {
  const urls = getUrls()
  
  if (props.multiple) {
    emit('update:modelValue', urls)
  } else {
    emit('update:modelValue', urls.length > 0 ? urls[0] : '')
  }
}

const getUrls = (): string[] => {
  return fileList.value
    .filter(file => file.url && file.status !== 'uploading')
    .map(file => file.url!)
}

const formatFileSize = (bytes: number): string => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

// 暴露给父组件的方法
const clearFiles = () => {
  fileList.value = []
  updateModelValue()
}

const getFileList = () => {
  return fileList.value
}

// 生命周期
onMounted(async () => {
  try {
    const response = await getUploadConfig()
    uploadConfig.value = response.data.data
    console.log('上传配置获取成功:', uploadConfig.value)
  } catch (error) {
    console.warn('获取上传配置失败，使用默认配置:', error)
    // 使用默认配置
    uploadConfig.value = {
      // 后端获取失败时使用的回退配置 (已提升到30MB)
      maxFileSize: 30 * 1024 * 1024, // 30MB
      maxFileSizeMB: 30,
      allowedExtensions: ['.jpg', '.jpeg', '.png', '.gif', '.webp', '.bmp'],
      uploadPath: 'uploads'
    }
  }
})

// 暴露方法给父组件
defineExpose({
  clearFiles,
  getFileList
})
</script>

<style scoped>
.image-upload-container {
  width: 100%;
}

.upload-area {
  margin-bottom: 20px;
}

.image-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
}

.image-uploader :deep(.el-upload:hover) {
  border-color: #409eff;
}

.upload-trigger {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 148px;
  height: 148px;
  color: #8c939d;
  font-size: 14px;
  text-align: center;
}

.upload-icon {
  font-size: 28px;
  margin-bottom: 8px;
}

.upload-text {
  font-size: 12px;
}

.upload-tip {
  margin-top: 10px;
  color: #606266;
  font-size: 12px;
  line-height: 1.4;
}

.tip-detail {
  color: #909399;
  margin-top: 4px;
}

.preview-container {
  text-align: center;
}

.preview-info {
  margin-top: 15px;
  text-align: left;
  color: #606266;
  font-size: 14px;
}

.preview-info p {
  margin: 5px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .upload-trigger {
    width: 120px;
    height: 120px;
  }
  
  .upload-icon {
    font-size: 24px;
  }
  
  .upload-text {
    font-size: 11px;
  }
}
</style>
