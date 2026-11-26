<template>
  <div class="teacher-dashboard">
    <!-- Top Navigation Bar -->
    <header class="header">
      <div class="container">
        <div class="logo">
          <span class="logo-icon">👨‍🏫</span>
          毕业生就业管理系统
        </div>
        <div class="user-info">
          <router-link to="/" class="btn-home">
            <span class="icon">🏠</span>
            返回首页
          </router-link>
          <div class="user-avatar">
            <span>{{ userInfo.name ? userInfo.name.charAt(0) : 'T' }}</span>
          </div>
          <div class="user-details">
            <span class="user-name">{{ userInfo.name || '教师' }}</span>
            <span class="user-role">就业指导教师</span>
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
        <!-- Student Employment Tracking -->
        <div v-if="currentTab === 'students'" class="tab-content animate-fade-in">
          <div class="page-header">
            <h1>
              <span class="page-icon">👥</span>
              学生就业追踪
            </h1>
            <p>跟踪所负责班级学生的就业情况</p>
          </div>

          <!-- Filter Bar -->
          <div class="filter-section">
            <div class="filter-row">
              <select v-model="filterClass" @change="loadStudents" class="filter-select">
                <option value="">全部班级</option>
                <option v-for="c in classList" :key="c.id" :value="c.name">{{ c.name }}</option>
              </select>
              <select v-model="filterStatus" @change="loadStudents" class="filter-select">
                <option value="">全部状态</option>
                <option value="1">未就业</option>
                <option value="2">已就业</option>
                <option value="3">考研</option>
                <option value="4">其他</option>
              </select>
              <div class="search-box">
                <span class="search-icon">🔍</span>
                <input v-model="searchKeyword" placeholder="搜索学生姓名或学号" @keyup.enter="searchStudents" />
              </div>
            </div>
          </div>

          <!-- Student Table -->
          <div class="data-table-container">
            <table class="data-table">
              <thead>
                <tr>
                  <th><input type="checkbox" v-model="selectAll" @change="toggleSelectAll"></th>
                  <th>学号</th>
                  <th>姓名</th>
                  <th>专业</th>
                  <th>班级</th>
                  <th>就业状态</th>
                  <th>投递次数</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="student in filteredStudents" :key="student.id">
                  <td><input type="checkbox" v-model="selectedStudents" :value="student.id"></td>
                  <td>{{ student.student_id }}</td>
                  <td>{{ student.name }}</td>
                  <td>{{ student.major }}</td>
                  <td>{{ student.class }}</td>
                  <td>
                    <span class="status-badge" :class="getStatusClass(student.status)">
                      {{ getStatusText(student.status) }}
                    </span>
                  </td>
                  <td>{{ student.application_count || 0 }}</td>
                  <td>
                    <div class="action-btns">
                      <button @click="viewStudentDetail(student)" class="btn-action btn-view">
                        <span class="icon">👁️</span> 查看
                      </button>
                      <button @click="showAddGuidance(student)" class="btn-action btn-guide">
                        <span class="icon">💬</span> 指导
                      </button>
                      <button @click="recordEmployment(student)" class="btn-action btn-record">
                        <span class="icon">📝</span> 记录
                      </button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <div v-if="selectedStudents.length > 0" class="batch-actions">
            <span>已选择 {{ selectedStudents.length }} 名学生</span>
            <button @click="batchAddGuidance" class="btn-batch">
              <span class="icon">📋</span> 批量添加指导
            </button>
          </div>
        </div>

        <!-- Student Guidance Notes -->
        <div v-if="currentTab === 'guidance-notes'" class="tab-content animate-fade-in">
          <div class="page-header">
            <h1>
              <span class="page-icon">📝</span>
              就业指导批注
            </h1>
            <p>对就业困难学生进行定向指导与批注</p>
          </div>

          <div v-if="guidanceNotes.length === 0" class="empty-state">
            <div class="empty-icon">📭</div>
            <h3>暂无指导记录</h3>
            <p>点击学生列表中的"指导"按钮添加指导批注</p>
          </div>

          <div v-else class="guidance-list">
            <div v-for="note in guidanceNotes" :key="note.id" class="guidance-card hover-lift">
              <div class="guidance-header">
                <div class="student-info">
                  <div class="student-avatar">{{ note.student_name ? note.student_name.charAt(0) : 'S' }}</div>
                  <div>
                    <h3>{{ note.student_name }}</h3>
                    <span class="guidance-type-tag">{{ note.guidance_type }}</span>
                  </div>
                </div>
                <span class="follow-status" :class="getFollowClass(note.follow_up_status)">
                  {{ getFollowText(note.follow_up_status) }}
                </span>
              </div>
              <p class="guidance-content">{{ note.content }}</p>
              <div class="guidance-meta">
                <span class="meta-item">
                  <span class="icon">📅</span>
                  {{ formatTime(note.create_time) }}
                </span>
                <span v-if="note.next_follow_time" class="meta-item">
                  <span class="icon">🔔</span>
                  下次跟进: {{ formatTime(note.next_follow_time) }}
                </span>
              </div>
              <div class="guidance-actions">
                <select v-model="note.follow_up_status" @change="updateGuidanceStatus(note)" class="status-select">
                  <option :value="0">待跟进</option>
                  <option :value="1">进行中</option>
                  <option :value="2">已完成</option>
                </select>
                <button class="btn-edit" @click="editGuidanceNote(note)">
                  <span class="icon">✏️</span> 编辑
                </button>
                <button class="btn-delete" @click="deleteGuidanceNote(note.id)">
                  <span class="icon">🗑️</span> 删除
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- Guidance Articles Publishing -->
        <div v-if="currentTab === 'guidance'" class="tab-content animate-fade-in">
          <div class="page-header">
            <h1>
              <span class="page-icon">📚</span>
              就业指导文章
            </h1>
            <p>发布就业指导相关文章</p>
          </div>

          <button class="add-btn hover-lift" @click="showGuidanceForm = true">
            <span class="icon">➕</span> 发布指导文章
          </button>

          <div v-if="guidanceArticles.length === 0" class="empty-state">
            <div class="empty-icon">📄</div>
            <h3>暂无指导文章</h3>
            <p>点击上方按钮发布第一篇文章</p>
          </div>

          <div v-else class="article-grid">
            <div v-for="guide in guidanceArticles" :key="guide.id" class="article-card hover-lift">
              <div class="article-cover">
                <img v-if="guide.cover_image" :src="guide.cover_image" :alt="guide.title" />
                <div v-else class="placeholder-cover">
                  <span class="placeholder-icon">📚</span>
                </div>
                <span class="category-tag">{{ guide.category || '就业指导' }}</span>
              </div>
              <div class="article-content">
                <h3>{{ guide.title }}</h3>
                <p class="article-summary">{{ guide.summary || '暂无简介' }}</p>
                <div class="article-meta">
                  <span class="meta-item">
                    <span class="icon">👁️</span>
                    {{ guide.view_count || 0 }} 阅读
                  </span>
                  <span class="meta-item">
                    <span class="icon">📅</span>
                    {{ formatTime(guide.create_time) }}
                  </span>
                </div>
                <div class="article-actions">
                  <button @click="editArticle(guide)" class="btn-edit">
                    <span class="icon">✏️</span> 编辑
                  </button>
                  <button @click="deleteArticle(guide.id)" class="btn-delete">
                    <span class="icon">🗑️</span> 删除
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Employment Reports -->
        <div v-if="currentTab === 'reports'" class="tab-content animate-fade-in">
          <div class="page-header">
            <h1>
              <span class="page-icon">📊</span>
              就业报表
            </h1>
            <p>所负责班级的就业统计</p>
          </div>

          <div class="stats-grid">
            <div class="stat-card hover-lift animate-pop-in" style="animation-delay: 0.1s">
              <span class="stat-icon">👥</span>
              <div class="stat-number">{{ reports.totalStudents }}</div>
              <div class="stat-label">负责学生总数</div>
            </div>
            <div class="stat-card hover-lift animate-pop-in" style="animation-delay: 0.2s">
              <span class="stat-icon">✅</span>
              <div class="stat-number">{{ reports.employed }}</div>
              <div class="stat-label">已就业</div>
            </div>
            <div class="stat-card hover-lift animate-pop-in" style="animation-delay: 0.3s">
              <span class="stat-icon">🔍</span>
              <div class="stat-number">{{ reports.seeking }}</div>
              <div class="stat-label">求职中</div>
            </div>
            <div class="stat-card hover-lift animate-pop-in" style="animation-delay: 0.4s">
              <span class="stat-icon">📈</span>
              <div class="stat-number">{{ reports.rate }}%</div>
              <div class="stat-label">就业率</div>
            </div>
          </div>

          <div class="chart-section">
            <h3>就业状态分布</h3>
            <div class="chart-placeholder">
              <div class="chart-bar" v-for="(item, index) in statusDistribution" :key="index">
                <div class="bar-label">{{ item.label }}</div>
                <div class="bar-container">
                  <div class="bar-fill" :style="{ width: item.percent + '%' }"></div>
                </div>
                <div class="bar-value">{{ item.count }}人 ({{ item.percent }}%)</div>
              </div>
            </div>
          </div>
        </div>

        <!-- Student Message Management -->
        <div v-if="currentTab === 'messages'" class="tab-content animate-fade-in">
          <div class="page-header">
            <h1>
              <span class="page-icon">💬</span>
              留言咨询
            </h1>
            <p>回复学生的留言咨询</p>
          </div>

          <div v-if="messages.length === 0" class="empty-state">
            <div class="empty-icon">📭</div>
            <h3>暂无留言</h3>
            <p>等待学生提交咨询</p>
          </div>

          <div v-else class="message-list">
            <div v-for="msg in messages" :key="msg.id" class="message-card hover-lift">
              <div class="message-header">
                <div class="user-info">
                  <div class="user-avatar">{{ msg.student_name ? msg.student_name.charAt(0) : 'S' }}</div>
                  <div>
                    <h4>{{ msg.student_name }}</h4>
                    <span class="msg-time">{{ formatTime(msg.create_time) }}</span>
                  </div>
                </div>
                <span class="reply-status" :class="{ replied: msg.reply }">
                  {{ msg.reply ? '已回复' : '待回复' }}
                </span>
              </div>
              <div class="message-content">
                <p>{{ msg.content }}</p>
              </div>
              <div v-if="msg.reply" class="reply-section">
                <div class="reply-label">回复：</div>
                <p>{{ msg.reply }}</p>
              </div>
              <div v-else class="reply-form">
                <textarea v-model="msg.replyText" placeholder="输入回复内容..."></textarea>
                <button @click="replyMessage(msg)" class="btn-reply">
                  <span class="icon">📤</span> 发送回复
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- Profile Settings -->
        <div v-if="currentTab === 'settings'" class="tab-content animate-fade-in">
          <div class="page-header">
            <h1>
              <span class="page-icon">⚙️</span>
              个人设置
            </h1>
            <p>管理您的个人信息和账户设置</p>
          </div>

          <div class="settings-card">
            <div class="form-section">
              <h3>基本信息</h3>
              <div class="form-grid">
                <div class="form-group">
                  <label>姓名</label>
                  <input v-model="profile.name" type="text" />
                </div>
                <div class="form-group">
                  <label>工号</label>
                  <input v-model="profile.teacher_id" type="text" disabled />
                </div>
                <div class="form-group">
                  <label>所属院系</label>
                  <input v-model="profile.department" type="text" />
                </div>
                <div class="form-group">
                  <label>职称</label>
                  <input v-model="profile.title" type="text" />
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
              </div>
            </div>
            <div class="form-actions">
              <button @click="updateProfile" class="btn-save hover-lift">
                <span class="icon">💾</span> 保存修改
              </button>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- Add Guidance Modal -->
    <div v-if="showGuidanceModal" class="modal-overlay" @click="showGuidanceModal = false">
      <div class="modal-content animate-scale-in" @click.stop>
        <div class="modal-header">
          <h3>{{ isBatchMode ? '📋 批量添加指导' : '💬 添加指导批注' }}</h3>
          <button class="modal-close" @click="showGuidanceModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>指导类型</label>
            <select v-model="guidanceForm.guidance_type" class="form-control">
              <option value="就业指导">就业指导</option>
              <option value="简历修改">简历修改</option>
              <option value="面试技巧">面试技巧</option>
              <option value="心理咨询">心理咨询</option>
              <option value="职业规划">职业规划</option>
            </select>
          </div>
          <div class="form-group">
            <label>指导内容</label>
            <textarea v-model="guidanceForm.content" rows="4" placeholder="输入指导内容..." class="form-control"></textarea>
          </div>
          <div class="form-group">
            <label>跟进状态</label>
            <select v-model="guidanceForm.follow_up_status" class="form-control">
              <option :value="0">待跟进</option>
              <option :value="1">进行中</option>
            </select>
          </div>
          <div class="form-group">
            <label>下次跟进时间</label>
            <input v-model="guidanceForm.next_follow_time" type="date" class="form-control" />
          </div>
        </div>
        <div class="modal-footer">
          <button @click="showGuidanceModal = false" class="btn-cancel">取消</button>
          <button @click="submitGuidance" class="btn-submit">确认提交</button>
        </div>
      </div>
    </div>

    <!-- Publish Article Modal -->
    <div v-if="showGuidanceForm" class="modal-overlay" @click="showGuidanceForm = false">
      <div class="modal-content large animate-scale-in" @click.stop>
        <div class="modal-header">
          <h3>📚 发布指导文章</h3>
          <button class="modal-close" @click="showGuidanceForm = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>文章标题</label>
            <input v-model="articleForm.title" type="text" placeholder="输入文章标题" class="form-control" />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>分类</label>
              <select v-model="articleForm.category" class="form-control">
                <option value="求职技巧">求职技巧</option>
                <option value="简历指导">简历指导</option>
                <option value="面试技巧">面试技巧</option>
                <option value="职业规划">职业规划</option>
                <option value="职场适应">职场适应</option>
              </select>
            </div>
            <div class="form-group">
              <label>封面图片URL</label>
              <input v-model="articleForm.cover_image" type="text" placeholder="https://example.com/image.jpg" class="form-control" />
            </div>
          </div>
          <div class="form-group">
            <label>文章摘要</label>
            <textarea v-model="articleForm.summary" rows="2" placeholder="输入文章摘要" class="form-control"></textarea>
          </div>
          <div class="form-group">
            <label>文章内容</label>
            <textarea v-model="articleForm.content" rows="8" placeholder="输入文章内容" class="form-control"></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="showGuidanceForm = false" class="btn-cancel">取消</button>
          <button @click="submitArticle" class="btn-submit">发布文章</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { teacherApi, studentApi, guidanceApi, messageApi, employmentRecordApi } from '../api'

