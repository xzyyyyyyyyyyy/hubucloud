<template>
  <div class="legal-docs-viewer">
    <!-- 返回按钮 -->
    <div class="header-nav">
      <el-button :icon="ArrowLeft" circle @click="goBack" class="back-btn" />
      <h1 class="page-title">法律条款</h1>
    </div>

    <!-- 文档列表 -->
    <div class="docs-container">
      <div class="docs-grid">
        <div 
          v-for="doc in legalDocs" 
          :key="doc.key"
          class="doc-card"
          @click="openDocument(doc)"
        >
          <div class="doc-icon">
            <el-icon><Document /></el-icon>
          </div>
          <div class="doc-content">
            <h3>{{ doc.title }}</h3>
            <p>{{ doc.description }}</p>
            <div class="doc-meta">
              <span class="update-time">更新时间：{{ doc.updateTime }}</span>
            </div>
          </div>
          <div class="doc-arrow">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
      </div>
    </div>

    <!-- 文档内容对话框 -->
    <el-dialog 
      v-model="showDocDialog" 
      :title="currentDoc?.title"
      width="90%"
      top="5vh"
      class="doc-dialog"
      :before-close="handleDialogClose"
    >
      <div class="doc-content-wrapper">
        <div v-if="docLoading" class="loading-container">
          <el-skeleton :rows="10" animated />
        </div>
        <div v-else-if="docContent" class="markdown-content" v-html="purifiedDocContent"></div>
        <div v-else class="error-content">
          <el-empty description="文档加载失败，请稍后重试" />
          <el-button type="primary" @click="retryLoadDocument">重试</el-button>
        </div>
      </div>
      <template #footer>
        <el-button @click="showDocDialog = false">关闭</el-button>
        <el-button type="primary" @click="downloadDocument" v-if="currentDoc">
          <el-icon><Download /></el-icon>
          下载文档
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  ArrowLeft, 
  ArrowRight, 
  Document, 
  Download 
} from '@element-plus/icons-vue'
import { marked } from 'marked'
import DOMPurify from 'dompurify'

const router = useRouter()

// 响应式数据
const showDocDialog = ref(false)
const docLoading = ref(false)
const docContent = ref('')
const currentDoc = ref<LegalDoc | null>(null)
const docCache = new Map<string, string>()
const purifiedDocContent = computed(() => DOMPurify.sanitize(docContent.value))

interface LegalDoc {
  key: string
  title: string
  description: string
  updateTime: string
  filename: string
}

// 法律文档列表
const legalDocs = ref<LegalDoc[]>([
  {
    key: 'privacy-policy',
    title: '隐私政策',
    description: '了解我们如何收集、使用和保护您的个人信息',
    updateTime: '2025-08-28',
    filename: 'privacy-policy.md'
  },
  {
    key: 'terms-of-service',
    title: '服务条款',
    description: '使用湖大萧云云平台的条款和条件',
    updateTime: '2025-08-28',
    filename: 'terms-of-service.md'
  },
  {
    key: 'user-guidelines',
    title: '用户指南',
    description: '平台使用规范和行为准则',
    updateTime: '2025-08-28',
    filename: 'user-guidelines.md'
  },
  {
    key: 'content-policy',
    title: '内容政策',
    description: '平台内容发布和管理规则',
    updateTime: '2025-08-28',
    filename: 'content-policy.md'
  },
  {
    key: 'safety-guide',
    title: '安全指南',
    description: '保护账户和个人信息安全的建议',
    updateTime: '2025-08-28',
    filename: 'safety-guide.md'
  },
  {
    key: 'disclaimer',
    title: '免责声明',
    description: '平台服务的责任和限制说明',
    updateTime: '2025-08-28',
    filename: 'disclaimer.md'
  }
])

// 返回上一页
function goBack() {
  router.back()
}

