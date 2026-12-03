<template>
  <div class="express">
    <h2>快递代拿</h2>
    
    <!-- 认证状态提示 -->
    <div v-if="userStore.userInfo && !isStudentVerified" class="auth-warning">
      <el-alert
        title="学生身份认证提醒"
        type="warning"
        show-icon
        :closable="false"
      >
        <template #default>
          请完成学生身份认证后才能发布需求和接单。<el-link type="primary" @click="$router.push('/profile')">去认证</el-link>
        </template>
      </el-alert>
    </div>
    
    <div class="express-actions">
      <el-button 
        type="primary" 
        @click="handlePublishClick"
        :class="{ 'guest-btn': isGuest }"
      >
        {{ isGuest ? '登录后发布需求' : '发布代拿需求' }}
      </el-button>
      <el-button @click="showReceive = true">接单</el-button>
      <el-select v-model="filterStatus" placeholder="筛选订单" style="width:120px">
        <el-option label="全部" value="all" />
        <el-option label="待接单" value="pending" />
        <el-option label="已接单" value="received" />
      </el-select>
    </div>
    <div class="express-list" v-loading="loading">
      <div v-if="orders.length === 0 && !loading" class="empty-state">
        <p>暂无快递代拿订单</p>
      </div>
      <div v-for="(item, idx) in filteredOrders" :key="idx" class="express-item">
        <div class="express-info">
          <span class="express-type">类型：{{ item.type || '快递代拿' }}</span>
          <span class="express-code">取件码：{{ item.code || '无' }}</span>
          <span class="express-status" :class="getStatusClass(item.status)">{{ getStatusText(item.status) }}</span>
        </div>
        <div class="express-contact">联系方式：{{ item.contact }}</div>
        <div class="express-note">备注：{{ item.note || '无' }}</div>
        <div v-if="isReceived(item.status) && item.receiver" class="express-receiver">
          <span>接单人：{{ item.receiver.name }}</span>
          <span>联系方式：{{ item.receiver.contact }}</span>
        </div>
        <el-button size="small" type="success" @click="openDetail(idx)">详情</el-button>
        <el-button v-if="isPending(item.status)" size="small" type="primary" @click="receiveOrder(idx)">接单</el-button>
      </div>
    </div>
    <!-- 发布需求弹窗 -->
    <el-dialog v-model="showPublish" title="发布代拿需求" width="350px">
      <el-form :model="publishForm" label-width="80px">
        <el-form-item label="快递类型">
          <el-input v-model="publishForm.type" placeholder="如：顺丰/京东" />
        </el-form-item>
        <el-form-item label="取件码">
          <el-input v-model="publishForm.code" />
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="publishForm.contact" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="publishForm.note" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPublish = false">取消</el-button>
        <el-button type="primary" @click="submitPublish">发布</el-button>
      </template>
    </el-dialog>
    <!-- 接单弹窗（录入接单人信息） -->
    <el-dialog v-model="showReceive" title="接单信息" width="350px">
      <el-form :model="receiverForm" label-width="80px">
        <el-form-item label="姓名">
          <el-input v-model="receiverForm.name" />
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="receiverForm.contact" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReceive = false">取消</el-button>
        <el-button type="primary" @click="confirmReceive">确认接单</el-button>
      </template>
    </el-dialog>
    <!-- 订单详情弹窗 -->
    <el-dialog v-model="showDetail" title="订单详情" width="350px">
      <div v-if="detailOrder">
        <div>快递类型：{{ detailOrder.type || '快递代拿' }}</div>
        <div>取件码：{{ detailOrder.code || '无' }}</div>
        <div>联系方式：{{ detailOrder.contact }}</div>
        <div>备注：{{ detailOrder.note || '无' }}</div>
        <div>状态：{{ getStatusText(detailOrder.status) }}</div>
        <div v-if="isReceived(detailOrder.status) && detailOrder.receiver">
          <div>接单人：{{ detailOrder.receiver.name }}</div>
          <div>联系方式：{{ detailOrder.receiver.contact }}</div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showDetail = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { 
  getExpressOrderList, 
  publishExpressOrder, 
  takeExpressOrder,
  getExpressOrderById,
  type ExpressOrder 
} from '@/api/express'
import { getAuthStatus, type AuthStatus } from '@/api/user'
import { useAuth } from '@/composables/useAuth'

const userStore = useUserStore()
const { isGuest, requireAuth, checkAuthStatus } = useAuth()

// 认证状态
const authStatus = ref<AuthStatus | null>(null)

// 计算用户是否已完成学生认证（使用最新的认证状态）
const isStudentVerified = computed(() => {
  // 优先使用 authStatus 的数据（更准确）
  if (authStatus.value !== null) {
    return authStatus.value.isStudent === true
  }
  // 降级使用 userStore 中的数据
  return userStore.userInfo?.isStudentVerified === true
})

