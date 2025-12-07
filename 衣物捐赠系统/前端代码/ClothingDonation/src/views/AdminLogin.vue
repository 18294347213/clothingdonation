<template>
  <div class="admin-login-wrapper">
      <!-- 背景装饰 -->
      <div class="bg-pattern"></div>
      
      <div class="admin-login-container">
          <!-- 品牌标识 -->
          <div class="logo-container">
              <div class="logo-icon">👕</div>
              <h2>衣物捐赠管理系统</h2>
              <p class="sub-title">管理员登录</p>
          </div>
          
          <form @submit.prevent="handleAdminLogin">
              <div class="form-group">
                  <div class="input-icon">
                      <i class="fa fa-user"></i>
                  </div>
                  <input 
                      v-model="adminUsername" 
                      type="text" 
                      required 
                      placeholder="管理员用户名"
                      :class="{ 'error-input': errorMessage && !adminUsername }"
                  />
              </div>
              
              <div class="form-group">
                  <div class="input-icon">
                      <i class="fa fa-lock"></i>
                  </div>
                  <input 
                      v-model="adminPassword" 
                      type="password" 
                      required 
                      placeholder="管理员密码"
                      :class="{ 'error-input': errorMessage && !adminPassword }"
                  />
              </div>
              
              <button 
                  type="submit" 
                  :disabled="loading"
                  class="login-button"
              >
                  <span v-if="loading">
                      <i class="fa fa-spinner fa-spin mr-2"></i>登录中...
                  </span>
                  <span v-else>登录</span>
              </button>
          </form>
          
          <div v-if="errorMessage" class="error-message">
              <i class="fa fa-exclamation-circle mr-2"></i>
              {{ errorMessage }}
          </div>
          
          <!-- 页脚信息 -->
          <div class="footer-info">
              <p>©衣物捐赠管理系统</p>
          </div>
      </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const adminUsername = ref('')
const adminPassword = ref('')
const loading = ref(false)
const errorMessage = ref('')



const handleAdminLogin = async () => {
    errorMessage.value = '' // 清空错误信息
    if (!adminUsername.value || !adminPassword.value) {
      errorMessage.value = '用户名和密码不能为空'
      return
    }
  
    loading.value = true
    try {
      const response = await axios.post('http://localhost:8080/api/admin/login', {
        username: adminUsername.value,
        password: adminPassword.value,
      })
  
      if (response.data.code === 200) {
        // 存储管理员信息到本地存储（建议使用token）
        localStorage.setItem('adminId', response.data.data.adminId)
        localStorage.setItem('adminUsername', response.data.data.username)
        alert('登录成功！')
        router.push('/AdminHome') // 跳转到管理员主页
      } else if(response.data.code === 500){
            alert('登录失败,用户名或密码错误！')
        }else{
            alert('登录失败！请重试')
        }
    } catch (error) {
      console.error('登录失败:', error)
    } finally {
      loading.value = false
    }
  }
</script>

<style scoped>
/* 整体布局 */
.admin-login-wrapper {
  margin-top: -30px;
  position: relative;
  width: 100vw;
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #f0f7ff 0%, #e6f2ff 100%);
  overflow: hidden;
}

/* 背景装饰 */
.bg-pattern {
  position: absolute;
  width: 100%;
  height: 100%;
  background-image: radial-gradient(#4a90e220 2px, transparent 2px);
  background-size: 30px 30px;
  opacity: 0.6;
  z-index: 0;
}

/* 登录容器 */
.admin-login-container {
  position: relative;
  width: 380px;
  max-width: 90%;
  padding: 2.5rem 2rem;
  background: white;
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(0, 70, 150, 0.08);
  z-index: 1;
  transition: all 0.3s ease;
}

.admin-login-container:hover {
  box-shadow: 0 15px 40px rgba(0, 70, 150, 0.12);
}

/* 品牌标识 */
.logo-container {
  text-align: center;
  margin-bottom: 2.5rem;
}

.logo-icon {
  display: inline-block;
  font-size: 2.5rem;
  margin-bottom: 1rem;
  color: #4a90e2;
  text-shadow: 0 2px 5px rgba(74, 144, 226, 0.2);
}

h2 {
  color: #2c3e50;
  margin-bottom: 0.5rem;
  font-size: 1.8rem;
  font-weight: 600;
}

.sub-title {
  color: #6c757d;
  font-size: 0.95rem;
  margin-top: 0;
}

/* 表单样式 */
.form-group {
  position: relative;
  margin-bottom: 1.5rem;
}

.input-icon {
  position: absolute;
  top: 50%;
  left: 15px;
  transform: translateY(-50%);
  color: #a0a0a0;
  transition: color 0.3s;
}

input {
  width: 80%;
  padding: 1rem 1rem 1rem 3.5rem;
  border: 1px solid #e0e6ed;
  border-radius: 10px;
  font-size: 1rem;
  background: #f9fafc;
  transition: all 0.3s ease;
}

input:focus {
  outline: none;
  border-color: #4a90e2;
  background: white;
  box-shadow: 0 0 0 3px rgba(74, 144, 226, 0.15);
}

input:focus + .input-icon {
  color: #4a90e2;
}

.error-input {
  border-color: #e53935;
  background: #fff5f5;
}

.error-input + .input-icon {
  color: #e53935;
}

/* 登录按钮 */
.login-button {
  width: 100%;
  padding: 1rem;
  background: linear-gradient(135deg, #4a90e2 0%, #3a7bc8 100%);
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 5px 15px rgba(74, 144, 226, 0.3);
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(74, 144, 226, 0.4);
}

.login-button:active {
  transform: translateY(1px);
  box-shadow: 0 3px 10px rgba(74, 144, 226, 0.3);
}

.login-button:disabled {
  background: #a0a0a0;
  cursor: not-allowed;
  box-shadow: none;
}

/* 错误消息 */
.error-message {
  color: #e53935;
  text-align: center;
  margin-top: 1.5rem;
  padding: 0.8rem;
  background: #fff5f5;
  border-radius: 8px;
  display: flex;
  justify-content: center;
  align-items: center;
  transition: all 0.3s ease;
}

/* 成功通知 */
.success-notification {
  position: fixed;
  top: 20px;
  right: 20px;
  background: #4caf50;
  color: white;
  padding: 1rem 1.5rem;
  border-radius: 8px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  opacity: 0;
  transform: translateY(-20px);
  transition: all 0.3s ease;
  z-index: 9999;
}

.success-notification.show {
  opacity: 1;
  transform: translateY(0);
}

/* 页脚信息 */
.footer-info {
  text-align: center;
  margin-top: 2rem;
  color: #909399;
  font-size: 0.85rem;
}

/* 响应式设计 */
@media (max-width: 500px) {
  .admin-login-container {
      padding: 2rem 1.5rem;
  }
  
  h2 {
      font-size: 1.6rem;
  }
  
  input {
      padding: 0.9rem 0.9rem 0.9rem 3.2rem;
      font-size: 0.95rem;
  }
  
  .login-button {
      padding: 0.9rem;
  }
}
</style>