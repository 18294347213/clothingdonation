<!-- App.vue 主布局组件 -->
<template>
    <div>
      <!-- 固定导航栏 -->
      <nav class="navbar">
        <router-link 
          to="/user-home" 
          class="navbar-item"
          active-class="active"
        >首页</router-link>
  
        <router-link 
          to="/donate-clothes" 
          class="navbar-item"
          active-class="active"
        >捐赠衣物</router-link>
        <router-link 
          to="/donate-records" 
          class="navbar-item"
          active-class="active"
        >捐赠记录</router-link>
        <router-link 
          to="/donate-success" 
          class="navbar-item"
          active-class="active"
        >成功案例</router-link>
        <router-link 
          to="/user-info" 
          class="navbar-item"
          active-class="active"
        >个人中心</router-link>
      </nav>
  
      <!-- 动态内容区域 -->
      <div>
        <router-view></router-view>
      </div>
    </div>
  </template>
  
  <script>
  export default {
    name: 'App'
  }
  </script>
  
<style scoped>
 
  /* 固定导航栏样式 */
  .navbar {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    z-index: 1000;
    background-color: #3498db;
    display: flex;
    justify-content: center;
    padding: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    flex-wrap: wrap;
  }
  
  .navbar-item {
    color: white;
    text-decoration: none;
    margin: 0 16px;
    font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
    font-size: 16px;
    font-weight: 500;
    padding: 8px 16px;
    border-radius: 6px;
    transition: all 0.3s ease;
    white-space: nowrap;
  }
  
  .navbar-item.active {
    background-color: rgba(255, 255, 255, 0.2);
    transform: scale(1.05);
  }
  
  .navbar-item:hover {
    background-color: rgba(255, 255, 255, 0.15);
    transform: translateY(-2px);
  }
  
  
  /* 响应式设计 */
  @media (max-width: 768px) {
    .navbar {
      padding: 8px;
      justify-content: flex-start;
      overflow-x: auto;
    }
  
    .navbar-item {
      font-size: 14px;
      margin: 0 8px;
      padding: 6px 12px;
    }
  
    .content-container {
      margin-top: 56px;
      padding: 16px;
      min-height: calc(100vh - 56px);
    }
  }
  
  @media (max-width: 480px) {
    .navbar {
      flex-wrap: nowrap;
      padding: 8px 4px;
    }
  
    .navbar-item {
      font-size: 13px;
      margin: 0 4px;
      padding: 4px 8px;
    }
  
    .content-container {
      margin-top: 48px;
      min-height: calc(100vh - 48px);
    }
  }
  </style>