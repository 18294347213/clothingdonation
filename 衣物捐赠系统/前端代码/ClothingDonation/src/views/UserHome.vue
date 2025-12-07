<template>
  <div class="home-page">
    <!-- 环保标语 -->
    <section class="eco-slogan">
      <div class="slogan-content">
        <h2>环保从衣物开始</h2>
        <p>让每件旧衣都成为————地球可持续的起点</p>
      </div>
    </section>

    <!-- 快速通道 -->
    <section class="quick-access">
      <div class="access-container">
        <h3>快速通道</h3>
        <div class="access-grid">
          <div class="access-card" @click="navigateTo('donate-clothes')">
            <div class="card-icon">
              <img src="@/assets/icon_1.jpg" alt="捐赠衣物" class="card-image">
            </div>
            <h4>捐赠衣物</h4>
            <p>将闲置衣物捐赠给需要的人</p>
          </div>
          
          <div class="access-card" @click="navigateTo('donate-records')">
            <div class="card-icon">
              <img src="@/assets/icon_3.jpg" alt="捐赠记录" class="card-image">
            </div>
            <h4>捐赠记录</h4>
            <p>查看您的历史捐赠信息</p>
          </div>
          
          <div class="access-card" @click="navigateTo('donate-success')">
            <div class="card-icon">
              <img src="@/assets/img_3.jpg" alt="成功案例" class="card-image">
            </div>
            <h4>成功案例</h4>
            <p>查看我们的捐赠成果</p>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const navigateTo = (path) => {
  router.push(`/${path}`)
}
</script>

<style scoped>
/* 整体页面样式 */
.home-page {
  height: 100vh;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

/* 卡片图片样式 */
.card-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.access-card:hover .card-image {
  transform: scale(1.1); /* 悬停时图片放大效果 */
}

/* 环保标语 */
.eco-slogan {
  position: fixed; 
  top: 8vh; 
  left: 0; 
  width: 100%; 
  height: 30vh;
  background: linear-gradient(135deg, #3a8d6e 0%, #2c7d59 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
  overflow: hidden;
}

.slogan-content {
  text-align: center;
  color: white;
  z-index: 1;
  padding: 10px;
  max-width: 1200px;
}

/* 主标题样式优化 */
.slogan-content h2 {
  font-family: 'Arial Black', sans-serif;
  font-size: clamp(1rem, 7vw, 4rem);
  margin-bottom: 7rem;
  line-height: 0.4;
  letter-spacing: -1px;
  font-weight: 900;
  transform: translateY(0);
  animation: float 3s infinite ease-in-out;
}

/* 副标题样式优化 */
.slogan-content p {
  font-family: 'Segoe UI', sans-serif;
  font-size: clamp(1.2rem, 3vw, 2rem);
  font-weight: 300;
  line-height: 1.6;
  max-width: 800px;
  margin: -80px auto 15px;  /* 上移10px + 下边距15px */
  opacity: 1;
  transform: translateY(0);
  animation: fadeUp 2s ease-out forwards;
}

/* 主标题浮动动画 */
@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

/* 副标题淡入上移动画 */
@keyframes fadeUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 快速通道区域 */
.quick-access {
  position: fixed; 
  top: 20vh; 
  left: -24px; 
  width: 100%; 
  height: 80vh;
  background: #f8fafc;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px; /* 减小内边距 */
  z-index: 99;
}

/* 快速通道容器 */
.access-container {
  max-width: 1200px;
  width: 100%;
}

.access-container h3 {
  text-align: center;
  font-size: 2.5rem; /* 减小标题字体 */
  color: #2c7d59;
  margin-bottom: 1.5rem; /* 减小底部间距 */
}

.access-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px; /* 调整间距 */
}

.access-card {
  background: white;
  border-radius: 16px; /* 减小圆角 */
  padding: 37px; /* 减小内边距 */
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08); /* 调整阴影 */
  transition: all 0.3s ease;
  cursor: pointer;
  text-align: center;
}

.access-card:hover {
  transform: translateY(-5px); /* 减小悬浮高度 */
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.12);
}

.card-icon {
  width: 80px; /* 减小图标容器大小 */
  height: 80px;
  background: #e8f5e9;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 0.8rem; /* 减小底部间距 */
  overflow: hidden; /* 确保图片不会超出圆形区域 */
}

.card-icon i {
  font-size: 2rem; /* 减小图标大小 */
  color: #3a8d6e;
}

.access-card h4 {
  font-size: 1.3rem; /* 减小标题字体 */
  color: #2c7d59;
  margin-bottom: 0.5rem; /* 减小底部间距 */
}

.access-card p {
  color: #666;
  font-size: 0.9rem; /* 减小描述字体 */
  line-height: 1.4;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .slogan-content h2 {
    font-size: 3.5rem;
  }

  .slogan-content p {
    font-size: 1.8rem;
  }
}

@media (max-width: 992px) {
  .access-grid {
    grid-template-columns: 1fr;
    max-width: 600px;
    margin: 0 auto;
  }

  .access-card {
    padding: 20px; /* 适当增加移动设备的内边距 */
  }

  .slogan-content h2 {
    font-size: 3rem;
  }

  .slogan-content p {
    font-size: 1.5rem;
  }
}

@media (max-width: 768px) {
  .slogan-content h2 {
    font-size: 2.5rem;
  }

  .slogan-content p {
    font-size: 1.2rem;
  }

  .access-container h3 {
    font-size: 2rem;
    margin-bottom: 1.5rem;
  }

  .card-icon {
    width: 50px;
    height: 50px;
  }

  .card-icon i {
    font-size: 1.8rem;
  }

  .access-card h4 {
    font-size: 1.2rem;
  }

  .access-card p {
    font-size: 0.85rem;
  }
}

@media (max-width: 480px) {
  .slogan-content h2 {
    font-size: 2rem;
  }

  .slogan-content p {
    font-size: 1rem;
  }

  .access-container h3 {
    font-size: 1.8rem;
  }

  .access-card {
    padding: 15px;
  }

  .card-icon {
    width: 45px;
    height: 45px;
  }

  .card-icon i {
    font-size: 1.6rem;
  }
}
</style>