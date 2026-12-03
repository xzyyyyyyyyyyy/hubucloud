<template>
  <div class="black-card-page">
    <!-- 移动端标题栏 -->
    <div class="header-mobile">
      <el-button @click="goBack" circle size="small" class="back-btn">
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <h1 class="page-title">萧云黑卡权益</h1>
      <div class="placeholder"></div>
    </div>

    <!-- 桌面端标题 -->
    <div class="header-desktop">
      <h1 class="page-title-desktop">萧云黑卡权益一览</h1>
      <p class="page-subtitle">享受专属特权，开启品质校园生活</p>
    </div>

    <!-- 快速导航目录 - 悬浮工具栏 -->
    <div class="floating-nav" :class="{ 'nav-collapsed': isNavCollapsed }">
      <div class="nav-toggle" @click="toggleNav">
        <el-icon><Menu /></el-icon>
      </div>
      <div class="nav-content" v-show="!isNavCollapsed">
        <div class="nav-item" @click="jumpToPage(2)">
          <el-icon class="food-icon"><Food /></el-icon>
          <span>美食区</span>
          <small>P2</small>
        </div>
        <div class="nav-item" @click="jumpToPage(32)">
          <el-icon class="life-icon"><House /></el-icon>
          <span>生活区</span>
          <small>P32</small>
        </div>
        <div class="nav-item" @click="jumpToPage(41)">
          <el-icon class="entertainment-icon"><VideoPlay /></el-icon>
          <span>娱乐区</span>
          <small>P41</small>
        </div>
      </div>
    </div>

    <!-- PDF查看器 - 主体部分 -->
    <div class="pdf-main-container">
      <!-- 工具栏 -->
      <div class="pdf-toolbar">
        <div class="toolbar-group">
          <el-button @click="zoomOut" :disabled="scale <= 0.5" size="small" circle>
            <el-icon><ZoomOut /></el-icon>
          </el-button>
          <span class="zoom-display">{{ Math.round(scale * 100) }}%</span>
          <el-button @click="zoomIn" :disabled="scale >= 3" size="small" circle>
            <el-icon><ZoomIn /></el-icon>
          </el-button>
        </div>
        
        <div class="toolbar-group">
          <span class="page-display">{{ currentPage }} / {{ totalPages }}</span>
        </div>
        
        <div class="toolbar-group">
          <el-input 
            v-model="pageInput" 
            @keyup.enter="goToPage"
            placeholder="页码"
            size="small"
            class="page-input"
            type="number"
            :min="1"
            :max="totalPages"
          />
          <el-button @click="goToPage" size="small">跳转</el-button>
        </div>
      </div>
      
      <!-- PDF连续浏览区域 -->
      <div class="pdf-scroll-container" ref="pdfContainer" @scroll="handleScroll">
        <div v-if="loading" class="loading-container">
          <el-loading v-loading="loading" text="正在加载PDF..." />
        </div>
        <div v-else-if="error" class="error-container">
          <el-alert
            title="PDF加载失败"
            :description="error"
            type="error"
            show-icon
            :closable="false"
          />
          <el-button @click="retryLoad" type="primary" style="margin-top: 16px;">
            重新加载
          </el-button>
        </div>
        <div v-else class="pdf-pages-container">
          <!-- 渲染所有页面 -->
          <div 
            v-for="pageNum in totalPages" 
            :key="pageNum"
            :ref="el => setPageRef(pageNum, el)"
            :data-page="pageNum"
            class="pdf-page-wrapper"
            :class="{ 'active-page': pageNum === currentPage }"
          >
            <div class="page-number">第 {{ pageNum }} 页</div>
            <canvas 
              :ref="el => setCanvasRef(pageNum, el)"
              class="pdf-page-canvas"
              :style="{ transform: `scale(${scale})`, transformOrigin: 'top center' }"
              @wheel="handleWheel"
            ></canvas>
          </div>
        </div>
      </div>
    </div>

    <!-- 移动端优化提示 -->
    <div class="mobile-tips" v-if="isMobile && showTips">
      <el-alert
        title="操作提示"
        description="上下滑动浏览PDF，双指缩放调整大小，点击悬浮菜单快速跳转"
        type="info"
        show-icon
        closable
        @close="showTips = false"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, ZoomIn, ZoomOut, Food, House, VideoPlay, Menu } from '@element-plus/icons-vue'