// 打开文档
async function openDocument(doc: LegalDoc) {
  currentDoc.value = doc
  showDocDialog.value = true
  docLoading.value = true
  docContent.value = ''

  if (docCache.has(doc.key)) {
    docContent.value = docCache.get(doc.key)!
    docLoading.value = false
    return
  }

  try {
    const response = await fetch(`/docs/legal/${doc.filename}`)
    if (!response.ok) {
      throw new Error(`HTTP ${response.status}: ${response.statusText}`)
    }
    const markdownText = await response.text()
    const htmlContent = await marked.parse(markdownText)
    docContent.value = htmlContent
    docCache.set(doc.key, htmlContent)
  } catch (error) {
    console.error('加载文档失败:', error)
    ElMessage.error('文档加载失败，请稍后重试')
    docContent.value = ''
  } finally {
    docLoading.value = false
  }
}

function retryLoadDocument() {
  if (currentDoc.value) {
    openDocument(currentDoc.value)
  }
}

// 下载文档
async function downloadDocument() {
  if (!currentDoc.value) return

  try {
    const response = await fetch(`/docs/legal/${currentDoc.value.filename}`)
    
    if (!response.ok) {
      throw new Error(`HTTP ${response.status}: ${response.statusText}`)
    }
    
    const blob = await response.blob()
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `${currentDoc.value.title}.md`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('文档下载成功')
  } catch (error) {
    console.error('下载文档失败:', error)
    ElMessage.error('文档下载失败，请稍后重试')
  }
}

// 关闭对话框
function handleDialogClose(done: () => void) {
  currentDoc.value = null
  docContent.value = ''
  done()
}

onMounted(() => {
  // 页面初始化
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.legal-docs-viewer {
  background: var(--background-color);
  min-height: 100vh;
  
  @include mobile {
    @include mobile-container;
  }
  
  @include tablet {
    @include container;
  }
  
  @include desktop {
    @include container;
  }
}

.header-nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: var(--card-bg);
  border-bottom: 1px solid var(--border-color);
  position: sticky;
  top: 0;
  z-index: 10;
  
  @include mobile {
    padding: 12px $spacing-md;
  }
  
  @include tablet {
    padding: 16px 0;
  }
  
  @include desktop {
    padding: 20px 0;
  }
  
  .back-btn {
    background: var(--background-color);
    border: 1px solid var(--border-color);
    color: var(--el-color-primary);
    
    &:hover {
      background: var(--accent-color);
    }
  }
  
  .page-title {
    font-size: 18px;
    font-weight: 600;
    color: var(--text-color-primary);
    margin: 0;
    
    @include tablet {
      font-size: 20px;
    }
    
    @include desktop {
      font-size: 22px;
    }
  }
}

.docs-container {
  padding: 20px;
  
  @include mobile {
    padding: 16px;
  }
  
  @include tablet {
    padding: 24px 0;
  }
}

.docs-grid {
  display: grid;
  gap: 16px;
  max-width: 800px;
  margin: 0 auto;
  
  @include mobile {
    grid-template-columns: 1fr;
  }
  
  @include tablet {
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
  }
  
  @include desktop {
    grid-template-columns: repeat(2, 1fr);
    gap: 24px;
  }
}

.doc-card {
  background: var(--card-bg);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 16px;
  
  &:hover {
    border-color: var(--el-color-primary);
    background: var(--accent-color);
    transform: translateY(-2px);
    box-shadow: var(--shadow-md);
  }
  
  @include mobile {
    padding: 16px;
    gap: 12px;
  }
  
  .doc-icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    background: var(--el-color-primary-light-9);
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    
    @include mobile {
      width: 40px;
      height: 40px;
    }
    
    .el-icon {
      font-size: 24px;
      color: var(--el-color-primary);
      
      @include mobile {
        font-size: 20px;
      }
    }
  }
  
  .doc-content {
    flex: 1;
    
    h3 {
      margin: 0 0 8px 0;
      font-size: 16px;
      font-weight: 600;
      color: var(--text-color-primary);
      
      @include mobile {
        font-size: 15px;
      }
      
      @include tablet {
        font-size: 18px;
      }
    }
    
    p {
      margin: 0 0 8px 0;
      font-size: 14px;
      color: var(--text-color-secondary);
      line-height: 1.4;
      
      @include mobile {
        font-size: 13px;
      }
      
      @include tablet {
        font-size: 15px;
      }
    }
    
    .doc-meta {
      .update-time {
        font-size: 12px;
        color: var(--text-color-placeholder);
        
        @include tablet {
          font-size: 13px;
        }
      }
    }
  }
  
  .doc-arrow {
    color: var(--text-color-placeholder);
    transition: all 0.3s ease;
    
    .el-icon {
      font-size: 16px;
    }
  }
  
  &:hover .doc-arrow {
    color: var(--el-color-primary);
    transform: translateX(4px);
  }
}

