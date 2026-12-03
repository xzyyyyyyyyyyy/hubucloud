<template>
  <el-dialog
    :model-value="modelValue"
    @update:model-value="$emit('update:modelValue', $event)"
    title="写评价"
    width="600px"
    @close="handleClose"
  >
    <div class="review-form">
      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules" 
        label-width="100px"
        v-loading="loading"
      >
        <!-- 商铺信息 -->
        <div v-if="restaurant" class="restaurant-info">
          <h3>{{ restaurant.name }}</h3>
          <p>{{ restaurant.location }}</p>
        </div>
        <div v-else class="restaurant-info">
          <h3>加载中...</h3>
        </div>
        
        <!-- 评分 -->
        <el-form-item label="总体评价" prop="rating">
          <div class="rating-input">
            <el-rate 
              v-model="form.rating" 
              :max="5"
              show-text
              :texts="ratingTexts"
            />
          </div>
        </el-form-item>
        
        <!-- 人均价格 -->
        <el-form-item label="人均消费">
          <div class="price-input">
            <el-input-number
              v-model="priceYuan"
              :precision="0"
              :step="5"
              :min="0"
              :max="999"
              placeholder="请输入人均消费"
              style="width: 200px;"
            />
            <span class="price-unit">元</span>
          </div>
          <div class="form-tip">选填，帮助其他用户了解价格水平</div>
        </el-form-item>
        
        <!-- 评价内容 -->
        <el-form-item label="评价内容">
          <el-input
            v-model="form.comment"
            type="textarea"
            :rows="4"
            placeholder="分享您的用餐体验，如菜品口味、服务态度、环境氛围等..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <!-- 评价图片 -->
        <el-form-item label="评价图片">
          <NewImageUpload
            v-model="reviewImages"
            :limit="6"
            :multiple="true"
            :max-size="5"
            upload-text="上传图片"
            tip-text="最多上传6张图片，展示菜品或环境"
            @change="handleImagesChange"
          />
        </el-form-item>
      </el-form>
    </div>
    
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">
          提交评价
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'

// 引入API和组件
import { addRestaurantReview } from '@/api/food'
import { useUserStore } from '@/stores/user'
import { useAuth } from '@/composables/useAuth'
import NewImageUpload from '@/components/common/NewImageUpload.vue'

// Props
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  restaurant: {
    type: Object,
    required: false,
    default: null
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'success'])

// Store
const userStore = useUserStore()
const { requireAuth, checkAuthStatus } = useAuth()

// 响应式数据
const formRef = ref()
const loading = ref(false)
const reviewImages = ref([])
// 认证状态
const authStatus = ref(null)

// 计算用户是否已完成学生认证（使用最新的认证状态）
const isStudentVerified = computed(() => {
  // 优先使用 authStatus 的数据（更准确）
  if (authStatus.value !== null) {
    return authStatus.value.isStudent === true
  }
  // 降级使用 userStore 中的数据
  return userStore.userInfo?.isStudentVerified === true
})

// 表单数据
const form = reactive({
  rating: 5,
  averagePrice: null,
  comment: '',
  reviewImages: ''
})

// 评分文本
const ratingTexts = ['很差', '较差', '一般', '推荐', '强烈推荐']

// 价格处理（前端显示用元，后端存储用分）
const priceYuan = computed({
  get: () => form.averagePrice ? form.averagePrice / 100 : null,
  set: (value) => {
    form.averagePrice = value ? Math.round(value * 100) : null
  }
})

// 表单验证规则
const rules = {
  rating: [
    { required: true, message: '请选择评分', trigger: 'change' }
  ]
}

// 方法
// 加载用户认证状态
const loadAuthStatus = async () => {
  try {
    console.log('🔍 ReviewDialog：获取认证状态...')
    const response = await getAuthStatus()
    
    // 解析响应数据 
    let responseData
    if (response.data?.data) {
      responseData = response.data
    } else if (response.data) {
      responseData = response.data
    } else {
      responseData = response
    }
    
    if (responseData && responseData.code === 200) {
      authStatus.value = responseData.data
      console.log('✅ ReviewDialog：认证状态数据加载成功:', authStatus.value)
    } else {
      console.warn('⚠️ ReviewDialog：认证状态响应格式异常:', responseData)
      authStatus.value = {
        isStudent: false,
        isBlueCard: false
      }
    }
  } catch (error) {
    console.error('❌ ReviewDialog：获取认证状态失败:', error)
    authStatus.value = {
      isStudent: false,
      isBlueCard: false
    }
  }
}

const handleImagesChange = (images) => {
  reviewImages.value = images
}

const handleSubmit = async () => {
  try {
    // 验证表单
    const valid = await formRef.value.validate()
    if (!valid) return
    
    // 检查用户登录状态
    if (!userStore.userInfo) {
      ElMessage.error('请先登录')
      return
    }
    
    // 检查学生认证状态
    if (!isStudentVerified.value) {
      ElMessage.error('只有通过学生认证的用户才能发表评价')
      return
    }
    
    loading.value = true
    
    // 准备提交数据
    const submitData = {
      restaurantId: props.restaurant.id,
      userId: userStore.userInfo.id,
      rating: form.rating,
      averagePrice: form.averagePrice,
      comment: form.comment?.trim() || '',
      reviewImages: JSON.stringify(reviewImages.value || [])
    }
    
    await addRestaurantReview(submitData)
    ElMessage.success('评价提交成功')
    emit('success')
    handleClose()
  } catch (error) {
    console.error('提交评价失败:', error)
    
    // 处理具体错误信息
    if (error.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('提交评价失败，请重试')
    }
  } finally {
    loading.value = false
  }
}

const handleClose = () => {
  // 重置表单
  Object.assign(form, {
    rating: 5,
    averagePrice: null,
    comment: '',
    reviewImages: ''
  })
  reviewImages.value = []
  
  // 清除验证状态
  formRef.value?.clearValidate()
  
  emit('update:modelValue', false)
}

// 监听对话框打开状态
watch(() => props.modelValue, async (newValue) => {
  if (newValue) {
    // 对话框打开时重置表单并加载认证状态
    Object.assign(form, {
      rating: 5,
      averagePrice: null,
      comment: '',
      reviewImages: ''
    })
    reviewImages.value = []
    
    // 加载认证状态
    await loadAuthStatus()
  }
})
</script>

<style scoped>
.review-form {
  padding: 20px 0;
}

.restaurant-info {
  background: #f8f9fa;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.restaurant-info h3 {
  font-size: 18px;
  font-weight: bold;
  color: #2d3748;
  margin: 0 0 8px 0;
}

.restaurant-info p {
  color: #718096;
  margin: 0;
  font-size: 14px;
}

.rating-input {
  display: flex;
  align-items: center;
  gap: 12px;
}

.price-input {
  display: flex;
  align-items: center;
  gap: 8px;
}

.price-unit {
  color: #718096;
  font-size: 14px;
}

.form-tip {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
  line-height: 1.4;
}

.dialog-footer {
  text-align: center;
}

.dialog-footer .el-button {
  min-width: 100px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .review-form {
    padding: 10px 0;
  }
  
  .rating-input {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .price-input {
    flex-wrap: wrap;
  }
}
</style>
