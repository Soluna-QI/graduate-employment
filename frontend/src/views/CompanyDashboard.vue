<template>
  <div class="company-dashboard">
    <!-- Top Navigation Bar -->
    <header class="header">
      <div class="container">
        <div class="logo">
          <span class="logo-icon">🏢</span>
          毕业生就业管理系统
        </div>
        <div class="user-info">
          <router-link to="/" class="btn-home">
            <span class="icon">🏠</span>
            返回首页
          </router-link>
          <div class="user-avatar">
            <span>{{ userInfo.company_name ? userInfo.company_name.charAt(0) : 'C' }}</span>
          </div>
          <div class="user-details">
            <span class="user-name">{{ userInfo.company_name || '企业' }}</span>
            <span class="user-role">企业管理员</span>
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
        <!-- Company Profile -->
        <div v-if="currentTab === 'profile'" class="tab-content animate-fade-in">
          <div class="page-header">
            <h1>
              <span class="page-icon">🏢</span>
              企业信息
            </h1>
            <p>完善企业信息，让求职者更好地了解您的企业</p>
          </div>

          <div class="profile-card">
            <form @submit.prevent="updateProfile" class="profile-form">
              <div class="form-section">
                <h3>基本信息</h3>
                <div class="form-grid">
                  <div class="form-group">
                    <label>企业名称</label>
                    <input v-model="profile.company_name" type="text" required />
                  </div>
                  <div class="form-group">
                    <label>用户名</label>
                    <input v-model="profile.username" type="text" disabled />
                  </div>
                  <div class="form-group">
                    <label>联系人</label>
                    <input v-model="profile.contact_person" type="text" />
                  </div>
                  <div class="form-group">
                    <label>企业简介</label>
                    <textarea v-model="profile.description" rows="4"></textarea>
                  </div>
                </div>
              </div>

              <div class="form-section">
                <h3>联系方式</h3>
                <div class="form-grid">
                  <div class="form-group">
                    <label>电话</label>
                    <input v-model="profile.phone" type="text" />
                  </div>
                  <div class="form-group">
                    <label>邮箱</label>
                    <input v-model="profile.email" type="email" />
                  </div>
                  <div class="form-group full">
                    <label>地址</label>
                    <input v-model="profile.address" type="text" />
                  </div>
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

        <!-- Position Management -->
        <div v-if="currentTab === 'positions'" class="tab-content animate-fade-in">
          <div class="page-header">
            <h1>
              <span class="page-icon">💼</span>
              职位管理
            </h1>
            <p>发布和管理招聘职位</p>
          </div>

          <div class="action-bar">
            <button @click="showAddPosition = true" class="btn-add">
              <span class="icon">➕</span>
              发布职位
            </button>
          </div>

          <div v-if="positions.length === 0" class="empty-state">
            <div class="empty-icon">📭</div>
            <h3>暂无职位</h3>
            <p>发布您的第一个职位吧</p>
            <button @click="showAddPosition = true" class="btn-primary">
              <span class="icon">➕</span>
              发布职位
            </button>
          </div>

          <div v-else class="position-list">
            <div
              v-for="(position, index) in positions"
              :key="position.id"
              class="position-card animate-slide-up"
              :style="{ animationDelay: (index * 0.1) + 's' }"
            >
              <div class="position-header">
                <h3>{{ position.position_name }}</h3>
                <span class="status-badge" :class="position.status === 1 ? 'active' : 'inactive'">
                  {{ position.status === 1 ? '招聘中' : '已关闭' }}
                </span>
              </div>
              <div class="position-info">
                <p class="salary">
                  <span class="icon">💰</span>
                  {{ position.salary_min }} - {{ position.salary_max }} 元
                </p>
                <p class="location">
                  <span class="icon">📍</span>
                  {{ position.location }}
                </p>
                <p class="type">
                  <span class="icon">🏷️</span>
                  {{ position.job_type }}
                </p>
                <p class="recruit">
                  <span class="icon">👥</span>
                  招聘人数：{{ position.recruit_num }} 人
                </p>
              </div>
              <div class="position-actions">
                <button @click="editPosition(position)" class="btn-edit">
                  <span class="icon">✏️</span>
                  编辑
                </button>
                <button @click="deletePosition(position.id)" class="btn-delete">
                  <span class="icon">🗑️</span>
                  删除
                </button>
              </div>
            </div>
          </div>

          <!-- Add/Edit Position Modal -->
          <div v-if="showAddPosition" class="modal-overlay" @click="showAddPosition = false">
            <div class="modal-content animate-scale-in" @click.stop>
              <div class="modal-header">
                <h2>{{ editingPosition ? '编辑职位' : '发布职位' }}</h2>
                <button @click="showAddPosition = false" class="modal-close">✕</button>
              </div>
              <form @submit.prevent="savePosition" class="position-form">
                <div class="form-grid">
                  <div class="form-group full">
                    <label>职位名称 *</label>
                    <input v-model="positionForm.position_name" type="text" required />
                  </div>
                  <div class="form-group">
                    <label>最低薪资</label>
                    <input v-model="positionForm.salary_min" type="number" required />
                  </div>
                  <div class="form-group">
                    <label>最高薪资</label>
                    <input v-model="positionForm.salary_max" type="number" required />
                  </div>
                  <div class="form-group">
                    <label>工作地点</label>
                    <input v-model="positionForm.location" type="text" required />
                  </div>
                  <div class="form-group">
                    <label>职位类型</label>
                    <select v-model="positionForm.job_type" required>
                      <option value="全职">全职</option>
                      <option value="兼职">兼职</option>
                      <option value="实习">实习</option>
                    </select>
                  </div>
                  <div class="form-group">
                    <label>招聘人数</label>
                    <input v-model="positionForm.recruit_num" type="number" required />
                  </div>
                  <div class="form-group full">
                    <label>职位要求</label>
                    <textarea v-model="positionForm.requirements" rows="3" required></textarea>
                  </div>
                  <div class="form-group full">
                    <label>职位描述</label>
                    <textarea v-model="positionForm.description" rows="5" required></textarea>
                  </div>
                </div>
                <div class="modal-actions">
                  <button type="button" @click="showAddPosition = false" class="btn-cancel">取消</button>
                  <button type="submit" class="btn-primary">
                    <span class="icon">💾</span>
                    {{ editingPosition ? '保存' : '发布' }}
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>

        <!-- Application Management -->
        <div v-if="currentTab === 'applications'" class="tab-content animate-fade-in">
          <div class="page-header">
            <h1>
              <span class="page-icon">📋</span>
              投递管理
            </h1>
            <p>查看和管理求职者的投递申请</p>
          </div>

          <!-- Status Filter Tabs -->
          <div class="status-tabs">
            <button
              v-for="tab in statusTabs"
              :key="tab.value"
              :class="['status-tab', { active: activeStatusTab === tab.value }]"
              @click="activeStatusTab = tab.value"
            >
              <span class="tab-icon">{{ tab.icon }}</span>
              <span class="tab-label">{{ tab.label }}</span>
              <span v-if="tab.count > 0" class="tab-count">{{ tab.count }}</span>
            </button>
          </div>

          <div v-if="filteredApplications.length === 0" class="empty-state">
            <div class="empty-icon">📭</div>
            <h3>暂无投递记录</h3>
            <p>{{ activeStatusTab === 'all' ? '等待求职者投递您的职位' : '该状态下暂无投递记录' }}</p>
          </div>

          <div v-else class="application-list">
            <div
              v-for="(app, index) in filteredApplications"
              :key="app.id"
              class="application-card hover-lift animate-slide-up"
              :style="{ animationDelay: (index * 0.05) + 's' }"
            >
              <div class="application-header">
                <div class="applicant-info">
                  <div class="applicant-avatar">
                    {{ app.student_name ? app.student_name.charAt(0) : 'S' }}
                  </div>
                  <div class="applicant-details">
                    <h3 class="applicant-name">
                      <span class="name-icon">👤</span>
                      {{ app.student_name || '未知' }}
                    </h3>
                    <p class="position-name">
                      <span class="icon">💼</span>
                      {{ app.position_name || '未知职位' }}
                    </p>
                  </div>
                </div>
                <div class="status-section">
                  <span class="status-badge" :class="getStatusClass(app.status)">
                    <span class="status-icon">{{ getStatusIcon(app.status) }}</span>
                    {{ getStatusText(app.status) }}
                  </span>
                  <p class="apply-time">
                    <span class="icon">🕐</span>
                    {{ formatTime(app.apply_time) }}
                  </p>
                </div>
              </div>

              <div class="application-body">
                <div class="info-row">
                  <span class="info-item">
                    <span class="icon">📧</span>
                    {{ app.student_email || '未提供邮箱' }}
                  </span>
                  <span class="info-item">
                    <span class="icon">📱</span>
                    {{ app.student_phone || '未提供电话' }}
                  </span>
                </div>
                <div v-if="app.resume_file" class="resume-info">
                  <span class="icon">📄</span>
                  <span class="resume-text">已投递简历附件</span>
                  <a :href="app.resume_file" target="_blank" class="btn-download-small">
                    <span class="icon">⬇️</span>
                    查看
                  </a>
                </div>
              </div>

              <!-- Workflow Action Buttons -->
              <div class="status-flow">
                <div class="flow-title">
                  <span class="icon">📊</span>
                  状态流转
                </div>
                <div class="flow-actions">
                  <button
                    v-for="action in getStatusActions(app.status)"
                    :key="action.status"
                    @click="updateApplicationStatus(app, action.status)"
                    :class="['flow-btn', action.class]"
                    :disabled="updatingApp === app.id"
                  >
                    <span class="btn-icon">{{ action.icon }}</span>
                    {{ action.label }}
                  </button>
                </div>
              </div>

              <div class="application-footer">
                <button @click="viewStudentResume(app)" class="btn-view-resume hover-lift">
                  <span class="icon">👁️</span>
                  查看完整简历
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- Resume Search -->
        <div v-if="currentTab === 'search'" class="tab-content animate-fade-in">
          <div class="page-header">
            <h1>
              <span class="page-icon">🔍</span>
              简历搜索
            </h1>
            <p>主动搜索符合条件的毕业生简历</p>
          </div>

          <div class="search-section">
            <div class="search-box">
              <span class="search-icon">🔍</span>
              <input
                v-model="searchKeyword"
                type="text"
                placeholder="搜索姓名、专业或技能..."
                @keyup.enter="searchStudents"
              />
              <button @click="searchStudents">搜索</button>
            </div>

            <div class="filter-section">
              <h4>
                <span class="icon">🏷️</span>
                专业筛选
              </h4>
              <div class="filter-buttons">
                <button
                  v-for="major in majors"
                  :key="major"
                  :class="{ active: selectedMajor === major }"
                  @click="filterByMajor(major)"
                  class="filter-btn"
                >
                  {{ major }}
                </button>
              </div>
            </div>
          </div>

          <div v-if="students.length === 0" class="empty-state">
            <div class="empty-icon">📭</div>
            <h3>暂无符合条件的简历</h3>
            <p>尝试调整搜索条件</p>
          </div>

          <div v-else class="student-list">
            <div
              v-for="(student, index) in students"
              :key="student.id"
              class="student-card animate-slide-up"
              :style="{ animationDelay: (index * 0.1) + 's' }"
            >
              <div class="student-header">
                <div class="student-avatar">
                  {{ student.name ? student.name.charAt(0) : 'S' }}
                </div>
                <div class="student-info">
                  <h3>{{ student.name }}</h3>
                  <p class="student-id">{{ student.student_id }}</p>
                </div>
              </div>
              <div class="student-details">
                <p class="major">
                  <span class="icon">📚</span>
                  {{ student.major }}
                </p>
                <p class="college">
                  <span class="icon">🏛️</span>
                  {{ student.college }}
                </p>
                <p v-if="student.phone" class="phone">
                  <span class="icon">📱</span>
                  {{ student.phone }}
                </p>
                <p v-if="student.email" class="email">
                  <span class="icon">📧</span>
                  {{ student.email }}
                </p>
              </div>
              <button @click="viewStudentResume(student)" class="btn-view">
                <span class="icon">👁️</span>
                查看简历
              </button>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- Resume Modal -->
    <div v-if="showResumeModal" class="modal-overlay" @click="showResumeModal = false">
      <div class="modal-content resume-modal animate-scale-in" @click.stop>
        <div class="modal-header">
          <h2>学生简历</h2>
          <button @click="showResumeModal = false" class="modal-close">✕</button>
        </div>
        <div class="resume-content">
          <div class="resume-header">
            <div class="resume-avatar">
              {{ selectedStudent.name ? selectedStudent.name.charAt(0) : 'S' }}
            </div>
            <div class="resume-info">
              <h3>{{ selectedStudent.name }}</h3>
              <p class="student-id">学号：{{ selectedStudent.student_id }}</p>
              <p class="student-major">{{ selectedStudent.major }}</p>
            </div>
          </div>
          <div class="resume-body">
            <div class="resume-section">
              <h4>
                <span class="icon">👤</span>
                基本信息
              </h4>
              <div class="info-grid">
                <div class="info-item">
                  <span class="label">姓名：</span>
                  <span class="value">{{ selectedStudent.name }}</span>
                </div>
                <div class="info-item">
                  <span class="label">性别：</span>
                  <span class="value">{{ selectedStudent.gender || '未知' }}</span>
                </div>
                <div class="info-item">
                  <span class="label">学号：</span>
                  <span class="value">{{ selectedStudent.student_id }}</span>
                </div>
                <div class="info-item">
                  <span class="label">专业：</span>
                  <span class="value">{{ selectedStudent.major }}</span>
                </div>
                <div class="info-item">
                  <span class="label">学院：</span>
                  <span class="value">{{ selectedStudent.college }}</span>
                </div>
                <div class="info-item">
                  <span class="label">班级：</span>
                  <span class="value">{{ selectedStudent.class_name || '未知' }}</span>
                </div>
              </div>
            </div>

            <div class="resume-section">
              <h4>
                <span class="icon">📞</span>
                联系方式
              </h4>
              <div class="info-grid">
                <div class="info-item">
                  <span class="label">电话：</span>
                  <span class="value">{{ selectedStudent.phone || '未填写' }}</span>
                </div>
                <div class="info-item">
                  <span class="label">邮箱：</span>
                  <span class="value">{{ selectedStudent.email || '未填写' }}</span>
                </div>
              </div>
            </div>

            <div v-if="selectedStudent.resume_file" class="resume-section">
              <h4>
                <span class="icon">📄</span>
                附件简历
              </h4>
              <div class="resume-file">
                <span class="file-icon">📎</span>
                <span class="file-name">已上传简历</span>
                <a v-if="selectedStudent.resume_file" :href="selectedStudent.resume_file" target="_blank" class="btn-download">
                  <span class="icon">⬇️</span>
                  下载简历
                </a>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-actions">
          <button @click="showResumeModal = false" class="btn-cancel">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { companyApi, positionApi, applicationApi, studentApi } from '../api'