.doc-dialog {
  :deep(.el-dialog) {
    border-radius: 12px;
    
    @include mobile {
      width: 95% !important;
      margin: 0 auto;
    }
  }
  
  :deep(.el-dialog__header) {
    padding: 20px 24px 16px;
    border-bottom: 1px solid var(--border-color);
    
    .el-dialog__title {
      font-size: 18px;
      font-weight: 600;
      color: var(--text-color-primary);
    }
  }
  
  :deep(.el-dialog__body) {
    padding: 0;
    max-height: 70vh;
    overflow-y: auto;
  }
  
  :deep(.el-dialog__footer) {
    padding: 16px 24px 20px;
    border-top: 1px solid var(--border-color);
  }
}

.doc-content-wrapper {
  padding: 24px;
  
  @include mobile {
    padding: 16px;
  }
}

.loading-container {
  padding: 20px 0;
}

.markdown-content {
  color: var(--text-color-primary);
  line-height: 1.6;
  
  :deep(h1), :deep(h2), :deep(h3), :deep(h4), :deep(h5), :deep(h6) {
    color: var(--text-color-primary);
    margin: 24px 0 12px 0;
    font-weight: 600;
    
    &:first-child {
      margin-top: 0;
    }
  }
  
  :deep(h1) { font-size: 24px; }
  :deep(h2) { font-size: 20px; }
  :deep(h3) { font-size: 18px; }
  :deep(h4) { font-size: 16px; }
  
  :deep(p) {
    margin: 12px 0;
    color: var(--text-color-regular);
    line-height: 1.6;
  }
  
  :deep(ul), :deep(ol) {
    margin: 12px 0;
    padding-left: 24px;
    
    li {
      margin: 6px 0;
      color: var(--text-color-regular);
      line-height: 1.5;
    }
  }
  
  :deep(blockquote) {
    margin: 16px 0;
    padding: 12px 16px;
    border-left: 4px solid var(--el-color-primary);
    background: var(--accent-color);
    border-radius: 0 8px 8px 0;
    
    p {
      margin: 0;
      color: var(--text-color-secondary);
      font-style: italic;
    }
  }
  
  :deep(code) {
    background: var(--accent-color);
    padding: 2px 6px;
    border-radius: 4px;
    font-family: 'Courier New', monospace;
    font-size: 0.9em;
    color: var(--el-color-primary);
  }
  
  :deep(pre) {
    background: var(--accent-color);
    padding: 16px;
    border-radius: 8px;
    overflow-x: auto;
    margin: 16px 0;
    
    code {
      background: none;
      padding: 0;
      color: var(--text-color-primary);
    }
  }
  
  :deep(table) {
    width: 100%;
    border-collapse: collapse;
    margin: 16px 0;
    
    th, td {
      border: 1px solid var(--border-color);
      padding: 8px 12px;
      text-align: left;
    }
    
    th {
      background: var(--accent-color);
      font-weight: 600;
      color: var(--text-color-primary);
    }
    
    td {
      color: var(--text-color-regular);
    }
  }
  
  :deep(a) {
    color: var(--el-color-primary);
    text-decoration: none;
    
    &:hover {
      text-decoration: underline;
    }
  }
  
  :deep(strong) {
    color: var(--text-color-primary);
    font-weight: 600;
  }
  
  :deep(em) {
    color: var(--text-color-secondary);
    font-style: italic;
  }
  
  :deep(hr) {
    border: none;
    height: 1px;
    background: var(--border-color);
    margin: 24px 0;
  }
}

.error-content {
  text-align: center;
  padding: 40px 20px;
}
</style>
