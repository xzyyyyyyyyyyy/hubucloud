<template>
  <div class="search-page">
    <!-- 搜索头部 -->
    <div class="search-header">
      <el-button 
        :icon="ArrowLeft" 
        circle 
        class="back-btn"
        @click="$router.back()"
      />
      <div class="searcfunction getRelatedQuickLinks(keyword: string) {
  if (!keyword.trim()) return []
  const kw = keyword.trim().toLowerCase()
  // 只要标题或描述包含关键词就推荐
  return quickLinks.filter(item =>
    item.title.toLowerCase().includes(kw) ||
    (item.description && item.description.toLowerCase().includes(kw))
  )
}

// 获取推荐页面（基于当前搜索关键词或默认推荐）
function getRecommendedPages() {
  if (searchKeyword.value.trim()) {
    // 基于关键词的推荐
    const related = getRelatedQuickLinks(searchKeyword.value)
    if (related.length > 0) {
      return related.slice(0, 6) // 最多显示6个
    }
  }
  // 默认推荐最热门的页面
  return quickLinks.slice(0, 6)
}apper">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索功能、服务或内容..."
          class="search-input"
          clearable
          @keyup.enter="performSearch"
          @input="onSearchInput"
        >
          <template #suffix>
            <el-icon class="search-icon" @click="performSearch">
              <Search />
            </el-icon>
          </template>
        </el-input>
      </div>
    </div>

    <!-- 搜索建议 -->
    <div v-if="showSuggestions" class="search-suggestions">
      <div class="suggestion-section">
        <h4>热门搜索</h4>
        <div class="suggestion-tags">
          <el-tag 
            v-for="tag in hotSearches" 
            :key="tag"
            class="suggestion-tag"
            @click="searchTag(tag)"
          >
            {{ tag }}
          </el-tag>
        </div>
      </div>
      
      <div class="suggestion-section">
        <h4>搜索历史</h4>
        <div class="history-list">
          <div 
            v-for="(item, index) in searchHistory" 
            :key="index"
            class="history-item"
            @click="searchTag(item)"
          >
            <el-icon><Clock /></el-icon>
            <span>{{ item }}</span>
            <el-icon class="delete-icon" @click.stop="removeHistory(index)">
              <Close />
            </el-icon>
          </div>
        </div>
      </div>
    </div>

    <!-- 搜索结果 -->
    <div v-else class="search-results">
      <div v-if="loading" class="loading-section">
        <el-skeleton :rows="5" animated />
      </div>
      
      <div v-else-if="results.length === 0" class="empty-results">
        <el-empty description="没有找到相关内容" />
        <div class="search-tips">
          <h4>搜索建议：</h4>
          <ul>
            <li>检查输入的关键词是否正确</li>
            <li>尝试使用更简短的关键词</li>
            <li>使用同义词进行搜索</li>
          </ul>
        </div>
      </div>
      
      <div v-else class="results-list">
        <div class="results-header">
          <span class="results-count">找到 {{ total }} 个相关结果</span>
          <div class="header-actions">
            <el-select v-model="sortBy" placeholder="排序方式" size="small" @change="performSearch">
              <el-option label="相关性" value="relevance" />
              <el-option label="时间" value="time" />
              <el-option label="热度" value="popularity" />
            </el-select>
          </div>
        </div>
        
        <div class="result-categories">
          <el-tabs v-model="activeCategory" @tab-change="filterResults">
            <el-tab-pane label="全部" name="all" />
            <el-tab-pane label="功能区" name="function" />
            <el-tab-pane label="点餐区" name="dining" />
            <el-tab-pane label="导航区" name="navigation" />
            <el-tab-pane label="论坛" name="forum" />
            <el-tab-pane label="活动" name="activity" />
            <el-tab-pane label="公告" name="announcement" />
          </el-tabs>
        </div>

        <div class="result-items">
          <div 
            v-for="result in filteredResults" 
            :key="result.id"
            class="result-item"
            @click="navigateToResult(result)"
          >
            <div class="result-icon">
              <el-icon>
                <component :is="getResultIcon(result.type)" />
              </el-icon>
            </div>
            <div class="result-content">
              <h4 class="result-title" v-html="highlightKeyword(result.title)"></h4>
              <p class="result-description" v-html="highlightKeyword(result.description)"></p>
              <div class="result-meta">
                <span class="result-category">{{ getCategoryText(result.category) }}</span>
                <span class="result-type">{{ getResultTypeText(result.type) }}</span>
                <span v-if="result.hot" class="hot-badge">热门</span>
                <span v-if="result.viewCount" class="view-count">{{ result.viewCount }}次浏览</span>
                <span v-if="result.isQuickLink" class="hot-badge" style="background:#007750;">推荐入口</span>
              </div>
            </div>
            <el-icon class="arrow-right"><ArrowRight /></el-icon>
          </div>
        </div>

        <!-- 分页组件 -->
        <div v-if="total > pagination.size" class="pagination-container">
          <el-pagination
            v-model:current-page="pagination.current"
            v-model:page-size="pagination.size"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @current-change="handlePageChange"
            @size-change="handleSizeChange"
          />
        </div>

        <!-- 你可能想找的页面推荐 -->
        <div class="recommended-pages">
          <h4 class="recommended-title">你可能想找：</h4>
          <div class="recommended-grid">
            <div 
              v-for="item in recommendedPages" 
              :key="item.path"
              class="recommended-item"
              @click="navigateToResult(item)"
            >
              <div class="recommended-icon">
                <el-icon>
                  <component :is="item.icon" />
                </el-icon>
              </div>
              <div class="recommended-content">
                <h5 class="recommended-item-title">{{ item.title }}</h5>
                <p class="recommended-item-desc">{{ item.description }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
// 你可能想找的常用页面推荐（会作为特殊搜索项插入结果列表）
const quickLinks: any[] = [
  {
    title: '湖大论坛',
    path: '/forum',
    icon: Document,
    description: '校内交流、提问、分享的综合社区',
    category: 'forum',
    type: 'function',
  },
  {
    title: '校园兼职',
    path: '/parttime',
    icon: Van,
    description: '最新校内外兼职信息，安全可靠',
    category: 'function',
    type: 'function',
  },
  {
    title: '热门活动',
    path: '/events',
    icon: Star,
    description: '校园内外最新活动、讲座、比赛',
    category: 'activity',
    type: 'activity',
  },
  {
    title: '查课表',
    path: '/course-table',
    icon: Calendar,
    description: '一键查询个人课表，支持多学期',
    category: 'function',
    type: 'function',
  },
  {
    title: '教务系统',
    path: 'http://jwxt.hubu.edu.cn/jsxsd/',
    icon: Calendar,
    description: '湖大萧云官方教务系统，查成绩/选课',
    category: 'function',
    type: 'function',
  },
  {
    title: '快递代拿',
    path: '/express',
    icon: Van,
    description: '校内快递代拿服务，安全便捷',
    category: 'service',
    type: 'service',
  },
  {
    title: '失物招领',
    path: '/lost-found',
    icon: Document,
    description: '失物/招领信息发布与查找',
    category: 'service',
    type: 'service',
  },
  {
    title: '跳蚤市场',
    path: '/market',
    icon: Document,
    description: '二手物品交易专区',
    category: 'service',
    type: 'service',
  },
  {
    title: 'WeLearn答案',
    path: '/welearn',
    icon: Document,
    description: 'U校园/WeLearn题库答案分享',
    category: 'service',
    type: 'service',
  },
]

// 根据关键词返回相关的“你可能想找”推荐项
function getRelatedQuickLinks(keyword: string) {
  if (!keyword.trim()) return []
  const kw = keyword.trim().toLowerCase()
  // 只要标题或描述包含关键词就推荐
  return quickLinks.filter(item =>
    item.title.toLowerCase().includes(kw) ||
    (item.description && item.description.toLowerCase().includes(kw))
  )
}

function navigateToQuick(path: string) {
  if (path.startsWith('http')) {
    window.open(path, '_blank')
  } else {
    router.push(path)
  }
}

import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { 
  ArrowLeft, 
  Search, 
  Clock, 
  Close, 
  ArrowRight,
  Calendar,
  Van,
  Document,
  Star
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { 
  searchAll, 
  getHotSearches, 
  getSearchHistory, 
  saveSearchHistory,
  deleteSearchHistory,
  incrementSearchCount,
  type SearchResult,
  type SearchParams
} from '@/api/search'

const router = useRouter()
const route = useRoute()

// 搜索相关状态
const searchKeyword = ref('')
const showSuggestions = ref(true)
const loading = ref(false)
const results = ref<SearchResult[]>([])
const total = ref(0)
const activeCategory = ref<'all' | 'function' | 'dining' | 'navigation' | 'forum' | 'activity' | 'announcement'>('all')
const sortBy = ref('relevance')

// 分页参数
const pagination = ref({
  current: 1,
  size: 20
})

// 搜索建议数据
const hotSearches = ref<string[]>([])
const searchHistory = ref<string[]>([])

// 计算属性
const filteredResults = computed(() => {
  let filtered = results.value
  if (activeCategory.value !== 'all') {
    filtered = filtered.filter(item => item.category === activeCategory.value)
  }
  // 在有关键词时，将相关“你可能想找”插入结果顶部
  if (searchKeyword.value.trim()) {
    const related = getRelatedQuickLinks(searchKeyword.value)
    // 用特殊字段标记，避免与真实搜索结果冲突
    const mapped = related.map(item => ({
      ...item,
      id: 'quicklink-' + item.path,
      isQuickLink: true,
      hot: false,
      viewCount: undefined
    }))
    return [...mapped, ...filtered]
  }
  return filtered
})

// 推荐页面计算属性
const recommendedPages = computed(() => {
  if (searchKeyword.value.trim()) {
    // 基于关键词的推荐
    const related = getRelatedQuickLinks(searchKeyword.value)
    if (related.length > 0) {
      return related.slice(0, 6) // 最多显示6个
    }
  }
  // 默认推荐最热门的页面
  return quickLinks.slice(0, 6)
})

// 监听搜索关键词变化
watch(searchKeyword, (newValue) => {
  if (newValue.trim()) {
    showSuggestions.value = false
  } else {
    showSuggestions.value = true
    results.value = []
    total.value = 0
  }
})

// 方法
const onSearchInput = () => {
  // 搜索输入处理逻辑在watch中处理
}

const performSearch = async () => {
  if (!searchKeyword.value.trim()) return

  showSuggestions.value = false
  loading.value = true

  try {
    // 搜索参数
    const params: SearchParams = {
      keyword: searchKeyword.value,
      current: pagination.value.current,
      size: pagination.value.size,
      category: activeCategory.value === 'all' ? undefined : activeCategory.value,
      sortBy: sortBy.value as 'relevance' | 'time' | 'popularity'
    }

    // 调用搜索API
    const response = await searchAll(params)
    results.value = response.data.data?.records || []
    total.value = response.data.data?.total || 0

    // 保存搜索历史和增加计数（并行执行）
    await Promise.all([
      saveSearchHistory(searchKeyword.value).catch(console.error),
      incrementSearchCount(searchKeyword.value).catch(console.error)
    ])

    // 更新本地搜索历史
    await loadSearchHistory()

  } catch (error) {
    console.error('搜索失败:', error)
    ElMessage.error('搜索失败，请稍后重试')
    // 搜索失败时也显示推荐页面
    results.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const searchTag = (tag: string) => {
  searchKeyword.value = tag
  performSearch()
}

const removeHistory = async (index: number) => {
  const keyword = searchHistory.value[index]
  try {
    await deleteSearchHistory(keyword)
    // 从本地数组移除
    searchHistory.value.splice(index, 1)
    // 更新本地存储
    localStorage.setItem('search_history', JSON.stringify(searchHistory.value))
  } catch (error) {
    console.error('删除搜索历史失败:', error)
    // 即使API失败也要更新本地
    searchHistory.value.splice(index, 1)
    localStorage.setItem('search_history', JSON.stringify(searchHistory.value))
    ElMessage.warning('删除搜索历史失败，仅从本地移除')
  }
}

const filterResults = () => {
  // 重新搜索以应用分类筛选
  if (searchKeyword.value.trim()) {
    performSearch()
  }
}

const navigateToResult = (result: SearchResult) => {
  if (result.path.startsWith('http')) {
    window.open(result.path, '_blank')
  } else {
    router.push(result.path)
  }
}

const getResultIcon = (type: string) => {
  const iconMap = {
    function: Calendar,
    service: Van,
    content: Document,
    post: Document,
    activity: Star,
    announcement: Star
  }
  return iconMap[type as keyof typeof iconMap] || Star
}

const getResultTypeText = (type: string) => {
  const typeMap = {
    function: '功能',
    service: '服务', 
    content: '内容',
    post: '帖子',
    activity: '活动',
    announcement: '公告'
  }
  return typeMap[type as keyof typeof typeMap] || '其他'
}

const getCategoryText = (category: string) => {
  const categoryMap = {
    function: '功能区',
    dining: '点餐区',
    navigation: '导航区',
    forum: '论坛',
    activity: '活动',
    announcement: '公告'
  }
  return categoryMap[category as keyof typeof categoryMap] || '其他'
}

const highlightKeyword = (text: string) => {
  if (!searchKeyword.value.trim()) return text
  
  const keyword = searchKeyword.value.trim()
  const regex = new RegExp(`(${keyword})`, 'gi')
  return text.replace(regex, '<mark>$1</mark>')
}

// 分页处理函数
const handlePageChange = (page: number) => {
  pagination.value.current = page
  performSearch()
}

const handleSizeChange = (size: number) => {
  pagination.value.size = size
  pagination.value.current = 1
  performSearch()
}

// 加载热门搜索
const loadHotSearches = async () => {
  try {
    const response = await getHotSearches()
    hotSearches.value = response.data.data || []
    
    // 如果后端没有返回热门搜索，使用默认数据
    if (hotSearches.value.length === 0) {
      hotSearches.value = [
        '课表查询', '教务系统', '校园兼职', '快递代拿', 
        '失物招领', '跳蚤市场', 'WeLearn答案', '湖大夜市',
        '校园卡办理', '驾校报名', '黑卡权益', '湖大论坛'
      ]
    }
  } catch (error) {
    console.error('获取热门搜索失败:', error)
    // 使用默认热门搜索
    hotSearches.value = [
      '课表查询', '教务系统', '校园兼职', '快递代拿', 
      '失物招领', '跳蚤市场', 'WeLearn答案', '湖大夜市',
      '校园卡办理', '驾校报名', '黑卡权益', '湖大论坛'
    ]
  }
}

// 加载搜索历史
const loadSearchHistory = async () => {
  try {
    const response = await getSearchHistory()
    searchHistory.value = response.data.data || []
    
    // 如果后端没有返回数据，尝试从本地存储加载
    if (searchHistory.value.length === 0) {
      const localHistory = localStorage.getItem('search_history')
      if (localHistory) {
        try {
          searchHistory.value = JSON.parse(localHistory)
        } catch (parseError) {
          console.error('解析本地搜索历史失败:', parseError)
        }
      }
    } else {
      // 同时更新本地存储
      localStorage.setItem('search_history', JSON.stringify(searchHistory.value))
    }
  } catch (error) {
    console.error('获取搜索历史失败:', error)
    // 从本地存储加载
    const localHistory = localStorage.getItem('search_history')
    if (localHistory) {
      try {
        searchHistory.value = JSON.parse(localHistory)
      } catch (parseError) {
        console.error('解析本地搜索历史失败:', parseError)
        searchHistory.value = []
      }
    }
  }
}

// 生命周期
onMounted(() => {
  // 从URL参数获取搜索关键词
  const query = route.query.q as string
  if (query) {
    searchKeyword.value = query
    performSearch()
  }
  
  // 加载搜索相关数据
  loadHotSearches()
  loadSearchHistory()
})
</script>

<style scoped>
.quick-links-title {
  font-size: 15px;
  color: #007750;
  font-weight: 600;
}
.search-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.search-header {
  display: flex;
  align-items: center;
  padding: 16px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  gap: 12px;
}

.back-btn {
  flex-shrink: 0;
}

.search-input-wrapper {
  flex: 1;
}

.search-input {
  --el-input-border-radius: 20px;
}

.search-icon {
  cursor: pointer;
  color: #409eff;
}

.search-suggestions {
  padding: 16px;
}

.suggestion-section {
  margin-bottom: 24px;
}

.suggestion-section h4 {
  font-size: 14px;
  font-weight: 600;
  color: #606266;
  margin: 0 0 12px 0;
}

.suggestion-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.suggestion-tag {
  cursor: pointer;
  background: #f4f4f5;
  border: 1px solid #e1e3e9;
  color: #606266;
}

.suggestion-tag:hover {
  background: #409eff;
  border-color: #409eff;
  color: #fff;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.history-item {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  background: #fff;
  border-radius: 8px;
  border: 1px solid #ebeef5;
  cursor: pointer;
  gap: 8px;
}

.history-item:hover {
  background: #f8f9fa;
}

.history-item span {
  flex: 1;
  font-size: 14px;
  color: #606266;
}

.delete-icon {
  color: #c0c4cc;
  cursor: pointer;
}

.delete-icon:hover {
  color: #f56c6c;
}

.search-results {
  padding: 16px;
}

.loading-section {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
}

.empty-results {
  background: #fff;
  padding: 40px 20px;
  border-radius: 8px;
  text-align: center;
}

.search-tips {
  margin-top: 20px;
  text-align: left;
}

.search-tips h4 {
  font-size: 14px;
  font-weight: 600;
  color: #606266;
  margin: 0 0 8px 0;
}

.search-tips ul {
  margin: 0;
  padding-left: 20px;
}

.search-tips li {
  font-size: 13px;
  color: #909399;
  margin-bottom: 4px;
}

.results-list {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #ebeef5;
}

.results-count {
  font-size: 14px;
  color: #606266;
}

.result-categories {
  border-bottom: 1px solid #ebeef5;
}

.result-items {
  max-height: 60vh;
  overflow-y: auto;
}

.result-item {
  display: flex;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f5f7fa;
  cursor: pointer;
  transition: background-color 0.3s;
  gap: 12px;
}

.result-item:hover {
  background: #f8f9fa;
}

.result-item:last-child {
  border-bottom: none;
}

.result-icon {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f4f4f5;
  border-radius: 8px;
  color: #409eff;
  flex-shrink: 0;
}

.result-content {
  flex: 1;
  min-width: 0;
}

.result-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 4px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.result-description {
  font-size: 13px;
  color: #606266;
  margin: 0 0 8px 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.result-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.result-category {
  font-size: 12px;
  color: #409eff;
  background: #ecf5ff;
  padding: 2px 6px;
  border-radius: 4px;
}

.result-type {
  font-size: 12px;
  color: #909399;
  background: #f4f4f5;
  padding: 2px 6px;
  border-radius: 4px;
}

.hot-badge {
  font-size: 11px;
  color: #fff;
  background: #f56c6c;
  padding: 2px 6px;
  border-radius: 4px;
}

.view-count {
  font-size: 11px;
  color: #909399;
  background: #f4f4f5;
  padding: 2px 6px;
  border-radius: 4px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  padding: 20px;
  border-top: 1px solid #ebeef5;
  background: #fafafa;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.arrow-right {
  color: #c0c4cc;
  flex-shrink: 0;
}

:deep(mark) {
  background: #ffd700;
  padding: 0 2px;
  border-radius: 2px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .results-header {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }
  
  .result-item {
    padding: 12px;
  }
  
  .result-title {
    font-size: 15px;
  }
  
  .result-description {
    font-size: 12px;
  }
}

/* 推荐页面样式 */
.recommended-pages {
  margin-top: 20px;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
}

.recommended-title {
  font-size: 16px;
  font-weight: 600;
  color: #007750;
  margin: 0 0 16px 0;
}

.recommended-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 12px;
}

.recommended-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  gap: 12px;
}

.recommended-item:hover {
  border-color: #007750;
  background: #f0f9ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 119, 80, 0.1);
}

.recommended-icon {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e6f4ef;
  border-radius: 6px;
  color: #007750;
  flex-shrink: 0;
}

.recommended-content {
  flex: 1;
  min-width: 0;
}

.recommended-item-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 4px 0;
}

.recommended-item-desc {
  font-size: 12px;
  color: #606266;
  margin: 0;
  line-height: 1.3;
}

@media (max-width: 768px) {
  .recommended-grid {
    grid-template-columns: 1fr;
  }
  
  .recommended-item {
    padding: 10px;
  }
}
</style>
