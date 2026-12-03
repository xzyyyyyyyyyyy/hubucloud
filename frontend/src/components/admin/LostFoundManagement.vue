<template>
  <div class="lost-found-management">
    <el-card>
      <template #header>
        <div class="admin-header">
          <span>失物招领管理</span>
          <div>
            <el-button type="primary" @click="loadAdminData">刷新数据</el-button>
            <el-button type="success" @click="exportData">导出数据</el-button>
          </div>
        </div>
      </template>
      
      <!-- 搜索和筛选 -->
      <div class="admin-filters">
        <el-row :gutter="16">
          <el-col :span="6">
            <el-input 
              v-model="adminSearch.keyword" 
              placeholder="搜索物品名称、描述" 
              @keyup.enter="searchAdminData"
              clearable
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </el-col>
          <el-col :span="4">
            <el-select v-model="adminSearch.type" placeholder="类型筛选" clearable>
              <el-option label="全部" value="" />
              <el-option label="人找物" value="1" />
              <el-option label="物找人" value="2" />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-select v-model="adminSearch.status" placeholder="状态筛选" clearable>
              <el-option label="全部" value="" />
              <el-option label="待认领" value="0" />
              <el-option label="已认领" value="1" />
              <el-option label="已归还" value="2" />
              <el-option label="已关闭" value="3" />
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-select v-model="adminSearch.category" placeholder="分类筛选" clearable>
              <el-option label="全部" value="" />
              <el-option label="证件" value="证件" />
              <el-option label="电子产品" value="电子产品" />
              <el-option label="生活用品" value="生活用品" />
              <el-option label="书籍" value="书籍" />
              <el-option label="其他" value="其他" />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-button type="primary" @click="searchAdminData">搜索</el-button>
            <el-button @click="resetAdminSearch">重置</el-button>
          </el-col>
        </el-row>
      </div>

      <!-- 数据表格 -->
      <el-table 
        v-loading="adminLoading"
        :data="adminLostFoundList" 
        style="width: 100%; margin-top: 20px;"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="itemName" label="物品名称" min-width="120" />
        <el-table-column prop="type" label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.type === 1 ? 'warning' : 'success'">
              {{ row.type === 1 ? '人找物' : '物找人' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publisherName" label="发布者" width="100" />
        <el-table-column prop="contactInfo" label="联系方式" width="120" />
        <el-table-column prop="publishTime" label="发布时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.publishTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="isUrgent" label="紧急" width="60">
          <template #default="{ row }">
            <el-tag v-if="row.isUrgent" type="danger" size="small">紧急</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">查看</el-button>
            <el-button 
              size="small" 
              type="primary" 
              @click="editItem(row)"
            >
              编辑
            </el-button>
            <el-popconfirm
              title="确定要删除这条记录吗？"
              @confirm="deleteItem(row.id)"
            >
              <template #reference>
                <el-button size="small" type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="admin-pagination">
        <el-pagination
          v-model:current-page="adminPage.current"
          v-model:page-size="adminPage.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="adminPage.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleAdminSizeChange"
          @current-change="handleAdminCurrentChange"
        />
      </div>

      <!-- 批量操作 -->
      <div class="admin-batch-actions" v-if="selectedItems.length > 0">
        <el-alert
          :title="`已选择 ${selectedItems.length} 项`"
          type="info"
          show-icon
          :closable="false"
        />
        <div style="margin-top: 10px;">
          <el-button type="warning" @click="batchUpdateStatus(1)">批量标记为已认领</el-button>
          <el-button type="success" @click="batchUpdateStatus(2)">批量标记为已归还</el-button>
          <el-button type="info" @click="batchUpdateStatus(3)">批量关闭</el-button>
          <el-button type="danger" @click="batchDelete">批量删除</el-button>
        </div>
      </div>
    </el-card>

    <!-- 详情查看对话框 -->
    <el-dialog v-model="detailDialogVisible" title="失物招领详情" width="600px">
      <div v-if="currentItem" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="物品名称">{{ currentItem.itemName }}</el-descriptions-item>
          <el-descriptions-item label="类型">
            {{ currentItem.type === 1 ? '人找物' : '物找人' }}
          </el-descriptions-item>
          <el-descriptions-item label="分类">{{ currentItem.category }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusTagType(currentItem.status)">
              {{ getStatusText(currentItem.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="发布者">{{ currentItem.publisherName }}</el-descriptions-item>
          <el-descriptions-item label="联系方式">{{ currentItem.contactInfo }}</el-descriptions-item>
          <el-descriptions-item label="地点">
            {{ currentItem.lostLocation || currentItem.foundLocation }}
          </el-descriptions-item>
          <el-descriptions-item label="时间">
            {{ currentItem.lostTime || currentItem.foundTime }}
          </el-descriptions-item>
          <el-descriptions-item label="发布时间" :span="2">
            {{ formatDate(currentItem.publishTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">{{ currentItem.description }}</el-descriptions-item>
        </el-descriptions>
        
        <div v-if="currentItem.imageUrl" style="margin-top: 20px;">
          <h4>物品图片</h4>
          <el-image 
            :src="getImageUrl(currentItem.imageUrl)" 
            style="width: 200px; height: 200px;" 
            fit="cover"
            :preview-src-list="[getImageUrl(currentItem.imageUrl)]"
          />
        </div>
      </div>
    </el-dialog>

    <!-- 编辑对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑失物招领" width="600px">
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="100px">
        <el-form-item label="物品名称" prop="itemName">
          <el-input v-model="editForm.itemName" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="editForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="editForm.category" placeholder="请选择分类">
            <el-option label="证件" value="证件" />
            <el-option label="电子产品" value="电子产品" />
            <el-option label="生活用品" value="生活用品" />
            <el-option label="书籍" value="书籍" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="editForm.type === 1" label="丢失地点">
          <el-input v-model="editForm.lostLocation" />
        </el-form-item>
        <el-form-item v-if="editForm.type === 2" label="拾取地点">
          <el-input v-model="editForm.foundLocation" />
        </el-form-item>
        <el-form-item v-if="editForm.type === 1" label="丢失时间">
          <el-date-picker v-model="editForm.lostTime" type="datetime" placeholder="选择时间" />
        </el-form-item>
        <el-form-item v-if="editForm.type === 2" label="拾取时间">
          <el-date-picker v-model="editForm.foundTime" type="datetime" placeholder="选择时间" />
        </el-form-item>
        <el-form-item label="联系方式" prop="contactInfo">
          <el-input v-model="editForm.contactInfo" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editForm.status" placeholder="请选择状态">
            <el-option label="待认领" :value="0" />
            <el-option label="已认领" :value="1" />
            <el-option label="已归还" :value="2" />
            <el-option label="已关闭" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="紧急">
          <el-switch v-model="editForm.isUrgent" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="editForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit" :loading="editLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { getLostFoundList, closeLostFound, markAsReturned, claimLostFound, updateLostFound, deleteLostFound } from '@/api/lostfound'
import { ElMessage, ElMessageBox, ElForm } from 'element-plus'
import { Search } from '@element-plus/icons-vue'

// 管理员相关状态
const adminLoading = ref(false)
const adminLostFoundList = ref<any[]>([])
const selectedItems = ref<any[]>([])
const detailDialogVisible = ref(false)
const currentItem = ref<any>(null)

// 编辑相关状态
const editDialogVisible = ref(false)
const editLoading = ref(false)
const editFormRef = ref<typeof ElForm>()
const editForm = ref<any>({
  id: null,
  itemName: '',
  description: '',
  category: '',
  type: 1,
  lostLocation: '',
  foundLocation: '',
  lostTime: null,
  foundTime: null,
  contactInfo: '',
  status: 0,
  isUrgent: false,
  remark: ''
})

// 编辑表单验证规则
const editRules = {
  itemName: [{ required: true, message: '请输入物品名称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入描述', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  contactInfo: [{ required: true, message: '请输入联系方式', trigger: 'blur' }]
}

// 管理员搜索条件
const adminSearch = reactive({
  keyword: '',
  type: '' as string,
  status: '' as string,
  category: '' as string
})

// 管理员分页
const adminPage = reactive({
  current: 1,
  size: 20,
  total: 0
})

// 管理员相关函数
const loadAdminData = async () => {
  adminLoading.value = true
  try {
    const params: any = {
      current: adminPage.current,
      size: adminPage.size,
      keyword: adminSearch.keyword || undefined,
      category: adminSearch.category || undefined
    }
    
    // 只有在有值时才添加 type 和 status 参数
    if (adminSearch.type && adminSearch.type !== '') {
      params.type = parseInt(adminSearch.type)
    }
    if (adminSearch.status && adminSearch.status !== '') {
      params.status = parseInt(adminSearch.status)
    }
    
    const res = await getLostFoundList(params)
    adminLostFoundList.value = res.data.records || []
    adminPage.total = res.data.total || 0
  } catch (error) {
    console.error('加载管理数据失败:', error)
    ElMessage.error('加载管理数据失败')
  } finally {
    adminLoading.value = false
  }
}

const searchAdminData = () => {
  adminPage.current = 1
  loadAdminData()
}

const resetAdminSearch = () => {
  Object.assign(adminSearch, {
    keyword: '',
    type: '',
    status: '',
    category: ''
  })
  adminPage.current = 1
  loadAdminData()
}

const handleSelectionChange = (selection: any[]) => {
  selectedItems.value = selection
}

const handleAdminSizeChange = (size: number) => {
  adminPage.size = size
  adminPage.current = 1
  loadAdminData()
}

const handleAdminCurrentChange = (current: number) => {
  adminPage.current = current
  loadAdminData()
}

const viewDetail = (item: any) => {
  currentItem.value = item
  detailDialogVisible.value = true
}

const editItem = (item: any) => {
  // 填充编辑表单
  editForm.value = {
    id: item.id,
    itemName: item.itemName,
    description: item.description,
    category: item.category,
    type: item.type,
    lostLocation: item.lostLocation || '',
    foundLocation: item.foundLocation || '',
    lostTime: item.lostTime ? new Date(item.lostTime) : null,
    foundTime: item.foundTime ? new Date(item.foundTime) : null,
    contactInfo: item.contactInfo,
    status: item.status,
    isUrgent: item.isUrgent || false,
    remark: item.remark || ''
  }
  editDialogVisible.value = true
}

const deleteItem = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这条记录吗？', '提示', {
      type: 'warning'
    })
    
    await deleteLostFound(id)
    ElMessage.success('删除成功')
    loadAdminData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 提交编辑
const submitEdit = async () => {
  if (!editFormRef.value) return
  
  try {
    await editFormRef.value.validate()
    editLoading.value = true
    
    await updateLostFound(editForm.value.id, editForm.value)
    ElMessage.success('更新成功')
    editDialogVisible.value = false
    loadAdminData()
  } catch (error) {
    console.error('更新失败:', error)
    ElMessage.error('更新失败')
  } finally {
    editLoading.value = false
  }
}

const batchUpdateStatus = async (status: number) => {
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请选择要操作的项目')
    return
  }
  
  try {
    await ElMessageBox.confirm('确定要批量更新状态吗？', '提示', {
      type: 'warning'
    })
    
    // 这里应该调用批量更新接口，暂时模拟
    for (const item of selectedItems.value) {
      if (status === 1) {
        await claimLostFound(item.id)
      } else if (status === 2) {
        await markAsReturned(item.id)
      } else if (status === 3) {
        await closeLostFound(item.id)
      }
    }
    
    ElMessage.success('批量操作成功')
    selectedItems.value = []
    loadAdminData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量操作失败:', error)
      ElMessage.error('批量操作失败')
    }
  }
}

const batchDelete = async () => {
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请选择要删除的项目')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedItems.value.length} 条记录吗？`, '提示', {
      type: 'warning'
    })
    
    // 使用正确的删除接口
    for (const item of selectedItems.value) {
      await deleteLostFound(item.id)
    }
    
    ElMessage.success('批量删除成功')
    selectedItems.value = []
    loadAdminData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }
}

const exportData = () => {
  // 导出功能的简单实现
  const data = adminLostFoundList.value
  const csv = [
    ['ID', '物品名称', '类型', '分类', '状态', '发布者', '联系方式', '发布时间'].join(','),
    ...data.map(item => [
      item.id,
      item.itemName,
      item.type === 1 ? '人找物' : '物找人',
      item.category,
      getStatusText(item.status),
      item.publisherName,
      item.contactInfo,
      formatDate(item.publishTime)
    ].join(','))
  ].join('\n')
  
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = `失物招领数据_${new Date().toISOString().slice(0, 10)}.csv`
  link.click()
}

// 工具函数
const getStatusTagType = (status: number): 'primary' | 'success' | 'warning' | 'info' | 'danger' => {
  const types: Record<number, 'primary' | 'success' | 'warning' | 'info' | 'danger'> = {
    0: 'info',      // 待认领
    1: 'warning',   // 已认领
    2: 'success',   // 已归还
    3: 'danger'     // 已关闭
  }
  return types[status] || 'info'
}

const getStatusText = (status: number) => {
  const texts: Record<number, string> = {
    0: '待认领',
    1: '已认领', 
    2: '已归还',
    3: '已关闭'
  }
  return texts[status] || '未知'
}

const formatDate = (dateString: string) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

const getImageUrl = (imagePath?: string) => {
  if (!imagePath) {
    return ''
  }
  if (imagePath.startsWith('http') || imagePath.startsWith('data:')) {
    return imagePath
  }
  const result = imagePath.startsWith('/api') ? imagePath : `/api${imagePath}`
  return result
}

// 初始化加载数据
onMounted(() => {
  loadAdminData()
})
</script>

<style scoped>
.lost-found-management {
  padding: 20px;
}

.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
  font-size: 16px;
}

.admin-filters {
  margin-bottom: 20px;
  padding: 20px;
  background: #f5f5f5;
  border-radius: 8px;
}

.admin-pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.admin-batch-actions {
  margin-top: 20px;
  padding: 16px;
  background: #f9f9f9;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
}

.detail-content {
  max-height: 500px;
  overflow-y: auto;
}
</style>
