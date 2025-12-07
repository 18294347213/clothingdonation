



<template>
  <div class="register-wrapper">
    <div class="register-container">
      <div class="register-header">
        <h1>衣物捐赠系统</h1>
        <h2>用户注册</h2>
      </div>
      
      <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>
      
      <form @submit.prevent="handleRegister" class="register-form">
        <div class="form-group">
          <label>用户名</label>
          <input 
            v-model="username" 
            type="text" 
            required 
            placeholder="请输入用户名"
            @blur="validateUsername"
            :class="{ 'error-input': usernameError }"
          >
          <div v-if="usernameError" class="input-error-message">{{ usernameError }}</div>
        </div>
        
        <div class="form-group">
          <label>密码</label>
          <input 
            v-model="password" 
            type="password" 
            required 
            placeholder="请输入密码"
            @blur="validatePassword"
            :class="{ 'error-input': passwordError }"
          >
          <div v-if="passwordError" class="input-error-message">{{ passwordError }}</div>
        </div>
        
        <div class="form-group">
          <label>邮箱</label>
          <input 
            v-model="email" 
            type="email" 
            required 
            placeholder="请输入邮箱"
            @blur="validateEmail"
            :class="{ 'error-input': emailError }"
          >
          <div v-if="emailError" class="input-error-message">{{ emailError }}</div>
        </div>
        
        <div class="form-group">
          <label>电话</label>
          <input 
            v-model="phone" 
            type="tel" 
            placeholder="请输入电话（可选）"
            @blur="validatePhone"
            :class="{ 'error-input': phoneError && phone.length > 0 }"
          >
          <div v-if="phoneError && phone.length > 0" class="input-error-message">{{ phoneError }}</div>
        </div>
        
        <div class="form-group">
          <label>地址</label>
          <input 
            v-model="address" 
            type="text" 
            placeholder="请输入地址（可选）"
          >
        </div>
        
        <button 
          type="submit" 
          class="register-button"
          :disabled="!isFormValid"
        >
          注册
        </button>
      </form>
      
      <div class="login-link">
        已有账号？<router-link to="/user-login">立即登录</router-link>
      </div>
    </div>
  </div>
</template>
<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const username = ref('')
const password = ref('')
const email = ref('')
const phone = ref('')
const address = ref('')
const errorMessage = ref('')

// 错误信息
const usernameError = ref('')
const passwordError = ref('')
const emailError = ref('')
const phoneError = ref('')

// 验证用户名
const validateUsername = () => {
  if (!username.value.trim()) {
    usernameError.value = '用户名不能为空'
    return false
  }
  
  if (username.value.length < 2) {
    usernameError.value = '用户名长度不能少于2个字符'
    return false
  }
  
  if (username.value.length > 20) {
    usernameError.value = '用户名长度不能超过20个字符'
    return false
  }
  
  // 检查用户名是否包含非法字符
  const validChars = /^[a-zA-Z0-9_\u4e00-\u9fa5]+$/
  if (!validChars.test(username.value)) {
    usernameError.value = '用户名只能包含字母、数字、中文、下划线'
    return false
  }
  
  usernameError.value = ''
  return true
}

// 验证密码
const validatePassword = () => {
  if (!password.value) {
    passwordError.value = '密码不能为空'
    return false
  }
  
  if (password.value.length < 6 || password.value.length > 10) {
    passwordError.value = '密码长度应该为6~10个字符！'
    return false
  }
  
  // 密码强度检查
  const hasLetter = /[a-zA-Z]/.test(password.value)
  const hasNumber = /\d/.test(password.value)
  
  if (!hasLetter || !hasNumber) {
    passwordError.value = '密码必须包含字母和数字'
    return false
  }
  
  passwordError.value = ''
  return true
}

// 验证邮箱
const validateEmail = () => {
  if (!email.value.trim()) {
    emailError.value = '邮箱不能为空'
    return false
  }
  
  // 邮箱格式验证
  const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
  if (!emailRegex.test(email.value)) {
    emailError.value = '请输入有效的邮箱地址'
    return false
  }
  
  emailError.value = ''
  return true
}

// 验证电话
const validatePhone = () => {
  // 电话号码是可选的，如果为空则不验证
  if (!phone.value.trim()) {
    phoneError.value = ''
    return true
  }
  
  // 中国手机号码格式验证
  const phoneRegex = /^1[3-9]\d{9}$/
  if (!phoneRegex.test(phone.value)) {
    phoneError.value = '请输入有效的手机号码'
    return false
  }
  
  phoneError.value = ''
  return true
}

