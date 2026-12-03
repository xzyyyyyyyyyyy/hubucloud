<template>
  <div class="restaurant-form">
    <el-form 
      ref="formRef" 
      :model="form" 
      :rules="rules" 
      label-width="120px"
      v-loading="loading">
      
      <!-- 基本信息 -->
      <el-divider content-position="left">
        <span style="font-weight: bold;">基本信息</span>
      </el-divider>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="商铺名称" prop="name">
            <el-input v-model="form.name" placeholder="请输入商铺名称" />
          </el-form-item>
        </el-col>
        
        <el-col :span="12">
          <el-form-item label="商铺分类" prop="category">
            <el-select v-model="form.category" placeholder="请选择商铺分类" style="width: 100%;">
              <el-option-group label="点餐区">
                <el-option label="校园美食" value="campusfood" />
                <el-option label="饮品茶点" value="drinks" />
                <el-option label="主食餐厅" value="mainfood" />
                <el-option label="零食小食" value="snacks" />
              </el-option-group>
              <el-option-group label="生活区">
                <el-option label="生活服务" value="life" />
                <el-option label="夜市小摊" value="nightmarket" />
                <el-option label="娱乐休闲" value="entertainment" />
              </el-option-group>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item label="商铺描述" prop="description">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="3"
          placeholder="请输入商铺描述，建议包含特色菜品、环境特点等信息"
        />
      </el-form-item>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="商铺位置" prop="location">
            <el-input v-model="form.location" placeholder="请输入具体位置，如：学生街2楼" />
          </el-form-item>
        </el-col>
        
        <el-col :span="12">
          <el-form-item label="联系电话">
            <el-input v-model="form.phone" placeholder="请输入联系电话" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="营业时间">
            <el-input v-model="form.openingHours" placeholder="如：8:00-22:00" />
          </el-form-item>
        </el-col>
        
        <el-col :span="12">
          <el-form-item label="商铺状态" prop="status">
            <el-select v-model="form.status" placeholder="请选择商铺状态" style="width: 100%;">
              <el-option label="营业" :value="1" />
              <el-option label="停业" :value="0" />
              <el-option label="维护中" :value="2" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <!-- 价格与推荐 -->
      <el-divider content-position="left">
        <span style="font-weight: bold;">价格与推荐</span>
      </el-divider>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="人均价格">
            <el-input-number 
              v-model="priceYuan" 
              :precision="0" 
              :step="5" 
              :min="0"
              placeholder="元"
              style="width: 100%;"
            />
            <div class="form-tip">留空表示暂无价格信息，后续由用户评价提供</div>
          </el-form-item>
        </el-col>
        
        <el-col :span="12">
          <el-form-item label="推荐状态">
            <el-switch
              v-model="form.isRecommended"
              active-text="推荐"
              inactive-text="普通"
            />
            <div class="form-tip">推荐商铺会在首页优先展示</div>
          </el-form-item>
        </el-col>
      </el-row>
      
      <!-- 黑卡权益 -->
      <el-form-item label="黑卡权益">
        <el-input
          v-model="form.blackCardBenefits"
          type="textarea"
          :rows="2"
          placeholder="请输入黑卡用户可享受的优惠或特殊服务，如：9折优惠、免费饮品等"
        />
      </el-form-item>
      
      <!-- 标签 -->
      <el-form-item label="商铺标签">
        <div class="tags-input">
          <el-tag
            v-for="tag in tags"
            :key="tag"
            closable
            @close="handleTagClose(tag)"
            style="margin-right: 8px; margin-bottom: 8px;"
          >
            {{ tag }}
          </el-tag>
          
          <el-input
            v-if="tagInputVisible"
            ref="tagInputRef"
            v-model="tagInputValue"
            size="small"
            style="width: 100px;"
            @keyup.enter="handleTagConfirm"
            @blur="handleTagConfirm"
          />
          
          <el-button v-else size="small" @click="showTagInput">
            <el-icon><Plus /></el-icon>
            添加标签
          </el-button>
        </div>
        <div class="form-tip">标签可以帮助用户更好地找到商铺，建议添加特色、口味、环境等标签</div>
      </el-form-item>
      
      <!-- 商铺图片 -->
      <el-divider content-position="left">
        <span style="font-weight: bold;">商铺图片</span>
      </el-divider>
      
      <el-form-item label="商铺图片">
        <NewImageUpload
          v-model="images"
          :limit="8"
          :multiple="true"
          uploadText="上传商铺图片"
          tipText="建议上传商铺环境、招牌菜品、菜单等图片"
        />
        <div class="form-tip">
          建议上传商铺环境、招牌菜品、菜单等图片，最多8张，建议尺寸16:9或4:3
        </div>
      </el-form-item>
    </el-form>
    
    <!-- 操作按钮 -->
    <div class="form-actions">
      <el-button @click="handleCancel">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="loading">
        {{ mode === 'add' ? '创建商铺' : '保存修改' }}
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, nextTick, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

