<template>
  <div class="messages-page">
    <!-- Top Navigation -->
    <header class="header">
      <div class="container">
        <div class="logo">毕业生就业管理系统</div>
        <nav class="nav">
          <router-link to="/">首页</router-link>
          <router-link to="/positions">招聘信息</router-link>
          <router-link to="/guidance">就业指导</router-link>
          <router-link to="/announcements">政策公告</router-link>
          <router-link to="/messages" class="active">留言咨询</router-link>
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
      <!-- Submit New Message -->
      <section class="hero-section">
        <div class="container">
          <h1 class="animate-slide-down">留言咨询中心</h1>
          <p class="subtitle animate-fade-in" style="animation-delay: 0.2s;">有问题？欢迎留言咨询，我们会尽快回复</p>
          
          <div v-if="userInfo" class="message-form-container animate-scale-in" style="animation-delay: 0.4s;">
            <form @submit.prevent="submitMessage" class="message-form">
              <h3>✍️ 发起新留言</h3>
              <div class="form-row">
                <label>标题：</label>
                <input v-model="newMessage.title" type="text" placeholder="请输入留言标题" required>
              </div>
              <div class="form-row">
                <label>类型：</label>
                <select v-model="newMessage.type" required>
                  <option value="">选择类型</option>
                  <option value="就业问题">就业问题</option>
                  <option value="政策咨询">政策咨询</option>
                  <option value="技术问题">技术问题</option>
                  <option value="其他问题">其他问题</option>
                </select>
              </div>
              <div class="form-row">
                <label>内容：</label>
                <textarea v-model="newMessage.content" placeholder="请详细描述您的问题..." rows="5" required></textarea>
              </div>
              <button type="submit" :disabled="submitting">
                <span v-if="!submitting">提交留言</span>
                <span v-else>提交中...</span>
              </button>
            </form>
          </div>
          
          <div v-else class="login-prompt animate-fade-in" style="animation-delay: 0.4s;">
            <p>👋 登录后可以提交留言咨询</p>
            <router-link to="/login" class="btn-login">立即登录</router-link>
          </div>
        </div>
      </section>

      <!-- My Messages (Authenticated Users Only) -->
      <section v-if="userInfo" class="section">
        <div class="container">
          <div class="section-header">
            <h2>我的留言</h2>
            <span class="total-count">共 {{ myMessages.length }} 条</span>
          </div>

          <div v-if="myMessages.length === 0" class="empty-state">
            <div class="empty-icon">💬</div>
            <h3>暂无留言</h3>
            <p>您的咨询记录将显示在这里</p>
          </div>

          <div v-else class="message-list">
            <div v-for="(msg, index) in myMessages" :key="msg.id" 
                 class="message-item animate-slide-up"
                 :style="{ animationDelay: (index * 0.1) + 's' }">
              <div class="message-header">
                <h3>{{ msg.title }}</h3>
                <span class="message-status" :class="getStatusClass(msg.status)">
                  {{ getStatusText(msg.status) }}
                </span>
              </div>
              <p class="message-content">{{ msg.content }}</p>
              <div class="message-meta">
                <span class="type">
                  <span class="icon">🏷️</span>
                  {{ msg.type }}
                </span>
                <span class="date">
                  <span class="icon">📅</span>
                  {{ formatDateTime(msg.createdAt) }}
                </span>
              </div>
              
              <!-- Reply Content -->
              <div v-if="msg.reply" class="message-reply">
                <div class="reply-header">
                  <span class="reply-label">管理员回复：</span>
                  <span class="reply-date">{{ formatDateTime(msg.repliedAt) }}</span>
                </div>
                <p class="reply-content">{{ msg.reply }}</p>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- Public Messages Feed -->
      <section class="section">
        <div class="container">
          <div class="section-header">
            <h2>公共留言</h2>
            <span class="total-count">共 {{ publicMessages.length }} 条</span>
          </div>

          <div v-if="loading" class="loading-container">
            <div class="spinner"></div>
            <p>加载中...</p>
          </div>

          <div v-else-if="publicMessages.length === 0" class="empty-state">
            <div class="empty-icon">💬</div>
            <h3>暂无公共留言</h3>
            <p>快来发布第一条留言吧</p>
          </div>

          <div v-else class="message-list">
            <div v-for="(msg, index) in publicMessages" :key="msg.id" 
                 class="message-item public animate-slide-up"
                 :style="{ animationDelay: (index * 0.1) + 's' }">
              <div class="message-header">
                <h3>{{ msg.title }}</h3>
                <span class="message-status" :class="getStatusClass(msg.status)">
                  {{ getStatusText(msg.status) }}
                </span>
              </div>
              <p class="message-content">{{ msg.content }}</p>
              <div class="message-meta">
                <span class="author">
                  <span class="icon">👤</span>
                  {{ msg.authorName || '匿名用户' }}
                </span>
                <span class="type">
                  <span class="icon">🏷️</span>
                  {{ msg.type }}
                </span>
                <span class="date">
                  <span class="icon">📅</span>
                  {{ formatDateTime(msg.createdAt) }}
                </span>
              </div>
              
              <!-- Reply Content -->
              <div v-if="msg.reply" class="message-reply">
                <div class="reply-header">
                  <span class="reply-label">管理员回复：</span>
                  <span class="reply-date">{{ formatDateTime(msg.repliedAt) }}</span>
                </div>
                <p class="reply-content">{{ msg.reply }}</p>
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
import { useRouter } from 'vue-router'
import { messageApi } from '../api'