// 表单是否有效
const isFormValid = computed(() => {
  return !usernameError.value && 
         !passwordError.value && 
         !emailError.value && 
         !phoneError.value && 
         username.value.trim() && 
         password.value && 
         email.value.trim()
})

// 验证所有字段
const validateAllFields = () => {
  let isValid = true
  
  if (!validateUsername()) isValid = false
  if (!validatePassword()) isValid = false
  if (!validateEmail()) isValid = false
  if (!validatePhone()) isValid = false
  
  return isValid
}

const handleRegister = async () => {
  // 提交前验证所有字段
  if (!validateAllFields()) {
    return
  }
  
  try {
    const response = await axios.post('http://localhost:8080/api/user/register', {
      username: username.value,
      password: password.value,
      email: email.value,
      phone: phone.value,
      address: address.value,
    })
    
    if (response.data.code === 200) {
      alert('注册成功！请登录')
      router.push('/user-login')
    } else if(response.data.code === 500){
      alert('注册失败,用户名或邮箱已存在！')
    }else{
      alert('注册失败！请重试')
    }
  } catch (error) {
    console.error('注册失败:', error)
    errorMessage.value = '网络请求失败，请重试'
  }
}
</script>

<style scoped>
.register-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 20px;
}

.register-container {
  width: 350px; /* 容器宽度减小 */
  padding: 15px 20px; /* 上下内边距减小 */
  background: white;
  border-radius: 8px; /* 圆角减小 */
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1); /* 阴影微调 */
}

/* 标题区域优化 */
.register-header {
  margin-bottom: 10px; /* 标题底部间距减小 */
  text-align: center;
}

.register-header h1 {
  font-size: 1.2rem; /* 标题字体减小 */
  margin-bottom: 2px; /* 标题底部间距减小 */
  color: #3a5a9f;
}

.register-header h2 {
  font-size: 0.9rem; /* 副标题字体减小 */
  color: #666;
}

/* 表单元素优化 */
.register-form {
  margin: 8px 0; /* 表单上下间距减小 */
  text-align: center;
}

.form-group {
  margin-bottom: 10px; /* 表单项间距减小 */
  text-align: left;
}

.form-group label {
  display: block;
  font-size: 0.8rem; /* 标签字体减小 */
  margin-bottom: 3px; /* 标签底部间距减小 */
  color: #444;
}

/* 输入框优化 */
.form-group input {
  width: 100%;
  padding: 6px 10px; /* 输入框内边距减小 */
  border-radius: 4px; /* 圆角减小 */
  border: 1px solid #e0e0e0;
  transition: all 0.2s ease;
  box-sizing: border-box;
  font-size: 0.9rem; /* 输入文字体减小 */
}

.form-group input:focus {
  outline: none;
  border-color: #4a90e2;
  box-shadow: 0 0 0 2px rgba(74, 144, 226, 0.15);
}

/* 错误状态样式 */
.error-input {
  border-color: #e74c3c !important;
  background-color: #fff5f5;
}

.input-error-message {
  margin-top: 2px; /* 错误提示间距减小 */
  font-size: 0.75rem; /* 错误提示字体减小 */
  text-align: left;
}

/* 按钮优化 */
.register-button {
  width: 100%;
  padding: 8px 15px; /* 按钮内边距减小 */
  border-radius: 4px; /* 圆角减小 */
  background: #4a6baf;
  color: white;
  font-size: 0.9rem; /* 按钮字体减小 */
  transition: all 0.2s ease;
  margin-top: 10px; /* 按钮顶部间距减小 */
}

.register-button:hover {
  background: #3a5a9f;
  cursor: pointer;
}

.register-button:disabled {
  background: #d0d7e8;
  color: #666;
}

/* 错误消息居中 */
.error-message {
  font-size: 0.75rem; /* 错误消息字体减小 */
  padding: 5px; /* 内边距减小 */
  margin: 5px 0; /* 间距减小 */
  text-align: center;
}

/* 登录链接居中 */
.login-link {
  font-size: 0.8rem; /* 链接字体减小 */
  margin-top: 8px; /* 顶部间距减小 */
  text-align: center;
}
</style>