<template>
  <div class="position-detail-page">
    <header class="header animate-slide-down">
      <div class="logo">
        <span class="logo-icon">🎓</span>
        <h1>毕业生就业管理系统</h1>
      </div>
      <div class="nav">
        <router-link to="/" class="nav-link">首页</router-link>
        <router-link to="/positions" class="nav-link active">招聘信息</router-link>
        <router-link to="/guidance" class="nav-link">就业指导</router-link>
        <router-link to="/announcements" class="nav-link">政策公告</router-link>
        <router-link to="/messages" class="nav-link">留言咨询</router-link>
      </div>
      <div v-if="!userInfo" class="auth-buttons">
        <router-link to="/login" class="login-btn">
          <span class="btn-icon">🔑</span>
          登录
        </router-link>
        <router-link to="/register" class="register-btn">
          <span class="btn-icon">📝</span>
          注册
        </router-link>
      </div>
      <div v-else class="user-menu">
        <span class="user-name">{{ userInfo.name || userInfo.companyName || userInfo.username }}</span>
        <router-link :to="userDashboard" class="btn-dashboard">
          <span class="btn-icon">👤</span>
          个人中心
        </router-link>
        <button @click="logout" class="btn-logout">
          <span class="btn-icon">🚪</span>
          退出
        </button>
      </div>
    </header>

    <div class="content">
      <div v-if="loading" class="loading animate-fade-in">
        <div class="spinner"></div>
        <p>加载中...</p>
      </div>

      <div v-else-if="position" class="detail-container animate-slide-up">
        <!-- Back Button -->
        <button @click="goBack" class="back-btn hover-lift">
          <span class="btn-icon">←</span>
          返回职位列表
        </button>

        <!-- Primary Position Info Card -->
        <div class="main-card hover-lift">
          <div class="company-header">
            <div class="company-logo">
              {{ position.company_name ? position.company_name.charAt(0) : '企' }}
            </div>
            <div class="company-info">
              <h2 class="company-name">
                <span class="company-icon">🏢</span>
                {{ position.company_name || '未知企业' }}
              </h2>
              <p class="company-location">
                <span class="icon">📍</span>
                {{ position.company_address || position.location || '未指定地址' }}
              </p>
            </div>
          </div>

          <div class="position-title-section">
            <h1 class="position-title">
              <span class="title-icon">💼</span>
              {{ position.position_name || '未知职位' }}
            </h1>
            <div class="tags">
              <span class="tag job-type">
                <span class="tag-icon">📋</span>
                {{ position.job_type || '未指定' }}
              </span>
              <span class="tag salary">
                <span class="tag-icon">💰</span>
                {{ position.salary_min || 0 }} - {{ position.salary_max || 0 }} 元/月
              </span>
              <span class="tag location">
                <span class="tag-icon">📍</span>
                {{ position.location || '未指定' }}
              </span>
              <span class="tag recruit">
                <span class="tag-icon">👥</span>
                招聘 {{ position.recruit_num || 0 }} 人
              </span>
            </div>
          </div>
        </div>

        <!-- Detailed Information Grid -->
        <div class="info-grid">
          <!-- Job Description -->
          <div class="info-card hover-lift">
            <div class="card-header">
              <span class="card-icon">📝</span>
              <h3>职位描述</h3>
            </div>
            <div class="card-content">
              <p v-if="position.description">{{ position.description }}</p>
              <p v-else class="empty-text">暂无职位描述</p>
            </div>
          </div>

          <!-- Requirements -->
          <div class="info-card hover-lift">
            <div class="card-header">
              <span class="card-icon">🎯</span>
              <h3>任职要求</h3>
            </div>
            <div class="card-content">
              <p v-if="position.requirements">{{ position.requirements }}</p>
              <p v-else class="empty-text">暂无任职要求</p>
            </div>
          </div>

          <!-- Work Location -->
          <div class="info-card hover-lift">
            <div class="card-header">
              <span class="card-icon">📍</span>
              <h3>工作地点</h3>
            </div>
            <div class="card-content">
              <p>{{ position.location || position.company_address || '未指定' }}</p>
            </div>
          </div>

          <!-- Compensation Range -->
          <div class="info-card salary-card hover-lift">
            <div class="card-header">
              <span class="card-icon">💵</span>
              <h3>薪资待遇</h3>
            </div>
            <div class="card-content">
              <div class="salary-range">
                <span class="salary-value">{{ position.salary_min || 0 }}</span>
                <span class="salary-separator">-</span>
                <span class="salary-value">{{ position.salary_max || 0 }}</span>
                <span class="salary-unit">元/月</span>
              </div>
            </div>
          </div>
        </div>

        <!-- Action Buttons -->
        <div class="action-section animate-fade-in">
          <button v-if="!hasApplied" @click="handleApply" :disabled="applying" class="apply-btn hover-lift ripple-effect">
            <span class="btn-icon">📨</span>
            {{ applying ? '投递中...' : '立即投递简历' }}
          </button>
          <button v-else disabled class="applied-btn">
            <span class="btn-icon">✅</span>
            已投递，等待回复
          </button>
          <p v-if="!userInfo" class="login-tip">
            <span class="icon">💡</span>
            请先<router-link to="/login">登录</router-link>后再投递简历
          </p>
        </div>
      </div>

      <div v-else class="error-state animate-fade-in">
        <span class="error-icon">❌</span>
        <h2>职位不存在</h2>
        <p>该职位可能已下线或被删除</p>
        <button @click="goBack" class="back-btn">返回职位列表</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { positionApi, applicationApi } from '../api'

