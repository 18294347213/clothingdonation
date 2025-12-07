<template>
  <div class="app-container">
    <!-- 头部 -->
    <header class="app-header">
      <h1 class="app-title">成功案例</h1>
      <div class="header-actions">
        <div class="search-container">
          <input
            type="text"
            v-model="searchQuery"
            placeholder="搜索标题或内容..."
            class="search-input"
          />
          <button @click="filterData" class="search-button">搜索</button>
        </div>
      </div>
    </header>

    <!-- 主体内容 -->
    <main class="app-main">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>正在加载数据...</p>
      </div>

      <!-- 内容区域 -->
      <div v-else>
        <!-- 统计信息 -->
        <div class="stats-container">
          <div class="stat-item">
            <div class="stat-value">{{ filteredStories.length }}</div>
            <div class="stat-label">总案例数</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ getTotalPeopleHelped }}</div>
            <div class="stat-label">总帮助人数</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ getTotalQuantity }}</div>
            <div class="stat-label">总衣物数量</div>
          </div>
        </div>

        <!-- 卡片式布局 -->
        <div class="card-grid">
          <div
            v-for="(story, index) in paginatedStories"
            :key="story.story_id"
            class="case-card"
            @click="showDetail(story)"
          >
            <!-- 图片展示区域，使用flex布局实现图片居中且间隔10% -->
            <div class="card-image-container" style="display: flex; justify-content: center; gap: 10%;">
              <img
                v-if="story.imagePath1"
                :src="`http://localhost:8080${story.imagePath1}`"
                alt="案例图片1"
                class="card-image"
                style="width: 100px; height: 100px; border-radius: 10px;"
                @click="openImage(story.imagePath1)"
              />
              <img
                v-if="story.imagePath2"
                :src="`http://localhost:8080${story.imagePath2}`"
                alt="案例图片2"
                class="card-image"
                style="width: 100px; height: 100px; border-radius: 10px;"
                @click="openImage(story.imagePath2)"
              />
              <img
                v-if="story.imagePath3"
                :src="`http://localhost:8080${story.imagePath3}`"
                alt="案例图片3"
                class="card-image"
                style="width: 100px; height: 100px; border-radius: 10px;"
                @click="openImage(story.imagePath3)"
              />
            </div>
            <div class="card-header">
              <h3 class="card-title">{{ story.title }}</h3>
            </div>
            <div class="card-content">
              {{ truncateContent(story.content) }}
            </div>
            <div class="card-footer">
              <div class="card-meta">
                <!-- 先放置日期和地址 -->
                <span class="meta-item">活动日期 {{ formatDate(story.story_time) }}</span>
                <span class="meta-item">活动地址 {{ story.address || '未填写地址' }}</span>
                <!-- 再放置收益人数和捐赠数量 -->
                <span class="meta-item">受益人数 {{story.people_helped }}</span>
                <span class="meta-item">捐赠数量 {{story.quantity }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 分页控件 -->
        <div class="pagination-container">
          <span>共 {{ filteredStories.length }} 条</span>
          <select v-model="pageSize" class="page-size-select">
            <option v-for="size in pageSizes" :key="size" :value="size">
              {{ size }} 条/页
            </option>
          </select>
          <button
            v-for="page in totalPages"
            :key="page"
            @click="currentPage = page"
            :class="{ 'active-page': currentPage === page }"
            class="page-button"
          >
            {{ page }}
          </button>
        </div>
      </div>

      <!-- 详情弹窗 -->
      <div v-if="selectedStory" class="modal-mask" @click.self="closeModal">
        <div class="modal-container">
          <div class="modal-header">
            <h2>{{ selectedStory.title }}</h2>
          </div>
          
          <!-- 优化后的图片展示区域 -->
          <div class="gallery-container">
            <!-- 大图展示区域 -->
            <div class="main-image-container" @click="openImage(selectedImage)">
              <img
                :src="`http://localhost:8080${selectedImage}`"
                alt="案例图片"
                class="main-image"
              />
            </div>
            
            <!-- 缩略图导航 -->
            <div class="thumbnail-container">
              <img
                v-for="(image, index) in storyImages"
                :key="index"
                :src="`http://localhost:8080${image}`"
                alt="缩略图"
                class="thumbnail"
                :class="{ 'active-thumbnail': selectedImage === image }"
                @click="selectedImage = image"
              />
            </div>
          </div>
          
          <div class="modal-content">
            <div class="detail-item">
              <label>日期：</label>
              <span>{{ formatDate(selectedStory.story_time) }}</span>
            </div>
            <div class="detail-item">
              <label>地址：</label>
              <span>{{ selectedStory.address || '未填写' }}</span>
            </div>
            <div class="detail-item">
              <label>帮助人数：</label>
              <span>{{ selectedStory.people_helped }}</span>
            </div>
            <div class="detail-item">
              <label>衣物数量：</label>
              <span>{{ selectedStory.quantity }}</span>
            </div>
            <div class="detail-item full-width">
              <label>案例详情：</label>
              <p>{{ selectedStory.content }}</p>
            </div>
          </div>
        </div>
      </div>

      <!-- 图片放大弹窗 -->
      <div v-if="enlargedImage" class="enlarged-image" @click="enlargedImage = null">
        <img :src="enlargedImage" alt="放大的图片" />
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'

// 响应式数据
const stories = ref([])
const searchQuery = ref('')
const loading = ref(true)
const error = ref(null)
const currentPage = ref(1)
const pageSize = ref(6)
const selectedStory = ref(null)
const pageSizes = [6, 12, 24]
// 用于存储点击放大的图片路径
const enlargedImage = ref(null)
// 用于详情页中当前选中的图片
const selectedImage = ref('')
// 用于详情页中所有图片的数组
const storyImages = ref([])

// 计算属性
const filteredStories = computed(() => {
  const lowerQuery = searchQuery.value.toLowerCase()
  return stories.value.filter(
    story =>
      story.title.toLowerCase().includes(lowerQuery) ||
      story.content.toLowerCase().includes(lowerQuery)
  )
})

const totalPages = computed(() =>
  Math.ceil(filteredStories.value.length / pageSize.value)
)

const paginatedStories = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredStories.value.slice(start, end)
})

