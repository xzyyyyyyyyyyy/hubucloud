<template>
  <div class="post-form">
    <el-form 
      ref="formRef" 
      :model="formData" 
      :rules="formRules" 
      label-width="80px"
      class="form-container"
    >
      <!-- 匿名发帖选项 -->
      <div class="anonymous-option">
        <el-switch
          v-model="formData.isAnonymous"
          active-text="匿名发帖"
          inactive-text="实名发帖"
        />
        <span class="anonymous-tip">开启后，其他用户将看不到您的真实身份</span>
      </div>

      <el-form-item label="帖子标题" prop="title">
        <el-input
          v-model="formData.title"
          placeholder="请输入帖子标题（5-50个字符）"
          maxlength="50"
          show-word-limit
          clearable
        />
      </el-form-item>

      <el-form-item label="所属分类" prop="category">
        <el-select
          v-model="formData.category"
          placeholder="请选择帖子分类"
          style="width: 100%"
        >
          <el-option label="学习交流" value="study" />
          <el-option label="校园生活" value="life" />
          <el-option label="活动通知" value="activity" />
          <el-option label="求职招聘" value="job" />
          <el-option label="其他" value="other" />
        </el-select>
      </el-form-item>

      <el-form-item label="帖子内容" prop="content">
        <el-input
          v-model="formData.content"
          type="textarea"
          placeholder="请输入帖子内容，支持换行（至少10个字符）"
          :rows="8"
          maxlength="2000"
          show-word-limit
          resize="vertical"
        />
      </el-form-item>

      <el-form-item label="添加图片">
        <el-upload
          v-model:file-list="fileList"
          :auto-upload="false"
          :show-file-list="true"
          :limit="9"
          accept="image/*"
          list-type="picture-card"
          @change="handleFileChange"
          @exceed="handleExceed"
          @remove="handleFileRemove"
        >
          <el-icon class="upload-icon"><Plus /></el-icon>
        </el-upload>
        <div class="upload-tips">
          <p>• 最多上传9张图片，支持JPG、PNG、GIF格式</p>
          <p>• 单张图片大小不超过5MB</p>
        </div>
      </el-form-item>

      <el-form-item label="添加标签">
        <div class="tag-input-container">
          <el-tag
            v-for="tag in formData.tags"
            :key="tag"
            closable
            @close="removeTag(tag)"
            class="tag-item"
          >
            {{ tag }}
          </el-tag>
          <el-input
            v-if="showTagInput"
            ref="tagInputRef"
            v-model="newTag"
            size="small"
            @keyup.enter="addTag"
            @blur="addTag"
            placeholder="输入标签名"
            maxlength="10"
            class="tag-input"
          />
          <el-button
            v-else
            size="small"
            type="primary"
            text
            @click="showNewTagInput"
            :disabled="formData.tags.length >= 5"
          >
            + 添加标签
          </el-button>
        </div>
        <div class="tag-tips">
          <p>• 最多添加5个标签，每个标签不超过10个字符</p>
          <p>• 标签有助于其他用户找到您的帖子</p>
        </div>
      </el-form-item>
    </el-form>

    <div class="form-footer">
      <el-button @click="$emit('cancel')">取消</el-button>
      <el-button 
        type="primary" 
        @click="handleSubmit" 
        :loading="submitting"
      >
        发布帖子
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, nextTick } from 'vue'
import { ElMessage, FormInstance, FormRules, UploadProps, UploadUserFile } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

// 定义 emits
const emit = defineEmits<{
  success: [postData: any]
  cancel: []
}>()

// 表单引用
const formRef = ref<FormInstance>()
const tagInputRef = ref()

// 表单数据
const formData = reactive({
  title: '',
  category: '',
  content: '',
  tags: [] as string[],
  images: [] as File[],
  isAnonymous: false
})

// 文件列表
const fileList = ref<UploadUserFile[]>([])

// 标签相关
const showTagInput = ref(false)
const newTag = ref('')

// 提交状态
const submitting = ref(false)