// 调整接口类型以兼容现有模板
interface DisplayExpressOrder {
  id: number | string;
  // 前端显示字段（从ExpressOrder映射而来）
  type?: string;
  code?: string;
  note?: string;
  receiver?: { name: string; contact: string };
  // 通用字段
  contact: string;
  status: number | string;
}

const orders = ref<DisplayExpressOrder[]>([])
const showPublish = ref(false)
const showReceive = ref(false)
const showDetail = ref(false)
const publishForm = ref({ 
  type: '', 
  code: '', 
  contact: '', 
  note: '',
  pickupLocation: '',
  deliveryLocation: '',
  reward: 0
})
const receiverForm = ref<{ name: string; contact: string; orderId?: number }>({ 
  name: '', 
  contact: '', 
  orderId: undefined 
})
const detailOrder = ref<DisplayExpressOrder | null>(null)
const filterStatus = ref('all')
const loading = ref(false)

// 加载用户认证状态
async function loadAuthStatus() {
  try {
    console.log('🔍 Express页面：获取认证状态...')
    const authStatusData = await checkAuthStatus()
    
    if (authStatusData) {
      authStatus.value = authStatusData
      console.log('✅ Express页面：认证状态数据加载成功:', authStatus.value)
    } else {
      console.warn('⚠️ Express页面：认证状态响应格式异常:', authStatusData)
      authStatus.value = {
        isStudent: false,
        isBlueCard: false
      } as AuthStatus
    }
  } catch (error: any) {
    console.error('❌ Express页面：获取认证状态失败:', error)
    // 设置默认的认证状态，不影响页面正常显示
    authStatus.value = {
      isStudent: false,
      isBlueCard: false
    } as AuthStatus
  }
}

// 状态辅助函数
function getStatusText(status: number | string): string {
  if (typeof status === 'string') {
    return status === 'pending' || status === '待接取' ? '待接单' : '已接单'
  }
  // 数字状态：0-待接单 1-已接单 2-已完成 3-已取消
  switch (status) {
    case 0: return '待接单'
    case 1: return '已接单'
    case 2: return '已完成'
    case 3: return '已取消'
    default: return '未知'
  }
}

function getStatusClass(status: number | string): string {
  if (typeof status === 'string') {
    return status === 'pending' || status === '待接取' ? 'pending' : 'received'
  }
  return status === 0 ? 'pending' : 'received'
}

function isReceived(status: number | string): boolean {
  if (typeof status === 'string') {
    return status === 'received' || status === '已接取'
  }
  return status === 1
}

function isPending(status: number | string): boolean {
  if (typeof status === 'string') {
    return status === 'pending' || status === '待接取'
  }
  return status === 0
}

// 将API数据转换为显示格式
function transformExpressOrder(apiOrder: any): DisplayExpressOrder {
  console.log('🔄 转换订单数据:', apiOrder)
  
  try {
    // 解析remark字段获取快递信息
    const remarkParts = apiOrder.remark?.split(' - ') || []
    const expressCompany = remarkParts[0] || '未知快递'
    const trackingNumber = remarkParts[1] || '无快递号'
    const note = remarkParts[2] || ''
    
    const transformed = {
      id: apiOrder.id,
      type: expressCompany, // 使用remark中解析的快递公司
      code: trackingNumber, // 使用remark中解析的快递号
      contact: apiOrder.contact || '无联系方式',
      note: note || '无备注',
      status: apiOrder.status ?? 0,
      receiver: apiOrder.takerId ? {
        name: '接单用户', // 后端实体没有takerName字段
        contact: '联系接单人'
      } : undefined
    }
    
    console.log('✅ 转换结果:', transformed)
    return transformed
  } catch (error) {
    console.error('❌ 转换订单数据失败:', error, '原始数据:', apiOrder)
    // 返回一个安全的默认值
    return {
      id: apiOrder.id || Date.now(),
      type: '快递代拿',
      code: '无',
      contact: '联系信息缺失',
      note: '数据转换失败',
      status: 0
    }
  }
}

