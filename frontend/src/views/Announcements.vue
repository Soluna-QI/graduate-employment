<template>
  <div class="announcements-page">
    <!-- Top Navigation -->
    <header class="header">
      <div class="container">
        <div class="logo">毕业生就业管理系统</div>
        <nav class="nav">
          <router-link to="/">首页</router-link>
          <router-link to="/positions">招聘信息</router-link>
          <router-link to="/guidance">就业指导</router-link>
          <router-link to="/announcements" class="active">政策公告</router-link>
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

    <!-- Main Content -->
    <main class="main-content">
      <!-- Search and Filter -->
      <section class="hero-section">
        <div class="container">
          <h1 class="animate-slide-down">政策公告中心</h1>
          <p class="subtitle animate-fade-in" style="animation-delay: 0.2s;">及时了解最新政策和重要通知</p>
          <div class="search-box animate-scale-in" style="animation-delay: 0.4s;">
            <input v-model="searchKeyword" type="text" placeholder="搜索政策公告..." @keyup.enter="handleSearch">
            <button @click="handleSearch">搜索</button>
          </div>
          <div class="filter-tabs animate-fade-in" style="animation-delay: 0.6s;">
            <button :class="{ active: selectedCategory === '' }" @click="filterByCategory('')">全部</button>
            <button :class="{ active: selectedCategory === '国家政策' }" @click="filterByCategory('国家政策')">国家政策</button>
            <button :class="{ active: selectedCategory === '地方政策' }" @click="filterByCategory('地方政策')">地方政策</button>
            <button :class="{ active: selectedCategory === '学校通知' }" @click="filterByCategory('学校通知')">学校通知</button>
            <button :class="{ active: selectedCategory === '招聘信息' }" @click="filterByCategory('招聘信息')">招聘信息</button>
          </div>
        </div>
      </section>

      <!-- Announcement List -->
      <section class="section">
        <div class="container">
          <div class="section-header">
            <h2>公告列表</h2>
            <span class="total-count">共 {{ announcementList.length }} 条公告</span>
          </div>

          <div v-if="loading" class="loading-container">
            <div class="spinner"></div>
            <p>加载中...</p>
          </div>

          <div v-else-if="announcementList.length === 0" class="empty-state">
            <div class="empty-icon">📢</div>
            <h3>暂无公告</h3>
            <p>请稍后再来查看</p>
          </div>

          <div v-else class="announcement-cards">
            <div v-for="(announcement, index) in announcementList" :key="announcement.id" 
                 class="announcement-card animate-slide-up"
                 :style="{ animationDelay: (index * 0.1) + 's' }"
                 @click="viewAnnouncement(announcement.id)">
              <div class="announcement-cover">
                <img v-if="announcement.cover_image" :src="announcement.cover_image" :alt="announcement.title">
                <div v-else class="placeholder-cover">
                  <span class="placeholder-icon">📢</span>
                </div>
                <div class="announcement-category-badge">{{ announcement.category }}</div>
              </div>
              <div class="announcement-content">
                <div class="announcement-title-row">
                  <span v-if="announcement.is_top" class="top-badge">置顶</span>
                  <h3>{{ announcement.title }}</h3>
                </div>
                <p class="announcement-summary">{{ announcement.content ? announcement.content.substring(0, 80) + '...' : '暂无简介' }}</p>
                <div class="announcement-meta">
                  <span class="publisher">
                    <span class="icon">📢</span>
                    {{ announcement.author_name || '系统管理员' }}
                  </span>
                  <span class="date">
                    <span class="icon">📅</span>
                    {{ formatDate(announcement.created_at) }}
                  </span>
                  <span class="views">
                    <span class="icon">👁️</span>
                    {{ announcement.view_count || 0 }}
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>
    </main>

    <!-- Detail Modal -->
    <div v-if="showDetail && selectedAnnouncement" class="modal-overlay" @click="closeDetail">
      <div class="modal-content animate-scale-in" @click.stop>
        <button class="modal-close" @click="closeDetail">✕</button>
        <div class="announcement-detail">
          <h1>{{ selectedAnnouncement.title }}</h1>
          <div class="detail-meta">
            <span v-if="selectedAnnouncement.is_top" class="top-badge">置顶</span>
            <span class="category">{{ selectedAnnouncement.category }}</span>
            <span class="publisher">
              <span class="icon">📢</span>
              {{ selectedAnnouncement.author_name || '系统管理员' }}
            </span>
            <span class="date">
              <span class="icon">📅</span>
              {{ formatDate(selectedAnnouncement.created_at) }}
            </span>
            <span class="views">
              <span class="icon">👁️</span>
              {{ selectedAnnouncement.view_count || 0 }} 阅读
            </span>
          </div>
          <div class="detail-cover" v-if="selectedAnnouncement.cover_image">
            <img :src="selectedAnnouncement.cover_image" :alt="selectedAnnouncement.title">
          </div>
          <div class="detail-body" v-html="selectedAnnouncement.content"></div>
        </div>
      </div>
    </div>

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
import { announcementApi } from '../api'