import type { ComponentPublicInstance } from 'vue'

// PDF.js 相关导入
declare global {
  interface Window {
    pdfjsLib: any
  }
}

const router = useRouter()

// 响应式状态
const loading = ref(true)
const error = ref('')
const scale = ref(1)
const currentPage = ref(1)
const totalPages = ref(0)
const pageInput = ref('')
const pdfContainer = ref<HTMLElement>()
const showTips = ref(true)
const isNavCollapsed = ref(false)

// PDF文档和页面对象
let pdfDoc: any = null
const pageRefs = ref<Map<number, HTMLElement>>(new Map())
const canvasRefs = ref<Map<number, HTMLCanvasElement>>(new Map())
const renderedPages = ref<Set<number>>(new Set())
const intersectionObserver = ref<IntersectionObserver | null>(null)

// 检测移动端
const isMobile = computed(() => {
  return window.innerWidth <= 768
})

// 设置页面和Canvas引用
const setPageRef = (pageNum: number, el: Element | ComponentPublicInstance | null) => {
  if (el && 'scrollIntoView' in el) {
    pageRefs.value.set(pageNum, el as HTMLElement)
  }
}

const setCanvasRef = (pageNum: number, el: Element | ComponentPublicInstance | null) => {
  if (el && 'getContext' in el) {
    canvasRefs.value.set(pageNum, el as HTMLCanvasElement)
  }
}

// 切换导航栏
const toggleNav = () => {
  isNavCollapsed.value = !isNavCollapsed.value
}

// 返回上一页
const goBack = () => {
  router.go(-1)
}

// 跳转到指定页面
const jumpToPage = (page: number) => {
  if (page >= 1 && page <= totalPages.value) {
    const pageElement = pageRefs.value.get(page)
    if (pageElement && pdfContainer.value) {
      pageElement.scrollIntoView({ 
        behavior: 'smooth', 
        block: 'start' 
      })
      ElMessage.success(`已跳转到第${page}页`)
    }
  }
}

// 处理滚动事件
const handleScroll = () => {
  if (!pdfContainer.value) return
  
  const container = pdfContainer.value
  const containerRect = container.getBoundingClientRect()
  const containerCenter = containerRect.top + containerRect.height / 2
  
  let closestPage = 1
  let minDistance = Infinity
  
  // 找到最接近视口中心的页面
  pageRefs.value.forEach((pageElement, pageNum) => {
    const pageRect = pageElement.getBoundingClientRect()
    const pageCenter = pageRect.top + pageRect.height / 2
    const distance = Math.abs(pageCenter - containerCenter)
    
    if (distance < minDistance && pageRect.bottom > containerRect.top && pageRect.top < containerRect.bottom) {
      minDistance = distance
      closestPage = pageNum
    }
  })
  
  if (closestPage !== currentPage.value) {
    currentPage.value = closestPage
    pageInput.value = closestPage.toString()
  }
  
  // 懒加载未渲染的页面
  renderVisiblePages()
}

// 渲染可见页面
const renderVisiblePages = () => {
  if (!pdfContainer.value) return
  
  const container = pdfContainer.value
  const containerRect = container.getBoundingClientRect()
  
  pageRefs.value.forEach((pageElement, pageNum) => {
    const pageRect = pageElement.getBoundingClientRect()
    const isVisible = pageRect.bottom > containerRect.top - 1000 && 
                     pageRect.top < containerRect.bottom + 1000
    
    if (isVisible && !renderedPages.value.has(pageNum)) {
      renderPage(pageNum)
    }
  })
}

