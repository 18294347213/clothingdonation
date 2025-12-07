<template>
  <div class="home-container">
    <!-- 统计待处理记录的条数 -->
    <div class="pending-donation-tip dynamic-message">
      <i class="fa fa-heart"></i>
      <span v-if="receivedPendingCount === 0">❤️ 目前没有待处理的捐赠记录</span>
      <span v-else>👕 您有 {{ receivedPendingCount }} 条待处理的捐赠记录</span>
    </div>
    <!-- 新增：快速通道区域 -->
    <section class="quick-access">
      <div class="access-container">
        
        <h3>快速通道</h3>
        <div class="access-grid">

          <!-- 衣物捐赠管理 -->
          <div 
            class="access-card" 
            @click="navigateTo('donation')"
          >
            <div class="card-icon">
              <img 
                src="@/assets/img_3.jpg" 
                alt="衣物捐赠管理" 
                class="card-image"
              >
            </div>
            <h4>衣物捐赠管理</h4>
            <p>管理衣物的捐赠</p>
          </div>

          <!-- 衣物分配管理 -->
          <div 
            class="access-card" 
            @click="navigateTo('allocation')"
          >
            <div class="card-icon">
              <img 
                src="@/assets/img_3.jpg" 
                alt="衣物分配管理" 
                class="card-image"
              >
            </div>
            <h4>衣物分配管理</h4>
            <p>管理衣物的分配</p>
          </div>

          <!-- 合作伙伴管理 -->
          <div 
            class="access-card" 
            @click="navigateTo('partner')"
          >
            <div class="card-icon">
              <img 
                src="@/assets/img_3.jpg" 
                alt="合作伙伴管理" 
                class="card-image"
              >
            </div>
            <h4>合作伙伴管理</h4>
            <p>管理合作伙伴</p>
          </div>

          <!-- 成功案例管理 -->
          <div 
            class="access-card" 
            @click="navigateTo('story')"
          >
            <div class="card-icon">
              <img 
                src="@/assets/img_3.jpg" 
                alt="成功案例管理" 
                class="card-image"
              >
            </div>
            <h4>成功案例管理</h4>
            <p>管理成功案例</p>
          </div>
        </div>
      </div>
    </section>


      <!-- 轮播图 -->
    <section class="partner-carousel">
    <div class="carousel-container">
      <div class="carousel-wrapper">
        <!-- 轮播图片容器，通过 transform 控制位移 -->
        <div 
          class="carousel-inner"
          :style="{ transform: `translateX(${-currentIndex * 100}%)` }"
        >
          <!-- 遍历图片数组生成轮播项 -->
          <div 
            class="carousel-item"
            v-for="(img, index) in partnerImgs" 
            :key="index"
          >
            <img 
              :src="img" 
              alt="合作伙伴" 
              class="carousel-image"
            >
          </div>
        </div>
      </div>

      <!-- 导航按钮 -->
      <button class="carousel-btn prev-btn" @click="prev">
        <span class="arrow"></span>
      </button>
      <button class="carousel-btn next-btn" @click="next">
        <span class="arrow"></span>
      </button>
    </div>
  </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const receivedPendingCount = ref(0) // 响应式变量存储待处理数量


// 顶部添加图片导入
import icon2 from '@/assets/gongyi_1.png'
import icon3 from '@/assets/gongyi_2.png'
import icon4 from '@/assets/gongyi_3.png'

// 修改后的partnerImgs定义
const partnerImgs = ref([
  icon2, 
  icon3,  // 实际使用时请替换为不同图片
  icon4
])

const currentIndex = ref(0)
const interval = ref<number | null>(null)

// 自动轮播
const startAutoPlay = () => {
  interval.value = setInterval(() => {
    next() // 调用下一张方法
  }, 2000) // 2秒间隔
}


// 切换上一张
const prev = () => {
  currentIndex.value = (currentIndex.value - 1 + partnerImgs.value.length) % partnerImgs.value.length
}

// 切换下一张
const next = () => {
  currentIndex.value = (currentIndex.value + 1) % partnerImgs.value.length
}


// 生命周期钩子：挂载时启动自动轮播，卸载时停止
onMounted(() => {

  startAutoPlay()
  
  // 获取待处理捐赠数量
  fetchPendingCount()
})

// 定义获取待处理数量的函数
const fetchPendingCount = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/donation/pending-count')
    if (response.data.code === 200) {
      receivedPendingCount.value = response.data.data // 赋值给响应式变量
    } else {
      console.error('获取待处理数量失败:', response.data.message)
    }
  } catch (error) {
    console.error('网络请求失败:', error)
  }
}


// 导航方法
const navigateTo = (path: string) => {
  router.push(`/AdminHome/${path}`) // 匹配子路由路径
}
</script>

<style scoped>
/* 修改后的样式 */
.home-container {
  position: relative; /* 为子元素定位提供基准 */
  min-height: 100vh;
}
/* 快速通道区域 */
.quick-access {
  position: relative;
  margin-top: -33.5rem;
  margin-right: -30px;
  padding: 15px;
  display: flex;
  justify-content: flex-end;
}

.access-container {
  max-width: 900px;
  width: 100%;
  margin-right: 5%;
}

/* .stats{
  text-align: center;
  color: #f5fafb;
} */

