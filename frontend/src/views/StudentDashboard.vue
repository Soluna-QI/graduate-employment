<template>
  <div class="student-dashboard">
    <!-- Top Navigation Bar -->
    <header class="header">
      <div class="container">
        <div class="logo">
          <span class="logo-icon">🎓</span>
          毕业生就业管理系统
        </div>
        <div class="user-info">
          <router-link to="/" class="btn-home">
            <span class="icon">🏠</span>
            返回首页
          </router-link>
          <div class="user-avatar">
            <span>{{ userInfo.name ? userInfo.name.charAt(0) : 'S' }}</span>
          </div>
          <div class="user-details">
            <span class="user-name">{{ userInfo.name || '学生' }}</span>
            <span class="user-role">{{ userInfo.student_id || '学号' }}</span>
          </div>
          <button @click="logout" class="btn-logout">
            <span class="icon">🚪</span>
            退出
          </button>
        </div>
      </div>
    </header>

    <!-- Main Content Area -->
    <main class="main-content">
      <!-- Sidebar Navigation -->
      <aside class="sidebar">
        <nav class="nav-menu">
          <button
            v-for="tab in tabs"
            :key="tab.key"
            :class="{ active: currentTab === tab.key }"
            @click="switchTab(tab.key)"
            class="nav-item animate-slide-left"
            :style="{ animationDelay: (tabs.indexOf(tab) * 0.1) + 's' }"
          >
            <span class="nav-icon">{{ tab.icon }}</span>
            <span class="nav-label">{{ tab.label }}</span>
          </button>
        </nav>
      </aside>

      <!-- Content Area -->
      <div class="content-area">
        <!-- Personal Profile -->
        <div v-if="currentTab === 'profile'" class="tab-content animate-fade-in">
          <div class="page-header">
            <h1>
              <span class="page-icon">👤</span>
              个人信息
            </h1>
            <p>完善您的个人信息，让企业更好地了解您</p>
          </div>

          <div class="profile-card">
            <form @submit.prevent="updateProfile" class="profile-form">
              <div class="form-section">
                <h3>基本信息</h3>
                <div class="form-grid">
                  <div class="form-group">
                    <label>学号</label>
                    <input v-model="profile.student_id" type="text" disabled />
                  </div>
                  <div class="form-group">
                    <label>姓名</label>
                    <input v-model="profile.name" type="text" required />
                  </div>
                  <div class="form-group">
                    <label>性别</label>
                    <select v-model="profile.gender">
                      <option value="男">男</option>
                      <option value="女">女</option>
                    </select>
                  </div>
                  <div class="form-group">
                    <label>就业状态</label>
                    <select v-model="profile.status">
                      <option value="1">未就业</option>
                      <option value="2">已就业</option>
                      <option value="3">考研</option>
                      <option value="4">其他</option>
                    </select>
                  </div>
                </div>
              </div>

              <div class="form-section">
                <h3>联系方式</h3>
                <div class="form-grid">
                  <div class="form-group">
                    <label>手机号</label>
                    <input v-model="profile.phone" type="text" />
                  </div>
                  <div class="form-group">
                    <label>邮箱</label>
                    <input v-model="profile.email" type="email" />
                  </div>
                </div>
              </div>

              <div class="form-section">
                <h3>学业信息</h3>
                <div class="form-grid">
                  <div class="form-group">
                    <label>学院</label>
                    <input v-model="profile.college" type="text" />
                  </div>
                  <div class="form-group">
                    <label>专业</label>
                    <input v-model="profile.major" type="text" />
                  </div>
                  <div class="form-group">
                    <label>年级</label>
                    <input v-model="profile.grade" type="text" />
                  </div>
                  <div class="form-group">
                    <label>班级</label>
                    <input v-model="profile.class" type="text" />
                  </div>
                </div>
              </div>

              <div class="form-section">
                <h3>简历上传</h3>
                <div class="form-group full">
                  <label>个人简历（PDF格式）</label>
                  <div class="resume-upload">
                    <input 
                      type="file" 
                      ref="resumeInput"
                      @change="handleResumeChange"
                      accept=".pdf"
                      style="display: none"
                    />
                    <button type="button" @click="$refs.resumeInput.click()" class="btn-upload">
                      <span class="icon">📄</span>
                      选择简历文件
                    </button>
                    <span v-if="profile.resume" class="resume-name">
                      <span class="icon">✓</span>
                      {{ getResumeName(profile.resume) }}
                    </span>
                    <button v-if="profile.resume" type="button" @click="removeResume" class="btn-remove-resume">
                      <span class="icon">✕</span>
                      移除
                    </button>
                  </div>
                  <p class="upload-hint">支持PDF格式，最大10MB</p>
                </div>
              </div>

              <div class="form-actions">
                <button type="submit" class="btn-primary animate-pop-in">
                  <span class="icon">💾</span>
                  保存修改
                </button>
              </div>
            </form>
          </div>
        </div>

        <!-- Browse Positions -->
        <div v-if="currentTab === 'positions'" class="tab-content animate-fade-in">
          <div class="page-header">
            <h1>
              <span class="page-icon">💼</span>
              职位浏览
            </h1>
            <p>发现理想职位，开启职业生涯</p>
          </div>

          <div class="search-section">
            <div class="search-box">
              <span class="search-icon">🔍</span>
              <input
                v-model="searchKeyword"
                type="text"
                placeholder="搜索职位、企业或地点..."
                @keyup.enter="searchPositions"
              />
              <button @click="searchPositions">搜索</button>
            </div>
            
            <div class="filter-section">
              <h4>
                <span class="icon">🏷️</span>
                职位类型筛选
              </h4>
              <div class="filter-buttons">
                <button 
                  v-for="type in jobTypes" 
                  :key="type"
                  :class="{ active: selectedJobType === type }"
                  @click="filterByType(type)"
                  class="filter-btn"
                >
                  {{ type }}
                </button>
              </div>
            </div>
          </div>

          <div v-if="positions.length === 0" class="empty-state">
            <div class="empty-icon">📭</div>
            <h3>暂无职位信息</h3>
            <p>试试其他关键词或筛选条件吧</p>
          </div>

          <div v-else class="position-grid">
            <div
              v-for="(position, index) in positions"
              :key="position.id"
              class="position-card animate-slide-up"
              :style="{ animationDelay: (index * 0.1) + 's' }"
            >
              <div class="position-header">
                <div class="position-title">
                  <h3>{{ position.position_name }}</h3>
                </div>
                <span class="job-type">{{ position.job_type }}</span>
              </div>
              <p class="company">{{ position.company_name }}</p>
              <div class="position-details">
                <span class="salary">
                  <span class="icon">💰</span>
                  {{ position.salary_min }} - {{ position.salary_max }} 元
                </span>
                <span class="location">
                  <span class="icon">📍</span>
                  {{ position.location }}
                </span>
              </div>
              <div class="position-actions">
                <button @click="viewPosition(position.id)" class="btn-view">
                  <span class="icon">👁️</span>
                  查看详情
                </button>
                <button @click="applyPosition(position)" class="btn-apply">
                  <span class="icon">📝</span>
                  立即投递
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- My Applications -->
        <div v-if="currentTab === 'applications'" class="tab-content animate-fade-in">
          <div class="page-header">
            <h1>
              <span class="page-icon">📋</span>
              我的投递
            </h1>
            <p>跟踪您的投递进度和面试安排</p>
          </div>

          <div v-if="applications.length === 0" class="empty-state">
            <div class="empty-icon">📭</div>
            <h3>暂无投递记录</h3>
            <p>去投递心仪的职位吧</p>
            <button @click="switchTab('positions')" class="btn-primary">
              <span class="icon">🔍</span>
              浏览职位
            </button>
          </div>

          <div v-else class="application-list">
            <div
              v-for="(app, index) in applications"
              :key="app.id"
              class="application-card animate-slide-up"
              :style="{ animationDelay: (index * 0.1) + 's' }"
            >
              <div class="application-header">
                <div>
                  <h3>{{ app.position_name }}</h3>
                  <p class="company">{{ app.company_name }}</p>
                </div>
                <span class="status-badge" :class="getStatusClass(app.status)">
                  {{ app.status_name || getStatusText(app.status) }}
                </span>
              </div>
              <div class="application-info">
                <span class="info-item">
                  <span class="icon">📅</span>
                  投递时间：{{ formatTime(app.apply_time) }}
                </span>
                <span v-if="app.resume_file" class="info-item">
                  <span class="icon">📄</span>
                  已投递简历
                </span>
              </div>
              <div class="application-actions">
                <button
                  v-if="app.status === 1 || app.status === 2"
                  @click="cancelApplication(app.id)"
                  class="btn-cancel"
                >
                  <span class="icon">❌</span>
                  取消投递
                </button>
                <template v-if="app.status === 3">
                  <button
                    @click="acceptInterview(app.id)"
                    class="btn-accept"
                  >
                    <span class="icon">✅</span>
                    接受面试
                  </button>
                  <button
                    @click="rejectInterview(app.id)"
                    class="btn-reject"
                  >
                    <span class="icon">❌</span>
                    拒绝面试
                  </button>
                </template>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { studentApi, positionApi, applicationApi } from '../api'