// 加载PDF
const loadPDF = async () => {
  try {
    loading.value = true
    error.value = ''
    
    // 确保PDF.js已加载
    if (!window.pdfjsLib) {
      await loadPDFJS()
    }
    
    // 设置worker路径
    window.pdfjsLib.GlobalWorkerOptions.workerSrc = 'https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.worker.min.js'
    
    // 加载PDF文档
    const loadingTask = window.pdfjsLib.getDocument('/萧云黑卡权益一览.pdf')
    pdfDoc = await loadingTask.promise
    
    totalPages.value = pdfDoc.numPages
    currentPage.value = 1
    pageInput.value = '1'
    
    loading.value = false
    
    // 初次渲染前几页
    await renderInitialPages()
    
    // 设置滚动监听
    setupScrollObserver()
    
  } catch (err) {
    console.error('PDF加载失败:', err)
    error.value = '无法加载PDF文件，请检查文件是否存在'
    loading.value = false
  }
}

// 动态加载PDF.js
const loadPDFJS = () => {
  return new Promise((resolve, reject) => {
    if (window.pdfjsLib) {
      resolve(window.pdfjsLib)
      return
    }
    
    const script = document.createElement('script')
    script.src = 'https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.min.js'
    script.onload = () => resolve(window.pdfjsLib)
    script.onerror = reject
    document.head.appendChild(script)
  })
}

// 渲染初始页面
const renderInitialPages = async () => {
  const initialPages = Math.min(5, totalPages.value)
  for (let i = 1; i <= initialPages; i++) {
    await renderPage(i)
  }
}

// 设置滚动观察器
const setupScrollObserver = () => {
  if (intersectionObserver.value) {
    intersectionObserver.value.disconnect()
  }
  
  intersectionObserver.value = new IntersectionObserver(
    (entries) => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          const pageNum = parseInt(entry.target.getAttribute('data-page') || '1')
          if (!renderedPages.value.has(pageNum)) {
            renderPage(pageNum)
          }
        }
      })
    },
    {
      root: pdfContainer.value,
      rootMargin: '500px',
      threshold: 0.1
    }
  )
  
  // 观察所有页面元素
  pageRefs.value.forEach((pageElement) => {
    intersectionObserver.value?.observe(pageElement)
  })
}

// 渲染PDF页面
const renderPage = async (num: number) => {
  if (!pdfDoc || renderedPages.value.has(num)) return
  
  try {
    const canvas = canvasRefs.value.get(num)
    if (!canvas) return
    
    const page = await pdfDoc.getPage(num)
    const ctx = canvas.getContext('2d')
    
    // 计算合适的viewport
    const containerWidth = pdfContainer.value?.clientWidth || 800
    const viewport = page.getViewport({ scale: 1 })
    const scaleToFit = (containerWidth - 40) / viewport.width // 留出边距
    const actualScale = Math.min(scaleToFit, 2) // 最大缩放2倍
    
    const scaledViewport = page.getViewport({ scale: actualScale })
    
    canvas.height = scaledViewport.height
    canvas.width = scaledViewport.width
    canvas.style.maxWidth = '100%'
    
    const renderContext = {
      canvasContext: ctx,
      viewport: scaledViewport
    }
    
    await page.render(renderContext).promise
    renderedPages.value.add(num)
    
  } catch (err) {
    console.error(`页面${num}渲染失败:`, err)
  }
}

// 跳转到指定页
const goToPage = () => {
  const page = parseInt(pageInput.value)
  if (isNaN(page) || page < 1 || page > totalPages.value) {
    ElMessage.warning('请输入有效的页码')
    pageInput.value = currentPage.value.toString()
    return
  }
  
  jumpToPage(page)
}

// 重新渲染所有页面（缩放时使用）
const reRenderAllPages = async () => {
  renderedPages.value.clear()
  for (const [pageNum] of canvasRefs.value) {
    await renderPage(pageNum)
  }
}

// 放大
const zoomIn = () => {
  if (scale.value >= 3) return
  scale.value = Math.min(scale.value + 0.25, 3)
  // 重新渲染当前可见页面以应用新的缩放
  setTimeout(() => reRenderAllPages(), 100)
}

// 缩小
const zoomOut = () => {
  if (scale.value <= 0.5) return
  scale.value = Math.max(scale.value - 0.25, 0.5)
  // 重新渲染当前可见页面以应用新的缩放
  setTimeout(() => reRenderAllPages(), 100)
}

// 鼠标滚轮缩放
const handleWheel = (event: WheelEvent) => {
  if (event.ctrlKey || event.metaKey) {
    event.preventDefault()
    if (event.deltaY > 0) {
      zoomOut()
    } else {
      zoomIn()
    }
  }
}

