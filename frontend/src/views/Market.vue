<template>
  <div class="market">
    <!-- 页面头部 -->
    <div class="market-header">
      <div class="header-content">
        <div class="header-left">
          <h1 class="page-title">跳蚤市场</h1>
          <p class="page-subtitle">校园二手交易平台，让闲置物品焕发新生</p>
        </div>
        <div class="header-actions">
          <el-button 
            type="primary" 
            @click="handlePublishClick" 
            :icon="Plus"
            size="large"
            class="publish-btn"
            :class="{ 'guest-btn': isGuest }"
          >
            {{ isGuest ? '登录后发布商品' : '发布商品' }}
          </el-button>
        </div>
      </div>
    </div>

    <!-- 搜索和筛选区域 -->
    <div class="market-filters">
      <div class="filters-container">
        <!-- 搜索栏 -->
        <div class="search-section">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索你想要的商品..."
            :prefix-icon="Search"
            clearable
            @clear="handleSearch"
            @keyup.enter="handleSearch"
            class="search-input"
            size="large"
          />
          <el-button 
            type="primary" 
            @click="handleSearch" 
            :icon="Search"
            size="large"
            class="search-btn"
          >
            搜索
          </el-button>
        </div>
        
        <!-- 筛选栏 -->
        <div class="filter-section">
          <el-select 
            v-model="selectedCategory" 
            placeholder="选择分类" 
            clearable 
            @change="handleSearch"
            class="filter-select"
            size="large"
          >
            <el-option label="全部分类" value="" />
            <el-option label="📱 电子产品" value="电子产品" />
            <el-option label="📚 书籍教材" value="书籍教材" />
            <el-option label="🏠 生活用品" value="生活用品" />
            <el-option label="👔 服装鞋帽" value="服装鞋帽" />
            <el-option label="⚽ 运动用品" value="运动用品" />
            <el-option label="🎯 其他" value="其他" />
          </el-select>
          
          <el-select 
            v-model="selectedCondition" 
            placeholder="成色要求" 
            clearable 
            @change="handleSearch"
            class="filter-select"
            size="large"
          >
            <el-option label="全部成色" value="" />
            <el-option label="✨ 全新" value="全新" />
            <el-option label="💎 九成新" value="九成新" />
            <el-option label="💯 八成新" value="八成新" />
            <el-option label="👍 七成新" value="七成新" />
            <el-option label="✅ 六成新及以下" value="六成新及以下" />
          </el-select>
          
          <el-select 
            v-model="sortBy" 
            placeholder="排序方式" 
            @change="handleSearch"
            class="filter-select"
            size="large"
          >
            <el-option label="🕒 最新发布" value="time_desc" />
            <el-option label="💰 价格从低到高" value="price_asc" />
            <el-option label="💸 价格从高到低" value="price_desc" />
          </el-select>
        </div>
      </div>
    </div>

    <!-- 商品列表 -->
    <div v-loading="loading" class="market-content">
      <div v-if="marketItems.length === 0 && !loading" class="empty-state">
        <el-empty 
          description="暂无商品，快来发布第一个商品吧！" 
          :image-size="120"
        >
          <el-button type="primary" @click="handlePublishClick" :icon="Plus" :class="{ 'guest-btn': isGuest }">
            {{ isGuest ? '登录后发布商品' : '发布商品' }}
          </el-button>
        </el-empty>
      </div>
      
      <div class="market-grid">
        <div v-for="item in marketItems" :key="item.id" class="market-card">
          <!-- 商品图片 -->
          <div class="card-image">
            <el-carousel 
              v-if="item.images && item.images.length > 0" 
              :height="'220px'" 
              indicator-position="outside"
              arrow="hover"
            >
              <el-carousel-item v-for="(image, index) in item.images" :key="index">
                <img 
                  :src="getImageUrl(image)" 
                  :alt="item.title" 
                  @error="handleImageError"
                />
              </el-carousel-item>
            </el-carousel>
            <div v-else class="no-image">
              <el-icon :size="40"><Picture /></el-icon>
              <span>暂无图片</span>
            </div>
            
            <!-- 状态标签 -->
            <div class="status-badge">
              <el-tag :type="getStatusType(item.status)" size="small">
                {{ getStatusText(item.status) }}
              </el-tag>
            </div>
          </div>
          
          <!-- 商品信息 -->
          <div class="card-content">
            <div class="card-header">
              <h3 class="item-title" :title="item.title">{{ item.title }}</h3>
              <div class="item-category">
                <el-tag size="small" type="info">{{ item.category }}</el-tag>
              </div>
            </div>
            
            <p class="item-description" :title="item.description">{{ item.description }}</p>
            
            <!-- 价格区域 -->
            <div class="price-section">
              <div class="price-main">
                <span class="current-price">¥{{ (item.currentPrice / 100).toFixed(2) }}</span>
                <span v-if="item.originalPrice !== item.currentPrice" class="original-price">
                  ¥{{ (item.originalPrice / 100).toFixed(2) }}
                </span>
              </div>
              <div class="price-tags">
                <el-tag v-if="item.isNegotiable" size="small" type="success" round>可议价</el-tag>
                <el-tag size="small" type="warning" round>{{ item.condition }}</el-tag>
              </div>
            </div>
            
            <!-- 商品详情 -->
            <div class="item-meta">
              <div class="meta-item">
                <el-icon><LocationFilled /></el-icon>
                <span>{{ item.location }}</span>
              </div>
              <div class="meta-item">
                <el-icon><Clock /></el-icon>
                <span>{{ formatTime(item.publishTime) }}</span>
              </div>
            </div>
            
            <!-- 卖家信息 -->
            <div class="seller-section">
              <div class="seller-info">
                <el-avatar :size="32" :src="item.sellerAvatar">
                  {{ item.sellerName?.charAt(0) }}
                </el-avatar>
                <div class="seller-details">
                  <span class="seller-name">{{ item.sellerName }}</span>
                  <span class="seller-phone">{{ item.sellerPhone || '未提供联系方式' }}</span>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 操作按钮 -->
          <div class="card-actions">
            <el-button 
              v-if="item.status === 1 && item.sellerId !== parseInt(currentUser?.id || '0')" 
              type="primary" 
              @click="showContactDialog(item)"
              class="contact-btn"
              :icon="ChatRound"
            >
              联系购买
            </el-button>
            
            <template v-if="item.sellerId === parseInt(currentUser?.id || '0')">
              <el-button 
                @click="editItem(item)"
                :icon="Edit"
                class="edit-btn"
              >
                编辑
              </el-button>
              <el-button 
                type="danger" 
                @click="deleteItem(item.id)"
                :icon="Delete"
                class="delete-btn"
              >
                删除
              </el-button>
            </template>
            
            <div v-if="item.status !== 1" class="unavailable-text">
              {{ item.status === 0 ? '已下架' : item.status === 2 ? '已预定' : '已售出' }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        :layout="'total, sizes, prev, pager, next, jumper'"
        :background="true"
      />
    </div>

    <!-- 发布商品对话框 -->
    <el-dialog
      v-model="showPublishDialog"
      title="发布商品"
      width="800px"
      @close="resetPublishForm"
    >
      <el-form :model="publishForm" :rules="publishRules" ref="publishFormRef" label-width="100px">
        <el-form-item label="商品标题" prop="title">
          <el-input v-model="publishForm.title" placeholder="请输入商品标题" maxlength="50" show-word-limit />
        </el-form-item>
        
        <el-form-item label="商品描述" prop="description">
          <el-input
            v-model="publishForm.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述商品信息"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="商品分类">
          <el-select v-model="publishForm.category" placeholder="请选择分类" clearable>
            <el-option label="电子产品" value="电子产品" />
            <el-option label="书籍教材" value="书籍教材" />
            <el-option label="生活用品" value="生活用品" />
            <el-option label="服装鞋帽" value="服装鞋帽" />
            <el-option label="运动用品" value="运动用品" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="商品成色">
          <el-select v-model="publishForm.condition" placeholder="请选择成色" clearable>
            <el-option label="全新" value="全新" />
            <el-option label="九成新" value="九成新" />
            <el-option label="八成新" value="八成新" />
            <el-option label="七成新" value="七成新" />
            <el-option label="六成新及以下" value="六成新及以下" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="原价">
          <el-input-number
            v-model="publishForm.originalPrice"
            :min="0"
            :max="99999"
            :precision="2"
            placeholder="请输入原价（可选）"
          />
          <span class="input-suffix">元</span>
        </el-form-item>
        
        <el-form-item label="现价">
          <el-input-number
            v-model="publishForm.currentPrice"
            :min="0"
            :max="99999"
            :precision="2"
            placeholder="请输入现价（可选）"
          />
          <span class="input-suffix">元</span>
        </el-form-item>
        
        <el-form-item label="交易地点">
          <el-input v-model="publishForm.location" placeholder="如：东区宿舍楼下、图书馆等（可选）" />
        </el-form-item>
        
        <el-form-item label="联系方式" prop="contactInfo">
          <el-input v-model="publishForm.contactInfo" placeholder="请输入手机号或QQ/微信" />
        </el-form-item>
        
        <el-form-item label="交易方式">
          <el-checkbox-group v-model="publishForm.deliveryMethod">
            <el-checkbox value="面交">面交</el-checkbox>
            <el-checkbox value="邮寄">邮寄</el-checkbox>
            <el-checkbox value="校内配送">校内配送</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        
        <el-form-item label="是否可议价">
          <el-switch v-model="publishForm.isNegotiable" />
        </el-form-item>
        
        <el-form-item label="商品图片">
          <el-upload
            v-model:file-list="publishForm.fileList"
            action="#"
            list-type="picture-card"
            :auto-upload="false"
            :limit="5"
            accept="image/*"
            @change="handleImageChange"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">最多上传5张图片，每张不超过2MB</div>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showPublishDialog = false">取消</el-button>
        <el-button type="primary" @click="submitPublish" :loading="publishing">发布</el-button>
      </template>
    </el-dialog>

    <!-- 联系商家对话框 -->
    <el-dialog
      v-model="showContactModal"
      title="联系商家"
      width="400px"
    >
      <div v-if="selectedItem" class="contact-info">
        <div class="item-summary">
          <h4>{{ selectedItem.title }}</h4>
          <p class="price">¥{{ (selectedItem.currentPrice / 100).toFixed(2) }}</p>
        </div>
        
        <div class="seller-contact">
          <h5>商家信息：</h5>
          <p><strong>卖家：</strong>{{ selectedItem.sellerName }}</p>
          <p><strong>联系方式：</strong>{{ selectedItem.contactInfo }}</p>
          <p><strong>交易地点：</strong>{{ selectedItem.location }}</p>
          <p><strong>交易方式：</strong>{{ selectedItem.deliveryMethod?.join('、') }}</p>
        </div>
        
        <el-alert
          title="交易提醒"
          type="warning"
          :closable="false"
          show-icon
        >
          请注意交易安全，建议选择安全的交易地点，谨防诈骗。
        </el-alert>
      </div>
      
      <template #footer>
        <el-button @click="showContactModal = false">关闭</el-button>
        <el-button type="primary" @click="copyContact">复制联系方式</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type UploadUserFile } from 'element-plus'