const router = useRouter()

const userInfo = ref({})
const profile = ref({})
const currentTab = ref('profile')
const tabs = [
  { key: 'profile', label: '企业信息', icon: '🏢' },
  { key: 'positions', label: '职位管理', icon: '💼' },
  { key: 'applications', label: '投递管理', icon: '📋' },
  { key: 'search', label: '简历搜索', icon: '🔍' }
]

const positions = ref([])
const applications = ref([])
const students = ref([])
const searchKeyword = ref('')
const selectedMajor = ref('')

const showAddPosition = ref(false)
const showResumeModal = ref(false)
const selectedStudent = ref({})
const editingPosition = ref(null)
const positionForm = ref({
  position_name: '',
  salary_min: '',
  salary_max: '',
  location: '',
  job_type: '全职',
  recruit_num: '',
  requirements: '',
  description: ''
})

const majors = [
  '全部',
  '计算机科学',
  '软件工程',
  '电子信息',
  '机械工程',
  '工商管理',
  '市场营销',
  '金融学',
  '会计学',
  '其他'
]

const activeStatusTab = ref('all')
const updatingApp = ref(null)

const statusTabs = computed(() => {
  const all = applications.value.length
  const pending = applications.value.filter(a => a.status === 1).length
  const viewed = applications.value.filter(a => a.status === 2).length
  const interview = applications.value.filter(a => a.status === 3 || a.status === 4).length
  const hired = applications.value.filter(a => a.status === 5).length
  const rejected = applications.value.filter(a => a.status === 6).length

  return [
    { value: 'all', label: '全部', icon: '📋', count: all },
    { value: '1', label: '待处理', icon: '⏳', count: pending },
    { value: '2', label: '已查看', icon: '👁️', count: viewed },
    { value: 'interview', label: '面试中', icon: '🎤', count: interview },
    { value: '5', label: '已录用', icon: '✅', count: hired },
    { value: '6', label: '已拒绝', icon: '❌', count: rejected }
  ]
})

