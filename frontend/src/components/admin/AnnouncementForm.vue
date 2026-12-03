<template>
  <el-form
    ref="formRef"
    :model="formData"
    :rules="formRules"
    label-width="120px"
    style="max-width: 800px">
    
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="公告标题" prop="title">
          <el-input 
            v-model="formData.title" 
            placeholder="请输入公告标题"
            maxlength="200"
            show-word-limit />
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="公告类型" prop="type">
          <el-select v-model="formData.type" placeholder="请选择公告类型">
            <el-option 
              v-for="(label, value) in typeOptions" 
              :key="value" 
              :label="label" 
              :value="value" />
          </el-select>
        </el-form-item>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="8">
        <el-form-item label="优先级" prop="priority">
          <el-select v-model="formData.priority" placeholder="请选择优先级">
            <el-option 
              v-for="(label, value) in priorityOptions" 
              :key="value" 
              :label="label" 
              :value="value" />
          </el-select>
        </el-form-item>
      </el-col>
      <el-col :span="8">
        <el-form-item label="目标受众" prop="targetAudience">
          <el-select v-model="formData.targetAudience" placeholder="请选择目标受众">
            <el-option 
              v-for="(label, value) in targetAudienceOptions" 
              :key="value" 
              :label="label" 
              :value="value" />
          </el-select>
        </el-form-item>
      </el-col>
      <el-col :span="8">
        <el-form-item label="排序权重" prop="sortOrder">
          <el-input-number 
            v-model="formData.sortOrder" 
            :min="0" 
            :max="999" 
            placeholder="数字越大越靠前" />
        </el-form-item>
      </el-col>
    </el-row>

    <el-form-item label="公告摘要" prop="summary">
      <el-input 
        v-model="formData.summary" 
        type="textarea" 
        :rows="3" 
        placeholder="请输入公告摘要（可选）"
        maxlength="500"
        show-word-limit />
    </el-form-item>

    <el-form-item label="封面图片" prop="coverImage">
      <div class="image-upload-section">
        <el-upload
          class="cover-uploader"
          action="#"
          :show-file-list="false"
          :before-upload="beforeCoverUpload"
          :http-request="uploadCoverImage">
          <img v-if="formData.coverImage" :src="formData.coverImage" class="cover-image" alt="封面图片" />
          <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
        </el-upload>
        <div class="upload-tips">
          <p>建议尺寸：800x400px，支持 JPG、PNG 格式</p>
          <el-button v-if="formData.coverImage" size="small" type="danger" @click="removeCoverImage">
            移除图片
          </el-button>
        </div>
      </div>
    </el-form-item>

    <el-form-item label="公告内容" prop="content">
      <RichTextEditor
        v-model="formData.content"
        :height="400"
        placeholder="请输入公告内容" />
    </el-form-item>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="生效开始时间">
          <el-date-picker
            v-model="formData.effectiveStart"
            type="datetime"
            placeholder="请选择开始时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="生效结束时间">
          <el-date-picker
            v-model="formData.effectiveEnd"
            type="datetime"
            placeholder="请选择结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="8">
        <el-form-item label="是否置顶">
          <el-switch v-model="formData.isPinned" />
        </el-form-item>
      </el-col>
      <el-col :span="8">
        <el-form-item label="弹窗显示">
          <el-switch v-model="formData.isPopup" />
        </el-form-item>
      </el-col>
      <el-col :span="8">
        <el-form-item label="弹窗天数" v-if="formData.isPopup">
          <el-input-number 
            v-model="formData.popupDuration" 
            :min="0" 
            :max="365" 
            placeholder="0表示不限制" />
        </el-form-item>
      </el-col>
    </el-row>

    <el-form-item label="发布状态" prop="status">
      <el-radio-group v-model="formData.status">
        <el-radio :label="0">保存为草稿</el-radio>
        <el-radio :label="1">立即发布</el-radio>
      </el-radio-group>
    </el-form-item>

    <el-form-item>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">
        {{ isEditing ? '更新公告' : '创建公告' }}
      </el-button>
      <el-button @click="handleCancel">取消</el-button>
      <el-button v-if="!isEditing" @click="handleSaveAsDraft">保存草稿</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, type FormInstance } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { announcementAdminApi, type Announcement } from '@/api/announcement'
import RichTextEditor from '@/components/common/RichTextEditor.vue'

// Props
interface Props {
  announcement?: Announcement | null
  isEditing?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  announcement: null,
  isEditing: false
})

// Emits
const emit = defineEmits<{
  save: []
  cancel: []
}>()

// 响应式数据
const formRef = ref<FormInstance>()
const submitting = ref(false)

const formData = reactive<Partial<Announcement>>({
  title: '',
  content: '',
  summary: '',
  coverImage: '',
  type: 'system',
  priority: 'medium',
  targetAudience: 'all',
  sortOrder: 0,
  isPopup: false,
  isPinned: false,
  popupDuration: 0,
  effectiveStart: '',
  effectiveEnd: '',
  status: 0
})

