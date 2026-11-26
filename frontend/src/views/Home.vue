<template>
  <div class="home-page">
    <!-- Top Navigation -->
    <header class="header">
      <div class="container">
        <div class="logo">毕业生就业管理系统</div>
        <nav class="nav">
          <router-link to="/" class="active">首页</router-link>
          <router-link to="/positions">招聘信息</router-link>
          <router-link to="/guidance">就业指导</router-link>
          <router-link to="/employment-info">就业信息</router-link>
          <router-link to="/announcements">政策公告</router-link>
          <router-link to="/job-fairs">招聘会</router-link>
          <router-link to="/statistics">数据统计</router-link>
          <router-link to="/messages">留言咨询</router-link>
          <div v-if="!userInfo" class="auth-buttons">
            <router-link to="/login">登录</router-link>
            <router-link to="/register">注册</router-link>
          </div>
          <div v-else class="user-menu">
            <span>{{ userInfo.name || userInfo.companyName || userInfo.name }}</span>
            <router-link :to="userDashboard" class="btn-dashboard">个人中心</router-link>
            <button @click="logout" class="btn-logout">退出</button>
          </div>
        </nav>
      </div>
    </header>

    <!-- Main Content Area -->
    <main class="main-content">
      <!-- Hero Search and Stats -->
      <section class="hero-section">
        <div class="container">
          <h1>欢迎来到毕业生就业管理系统</h1>
          <p class="subtitle">连接毕业生与企业，助力就业梦想</p>
          <div class="search-box">
            <input v-model="searchKeyword" type="text" placeholder="搜索职位、企业或就业信息" @keyup.enter="handleSearch">
            <button @click="handleSearch">搜索</button>
          </div>
          <div class="stats">
            <div class="stat-item animate-pop-in" style="animation-delay: 0.1s">
              <span class="stat-icon">💼</span>
              <div class="stat-number">{{ animatedStats.positions }}</div>
              <div class="stat-label">招聘职位</div>
            </div>
            <div class="stat-item animate-pop-in" style="animation-delay: 0.2s">
              <span class="stat-icon">🏢</span>
              <div class="stat-number">{{ animatedStats.companies }}</div>
              <div class="stat-label">入驻企业</div>
            </div>
            <div class="stat-item animate-pop-in" style="animation-delay: 0.3s">
              <span class="stat-icon">📚</span>
              <div class="stat-number">{{ animatedStats.guidance }}</div>
              <div class="stat-label">就业指导</div>
            </div>
            <div class="stat-item animate-pop-in" style="animation-delay: 0.4s">
              <span class="stat-icon">🎪</span>
              <div class="stat-number">{{ animatedStats.jobFairs }}</div>
              <div class="stat-label">招聘会</div>
            </div>
          </div>
        </div>
      </section>

      <!-- Latest Employment News -->
      <section class="section">
        <div class="container">
          <div class="section-header">
            <h2>最新就业信息</h2>
            <router-link to="/employment-info">查看更多 &rarr;</router-link>
          </div>
          <div class="card-grid">
            <div v-for="item in employmentInfoList" :key="item.id" class="info-card" @click="viewEmploymentInfo(item.id)">
              <div class="info-cover">
                <img v-if="item.coverImage" :src="item.coverImage" :alt="item.title">
                <div v-else class="placeholder-cover">
                  <span class="placeholder-icon">📰</span>
                </div>
              </div>
              <div class="info-content">
                <h3>{{ item.title }}</h3>
                <p class="info-type">{{ item.infoType }}</p>
                <p class="info-meta">
                  <span>{{ item.authorName }}</span>
                  <span>{{ formatDate(item.createdAt) }}</span>
                </p>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- Hot Positions -->
      <section class="section bg-light">
        <div class="container">
          <div class="section-header">
            <h2>热门职位</h2>
            <router-link to="/positions">查看更多 &rarr;</router-link>
          </div>
          <div class="position-grid">
            <div v-for="position in hotPositions" :key="position.id" class="position-card" @click="viewPosition(position.id)">
              <h3>{{ position.position_name }}</h3>
              <p class="company">{{ position.company_name }}</p>
              <p class="salary">{{ position.salary_min }} - {{ position.salary_max }} 元</p>
              <p class="location">{{ position.location }}</p>
            </div>
          </div>
        </div>
      </section>

      <!-- Career Guidance -->
      <section class="section">
        <div class="container">
          <div class="section-header">
            <h2>就业指导</h2>
            <router-link to="/guidance">查看更多 &rarr;</router-link>
          </div>
          <div class="guidance-grid">
            <div v-for="guide in guidanceList" :key="guide.id" class="guidance-card" @click="viewGuidance(guide.id)">
              <div class="guidance-cover">
                <img v-if="guide.coverImage" :src="guide.coverImage" :alt="guide.title">
                <div v-else class="placeholder-cover">
                  <span class="placeholder-icon">📚</span>
                </div>
              </div>
              <div class="guidance-content">
                <h3>{{ guide.title }}</h3>
                <p class="guidance-meta">
                  <span>{{ guide.teacher_name }}</span>
                  <span>{{ formatDate(guide.createdAt) }}</span>
                </p>
                <p class="guidance-views">{{ guide.view_count }} 阅读</p>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- Policy Announcements -->
      <section class="section bg-light">
        <div class="container">
          <div class="section-header">
            <h2>政策公告</h2>
            <router-link to="/announcements">查看更多 &rarr;</router-link>
          </div>
          <div class="announcement-list">
            <div v-for="announcement in announcementList" :key="announcement.id" class="announcement-item" @click="viewAnnouncement(announcement.id)">
              <h3>{{ announcement.title }}</h3>
              <p class="announcement-meta">
                <span>{{ announcement.category }}</span>
                <span>{{ formatDate(announcement.createdAt) }}</span>
                <span>{{ announcement.view_count }} 阅读</span>
              </p>
            </div>
          </div>
        </div>
      </section>

      <!-- Upcoming Job Fairs -->
      <section class="section" v-if="jobFairList.length > 0">
        <div class="container">
          <div class="section-header">
            <h2>即将举行的招聘会</h2>
            <router-link to="/job-fairs">查看更多 &rarr;</router-link>
          </div>
          <div class="jobfair-grid">
            <div v-for="fair in jobFairList" :key="fair.id" class="jobfair-card">
              <h3>{{ fair.title }}</h3>
              <p class="jobfair-time">{{ formatDateTime(fair.fairTime) }}</p>
              <p class="jobfair-location">{{ fair.location }}</p>
              <p class="jobfair-participants">
                已报名: {{ fair.currentParticipants }} / {{ fair.maxParticipants || '不限' }}
              </p>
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
import { ref, onMounted, onUnmounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { positionApi, employmentInfoApi, guidanceApi, announcementApi, jobFairApi, companyApi } from '../api'

const router = useRouter()

const searchKeyword = ref('')
const userInfo = ref(null)
const employmentInfoList = ref([])
const hotPositions = ref([])
const guidanceList = ref([])
const announcementList = ref([])
const jobFairList = ref([])
const stats = ref({
  positions: 0,
  companies: 0,
  guidance: 0,
  jobFairs: 0
})

// Animated stat counters
const animatedStats = ref({
  positions: 0,
  companies: 0,
  guidance: 0,
  jobFairs: 0
})

// Incrementally animate numeric counters
const animateNumber = (key, target) => {
  const current = animatedStats.value[key]
  const diff = target - current
  const step = Math.ceil(Math.abs(diff) / 20) || 1
  
  if (diff === 0) return
  
  const timer = setInterval(() => {
    if (animatedStats.value[key] < target) {
      animatedStats.value[key] = Math.min(animatedStats.value[key] + step, target)
    } else if (animatedStats.value[key] > target) {
      animatedStats.value[key] = Math.max(animatedStats.value[key] - step, target)
    }
    
    if (animatedStats.value[key] === target) {
      clearInterval(timer)
    }
  }, 30)
}

// Animate counters when stats change
watch(stats, (newStats) => {
  Object.keys(newStats).forEach(key => {
    animateNumber(key, newStats[key])
  })
}, { deep: true })

const userDashboard = computed(() => {
  if (!userInfo.value) return '#'
  const userType = localStorage.getItem('userType')
  if (userType === 'student') return '/student/dashboard'
  if (userType === 'company') return '/company/dashboard'
  if (userType === 'admin') return '/admin/dashboard'
  if (userType === 'teacher') return '/teacher/dashboard'
  return '#'
})

let statsRefreshTimer = null

onMounted(() => {
  loadUserInfo()
  loadEmploymentInfo()
  loadHotPositions()
  loadGuidance()
  loadAnnouncements()
  loadJobFairs()
  loadStats()

  // Auto-refresh homepage stats every 30s
  statsRefreshTimer = setInterval(() => {
    loadStats()
  }, 30000)
})

onUnmounted(() => {
  if (statsRefreshTimer) {
    clearInterval(statsRefreshTimer)
    statsRefreshTimer = null
  }
})

const loadUserInfo = () => {
  const userStr = localStorage.getItem('userInfo')
  if (userStr) {
    userInfo.value = JSON.parse(userStr)
  }
}

const loadEmploymentInfo = async () => {
  try {
    const res = await employmentInfoApi.getAll({ limit: 6 })
    employmentInfoList.value = res.data || []
  } catch (err) {
    console.error('加载就业信息失败:', err)
  }
}

const loadHotPositions = async () => {
  try {
    const res = await positionApi.getAll({ limit: 6 })
    console.log('热门职位API返回:', res)
    hotPositions.value = res.data || []
    console.log('热门职位数据:', hotPositions.value)
  } catch (err) {
    console.error('加载热门职位失败:', err)
  }
}

const loadGuidance = async () => {
  try {
    const res = await guidanceApi.getAll({ limit: 6 })
    guidanceList.value = res.data || []
  } catch (err) {
    console.error('加载就业指导失败:', err)
  }
}

const loadAnnouncements = async () => {
  try {
    const res = await announcementApi.getAll({ limit: 6 })
    announcementList.value = res.data || []
  } catch (err) {
    console.error('加载政策公告失败:', err)
  }
}

const loadJobFairs = async () => {
  try {
    const res = await jobFairApi.getUpcoming()
    jobFairList.value = res.data || []
  } catch (err) {
    console.error('加载招聘会失败:', err)
  }
}

const loadStats = async () => {
  try {
    const [posRes, comRes, guideRes, fairRes] = await Promise.all([
      positionApi.getAll(),
      companyApi.getAll(),
      guidanceApi.getAll(),
      jobFairApi.getAll()
    ])
    stats.value.positions = (posRes.data || []).length
    stats.value.companies = (comRes.data || []).length
    stats.value.guidance = (guideRes.data || []).length
    stats.value.jobFairs = (fairRes.data || []).length
  } catch (err) {
    console.error('加载统计数据失败:', err)
  }
}

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push(`/positions?keyword=${encodeURIComponent(searchKeyword.value)}`)
  }
}