async function fetchOrders() {
  try {
    loading.value = true
    console.log('🔍 开始获取快递订单列表...')
    
    // 使用分页接口获取所有订单
    const response = await getExpressOrderList({
      current: 1,
      size: 50 // 获取50条记录应该够用
    })
    
    console.log('📦 API返回的快递数据:', response)
    console.log('📦 详细响应结构:', {
      responseType: typeof response,
      hasData: !!response.data,
      dataType: typeof response.data,
      dataValue: response.data,
      isDataArray: Array.isArray(response.data),
      dataKeys: response.data ? Object.keys(response.data) : []
    })
    
    let apiOrders: ExpressOrder[] = []
    
    // 解析分页响应 - Result<Page<ExpressOrder>>格式
    // 后端返回: {code: 200, message: "success", data: {content: [...], totalElements: N, ...}}
    if (response.data && typeof response.data === 'object') {
      const responseData = response.data as any
      if (responseData.data && responseData.data.content && Array.isArray(responseData.data.content)) {
        console.log('📋 发现Spring Boot Page格式: data.data.content')
        apiOrders = responseData.data.content
      } else if (responseData.data && Array.isArray(responseData.data)) {
        console.log('📋 发现嵌套data数组字段')
        apiOrders = responseData.data
      } else if (Array.isArray(responseData.content)) {
        console.log('📋 发现直接content字段（Page格式）')
        apiOrders = responseData.content
      } else if (Array.isArray(responseData)) {
        console.log('📋 响应data直接是数组')
        apiOrders = responseData
      } else {
        console.log('📦 尝试直接使用response.data，作为单个对象处理')
        apiOrders = [responseData]
      }
    } else if (Array.isArray(response.data)) {
      console.log('📋 响应直接是数组')
      apiOrders = response.data
    } else {
      console.log('❓ 未识别的数据格式，使用空数组')
      console.log('完整响应对象:', JSON.stringify(response, null, 2))
      apiOrders = []
    }
    
    console.log('🔢 解析到的原始订单数量:', apiOrders.length)
    console.log('📝 原始订单数据示例:', apiOrders.slice(0, 2))
    
    // 转换为显示格式
    orders.value = apiOrders.map(transformExpressOrder)
    
    // 按发布时间排序，最新的在最上面
    orders.value.sort((a, b) => {
      // 假设后端返回的订单已经按ID排序，ID越大越新
      const idA = Number(a.id)
      const idB = Number(b.id)
      return idB - idA // 降序排列，大的在前
    })
    
    console.log('✅ 转换并排序后的订单数据:', orders.value)
    console.log('📊 最终显示的订单数量:', orders.value.length)
    
  } catch (error: any) {
    console.error('❌ 获取快递订单失败:', error)
    ElMessage.error(`获取订单列表失败: ${error?.message || '网络错误'}`)
    orders.value = []
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  // 同时加载认证状态和订单列表
  await Promise.all([
    loadAuthStatus(),
    fetchOrders()
  ])
})

// 处理发布需求按钮点击
async function handlePublishClick() {
  if (isGuest.value) {
    // 游客用户，提示登录
    const success = await requireAuth('发布代拿需求')
    if (!success) return
  } else {
    if (!userStore.userInfo?.id) {
      ElMessage.error('请先登录')
      return
    }
    
    if (!isStudentVerified.value) {
      ElMessage.error('请先完成学生身份认证后再发布需求')
      return
    }
  }
  
  showPublish.value = true
}

async function submitPublish() {
  if (!publishForm.value.type || !publishForm.value.code || !publishForm.value.contact) {
    ElMessage.warning('请填写完整信息')
    return
  }
  
  if (!userStore.userInfo?.id) {
    ElMessage.error('请先登录')
    return
  }
  
  // 检查用户是否已认证学生身份
  if (!isStudentVerified.value) {
    ElMessage.error('请先完成学生身份认证后再发布需求')
    return
  }
  
  try {
    loading.value = true
    console.log('📤 发布快递代拿需求...')
    
    // 根据后端ExpressOrder实体字段构造数据，使用用户实名
    const publishData = {
      pickupAddress: publishForm.value.pickupLocation || '校内快递站',
      deliveryAddress: publishForm.value.deliveryLocation || '宿舍',
      contact: `${userStore.userInfo.nickname} ${publishForm.value.contact}`, // 使用昵称+联系方式
      remark: `${publishForm.value.type} - ${publishForm.value.code} - ${publishForm.value.note || '无备注'}`,
      status: 0, // 待接单
      publisherId: Number(userStore.userInfo.id)
    }
    
    console.log('📝 发送的数据:', publishData)
    
    const response = await publishExpressOrder(publishData)
    console.log('✅ 发布成功:', response)
    
    ElMessage.success('发布成功')
    showPublish.value = false
    publishForm.value = { 
      type: '', 
      code: '', 
      contact: '', 
      note: '',
      pickupLocation: '',
      deliveryLocation: '',
      reward: 0
    }
    
    // 刷新订单列表
    await fetchOrders()
    
  } catch (error: any) {
    console.error('❌ 发布失败:', error)
    ElMessage.error(`发布失败: ${error?.response?.data?.message || error?.message || '请重试'}`)
  } finally {
    loading.value = false
  }
}