const router = useRouter()

const userInfo = ref({})
const currentTab = ref('students')
const tabs = [
  { key: 'students', label: '学生追踪', icon: '👥' },
  { key: 'guidance-notes', label: '指导批注', icon: '📝' },
  { key: 'guidance', label: '指导文章', icon: '📚' },
  { key: 'reports', label: '就业报表', icon: '📊' },
  { key: 'messages', label: '留言咨询', icon: '💬' },
  { key: 'settings', label: '个人设置', icon: '⚙️' }
]

const students = ref([])
const classList = ref([])
const guidanceNotes = ref([])
const guidanceArticles = ref([])
const messages = ref([])
const filterClass = ref('')
const filterStatus = ref('')
const searchKeyword = ref('')
const selectedStudents = ref([])
const selectAll = ref(false)
const showGuidanceModal = ref(false)
const showGuidanceForm = ref(false)
const isBatchMode = ref(false)
const profile = ref({})

const guidanceForm = ref({
  guidance_type: '就业指导',
  content: '',
  follow_up_status: 0,
  next_follow_time: ''
})

const articleForm = ref({
  title: '',
  category: '求职技巧',
  summary: '',
  content: '',
  cover_image: ''
})

const reports = ref({
  totalStudents: 0,
  employed: 0,
  seeking: 0,
  rate: 0
})