// 表单验证规则
const formRules: FormRules = {
  title: [
    { required: true, message: '请输入帖子标题', trigger: 'blur' },
    { min: 5, max: 50, message: '标题长度为5-50个字符', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择帖子分类', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入帖子内容', trigger: 'blur' },
    { min: 10, max: 2000, message: '内容长度为10-2000个字符', trigger: 'blur' }
  ]
}

// 文件变化处理
const handleFileChange: UploadProps['onChange'] = (uploadFile, uploadFiles) => {
  if (uploadFile.raw) {
    // 检查文件大小
    const isLt5M = uploadFile.raw.size / 1024 / 1024 < 5
    if (!isLt5M) {
      ElMessage.error('图片大小不能超过 5MB!')
      // 移除该文件
      const index = uploadFiles.findIndex(file => file.uid === uploadFile.uid)
      if (index > -1) {
        uploadFiles.splice(index, 1)
        fileList.value = uploadFiles
      }
      return
    }

    // 检查文件类型
    const isImage = uploadFile.raw.type.startsWith('image/')
    if (!isImage) {
      ElMessage.error('只能上传图片格式的文件!')
      const index = uploadFiles.findIndex(file => file.uid === uploadFile.uid)
      if (index > -1) {
        uploadFiles.splice(index, 1)
        fileList.value = uploadFiles
      }
      return
    }

    // 更新表单数据
    formData.images = uploadFiles
      .map(file => file.raw)
      .filter(Boolean) as File[]
  }
}

// 文件移除处理
const handleFileRemove: UploadProps['onRemove'] = (uploadFile, uploadFiles) => {
  formData.images = uploadFiles
    .map(file => file.raw)
    .filter(Boolean) as File[]
}

// 文件超出限制处理
const handleExceed: UploadProps['onExceed'] = () => {
  ElMessage.warning('最多上传9张图片')
}

// 显示标签输入框
const showNewTagInput = () => {
  showTagInput.value = true
  nextTick(() => {
    tagInputRef.value?.focus()
  })
}

// 添加标签
const addTag = () => {
  const tag = newTag.value.trim()
  if (tag && !formData.tags.includes(tag) && formData.tags.length < 5) {
    formData.tags.push(tag)
  }
  newTag.value = ''
  showTagInput.value = false
}

// 移除标签
const removeTag = (tag: string) => {
  const index = formData.tags.indexOf(tag)
  if (index > -1) {
    formData.tags.splice(index, 1)
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()

    submitting.value = true

    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1500))

    // 构建帖子数据
    const postData = {
      title: formData.title,
      category: formData.category,
      content: formData.content,
      tags: formData.tags,
      images: formData.images.map(file => URL.createObjectURL(file)), // 实际应用中应该上传到服务器
      isAnonymous: formData.isAnonymous
    }

    emit('success', postData)

  } catch (error) {
    console.error('发布帖子失败:', error)
    ElMessage.error('发布失败，请重试')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.post-form {
  max-width: 700px;
  margin: 0 auto;
}

.form-container {
  padding: 0;
}

.anonymous-option {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: #f8f9ff;
  border-radius: 8px;
  margin-bottom: 20px;
}

.anonymous-tip {
  font-size: 13px;
  color: #606266;
}

.upload-icon {
  font-size: 24px;
  color: #8c939d;
}

.upload-tips {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
  line-height: 1.4;
}

.upload-tips p {
  margin: 4px 0;
}

.tag-input-container {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}

.tag-item {
  margin: 0;
}

.tag-input {
  width: 100px;
}

.tag-tips {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
  line-height: 1.4;
}

.tag-tips p {
  margin: 4px 0;
}

.form-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

/* Element Plus 组件样式覆盖 */
:deep(.el-form-item__label) {
  font-weight: 500;
  color: #303133;
}

:deep(.el-textarea__inner) {
  font-family: inherit;
  line-height: 1.6;
}

:deep(.el-upload--picture-card) {
  width: 80px;
  height: 80px;
}

:deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 80px;
  height: 80px;
}

:deep(.el-switch__label) {
  color: #303133;
  font-weight: 500;
}

:deep(.el-switch__label.is-active) {
  color: #409eff;
}
</style>