const viewEmploymentInfo = (id) => {
  router.push(`/employment-info/${id}`)
}

const viewPosition = (id) => {
  router.push(`/positions/${id}`)
}

const viewGuidance = (id) => {
  router.push(`/guidance/${id}`)
}

const viewAnnouncement = (id) => {
  router.push(`/announcements/${id}`)
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

const formatDateTime = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

const logout = () => {
  localStorage.removeItem('userInfo')
  localStorage.removeItem('userType')
  localStorage.removeItem('token')
  userInfo.value = null
  router.push('/login')
}
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.header {
  background: white;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header .container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 70px;
}

.logo {
  font-size: 24px;
  font-weight: bold;
  color: #667eea;
}

.nav {
  display: flex;
  align-items: center;
  gap: 30px;
}

.nav a {
  text-decoration: none;
  color: #333;
  font-size: 16px;
  transition: color 0.3s;
}

.nav a:hover,
.nav a.active {
  color: #667eea;
}

.auth-buttons {
  display: flex;
  gap: 15px;
}

.auth-buttons a {
  padding: 8px 20px;
  border: 1px solid #667eea;
  border-radius: 4px;
  transition: all 0.3s;
}

.auth-buttons a:last-child {
  background: #667eea;
  color: white;
}

.auth-buttons a:hover {
  background: #5568d3;
  color: white;
}

.user-menu {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-menu span {
  color: #333;
}

.btn-dashboard {
  padding: 8px 20px;
  background: #667eea;
  color: white;
  border-radius: 4px;
  text-decoration: none;
}

.btn-logout {
  padding: 8px 20px;
  background: #95a5a6;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.main-content {
  padding: 20px 0;
}

.hero-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 80px 0;
  text-align: center;
}

.hero-section h1 {
  font-size: 48px;
  margin-bottom: 10px;
}

.subtitle {
  font-size: 20px;
  margin-bottom: 40px;
  opacity: 0.9;
}

.search-box {
  max-width: 600px;
  margin: 0 auto 50px;
  display: flex;
  gap: 10px;
}

.search-box input {
  flex: 1;
  padding: 15px 20px;
  border: none;
  border-radius: 8px;
  font-size: 16px;
}

.search-box button {
  padding: 15px 40px;
  background: white;
  color: #667eea;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s;
}

.search-box button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.2);
}

