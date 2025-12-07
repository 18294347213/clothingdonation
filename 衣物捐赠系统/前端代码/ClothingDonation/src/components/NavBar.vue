<template>
  <nav class="navbar">
    <!-- 导航栏的链接，使用router-link进行路由跳转 -->
    <router-link to="/UserHome" class="navbar-item">首页</router-link>
    <router-link to="/DonateClothes" class="navbar-item">捐赠衣物</router-link>
    <router-link to="/DonateRecords" class="navbar-item">捐赠记录</router-link>
    <router-link to="/DonateSuccess" class="navbar-item">成功案例</router-link>
    <router-link to="/UserInfo" class="navbar-item">个人中心</router-link>
  </nav>
</template>

<script setup>
// 无需额外逻辑，仅展示导航链接
</script>

<style scoped>
.navbar {
  background-color: #3498db; /* 蓝色背景，可按需修改 */
  display: flex;
  justify-content: center; /* 链接居中对齐 */
  padding: 10px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1); /* 添加阴影，增加立体感 */
  transition: background-color 0.3s ease; /* 背景颜色过渡效果 */
  position: sticky; /* 粘性定位，方便固定导航栏 */
  top: 0;
  z-index: 100;
}

.navbar-item {
  color: white;
  text-decoration: none;
  margin: 0 15px; /* 链接间的间距，左右都有间距 */
  font-family: 'Arial', sans-serif; /* 更清晰的字体 */
  font-size: 16px;
  font-weight: 500;
  padding: 5px 10px; /* 增加内边距，让链接点击区域更大 */
  border-radius: 5px; /* 圆角，视觉更柔和 */
  transition: all 0.3s ease; /* 所有属性过渡效果 */
}

.navbar-item.active {
  background-color: rgba(255, 255, 255, 0.1); /* 当前激活项的背景色 */
}

.navbar-item:hover {
  background-color: rgba(255, 255, 255, 0.1); /* 鼠标悬停时背景色变化 */
  transform: translateY(-2px); /* 鼠标悬停时轻微上移，增加交互感 */
}
</style>