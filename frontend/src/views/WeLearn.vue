<template>
  <div class="welearn-page">
    <div class="header">
      <h1>WeLearn & U校园参考答案</h1>
      <p>提供视听说和综合教程的参考答案链接</p>
    </div>
    
    <div class="content">
      <div class="section">
        <h2>WeLearn 视听说</h2>
        <div class="links-grid">
          <div class="link-card" @click="openLink('https://mp.weixin.qq.com/s/29v5fWo_m3KF6rdHuhyqow')">
            <h3>视听说1</h3>
            <p>点击查看参考答案</p>
          </div>
          <div class="link-card" @click="openLink('https://mp.weixin.qq.com/s/4D9ZvTYd57Y2oSk_QuXY5g')">
            <h3>视听说2</h3>
            <p>点击查看参考答案</p>
          </div>
          <div class="link-card" @click="openLink('https://mp.weixin.qq.com/s/iFBRwXWAYU_N1BBfRdTFdQ')">
            <h3>视听说3</h3>
            <p>点击查看参考答案</p>
          </div>
          <div class="link-card" @click="openLink('https://mp.weixin.qq.com/s/3GRav8wwTXhbvNkK7hYHpA')">
            <h3>视听说4</h3>
            <p>点击查看参考答案</p>
          </div>
        </div>
      </div>

      <div class="section">
        <h2>U校园综合教程</h2>
        <div class="links-grid">
          <div class="link-card" @click="openLink('https://mp.weixin.qq.com/s/bt3VX9NUY0RnUHhxC00EOg')">
            <h3>综合教程1</h3>
            <p>点击查看参考答案</p>
          </div>
          <div class="link-card" @click="openLink('https://mp.weixin.qq.com/s/UiXuEv-ivcA8erNBphNUCw')">
            <h3>综合教程2</h3>
            <p>点击查看参考答案</p>
          </div>
          <div class="link-card" @click="openLink('https://mp.weixin.qq.com/s/6hI1npkO4lNPisYcT5Gn3A')">
            <h3>综合教程3</h3>
            <p>点击查看参考答案</p>
          </div>
          <div class="link-card" @click="openLink('https://mp.weixin.qq.com/s/TL-7gaiL-pftQQl_8kHSlg')">
            <h3>综合教程4</h3>
            <p>点击查看参考答案</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
function openLink(url: string) {
  window.open(url, '_blank');
}
</script>

<style scoped>
.welearn-page {
  padding: 20px;
}

.header {
  position: sticky;
  top: 0;
  z-index: 1000;
  text-align: center;
  margin-bottom: 40px;
}

.header h1 {
  color: #2c3e50;
  margin-bottom: 10px;
}

.header p {
  color: #7f8c8d;
  font-size: 18px;
}

.content {
  max-width: 1200px;
  margin: 0 auto;
}

.section {
  margin-bottom: 50px;
}

.section h2 {
  color: #2c3e50;
  margin-bottom: 20px;
}

.links-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
}

.link-card {
  background: white;
  border-radius: 10px;
  padding: 20px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  cursor: pointer;
  transition: transform 0.2s;
}

.link-card:hover {
  transform: translateY(-5px);
}

.link-card h3 {
  color: #2c3e50;
  margin-bottom: 10px;
}

.link-card p {
  color: #7f8c8d;
  font-size: 14px;
}
</style>