.stats {
  display: flex;
  justify-content: center;
  gap: 60px;
}

.stat-item {
  text-align: center;
  background: rgba(255, 255, 255, 0.15);
  padding: 25px 35px;
  border-radius: 16px;
  backdrop-filter: blur(10px);
  transition: all 0.3s;
}

.stat-item:hover {
  transform: translateY(-8px);
  background: rgba(255, 255, 255, 0.25);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.stat-icon {
  font-size: 40px;
  display: block;
  margin-bottom: 10px;
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.stat-number {
  font-size: 42px;
  font-weight: bold;
  margin-bottom: 8px;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
}

.stat-label {
  font-size: 15px;
  opacity: 0.9;
  font-weight: 500;
}

.animate-pop-in {
  animation: popIn 0.6s ease-out both;
}

@keyframes popIn {
  0% {
    opacity: 0;
    transform: scale(0.5);
  }
  70% {
    transform: scale(1.1);
  }
  100% {
    opacity: 1;
    transform: scale(1);
  }
}

.section {
  padding: 60px 0;
}

.section.bg-light {
  background: white;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.section-header h2 {
  font-size: 32px;
  color: #333;
  margin: 0;
}

.section-header a {
  color: #667eea;
  text-decoration: none;
  font-size: 16px;
}

.section-header a:hover {
  text-decoration: underline;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.info-card,
.guidance-card {
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  cursor: pointer;
  transition: transform 0.3s;
}

.info-card:hover,
.guidance-card:hover {
  transform: translateY(-5px);
}

.info-cover,
.guidance-cover {
  height: 180px;
  overflow: hidden;
  position: relative;
}

.info-cover img,
.guidance-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.placeholder-cover {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.placeholder-icon {
  font-size: 50px;
  animation: float 3s ease-in-out infinite;
}

.info-content,
.guidance-content {
  padding: 20px;
}

.info-content h3,
.guidance-content h3 {
  font-size: 18px;
  color: #333;
  margin: 0 0 10px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.info-type {
  color: #667eea;
  font-size: 14px;
  margin-bottom: 10px;
}

.info-meta,
.guidance-meta {
  color: #999;
  font-size: 14px;
  display: flex;
  justify-content: space-between;
}

.guidance-views {
  color: #666;
  font-size: 14px;
  margin-top: 10px;
}

.position-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.position-card {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  cursor: pointer;
  transition: transform 0.3s;
}

.position-card:hover {
  transform: translateY(-5px);
}

.position-card h3 {
  font-size: 18px;
  color: #333;
  margin: 0 0 10px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.position-card .company {
  color: #666;
  font-size: 14px;
  margin-bottom: 10px;
}

.position-card .salary {
  color: #e74c3c;
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 10px;
}

.position-card .location {
  color: #999;
  font-size: 14px;
}

.announcement-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.announcement-item {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  cursor: pointer;
  transition: transform 0.3s;
}

.announcement-item:hover {
  transform: translateX(5px);
}

.announcement-item h3 {
  font-size: 18px;
  color: #333;
  margin: 0 0 10px;
}

.announcement-meta {
  color: #999;
  font-size: 14px;
  display: flex;
  gap: 20px;
}

.jobfair-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.jobfair-card {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  border-left: 4px solid #667eea;
}

.jobfair-card h3 {
  font-size: 20px;
  color: #333;
  margin: 0 0 15px;
}

.jobfair-time {
  color: #667eea;
  font-size: 16px;
  margin-bottom: 10px;
}

.jobfair-location {
  color: #666;
  font-size: 14px;
  margin-bottom: 10px;
}

.jobfair-participants {
  color: #999;
  font-size: 14px;
}

.footer {
  background: #333;
  color: white;
  padding: 30px 0;
  text-align: center;
}

.footer p {
  margin: 0;
}
</style>
