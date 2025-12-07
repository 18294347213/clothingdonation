<template>
    <div class="user-edit-page" :style="{ backgroundImage: `url(${bgImage})` }">
      <div class="center-container">
        <!-- 新增的居中容器 -->
        <div class="user-edit-container">
          <div class="edit-header">
            <h2>编辑个人信息</h2>
            <button @click="saveUserInfo">保存</button>
          </div>
          <form @submit.prevent>
            <div class="form-group">
              <label>用户名：</label>
              <input v-model="userInfo.username" type="text" disabled />
            </div>
            <div class="form-group">
              <label>电子邮箱：</label>
              <input v-model="userInfo.email" type="email" />
            </div>
            <div class="form-group">
              <label>联系电话：</label>
              <input v-model="userInfo.phone" type="tel" />
            </div>
            <div class="form-group">
              <label>联系地址：</label>
              <input v-model="userInfo.address" type="text" />
            </div>
          </form>
        </div>
      </div>
    </div>
  </template>
  
  <script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import { useRouter } from 'vue-router'
  import axios from 'axios'
  import bgImage from '@/assets/img_2.jpg'
  
  const router = useRouter()
  const userInfo = ref({
    userId: 0,
    username: '',
    email: '',
    phone: '',
    address: '',
  })
  
  // 从本地存储获取用户ID
  const userId = localStorage.getItem('userId')
  
  onMounted(() => {
    if (userId) {
      fetchUserInfo()
    } else {
      router.push('/login')
    }
  })
  
  // 获取用户信息
  const fetchUserInfo = async () => {
    try {
      const response = await axios.get(`http://localhost:8080/api/user/info?userId=${userId}`)
      if (response.data.code === 200) {
        userInfo.value = response.data.data
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
      alert('获取用户信息失败，请稍后重试')
    }
  }
  
  // 保存用户信息
  const saveUserInfo = async () => {
    const data = {
      userId: parseInt(userId as string),
      username: userInfo.value.username,
      email: userInfo.value.email,
      phone: userInfo.value.phone,
      address: userInfo.value.address,
    }
    try {
      const response = await axios.put('http://localhost:8080/api/user/update', data)
      if (response.data.code === 200) {
        alert('信息更新成功')
        router.push('/user-info')
      } else {
        alert('信息更新失败，请稍后重试')
      }
    } catch (error) {
      console.error('保存用户信息失败:', error)
      alert('保存用户信息失败，请稍后重试')
    }
  }
  </script>
  
  <style scoped>
  .user-edit-page {
    margin-left: -10px;
    width: 100vw;
    height: 100vh;
    background-size: cover;
    background-position: center;
    display: flex;
    justify-content: center;
    align-items: center;
  }
  
  .center-container {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 100vh;
    width: 100%;
  }
  
  .user-edit-container {
    max-width: 600px;
    width: 100%;
    padding: 1.2rem;
    background-color: rgba(255, 255, 255, 0.9);
    border-radius: 12px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }
  
  .edit-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 1.2rem;
    border-bottom: 1px solid #eee;
    padding-bottom: 0.8rem;
  }
  
  .edit-header h2 {
    font-size: 1.5rem;
    color: #333;
  }
  
  button {
    background: #007bff;
    color: white;
    border: none;
    padding: 0.5rem 1rem;
    border-radius: 5px;
    cursor: pointer;
    transition: all 0.3s ease;
    font-size: 0.9rem;
  }
  
  .form-group {
    margin-bottom: 1.2rem;
  }
  
  label {
    display: block;
    margin-bottom: 0.5rem;
    font-weight: 500;
    color: #555;
    font-size: 0.9rem;
  }
  
  input {
    width: 97%;
    padding: 0.7rem;
    border: 1px solid #ccc;
    border-radius: 5px;
    font-size: 0.9rem;
  }
  </style>
  