// 选项数据
const typeOptions = ref<Record<string, string>>({})
const priorityOptions = ref<Record<string, string>>({})
const targetAudienceOptions = ref<Record<string, string>>({})

// 表单验证规则
const formRules = {
  title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' },
    { min: 1, max: 200, message: '标题长度应在 1 到 200 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入公告内容', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择公告类型', trigger: 'change' }
  ],
  priority: [
    { required: true, message: '请选择优先级', trigger: 'change' }
  ],
  targetAudience: [
    { required: true, message: '请选择目标受众', trigger: 'change' }
  ]
}

// 方法
const loadOptions = async () => {
  try {
    const [typesResponse, prioritiesResponse, audiencesResponse] = await Promise.all([
      announcementAdminApi.getTypes(),
      announcementAdminApi.getPriorities(),
      announcementAdminApi.getTargetAudiences()
    ])
    
    // 正确处理 API 响应数据，从 response.data.data 获取实际数据
    typeOptions.value = (typesResponse as any).data?.data || (typesResponse as any).data || {}
    priorityOptions.value = (prioritiesResponse as any).data?.data || (prioritiesResponse as any).data || {}
    targetAudienceOptions.value = (audiencesResponse as any).data?.data || (audiencesResponse as any).data || {}
    
    console.log('加载的选项数据:', { typeOptions: typeOptions.value, priorityOptions: priorityOptions.value, targetAudienceOptions: targetAudienceOptions.value })
  } catch (error) {
    console.error('加载选项失败:', error)
    ElMessage.error('加载选项失败')
  }
}

const initFormData = () => {
  if (props.announcement && props.isEditing) {
    Object.assign(formData, props.announcement)
  } else {
    // 重置为默认值
    Object.assign(formData, {
      title: '',
      content: '',
      summary: '',
      coverImage: '',
      type: 'system',
      priority: 'medium',
      targetAudience: 'all',
      sortOrder: 0,
      isPopup: false,
      isPinned: false,
      popupDuration: 0,
      effectiveStart: '',
      effectiveEnd: '',
      status: 0
    })
  }
}

const beforeCoverUpload = (file: File) => {
  const isJPGOrPNG = ['image/jpeg', 'image/jpg', 'image/png'].includes(file.type)
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isJPGOrPNG) {
    ElMessage.error('封面图片只能是 JPG/PNG 格式!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('封面图片大小不能超过 5MB!')
    return false
  }
  return true
}

const uploadCoverImage = async ({ file }: { file: File }) => {
  // 这里应该调用图片上传接口，现在先模拟
  try {
    // 模拟上传
    const reader = new FileReader()
    reader.onload = (e) => {
      formData.coverImage = e.target?.result as string
      ElMessage.success('封面图片上传成功')
    }
    reader.readAsDataURL(file)
  } catch (error) {
    console.error('上传失败:', error)
    ElMessage.error('上传失败')
  }
}

const removeCoverImage = () => {
  formData.coverImage = ''
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    submitting.value = true
    
    if (props.isEditing && props.announcement?.id) {
      await announcementAdminApi.updateAnnouncement(props.announcement.id, formData as Omit<Announcement, 'id'>)
    } else {
      await announcementAdminApi.createAnnouncement(formData as Omit<Announcement, 'id'>)
    }
    
    emit('save')
  } catch (error) {
    console.error('提交失败:', error)
    if (typeof error === 'string') {
      // 表单验证失败
      return
    }
    ElMessage.error('操作失败，请重试')
  } finally {
    submitting.value = false
  }
}

const handleSaveAsDraft = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    submitting.value = true
    
    const draftData = { ...formData, status: 0 }
    await announcementAdminApi.createAnnouncement(draftData as Omit<Announcement, 'id'>)
    
    emit('save')
  } catch (error) {
    console.error('保存草稿失败:', error)
    if (typeof error === 'string') {
      return
    }
    ElMessage.error('保存草稿失败，请重试')
  } finally {
    submitting.value = false
  }
}

const handleCancel = () => {
  emit('cancel')
}

// 监听器
watch(() => props.announcement, () => {
  initFormData()
}, { immediate: true, deep: true })

// 生命周期
onMounted(() => {
  loadOptions()
  initFormData()
})
</script>

<style scoped>
.image-upload-section {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

.cover-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s;
}

.cover-uploader:hover {
  border-color: #409eff;
}

.cover-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
  line-height: 178px;
}

.cover-image {
  width: 178px;
  height: 178px;
  object-fit: cover;
  display: block;
}

.upload-tips {
  flex: 1;
  color: #606266;
  font-size: 14px;
  line-height: 1.5;
}

.upload-tips p {
  margin: 0 0 10px 0;
}

:deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s;
}

:deep(.el-upload:hover) {
  border-color: #409eff;
}

:deep(.el-form-item__label) {
  font-weight: 500;
}
</style>