const filteredStudents = computed(() => {
  let result = students.value
  if (filterClass.value) {
    result = result.filter(s => s.class === filterClass.value)
  }
  if (filterStatus.value) {
    result = result.filter(s => String(s.status) === filterStatus.value)
  }
  if (searchKeyword.value) {
    const kw = searchKeyword.value.toLowerCase()
    result = result.filter(s =>
      (s.name && s.name.toLowerCase().includes(kw)) ||
      (s.student_id && s.student_id.toLowerCase().includes(kw))
    )
  }
  return result
})

const statusDistribution = computed(() => {
  const total = students.value.length || 1
  const employed = students.value.filter(s => s.status === 2).length
  const seeking = students.value.filter(s => s.status === 1).length
  const graduate = students.value.filter(s => s.status === 3).length
  const other = students.value.filter(s => s.status === 4).length

  return [
    { label: '已就业', count: employed, percent: Math.round(employed / total * 100) },
    { label: '求职中', count: seeking, percent: Math.round(seeking / total * 100) },
    { label: '考研', count: graduate, percent: Math.round(graduate / total * 100) },
    { label: '其他', count: other, percent: Math.round(other / total * 100) }
  ]
})

onMounted(() => {
  loadUserInfo()
  loadStudents()
  loadGuidanceNotes()
  loadGuidanceArticles()
  loadMessages()
  loadReports()
  loadProfile()
})

