<template>
  <div class="job-fairs-page">
    <header class="header animate-slide-down">
      <div class="container">
        <div class="logo">毕业生就业管理系统</div>
        <nav class="nav">
          <router-link to="/">首页</router-link>
          <router-link to="/positions">招聘信息</router-link>
          <router-link to="/guidance">就业指导</router-link>
          <router-link to="/employment-info">就业信息</router-link>
          <router-link to="/announcements">政策公告</router-link>
          <router-link to="/job-fairs" class="active">招聘会</router-link>
          <router-link to="/messages">留言咨询</router-link>
          <div v-if="!userInfo" class="auth-buttons">
            <router-link to="/login">登录</router-link>
            <router-link to="/register">注册</router-link>
          </div>
          <div v-else class="user-menu">
            <span>{{ userInfo.name || userInfo.company_name || userInfo.username }}</span>
            <router-link :to="userDashboard" class="btn-dashboard">个人中心</router-link>
            <button @click="logout" class="btn-logout">退出</button>
          </div>
        </nav>
      </div>
    </header>

    <section class="hero-section">
      <div class="container">
        <h1>校园双选会与专场招聘会</h1>
        <p class="subtitle">线上线下名企齐聚，精准对接毕业生与用人单位</p>
        <div class="filter-bar">
          <div class="filter-tabs">
            <button
              v-for="tab in filterTabs"
              :key="tab.value"
              :class="['filter-tab', { active: activeFilter === tab.value }]"
              @click="activeFilter = tab.value"
            >
              {{ tab.label }}
            </button>
          </div>
          <div class="search-box">
            <input
              v-model="searchKeyword"
              type="text"
              placeholder="搜索招聘会名称、地点或主办方..."
            />
          </div>
        </div>
      </div>
    </section>

    <main class="main-content">
      <div class="container">
        <div v-if="loading" class="state-box">
          <div class="spinner"></div>
          <p>正在加载招聘会安排...</p>
        </div>

        <div v-else-if="filteredFairs.length === 0" class="state-box">
          <div class="empty-icon">🎪</div>
          <h3>暂无匹配的招聘会信息</h3>
          <p>请切换筛选条件或稍后再来查看最新活动安排</p>
        </div>

        <div v-else class="fair-grid">
          <div
            v-for="(fair, index) in filteredFairs"
            :key="fair.id"
            class="fair-card"
            :style="{ animationDelay: index * 0.08 + 's' }"
          >
            <div class="fair-top">
              <span class="fair-status" :class="getStatusInfo(fair).cls">
                {{ getStatusInfo(fair).text }}
              </span>
              <span class="fair-organizer">{{ fair.organizer || '学校招生就业处' }}</span>
            </div>

            <h2 class="fair-title">{{ fair.title }}</h2>
            <p class="fair-desc">{{ fair.description || '名企现场/线上直面洽谈，欢迎应届毕业生携简历参与。' }}</p>

            <div class="fair-meta">
              <div class="meta-row">
                <span class="meta-icon">🕒</span>
                <span>{{ formatDateTime(fair.fairTime) }} ~ {{ formatTimeOnly(fair.endTime) }}</span>
              </div>
              <div class="meta-row">
                <span class="meta-icon">📍</span>
                <span>{{ fair.location || '待定' }}</span>
              </div>
              <div v-if="fair.contact_phone" class="meta-row">
                <span class="meta-icon">📞</span>
                <span>咨询电话：{{ fair.contact_phone }}</span>
              </div>
            </div>

            <div class="capacity-box">
              <div class="capacity-header">
                <span>已报名人数：<strong>{{ fair.currentParticipants || 0 }}</strong> / {{ fair.maxParticipants || '不限' }}</span>
                <span v-if="fair.maxParticipants > 0">
                  {{ Math.min(100, Math.round(((fair.currentParticipants || 0) / fair.maxParticipants) * 100)) }}%
                </span>
              </div>
              <div v-if="fair.maxParticipants > 0" class="progress-track">
                <div
                  class="progress-fill"
                  :style="{ width: Math.min(100, Math.round(((fair.currentParticipants || 0) / fair.maxParticipants) * 100)) + '%' }"
                ></div>
              </div>
            </div>

            <div class="fair-actions">
              <button @click="openDetail(fair)" class="btn-detail">查看详情</button>
              <button
                @click="toggleRegister(fair)"
                :class="['btn-register', { registered: isRegistered(fair) }]"
                :disabled="registeringId === fair.id"
              >
                {{ isRegistered(fair) ? '✓ 已报名（点击取消）' : '立即报名参会' }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </main>

    <div v-if="selectedFair" class="modal-overlay" @click="selectedFair = null">
      <div class="modal-content" @click.stop>
        <button class="modal-close" @click="selectedFair = null">✕</button>
        <span class="fair-status" :class="getStatusInfo(selectedFair).cls">
          {{ getStatusInfo(selectedFair).text }}
        </span>
        <h2>{{ selectedFair.title }}</h2>
        <div class="detail-meta">
          <p><strong>活动时间：</strong>{{ formatDateTime(selectedFair.fairTime) }} 至 {{ formatDateTime(selectedFair.endTime) }}</p>
          <p><strong>举办地点：</strong>{{ selectedFair.location || '待定' }}</p>
          <p><strong>主办单位：</strong>{{ selectedFair.organizer || '学校招生就业处' }}</p>
          <p v-if="selectedFair.contact_phone"><strong>联系电话：</strong>{{ selectedFair.contact_phone }}</p>
          <p><strong>报名名额：</strong>{{ selectedFair.currentParticipants || 0 }} / {{ selectedFair.maxParticipants || '不限' }}</p>
        </div>
        <div class="detail-desc">
          <h3>活动说明</h3>
          <p>{{ selectedFair.description || '欢迎各学院应届毕业生积极报名参与，提前准备个人简历。' }}</p>
        </div>
        <div class="modal-footer">
          <button @click="selectedFair = null" class="btn-detail">关闭</button>
          <button
            @click="toggleRegister(selectedFair)"
            :class="['btn-register', { registered: isRegistered(selectedFair) }]"
          >
            {{ isRegistered(selectedFair) ? '取消报名' : '确认报名参会' }}
          </button>
        </div>
      </div>
    </div>

    <footer class="footer">
      <div class="container">
        <p>&copy; 2026 毕业生就业管理系统. All rights reserved.</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { jobFairApi } from '../api'

const router = useRouter()
const fairs = ref([])
const loading = ref(false)
const searchKeyword = ref('')
const activeFilter = ref('all')
const selectedFair = ref(null)
const registeringId = ref(null)
const userInfo = ref(null)
const localRegistrations = ref(JSON.parse(localStorage.getItem('jobFairRegistrations') || '[]'))

const filterTabs = [
  { value: 'all', label: '全部招聘会' },
  { value: 'upcoming', label: '即将举行' },
  { value: 'offline', label: '线下双选会' },
  { value: 'online', label: '线上专场' }
]

const userDashboard = computed(() => {
  const userType = localStorage.getItem('userType')
  switch (userType) {
    case 'student': return '/student/dashboard'
    case 'company': return '/company/dashboard'
    case 'admin': return '/admin/dashboard'
    case 'teacher': return '/teacher/dashboard'
    default: return '/login'
  }
})

const getUserKey = () => {
  if (!userInfo.value) return null
  const role = localStorage.getItem('userType') || 'user'
  return `${role}:${userInfo.value.id}`
}

const isRegistered = (fair) => {
  const userKey = getUserKey()
  if (userKey && Array.isArray(fair.registered_keys) && fair.registered_keys.includes(userKey)) {
    return true
  }
  return localRegistrations.value.includes(fair.id)
}

const filteredFairs = computed(() => {
  let list = fairs.value
  const now = Date.now()
  if (activeFilter.value === 'upcoming') {
    list = list.filter(f => !f.endTime || new Date(f.endTime).getTime() >= now)
  } else if (activeFilter.value === 'offline') {
    list = list.filter(f => !(f.location || '').includes('线上'))
  } else if (activeFilter.value === 'online') {
    list = list.filter(f => (f.location || '').includes('线上') || (f.title || '').includes('线上'))
  }
  if (searchKeyword.value.trim()) {
    const kw = searchKeyword.value.trim().toLowerCase()
    list = list.filter(f =>
      `${f.title} ${f.location} ${f.organizer} ${f.description}`.toLowerCase().includes(kw)
    )
  }
  return list
})

onMounted(() => {
  const stored = localStorage.getItem('userInfo')
  if (stored) userInfo.value = JSON.parse(stored)
  loadFairs()
})

const loadFairs = async () => {
  loading.value = true
  try {
    const res = await jobFairApi.getAll()
    fairs.value = res.data || []
  } catch (err) {
    console.error('加载招聘会失败:', err)
    fairs.value = []
  } finally {
    loading.value = false
  }
}

const openDetail = (fair) => {
  selectedFair.value = fair
}

const toggleRegister = async (fair) => {
  if (!userInfo.value) {
    alert('请先登录后报名招聘会')
    router.push('/login')
    return
  }
  registeringId.value = fair.id
  try {
    const userKey = getUserKey()
    const res = await jobFairApi.register(fair.id, userKey)
    if (res.success && res.data) {
      const idx = fairs.value.findIndex(item => item.id === fair.id)
      if (idx !== -1) fairs.value[idx] = res.data
      if (selectedFair.value?.id === fair.id) selectedFair.value = res.data
    }
    if (localRegistrations.value.includes(fair.id)) {
      localRegistrations.value = localRegistrations.value.filter(id => id !== fair.id)
    } else {
      localRegistrations.value.push(fair.id)
    }
    localStorage.setItem('jobFairRegistrations', JSON.stringify(localRegistrations.value))
    alert(res.message || '操作成功')
  } catch (err) {
    alert(err.response?.data?.message || err.message || '报名失败，请重试')
  } finally {
    registeringId.value = null
  }
}

const getStatusInfo = (fair) => {
  const now = Date.now()
  const end = fair.endTime ? new Date(fair.endTime).getTime() : Infinity
  if (end < now) return { text: '已结束', cls: 'ended' }
  if (fair.maxParticipants > 0 && fair.currentParticipants >= fair.maxParticipants) {
    return { text: '名额已满', cls: 'full' }
  }
  return { text: '火热报名中', cls: 'active' }
}

const formatDateTime = (val) => {
  if (!val) return '待定'
  const date = new Date(val)
  if (Number.isNaN(date.getTime())) return val
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const formatTimeOnly = (val) => {
  if (!val) return ''
  const date = new Date(val)
  if (Number.isNaN(date.getTime())) return ''
  return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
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
.job-fairs-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8eb 100%);
  display: flex;
  flex-direction: column;
}
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}
.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 14px 0;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.25);
}
.header .container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}
.logo {
  font-size: 20px;
  font-weight: 700;
}
.nav {
  display: flex;
  align-items: center;
  gap: 18px;
  flex-wrap: wrap;
}
.nav a {
  color: rgba(255, 255, 255, 0.9);
  text-decoration: none;
  font-weight: 500;
}
.nav a.active,
.nav a:hover {
  color: #fff;
  text-decoration: underline;
}
.auth-buttons,
.user-menu {
  display: flex;
  align-items: center;
  gap: 10px;
}
.btn-dashboard,
.btn-logout {
  background: rgba(255, 255, 255, 0.2);
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 6px;
  cursor: pointer;
}
.hero-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 40px 0 36px;
  text-align: center;
}
.hero-section h1 {
  font-size: 32px;
  margin-bottom: 10px;
}
.subtitle {
  opacity: 0.9;
  margin-bottom: 24px;
}
.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}
.filter-tabs {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
.filter-tab {
  border: 1px solid rgba(255, 255, 255, 0.45);
  background: rgba(255, 255, 255, 0.14);
  color: white;
  padding: 8px 18px;
  border-radius: 999px;
  cursor: pointer;
}
.filter-tab.active {
  background: white;
  color: #5b67d8;
  font-weight: 600;
}
.search-box input {
  width: 280px;
  max-width: 100%;
  padding: 10px 16px;
  border-radius: 999px;
  border: none;
  outline: none;
}
.main-content {
  flex: 1;
  padding: 36px 0;
}
.fair-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(360px, 1fr));
  gap: 24px;
}
.fair-card {
  background: white;
  border-radius: 14px;
  padding: 24px;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.08);
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.fair-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}
.fair-status {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}
.fair-status.active {
  background: #dcfce7;
  color: #15803d;
}
.fair-status.full {
  background: #fef3c7;
  color: #b45309;
}
.fair-status.ended {
  background: #e2e8f0;
  color: #475569;
}
.fair-organizer {
  font-size: 13px;
  color: #64748b;
}
.fair-title {
  font-size: 19px;
  color: #1e293b;
  margin: 0;
}
.fair-desc {
  color: #475569;
  font-size: 14px;
  line-height: 1.6;
}
.fair-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
  font-size: 13px;
  color: #334155;
}
.meta-row {
  display: flex;
  align-items: center;
  gap: 8px;
}
.capacity-box {
  background: #f8fafc;
  padding: 12px;
  border-radius: 10px;
}
.capacity-header {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  margin-bottom: 8px;
  color: #475569;
}
.progress-track {
  height: 8px;
  background: #e2e8f0;
  border-radius: 999px;
  overflow: hidden;
}
.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea, #764ba2);
}
.fair-actions {
  display: flex;
  gap: 12px;
  margin-top: auto;
}
.btn-detail,
.btn-register {
  flex: 1;
  padding: 10px 14px;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  font-weight: 600;
}
.btn-detail {
  background: #f1f5f9;
  color: #334155;
}
.btn-register {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}
.btn-register.registered {
  background: #10b981;
}
.state-box {
  text-align: center;
  padding: 60px 20px;
  background: white;
  border-radius: 14px;
}
.empty-icon {
  font-size: 48px;
  margin-bottom: 12px;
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
  padding: 28px;
  max-width: 620px;
  width: 100%;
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
.detail-meta {
  margin: 16px 0;
  padding: 14px;
  background: #f8fafc;
  border-radius: 10px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.detail-desc h3 {
  font-size: 16px;
  margin-bottom: 8px;
}
.detail-desc p {
  line-height: 1.7;
  color: #475569;
}
.modal-footer {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}
.footer {
  background: #1e293b;
  color: rgba(255, 255, 255, 0.8);
  text-align: center;
  padding: 20px 0;
}
</style>