const router = useRouter()

const userInfo = ref({})
const profile = ref({})
const currentTab = ref('profile')
const tabs = [
  { key: 'profile', label: '个人信息', icon: '👤' },
  { key: 'positions', label: '职位浏览', icon: '💼' },
  { key: 'applications', label: '我的投递', icon: '📋' }
]

const positions = ref([])
const applications = ref([])
const searchKeyword = ref('')
const selectedJobType = ref('')
const resumeFile = ref(null)

const jobTypes = [
  '全部',
  '全职',
  '兼职',
  '实习',
  '计算机类',
  '教育类',
  '金融类',
  '市场类',
  '行政类',
  '技术类'
]

onMounted(() => {
  loadUserInfo()
  loadApplications()
  loadPositions()
})

watch(currentTab, (newTab) => {
  if (newTab === 'positions') {
    loadPositions()
  }
})

const switchTab = (tab) => {
  currentTab.value = tab
}

const loadUserInfo = async () => {
  const user = JSON.parse(localStorage.getItem('userInfo'))
  userInfo.value = user
  profile.value = { ...user }
}

const updateProfile = async () => {
  try {
    await studentApi.updateProfile(userInfo.value.id, profile.value)
    localStorage.setItem('userInfo', JSON.stringify({ ...userInfo.value, ...profile.value }))
    alert('个人信息更新成功！')
  } catch (err) {
    console.error('更新个人信息失败:', err)
    alert('更新失败，请重试')
  }
}

