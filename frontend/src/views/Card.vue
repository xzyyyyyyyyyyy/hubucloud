<template>
  <div class="card-page">
    <!-- 联通流量卡长图 -->
    <div class="card-image">
      <img src="/images/unicom-card.jpg" alt="中国联通流量卡" />
    </div>

    <!-- 定向流量说明 -->
    <div class="traffic-section">
      <h3 class="section-title">定向流量哪些应用能使用？</h3>
      
      <div class="app-list">
        <h4>腾讯系旗下APP主要有:</h4>
        <p>QQ、微信、应用宝、QQ浏览器、QQ音乐、QQ阅读、QQ输入法、QQ邮箱、腾讯新闻、腾讯视频、腾讯地图、腾讯微云、腾讯游戏、腾讯微视、微店、全民K歌等</p>
        
        <h4>阿里系旗下APP和业务有:</h4>
        <p>淘宝、天猫、支付宝、咸鱼、聚划算、一淘、蚂蚁金服、饿了么、口碑网、阿里云、中国雅虎、中国万网、优酷、土豆网、书旗小说、高德地图、飞猪、UC浏览器、菜鸟网络、墨迹天气等。</p>
        
        <h4>头条系app有:</h4>
        <p>抖音短视频、火山小视频、西瓜视频、悟空问答、头条号、多闪、懂车帝、前内涵段子、皮皮虾、faceu激萌、图虫、快看漫画、TopBuzz、 musical.ly、TopBuzz Video、Tiktok、NewsRepublic 等</p>
      </div>
    </div>
    
    <!-- 二维码 -->
    <div class="qr-code">
      <img src="/images/unicom-qr.jpg" alt="扫码免费领1年视频会员" />
      <p>扫码免费领1年视频会员</p>
    </div>
    
    <!-- 资费说明 -->
    <div class="price-section">
      <h3>中国联通校园卡/流量卡</h3>
      <ul>
        <li>月租39元 无合约 随时可注销</li>
        <li>+7元附带校园网</li>
        <li>办理中国联通流量卡/校园卡附赠价值499元萧云黑卡</li>
      </ul>
    </div>
  </div>
</template>

<script setup>
// 可以添加相关逻辑
</script>

<style scoped>
.card-page {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.card-image img {
  width: 100%;
  border-radius: 8px;
  margin-bottom: 20px;
}

.section-title {
  font-size: 18px;
  color: #333;
  margin-bottom: 15px;
  padding-bottom: 8px;
  border-bottom: 1px solid #eee;
}

.app-list h4 {
  font-size: 16px;
  color: #007750;
  margin: 15px 0 5px 0;
}

.app-list p {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 15px;
}

.qr-code {
  text-align: center;
  margin: 30px 0;
}

.qr-code img {
  width: 200px;
  height: 200px;
  margin-bottom: 10px;
}

.price-section {
  background: #f7f9fc;
  padding: 20px;
  border-radius: 8px;
  margin-top: 20px;
}

.price-section h3 {
  font-size: 18px;
  color: #333;
  margin-bottom: 15px;
}

.price-section ul {
  padding-left: 20px;
}

.price-section li {
  font-size: 15px;
  color: #666;
  line-height: 1.8;
}
</style>