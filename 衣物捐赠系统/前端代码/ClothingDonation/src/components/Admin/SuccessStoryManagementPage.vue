<template>
  <div class="app-container">
      <!-- 头部 -->
      <header class="app-header">
          <h1 class="app-title">成功案例</h1>
          <div class="header-actions">
              <div class="search-container">
                  <input type="text" v-model="searchQuery" placeholder="搜索标题或内容..." class="search-input" />
                  <button @click="filterData" class="search-button">搜索</button>
                  <button @click="showAddDialog" class="add-button">+ 新增案例</button>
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

          <!-- 数据展示 -->
          <div v-else>
              <!-- 数据统计 -->
              <div class="data-summary">
                  <div class="summary-item">
                      <span class="summary-label">总案例数:</span>
                      <span class="summary-value">{{ filteredStories.length }}</span>
                  </div>
                  <div class="summary-item">
                      <span class="summary-label">总帮助人数:</span>
                      <span class="summary-value">{{ getTotalPeopleHelped }}</span>
                  </div>
                  <div class="summary-item">
                      <span class="summary-label">总衣物数量:</span>
                      <span class="summary-value">{{ getTotalQuantity }}</span>
                  </div>
              </div>

              <!-- 数据表格 -->
              <div class="table-container">
                  <table class="data-table">
                      <thead>
                          <tr>
                              <th>序号</th>
                              <th @click="sortBy('title')">标题</th>
                              <th @click="sortBy('image')">图片</th>
                              <th @click="sortBy('content')">内容摘要</th>
                              <th @click="sortBy('address')">捐赠地区</th>
                              <th @click="sortBy('story_time')">捐赠日期</th>
                              <th @click="sortBy('people_helped')">帮助人数</th>
                              <th @click="sortBy('quantity')">衣物数量</th>
                              <th>操作</th>
                          </tr>
                      </thead>
                      <tbody>
                          <tr v-for="(story, index) in paginatedStories" :key="story.story_id" class="data-row">
                              <td class="serial-number">{{ (currentPage - 1) * 5 + index + 1 }}</td>
                              <td class="title-cell">{{ story.title }}</td>
                              <td>
                                  <!-- 添加后端地址前缀 -->
                                  <img v-if="story.imagePath1" :src="`http://localhost:8080${story.imagePath1}`"
                                      alt="案例图片1" width="50" height="50" @error="handleImageError(story, 1)" />
                                  <span v-if="story.imageError1" class="error-text">图片1加载失败</span>
                                  <img v-if="story.imagePath2" :src="`http://localhost:8080${story.imagePath2}`"
                                      alt="案例图片2" width="50" height="50" @error="handleImageError(story, 2)" />
                                  <span v-if="story.imageError2" class="error-text">图片2加载失败</span>
                                  <img v-if="story.imagePath3" :src="`http://localhost:8080${story.imagePath3}`"
                                      alt="案例图片3" width="50" height="50" @error="handleImageError(story, 3)" />
                                  <span v-if="story.imageError3" class="error-text">图片3加载失败</span>
                              </td>
                              <td class="content-cell">{{ truncateContent(story.content) }}</td>
                              <td>{{ story.address || '未填写地区' }}</td>
                              <td>{{ formatDate(story.story_time) }}</td>
                              <td class="number-cell">{{ story.people_helped }}人</td>
                              <td class="number-cell">{{ story.quantity }}件</td>
                              <td class="action-cell">
                                  <button @click="showEditDialog(story)" class="edit-button">修改</button>
                                  <button @click="confirmDelete(story.story_id)" class="delete-button">删除</button>
                              </td>
                          </tr>
                      </tbody>
                  </table>
              </div>

              <!-- 分页控件 -->
              <div class="pagination-container">
                  <span class="total-count">共 {{ filteredStories.length }} 条记录</span>
                  <div class="page-buttons">
                      <button v-for="page in totalPages" :key="page" @click="currentPage = page"
                          :class="{ 'active-page': currentPage === page }" class="page-button">
                          {{ page }}
                      </button>
                  </div>
              </div>

              <!-- 空状态 -->
              <div v-if="filteredStories.length === 0" class="empty-state">
                  <p v-if="error">⚠️ 数据加载失败: {{ error }}</p>
                  <p v-else>🤷 没有找到匹配的捐赠案例</p>
              </div>
          </div>
      </main>

      <!-- 添加/编辑弹窗 -->
      <div v-if="showDialog" class="modal-overlay">
          <div class="modal-container">
              <h3>{{ isEditing ? '编辑捐赠案例' : '新建捐赠案例' }}</h3>
              <form @submit.prevent="submitForm" enctype="multipart/form-data">
                  <div class="form-group">
                      <label>案例标题:</label>
                      <input v-model="formData.title" required placeholder="请输入案例标题">
                  </div>

                  <!-- 图片上传区域 - 单行显示 -->
                  <div class="form-group">
                      <label>案例图片:</label>
                      <div class="image-upload-row">
                          <!-- 图片1 -->
                          <div class="image-upload-item">
                              <div v-if="isEditing && formData.imagePath1">
                                  <img :src="`http://localhost:8080${formData.imagePath1}`" alt="案例图片1" width="50" height="50">
                              </div>
                              <input type="file" @change="handleFileChange(1)">
                              <span v-if="!isEditing || !formData.imagePath1">未选择文件</span>
                          </div>
                          
                          <!-- 图片2 -->
                          <div class="image-upload-item">
                              <div v-if="isEditing && formData.imagePath2">
                                  <img :src="`http://localhost:8080${formData.imagePath2}`" alt="案例图片2" width="50" height="50">
                              </div>
                              <input type="file" @change="handleFileChange(2)">
                              <span v-if="!isEditing || !formData.imagePath2">未选择文件</span>
                          </div>
                          
                          <!-- 图片3 -->
                          <div class="image-upload-item">
                              <div v-if="isEditing && formData.imagePath3">
                                  <img :src="`http://localhost:8080${formData.imagePath3}`" alt="案例图片3" width="50" height="50">
                              </div>
                              <input type="file" @change="handleFileChange(3)">
                              <span v-if="!isEditing || !formData.imagePath3">未选择文件</span>
                          </div>
                      </div>
                  </div>

                  <div class="form-row">
                      <div class="form-group">
                          <label>捐赠地区:</label>
                          <input v-model="formData.address" required placeholder="请输入捐赠地区">
                      </div>
                      <div class="form-group">
                          <label>捐赠时间:</label>
                          <el-date-picker v-model="formData.story_time" type="datetime" placeholder="选择日期时间"
                              value-format="YYYY-MM-DD HH:mm:ss" :default-value="new Date()" :editable="false" />
                      </div>
                  </div>

                  <div class="form-group">
                      <label>案例详情:</label>
                      <textarea v-model="formData.content" required rows="4"
                          placeholder="请详细描述捐赠过程..."></textarea>
                  </div>

                  <div class="form-row">
                      <div class="form-group number-input">
                          <label>帮助人数:</label>
                          <input type="number" v-model.number="formData.people_helped" min="1" required
                              placeholder="0">
                      </div>
                      <div class="form-group number-input">
                          <label>衣物数量:</label>
                          <input type="number" v-model.number="formData.quantity" min="1" required placeholder="0">
                      </div>
                  </div>
                  <div class="form-actions">
                      <button type="button" @click="closeDialog" class="cancel-button">取消</button>
                      <button type="submit" class="confirm-button">
                          {{ isEditing ? '保存修改' : '创建案例' }}
                      </button>
                  </div>
              </form>
          </div>
      </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