.pending-donation-tip {
  position: absolute; /* 改为绝对定位 */
  top: -510px; /* 距顶部距离 */
  right: -130px; /* 初始右侧位置 */
  padding: 8px 14px;
  width: 20%; /* 自动宽度 */
  display: inline-flex; /* 保持内容紧凑 */
  transition: all 0.3s ease;
  background: #e8f5e9;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(74, 144, 226, 0.1);
  cursor: move; /* 可选：添加可移动光标提示 */
}

/* 如果要实现拖拽移动，可以添加这些交互样式 */
.pending-donation-tip:hover {
  background: #d4edda;
}
.pending-donation-tip:active {
  cursor: grabbing;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}
.dynamic-message:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.07);
}

.access-container h3 {
  text-align: center;
  font-size: 2rem;
  color: #f5fafb;
  margin-bottom: 0.5rem;
}

.access-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  padding: 15px;
}

.access-card {
  background: rgba(246, 248, 250, 0.95);
  border-radius: 14px;
  padding: 18px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  cursor: pointer;
  text-align: center;
}

.access-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.card-icon {
  width: 70px;
  height: 70px;
  background: #e8f5e9;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 0.8rem;
  overflow: hidden;
}

.card-image {
  width: 135%;
  height: 135%;
  object-fit: contain;
  border-radius: 50%;
  transition: transform 0.3s ease;
}

.access-card:hover .card-image {
  transform: scale(1.05);
}

.access-card h4 {
  font-size: 1.1rem;
  color: #2c7d59;
  margin-bottom: 0.5rem;
}

.access-card p {
  color: #666;
  font-size: 0.85rem;
  line-height: 1.3;
  margin: 0;
}

/* 响应式调整 */
@media (max-width: 1200px) {
 .quick-access {
    margin-right: 30px;
  }
  
 .access-container {
    max-width: 800px;
  }
  
 .access-grid {
    gap: 18px;
  }
}

@media (max-width: 1024px) {
 .quick-access {
    justify-content: center;
    margin-right: 0;
  }
  
 .access-container {
    max-width: 650px;
  }
  
 .access-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 15px;
  }
}

@media (max-width: 768px) {
 .access-grid {
    grid-template-columns: 1fr;
  }
  
 .quick-access {
    margin-top: 1.5rem;
  }
  
 .access-container h3 {
    font-size: 1.8rem;
  }
}

/* 轮播图整体样式 */
.partner-carousel {
  max-width: 600px; /* 减小最大宽度 */
  width: 60%; /* 添加相对宽度，确保在小屏幕上也能正确缩放 */
  height: 250px; /* 稍微减小高度 */
  margin-left: 470px;
  position: relative;
  overflow: hidden;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.06);
  background: transparent;
}

.carousel-container {
  position: relative;
  height: 100%;
}

.carousel-wrapper {
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.carousel-inner {
  display: flex;
  height: 100%;
  transition: transform 0.5s ease;
}

.carousel-item {
  flex: 0 0 100%;
  height: 100%;
  min-width: 100%;
}

.carousel-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  margin: 0;
}

/* 纯 CSS 箭头按钮 */
.carousel-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(255, 255, 255, 0.9);
  border: none;
  border-radius: 50%;
  width: 40px;
  height: 40px;
  cursor: pointer;
  z-index: 10;
  transition: opacity 0.3s ease;
}

.prev-btn {
  left: 10px; /* 调整按钮位置 */
}

.next-btn {
  right: 10px; /* 调整按钮位置 */
}

/* 左侧箭头 */
.prev-btn .arrow {
  position: relative;
  width: 12px;
  height: 2px;
  background: #2c7d59;
  display: block;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%) rotate(-45deg);
}

.prev-btn .arrow::after {
  content: '';
  position: absolute;
  width: 12px;
  height: 2px;
  background: #2c7d59;
  transform: rotate(90deg);
}

/* 右侧箭头 */
.next-btn .arrow {
  position: relative;
  width: 12px;
  height: 2px;
  background: #2c7d59;
  display: block;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%) rotate(45deg);
}

.next-btn .arrow::after {
  content: '';
  position: absolute;
  width: 12px;
  height: 2px;
  background: #2c7d59;
  transform: rotate(-90deg);
}

.carousel-btn:hover {
  opacity: 0.8;
}

/* 响应式调整 */
@media (max-width: 768px) {
 .partner-carousel {
    margin: 2rem auto;
    height: 150px;
    width: 90%; /* 在小屏幕上使用更大的宽度 */
  }

 .carousel-btn {
    width: 35px;
    height: 35px;
  }
}

/* 待处理捐赠提示样式 */
.pending-donation-tip {
  position: relative;
  margin-top: 500px;
  margin-left: 500px;
  padding: 12px 20px;
  max-width: 900px;
  display: flex;
  align-items: center;
  gap: 8px;
  background: #e8f5e9; /* 浅绿色背景 */
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(74, 144, 226, 0.1);
}

.pending-donation-tip .fa-exclamation-circle {
  color: #2c7d59; /* 深绿色图标 */
  font-size: 1.2rem;
}

.count {
  font-weight: 600;
  color: #000000;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .pending-donation-tip {
    padding: 10px 15px;
    font-size: 0.9rem;
  }
}
</style>