const router = useRouter()
const route = useRoute()

const searchKeyword = ref('')
const selectedCategory = ref('')
const announcementList = ref([])
const loading = ref(false)
const showDetail = ref(false)
const selectedAnnouncement = ref(null)
const userInfo = ref(null)

const userDashboard = computed(() => {
  if (!userInfo.value) return '#'
  const userType = localStorage.getItem('userType')
  if (userType === 'student') return '/student/dashboard'
  if (userType === 'company') return '/company/dashboard'
  if (userType === 'admin') return '/admin/dashboard'
  if (userType === 'teacher') return '/teacher/dashboard'
  return '#'
})

onMounted(() => {
  loadUserInfo()
  loadAnnouncementList()
  if (route.params.id) {
    viewAnnouncement(Number(route.params.id))
  }
})

const loadUserInfo = () => {
  const userStr = localStorage.getItem('userInfo')
  if (userStr) {
    userInfo.value = JSON.parse(userStr)
  }
}

const loadAnnouncementList = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchKeyword.value) params.keyword = searchKeyword.value
    if (selectedCategory.value) params.category = selectedCategory.value
    
    const res = await announcementApi.getAll(params)
    announcementList.value = res.data || []
    console.log('政策公告数据:', announcementList.value)
  } catch (err) {
    console.error('加载政策公告失败:', err)
    announcementList.value = []
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  loadAnnouncementList()
}

const filterByCategory = (category) => {
  selectedCategory.value = category
  loadAnnouncementList()
}

const viewAnnouncement = async (id) => {
  try {
    const res = await announcementApi.getById(id)
    selectedAnnouncement.value = res.data
    showDetail.value = true
  } catch (err) {
    console.error('加载详情失败:', err)
  }
}

const closeDetail = () => {
  showDetail.value = false
  selectedAnnouncement.value = null
}

const logout = () => {
  localStorage.removeItem('userInfo')
  localStorage.removeItem('userType')
  localStorage.removeItem('token')
  router.push('/login')
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}
</script>

<style scoped>
@import '../assets/modern.css';

.announcements-page {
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
  padding: 0.5rem 1.5rem;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 8px;
}

.user-menu {
  display: flex;
  gap: 1rem;
  align-items: center;
}

.btn-dashboard {
  padding: 0.5rem 1.5rem;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 8px;
}

.btn-logout {
  padding: 0.5rem 1rem;
  background: rgba(239, 68, 68, 0.8);
  border: none;
  border-radius: 8px;
  color: white;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-logout:hover {
  background: rgba(239, 68, 68, 1);
  transform: translateY(-2px);
}

.main-content {
  padding: 2rem 0;
}

.hero-section {
  text-align: center;
  padding: 3rem 0;
  background: white;
  margin-bottom: 2rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
}

.hero-section h1 {
  font-size: 2.5rem;
  color: #1e293b;
  margin-bottom: 0.5rem;
}

.subtitle {
  font-size: 1.2rem;
  color: #64748b;
  margin-bottom: 2rem;
}

.search-box {
  max-width: 600px;
  margin: 0 auto;
  display: flex;
  gap: 1rem;
}

.search-box input {
  flex: 1;
  padding: 0.75rem 1.5rem;
  border: 2px solid #e2e8f0;
  border-radius: 50px;
  font-size: 1rem;
  transition: all 0.3s;
}

.search-box input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.search-box button {
  padding: 0.75rem 2rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 50px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.search-box button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.filter-tabs {
  display: flex;
  justify-content: center;
  gap: 1rem;
  margin-top: 2rem;
}

.filter-tabs button {
  padding: 0.6rem 1.5rem;
  border: 2px solid #667eea;
  background: white;
  color: #667eea;
  border-radius: 25px;
  cursor: pointer;
  transition: all 0.3s;
  font-weight: 600;
  font-size: 0.95rem;
  min-width: 100px;
}

.filter-tabs button:hover {
  background: #f0f4ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.2);
}

.filter-tabs button.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-color: transparent;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.section {
  padding: 2rem 0;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.section-header h2 {
  font-size: 1.8rem;
  color: #1e293b;
}

.total-count {
  color: #64748b;
  font-size: 0.9rem;
}

.loading-container {
  text-align: center;
  padding: 3rem;
}

.spinner {
  width: 50px;
  height: 50px;
  border: 4px solid #e2e8f0;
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
  padding: 4rem 2rem;
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
}

.empty-state h3 {
  font-size: 1.5rem;
  color: #64748b;
  margin-bottom: 0.5rem;
}

.empty-state p {
  color: #94a3b8;
}

.announcement-list,
.announcement-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 1.5rem;
}

.announcement-item,
.announcement-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s;
  animation-fill-mode: both;
}

.announcement-item:hover,
.announcement-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.15);
}

