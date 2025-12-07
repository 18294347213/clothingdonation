<template>
  <div class="admin-home-container">
    <!-- 背景层 -->
    <div class="background-layer" :style="{ backgroundImage: `url(${bgImage})` }"></div>

    <!-- 侧边导航栏 -->
    <div class="sidebar">
      <ul>
        <li><router-link :to="{ name: 'Home' }">管理员首页</router-link></li>
        <li><router-link :to="{ name: 'DonationManagement' }">衣物捐赠管理</router-link></li>
        <li><router-link :to="{ name: 'AllocationManagement' }">衣物分配管理</router-link></li>
        <li><router-link :to="{ name: 'PartnerManagement' }">合作伙伴管理</router-link></li>
        <li><router-link :to="{ name: 'SuccessStoryManagement' }">成功案例管理</router-link></li>
      </ul>
    </div>

    <!-- 管理员信息和退出登录按钮 -->
    <div class="admin-controls">
      <div class="admin-info">
        <span class="admin-name"> <i class="fa fa-user-circle mr-2"></i>Admin </span>
        <button @click="logout" class="logout-btn">
          <i class="fa fa-sign-out-alt mr-1"></i>退出登录
        </button>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <router-view />
    </div>
  </div>
</template>

<script setup lang="ts">
import bgImage from '@/assets/img_2.jpg'
import { useRouter } from 'vue-router'

const router = useRouter()

// 退出登录方法
const logout = () => {
  // 清除本地存储的token或用户信息
  localStorage.removeItem('adminToken')
  // 跳转到登录页面
  router.push({ name: 'AdminLogin' })
}
</script>

<style scoped>
.admin-home-container {
  position: relative;
  min-height: 100vh;
}

.background-layer {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: url('@/assets/admin-bg.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  z-index: -1;
  opacity: 0.8;
}

/* 新增：管理员控制区域样式 */
.admin-controls {
  position: fixed;
  top: 20px;
  right: 20px;
  z-index: 3;
}

.admin-info {
  display: flex;
  align-items: center;
  gap: 15px;
  background: rgba(40, 50, 60, 0.95);
  backdrop-filter: blur(5px);
  padding: 8px 16px;
  border-radius: 30px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
  transition: transform 0.3s ease;
}

.admin-info:hover {
  transform: translateY(-2px);
}

.admin-name {
  color: #f0f0f0;
  font-weight: 500;
  font-size: 15px;
  cursor: default;
  display: flex;
  align-items: center;
}

.logout-btn {
  background: rgba(255, 255, 255, 0.1);
  border: none;
  color: #f0f0f0;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  padding: 6px 12px;
  border-radius: 20px;
}

.logout-btn:hover {
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
  transform: scale(1.05);
}

.sidebar {
  position: fixed;
  left: 0;
  top: 0;
  width: 240px;
  height: 100vh;
  background: rgba(40, 50, 60, 0.95);
  backdrop-filter: blur(5px);
  padding: 30px 20px;
  box-shadow: 4px 0 15px rgba(0, 0, 0, 0.1);
  z-index: 1;
}

.sidebar ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.sidebar li {
  margin: 18px 0;
  transition: transform 0.3s ease;
}

.sidebar li:hover {
  transform: translateX(8px);
}

.sidebar a {
  color: #f0f0f0;
  text-decoration: none;
  font-size: 16px;
  font-weight: 500;
  padding: 10px 15px;
  border-radius: 6px;
  display: block;
  transition: all 0.3s ease;
}

.sidebar a:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.sidebar a.router-link-exact-active {
  background: rgba(74, 144, 226, 0.9);
  color: white;
  box-shadow: 0 4px 12px rgba(74, 144, 226, 0.3);
}

.main-content {
  background: transparent !important;
  backdrop-filter: none;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .sidebar {
    width: 180px;
  }

  .admin-controls {
    top: 15px;
    right: 15px;
  }

  .admin-info {
    padding: 6px 12px;
    gap: 10px;
  }

  .admin-name {
    font-size: 14px;
  }

  .logout-btn {
    font-size: 13px;
    padding: 5px 10px;
  }

  .main-content {
    margin-left: 180px;
    padding: 20px;
  }
}

.mr-1 {
  margin-right: 4px;
}
.mr-2 {
  margin-right: 8px;
}
</style>