const router = useRouter()
const route = useRoute()

const position = ref(null)
const loading = ref(false)
const applying = ref(false)
const hasApplied = ref(false)

const userInfo = computed(() => {
  const user = localStorage.getItem('userInfo')
  return user ? JSON.parse(user) : null
})

const userDashboard = computed(() => {
  if (!userInfo.value) return '#'
  const userType = localStorage.getItem('userType')
  switch (userType) {
    case 'student': return '/student/dashboard'
    case 'company': return '/company/dashboard'
    case 'admin': return '/admin/dashboard'
    case 'teacher': return '/teacher/dashboard'
    default: return '#'
  }
})

onMounted(() => {
  loadPosition()
  checkApplied()
})

const loadPosition = async () => {
  loading.value = true
  try {
    const res = await positionApi.getById(route.params.id)
    if (res.success && res.data) {
      position.value = res.data
    } else {
      console.error('API返回数据无效:', res)
    }
  } catch (err) {
    console.error('加载职位详情失败:', err)
  } finally {
    loading.value = false
  }
}

const checkApplied = async () => {
  if (!userInfo.value) return
  try {
    const res = await applicationApi.getByStudentId(userInfo.value.id)
    const applications = res.data || []
    hasApplied.value = applications.some(
      app => app.position_id === parseInt(route.params.id)
    )
  } catch (err) {
    console.error('检查投递状态失败:', err)
  }
}

const handleApply = async () => {
  if (!userInfo.value) {
    alert('请先登录')
    router.push('/login')
    return
  }

  applying.value = true
  try {
    await applicationApi.apply({
      student_id: userInfo.value.id,
      position_id: parseInt(route.params.id),
      company_id: position.value.company_id,
      resume: userInfo.value.resume || ''
    })
    alert('投递成功！')
    hasApplied.value = true
  } catch (err) {
    alert('投递失败：' + (err.response?.data?.message || err.message))
  } finally {
    applying.value = false
  }
}

const logout = () => {
  localStorage.removeItem('userInfo')
  localStorage.removeItem('userType')
  localStorage.removeItem('token')
  router.push('/')
}

const goBack = () => {
  router.back()
}
</script>

<style scoped>
.position-detail-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8eb 100%);
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 15px 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.3);
  position: sticky;
  top: 0;
  z-index: 100;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
  font-size: 28px;
  animation: float 3s ease-in-out infinite;
}

.header h1 {
  margin: 0;
  font-size: 20px;
  color: white;
  font-weight: 700;
}

.header .nav {
  display: flex;
  gap: 15px;
  align-items: center;
}

.header .nav .nav-link {
  color: rgba(255, 255, 255, 0.9);
  text-decoration: none;
  padding: 8px 16px;
  border-radius: 20px;
  transition: all 0.3s;
  font-size: 14px;
  font-weight: 500;
}

.header .nav .nav-link:hover,
.header .nav .nav-link.active {
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

.auth-buttons {
  display: flex;
  gap: 10px;
  align-items: center;
}

.auth-buttons a {
  color: white;
  text-decoration: none;
  padding: 8px 20px;
  border-radius: 20px;
  transition: all 0.3s;
  font-size: 14px;
  font-weight: 500;
  display: inline-flex;
  align-items: center;
}

.login-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.login-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
}

.register-btn {
  background: white;
  color: #667eea;
}

.register-btn:hover {
  background: rgba(255, 255, 255, 0.9);
  transform: translateY(-2px);
}

.user-menu {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-name {
  color: white;
  font-size: 14px;
  font-weight: 500;
}

.btn-dashboard {
  color: white;
  text-decoration: none;
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 20px;
  transition: all 0.3s;
  font-size: 14px;
  display: inline-flex;
  align-items: center;
}

.btn-dashboard:hover {
  background: rgba(255, 255, 255, 0.3);
}

.btn-logout {
  background: rgba(239, 68, 68, 0.8);
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
  display: inline-flex;
  align-items: center;
}

.btn-logout:hover {
  background: rgba(239, 68, 68, 1);
}

.btn-icon {
  margin-right: 6px;
  font-size: 16px;
}

.content {
  max-width: 1000px;
  margin: 0 auto;
  padding: 30px 20px;
}

.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  color: #666;
}

