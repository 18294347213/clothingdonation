<template>
  <div class="user-info-page" :style="{ backgroundImage: `url(${bgImage})` }">
    
    <div class="center-container">
      <div class="user-info-container">
        <div class="profile-card">
          <!-- 标题和操作按钮 -->
          <div class="card-header">
            <h2 class="card-title">个人信息</h2>
            <div class="button-group">
              <button 
                class="action-button edit-btn" 
                @click="navigateToEdit"
              >
                <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="icon">
                  <path stroke-linecap="round" stroke-linejoin="round" d="M16.862 4.487l1.687-1.688a1.875 1.875 0 112.652 2.652L6.832 19.82a4.5 4.5 0 01-1.897 1.13L0 18.672V8.442c0-1.83.83-3.533 2.166-4.71L16.862 4.487zm0 0L19.5 7.125" />
                </svg>
                编辑信息
              </button>
              <button 
                class="action-button reset-btn" 
                @click="showResetPasswordModal = true"
              >
                <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="icon">
                  <path stroke-linecap="round" stroke-linejoin="round" d="M16.5 10.5V6.75a4.5 4.5 0 10-9 0v3.75m-.75 10.125A3.375 3.375 0 1019.5 19.5a3.375 3.375 0 00-3.375-3.375 V18m0 3.75h.008v.008H18v-.008h-.008v-.008zm0 10.125a3.375 3.375 0 106.75 0 3.375 3.375 0 00-6.75 0z" />
                </svg>
                重置密码
              </button>
              <button 
                class="action-button logout-btn" 
                @click="logout"
              >
                <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="icon">
                  <path stroke-linecap="round" stroke-linejoin="round" d="M14.25 19.5L18 15.75m0 0l-3.75-3.75M18 15.75L14.25 12m0 0l3.75-3.75M6.75 15.75L3 19.5m0 0l3.75 3.75M3 19.5L6.75 23m0 0l3.75-3.75M9 19.5v.008H8.992v-.008H9zm3 0v.008h-.008v-.008h.008zm3 0v.008h-.008v-.008h.008zm3 0v.008h-.008v-.008h.008zm-9 3.75a.75.75 0 00.75.75h.008a.75.75 0 00.75-.75V19.5a.75.75 0 00-.75-.75H6.75a.75.75 0 00-.75.75v3.75z" />
                </svg>
                退出登录
              </button>
            </div>
          </div>

          <!-- 信息展示 -->
          <div v-if="userInfo" class="info-list">
            <div class="info-item">
              <span class="item-label">用户ID：</span>
              <span class="item-value">{{ userInfo.userId }}</span>
            </div>
            <div class="info-item">
              <span class="item-label">用户名：</span>
              <span class="item-value">{{ userInfo.username }}</span>
            </div>
            <div class="info-item">
              <span class="item-label">电子邮箱：</span>
              <span class="item-value">{{ userInfo.email || '未填写' }}</span>
            </div>
            <div class="info-item">
              <span class="item-label">联系电话：</span>
              <span class="item-value">{{ userInfo.phone || '未填写' }}</span>
            </div>
            <div class="info-item full-width">
              <span class="item-label">联系地址：</span>
              <span class="item-value">{{ userInfo.address || '未填写' }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 密码重置弹窗 -->
    <div v-if="showResetPasswordModal" class="modal-overlay" @click.self="closeModal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>重置密码</h3>
          <button 
            class="close-btn" 
            @click="closeModal"
          >
            <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="icon">
              <path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>新密码：</label>
            <input 
              v-model="newPassword" 
              type="password" 
              placeholder="请输入新密码" 
              class="input-field"
            />
          </div>
          <div class="form-group">
            <label>确认密码：</label>
            <input 
              v-model="confirmPassword" 
              type="password" 
              placeholder="请再次输入新密码" 
              class="input-field"
            />
          </div>
          <div v-if="resetError" class="error-tip">
            <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="error-icon">
              <path stroke-linecap="round" stroke-linejoin="round" d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.124zM12 15.75h.008v.008H12v-.008h-.008zm0 3.75h.008v.008H12v-.008h-.008zm0-7.5h.008v.008H12v-.008h-.008z" />
            </svg>
            {{ resetError }}
          </div>
        </div>
        <div class="modal-footer">
          <button 
            class="action-button cancel-btn" 
            @click="closeModal"
          >
            取消
          </button>
          <button 
            class="action-button save-btn" 
            @click="resetPassword"
          >
            保存
          </button>
        </div>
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
const userInfo = ref<User | null>(null)
const showResetPasswordModal = ref(false)
const newPassword = ref('')
const confirmPassword = ref('')
const resetError = ref('')

interface User {
  userId: number
  username: string
  email: string
  phone?: string
  address?: string
}

// 获取用户信息
const fetchUserInfo = async () => {
  try {
    const userId = localStorage.getItem('userId')
    if (!userId) {
      router.push('/user-login')
      return
    }

    const response = await axios.get(`http://localhost:8080/api/user/info?userId=${userId}`)
    if (response.data.code === 200) {
      userInfo.value = response.data.data
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
    alert('获取用户信息失败，请稍后重试')
  }
}

// 跳转编辑页面
const navigateToEdit = () => {
  router.push('/user-edit')
}

// 关闭弹窗
const closeModal = () => {
  showResetPasswordModal.value = false
  resetError.value = ''
  newPassword.value = ''
  confirmPassword.value = ''
}

// 重置密码
const resetPassword = async () => {
  resetError.value = ''

  // 验证密码
  if (!newPassword.value) {
    resetError.value = '请输入新密码'
    return
  }

  if (newPassword.value !== confirmPassword.value) {
    resetError.value = '两次输入的密码不一致'
    return
  }

  try {
    const userId = localStorage.getItem('userId')
    if (!userId) {
      router.push('/user-login')
      return
    }

    const response = await axios.put('http://localhost:8080/api/user/update', {
      userId: parseInt(userId),
      password: newPassword.value,
    })

    if (response.data.code === 200) {
      alert('密码修改成功，请使用新密码登录')
      // 重置表单并跳转到登录页
      closeModal()
      localStorage.removeItem('userId') // 清除用户ID，强制重新登录
      router.push('/user-home')
    } else {
      resetError.value = response.data.message || '密码修改失败'
    }
  } catch (error) {
    console.error('修改密码失败:', error)
    resetError.value = '网络错误，请稍后重试'
  }
}

// 退出登录函数
const logout = () => {
  // 清除本地存储中的用户信息
  localStorage.removeItem('userId')
  
  // 提示用户
  alert('已成功退出登录')
  
  // 跳转到首页
  router.push('/')
}

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
/* 全局样式 */
* {
  font-family: 'Inter', sans-serif;
  box-sizing: border-box;
  margin: 0;
  padding: 0;
  outline: none;
  list-style: none;
  text-decoration: none;
}

.user-info-page {
  margin-left: -10px;
  width: 100vw;
  height: 100vh;
  background-size: cover;
  background-position: center;
  background-color: #f0f2f5;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 0rem;
}

.center-container {
  margin-top: -420px;
  width: 51%;
  height: 20%;
}

.user-info-container {
  background: rgba(255, 255, 255, 0.98);
  border-radius: 20px;
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.08);
  padding: 2.5rem 3rem;
  width: 100%;
}

/* 卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.card-title {
  font-size: 2.4rem;
  font-weight: 600;
  color: #1a1a1a;
}

.button-group {
  display: flex;
  gap: 1.2rem;
}

.action-button {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  padding: 0.8rem 1.5rem;
  border: 1px solid transparent;
  border-radius: 10px;
  font-size: 0.95rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.edit-btn {
  color: #2563eb;
  border-color: #e0e7ff;
  background: #e0e7ff;
}

.edit-btn:hover {
  background: #c7d2fe;
  color: #1a365d;
}

.reset-btn {
  color: #d946ef;
  border-color: #f3d8ff;
  background: #f3d8ff;
}

.reset-btn:hover {
  background: #e8a7ff;
  color: #7e22ce;
}

.logout-btn {
  color: #dc2626;
  border-color: #ffe4e6;
  background: #ffe4e6;
}

.logout-btn:hover {
  background: #fecaca;
  color: #991b1b;
}

/* 信息列表 */
.info-list {
  display: grid;
  gap: 0.5rem;
}

.info-item {
  padding: 1.2rem;
  background: #f8fafc;
  border-radius: 12px;
  display: grid;
  grid-template-columns: max-content 1fr;
  align-items: center;
  gap: 0.3rem;
}

.item-label {
  font-size: 0.95rem;
  font-weight: 500;
  color: #6b7280;
  white-space: nowrap;
}

.item-value {
  font-size: 1rem;
  color: #1a1a1a;
  word-break: break-all;
}

.full-width .item-label {
  min-width: 80px;
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  padding: 2rem;
  width: 100%;
  max-width: 450px;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.modal-header h3 {
  font-size: 1.3rem;
  font-weight: 600;
  color: #1a1a1a;
}

.close-btn {
  background: #f3f4f6;
  border-radius: 50%;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s ease;
}

.close-btn:hover {
  background: #e5e7eb;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  font-size: 0.95rem;
  color: #6b7280;
  margin-bottom: 0.5rem;
}

.input-field {
  width: 100%;
  padding: 0.9rem 1.2rem;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  font-size: 1rem;
  background: #f3f4f6;
  transition: border-color 0.2s ease;
}

.input-field:focus {
  border-color: #2563eb;
}

.error-tip {
  color: #dc2626;
  font-size: 0.9rem;
  display: flex;
  gap: 0.5rem;
  margin-top: 0.5rem;
}

.error-icon {
  font-size: 1.1rem;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 2rem;
}

.cancel-btn {
  padding: 0.8rem 1.5rem;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  font-size: 0.95rem;
  color: #6b7280;
  background: white;
  transition: all 0.2s ease;
}

.save-btn {
  padding: 0.8rem 1.5rem;
  border-radius: 8px;
  font-size: 0.95rem;
  font-weight: 500;
  color: white;
  background: #2563eb;
  transition: background 0.2s ease;
}

.save-btn:hover {
  background: #1d4ed8;
}

/* 响应式 */
@media (max-width: 768px) {
  .user-info-container {
    padding: 1.5rem;
  }

  .card-title {
    font-size: 1.5rem;
  }

  .button-group {
    gap: 1rem;
    flex-wrap: wrap;
  }

  .action-button {
    padding: 0.6rem 1rem;
    font-size: 0.9rem;
  }

  .info-item {
    grid-template-columns: 1fr;
    gap: 0.8rem;
    padding: 1rem;
  }

  .item-label {
    white-space: normal;
  }
}
</style>





