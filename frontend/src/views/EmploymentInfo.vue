<template>
  <div class="employment-info-page">
    <header class="header animate-slide-down">
      <div class="logo">
        <span class="logo-icon">🎓</span>
        <h1>毕业生就业管理系统</h1>
      </div>
      <div class="nav">
        <router-link to="/" class="nav-link">首页</router-link>
        <router-link to="/positions" class="nav-link">招聘信息</router-link>
        <router-link to="/guidance" class="nav-link">就业指导</router-link>
        <router-link to="/employment-info" class="nav-link active">就业信息</router-link>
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

    <!-- Page Header Section -->
    <div class="page-header animate-fade-in">
      <div class="header-content">
        <h1>
          <span class="title-icon">📰</span>
          就业信息
        </h1>
        <p>了解最新就业动态，把握职场脉搏</p>
      </div>
    </div>

    <div class="content">
      <!-- Category Filter -->
      <div class="filter-section animate-slide-up">
        <div class="filter-tabs">
          <button
            v-for="category in categories"
            :key="category.value"
            :class="['filter-tab', { active: activeCategory === category.value }]"
            @click="activeCategory = category.value"
          >
            <span class="tab-icon">{{ category.icon }}</span>
            {{ category.label }}
          </button>
        </div>
        <div class="search-box">
          <span class="search-icon">🔍</span>
          <input
            v-model="searchKeyword"
            type="text"
            placeholder="搜索就业信息..."
            @input="handleSearch"
          />
        </div>
      </div>

      <!-- Information List -->
      <div v-if="loading" class="loading animate-fade-in">
        <div class="spinner"></div>
        <p>加载中...</p>
      </div>

      <div v-else-if="filteredList.length === 0" class="empty-state animate-fade-in">
        <span class="empty-icon">📭</span>
        <h2>暂无就业信息</h2>
        <p>没有找到相关信息</p>
      </div>

      <div v-else class="info-grid">
        <div
          v-for="(item, index) in filteredList"
          :key="item.id"
          class="info-card hover-lift animate-slide-up"
          :style="{ animationDelay: (index * 0.05) + 's' }"
          @click="viewDetail(item.id)"
        >
          <div class="card-image">
            <img v-if="item.coverImage" :src="item.coverImage" :alt="item.title" />
            <div v-else class="placeholder-image">
              <span class="placeholder-icon">{{ getCategoryIcon(item.infoType) }}</span>
            </div>
            <span class="info-type-badge" :class="getTypeClass(item.infoType)">
              {{ item.infoType || '行业动态' }}
            </span>
          </div>
          <div class="card-content">
            <h3 class="card-title">{{ item.title }}</h3>
            <p class="card-summary">{{ truncateText(item.content, 100) }}</p>
            <div class="card-meta">
              <span class="meta-item">
                <span class="icon">👤</span>
                {{ item.authorName || '管理员' }}
              </span>
              <span class="meta-item">
                <span class="icon">📅</span>
                {{ formatDate(item.createdAt) }}
              </span>
              <span class="meta-item">
                <span class="icon">👁️</span>
                {{ item.viewCount || 0 }} 阅读
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Detail Modal -->
    <div v-if="showDetail && selectedInfo" class="modal-overlay" @click="closeDetail">
      <div class="modal-content" @click.stop>
        <button class="modal-close" @click="closeDetail">✕</button>
        <span class="modal-tag">{{ selectedInfo.infoType || '行业动态' }}</span>
        <h2 class="modal-title">{{ selectedInfo.title }}</h2>
        <div class="modal-meta">
          <span>👤 {{ selectedInfo.authorName || '管理员' }}</span>
          <span>📅 {{ formatDate(selectedInfo.createdAt) }}</span>
          <span>👁️ {{ selectedInfo.viewCount || 0 }} 阅读</span>
        </div>
        <div class="modal-body">{{ selectedInfo.content }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { employmentInfoApi } from '../api'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const infoList = ref([])
const searchKeyword = ref('')
const activeCategory = ref('all')
const userInfo = ref(null)
const showDetail = ref(false)
const selectedInfo = ref(null)

const categories = [
  { value: 'all', label: '全部', icon: '📋' },
  { value: '行业动态', label: '行业动态', icon: '📊' },
  { value: '职场经验', label: '职场经验', icon: '💼' },
  { value: '政策解读', label: '政策解读', icon: '📜' },
  { value: '就业趋势', label: '就业趋势', icon: '📈' },
  { value: '创业指导', label: '创业指导', icon: '🚀' }
]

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

const filteredList = computed(() => {
  let result = infoList.value

  if (activeCategory.value !== 'all') {
    result = result.filter(item => item.infoType === activeCategory.value)
  }

  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(item =>
      (item.title && item.title.toLowerCase().includes(keyword)) ||
      (item.content && item.content.toLowerCase().includes(keyword))
    )
  }

  return result
})

onMounted(() => {
  loadUserInfo()
  loadInfoList()
  if (route.params.id) {
    viewDetail(Number(route.params.id))
  }
})

const loadUserInfo = () => {
  const user = localStorage.getItem('userInfo')
  if (user) {
    userInfo.value = JSON.parse(user)
  }
}

