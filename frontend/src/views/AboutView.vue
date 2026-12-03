<template>
  <div class="about-page">
    <!-- 二级页面统一头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-button 
          :icon="ArrowLeft" 
          circle 
          @click="$router.back()"
          class="back-btn"
        />
        <span class="page-title">关于我们</span>
      </div>
      
      <div class="header-center">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索内容..."
          clearable
          class="search-input"
        >
          <template #append>
            <el-button :icon="Search" />
          </template>
        </el-input>
      </div>

      <div class="header-right">
        <el-button circle @click="goToProfile">
          <el-icon><User /></el-icon>
        </el-button>
        
        <el-button circle @click="goToAnnouncements">
          <el-icon><Notification /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 关于内容 -->
    <div class="about-content">
      <div class="hero-section">
        <div class="hero-bg">
          <div class="placeholder-image">湖大萧云校园</div>
        </div>
        <div class="hero-overlay">
          <h1 class="platform-title">湖大萧云云</h1>
          <p class="platform-subtitle">连接校园，服务学子</p>
        </div>
      </div>

      <div class="content-sections">
        <div class="section">
          <h2>平台介绍</h2>
          <p>湖大萧云云是专为湖大萧云师生打造的综合性校园服务平台，致力于为广大师生提供便捷、高效的校园生活服务。</p>
          <p>我们整合了校园内外的各类资源，包括学习交流、生活服务、就业信息、娱乐活动等，让校园生活更加丰富多彩。</p>
        </div>

        <div class="section">
          <h2>核心功能</h2>
          <div class="features-grid">
            <div class="feature-card">
              <div class="feature-icon">🎓</div>
              <h3>学习服务</h3>
              <p>课表查询、成绩查看、学习交流</p>
            </div>
            <div class="feature-card">
              <div class="feature-icon">💼</div>
              <h3>就业服务</h3>
              <p>校园兼职、求职招聘、就业指导</p>
            </div>
            <div class="feature-card">
              <div class="feature-icon">🍔</div>
              <h3>生活服务</h3>
              <p>校园美食、快递代取、失物招领</p>
            </div>
            <div class="feature-card">
              <div class="feature-icon">🎉</div>
              <h3>社交娱乐</h3>
              <p>校园论坛、活动发布、兴趣社群</p>
            </div>
          </div>
        </div>

        <div class="section">
          <h2>联系我们</h2>
            <div class="contact-item">
              <el-icon><Phone /></el-icon>
              <span>电话：000-0000-0000</span>
            </div>
            <div class="contact-item">
              <el-icon><ChatRound /></el-icon>
              <span>邮箱：contact@example.com</span>
            </div>
            <div class="contact-item">
              <el-icon><ChatRound /></el-icon>
              <span>客服QQ：000000000</span>
            </div>
          </div>
        </div>

        <div class="section">
          <h2>版本信息</h2>
          <div class="version-info">
            <p><strong>当前版本：</strong>v1.1.0</p>
            <p><strong>更新时间：</strong>2025年9月11日</p>
            <p><strong>开发团队：</strong>湖大萧云云开发组</p>
          </div>
        </div>
      </div>
    </div>

    <div class="footer">
      <p>&copy; 2025 湖大萧云云. All rights reserved.</p>
    </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { 
  ArrowLeft, 
  Search, 
  User,
  Notification,
  LocationFilled,
  Phone,
  ChatRound
} from '@element-plus/icons-vue'

const router = useRouter()
const searchKeyword = ref('')

const goToProfile = () => {
  router.push('/profile')
}

const goToAnnouncements = () => {
  router.push('/announcements')
}
</script>

<style scoped>
.about-page {
  padding: 0;
  background: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: white;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.back-btn {
  color: #606266;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.header-center {
  flex: 1;
  display: flex;
  justify-content: center;
  max-width: 400px;
  margin: 0 20px;
}

.search-input {
  width: 100%;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.about-content {
  padding: 0;
}

.hero-section {
  position: relative;
  height: 300px;
  overflow: hidden;
}

.hero-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

.placeholder-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  background: linear-gradient(45deg, #f0f0f0, #e0e0e0);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: #666;
  border-radius: 8px;
}

.hero-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(0,119,80,0.8) 0%, rgba(0,168,107,0.8) 100%);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: white;
}

.platform-title {
  font-size: 48px;
  font-weight: bold;
  margin: 0 0 16px 0;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.3);
}

.platform-subtitle {
  font-size: 20px;
  margin: 0;
  opacity: 0.9;
}

.content-sections {
  padding: 40px 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.section {
  background: white;
  border-radius: 12px;
  padding: 32px;
  margin-bottom: 32px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.section h2 {
  color: #303133;
  font-size: 24px;
  font-weight: 600;
  margin: 0 0 20px 0;
  border-bottom: 2px solid #007750;
  padding-bottom: 10px;
}

.section p {
  color: #606266;
  line-height: 1.8;
  font-size: 16px;
  margin: 0 0 16px 0;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 24px;
  margin-top: 24px;
}

.feature-card {
  text-align: center;
  padding: 24px;
  border: 2px solid #f0f0f0;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.feature-card:hover {
  border-color: #007750;
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,119,80,0.1);
}

.feature-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.feature-card h3 {
  color: #303133;
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 12px 0;
}

.feature-card p {
  color: #606266;
  font-size: 14px;
  margin: 0;
}

.contact-info {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 16px;
  color: #606266;
}

.contact-item .el-icon {
  color: #007750;
  font-size: 20px;
}

.version-info p {
  font-size: 16px;
  margin: 8px 0;
}

.footer {
  background: #303133;
  color: white;
  text-align: center;
  padding: 32px 20px;
}

.footer p {
  margin: 0;
  font-size: 14px;
  opacity: 0.8;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .platform-title {
    font-size: 36px;
  }
  
  .platform-subtitle {
    font-size: 16px;
  }
  
  .content-sections {
    padding: 20px 12px;
  }
  
  .section {
    padding: 24px;
    margin-bottom: 20px;
  }
  
  .features-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
}
</style>