// 响应式数据
const stories = ref([])
const searchQuery = ref('')
const sortField = ref('story_id')
const sortDirection = ref('asc')
const loading = ref(true)
const error = ref(null)
const showDialog = ref(false)
const isEditing = ref(false)
const currentStoryId = ref(null)
const currentPage = ref(1)
const pageSize = ref(5) // 固定每页显示5条
const selectedFiles = ref([null, null, null])


function handleImageError(story, imageIndex) {
    // 这里可以添加处理逻辑，比如设置错误标志
    if (imageIndex === 1) {
        story.imageError1 = true;
    } else if (imageIndex === 2) {
        story.imageError2 = true;
    } else if (imageIndex === 3) {
        story.imageError3 = true;
    }
}
// 表单初始数据
const formData = ref({
  title: '',
  address: '',
  story_time: new Date().toISOString(),
  content: '',
  people_helped: 1,
  quantity: 1,
  imagePath1: null,
  imagePath2: null,
  imagePath3: null
})

// 计算属性
const filteredStories = computed(() => {
  const lowerQuery = searchQuery.value.toLowerCase()
  return stories.value.filter(story =>
      story.title.toLowerCase().includes(lowerQuery) ||
      story.content.toLowerCase().includes(lowerQuery)
  )
})

const sortedStories = computed(() => {
  return [...filteredStories.value].sort((a, b) => {
      if (a[sortField.value] < b[sortField.value]) return sortDirection.value === 'asc' ? -1 : 1
      if (a[sortField.value] > b[sortField.value]) return sortDirection.value === 'asc' ? 1 : -1
      return 0
  })
})

const totalPages = computed(() =>
  Math.ceil(sortedStories.value.length / pageSize.value)
)