.spinner {
  width: 50px;
  height: 50px;
  border: 4px solid rgba(102, 126, 234, 0.2);
  border-top-color: #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 20px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.back-btn {
  background: white;
  border: 2px solid #667eea;
  color: #667eea;
  padding: 12px 24px;
  border-radius: 25px;
  cursor: pointer;
  font-size: 15px;
  font-weight: 600;
  transition: all 0.3s;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 25px;
}

.back-btn:hover {
  background: #667eea;
  color: white;
  transform: translateX(-5px);
}

.main-card {
  background: white;
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.08);
  margin-bottom: 25px;
}

.company-header {
  display: flex;
  align-items: center;
  gap: 20px;
  padding-bottom: 25px;
  border-bottom: 2px solid #f0f0f0;
  margin-bottom: 25px;
}

.company-logo {
  width: 80px;
  height: 80px;
  border-radius: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  color: white;
  font-weight: 700;
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.3);
}

.company-info {
  flex: 1;
}

.company-name {
  margin: 0 0 8px;
  font-size: 24px;
  color: #333;
  display: flex;
  align-items: center;
  gap: 10px;
}

.company-icon {
  font-size: 28px;
}

.company-location {
  margin: 0;
  color: #666;
  font-size: 15px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.position-title-section {
  text-align: center;
  padding: 20px 0;
}

.position-title {
  margin: 0 0 25px;
  font-size: 32px;
  color: #333;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.title-icon {
  font-size: 36px;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 12px;
}

.tag {
  padding: 10px 20px;
  border-radius: 25px;
  font-size: 15px;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.tag-icon {
  font-size: 18px;
}

.tag.job-type {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.tag.salary {
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%);
  color: white;
}

.tag.location {
  background: #e8f5e9;
  color: #2e7d32;
}

.tag.recruit {
  background: #fff3e0;
  color: #e65100;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 25px;
}

@media (max-width: 768px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
}

.info-card {
  background: white;
  border-radius: 16px;
  padding: 25px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
}

.info-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 2px solid #f5f5f5;
}

.card-icon {
  font-size: 24px;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.card-content p {
  margin: 0;
  color: #555;
  line-height: 1.8;
  white-space: pre-wrap;
}

.empty-text {
  color: #999 !important;
  font-style: italic;
}

.salary-card {
  background: linear-gradient(135deg, #fff5f5 0%, #fff0f0 100%);
}

.salary-range {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.salary-value {
  font-size: 32px;
  font-weight: 700;
  color: #ff6b6b;
}

.salary-separator {
  font-size: 24px;
  color: #ff6b6b;
}

.salary-unit {
  font-size: 16px;
  color: #666;
}

.action-section {
  text-align: center;
  padding: 30px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.apply-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  padding: 18px 50px;
  border-radius: 30px;
  font-size: 18px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  display: inline-flex;
  align-items: center;
  gap: 10px;
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
}

.apply-btn:hover:not(:disabled) {
  transform: translateY(-3px);
  box-shadow: 0 12px 35px rgba(102, 126, 234, 0.5);
}

.apply-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.applied-btn {
  background: #e8f5e9;
  color: #2e7d32;
  border: 2px solid #2e7d32;
  padding: 18px 50px;
  border-radius: 30px;
  font-size: 18px;
  font-weight: 600;
  cursor: default;
  display: inline-flex;
  align-items: center;
  gap: 10px;
}

.login-tip {
  margin-top: 15px;
  color: #666;
  font-size: 14px;
}

.login-tip a {
  color: #667eea;
  text-decoration: none;
  font-weight: 600;
}

.login-tip a:hover {
  text-decoration: underline;
}

.error-state {
  text-align: center;
  padding: 80px 20px;
}

.error-icon {
  font-size: 60px;
  display: block;
  margin-bottom: 20px;
}

.error-state h2 {
  margin: 0 0 10px;
  color: #333;
}

.error-state p {
  color: #666;
  margin: 0 0 25px;
}

/* Animations */
@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

.hover-lift {
  transition: transform 0.3s, box-shadow 0.3s;
}

.hover-lift:hover {
  transform: translateY(-5px);
}

.animate-slide-down {
  animation: slideDown 0.5s ease-out;
}

.animate-slide-up {
  animation: slideUp 0.5s ease-out;
}

.animate-fade-in {
  animation: fadeIn 0.5s ease-out;
}

@keyframes slideDown {
  from { opacity: 0; transform: translateY(-20px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes slideUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}
</style>
