<template>
  <div class="image-uploader">
    <!-- 文件选择按钮 -->
    <input type="file" @change="handleFileSelect" accept="image/*" />
    
    <!-- 图片预览区域 -->
    <div v-if="previewUrl" class="preview-container">
      <img :src="previewUrl" alt="Preview" class="preview-image" />
      <button @click="clearImage" class="clear-button">清除</button>
    </div>
  </div>



  
</template>

<script setup>
import { ref } from 'vue'

// 存储选中的文件
const selectedFile = ref(null)
// 存储预览URL
const previewUrl = ref('')

// 处理文件选择
const handleFileSelect = (event) => {
  const file = event.target.files[0]
  if (file) {
    selectedFile.value = file
    // 创建预览URL
    previewUrl.value = URL.createObjectURL(file)
  }
}

// 清除已选图片
const clearImage = () => {
  selectedFile.value = null
  previewUrl.value = ''
  // 重置文件输入控件
  const fileInput = document.querySelector('input[type="file"]')
  if (fileInput) {
    fileInput.value = ''
  }
}
</script>

<style scoped>
.preview-container {
  margin-top: 16px;
  position: relative;
}

.preview-image {
  max-width: 300px;
  max-height: 300px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.clear-button {
  position: absolute;
  top: 8px;
  right: 8px;
  background-color: rgba(0,0,0,0.5);
  color: white;
  border: none;
  border-radius: 50%;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}
</style>