import { 
  Plus, 
  Search, 
  Edit, 
  Delete, 
  Picture,
  ChatRound,
  LocationFilled,
  Clock
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { useAuth } from '@/composables/useAuth'
import { 
  getFleaItemList, 
  publishFleaItem, 
  updateFleaItem, 
  deleteFleaItem,
  type FleaItem 
} from '@/api/market'
import { getAuthStatus, type AuthStatus } from '@/api/user'

const userStore = useUserStore()
const { isGuest, requireAuth } = useAuth()
const currentUser = computed(() => userStore.userInfo)

// 认证状态
const authStatus = ref<AuthStatus | null>(null)

// 计算用户是否已完成学生认证（使用最新的认证状态）
const isAuthenticated = computed(() => {
  // 优先使用 authStatus 的数据（更准确）
  if (authStatus.value !== null) {
    return authStatus.value.isStudent === true
  }
  // 降级使用 userStore 中的数据
  return userStore.isLoggedIn && userStore.userInfo?.isStudentVerified === true
})

// 页面状态
const loading = ref(false)
const marketItems = ref<FleaItem[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)

// 搜索筛选
const searchKeyword = ref('')
const selectedCategory = ref('')
const selectedCondition = ref('')
const sortBy = ref('time_desc')

// 发布对话框
const showPublishDialog = ref(false)
const publishFormRef = ref<FormInstance>()
const publishing = ref(false)
const publishForm = ref({
  title: '',
  description: '',
  category: '',
  condition: '',
  originalPrice: 0,
  currentPrice: 0,
  location: '',
  contactInfo: '',
  deliveryMethod: [] as string[],
  isNegotiable: false,
  images: [] as string[],
  fileList: [] as UploadUserFile[]
})

const publishRules = {
  title: [{ required: true, message: '请输入商品标题', trigger: 'blur' }],
  description: [{ required: true, message: '请输入商品描述', trigger: 'blur' }],
  contactInfo: [{ required: true, message: '请输入联系方式', trigger: 'blur' }]
}

// 联系对话框
const showContactModal = ref(false)
const selectedItem = ref<FleaItem | null>(null)

// 编辑状态
const editingItem = ref<FleaItem | null>(null)

// 加载用户认证状态
async function loadAuthStatus() {
  try {
    console.log('🔍 Market页面：获取认证状态...')
    const response = await getAuthStatus()
    
    // 解析响应数据 
    let responseData
    if ((response as any).data?.data) {
      responseData = (response as any).data
    } else if ((response as any).data) {
      responseData = (response as any).data
    } else {
      responseData = response
    }
    
    if (responseData && responseData.code === 200) {
      authStatus.value = responseData.data
      console.log('✅ Market页面：认证状态数据加载成功:', authStatus.value)
    } else {
      console.warn('⚠️ Market页面：认证状态响应格式异常:', responseData)
      authStatus.value = {
        isStudent: false,
        isBlueCard: false
      } as AuthStatus
    }
  } catch (error: any) {
    console.error('❌ Market页面：获取认证状态失败:', error)
    // 设置默认的认证状态，不影响页面正常显示
    authStatus.value = {
      isStudent: false,
      isBlueCard: false
    } as AuthStatus
  }
}

// 检查发布权限
function checkPublishPermission(): boolean {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return false
  }
  
  if (!isAuthenticated.value) {
    ElMessage.warning('请先完成学生认证后再发布商品')
    return false
  }
  
  return true
}