const loadUserInfo = () => {
  const user = localStorage.getItem('userInfo')
  if (user) {
    userInfo.value = JSON.parse(user)
  }
}

const loadStudents = async () => {
  try {
    const res = await studentApi.getAll()
    if (res.success && res.data) {
      students.value = res.data
      // Extract unique class list from student records
      const classes = [...new Set(res.data.map(s => s.class).filter(Boolean))]
      classList.value = classes.map((c, i) => ({ id: i + 1, name: c }))
    }
  } catch (err) {
    console.error('加载学生失败:', err)
  }
}

const loadGuidanceNotes = async () => {
  try {
    const res = await teacherApi.getGuidanceNotes()
    if (res.success && res.data) {
      guidanceNotes.value = res.data
    }
  } catch (err) {
    console.error('加载指导批注失败:', err)
  }
}

const loadGuidanceArticles = async () => {
  try {
    const res = await guidanceApi.getAll()
    if (res.success && res.data) {
      guidanceArticles.value = res.data.filter(g => g.teacher_id === userInfo.value.id)
    }
  } catch (err) {
    console.error('加载指导文章失败:', err)
  }
}

const loadMessages = async () => {
  try {
    const res = await messageApi.getAll()
    if (res.success && res.data) {
      messages.value = res.data
    }
  } catch (err) {
    console.error('加载留言失败:', err)
  }
}

