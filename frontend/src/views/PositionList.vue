<template>
  <div class="position-list-page">
    <!-- Top Navigation -->
    <header class="header">
      <div class="container">
        <div class="logo">毕业生就业管理系统</div>
        <nav class="nav">
          <router-link to="/">首页</router-link>
          <router-link to="/positions" class="active">招聘信息</router-link>
          <router-link to="/guidance">就业指导</router-link>
          <router-link to="/announcements">政策公告</router-link>
          <router-link to="/messages">留言咨询</router-link>
          <div v-if="!userInfo" class="auth-buttons">
            <router-link to="/login">登录</router-link>
            <router-link to="/register">注册</router-link>
          </div>
          <div v-else class="user-menu">
            <span>{{ userInfo.name || userInfo.companyName || userInfo.username }}</span>
            <router-link :to="userDashboard" class="btn-dashboard">个人中心</router-link>
            <button @click="logout" class="btn-logout">退出</button>
          </div>
        </nav>
      </div>
    </header>

    <!-- Main Content -->
    <main class="main-content">
      <!-- Search and Filter -->
      <section class="hero-section">
        <div class="container">
          <h1 class="animate-slide-down">招聘职位中心</h1>
          <p class="subtitle animate-fade-in" style="animation-delay: 0.2s;">发现适合你的职业机会，开启精彩人生</p>
          <div class="search-box animate-scale-in" style="animation-delay: 0.4s;">
            <input v-model="searchKeyword" type="text" placeholder="搜索职位名称、公司..." @keyup.enter="handleSearch">
            <button @click="handleSearch">搜索</button>
          </div>
          <div class="filter-tabs animate-fade-in" style="animation-delay: 0.6s;">
            <button :class="{ active: filterType === '' && filterLocation === '' }" @click="clearFilters">全部</button>
            <button :class="{ active: filterType === '全职' }" @click="filterByType('全职')">全职</button>
            <button :class="{ active: filterType === '兼职' }" @click="filterByType('兼职')">兼职</button>
            <button :class="{ active: filterType === '实习' }" @click="filterByType('实习')">实习</button>
            <select v-model="filterLocation" @change="handleSearch" class="location-select">
              <option value="">全部地区</option>
              <option value="北京">北京</option>
              <option value="上海">上海</option>
              <option value="杭州">杭州</option>
              <option value="深圳">深圳</option>
              <option value="广州">广州</option>
              <option value="成都">成都</option>
              <option value="武汉">武汉</option>
            </select>
          </div>
        </div>
      </section>

      <!-- Position List -->
      <section class="section">
        <div class="container">
          <div class="section-header">
            <h2>职位列表</h2>
            <span class="total-count">共 {{ filteredPositions.length }} 个职位</span>
          </div>

          <div v-if="loading" class="loading-container">
            <div class="spinner"></div>
            <p>加载中...</p>
          </div>

          <div v-else-if="filteredPositions.length === 0" class="empty-state">
            <div class="empty-icon">📭</div>
            <h3>暂无职位信息</h3>
            <p>没有找到符合条件的职位</p>
          </div>

          <div v-else class="position-list">
            <div v-for="(position, index) in filteredPositions" :key="position.id" 
                 class="position-item animate-slide-up"
                 :style="{ animationDelay: (index * 0.1) + 's' }"
                 @click="viewDetail(position.id)">
              <div class="position-header">
                <div class="company-logo">
                  {{ position.company_name ? position.company_name.charAt(0) : '企' }}
                </div>
                <div class="position-info">
                  <h3>{{ position.position_name || '未知职位' }}</h3>
                  <span class="company-name">
                    <span class="icon">🏢</span>
                    {{ position.company_name || '未知企业' }}
                  </span>
                </div>
                <span class="job-type-tag" :class="getJobTypeClass(position.job_type)">
                  {{ position.job_type || '未指定' }}
                </span>
              </div>
              <div class="position-body">
                <div class="info-tags">
                  <span class="info-tag salary">
                    <span class="tag-icon">💰</span>
                    {{ position.salary_min || 0 }}-{{ position.salary_max || 0 }}/月
                  </span>
                  <span class="info-tag location">
                    <span class="tag-icon">📍</span>
                    {{ position.location || '未指定' }}
                  </span>
                  <span class="info-tag recruit">
                    <span class="tag-icon">👥</span>
                    招{{ position.recruit_num || 0 }}人
                  </span>
                </div>
                <p class="description">
                  {{ truncateText(position.description || position.requirements, 100) }}
                </p>
              </div>
              <div class="position-footer">
                <span class="post-time">
                  <span class="icon">📅</span>
                  {{ formatDate(position.create_time) }}
                </span>
                <button class="view-btn">查看详情 →</button>
              </div>
            </div>
          </div>
        </div>
      </section>
    </main>

    <!-- Footer -->
    <footer class="footer">
      <div class="container">
        <p>&copy; 2024 毕业生就业管理系统. All rights reserved.</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { positionApi } from '../api'