const paginatedStories = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return sortedStories.value.slice(start, end)
})

const getTotalPeopleHelped = computed(() =>
  sortedStories.value.reduce((sum, story) => sum + (story.people_helped || 0), 0)
)

const getTotalQuantity = computed(() =>
  sortedStories.value.reduce((sum, story) => sum + (story.quantity || 0), 0)
)

// 方法
function showAddDialog() {
  resetForm()
  isEditing.value = false
  showDialog.value = true
}

function showEditDialog(story) {
  formData.value = { ...story };
  // 新增三个属性来存储图片路径
  formData.value.imagePath1 = story.imagePath1;
  formData.value.imagePath2 = story.imagePath2;
  formData.value.imagePath3 = story.imagePath3;
  isEditing.value = true;
  currentStoryId.value = story.story_id;
  console.log('设置currentStoryId.value为:', currentStoryId.value);
  showDialog.value = true;
}

// 除去毫秒
function parseDate(date) {
  if (date) {
      const dateObj = new Date(date);
      return dateObj.toISOString().split('.')[0].replace('Z', '');
  }
  return null;
}

async function submitForm() {
  console.log('submitForm', formData.value);
  try {
      formData.value.story_time = parseDate(formData.value.story_time);
      const form = new FormData();
      form.append('successStory', JSON.stringify(formData.value));

      if (selectedFiles.value[0]) {
          form.append('image1', selectedFiles.value[0]);
      }
      if (selectedFiles.value[1]) {
          form.append('image2', selectedFiles.value[1]);
      }
      if (selectedFiles.value[2]) {
          form.append('image3', selectedFiles.value[2]);
      }

      if (isEditing.value) {
          await axios.put(`http://localhost:8080/api/admin/success-story/updateStory/${currentStoryId.value}`, form, {
              headers: {
                  'Content-Type': 'multipart/form-data'
              }
          });
          ElMessage.success('案例更新成功！');
      } else {
          await axios.post('http://localhost:8080/api/admin/success-story/createStory', form, {
              headers: {
                  'Content-Type': 'multipart/form-data'
              }
          });
          ElMessage.success('新案例创建成功！');
      }
      closeDialog();
      await fetchStories();
  } catch (err) {
      handleError(err, isEditing.value ? '更新失败' : '创建失败');
  }
}

async function confirmDelete(storyId) {
  if (confirm('确定要永久删除这个案例吗？此操作不可恢复！')) {
      try {
          await axios.delete(`http://localhost:8080/api/admin/success-story/deleteStory/${storyId}`);
          await fetchStories();
          ElMessage.success('删除成功！')
      } catch (err) {
          handleError(err, '删除失败');
      }
  }
}

function handleError(err, message) {
  console.error(message, err)
  ElMessage.error(`${message}: ${err.response?.data?.message || err.message}`)
}

function closeDialog() {
  showDialog.value = false
  currentStoryId.value = null
  resetForm()
  selectedFiles.value = [null, null, null]
}

function resetForm() {
  formData.value = {
      title: '',
      address: '',
      story_time: new Date().toISOString(),
      content: '',
      people_helped: 1,
      quantity: 1,
      imagePath1: null,
      imagePath2: null,
      imagePath3: null
  }
}

function truncateContent(content) {
  return content.length > 50 ? content.slice(0, 50) + '...' : content
}

function formatDate(dateString) {
  if (!dateString) return '未填写'
  return new Date(dateString).toLocaleDateString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit'
  })
}

function sortBy(field) {
  if (sortField.value === field) {
      sortDirection.value = sortDirection.value === 'asc' ? 'desc' : 'asc'
  } else {
      sortField.value = field
      sortDirection.value = 'asc'
  }
}

function handleFileChange(index) {
  selectedFiles.value[index - 1] = event.target.files[0]
}

async function fetchStories() {
  try {
      loading.value = true;
      const response = await axios.get('http://localhost:8080/api/admin/success-story/list');
      console.log('获取到的原始数据:', response.data.data); // 打印原始数据
      stories.value = response.data.data.map(item => ({
          story_id: item.story_id,
          title: item.title,
          content: item.content,
          address: item.address,
          story_time: item.story_time,
          people_helped: item.people_helped || 0,
          quantity: item.quantity || 0,
          imagePath1: item.imagePath1,
          imagePath2: item.imagePath2,
          imagePath3: item.imagePath3
      }));
      console.log('转换后的stories数据:', stories.value); // 打印转换后的数据
  } catch (err) {
      error.value = err.message;
  } finally {
      loading.value = false;
  }
}

// 初始化
onMounted(async () => {
  await fetchStories()
})
</script>