// 处理发布按钮点击
async function handlePublishClick() {
  if (isGuest.value) {
    // 游客用户，显示登录提示
    const success = await requireAuth('发布商品')
    if (!success) return
  }
  
  // 已登录用户，检查认证状态
  if (checkPublishPermission()) {
    showPublishDialog.value = true
  }
}

// 加载商品列表
async function loadMarketItems() {
  try {
    loading.value = true
    const response = await getFleaItemList({
      current: currentPage.value,
      size: pageSize.value,
      category: selectedCategory.value || undefined,
      keyword: searchKeyword.value || undefined,
      condition: selectedCondition.value || undefined,
      sortBy: sortBy.value
    })
    
    const rawItems = response.data.content || []
    
    // 处理图片字段 - 从字符串转换为数组
    marketItems.value = rawItems.map((item: any) => ({
      ...item,
      images: processImageField(item.images),
      tags: processTagsField(item.tags),
      deliveryMethod: processDeliveryMethodField(item.deliveryMethod)
    }))
    
    total.value = response.data.totalElements || 0
  } catch (error) {
    console.error('加载商品列表失败:', error)
    ElMessage.error('加载商品列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索处理
function handleSearch() {
  currentPage.value = 1
  loadMarketItems()
}

// 监听分页变化
watch(currentPage, () => {
  loadMarketItems()
})

watch(pageSize, () => {
  currentPage.value = 1
  loadMarketItems()
})

// 处理单个文件上传 - 改为base64编码
async function uploadSingleFile(file: any): Promise<string> {
  if (!file.raw) {
    return file.url || ''
  }
  
  try {
    return new Promise((resolve) => {
      const reader = new FileReader()
      reader.onload = (e) => {
        const base64 = e.target?.result as string
        resolve(base64)
      }
      reader.onerror = () => {
        resolve('')
      }
      reader.readAsDataURL(file.raw)
    })
  } catch (error) {
    console.error('图片处理失败:', error)
    return ''
  }
}

// 图片上传处理
async function handleImageChange() {
  const files = publishForm.value.fileList
  const uploadPromises = files.map(uploadSingleFile)
  
  const uploadedUrls = await Promise.all(uploadPromises)
  const validUrls = uploadedUrls.filter((url: string) => url)
  
  publishForm.value.images = validUrls
}

// 提交发布
async function submitPublish() {
  if (!publishFormRef.value) return
  
  try {
    const valid = await publishFormRef.value.validate()
    if (!valid) return
    
    publishing.value = true
    
    // 上传图片
    await handleImageChange()
    
    const data = {
      title: publishForm.value.title,
      description: publishForm.value.description,
      category: publishForm.value.category || '',
      condition: publishForm.value.condition || '',
      originalPrice: publishForm.value.originalPrice ? Math.round(publishForm.value.originalPrice * 100) : 0,
      currentPrice: publishForm.value.currentPrice ? Math.round(publishForm.value.currentPrice * 100) : 0,
      location: publishForm.value.location || '',
      contactInfo: publishForm.value.contactInfo,
      deliveryMethod: publishForm.value.deliveryMethod.length > 0 ? publishForm.value.deliveryMethod : ['面交'],
      isNegotiable: publishForm.value.isNegotiable || false,
      images: publishForm.value.images || []
    }
    
    if (editingItem.value) {
      await updateFleaItem({ ...data, id: editingItem.value.id } as FleaItem)
      ElMessage.success('更新成功')
    } else {
      await publishFleaItem(data)
      ElMessage.success('发布成功')
    }
    
    showPublishDialog.value = false
    resetPublishForm()
    loadMarketItems()
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败')
  } finally {
    publishing.value = false
  }
}

// 重置发布表单
function resetPublishForm() {
  publishForm.value = {
    title: '',
    description: '',
    category: '',
    condition: '',
    originalPrice: 0,
    currentPrice: 0,
    location: '',
    contactInfo: '',
    deliveryMethod: [],
    isNegotiable: false,
    images: [],
    fileList: []
  }
  editingItem.value = null
  publishFormRef.value?.clearValidate()
}

// 显示联系对话框
function showContactDialog(item: FleaItem) {
  selectedItem.value = item
  showContactModal.value = true
}

// 复制联系方式
function copyContact() {
  if (selectedItem.value?.contactInfo) {
    navigator.clipboard.writeText(selectedItem.value.contactInfo)
    ElMessage.success('联系方式已复制到剪贴板')
  }
}

// 编辑商品
function editItem(item: FleaItem) {
  editingItem.value = item
  publishForm.value = {
    title: item.title,
    description: item.description,
    category: item.category,
    condition: item.condition,
    originalPrice: item.originalPrice / 100,
    currentPrice: item.currentPrice / 100,
    location: item.location,
    contactInfo: item.contactInfo,
    deliveryMethod: item.deliveryMethod || [],
    isNegotiable: item.isNegotiable,
    images: item.images || [],
    fileList: (item.images || []).map((url, index) => ({
      name: `image-${index}`,
      url: getImageUrl(url)
    }))
  }
  showPublishDialog.value = true
}

// 删除商品
async function deleteItem(id: number) {
  try {
    await ElMessageBox.confirm('确定要删除这个商品吗？', '确认删除', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteFleaItem(id)
    ElMessage.success('删除成功')
    loadMarketItems()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 工具函数 - 简化图片URL处理
function getImageUrl(imageUrl: string): string {
  if (!imageUrl) return ''
  
  // 如果是base64图片，直接返回
  if (imageUrl.startsWith('data:image/')) {
    return imageUrl
  }
  
  // 如果是完整URL，直接返回
  if (imageUrl.startsWith('http://') || imageUrl.startsWith('https://')) {
    return imageUrl
  }
  
  // 其他情况使用占位图
  return 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjE1MCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMTAwJSIgaGVpZ2h0PSIxMDAlIiBmaWxsPSIjZGRkIi8+PHRleHQgeD0iNTAlIiB5PSI1MCUiIGZvbnQtZmFtaWx5PSJBcmlhbCIgZm9udC1zaXplPSIxNCIgZmlsbD0iIzk5OSIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZHk9Ii4zZW0iPuaaguaXoOWbvueJhzwvdGV4dD48L3N2Zz4='
}

// 处理图片字段 - 从字符串或数组转换为字符串数组
function processImageField(images: any): string[] {
  if (!images) {
    return []
  }
  
  // 如果已经是数组，直接返回（过滤空值）
  if (Array.isArray(images)) {
    return images.filter(img => !!img && img.length > 0)
  }
  
  // 如果是字符串
  if (typeof images === 'string') {
    // 如果是空字符串，返回空数组
    if (!images.trim()) {
      return []
    }
    
    // 如果是单个 Base64 图片，直接返回
    if (images.startsWith('data:image/')) {
      return [images]
    }
    
    // 对于多个图片，使用正则表达式来分割，保持 Base64 数据完整
    const base64Regex = /data:image\/[^;]+;base64,[A-Za-z0-9+/=]+/g
    const matches = images.match(base64Regex)
    
    if (matches && matches.length > 0) {
      return matches
    }
    
    // 如果没有 Base64 数据，按逗号分割处理普通URL
    return images
      .split(',')
      .map(img => img.trim())
      .filter(img => !!img && img.length > 0)
  }
  
  return []
}

// 处理标签字段
function processTagsField(tags: any): string[] {
  if (Array.isArray(tags)) {
    return tags
  }
  if (tags && typeof tags === 'string') {
    return tags.split(',').map((tag: string) => tag.trim()).filter(Boolean)
  }
  return []
}

// 处理交易方式字段
function processDeliveryMethodField(deliveryMethod: any): string[] {
  if (Array.isArray(deliveryMethod)) {
    return deliveryMethod
  }
  if (deliveryMethod && typeof deliveryMethod === 'string') {
    return deliveryMethod.split(',').map((method: string) => method.trim()).filter(Boolean)
  }
  return ['面交']
}

function getStatusType(status: number) {
  switch (status) {
    case 0: return 'info'
    case 1: return 'success'
    case 2: return 'warning'
    case 3: return 'danger'
    default: return 'info'
  }
}

function getStatusText(status: number) {
  switch (status) {
    case 0: return '已下架'
    case 1: return '在售'
    case 2: return '已预定'
    case 3: return '已售出'
    default: return '未知'
  }
}

function formatTime(time: string) {
  return new Date(time).toLocaleDateString()
}

function handleImageError(event: Event) {
  const target = event.target as HTMLImageElement
  // 避免无限循环，只在不是占位图时才设置占位图
  if (!target.src.includes('data:image/svg')) {
    target.src = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjE1MCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMTAwJSIgaGVpZ2h0PSIxMDAlIiBmaWxsPSIjZGRkIi8+PHRleHQgeD0iNTAlIiB5PSI1MCUiIGZvbnQtZmFtaWx5PSJBcmlhbCIgZm9udC1zaXplPSIxNCIgZmlsbD0iIzk5OSIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZHk9Ii4zZW0iPuaaguaXoOWbvueJhzwvdGV4dD48L3N2Zz4='
  }
}

// 生命周期
onMounted(() => {
  loadAuthStatus()
  loadMarketItems()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.market {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 0;

  // 页面头部样式
  .market-header {
    background: rgba(255, 255, 255, 0.95);
    backdrop-filter: blur(10px);
    padding: 2rem 0;
    margin-bottom: 2rem;
    border-bottom: 1px solid rgba(255, 255, 255, 0.2);
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);

    .header-content {
      max-width: 1200px;
      margin: 0 auto;
      padding: 0 1rem;
      display: flex;
      justify-content: space-between;
      align-items: center;
      flex-wrap: wrap;
      gap: 1rem;

      @media (max-width: 768px) {
        flex-direction: column;
        text-align: center;
      }
    }

    .header-left {
      .page-title {
        font-size: 2.5rem;
        font-weight: 700;
        color: #2c3e50;
        margin: 0 0 0.5rem 0;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        background-clip: text;
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;

        @media (max-width: 768px) {
          font-size: 2rem;
        }
      }

      .page-subtitle {
        font-size: 1.1rem;
        color: #6b7280;
        margin: 0;
        font-weight: 400;
      }
    }

    .header-actions {
      display: flex;
      gap: 1rem;
      align-items: center;

      .publish-btn {
        padding: 0.75rem 2rem;
        border-radius: 25px;
        font-weight: 600;
        box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
        transition: all 0.3s ease;

        &:hover {
          transform: translateY(-2px);
          box-shadow: 0 6px 25px rgba(0, 0, 0, 0.25);
        }
        
        &.guest-btn {
          background: var(--el-color-info) !important;
          border-color: var(--el-color-info) !important;
          opacity: 0.8;
          
          &:hover {
            background: var(--el-color-info-light-3) !important;
            border-color: var(--el-color-info-light-3) !important;
            opacity: 1;
          }
        }
      }

      @media (max-width: 768px) {
        width: 100%;
        justify-content: center;
      }
    }
  }

  // 筛选区域样式
  .market-filters {
    max-width: 1200px;
    margin: 0 auto 2rem auto;
    padding: 0 1rem;

    .filters-container {
      background: rgba(255, 255, 255, 0.9);
      backdrop-filter: blur(10px);
      border-radius: 20px;
      padding: 1.5rem;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
    }

    .search-section {
      display: flex;
      gap: 1rem;
      margin-bottom: 1rem;
      align-items: center;

      .search-input {
        flex: 1;
        
        :deep(.el-input__inner) {
          border-radius: 25px;
          padding: 0 20px;
          border: 2px solid transparent;
          background: #f8fafc;
          transition: all 0.3s ease;

          &:focus {
            border-color: #667eea;
            background: white;
            box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
          }
        }
      }

      .search-btn {
        border-radius: 25px;
        padding: 0 2rem;
      }

      @media (max-width: 768px) {
        flex-direction: column;

        .search-input {
          width: 100%;
        }

        .search-btn {
          width: 100%;
        }
      }
    }

    .filter-section {
      display: flex;
      gap: 1rem;
      flex-wrap: wrap;

      .filter-select {
        min-width: 160px;

        :deep(.el-select__wrapper) {
          border-radius: 20px;
          border: 2px solid transparent;
          background: #f8fafc;
          transition: all 0.3s ease;

          &:hover, &.is-focused {
            border-color: #667eea;
            background: white;
            box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
          }
        }
      }

      @media (max-width: 768px) {
        .filter-select {
          flex: 1;
          min-width: calc(50% - 0.5rem);
        }
      }
    }
  }

  // 内容区域
  .market-content {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 1rem;

    .empty-state {
      text-align: center;
      padding: 4rem 2rem;
      background: rgba(255, 255, 255, 0.9);
      border-radius: 20px;
      backdrop-filter: blur(10px);
    }

    .market-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
      gap: 2rem;
      padding: 1rem 0;

      @media (max-width: 768px) {
        grid-template-columns: 1fr;
        gap: 1rem;
      }
    }
  }

  // 商品卡片样式
  .market-card {
    background: white;
    border-radius: 20px;
    overflow: hidden;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
    transition: all 0.3s ease;
    border: 1px solid rgba(255, 255, 255, 0.2);

    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 8px 40px rgba(0, 0, 0, 0.12);
    }

    .card-image {
      position: relative;
      height: 220px;
      overflow: hidden;

      .el-carousel {
        height: 100%;

        :deep(.el-carousel__item) {
          display: flex;
          align-items: center;
          justify-content: center;
          background: #f8fafc;

          img {
            width: 100%;
            height: 100%;
            object-fit: cover;
            transition: transform 0.3s ease;

            &:hover {
              transform: scale(1.05);
            }
          }
        }

        :deep(.el-carousel__indicators--outside) {
          margin-top: 10px;
        }

        :deep(.el-carousel__arrow) {
          background: rgba(255, 255, 255, 0.8);
          border: none;
          color: #333;
        }
      }

      .no-image {
        height: 100%;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
        color: #94a3b8;
        font-size: 0.9rem;

        .el-icon {
          margin-bottom: 0.5rem;
        }
      }

      .status-badge {
        position: absolute;
        top: 1rem;
        right: 1rem;
        z-index: 2;
      }
    }

    .card-content {
      padding: 1.5rem;

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        margin-bottom: 1rem;

        .item-title {
          font-size: 1.25rem;
          font-weight: 600;
          color: #1f2937;
          margin: 0;
          flex: 1;
          line-height: 1.4;
          display: -webkit-box;
          -webkit-line-clamp: 2;
          line-clamp: 2;
          -webkit-box-orient: vertical;
          overflow: hidden;
        }

        .item-category {
          margin-left: 1rem;
          flex-shrink: 0;
        }
      }

      .item-description {
        color: #6b7280;
        font-size: 0.95rem;
        line-height: 1.5;
        margin-bottom: 1rem;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }

      .price-section {
        margin-bottom: 1rem;

        .price-main {
          display: flex;
          align-items: baseline;
          gap: 0.5rem;
          margin-bottom: 0.5rem;

          .current-price {
            font-size: 1.5rem;
            font-weight: 700;
            color: #dc2626;
          }

          .original-price {
            font-size: 0.9rem;
            color: #9ca3af;
            text-decoration: line-through;
          }
        }

        .price-tags {
          display: flex;
          gap: 0.5rem;
          flex-wrap: wrap;
        }
      }

      .item-meta {
        display: flex;
        flex-direction: column;
        gap: 0.5rem;
        margin-bottom: 1rem;
        font-size: 0.9rem;
        color: #6b7280;

        .meta-item {
          display: flex;
          align-items: center;
          gap: 0.5rem;

          .el-icon {
            font-size: 1rem;
          }
        }
      }

      .seller-section {
        border-top: 1px solid #f3f4f6;
        padding-top: 1rem;

        .seller-info {
          display: flex;
          align-items: center;
          gap: 0.75rem;

          .seller-details {
            flex: 1;

            .seller-name {
              font-weight: 600;
              color: #374151;
              display: block;
              font-size: 0.95rem;
            }

            .seller-phone {
              font-size: 0.85rem;
              color: #9ca3af;
            }
          }
        }
      }
    }

    .card-actions {
      padding: 1rem 1.5rem;
      border-top: 1px solid #f3f4f6;
      background: #f8fafc;
      display: flex;
      gap: 0.5rem;
      align-items: center;
      flex-wrap: wrap;

      .contact-btn {
        flex: 1;
        border-radius: 10px;
        font-weight: 600;
      }

      .edit-btn, .delete-btn {
        border-radius: 8px;
      }

      .unavailable-text {
        flex: 1;
        text-align: center;
        color: #9ca3af;
        font-weight: 500;
      }
    }
  }

  // 分页样式
  .pagination-container {
    max-width: 1200px;
    margin: 2rem auto 0 auto;
    padding: 0 1rem;
    display: flex;
    justify-content: center;

    :deep(.el-pagination) {
      background: rgba(255, 255, 255, 0.9);
      backdrop-filter: blur(10px);
      padding: 1rem;
      border-radius: 15px;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
    }
  }
}
</style>