const loadReports = async () => {
  try {
    const res = await teacherApi.getReports()
    if (res.success && res.data) {
      reports.value = res.data
    } else {
      // Fallback local cohort summary calculation
      const total = students.value.length
      const employed = students.value.filter(s => s.status === 2).length
      const seeking = students.value.filter(s => s.status === 1).length
      reports.value = {
        totalStudents: total,
        employed,
        seeking,
        rate: total > 0 ? Math.round(employed / total * 100) : 0
      }
    }
  } catch (err) {
    console.error('加载报表失败:', err)
  }
}

const loadProfile = async () => {
  try {
    profile.value = { ...userInfo.value }
  } catch (err) {
    console.error('加载个人信息失败:', err)
  }
}

const switchTab = (key) => {
  currentTab.value = key
}

const searchStudents = () => {
  // Filtering is handled via computed property
}

const toggleSelectAll = () => {
  if (selectAll.value) {
    selectedStudents.value = filteredStudents.value.map(s => s.id)
  } else {
    selectedStudents.value = []
  }
}

const viewStudentDetail = (student) => {
  alert(`查看学生详情: ${student.name}\n学号: ${student.student_id}\n专业: ${student.major}\n班级: ${student.class}\n投递次数: ${student.application_count || 0}`)
}

const showAddGuidance = (student) => {
  isBatchMode.value = false
  guidanceForm.value = {
    student_id: student.id,
    student_name: student.name,
    guidance_type: '就业指导',
    content: '',
    follow_up_status: 0,
    next_follow_time: ''
  }
  showGuidanceModal.value = true
}

const batchAddGuidance = () => {
  isBatchMode.value = true
  guidanceForm.value = {
    student_ids: selectedStudents.value,
    guidance_type: '就业指导',
    content: '',
    follow_up_status: 0,
    next_follow_time: ''
  }
  showGuidanceModal.value = true
}

const submitGuidance = async () => {
  try {
    if (isBatchMode.value) {
      await teacherApi.batchAddGuidance(guidanceForm.value)
      alert('批量添加指导成功！')
    } else {
      await teacherApi.addGuidanceNote(guidanceForm.value)
      alert('添加指导成功！')
    }
    showGuidanceModal.value = false
    loadGuidanceNotes()
  } catch (err) {
    alert('添加失败：' + (err.response?.data?.message || err.message))
  }
}

const recordEmployment = async (student) => {
  const company = prompt('请输入就业公司名称：')
  if (!company) return
  try {
    await employmentRecordApi.create({
      student_id: student.id,
      student_name: student.name,
      company_id: 1,
      company_name: company.trim(),
      position_id: 1,
      position_name: '校招录用岗位',
      teacher_id: userInfo.value.id,
      teacher_name: userInfo.value.name,
      remarks: '由教师端登记就业去向'
    })
    alert(`已记录 ${student.name} 就业于 ${company.trim()}`)
    await loadStudents()
    await loadReports()
  } catch (err) {
    alert('登记失败：' + (err.response?.data?.message || err.message))
  }
}

const updateGuidanceStatus = async (note) => {
  try {
    await teacherApi.updateGuidanceNote(note.id, { follow_up_status: note.follow_up_status })
    alert('状态更新成功！')
  } catch (err) {
    alert('更新失败：' + (err.response?.data?.message || err.message))
  }
}

const editGuidanceNote = (note) => {
  guidanceForm.value = { ...note }
  showGuidanceModal.value = true
}

const deleteGuidanceNote = async (id) => {
  if (confirm('确定删除此指导记录吗？')) {
    try {
      await teacherApi.deleteGuidanceNote(id)
      alert('删除成功！')
      loadGuidanceNotes()
    } catch (err) {
      alert('删除失败：' + (err.response?.data?.message || err.message))
    }
  }
}

