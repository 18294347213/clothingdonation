<template>
  <div class="body-wrapper">
    <div class="login-wrapper">
      <div class="login-container">
        <div class="logo-section">
          <h1 class="logo">🧥</h1>
          <h2>衣物捐赠平台</h2>
        </div>
        
        <form @submit.prevent="handleLogin">
          <div class="form-group">
            <label>用户名：</label>
            <div class="input-wrapper">
              <i class="fas fa-user"></i>
              <input 
                v-model="username" 
                type="text" 
                required 
                placeholder="请输入用户名" 
                autocomplete="username"
              />
            </div>
          </div>
          
          <div class="form-group">
            <label>密码：</label>
            <div class="input-wrapper">
              <i class="fas fa-lock"></i>
              <input 
                v-model="password" 
                type="password" 
                required 
                placeholder="请输入密码" 
                autocomplete="current-password"
              />
            </div>
          </div>
          
          <button type="submit" class="login-btn">
            登录 <i class="fas fa-arrow-right"></i>
          </button>
        </form>
        
        <div class="link">
          没有账号？ 
          <router-link to="/user-register" class="register-link">
            立即注册
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
const errorMessage = ref('')

const router = useRouter()
const username = ref('')
const password = ref('')

const handleLogin = async () => {
  errorMessage.value = '' // 清空错误信息
    if (!username.value || !password.value) {
      errorMessage.value = '用户名和密码不能为空'
      return
    }

  try {
    const response = await axios.post('http://localhost:8080/api/user/login', {
      username: username.value,
      password: password.value,
    })
    if (response.data.code === 200) {
      alert('登录成功！')
      localStorage.setItem('userId', response.data.data.userId)
      localStorage.setItem('username', response.data.data.username)
      router.push('/user-home')
    }else if(response.data.code === 500){
      alert('登录失败,用户名或密码错误！')
    }else{
      alert('登录失败！请重试')
    }
  } catch (error) {
    console.error('登录失败:', error)
    alert('网络请求错误！')
  }
}
</script>

<style scoped>
/* 基础样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: 'Inter', sans-serif;
}

.body-wrapper {
  width: 100vw;
  height: 100vh;
  background: #f0f2f5;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
}

.login-wrapper {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  background: linear-gradient(135deg, #ffffff 0%, #e8f0fe 100%);
}

.login-container {
  background: white;
  padding: 3rem 2.5rem;
  border-radius: 16px;
  box-shadow: 0 12px 32px rgba(74, 144, 226, 0.15);
  width: 100%;
  height: 90%;
  max-width: 420px;
  transition: all 0.3s ease;
}

.login-container:hover {
  box-shadow: 0 18px 48px rgba(74, 144, 226, 0.2);
}

/* 标题与Logo */
.logo-section {
  text-align: center;
  margin-bottom: 1.5rem;
}

.logo {
  font-size: 3.5rem;
  color: #4a90e2;
  margin-bottom: 0.5rem;
  display: inline-block;
  animation: float 1.5s infinite ease-in-out;
}

h2 {
  color: #2c3e50;
  font-size: 1.8rem;
  font-weight: 500;
}

/* 输入框样式 */
.form-group {
  margin-bottom: 2rem;
}

.label {
  display: block;
  margin-bottom: 0.6rem;
  color: #555;
  font-size: 0.95rem;
  font-weight: 500;
}

.input-wrapper {
  position: relative;
  border-radius: 10px;
  background: #f8f9fa;
  transition: all 0.3s ease;
}

.input-wrapper:focus-within {
  background: white;
  box-shadow: 0 0 0 2px rgba(74, 144, 226, 0.1);
}

.input-wrapper i {
  position: absolute;
  left: 1.2rem;
  top: 50%;
  transform: translateY(-50%);
  color: #999;
  font-size: 1.2rem;
}

input {
  width: 100%;
  padding: 1rem 2.8rem;
  border: none;
  background: transparent;
  font-size: 1rem;
  color: #333;
}

input:focus {
  outline: none;
}

input::placeholder {
  color: #aaa;
}

/* 登录按钮 */
.login-btn {
  width: 100%;
  padding: 1rem;
  background: #4a90e2;
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 1rem;
  font-weight: 500;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 0.8rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.login-btn:hover {
  background: #357edd;
  transform: translateY(-1px);
}

.login-btn i {
  font-size: 1.1rem;
  transition: transform 0.3s ease;
}

.login-btn:hover i {
  transform: translateX(3px);
}

/* 注册链接 */
.link {
  text-align: center;
  margin-top: 2rem;
  color: #666;
  font-size: 0.95rem;
}

.register-link {
  color: #4a90e2;
  font-weight: 600;
  text-decoration: none;
  position: relative;
}

.register-link:hover {
  text-decoration: underline;
  color: #357edd;
}

/* 动画 */
@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-8px);
  }
}

/* 响应式设计 */
@media (max-width: 480px) {
  .login-container {
    padding: 2rem 1.5rem;
  }
  
  .logo {
    font-size: 3rem;
  }
  
  h2 {
    font-size: 1.6rem;
  }
}
</style>