// 重新加载
const retryLoad = () => {
  loadPDF()
}

// 处理窗口大小变化
const handleResize = () => {
  if (currentPage.value && pdfDoc) {
    renderPage(currentPage.value)
  }
}

// 键盘快捷键
const handleKeydown = (event: KeyboardEvent) => {
  switch (event.key) {
    case 'ArrowLeft':
    case 'ArrowUp':
      if (!event.target || (event.target as HTMLElement).tagName !== 'INPUT') {
        event.preventDefault()
        const prevPage = Math.max(currentPage.value - 1, 1)
        jumpToPage(prevPage)
      }
      break
    case 'ArrowRight':
    case 'ArrowDown':
      if (!event.target || (event.target as HTMLElement).tagName !== 'INPUT') {
        event.preventDefault()
        const nextPage = Math.min(currentPage.value + 1, totalPages.value)
        jumpToPage(nextPage)
      }
      break
    case '=':
    case '+':
      if (event.ctrlKey || event.metaKey) {
        event.preventDefault()
        zoomIn()
      }
      break
    case '-':
      if (event.ctrlKey || event.metaKey) {
        event.preventDefault()
        zoomOut()
      }
      break
  }
}

onMounted(() => {
  loadPDF()
  window.addEventListener('resize', handleResize)
  window.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  window.removeEventListener('keydown', handleKeydown)
  if (intersectionObserver.value) {
    intersectionObserver.value.disconnect()
  }
})
</script>

<style lang="scss" scoped>
.black-card-page {
  min-height: 100vh;
  background: var(--background-color);
  display: flex;
  flex-direction: column;
}

.header-mobile {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  background: var(--card-bg);
  border-bottom: 1px solid var(--border-color);
  position: sticky;
  top: 0;
  z-index: 100;
  
  @media (min-width: 769px) {
    display: none;
  }
  
  .back-btn {
    background: transparent;
    border: none;
    color: var(--el-color-primary);
    width: 28px;
    height: 28px;
  }
  
  .page-title {
    font-size: 16px;
    font-weight: 600;
    color: var(--text-color-primary);
    margin: 0;
  }
  
  .placeholder {
    width: 28px;
  }
}

.header-desktop {
  display: none;
  
  @media (min-width: 769px) {
    display: block;
    text-align: center;
    padding: 30px 20px 15px;
    background: linear-gradient(135deg, var(--el-color-primary-light-9), var(--el-color-primary-light-8));
  }
  
  .page-title-desktop {
    font-size: 28px;
    font-weight: 700;
    color: var(--el-color-primary);
    margin: 0 0 6px;
  }
  
  .page-subtitle {
    font-size: 14px;
    color: var(--text-color-secondary);
    margin: 0;
  }
}

// 悬浮导航
.floating-nav {
  position: fixed;
  top: 50%;
  right: 16px;
  transform: translateY(-50%);
  z-index: 999;
  background: var(--card-bg);
  border-radius: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  transition: all 0.3s ease;
  
  @media (min-width: 769px) {
    right: 20px;
  }
  
  &.nav-collapsed {
    .nav-content {
      opacity: 0;
      transform: scale(0.8);
      pointer-events: none;
    }
  }
  
  .nav-toggle {
    width: 40px;
    height: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    color: var(--el-color-primary);
    font-size: 18px;
    
    @media (min-width: 769px) {
      width: 44px;
      height: 44px;
      font-size: 20px;
    }
  }
  
  .nav-content {
    padding: 12px 8px 8px;
    transition: all 0.3s ease;
    
    .nav-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 8px 12px;
      margin-bottom: 4px;
      border-radius: 12px;
      cursor: pointer;
      transition: all 0.2s ease;
      min-width: 60px;
      
      @media (min-width: 769px) {
        padding: 10px 14px;
        min-width: 70px;
      }
      
      &:hover {
        background: var(--background-color);
        transform: scale(1.05);
      }
      
      .el-icon {
        font-size: 16px;
        margin-bottom: 2px;
        
        @media (min-width: 769px) {
          font-size: 18px;
        }
        
        &.food-icon {
          color: var(--el-color-warning);
        }
        
        &.life-icon {
          color: var(--el-color-success);
        }
        
        &.entertainment-icon {
          color: var(--el-color-danger);
        }
      }
      
      span {
        font-size: 11px;
        font-weight: 500;
        color: var(--text-color-primary);
        margin-bottom: 1px;
        
        @media (min-width: 769px) {
          font-size: 12px;
        }
      }
      
      small {
        font-size: 9px;
        color: var(--text-color-secondary);
        
        @media (min-width: 769px) {
          font-size: 10px;
        }
      }
    }
  }
}

