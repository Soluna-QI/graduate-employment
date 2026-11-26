<template>
  <div class="placeholder-page">
    <div class="container">
      <h1>招聘会</h1>
      <p>该页面功能正在开发中...</p>
      <router-link to="/" class="btn-back">返回首页</router-link>
    </div>
  </div>
</template>

<script setup>
</script>

<style scoped>
.placeholder-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
}

.container {
  text-align: center;
  padding: 40px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.container h1 {
  font-size: 32px;
  color: #333;
  margin-bottom: 20px;
}

.container p {
  font-size: 18px;
  color: #666;
  margin-bottom: 30px;
}

.btn-back {
  display: inline-block;
  padding: 12px 30px;
  background: #667eea;
  color: white;
  text-decoration: none;
  border-radius: 4px;
  transition: background 0.3s;
}

.btn-back:hover {
  background: #5568d3;
}
</style>