const filteredApplications = computed(() => {
  if (activeStatusTab.value === 'all') {
    return applications.value
  }
  if (activeStatusTab.value === 'interview') {
    return applications.value.filter(a => a.status === 3 || a.status === 4)
  }
  return applications.value.filter(a => String(a.status) === activeStatusTab.value)
})

onMounted(() => {
  loadUserInfo()
  loadPositions()
  loadApplications()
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
    await companyApi.updateProfile(userInfo.value.id, profile.value)
    localStorage.setItem('userInfo', JSON.stringify({ ...userInfo.value, ...profile.value }))
    alert('企业信息更新成功！')
  } catch (err) {
    console.error('更新企业信息失败:', err)
    alert('更新失败，请重试')
  }
}

const loadPositions = async () => {
  try {
    const res = await positionApi.getByCompanyId(userInfo.value.id)
    positions.value = res.data || []
  } catch (err) {
    console.error('加载职位列表失败:', err)
    positions.value = []
  }
}

const editPosition = (position) => {
  editingPosition.value = position
  positionForm.value = { ...position }
  showAddPosition.value = true
}

const savePosition = async () => {
  try {
    if (editingPosition.value) {
      await positionApi.update(editingPosition.value.id, positionForm.value)
      alert('职位更新成功！')
    } else {
      const positionData = {
        ...positionForm.value,
        company_id: userInfo.value.id,
        status: 1
      }
      await positionApi.create(positionData)
      alert('职位发布成功！')
    }
    showAddPosition.value = false
    editingPosition.value = null
    resetPositionForm()
    loadPositions()
  } catch (err) {
    console.error('保存职位失败:', err)
    alert('保存失败，请重试')
  }
}