<style scoped>
.app-container {
  font-family: 'Segoe UI', system-ui, sans-serif;
  max-width: 900px;
  padding: 0.5rem;
  background: #fff;
  border-radius: 12px;
  
  /* 新增：使用绝对定位并设置偏移量 */
  position: absolute;
  left: 320px; /* 向右偏移600px */
  top: 42px;  /* 向下偏移600px */
  
  /* 新增：确保容器不被父元素裁剪 */
  z-index: 10;
  transform: none !important;
  margin: 0 !important;
}

/* 注释或移除所有响应式覆盖规则 */
/* @media (max-width: 1300px) {
  .app-container {
    margin: 50px auto 0;
    transform: none;
  }
}

@media (max-width: 768px) {
  .app-container {
    margin: 30px 1rem;
    transform: none;
  }
} */

/* 其他样式保持不变... */
.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.1rem;
  border-bottom: 1px solid #f0f2f5;
}

.app-title {
  color: #2c3e50;
  font-size: 1.8rem;
  font-weight: 600;
}

/* 搜索区域 */
.search-container {
  display: flex;
  gap: 0.8rem;
  align-items: center;
}

.search-input {
  padding: 0.6rem 1rem;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  width: 280px;
  transition: all 0.2s;
}

.search-input:focus {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.1);
}

.search-button {
  background: #409eff;
  color: white;
  padding: 0.6rem 1.2rem;
  border-radius: 6px;
  border: none;
  cursor: pointer;
  transition: background 0.2s;
}

.search-button:hover {
  background: #66b1ff;
}

/* 新增按钮 */
.add-button {
  background: #67c23a;
  color: white;
  padding: 0.6rem 1.2rem;
  border-radius: 6px;
  border: none;
  cursor: pointer;
  transition: background 0.2s;
}

.add-button:hover {
  background: #85ce61;
}

/* 数据统计 */
.data-summary {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1.5rem;
  margin-bottom: 1rem;
}

.summary-item {
  background: #f8f9fa;
  padding: 0.5rem;
  border-radius: 8px;
  text-align: center;
}

.summary-label {
  color: #606266;
  font-size: 0.rem;
}

.summary-value {
  display: block;
  font-size: 1.3rem;
  font-weight: 700;
  color: #303133;
  margin-top: 0.5rem;
}

/* 表格样式 */
.table-container {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
}

.data-table th {
  background: #f5f7fa;
  color: #303133;
  font-weight: 600;
  border-bottom: 2px solid #ebeef5;
}

.data-table td {
  text-align: center;
  padding: 0.5rem;
  border-bottom: 1px solid #ebeef5;
  color: #606266;
}

.serial-number {
  text-align: center;
  color: #909399;
}

.title-cell {
  font-weight: 500;
  color: #303133;
}

.content-cell {
  max-width: 300px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.number-cell {
  text-align: right;
  font-family: monospace;
}

.action-cell {
  display: flex;
  gap: 0.5rem;
  justify-content: center;
}

/* 操作按钮 */
.edit-button {
  background: #e6a23c;
  color: white;
  padding: 0.4rem 0.8rem;
  border-radius: 4px;
  border: none;
  cursor: pointer;
}

.delete-button {
  background: #f56c6c;
  color: white;
  padding: 0.4rem 0.8rem;
  border-radius: 4px;
  border: none;
  cursor: pointer;
}

/* 分页 */
.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.5rem;
  margin-top: 1.5rem;
  background: #f8f9fa;
  border-radius: 8px;
}

.page-buttons {
  display: flex;
  gap: 0.5rem;
}

.page-button {
  padding: 0.5rem 1rem;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background: white;
  cursor: pointer;
}

.active-page {
  background: #409eff;
  color: white;
  border-color: #409eff;
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-container {
  background: white;
  border-radius: 8px;
  padding: 1.5rem;
  width: 600px;
  max-width: 90%;
}

.form-row {
  display: flex;
  gap: 1rem;
  margin-bottom: 1rem;
}

.form-group {
  flex: 1;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  color: #606266;
}

.form-group input,
.form-group textarea {
  width: 90%;
  padding: 0.5rem;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}

.number-input {
  padding: 0px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 1.5rem;
}

.confirm-button {
  background: rgb(36, 243, 77);
}

/* 图片上传区域样式 */
.image-upload-row {
  display: flex;
  gap: 1rem;
  margin-top: 0.5rem;
}

.image-upload-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  border: 1px dashed #dcdfe6;
  border-radius: 4px;
  padding: 0.5rem;
  min-height: 80px;
  justify-content: center;
}

.image-upload-item img {
  margin-bottom: 0.5rem;
}

.image-upload-item span {
  color: #909399;
  font-size: 0.9rem;
}
</style>