// PDF主容器
.pdf-main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: var(--card-bg);
  margin: 0;
  
  @media (min-width: 769px) {
    margin: 0 20px 20px;
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }
}

.pdf-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  background: var(--background-color);
  border-bottom: 1px solid var(--border-color);
  flex-wrap: wrap;
  gap: 6px;
  
  @media (min-width: 769px) {
    padding: 12px 16px;
    gap: 8px;
  }
  
  .toolbar-group {
    display: flex;
    align-items: center;
    gap: 6px;
    
    @media (min-width: 769px) {
      gap: 8px;
    }
    
    .el-button {
      width: 28px;
      height: 28px;
      
      @media (min-width: 769px) {
        width: 32px;
        height: 32px;
      }
    }
    
    .zoom-display,
    .page-display {
      font-size: 12px;
      color: var(--text-color-secondary);
      white-space: nowrap;
      min-width: 50px;
      text-align: center;
      
      @media (min-width: 769px) {
        font-size: 14px;
        min-width: 60px;
      }
    }
    
    .page-input {
      width: 60px;
      
      @media (min-width: 769px) {
        width: 70px;
      }
    }
  }
}

.pdf-scroll-container {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  background: var(--background-color);
  
  // 自定义滚动条
  &::-webkit-scrollbar {
    width: 4px;
  }
  
  &::-webkit-scrollbar-track {
    background: transparent;
  }
  
  &::-webkit-scrollbar-thumb {
    background: var(--el-color-primary-light-7);
    border-radius: 2px;
  }
  
  &::-webkit-scrollbar-thumb:hover {
    background: var(--el-color-primary-light-5);
  }
}

.pdf-pages-container {
  padding: 10px;
  
  @media (min-width: 769px) {
    padding: 20px;
  }
}

.pdf-page-wrapper {
  margin-bottom: 20px;
  text-align: center;
  
  @media (min-width: 769px) {
    margin-bottom: 30px;
  }
  
  &.active-page {
    .page-number {
      background: var(--el-color-primary);
      color: white;
    }
  }
  
  .page-number {
    display: inline-block;
    padding: 4px 8px;
    background: var(--el-color-primary-light-8);
    color: var(--el-color-primary);
    border-radius: 12px;
    font-size: 12px;
    font-weight: 500;
    margin-bottom: 8px;
    
    @media (min-width: 769px) {
      padding: 6px 12px;
      font-size: 14px;
      margin-bottom: 12px;
    }
  }
}

.pdf-page-canvas {
  max-width: 100%;
  height: auto;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  border-radius: 6px;
  transition: transform 0.2s ease;
  background: white;
  
  @media (min-width: 769px) {
    border-radius: 8px;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  }
}

.loading-container,
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 50vh;
  padding: 20px;
  
  @media (min-width: 769px) {
    min-height: 60vh;
    padding: 40px;
  }
}

.mobile-tips {
  margin: 12px;
  
  @media (min-width: 769px) {
    display: none;
  }
}

// 移动端优化
@media (max-width: 768px) {
  .pdf-toolbar {
    .toolbar-group {
      &:nth-child(2) {
        order: -1;
        flex: 1;
        justify-content: center;
      }
    }
  }
  
  .floating-nav {
    &.nav-collapsed {
      .nav-toggle {
        background: var(--el-color-primary-light-8);
      }
    }
  }
}

// 深色模式适配
@media (prefers-color-scheme: dark) {
  .pdf-page-canvas {
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.3);
  }
  
  .floating-nav {
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
  }
}
</style>
