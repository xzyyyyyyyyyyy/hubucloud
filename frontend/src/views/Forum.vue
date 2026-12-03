<template>
  <div class="forum-page">
    <h1>
      <el-icon class="main-icon"><UserFilled /></el-icon>
      湖大萧云QQ群导航
    </h1>
    <div class="group-list">
      <div class="group-item" v-for="(group, index) in groups" :key="index">
        <a :href="group.link" target="_blank">
          <el-icon class="group-icon">
            <component :is="getIcon(group.name)" />
          </el-icon>
          <span class="group-name">{{ group.name }}</span>
        </a>
      </div>
    </div>
  </div>
</template>

<script setup>
import {
  UserFilled, User, Basketball, Football, ChatLineRound, Film,
  Goods, Van, Avatar, Iphone, Headset, Microphone, Medal, 
  MagicStick, Flag, Promotion, IceCreamRound, Coin, Box
} from '@element-plus/icons-vue'

const iconMap = [
  // 体育相关
  { keywords: ['篮球'], icon: Basketball },
  { keywords: ['足球'], icon: Football },
  { keywords: ['羽球', '羽毛球'], icon: Medal },
  { keywords: ['乒乓球'], icon: MagicStick },
  { keywords: ['台球'], icon: Coin },
  { keywords: ['排球'], icon: Flag },
  // 游戏相关
  { keywords: ['游戏', '桌游'], icon: IceCreamRound },
  // 运动健身
  { keywords: ['健身'], icon: Avatar },
  // 学习相关
  { keywords: ['练车'], icon: Promotion },
  // 拼车/代拿
  { keywords: ['拼车'], icon: Van },
  { keywords: ['代拿'], icon: Goods },
  // 娱乐
  { keywords: ['ktv'], icon: Headset },
  { keywords: ['电影'], icon: Film },
  { keywords: ['声乐'], icon: Microphone },
  { keywords: ['网吧'], icon: Iphone },
  // 交友、恋爱
  { keywords: ['恋爱', '交友'], icon: ChatLineRound },
  // 密室逃脱
  { keywords: ['密室'], icon: Box },
]

// 返回对应图标组件
function getIcon(name) {
  for (const { keywords, icon } of iconMap) {
    if (keywords.some(k => name.includes(k))) return icon
  }
  return User // 默认图标
}

const groups = [
  { name: '湖大萧云游戏交流群', link: '#' },
  { name: '湖大萧云代拿群', link: '#' },
  { name: '湖大萧云桌游群', link: '#' },
  { name: '湖大萧云拼车群', link: '#' },
  { name: '湖大萧云健身群', link: '#' },
  { name: '湖大萧云羽球群', link: '#' },
  { name: '湖大萧云篮球群', link: '#' },
  { name: '湖大萧云恋爱交友群', link: '#' },
  { name: '湖大萧云足球群', link: '#' },
  { name: '湖大萧云ktv群', link: '#' },
  { name: '湖大萧云声乐群', link: '#' },
  { name: '湖大萧云电影群', link: '#' },
  { name: '湖大萧云台球群', link: '#' },
  { name: '湖大萧云乒乓球群', link: '#' },
  { name: '湖大萧云密室逃脱群', link: '#' },
  { name: '湖大萧云练车群', link: '#' },
  { name: '湖大萧云网吧群', link: '#' },
  { name: '湖大萧云排球群', link: '#' }
]
</script>

<style scoped>
.forum-page {
  padding: 24px;
  max-width: 900px;
  margin: 0 auto;
  background: linear-gradient(135deg, #e0f7fa 0%, #f5fff7 100%);
  min-height: 100vh;
}

h1 {
  text-align: center;
  margin-bottom: 32px;
  font-size: 2rem;
  color: #007750;
  font-weight: bold;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
}
.main-icon {
  font-size: 2.2rem;
  vertical-align: middle;
  color: #30c39e;
  animation: icon-bounce 1s infinite alternate;
}
@keyframes icon-bounce {
  to { transform: translateY(-8px);}
}

.group-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 22px;
}
.group-item {
  background: #fff;
  padding: 18px 12px;
  border-radius: 14px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.09);
  text-align: left;
  transition: box-shadow 0.18s, transform 0.18s;
  border: 2px solid #e6f7ef;
  position: relative;
}
.group-item:hover {
  box-shadow: 0 4px 20px rgba(0,0,0,0.14);
  transform: translateY(-4px) scale(1.04);
  border-color: #30c39e;
}

a {
  color: #007750;
  text-decoration: none;
  font-size: 1.1rem;
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 500;
  transition: color 0.18s;
}
a:hover {
  color: #30c39e;
}
.group-icon {
  font-size: 1.7rem;
  color: #30c39e;
}
.group-name {
  flex: 1;
  word-break: break-all;
}
</style>