const router = useRouter()
const route = useRoute()

const positions = ref([])
const loading = ref(false)
const searchKeyword = ref('')
const filterType = ref('')
const filterLocation = ref('')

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

const filteredPositions = computed(() => {
  let result = positions.value

  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(p =>
      (p.position_name && p.position_name.toLowerCase().includes(keyword)) ||
      (p.company_name && p.company_name.toLowerCase().includes(keyword))
    )
  }

  if (filterType.value) {
    result = result.filter(p => p.job_type === filterType.value)
  }

  if (filterLocation.value) {
    result = result.filter(p => p.location && p.location.includes(filterLocation.value))
  }

  return result
})

onMounted(() => {
  if (route.query.keyword) {
    searchKeyword.value = String(route.query.keyword)
  }
  loadPositions()
})

const loadPositions = async () => {
  loading.value = true
  try {
    const res = await positionApi.getAll()
    if (res.success && res.data) {
      positions.value = res.data
    }
  } catch (err) {
    console.error('加载职位失败:', err)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  // Search filtering is handled via computed property
}

const filterByType = (type) => {
  if (filterType.value === type) {
    filterType.value = ''
  } else {
    filterType.value = type
  }
}

const clearFilters = () => {
  filterType.value = ''
  filterLocation.value = ''
}

const viewDetail = (id) => {
  router.push(`/positions/${id}`)
}

const logout = () => {
  localStorage.removeItem('userInfo')
  localStorage.removeItem('userType')
  localStorage.removeItem('token')
  router.push('/')
}

const truncateText = (text, length) => {
  if (!text) return '暂无描述'
  return text.length > length ? text.substring(0, length) + '...' : text
}

const formatDate = (dateStr) => {
  if (!dateStr) return '未知时间'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}

const getJobTypeClass = (type) => {
  switch (type) {
    case '全职': return 'type-full'
    case '兼职': return 'type-part'
    case '实习': return 'type-intern'
    default: return 'type-other'
  }
}
</script>

<style scoped>
@import '../assets/modern.css';

.position-list-page {
  min-height: 100vh;
  background: linear-gradient(to bottom, #f8fafc 0%, #e2e8f0 100%);
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 0;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.header .container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 2rem;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 2rem;
}

.logo {
  font-size: 1.5rem;
  font-weight: bold;
}

.nav {
  display: flex;
  gap: 2rem;
  align-items: center;
}

.nav a {
  color: white;
  text-decoration: none;
  padding: 0.5rem 1rem;
  border-radius: 8px;
  transition: all 0.3s;
}

.nav a:hover,
.nav a.active {
  background: rgba(255, 255, 255, 0.2);
}

.auth-buttons {
  display: flex;
  gap: 1rem;
}

.auth-buttons a {
  color: white;
  text-decoration: none;
  padding: 0.5rem 1.5rem;
  border-radius: 8px;
  transition: all 0.3s;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.auth-buttons a:hover {
  background: rgba(255, 255, 255, 0.2);
}

.user-menu {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.user-menu span {
  color: white;
}

.btn-dashboard {
  color: white;
  text-decoration: none;
  padding: 0.5rem 1rem;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 8px;
  transition: all 0.3s;
}

.btn-dashboard:hover {
  background: rgba(255, 255, 255, 0.3);
}

.btn-logout {
  background: rgba(239, 68, 68, 0.8);
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-logout:hover {
  background: rgba(239, 68, 68, 1);
}

.hero-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 4rem 0 3rem;
  text-align: center;
}

.hero-section h1 {
  color: white;
  font-size: 2.5rem;
  margin-bottom: 0.5rem;
}

.hero-section .subtitle {
  color: rgba(255, 255, 255, 0.9);
  font-size: 1.1rem;
  margin-bottom: 2rem;
}

.search-box {
  display: flex;
  max-width: 600px;
  margin: 0 auto 2rem;
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.search-box input {
  flex: 1;
  padding: 1rem 1.5rem;
  border: none;
  font-size: 1rem;
  outline: none;
}

.search-box button {
  padding: 1rem 2rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  font-size: 1rem;
  cursor: pointer;
  transition: all 0.3s;
}

.search-box button:hover {
  opacity: 0.9;
}

.filter-tabs {
  display: flex;
  justify-content: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.filter-tabs button {
  padding: 0.75rem 1.5rem;
  border: 2px solid rgba(255, 255, 255, 0.3);
  background: transparent;
  color: white;
  border-radius: 25px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 0.9rem;
}

.filter-tabs button:hover,
.filter-tabs button.active {
  background: rgba(255, 255, 255, 0.2);
  border-color: white;
}

.location-select {
  padding: 0.75rem 1.5rem;
  border: 2px solid rgba(255, 255, 255, 0.3);
  background: transparent;
  color: white;
  border-radius: 25px;
  cursor: pointer;
  font-size: 0.9rem;
  outline: none;
}

.location-select option {
  color: #333;
  background: white;
}

.section {
  padding: 3rem 0;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.section-header h2 {
  font-size: 1.5rem;
  color: #1f2937;
}

.total-count {
  color: #6b7280;
  font-size: 0.9rem;
}

.loading-container {
  text-align: center;
  padding: 4rem 0;
}

.spinner {
  width: 50px;
  height: 50px;
  border: 4px solid #e5e7eb;
  border-top-color: #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-state {
  text-align: center;
  padding: 4rem 0;
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
}

.empty-state h3 {
  color: #4b5563;
  margin-bottom: 0.5rem;
}

.empty-state p {
  color: #9ca3af;
}

.position-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.position-item {
  background: white;
  border-radius: 16px;
  padding: 1.5rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.3s;
}

.position-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.1);
}

.position-header {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1rem;
}

.company-logo {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 1.5rem;
  font-weight: bold;
  flex-shrink: 0;
}

.position-info {
  flex: 1;
}

.position-info h3 {
  margin: 0 0 0.25rem;
  font-size: 1.2rem;
  color: #1f2937;
}

.company-name {
  color: #6b7280;
  font-size: 0.9rem;
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.job-type-tag {
  padding: 0.4rem 1rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 600;
}

.type-full {
  background: #d1fae5;
  color: #059669;
}

.type-part {
  background: #fef3c7;
  color: #d97706;
}

.type-intern {
  background: #dbeafe;
  color: #2563eb;
}

.type-other {
  background: #f3e8ff;
  color: #9333ea;
}

.position-body {
  margin-bottom: 1rem;
}

.info-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
  margin-bottom: 0.75rem;
}

.info-tag {
  display: flex;
  align-items: center;
  gap: 0.25rem;
  font-size: 0.9rem;
  color: #4b5563;
}

.info-tag.salary {
  color: #ef4444;
  font-weight: 600;
}

.description {
  color: #6b7280;
  line-height: 1.6;
  margin: 0;
}

.position-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 1rem;
  border-top: 1px solid #f3f4f6;
}

.post-time {
  color: #9ca3af;
  font-size: 0.85rem;
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.view-btn {
  padding: 0.5rem 1rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: all 0.3s;
}

.view-btn:hover {
  opacity: 0.9;
  transform: translateX(4px);
}

.footer {
  background: #1f2937;
  color: white;
  padding: 2rem 0;
  text-align: center;
}

.footer p {
  color: #9ca3af;
  margin: 0;
}

/* Animation utility classes */
.animate-slide-down {
  animation: fadeInDown 0.6s ease-out;
}

.animate-fade-in {
  animation: fadeIn 0.6s ease-out;
}

.animate-scale-in {
  animation: scaleIn 0.6s ease-out;
}

.animate-slide-up {
  animation: fadeInUp 0.6s ease-out;
}

@keyframes fadeInDown {
  from { opacity: 0; transform: translateY(-20px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes scaleIn {
  from { opacity: 0; transform: scale(0.9); }
  to { opacity: 1; transform: scale(1); }
}

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.icon {
  font-size: 1rem;
}

@media (max-width: 768px) {
  .header .container {
    flex-direction: column;
    gap: 1rem;
  }

  .nav {
    flex-wrap: wrap;
    justify-content: center;
  }

  .filter-tabs {
    flex-direction: column;
    align-items: center;
  }

  .position-header {
    flex-wrap: wrap;
  }

  .info-tags {
    flex-direction: column;
    gap: 0.5rem;
  }
}
</style>