const router = useRouter()

const userInfo = ref(null)
const myMessages = ref([])
const publicMessages = ref([])
const loading = ref(false)
const submitting = ref(false)

const newMessage = ref({
  title: '',
  type: '',
  content: ''
})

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
  loadPublicMessages()
  if (userInfo.value) {
    loadMyMessages()
  }
})

const loadUserInfo = () => {
  const userStr = localStorage.getItem('userInfo')
  if (userStr) {
    userInfo.value = JSON.parse(userStr)
  }
}

const loadMyMessages = async () => {
  if (!userInfo.value) return
  try {
    const userType = localStorage.getItem('userType')
    const userId = userInfo.value.id
    const res = await messageApi.getMyMessages(userId, userType)
    myMessages.value = res.data || []
    console.log('我的留言数据:', myMessages.value)
  } catch (err) {
    console.error('加载我的留言失败:', err)
    myMessages.value = []
  }
}

const loadPublicMessages = async () => {
  loading.value = true
  try {
    const res = await messageApi.getAll()
    publicMessages.value = res.data || []
    console.log('公共留言数据:', publicMessages.value)
  } catch (err) {
    console.error('加载公共留言失败:', err)
    publicMessages.value = []
  } finally {
    loading.value = false
  }
}

const submitMessage = async () => {
  submitting.value = true
  try {
    const messageData = {
      title: newMessage.value.title,
      type: newMessage.value.type,
      content: newMessage.value.content,
      userId: userInfo.value.id,
      userType: localStorage.getItem('userType'),
      authorName: userInfo.value.name || userInfo.value.companyName || '用户'
    }
    
    const res = await messageApi.create(messageData)
    console.log('提交留言成功:', res)
    
    // Reset form fields
    newMessage.value = {
      title: '',
      type: '',
      content: ''
    }
    
    // Reload message lists
    loadMyMessages()
    loadPublicMessages()
    
    alert('留言提交成功！我们会尽快回复。')
  } catch (err) {
    console.error('提交留言失败:', err)
    alert('提交失败，请重试')
  } finally {
    submitting.value = false
  }
}

const logout = () => {
  localStorage.removeItem('userInfo')
  localStorage.removeItem('userType')
  localStorage.removeItem('token')
  router.push('/login')
}

const getStatusText = (status) => {
  const statusMap = {
    0: '待回复',
    1: '已回复',
    2: '已关闭'
  }
  return statusMap[status] || '未知'
}

const getStatusClass = (status) => {
  const classMap = {
    0: 'pending',
    1: 'replied',
    2: 'closed'
  }
  return classMap[status] || ''
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}
</script>

<style scoped>
@import '../assets/modern.css';

.messages-page {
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

.message-form-container {
  max-width: 700px;
  margin: 0 auto;
}

.message-form {
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  padding: 2rem;
  border-radius: 20px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.1);
  text-align: left;
}

.message-form h3 {
  font-size: 1.5rem;
  color: #1e293b;
  margin-bottom: 1.5rem;
}

.form-row {
  margin-bottom: 1.25rem;
}

.form-row label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 600;
  color: #374151;
}

.form-row input,
.form-row select,
.form-row textarea {
  width: 100%;
  padding: 0.75rem;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  font-size: 1rem;
  transition: all 0.3s;
  font-family: inherit;
}

.form-row input:focus,
.form-row select:focus,
.form-row textarea:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.message-form button {
  width: 100%;
  padding: 1rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 1.1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.message-form button:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
}

.message-form button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.login-prompt {
  padding: 2rem;
}

.login-prompt p {
  font-size: 1.2rem;
  color: #64748b;
  margin-bottom: 1.5rem;
}

.btn-login {
  display: inline-block;
  padding: 0.75rem 2rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  text-decoration: none;
  border-radius: 25px;
  font-weight: 600;
  transition: all 0.3s;
}

.btn-login:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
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

.message-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.message-item {
  background: white;
  border-radius: 16px;
  padding: 1.5rem;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  animation-fill-mode: both;
}

.message-item.public {
  border-left: 4px solid #667eea;
}

.message-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
}

.message-header h3 {
  font-size: 1.25rem;
  color: #1e293b;
  margin: 0;
  flex: 1;
}

.message-status {
  padding: 0.35rem 0.85rem;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 600;
  white-space: nowrap;
}

.message-status.pending {
  background: rgba(245, 158, 11, 0.1);
  color: #f59e0b;
}

.message-status.replied {
  background: rgba(34, 197, 94, 0.1);
  color: #22c55e;
}

.message-status.closed {
  background: rgba(156, 163, 175, 0.1);
  color: #9ca3af;
}

.message-content {
  color: #475569;
  font-size: 1rem;
  line-height: 1.6;
  margin-bottom: 1rem;
}

.message-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 1.5rem;
  font-size: 0.85rem;
  color: #94a3b8;
}

.message-meta span {
  display: flex;
  align-items: center;
  gap: 0.3rem;
}

.message-reply {
  margin-top: 1.5rem;
  padding: 1rem;
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
  border-radius: 12px;
  border-left: 4px solid #22c55e;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.75rem;
  font-size: 0.9rem;
  color: #16a34a;
}

.reply-label {
  font-weight: 600;
}

.reply-content {
  color: #374151;
  line-height: 1.6;
  margin: 0;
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