const deletePosition = async (id) => {
  if (confirm('确定要删除这个职位吗？')) {
    try {
      await positionApi.delete(id)
      alert('删除成功')
      loadPositions()
    } catch (err) {
      console.error('删除职位失败:', err)
      alert('删除失败，请重试')
    }
  }
}

const resetPositionForm = () => {
  positionForm.value = {
    position_name: '',
    salary_min: '',
    salary_max: '',
    location: '',
    job_type: '全职',
    recruit_num: '',
    requirements: '',
    description: ''
  }
}

const loadApplications = async () => {
  try {
    const res = await applicationApi.getByCompanyId(userInfo.value.id)
    applications.value = res.data || []
  } catch (err) {
    console.error('加载投递记录失败:', err)
    applications.value = []
  }
}

const updateApplicationStatus = async (app, newStatus) => {
  updatingApp.value = app.id
  try {
    await applicationApi.updateStatus(app.id, { status: newStatus })
    app.status = newStatus
    alert('状态更新成功！')
  } catch (err) {
    console.error('更新状态失败:', err)
    alert('更新失败，请重试')
  } finally {
    updatingApp.value = null
  }
}

const getStatusActions = (currentStatus) => {
  const actions = {
    1: [ // Pending
      { status: 2, label: '标记已查看', icon: '👁️', class: 'btn-viewed' },
      { status: 3, label: '发送面试邀请', icon: '📧', class: 'btn-interview' },
      { status: 6, label: '拒绝', icon: '❌', class: 'btn-reject' }
    ],
    2: [ // Viewed
      { status: 3, label: '发送面试邀请', icon: '📧', class: 'btn-interview' },
      { status: 6, label: '拒绝', icon: '❌', class: 'btn-reject' }
    ],
    3: [ // Interview invited
      { status: 4, label: '确认面试', icon: '✅', class: 'btn-confirm' },
      { status: 5, label: '录用', icon: '🎉', class: 'btn-hire' },
      { status: 6, label: '拒绝', icon: '❌', class: 'btn-reject' }
    ],
    4: [ // Interview accepted
      { status: 5, label: '录用', icon: '🎉', class: 'btn-hire' },
      { status: 6, label: '拒绝', icon: '❌', class: 'btn-reject' }
    ],
    5: [], // Hired
    6: [ // Rejected
      { status: 2, label: '重新考虑', icon: '🔄', class: 'btn-reconsider' }
    ]
  }
  return actions[currentStatus] || []
}