const handleResumeChange = (event) => {
  const file = event.target.files[0]
  if (file) {
    if (file.size > 10 * 1024 * 1024) {
      alert('文件大小不能超过10MB')
      return
    }
    if (file.type !== 'application/pdf') {
      alert('只支持PDF格式的文件')
      return
    }
    resumeFile.value = file
    profile.value.resume = file.name
  }
}

const removeResume = () => {
  profile.value.resume = ''
  resumeFile.value = null
}

const getResumeName = (resume) => {
  if (!resume) return ''
  if (resume.includes('/')) {
    return resume.split('/').pop()
  }
  return resume
}

const loadPositions = async () => {
  try {
    const params = {}
    if (searchKeyword.value) params.keyword = searchKeyword.value
    if (selectedJobType.value && selectedJobType.value !== '全部') {
      params.job_type = selectedJobType.value
    }
    const res = await positionApi.getAll(params)
    positions.value = res.data || []
  } catch (err) {
    console.error('加载职位列表失败:', err)
    positions.value = []
  }
}

const searchPositions = async () => {
  selectedJobType.value = ''
  await loadPositions()
}

const filterByType = async (type) => {
  selectedJobType.value = type
  await loadPositions()
}

const viewPosition = (id) => {
  router.push(`/positions/${id}`)
}

const applyPosition = async (position) => {
  try {
    const applicationData = {
      student_id: userInfo.value.id,
      position_id: position.id,
      company_id: position.company_id,
      resume_file: profile.value.resume || null
    }
    
    await applicationApi.apply(applicationData)
    alert('投递成功！')
    loadApplications()
  } catch (err) {
    console.error('投递失败:', err)
    alert(err.response?.data?.message || err.message || '投递失败，请重试')
  }
}

const loadApplications = async () => {
  try {
    const res = await applicationApi.getByStudentId(userInfo.value.id)
    applications.value = res.data || []
  } catch (err) {
    console.error('加载投递记录失败:', err)
    applications.value = []
  }
}

const cancelApplication = async (id) => {
  if (confirm('确定要取消投递吗？')) {
    try {
      await applicationApi.cancel(id)
      alert('已取消投递')
      loadApplications()
    } catch (err) {
      console.error('取消投递失败:', err)
      alert('取消失败，请重试')
    }
  }
}

const acceptInterview = async (id) => {
  try {
    await applicationApi.accept(id)
    alert('已接受面试邀请')
    loadApplications()
  } catch (err) {
    console.error('接受面试失败:', err)
    alert('操作失败，请重试')
  }
}

const rejectInterview = async (id) => {
  if (confirm('确定要拒绝面试邀请吗？')) {
    try {
      await applicationApi.rejectInterview(id)
      alert('已拒绝面试邀请')
      loadApplications()
    } catch (err) {
      console.error('拒绝面试失败:', err)
      alert('操作失败，请重试')
    }
  }
}

const getStatusText = (status) => {
  const statusMap = {
    1: '待处理',
    2: '已查看',
    3: '面试邀请中',
    4: '面试已接受',
    5: '已录用',
    6: '已拒绝'
  }
  return statusMap[status] || '未知'
}