// 引入API
import { createRestaurant, updateRestaurant } from '@/api/food'

// 引入子组件
import NewImageUpload from '@/components/common/NewImageUpload.vue'

// Props
const props = defineProps({
  restaurant: {
    type: Object,
    default: null
  },
  mode: {
    type: String,
    default: 'add' // 'add' | 'edit'
  }
})

// Emits
const emit = defineEmits(['success', 'cancel'])

// 响应式数据
const formRef = ref()
const tagInputRef = ref()
const loading = ref(false)
const tagInputVisible = ref(false)
const tagInputValue = ref('')
const images = ref([])

// 表单数据
const form = reactive({
  name: '',
  description: '',
  category: '',
  location: '',
  phone: '',
  openingHours: '',
  averagePrice: null,
  isRecommended: false,
  blackCardBenefits: '',
  status: 1,
  images: '',
  tags: ''
})

// 标签处理
const tags = ref([])

// 价格处理（前端显示用元，后端存储用分）
const priceYuan = computed({
  get: () => form.averagePrice ? form.averagePrice / 100 : null,
  set: (value) => {
    form.averagePrice = value ? Math.round(value * 100) : null
  }
})

// 表单验证规则
const rules = {
  name: [
    { required: true, message: '请输入商铺名称', trigger: 'blur' },
    { min: 2, max: 50, message: '商铺名称长度为2-50个字符', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择商铺分类', trigger: 'change' }
  ],
  location: [
    { required: true, message: '请输入商铺位置', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择商铺状态', trigger: 'change' }
  ]
}

// 方法
const initForm = () => {
  if (props.restaurant && props.mode === 'edit') {
    Object.assign(form, props.restaurant)
    
    // 处理图片数据
    if (form.images) {
      try {
        images.value = typeof form.images === 'string' ? JSON.parse(form.images) : form.images
      } catch (e) {
        images.value = []
      }
    }
    
    // 处理标签数据
    if (form.tags) {
      try {
        tags.value = typeof form.tags === 'string' ? JSON.parse(form.tags) : form.tags
      } catch (e) {
        tags.value = []
      }
    }
  } else {
    // 重置表单为默认值
    Object.assign(form, {
      name: '',
      description: '',
      category: '',
      location: '',
      phone: '',
      openingHours: '',
      averagePrice: null,
      isRecommended: false,
      blackCardBenefits: '',
      status: 1,
      images: '',
      tags: ''
    })
    images.value = []
    tags.value = []
  }
}

const handleTagClose = (tag) => {
  tags.value.splice(tags.value.indexOf(tag), 1)
}

const showTagInput = () => {
  tagInputVisible.value = true
  nextTick(() => {
    tagInputRef.value?.focus()
  })
}

const handleTagConfirm = () => {
  if (tagInputValue.value && !tags.value.includes(tagInputValue.value)) {
    tags.value.push(tagInputValue.value)
  }
  tagInputVisible.value = false
  tagInputValue.value = ''
}

const handleSubmit = async () => {
  try {
    // 验证表单
    const valid = await formRef.value.validate()
    if (!valid) return
    
    loading.value = true
    
    // 准备提交数据
    const submitData = {
      ...form,
      images: JSON.stringify(images.value),
      tags: JSON.stringify(tags.value)
    }
    
    if (props.mode === 'add') {
      await createRestaurant(submitData)
      ElMessage.success('商铺创建成功')
    } else {
      await updateRestaurant(submitData)
      ElMessage.success('商铺更新成功')
    }
    
    emit('success')
  } catch (error) {
    console.error('保存商铺失败:', error)
    ElMessage.error(props.mode === 'add' ? '创建商铺失败' : '更新商铺失败')
  } finally {
    loading.value = false
  }
}

const handleCancel = () => {
  emit('cancel')
}

// 监听props变化
watch(() => props.restaurant, () => {
  initForm()
}, { immediate: true })

// 生命周期
onMounted(() => {
  initForm()
})
</script>

<style scoped>
.restaurant-form {
  padding: 20px;
}

.form-tip {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
  line-height: 1.4;
}

.tags-input {
  min-height: 32px;
  display: flex;
  flex-wrap: wrap;
  align-items: flex-start;
}

.form-actions {
  margin-top: 30px;
  text-align: center;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.form-actions .el-button {
  margin: 0 10px;
  min-width: 100px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .restaurant-form {
    padding: 10px;
  }
}
</style>