const submitArticle = async () => {
  try {
    const data = {
      ...articleForm.value,
      teacher_id: userInfo.value.id,
      teacher_name: userInfo.value.name
    }
    await guidanceApi.create(data)
    alert('发布成功！')
    showGuidanceForm.value = false
    articleForm.value = {
      title: '',
      category: '求职技巧',
      summary: '',
      content: '',
      cover_image: ''
    }
    loadGuidanceArticles()
  } catch (err) {
    alert('发布失败：' + (err.response?.data?.message || err.message))
  }
}

const editArticle = (article) => {
  articleForm.value = { ...article }
  showGuidanceForm.value = true
}

const deleteArticle = async (id) => {
  if (confirm('确定删除此文章吗？')) {
    try {
      await guidanceApi.delete(id)
      alert('删除成功！')
      loadGuidanceArticles()
    } catch (err) {
      alert('删除失败：' + (err.response?.data?.message || err.message))
    }
  }
}

const replyMessage = async (msg) => {
  if (!msg.replyText) {
    alert('请输入回复内容')
    return
  }
  try {
    await messageApi.reply(msg.id, { reply: msg.replyText })
    alert('回复成功！')
    loadMessages()
  } catch (err) {
    alert('回复失败：' + (err.response?.data?.message || err.message))
  }
}

const updateProfile = async () => {
  try {
    await teacherApi.updateProfile(userInfo.value.id, profile.value)
    localStorage.setItem('userInfo', JSON.stringify({ ...userInfo.value, ...profile.value }))
    alert('保存成功！')
  } catch (err) {
    alert('保存失败：' + (err.response?.data?.message || err.message))
  }
}

const getStatusClass = (status) => {
  const classes = {
    1: 'status-seeking',
    2: 'status-employed',
    3: 'status-graduate',
    4: 'status-other'
  }
  return classes[status] || ''
}

const getStatusText = (status) => {
  const texts = {
    1: '求职中',
    2: '已就业',
    3: '考研',
    4: '其他'
  }
  return texts[status] || '未知'
}

const getFollowClass = (status) => {
  const classes = {
    0: 'status-pending',
    1: 'status-progress',
    2: 'status-completed'
  }
  return classes[status] || ''
}

const getFollowText = (status) => {
  const texts = {
    0: '待跟进',
    1: '进行中',
    2: '已完成'
  }
  return texts[status] || '未知'
}

const formatTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleDateString('zh-CN')
}

const logout = () => {
  localStorage.removeItem('userInfo')
  localStorage.removeItem('userType')
  localStorage.removeItem('token')
  router.push('/')
}
</script>

<style scoped>
@import '../assets/modern.css';

