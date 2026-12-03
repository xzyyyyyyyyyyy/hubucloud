<template>
  <el-dialog
    v-model="visible"
    title="发布兼职"
    width="600px"
    :before-close="handleClose"
    destroy-on-close
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="100px"
      label-position="left"
    >
      <el-form-item label="职位标题" prop="title">
        <el-input
          v-model="form.title"
          placeholder="请输入职位标题"
          maxlength="50"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="工作类型" prop="type">
        <el-select v-model="form.type" placeholder="请选择工作类型" style="width: 100%">
          <el-option label="服务员" value="waiter" />
          <el-option label="家教" value="tutor" />
          <el-option label="促销员" value="promoter" />
          <el-option label="传单派发" value="leaflet_distribution" />
          <el-option label="数据录入" value="data_entry" />
          <el-option label="客服" value="customer_service" />
          <el-option label="其他" value="other" />
        </el-select>
      </el-form-item>

      <el-form-item label="薪资待遇" prop="salary">
        <el-input
          v-model="form.salary"
          placeholder="例：80-100元/天 或 20元/小时"
          maxlength="50"
        />
      </el-form-item>

      <el-form-item label="工作地点" prop="workLocation">
        <el-input
          v-model="form.workLocation"
          placeholder="请输入工作地点"
          maxlength="100"
        />
      </el-form-item>

      <el-form-item label="联系方式" prop="contactInfo">
        <el-input
          v-model="form.contactInfo"
          placeholder="请输入联系电话或微信号"
          maxlength="50"
        />
      </el-form-item>

      <el-form-item label="工作时间" prop="workTime">
        <el-input
          v-model="form.workTime"
          type="textarea"
          :rows="2"
          placeholder="请输入工作时间安排"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="职位描述" prop="description">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="4"
          placeholder="请详细描述工作内容、要求等"
          maxlength="500"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="商家名称" prop="merchantName">
        <el-input
          v-model="form.merchantName"
          placeholder="请输入商家或公司名称"
          maxlength="50"
        />
      </el-form-item>

      <el-form-item label="商家描述" prop="merchantDesc">
        <el-input
          v-model="form.merchantDesc"
          type="textarea"
          :rows="2"
          placeholder="请简单介绍商家情况"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="福利待遇" prop="benefits">
        <el-input
          v-model="form.benefits"
          placeholder="例：包吃包住、节日福利等"
          maxlength="100"
        />
      </el-form-item>

      <el-form-item label="紧急程度" prop="isUrgent">
        <el-switch
          v-model="form.isUrgent"
          active-text="紧急招聘"
          inactive-text="普通招聘"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" :loading="publishing" @click="handleSubmit">
          发布
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { publishJob } from '@/api/job'
import type { JobPublishRequest } from '@/api/job'

interface Props {
  modelValue: boolean
}

interface Emits {
  (e: 'update:modelValue', value: boolean): void
  (e: 'success'): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

const visible = ref(props.modelValue)
const publishing = ref(false)
const formRef = ref<FormInstance>()

const form = reactive<JobPublishRequest>({
  title: '',
  type: '',
  salary: '',
  workLocation: '',
  contactInfo: '',
  workTime: '',
  description: '',
  merchantName: '',
  merchantDesc: '',
  benefits: '',
  isUrgent: false
})

const rules: FormRules = {
  title: [
    { required: true, message: '请输入职位标题', trigger: 'blur' },
    { min: 2, max: 50, message: '标题长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择工作类型', trigger: 'change' }
  ],
  salary: [
    { required: true, message: '请输入薪资待遇', trigger: 'blur' }
  ],
  workLocation: [
    { required: true, message: '请输入工作地点', trigger: 'blur' }
  ],
  contactInfo: [
    { required: true, message: '请输入联系方式', trigger: 'blur' }
  ],
  workTime: [
    { required: true, message: '请输入工作时间', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入职位描述', trigger: 'blur' },
    { min: 10, max: 500, message: '描述长度在 10 到 500 个字符', trigger: 'blur' }
  ],
  merchantName: [
    { required: true, message: '请输入商家名称', trigger: 'blur' }
  ]
}

watch(() => props.modelValue, (newVal) => {
  visible.value = newVal
})

watch(visible, (newVal) => {
  emit('update:modelValue', newVal)
})

const handleClose = () => {
  visible.value = false
  resetForm()
}

const resetForm = () => {
  formRef.value?.resetFields()
  Object.assign(form, {
    title: '',
    type: '',
    salary: '',
    location: '',
    contact: '',
    workTime: '',
    description: '',
    merchantName: '',
    merchantDesc: '',
    benefits: '',
    isUrgent: false
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    publishing.value = true

    // 映射表单数据到API期望的格式
    const jobData = {
      title: form.title,
      description: form.description,
      workLocation: form.workLocation,
      workTime: form.workTime,
      salary: form.salary,
      contactInfo: form.contactInfo,
      type: form.type, // 修正：type字段必填
      merchantName: form.merchantName,
      merchantDesc: form.merchantDesc,
      benefits: form.benefits,
      isUrgent: form.isUrgent
    }

    await publishJob(jobData)
    
    ElMessage.success('兼职发布成功！')
    emit('success')
    handleClose()
  } catch (error) {
    console.error('发布兼职失败:', error)
    ElMessage.error('发布失败，请重试')
  } finally {
    publishing.value = false
  }
}
</script>

<style scoped>
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

:deep(.el-dialog__body) {
  padding: 20px 20px 0;
}

:deep(.el-form-item__label) {
  font-weight: 500;
}

:deep(.el-textarea__inner) {
  resize: vertical;
}
</style>