const getStatusClass = (status) => {
  const classMap = {
    1: 'pending',
    2: 'viewed',
    3: 'interview',
    4: 'accepted',
    5: 'hired',
    6: 'rejected'
  }
  return classMap[status] || ''
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const logout = () => {
  localStorage.removeItem('userInfo')
  localStorage.removeItem('userType')
  localStorage.removeItem('token')
  router.push('/login')
}
</script>

<style scoped>
@import '../assets/modern.css';

.student-dashboard {
  min-height: 100vh;
  background: linear-gradient(to bottom, #f8fafc 0%, #e2e8f0 100%);
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 1rem 0;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.header .container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 2rem;
  max-width: 100%;
}

.logo {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  font-size: 1.5rem;
  font-weight: bold;
}

.logo-icon {
  font-size: 1.8rem;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-left: auto;
}

.btn-home {
  padding: 0.6rem 1.2rem;
  background: rgba(255, 255, 255, 0.2);
  border: none;
  border-radius: 8px;
  color: white;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  text-decoration: none;
}

.btn-home:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
}

.user-avatar {
  width: 50px;
  height: 50px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
  font-weight: bold;
}

.user-details {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-weight: 600;
  font-size: 1.1rem;
}

.user-role {
  font-size: 0.85rem;
  opacity: 0.8;
}

.btn-logout {
  padding: 0.6rem 1.2rem;
  background: rgba(239, 68, 68, 0.8);
  border: none;
  border-radius: 8px;
  color: white;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.btn-logout:hover {
  background: rgba(239, 68, 68, 1);
  transform: translateY(-2px);
}

.main-content {
  display: flex;
  min-height: calc(100vh - 80px);
}

.sidebar {
  width: 280px;
  background: white;
  padding: 2rem 0;
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.05);
  flex-shrink: 0;
}

.nav-menu {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem 2rem;
  border: none;
  background: transparent;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 1rem;
  color: #64748b;
  animation-fill-mode: both;
  width: 100%;
  text-align: left;
}

.nav-item:hover {
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
  transform: translateX(5px);
}

.nav-item.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.nav-icon {
  font-size: 1.5rem;
}

.nav-label {
  font-weight: 500;
}

.content-area {
  flex: 1;
  padding: 2rem;
  overflow-y: auto;
}

.tab-content {
  animation-fill-mode: both;
}

.page-header {
  margin-bottom: 2rem;
}

.page-header h1 {
  font-size: 2rem;
  color: #1e293b;
  margin-bottom: 0.5rem;
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.page-icon {
  font-size: 2rem;
}

.page-header p {
  color: #64748b;
  font-size: 1.1rem;
}

.profile-card {
  background: white;
  border-radius: 20px;
  padding: 2rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.form-section {
  margin-bottom: 2rem;
}

.form-section h3 {
  font-size: 1.25rem;
  color: #1e293b;
  margin-bottom: 1.5rem;
  padding-bottom: 0.75rem;
  border-bottom: 2px solid #e2e8f0;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 1.5rem;
}

.form-group {
  display: flex;
  flex-direction: column;
}

.form-group.full {
  grid-column: 1 / -1;
}

.form-group label {
  margin-bottom: 0.5rem;
  font-weight: 600;
  color: #374151;
}

.form-group input,
.form-group select {
  padding: 0.75rem;
  border: 2px solid #e2e8f0;
  border-radius: 10px;
  font-size: 1rem;
  transition: all 0.3s;
}

.form-group input:focus,
.form-group select:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.form-group input:disabled {
  background: #f8fafc;
  cursor: not-allowed;
}

.resume-upload {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 0.5rem;
}

.btn-upload {
  padding: 0.6rem 1.5rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 10px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.btn-upload:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.resume-name {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #22c55e;
  font-weight: 500;
}

.btn-remove-resume {
  padding: 0.4rem 0.8rem;
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 0.3rem;
}

.btn-remove-resume:hover {
  background: rgba(239, 68, 68, 0.2);
}

.upload-hint {
  font-size: 0.85rem;
  color: #94a3b8;
  margin: 0;
}

.form-actions {
  display: flex;
  gap: 1rem;
  padding-top: 2rem;
  border-top: 2px solid #e2e8f0;
}

.btn-primary {
  padding: 0.75rem 2rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
}

.search-section {
  margin-bottom: 2rem;
}

.search-box {
  display: flex;
  gap: 1rem;
  background: white;
  padding: 1rem;
  border-radius: 50px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  margin-bottom: 1.5rem;
}

.search-icon {
  font-size: 1.5rem;
  padding: 0 0.5rem;
}

.search-box input {
  flex: 1;
  border: none;
  font-size: 1rem;
  padding: 0.5rem;
}

.search-box input:focus {
  outline: none;
}

.search-box button {
  padding: 0.75rem 2rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 50px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.search-box button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.filter-section {
  background: white;
  padding: 1.5rem;
  border-radius: 16px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
}

.filter-section h4 {
  margin: 0 0 1rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 1.1rem;
  color: #1e293b;
}

.filter-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
}

.filter-btn {
  padding: 0.5rem 1.25rem;
  border: 2px solid #e2e8f0;
  background: white;
  border-radius: 25px;
  cursor: pointer;
  transition: all 0.3s;
  font-weight: 500;
  font-size: 0.9rem;
  color: #475569;
}

.filter-btn:hover {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-color: #667eea;
  transform: translateY(-2px);
}

.filter-btn.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-color: #667eea;
}

.empty-state {
  text-align: center;
  padding: 4rem 2rem;
  background: white;
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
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
  margin-bottom: 1.5rem;
}

.position-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 1.5rem;
}

.position-card {
  background: white;
  border-radius: 16px;
  padding: 1.5rem;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
  animation-fill-mode: both;
  display: flex;
  flex-direction: column;
}

.position-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.position-card.favorite {
  border: 2px solid #fbbf24;
}

.position-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 0.75rem;
}

.position-title {
  display: flex;
  align-items: flex-start;
  gap: 0.5rem;
  flex: 1;
}

.position-title h3 {
  font-size: 1.2rem;
  color: #1e293b;
  margin: 0;
  flex: 1;
}

.btn-favorite {
  padding: 0.3rem;
  border: none;
  background: transparent;
  cursor: pointer;
  font-size: 1.3rem;
  transition: all 0.3s;
  color: #9ca3af;
}

.btn-favorite:hover {
  transform: scale(1.2);
  color: #fbbf24;
}

.job-type {
  padding: 0.25rem 0.75rem;
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 500;
  white-space: nowrap;
  margin-left: 0.5rem;
}

.position-card .company {
  color: #64748b;
  margin-bottom: 1rem;
}

.position-details {
  display: flex;
  gap: 1rem;
  margin-bottom: 1rem;
  flex-wrap: wrap;
}

.position-details span {
  display: flex;
  align-items: center;
  gap: 0.3rem;
  color: #94a3b8;
  font-size: 0.9rem;
}

.position-details .icon {
  font-size: 1rem;
}

.position-actions {
  display: flex;
  gap: 0.75rem;
  margin-top: auto;
}

.btn-view,
.btn-apply {
  flex: 1;
  padding: 0.6rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  border: none;
  border-radius: 10px;
}

.btn-view {
  background: rgba(59, 130, 246, 0.1);
  color: #3b82f6;
}

.btn-view:hover {
  background: rgba(59, 130, 246, 0.2);
}

.btn-apply {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.btn-apply:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.application-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.application-card {
  background: white;
  border-radius: 16px;
  padding: 1.5rem;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  animation-fill-mode: both;
}

.application-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
}

.application-header h3 {
  font-size: 1.25rem;
  color: #1e293b;
  margin: 0;
}

.application-card .company {
  color: #64748b;
  margin: 0.5rem 0;
}

.status-badge {
  padding: 0.35rem 0.85rem;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 600;
}

.status-badge.pending {
  background: rgba(245, 158, 11, 0.1);
  color: #f59e0b;
}

.status-badge.viewed {
  background: rgba(59, 130, 246, 0.1);
  color: #3b82f6;
}

.status-badge.interview {
  background: rgba(168, 85, 247, 0.1);
  color: #a855f7;
}

.status-badge.accepted {
  background: rgba(34, 197, 94, 0.1);
  color: #22c55e;
}

.status-badge.hired {
  background: rgba(16, 185, 129, 0.1);
  color: #10b981;
}

.status-badge.rejected {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.application-info {
  display: flex;
  gap: 2rem;
  margin-bottom: 1rem;
  flex-wrap: wrap;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 0.3rem;
  color: #94a3b8;
  font-size: 0.9rem;
}

.application-actions {
  display: flex;
  gap: 1rem;
}

.btn-cancel,
.btn-reject {
  padding: 0.6rem 1.2rem;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.btn-cancel:hover,
.btn-reject:hover {
  background: rgba(239, 68, 68, 0.2);
}

.btn-accept {
  padding: 0.6rem 1.2rem;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  background: rgba(34, 197, 94, 0.1);
  color: #22c55e;
}

.btn-accept:hover {
  background: rgba(34, 197, 94, 0.2);
}
</style>
