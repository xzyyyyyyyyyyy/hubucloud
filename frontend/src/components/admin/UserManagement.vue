<template>
  <div class="user-management">
    <!-- 操作栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button type="primary" @click="showCreateDialog">
          <el-icon><Plus /></el-icon>
          新增用户
        </el-button>
        <el-button 
          type="success" 
          @click="batchUpdateStatus(1)"
          :disabled="selectedIds.length === 0"
        >
          <el-icon><Check /></el-icon>
          批量启用
        </el-button>
        <el-button 
          type="warning" 
          @click="batchUpdateStatus(0)"
          :disabled="selectedIds.length === 0"
        >
          <el-icon><Close /></el-icon>
          批量停用
        </el-button>
      </div>
      <div class="toolbar-right">
        <el-select v-model="filterType" placeholder="筛选类型" clearable @change="handleFilterChange">
          <el-option label="全部用户" value="" />
          <el-option label="正常用户" value="active" />
          <el-option label="停用用户" value="inactive" />
          <el-option label="学生用户" value="student" />
          <el-option label="黑卡用户" value="bluecard" />
          <el-option label="管理员" value="admin" />
        </el-select>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索用户名、昵称或邮箱"
          style="width: 250px; margin-left: 10px"
          clearable
          @input="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>
    </div>

    <!-- 用户列表表格 -->
    <el-table
      :data="users"
      style="width: 100%"
      @selection-change="handleSelectionChange"
      v-loading="loading"
    >
      <el-table-column type="selection" width="55" />
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" min-width="120" />
      <el-table-column prop="nickname" label="昵称" min-width="120" />
      <el-table-column prop="email" label="邮箱" min-width="200" />
      <el-table-column prop="studentId" label="学号" width="120" />
      <el-table-column label="用户类型" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.isStudent" type="primary" size="small">学生</el-tag>
          <el-tag v-if="scope.row.isBlueCard" type="warning" size="small">黑卡</el-tag>
          <el-tag v-if="scope.row.permissionStatus === 1" type="danger" size="small">管理员</el-tag>
          <el-tag v-if="scope.row.permissionStatus === 2" type="danger" size="small">超管</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="major" label="专业" min-width="150" />
      <el-table-column prop="gradeYear" label="年级" width="80" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" size="small">
            {{ scope.row.status === 1 ? '正常' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="注册时间" width="180">
        <template #default="scope">
          {{ formatDate(scope.row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="editUser(scope.row)">编辑</el-button>
          <el-button 
            size="small" 
            :type="scope.row.status === 1 ? 'warning' : 'success'"
            @click="toggleStatus(scope.row)"
          >
            {{ scope.row.status === 1 ? '停用' : '启用' }}
          </el-button>
          <el-popconfirm
            title="确定要删除这个用户吗？"
            @confirm="deleteUser(scope.row.id)"
          >
            <template #reference>
              <el-button size="small" type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="[10, 20, 50, 100]"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      class="pagination"
    />

    <!-- 新增/编辑对话框 -->
    <el-dialog
      :title="isEditing ? '编辑用户' : '新增用户'"
      v-model="dialogVisible"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="80px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="formData.username" placeholder="请输入用户名" :disabled="isEditing" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEditing">
          <el-input v-model="formData.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="formData.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="学号" prop="studentId">
          <el-input v-model="formData.studentId" placeholder="请输入学号" />
        </el-form-item>
        <el-form-item label="专业" prop="major">
          <el-input v-model="formData.major" placeholder="请输入专业" />
        </el-form-item>
        <el-form-item label="年级" prop="gradeYear">
          <el-input-number v-model="formData.gradeYear" :min="2000" :max="2030" style="width: 100%" />
        </el-form-item>
        <el-form-item label="用户类型">
          <el-checkbox v-model="formData.isStudent">学生用户</el-checkbox>
          <el-checkbox v-model="formData.isBlueCard">黑卡用户</el-checkbox>
        </el-form-item>
        <el-form-item label="权限" prop="permissionStatus">
          <el-radio-group v-model="formData.permissionStatus">
            <el-radio :value="0">普通用户</el-radio>
            <el-radio :value="1">管理员</el-radio>
            <el-radio :value="2">超级管理员</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            {{ isEditing ? '更新' : '创建' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Check, Close, Search } from '@element-plus/icons-vue'
import { userApi } from '@/api/user'

// 响应式数据
const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const isEditing = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const filterType = ref('')
const selectedIds = ref([])

// 用户列表
const users = ref([])

// 表单数据
const formData = reactive({
  id: null,
  username: '',
  password: '',
  nickname: '',
  email: '',
  studentId: '',
  major: '',
  gradeYear: new Date().getFullYear(),
  isStudent: false,
  isBlueCard: false,
  permissionStatus: 0,
  status: 1
})

// 表单验证规则
const formRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const formRef = ref()

// 方法
const fetchUsers = async () => {
  try {
    loading.value = true
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value,
      sortBy: 'createdAt',
      sortDir: 'desc'
    }
    
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }
    
    if (filterType.value === 'student') {
      params.isStudent = true
    } else if (filterType.value === 'bluecard') {
      params.isBlueCard = true
    } else if (filterType.value === 'admin') {
      params.permissionStatus = 1
    } else if (filterType.value === 'active') {
      params.status = 1
    } else if (filterType.value === 'inactive') {
      params.status = 0
    }
    
    const response = await userApi.getUserList(params)
    users.value = response.data.content
    total.value = response.data.totalElements
  } catch (error) {
    ElMessage.error('获取用户列表失败')
    console.error('获取用户列表失败:', error)
  } finally {
    loading.value = false
  }
}

const showCreateDialog = () => {
  isEditing.value = false
  resetForm()
  dialogVisible.value = true
}

const editUser = (user) => {
  isEditing.value = true
  Object.assign(formData, user)
  dialogVisible.value = true
}

const resetForm = () => {
  Object.assign(formData, {
    id: null,
    username: '',
    password: '',
    nickname: '',
    email: '',
    studentId: '',
    major: '',
    gradeYear: new Date().getFullYear(),
    isStudent: false,
    isBlueCard: false,
    permissionStatus: 0,
    status: 1
  })
  formRef.value?.clearValidate()
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitting.value = true
    
    if (isEditing.value) {
      await userApi.updateUser(formData.id, formData)
      ElMessage.success('更新成功')
    } else {
      await userApi.createUser(formData)
      ElMessage.success('创建成功')
    }
    
    dialogVisible.value = false
    fetchUsers()
  } catch (error) {
    if (error.message !== 'Validation failed') {
      ElMessage.error(isEditing.value ? '更新失败' : '创建失败')
    }
  } finally {
    submitting.value = false
  }
}

const toggleStatus = async (user) => {
  try {
    const newStatus = user.status === 1 ? 0 : 1
    await userApi.updateUserStatus(user.id, newStatus)
    ElMessage.success('状态更新成功')
    fetchUsers()
  } catch (error) {
    ElMessage.error('状态更新失败')
  }
}

const deleteUser = async (id) => {
  try {
    await userApi.deleteUser(id)
    ElMessage.success('删除成功')
    fetchUsers()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const batchUpdateStatus = async (status) => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要操作的用户')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要${status === 1 ? '启用' : '停用'}选中的用户吗？`,
      '批量操作确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    await userApi.batchUpdateUserStatus({
      ids: selectedIds.value,
      status: status
    })
    
    ElMessage.success('批量操作成功')
    selectedIds.value = []
    fetchUsers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量操作失败')
    }
  }
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const handleSearch = debounce(() => {
  currentPage.value = 1
  fetchUsers()
}, 500)

const handleFilterChange = () => {
  currentPage.value = 1
  fetchUsers()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  fetchUsers()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchUsers()
}

const formatDate = (dateString) => {
  if (!dateString) return '-'
  return new Date(dateString).toLocaleString('zh-CN')
}

// 防抖函数
function debounce(func, wait) {
  let timeout
  return function executedFunction(...args) {
    const later = () => {
      clearTimeout(timeout)
      func(...args)
    }
    clearTimeout(timeout)
    timeout = setTimeout(later, wait)
  }
}

// 生命周期
onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.user-management {
  padding: 20px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
}

.toolbar-left {
  display: flex;
  gap: 10px;
}

.toolbar-right {
  display: flex;
  align-items: center;
}

.el-table {
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
  border-radius: 8px;
  overflow: hidden;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .toolbar {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }
  
  .toolbar-right {
    flex-direction: column;
    gap: 10px;
  }
}
</style>