function receiveOrder(idx: number) {
  // 检查用户是否已认证学生身份
  if (!isStudentVerified.value) {
    ElMessage.error('请先完成学生身份认证后才能接单')
    return
  }
  
  const order = orders.value[idx]
  showReceive.value = true
  receiverForm.value = { 
    name: userStore.userInfo?.nickname || userStore.userInfo?.username || '用户', // 使用昵称或用户名
    contact: userStore.userInfo?.phone || '', // 使用用户的手机号
    orderId: Number(order.id)
  }
}
async function confirmReceive() {
  const orderId = receiverForm.value.orderId
  if (!orderId) return
  if (!receiverForm.value.name || !receiverForm.value.contact) {
    ElMessage.warning('请填写接单人信息')
    return
  }
  
  if (!userStore.userInfo?.id) {
    ElMessage.error('请先登录')
    return
  }
  
  // 再次检查用户是否已认证学生身份
  if (!isStudentVerified.value) {
    ElMessage.error('请先完成学生身份认证后才能接单')
    return
  }
  
  try {
    loading.value = true
    console.log('🤝 接单中...', { orderId, takerId: userStore.userInfo.id })
    
    const response = await takeExpressOrder(orderId, Number(userStore.userInfo.id))
    console.log('✅ 接单成功:', response)
    
    ElMessage.success('接单成功，请及时联系需求方！')
    showReceive.value = false
    receiverForm.value = { name: '', contact: '', orderId: undefined }
    
    // 刷新订单列表
    await fetchOrders()
    
  } catch (error) {
    console.error('❌ 接单失败:', error)
    ElMessage.error('接单失败，请重试')
  } finally {
    loading.value = false
  }
}

async function openDetail(idx: number) {
  const order = orders.value[idx]
  try {
    console.log('📋 获取订单详情...', order.id)
    const response = await getExpressOrderById(Number(order.id))
    
    let detailData: ExpressOrder
    if ((response as any).data?.data) {
      detailData = (response as any).data.data
    } else {
      detailData = (response as any).data
    }
    
    detailOrder.value = transformExpressOrder(detailData)
    showDetail.value = true
    
  } catch (error) {
    console.error('❌ 获取详情失败:', error)
    // 降级使用列表中的数据
    detailOrder.value = order
    showDetail.value = true
  }
}

const filteredOrders = computed(() => {
  if (filterStatus.value === 'all') {
    return orders.value
  }
  if (filterStatus.value === 'pending') {
    return orders.value.filter(order => isPending(order.status))
  }
  if (filterStatus.value === 'received') {
    return orders.value.filter(order => isReceived(order.status))
  }
  return orders.value
})

</script>

<style scoped>
.express {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.auth-warning {
  margin-bottom: 20px;
}

.auth-warning .el-alert {
  border-radius: 8px;
}

.express-actions {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  align-items: center;
}

.express-list {
  min-height: 200px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #999;
  font-size: 16px;
}

.express-item {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
  transition: box-shadow 0.2s;
}

.express-item:hover {
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
}

.express-info {
  display: flex;
  gap: 16px;
  margin-bottom: 8px;
  align-items: center;
  flex-wrap: wrap;
}

.express-type, .express-code {
  font-weight: 500;
  color: #303133;
}

.express-status {
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.express-status.pending {
  background: #e1f3d8;
  color: #67c23a;
}

.express-status.received {
  background: #ecf5ff;
  color: #409eff;
}

.express-contact, .express-note {
  color: #606266;
  margin-bottom: 6px;
  font-size: 14px;
}

.express-receiver {
  background: #f0f9ff;
  padding: 8px 12px;
  border-radius: 6px;
  margin: 8px 0;
  font-size: 14px;
}

.express-receiver span {
  margin-right: 16px;
  color: #1890ff;
}

.express-item .el-button {
  margin-top: 12px;
  margin-right: 8px;
}

h2 {
  color: #303133;
  margin-bottom: 24px;
  text-align: center;
}

.el-dialog .el-form-item {
  margin-bottom: 18px;
}

@media (max-width: 768px) {
  .express {
    padding: 16px;
  }
  
  .express-actions {
    flex-direction: column;
    align-items: stretch;
  }
  
  .express-actions .el-select {
    width: 100% !important;
  }
  
  .express-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 6px;
  }
  
  /* 游客发布按钮样式 */
  .guest-btn {
    background: var(--el-color-info) !important;
    border-color: var(--el-color-info) !important;
    opacity: 0.8;
  }

  .guest-btn:hover {
    background: var(--el-color-info-light-3) !important;
    border-color: var(--el-color-info-light-3) !important;
    opacity: 1;
  }
  
  .express-receiver span {
    display: block;
    margin-bottom: 4px;
  }
}
</style>