.announcement-cover {
  position: relative;
  height: 180px;
  overflow: hidden;
}

.announcement-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.announcement-card:hover .announcement-cover img {
  transform: scale(1.05);
}

.placeholder-cover {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.placeholder-icon {
  font-size: 3rem;
}

.announcement-category-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 0.35rem 0.85rem;
  background: rgba(255, 255, 255, 0.95);
  color: #667eea;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 600;
  backdrop-filter: blur(5px);
}

.announcement-content {
  padding: 1.25rem;
}

.announcement-title-row {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 0.75rem;
}

.announcement-title-row h3 {
  font-size: 1.1rem;
  color: #1e293b;
  margin: 0;
  line-height: 1.4;
  flex: 1;
}

.announcement-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 0.75rem;
}

.announcement-title {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  flex: 1;
}

.top-badge {
  padding: 0.25rem 0.75rem;
  background: linear-gradient(135deg, #f59e0b 0%, #ef4444 100%);
  color: white;
  border-radius: 20px;
  font-size: 0.75rem;
  font-weight: 600;
  white-space: nowrap;
}

.announcement-title h3 {
  font-size: 1.2rem;
  color: #1e293b;
  margin: 0;
  line-height: 1.4;
}

.announcement-category {
  padding: 0.35rem 0.85rem;
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 500;
  white-space: nowrap;
}

.announcement-summary {
  color: #64748b;
  font-size: 0.95rem;
  line-height: 1.6;
  margin-bottom: 1rem;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.announcement-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
  font-size: 0.85rem;
  color: #94a3b8;
}

.announcement-meta span {
  display: flex;
  align-items: center;
  gap: 0.3rem;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 2rem;
  backdrop-filter: blur(5px);
}

.modal-content {
  background: white;
  border-radius: 20px;
  max-width: 900px;
  max-height: 90vh;
  overflow-y: auto;
  position: relative;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  animation-fill-mode: both;
}

.modal-close {
  position: absolute;
  top: 1rem;
  right: 1rem;
  width: 40px;
  height: 40px;
  border: none;
  background: rgba(0, 0, 0, 0.1);
  border-radius: 50%;
  font-size: 1.5rem;
  cursor: pointer;
  transition: all 0.3s;
  z-index: 10;
}

.modal-close:hover {
  background: rgba(0, 0, 0, 0.2);
  transform: rotate(90deg);
}

.announcement-detail {
  padding: 3rem;
}

.announcement-detail h1 {
  font-size: 2rem;
  color: #1e293b;
  margin-bottom: 1rem;
  line-height: 1.3;
}

.detail-meta {
  display: flex;
  gap: 1.5rem;
  margin-bottom: 2rem;
  padding-bottom: 1rem;
  border-bottom: 2px solid #e2e8f0;
  font-size: 0.9rem;
  color: #64748b;
  align-items: center;
  flex-wrap: wrap;
}

.detail-meta span {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.detail-meta .category {
  padding: 0.25rem 0.75rem;
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
  border-radius: 20px;
  font-weight: 500;
}

.detail-cover {
  margin-bottom: 2rem;
  border-radius: 12px;
  overflow: hidden;
}

.detail-cover img {
  width: 100%;
  height: auto;
  max-height: 400px;
  object-fit: cover;
}

.detail-body {
  line-height: 1.8;
  color: #374151;
  font-size: 1.05rem;
}

.detail-body :deep(p) {
  margin-bottom: 1rem;
}

.detail-body :deep(h2) {
  font-size: 1.5rem;
  color: #1e293b;
  margin: 1.5rem 0 1rem;
}

.detail-body :deep(h3) {
  font-size: 1.25rem;
  color: #374151;
  margin: 1.25rem 0 0.75rem;
}

.footer {
  background: #1e293b;
  color: white;
  text-align: center;
  padding: 2rem 0;
  margin-top: 3rem;
}

.footer p {
  margin: 0;
  color: #94a3b8;
}
</style>