const getStatusIcon = (status) => {
  const icons = {
    1: '⏳',
    2: '👁️',
    3: '📧',
    4: '✅',
    5: '🎉',
    6: '❌'
  }
  return icons[status] || '❓'
}

const searchStudents = async () => {
  selectedMajor.value = ''
  await loadStudents()
}

const filterByMajor = async (major) => {
  selectedMajor.value = major
  await loadStudents()
}

const loadStudents = async () => {
  try {
    const params = {}
    if (searchKeyword.value) params.keyword = searchKeyword.value
    if (selectedMajor.value && selectedMajor.value !== '全部') {
      params.major = selectedMajor.value
    }
    const res = await studentApi.search(params)
    students.value = res.data || []
  } catch (err) {
    console.error('搜索学生失败:', err)
    students.value = []
  }
}

const viewStudentResume = (student) => {
  selectedStudent.value = { ...student }
  showResumeModal.value = true
}

const getStatusText = (status) => {
  const statusMap = {
    1: '待处理',
    2: '已查看',
    3: '面试邀请',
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

.company-dashboard {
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
.form-group select,
.form-group textarea {
  padding: 0.75rem;
  border: 2px solid #e2e8f0;
  border-radius: 10px;
  font-size: 1rem;
  transition: all 0.3s;
  font-family: inherit;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.form-group input:disabled {
  background: #f8fafc;
  cursor: not-allowed;
}

.form-actions {
  display: flex;
  gap: 1rem;
  padding-top: 2rem;
  border-top: 2px solid #e2e8f0;
}

.action-bar {
  margin-bottom: 2rem;
}

.btn-add {
  padding: 0.75rem 2rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.btn-add:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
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

.position-list,
.application-list,
.student-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.position-card,
.application-card,
.student-card {
  background: white;
  border-radius: 16px;
  padding: 1.5rem;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  animation-fill-mode: both;
  display: flex;
  flex-direction: column;
}

.position-card:hover,
.application-card:hover,
.student-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.position-header,
.application-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
}

.position-header h3,
.application-header h3 {
  font-size: 1.25rem;
  color: #1e293b;
  margin: 0;
}

.status-badge {
  padding: 0.35rem 0.85rem;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 600;
}

.status-badge.active {
  background: rgba(34, 197, 94, 0.1);
  color: #22c55e;
}

.status-badge.inactive {
  background: rgba(156, 163, 175, 0.1);
  color: #9ca3af;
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

.position-info,
.application-info,
.student-details {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  margin-bottom: 1rem;
}

.position-info p,
.application-info p,
.student-details p {
  margin: 0;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #64748b;
  font-size: 0.95rem;
}

.position-actions,
.application-actions {
  display: flex;
  gap: 0.75rem;
  margin-top: auto;
  align-items: center;
  flex-wrap: nowrap;
}

.btn-edit,
.btn-delete,
.btn-view,
.btn-cancel,
.btn-add,
.btn-primary {
  padding: 0.6rem 1.2rem;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  white-space: nowrap;
  flex-shrink: 0;
}

.status-select {
  padding: 0.5rem 1rem;
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  font-size: 0.9rem;
  cursor: pointer;
  flex-shrink: 0;
  min-width: 120px;
}

.btn-edit,
.btn-view {
  background: rgba(59, 130, 246, 0.1);
  color: #3b82f6;
}

.btn-edit:hover,
.btn-view:hover {
  background: rgba(59, 130, 246, 0.2);
}

.btn-delete {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.btn-delete:hover {
  background: rgba(239, 68, 68, 0.2);
}

.btn-cancel {
  background: rgba(156, 163, 175, 0.1);
  color: #6b7280;
}

.btn-cancel:hover {
  background: rgba(156, 163, 175, 0.2);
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
}

.modal-content {
  background: white;
  border-radius: 20px;
  max-width: 800px;
  width: 90%;
  max-height: 90vh;
  overflow-y: auto;
  position: relative;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  animation-fill-mode: both;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 2rem;
  border-bottom: 2px solid #e2e8f0;
}

.modal-header h2 {
  margin: 0;
  font-size: 1.5rem;
  color: #1e293b;
}

.modal-close {
  width: 40px;
  height: 40px;
  border: none;
  background: rgba(0, 0, 0, 0.1);
  border-radius: 50%;
  font-size: 1.5rem;
  cursor: pointer;
  transition: all 0.3s;
}

.modal-close:hover {
  background: rgba(0, 0, 0, 0.2);
  transform: rotate(90deg);
}

.position-form {
  padding: 2rem;
}

.position-form .form-grid {
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
}

.modal-actions {
  display: flex;
  gap: 1rem;
  padding-top: 2rem;
  border-top: 2px solid #e2e8f0;
  justify-content: flex-end;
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
  color: #4b5563 !important;
  white-space: nowrap;
}

.filter-btn:hover,
.filter-btn.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white !important;
  border-color: #667eea;
}

.student-header {
  display: flex;
  gap: 1rem;
  align-items: center;
  margin-bottom: 1rem;
}

.student-avatar {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 1.5rem;
  font-weight: bold;
}

.student-info h3 {
  margin: 0 0 0.25rem;
  font-size: 1.1rem;
  color: #1e293b;
}

.student-id {
  margin: 0;
  color: #94a3b8;
  font-size: 0.9rem;
}

.status-select {
  padding: 0.5rem 1rem;
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  background: white;
  cursor: pointer;
  transition: all 0.3s;
}

.status-select:hover {
  border-color: #667eea;
}

.status-select:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

/* Resume preview modal styles */
.resume-modal {
  max-width: 800px;
  max-height: 90vh;
}

.resume-content {
  padding: 2rem;
}

.resume-header {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  margin-bottom: 2rem;
  padding-bottom: 2rem;
  border-bottom: 2px solid #e2e8f0;
}

.resume-avatar {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 2rem;
  font-weight: bold;
  flex-shrink: 0;
}

.resume-info h3 {
  margin: 0 0 0.5rem;
  font-size: 1.5rem;
  color: #1e293b;
}

.student-id,
.student-major {
  margin: 0;
  color: #64748b;
  font-size: 1rem;
}

.resume-section {
  margin-bottom: 2rem;
}

.resume-section:last-child {
  margin-bottom: 0;
}

.resume-section h4 {
  margin: 0 0 1rem;
  font-size: 1.1rem;
  color: #1e293b;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.resume-section .icon {
  font-size: 1.2rem;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
}

.info-item {
  display: flex;
  gap: 0.5rem;
}

.info-item .label {
  color: #64748b;
  font-weight: 500;
  min-width: 70px;
}

.info-item .value {
  color: #1e293b;
  font-weight: 600;
}

.resume-file {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  background: #f8fafc;
  border-radius: 10px;
  border: 2px dashed #cbd5e1;
}

.file-icon {
  font-size: 1.5rem;
}

.file-name {
  color: #64748b;
  font-weight: 500;
}

.btn-download {
  margin-left: auto;
  padding: 0.5rem 1rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  text-decoration: none;
  font-weight: 500;
}

.btn-download:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

/* Application management styles */
.status-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 25px;
  flex-wrap: wrap;
  background: white;
  padding: 15px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.status-tab {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 18px;
  border: 2px solid #e2e8f0;
  border-radius: 25px;
  background: white;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
  font-weight: 500;
  color: #64748b;
}

.status-tab:hover {
  border-color: #667eea;
  color: #667eea;
}

.status-tab.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-color: #667eea;
}

.tab-icon {
  font-size: 16px;
}

.tab-count {
  background: rgba(102, 126, 234, 0.2);
  color: #667eea;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 600;
}

.status-tab.active .tab-count {
  background: rgba(255, 255, 255, 0.3);
  color: white;
}

.applicant-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.applicant-avatar {
  width: 55px;
  height: 55px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  font-weight: 700;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.applicant-details {
  flex: 1;
}

.applicant-name {
  margin: 0 0 5px;
  font-size: 18px;
  color: #1e293b;
  display: flex;
  align-items: center;
  gap: 8px;
}

.name-icon {
  font-size: 20px;
}

.position-name {
  margin: 0;
  color: #667eea;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 6px;
}

.status-section {
  text-align: right;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 25px;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
}

.status-icon {
  font-size: 16px;
}

.apply-time {
  margin: 0;
  color: #94a3b8;
  font-size: 13px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 5px;
}

.application-body {
  padding: 15px 0;
  border-top: 1px solid #f1f5f9;
  border-bottom: 1px solid #f1f5f9;
  margin: 15px 0;
}

.info-row {
  display: flex;
  gap: 20px;
  margin-bottom: 10px;
  flex-wrap: wrap;
}

.application-body .info-item {
  color: #64748b;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.resume-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  background: #f8fafc;
  border-radius: 10px;
}

.resume-text {
  color: #64748b;
  font-weight: 500;
}

.btn-download-small {
  margin-left: auto;
  padding: 6px 14px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 13px;
  font-weight: 500;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.btn-download-small:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.status-flow {
  background: #f8fafc;
  padding: 15px;
  border-radius: 12px;
  margin-bottom: 15px;
}

.flow-title {
  font-size: 14px;
  font-weight: 600;
  color: #475569;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.flow-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.flow-btn {
  padding: 10px 18px;
  border: none;
  border-radius: 25px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.flow-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-viewed {
  background: rgba(59, 130, 246, 0.1);
  color: #3b82f6;
}

.btn-viewed:hover:not(:disabled) {
  background: #3b82f6;
  color: white;
}

.btn-interview {
  background: rgba(168, 85, 247, 0.1);
  color: #a855f7;
}

.btn-interview:hover:not(:disabled) {
  background: #a855f7;
  color: white;
}

.btn-confirm {
  background: rgba(34, 197, 94, 0.1);
  color: #22c55e;
}

.btn-confirm:hover:not(:disabled) {
  background: #22c55e;
  color: white;
}

.btn-hire {
  background: rgba(16, 185, 129, 0.1);
  color: #10b981;
}

.btn-hire:hover:not(:disabled) {
  background: #10b981;
  color: white;
}

.btn-reject {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.btn-reject:hover:not(:disabled) {
  background: #ef4444;
  color: white;
}

.btn-reconsider {
  background: rgba(245, 158, 11, 0.1);
  color: #f59e0b;
}

.btn-reconsider:hover:not(:disabled) {
  background: #f59e0b;
  color: white;
}

.application-footer {
  padding-top: 10px;
}

.btn-view-resume {
  width: 100%;
  padding: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 15px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.btn-view-resume:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.hover-lift {
  transition: transform 0.3s, box-shadow 0.3s;
}

.hover-lift:hover {
  transform: translateY(-4px);
}
</style>