.teacher-dashboard {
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

/* Filter bar */
.filter-section {
  background: white;
  padding: 1.5rem;
  border-radius: 16px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  margin-bottom: 2rem;
}

.filter-row {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
  align-items: center;
}

.filter-select {
  padding: 0.75rem 1rem;
  border: 2px solid #e2e8f0;
  border-radius: 10px;
  font-size: 0.9rem;
  cursor: pointer;
  min-width: 140px;
  background: white;
}

.filter-select:focus {
  outline: none;
  border-color: #667eea;
}

.search-box {
  flex: 1;
  position: relative;
  min-width: 250px;
  display: flex;
  align-items: center;
  background: white;
  border: 2px solid #e2e8f0;
  border-radius: 50px;
  padding: 0 1rem;
}

.search-icon {
  font-size: 1.2rem;
  margin-right: 0.5rem;
}

.search-box input {
  flex: 1;
  border: none;
  font-size: 1rem;
  padding: 0.75rem 0.5rem;
}

.search-box input:focus {
  outline: none;
}

/* Data table */
.data-table-container {
  background: white;
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: 1rem 1.25rem;
  text-align: left;
  border-bottom: 1px solid #f1f5f9;
}

.data-table th {
  background: #f8fafc;
  font-weight: 600;
  color: #475569;
  font-size: 0.9rem;
}

.data-table tr:hover {
  background: #f8fafc;
}

.data-table tr:last-child td {
  border-bottom: none;
}

.status-badge {
  padding: 0.35rem 0.85rem;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 600;
}

.status-seeking { background: rgba(245, 158, 11, 0.1); color: #f59e0b; }
.status-employed { background: rgba(34, 197, 94, 0.1); color: #22c55e; }
.status-graduate { background: rgba(59, 130, 246, 0.1); color: #3b82f6; }
.status-other { background: rgba(168, 85, 247, 0.1); color: #a855f7; }

.action-btns {
  display: flex;
  gap: 0.5rem;
}

.btn-action {
  padding: 0.5rem 0.75rem;
  border: none;
  border-radius: 8px;
  font-size: 0.85rem;
  cursor: pointer;
  transition: all 0.3s;
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
}

.btn-view { background: rgba(59, 130, 246, 0.1); color: #3b82f6; }
.btn-guide { background: rgba(245, 158, 11, 0.1); color: #f59e0b; }
.btn-record { background: rgba(34, 197, 94, 0.1); color: #22c55e; }

.btn-action:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.batch-actions {
  margin-top: 1.5rem;
  padding: 1rem 1.5rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: white;
}

.btn-batch {
  background: rgba(255, 255, 255, 0.2);
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 20px;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  transition: all 0.3s;
}

.btn-batch:hover {
  background: rgba(255, 255, 255, 0.3);
}

/* Empty state */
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

/* Guidance notes list */
.guidance-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.guidance-card {
  background: white;
  border-radius: 16px;
  padding: 1.5rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
}

.guidance-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.12);
}

.guidance-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.student-info {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.student-avatar {
  width: 45px;
  height: 45px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 700;
  font-size: 1.1rem;
}

.student-info h3 {
  margin: 0;
  font-size: 1rem;
  color: #1e293b;
}

.guidance-type-tag {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  background: rgba(102, 126, 234, 0.1);
  border-radius: 12px;
  font-size: 0.8rem;
  color: #667eea;
  margin-top: 0.25rem;
}

.follow-status {
  padding: 0.35rem 0.85rem;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 600;
}

.status-pending { background: rgba(245, 158, 11, 0.1); color: #f59e0b; }
.status-progress { background: rgba(59, 130, 246, 0.1); color: #3b82f6; }
.status-completed { background: rgba(34, 197, 94, 0.1); color: #22c55e; }

.guidance-content {
  color: #475569;
  line-height: 1.6;
  margin: 0 0 1rem;
}

.guidance-meta {
  display: flex;
  gap: 1.5rem;
  margin-bottom: 1rem;
}

.meta-item {
  color: #94a3b8;
  font-size: 0.85rem;
  display: flex;
  align-items: center;
  gap: 0.3rem;
}

.guidance-actions {
  display: flex;
  gap: 0.5rem;
}

.status-select {
  padding: 0.5rem 1rem;
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  font-size: 0.85rem;
  background: white;
}

.btn-edit, .btn-delete {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 8px;
  font-size: 0.85rem;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
  transition: all 0.3s;
}

.btn-edit { background: rgba(59, 130, 246, 0.1); color: #3b82f6; }
.btn-edit:hover { background: rgba(59, 130, 246, 0.2); }
.btn-delete { background: rgba(239, 68, 68, 0.1); color: #ef4444; }
.btn-delete:hover { background: rgba(239, 68, 68, 0.2); }

/* Add button */
.add-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 25px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  margin-bottom: 1.5rem;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  transition: all 0.3s;
}

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

/* Articles grid */
.article-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 1.5rem;
}

.article-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
}

.article-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.article-cover {
  height: 150px;
  position: relative;
  overflow: hidden;
}

.article-cover img {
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
  font-size: 3rem;
}

.category-tag {
  position: absolute;
  top: 0.75rem;
  left: 0.75rem;
  padding: 0.3rem 0.75rem;
  background: rgba(0, 0, 0, 0.5);
  color: white;
  border-radius: 12px;
  font-size: 0.8rem;
}

.article-content {
  padding: 1rem;
}

.article-content h3 {
  margin: 0 0 0.5rem;
  font-size: 1rem;
  color: #1e293b;
}

.article-summary {
  color: #64748b;
  font-size: 0.85rem;
  margin: 0 0 0.75rem;
  line-height: 1.5;
}

.article-meta {
  display: flex;
  gap: 1rem;
  margin-bottom: 0.75rem;
}

.article-actions {
  display: flex;
  gap: 0.5rem;
}

/* Stat cards */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.stat-card {
  background: white;
  border-radius: 16px;
  padding: 1.5rem;
  text-align: center;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.12);
}

.stat-icon {
  font-size: 2.5rem;
  display: block;
  margin-bottom: 0.75rem;
}

.stat-number {
  font-size: 2rem;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 0.25rem;
}

.stat-label {
  color: #64748b;
  font-size: 0.9rem;
}

/* Charts section */
.chart-section {
  background: white;
  border-radius: 16px;
  padding: 1.5rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.chart-section h3 {
  margin: 0 0 1.5rem;
  color: #1e293b;
  font-size: 1.1rem;
}

.chart-bar {
  display: flex;
  align-items: center;
  margin-bottom: 1rem;
}

.bar-label {
  width: 80px;
  font-size: 0.9rem;
  color: #64748b;
}

.bar-container {
  flex: 1;
  height: 20px;
  background: #f1f5f9;
  border-radius: 10px;
  overflow: hidden;
  margin: 0 1rem;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 10px;
  transition: width 0.5s ease;
}

.bar-value {
  width: 100px;
  font-size: 0.85rem;
  color: #64748b;
}

/* Messages list */
.message-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.message-card {
  background: white;
  border-radius: 16px;
  padding: 1.5rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
}

.message-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.12);
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.reply-status {
  padding: 0.35rem 0.85rem;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 600;
  background: rgba(245, 158, 11, 0.1);
  color: #f59e0b;
}

.reply-status.replied {
  background: rgba(34, 197, 94, 0.1);
  color: #22c55e;
}

.msg-time {
  font-size: 0.85rem;
  color: #94a3b8;
}

.message-content p {
  margin: 0;
  color: #475569;
  line-height: 1.6;
}

.reply-section {
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid #f1f5f9;
}

.reply-label {
  font-size: 0.85rem;
  color: #667eea;
  margin-bottom: 0.5rem;
}

.reply-section p {
  margin: 0;
  color: #64748b;
}

.reply-form {
  margin-top: 1rem;
}

.reply-form textarea {
  width: 100%;
  padding: 0.75rem;
  border: 2px solid #e2e8f0;
  border-radius: 10px;
  resize: vertical;
  margin-bottom: 0.75rem;
  font-size: 0.9rem;
}

.reply-form textarea:focus {
  outline: none;
  border-color: #667eea;
}

.btn-reply {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 20px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s;
}

.btn-reply:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

/* Settings panel */
.settings-card {
  background: white;
  border-radius: 20px;
  padding: 2rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.form-section {
  margin-bottom: 2rem;
}

.form-section h3 {
  margin: 0 0 1rem;
  color: #1e293b;
  font-size: 1.1rem;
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
  gap: 0.5rem;
}

.form-group label {
  font-size: 0.9rem;
  color: #475569;
  font-weight: 600;
}

.form-control {
  padding: 0.75rem;
  border: 2px solid #e2e8f0;
  border-radius: 10px;
  font-size: 1rem;
  transition: all 0.3s;
}

.form-control:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.form-actions {
  margin-top: 1.5rem;
  padding-top: 1.5rem;
  border-top: 2px solid #e2e8f0;
}

.btn-save {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  padding: 0.75rem 2rem;
  border-radius: 10px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  transition: all 0.3s;
}

.btn-save:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
}

/* Modal */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 20px;
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-content.large {
  max-width: 700px;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid #f1f5f9;
}

.modal-header h3 {
  margin: 0;
  font-size: 1.25rem;
  color: #1e293b;
}

.modal-close {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #94a3b8;
  transition: all 0.3s;
}

.modal-close:hover {
  color: #64748b;
}

.modal-body {
  padding: 1.5rem;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  padding: 1.5rem;
  border-top: 1px solid #f1f5f9;
}

.btn-cancel {
  padding: 0.75rem 1.5rem;
  border: 2px solid #e2e8f0;
  background: white;
  border-radius: 10px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s;
}

.btn-cancel:hover {
  border-color: #64748b;
}

.btn-submit {
  padding: 0.75rem 1.5rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s;
}

.btn-submit:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.hover-lift {
  transition: transform 0.3s, box-shadow 0.3s;
}

.hover-lift:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

/* Animations */
.animate-slide-left {
  animation: slideLeft 0.3s ease-out both;
}

@keyframes slideLeft {
  from { opacity: 0; transform: translateX(-20px); }
  to { opacity: 1; transform: translateX(0); }
}

.animate-fade-in {
  animation: fadeIn 0.3s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.animate-pop-in {
  animation: popIn 0.5s ease-out both;
}

@keyframes popIn {
  0% { opacity: 0; transform: scale(0.8); }
  70% { transform: scale(1.05); }
  100% { opacity: 1; transform: scale(1); }
}

.icon {
  font-size: 1rem;
}

@media (max-width: 768px) {
  .main-content {
    flex-direction: column;
  }
  
  .sidebar {
    width: 100%;
    padding: 1rem;
  }
  
  .nav-menu {
    flex-direction: row;
    flex-wrap: wrap;
    gap: 0.5rem;
  }
  
  .nav-item {
    padding: 0.75rem 1rem;
    border-radius: 20px;
  }
  
  .nav-item.active {
    border-radius: 20px;
  }
  
  .content-area {
    padding: 1rem;
  }
  
  .form-grid, .form-row {
    grid-template-columns: 1fr;
  }
  
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .filter-row {
    flex-direction: column;
  }
  
  .search-box {
    min-width: 100%;
  }
}
</style>