const loadInfoList = async () => {
  loading.value = true
  try {
    const res = await employmentInfoApi.getAll()
    if (res.success && res.data) {
      infoList.value = res.data
    }
  } catch (err) {
    console.error('加载就业信息失败:', err)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  // Filtering is handled via computed property
}

const viewDetail = async (id) => {
  try {
    const res = await employmentInfoApi.getById(id)
    if (res.success && res.data) {
      selectedInfo.value = res.data
      showDetail.value = true
    }
  } catch (err) {
    console.error('加载就业信息详情失败:', err)
  }
}

const closeDetail = () => {
  showDetail.value = false
  selectedInfo.value = null
}

const logout = () => {
  localStorage.removeItem('userInfo')
  localStorage.removeItem('userType')
  localStorage.removeItem('token')
  router.push('/')
}

const truncateText = (text, length) => {
  if (!text) return '暂无内容描述'
  return text.length > length ? text.substring(0, length) + '...' : text
}

const formatDate = (dateStr) => {
  if (!dateStr) return '未知日期'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

const getCategoryIcon = (type) => {
  const icons = {
    '行业动态': '📊',
    '职场经验': '💼',
    '政策解读': '📜',
    '就业趋势': '📈',
    '创业指导': '🚀'
  }
  return icons[type] || '📰'
}

const getTypeClass = (type) => {
  const classes = {
    '行业动态': 'type-industry',
    '职场经验': 'type-experience',
    '政策解读': 'type-policy',
    '就业趋势': 'type-trend',
    '创业指导': 'type-startup'
  }
  return classes[type] || 'type-default'
}
</script>

<style scoped>
.employment-info-page {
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

.page-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 40px 20px;
  text-align: center;
  color: white;
}

.header-content h1 {
  margin: 0 0 10px;
  font-size: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.title-icon {
  font-size: 36px;
}

.header-content p {
  margin: 0;
  font-size: 16px;
  opacity: 0.9;
}

.content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
}

.filter-section {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 30px;
  background: white;
  padding: 20px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.filter-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.filter-tab {
  padding: 10px 20px;
  border: 2px solid #e2e8f0;
  background: white;
  border-radius: 25px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
  font-weight: 500;
  color: #64748b;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.filter-tab:hover {
  border-color: #667eea;
  color: #667eea;
}

.filter-tab.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-color: #667eea;
}

.tab-icon {
  font-size: 16px;
}

.search-box {
  flex: 1;
  position: relative;
  max-width: 400px;
}

.search-icon {
  position: absolute;
  left: 15px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 18px;
}

.search-box input {
  width: 100%;
  padding: 12px 15px 12px 45px;
  border: 2px solid #e2e8f0;
  border-radius: 25px;
  font-size: 15px;
  transition: all 0.3s;
}

.search-box input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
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

.empty-state {
  text-align: center;
  padding: 80px 20px;
}

.empty-icon {
  font-size: 60px;
  display: block;
  margin-bottom: 20px;
}

.empty-state h2 {
  margin: 0 0 10px;
  color: #333;
}

.empty-state p {
  color: #666;
  margin: 0;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 25px;
}

.info-card {
  background: white;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.3s;
}

.info-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.12);
}

.card-image {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.info-card:hover .card-image img {
  transform: scale(1.05);
}

.placeholder-image {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.placeholder-icon {
  font-size: 60px;
}

.info-type-badge {
  position: absolute;
  top: 15px;
  left: 15px;
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  color: white;
}

.type-industry {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
}

.type-experience {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
}

.type-policy {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.type-trend {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
}

.type-startup {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
}

.type-default {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.card-content {
  padding: 20px;
}

.card-title {
  margin: 0 0 10px;
  font-size: 18px;
  color: #1e293b;
  font-weight: 600;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-summary {
  margin: 0 0 15px;
  color: #64748b;
  font-size: 14px;
  line-height: 1.6;
}

.card-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.meta-item {
  color: #94a3b8;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 5px;
}

.icon {
  font-size: 14px;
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

@media (max-width: 768px) {
  .header {
    flex-wrap: wrap;
    padding: 15px;
  }

  .header .nav {
    order: 3;
    width: 100%;
    justify-content: center;
    margin-top: 10px;
    flex-wrap: wrap;
  }

  .filter-section {
    flex-direction: column;
  }

  .search-box {
    max-width: 100%;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }
}

.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.55);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.modal-content {
  background: white;
  border-radius: 16px;
  padding: 32px;
  max-width: 720px;
  width: 100%;
  max-height: 85vh;
  overflow-y: auto;
  position: relative;
}

.modal-close {
  position: absolute;
  top: 16px;
  right: 16px;
  border: none;
  background: #f1f5f9;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  cursor: pointer;
}

.modal-tag {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 999px;
  background: #eef2ff;
  color: #4f46e5;
  font-size: 12px;
  font-weight: 600;
  margin-bottom: 10px;
}

.modal-title {
  font-size: 22px;
  color: #1e293b;
  margin-bottom: 12px;
}

.modal-meta {
  display: flex;
  gap: 18px;
  color: #64748b;
  font-size: 13px;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e2e8f0;
}

.modal-body {
  color: #334155;
  line-height: 1.8;
  white-space: pre-wrap;
}
</style>