const getTotalPeopleHelped = computed(() =>
  filteredStories.value.reduce((sum, story) => sum + (story.people_helped || 0), 0)
)

const getTotalQuantity = computed(() =>
  filteredStories.value.reduce((sum, story) => sum + (story.quantity || 0), 0)
)

// 方法
function truncateContent(content) {
  return content.length > 50 ? content.slice(0, 50) + '...' : content
}

function formatDate(dateString) {
  if (!dateString) return '未填写'
  const date = new Date(dateString)
  return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date
    .getDate()
    .toString()
    .padStart(2, '0')}`
}

function showDetail(story) {
  selectedStory.value = story
  
  // 收集所有可用的图片
  storyImages.value = [story.imagePath1, story.imagePath2, story.imagePath3].filter(Boolean)
  
  // 默认显示第一张图片
  selectedImage.value = storyImages.value[0] || ''
}

function closeModal() {
  selectedStory.value = null
  storyImages.value = []
  selectedImage.value = ''
}

function openImage(imagePath) {
  enlargedImage.value = `http://localhost:8080${imagePath}`
}

// 初始化
onMounted(async () => {
  try {
    loading.value = true
    const response = await axios.get('http://localhost:8080/api/admin/success-story/list')
    stories.value = response.data.data.map(item => ({
      story_id: item.storyId,
      title: item.title,
      content: item.content,
      address: item.address,
      story_time: item.story_time,
      people_helped: item.people_helped || 0,
      quantity: item.quantity || 0,
      // 这里假设后端返回的字段包含三个图片路径相关字段
      imagePath1: item.imagePath1,
      imagePath2: item.imagePath2,
      imagePath3: item.imagePath3
    }))
  } catch (err) {
    error.value = err.message || '获取数据失败'
    console.error('获取案例数据失败:', err)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
/* 基础样式 */
.app-container {
  padding: 2rem;
  max-width: 1200px;
  margin: 0 auto;
}

.app-header {
  height: 3rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
  padding: 0.5rem;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}
.search-input{
  width: 60%;
  height: 1.5rem;
  border: 1px solid #929191;
  border-radius: 4px;
  font-size: 1rem;
  transition: all 0.2s ease-in-out;
  &:focus {
    border-color: #007bff;
  }
  &::placeholder {
    color: #ddd;
  }
}.search-button{ 
  width: 25%;
  height: 1.8rem;
  border: none;
  border-radius: 4px;
  background-color: #007bff;
  color: #fff;
  cursor: pointer;
  transition: all 0.2s ease-in-out;
  &:hover {
    background-color: #0069d9;
  }
}

/* 统计信息 */
.stats-container {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
  margin-bottom: 2rem;
}

.stat-item {
  background: #fff;
  padding: 0.5rem;
  border-radius: 12px;
  text-align: center;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.stat-value {
  font-size: 1.5rem;
  font-weight: 700;
  color: #2d3748;
}

.stat-label {
  color: #718096;
  margin-top: 0.5rem;
}

/* 卡片布局 */
.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.case-card {
  background: #fff;
  border-radius: 10px;
  padding: 0.5rem;
  cursor: pointer;
  transition: transform 0.2s ease;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.case-card:hover {
  transform: translateY(-4px);
}

.card-header {
  display: flex;
  justify-content: center; /* 标题居中 */
  align-items: center;
  margin-bottom: 1rem;
}

.card-title {
  font-size: 1.3rem;
  color: #2d3748;
  margin: 0;
}

.card-id {
  font-size: 0.9rem;
  color: #718096;
}

.card-content {
  color: #4a5568;
  line-height: 1.6;
  margin-bottom: 1rem;
}

.card-footer {
  border-top: 2px solid #e2e8f0;
  padding-top: 1rem;
}

.card-meta {
    text-align: center;
    display: flex;
    flex-wrap: nowrap;
    gap: 15px;
}

/* 弹窗样式 */
.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-container {
  background: #fff;
  border-radius: 12px;
  padding: 2rem;
  max-width: 600px;
  width: 90%;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: center; /* 标题居中 */
  align-items: center;
  margin-bottom: 1.5rem;
}

.modal-header h2 {
  margin: 0;
  color: #2d3748;
}

.close-button {
  font-size: 1.5rem;
  background: none;
  border: none;
  cursor: pointer;
  color: #718096;
}

.detail-item {
  margin-bottom: 1rem;
}

.detail-item label {
  font-weight: 600;
  color: #2d3748;
  margin-right: 0.5rem;
}

.detail-item p {
  margin: 0.5rem 0 0 0;
  color: #4a5568;
  line-height: 1.6;
}

/* 分页样式 */
.pagination-container {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  background: #fff;
  border-radius: 8px;
  margin-top: 2rem;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .stats-container {
    grid-template-columns: 1fr;
  }

  .card-grid {
    grid-template-columns: 1fr;
  }

  .app-header {
    flex-direction: column;
    gap: 1rem;
  }

  .search-container {
    width: 100%;
  }
}

/* 图片放大相关样式 */
.enlarged-image {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.9);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 2000;
  cursor: pointer;
}

.enlarged-image img {
  max-width: 90%;
  max-height: 90%;
  object-fit: contain;
}

/* 优化后的图片画廊样式 */
.gallery-container {
  margin-bottom: 1.5rem;
}

.main-image-container {
  width: 100%;
  height: 300px; /* 限制主图高度 */
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f5f5f5;
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 1rem;
  cursor: pointer;
}

.main-image {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
  transition: transform 0.3s ease;
}

.main-image:hover {
  transform: scale(1.02);
}

.thumbnail-container {
  display: flex;
  justify-content: center;
  gap: 8px;
  overflow-x: auto;
  padding: 8px 0;
}

.thumbnail {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 6px;
  cursor: pointer;
  border: 2px solid transparent;
  transition: all 0.2s ease;
}

.thumbnail:hover {
  transform: scale(1.05);
  border-color: #007bff;
}

.active-thumbnail {
  border-color: #007bff;
  transform: scale(1.05);
}

/* 图片过渡动画 */
.modal-image {
  transition: transform 0.3s ease;
}

.modal-image:hover {
  transform: scale(1.05);
}

/* 确保图片容器有足够空间 */
.modal-image-container {
  margin-bottom: 1.5rem;
  padding: 0.1rem;
}
</style>
