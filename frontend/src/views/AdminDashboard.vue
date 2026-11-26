<template>
  <div class="admin-dashboard">
    <!-- Top Navigation Bar -->
    <header class="header">
      <div class="container">
        <div class="logo">
          <span class="logo-icon">🛡️</span>
          毕业生就业管理系统
        </div>
        <div class="user-info">
          <router-link to="/" class="btn-home">
            <span class="icon">🏠</span>
            返回首页
          </router-link>
          <div class="user-avatar">
            <span>{{ userInfo.name ? userInfo.name.charAt(0) : 'A' }}</span>
          </div>
          <div class="user-details">
            <span class="user-name">{{ userInfo.name || '管理员' }}</span>
            <span class="user-role">系统管理员</span>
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
        <!-- Company Qualification Audit -->
        <div v-if="currentTab === 'audit'" class="tab-content animate-fade-in">
          <div class="page-header">
            <h1>
              <span class="page-icon">✅</span>
              企业资质审核
            </h1>
            <p>审核企业注册资质，确保平台企业质量</p>
          </div>

          <div v-if="pendingCompanies.length === 0" class="empty-state">
            <div class="empty-icon">🎉</div>
            <h3>暂无待审核企业</h3>
            <p>所有企业已完成审核</p>
          </div>

          <div v-else class="audit-list">
            <div v-for="company in pendingCompanies" :key="company.id" class="audit-card hover-lift">
              <div class="company-main">
                <div class="company-header">
                  <div class="company-avatar">
                    {{ company.company_name ? company.company_name.charAt(0) : 'C' }}
                  </div>
                  <div class="company-title">
                    <h3>{{ company.company_name }}</h3>
                    <span class="status-badge status-pending">待审核</span>
                  </div>
                </div>
                <div class="company-details">
                  <div class="detail-item">
                    <span class="detail-icon">👤</span>
                    <span class="detail-label">联系人：</span>
                    <span>{{ company.contact_person || '-' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-icon">📞</span>
                    <span class="detail-label">电话：</span>
                    <span>{{ company.phone || '-' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-icon">📧</span>
                    <span class="detail-label">邮箱：</span>
                    <span>{{ company.email || '-' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-icon">📍</span>
                    <span class="detail-label">地址：</span>
                    <span>{{ company.address || '-' }}</span>
                  </div>
                </div>
                <div class="company-desc">
                  <strong>企业简介：</strong>
                  <p>{{ company.description || '暂无简介' }}</p>
                </div>
              </div>
              <div class="audit-actions">
                <div class="audit-form">
                  <div class="form-group">
                    <label>审核状态</label>
                    <select v-model="company.audit_status" class="form-control">
                      <option :value="0">待审核</option>
                      <option :value="1">通过</option>
                      <option :value="2">拒绝</option>
                    </select>
                  </div>
                  <div class="form-group">
                    <label>审核备注</label>
                    <textarea v-model="company.audit_remark" placeholder="输入审核意见..." class="form-control"></textarea>
                  </div>
                  <div class="action-btns">
                    <button @click="auditCompany(company, 1)" class="btn-approve">
                      <span class="icon">✅</span> 通过
                    </button>
                    <button @click="auditCompany(company, 2)" class="btn-reject">
                      <span class="icon">❌</span> 拒绝
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- User Management -->
        <div v-if="currentTab === 'users'" class="tab-content animate-fade-in">
          <div class="page-header">
            <h1>
              <span class="page-icon">👥</span>
              用户管理
            </h1>
            <p>管理系统中所有用户账户</p>
          </div>

          <div class="section-tabs">
            <button
              v-for="type in userTypes"
              :key="type.key"
              :class="{ active: userType === type.key }"
              @click="userType = type.key; loadUsers()"
            >
              {{ type.icon }} {{ type.label }}
            </button>
          </div>

          <div class="data-table-container">
            <table class="data-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>用户名</th>
                  <th>姓名/名称</th>
                  <th>联系方式</th>
                  <th>注册时间</th>
                  <th>状态</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="user in userList" :key="user.id">
                  <td>{{ user.id }}</td>
                  <td>{{ user.username }}</td>
                  <td>{{ user.name || user.company_name || '-' }}</td>
                  <td>{{ user.phone || '-' }}</td>
                  <td>{{ formatTime(user.create_time) }}</td>
                  <td>
                    <span class="status-badge" :class="user.status === 1 ? 'status-active' : 'status-disabled'">
                      {{ user.status === 1 ? '正常' : '禁用' }}
                    </span>
                  </td>
                  <td>
                    <div class="action-btns">
                      <button @click="toggleUserStatus(user)" class="btn-action" :class="user.status === 1 ? 'btn-disable' : 'btn-enable'">
                        {{ user.status === 1 ? '🚫 禁用' : '✅ 启用' }}
                      </button>
                      <button @click="deleteUser(user.id)" class="btn-action btn-delete">
                        🗑️ 删除
                      </button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <!-- Dictionary Management -->
        <div v-if="currentTab === 'dictionary'" class="tab-content animate-fade-in">
          <div class="page-header">
            <h1>
              <span class="page-icon">📚</span>
              数据字典管理
            </h1>
            <p>管理学院、专业、班级等基础数据</p>
          </div>

          <div class="section-tabs">
            <button
              v-for="type in dictTypes"
              :key="type.key"
              :class="{ active: dictType === type.key }"
              @click="dictType = type.key"
            >
              {{ type.icon }} {{ type.label }}
            </button>
          </div>

          <!-- College Management -->
          <div v-if="dictType === 'college'" class="dict-section">
            <div class="section-header">
              <h3>学院列表</h3>
              <button @click="showAddCollege = true; newCollege = {}" class="btn-add">
                <span class="icon">➕</span> 添加学院
              </button>
            </div>

            <div v-if="showAddCollege" class="inline-form">
              <input v-model="newCollege.name" placeholder="学院名称" class="form-control" />
              <input v-model="newCollege.code" placeholder="学院代码" class="form-control" />
              <button @click="addCollege" class="btn-save">保存</button>
              <button @click="showAddCollege = false" class="btn-cancel">取消</button>
            </div>

            <div class="data-table-container">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>学院名称</th>
                    <th>学院代码</th>
                    <th>创建时间</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="item in collegeList" :key="item.id">
                    <td>{{ item.id }}</td>
                    <td>{{ item.name }}</td>
                    <td>{{ item.code }}</td>
                    <td>{{ formatTime(item.create_time) }}</td>
                    <td>
                      <div class="action-btns">
                        <button @click="editDict('college', item)" class="btn-action btn-edit">✏️ 编辑</button>
                        <button @click="deleteDict('college', item.id)" class="btn-action btn-delete">🗑️ 删除</button>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>

          <!-- Major Management -->
          <div v-if="dictType === 'major'" class="dict-section">
            <div class="section-header">
              <h3>专业列表</h3>
              <button @click="showAddMajor = true; newMajor = {}" class="btn-add">
                <span class="icon">➕</span> 添加专业
              </button>
            </div>

            <div v-if="showAddMajor" class="inline-form">
              <select v-model="newMajor.college_id" class="form-control">
                <option value="">选择学院</option>
                <option v-for="c in collegeList" :key="c.id" :value="c.id">{{ c.name }}</option>
              </select>
              <input v-model="newMajor.name" placeholder="专业名称" class="form-control" />
              <input v-model="newMajor.code" placeholder="专业代码" class="form-control" />
              <button @click="addMajor" class="btn-save">保存</button>
              <button @click="showAddMajor = false" class="btn-cancel">取消</button>
            </div>

            <div class="data-table-container">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>专业名称</th>
                    <th>专业代码</th>
                    <th>所属学院</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="item in majorList" :key="item.id">
                    <td>{{ item.id }}</td>
                    <td>{{ item.name }}</td>
                    <td>{{ item.code }}</td>
                    <td>{{ item.college_name || '-' }}</td>
                    <td>
                      <div class="action-btns">
                        <button @click="editDict('major', item)" class="btn-action btn-edit">✏️ 编辑</button>
                        <button @click="deleteDict('major', item.id)" class="btn-action btn-delete">🗑️ 删除</button>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>

          <!-- Class Management -->
          <div v-if="dictType === 'class'" class="dict-section">
            <div class="section-header">
              <h3>班级列表</h3>
              <button @click="showAddClass = true; newClass = {}" class="btn-add">
                <span class="icon">➕</span> 添加班级
              </button>
            </div>

            <div v-if="showAddClass" class="inline-form">
              <select v-model="newClass.major_id" class="form-control">
                <option value="">选择专业</option>
                <option v-for="m in majorList" :key="m.id" :value="m.id">{{ m.name }}</option>
              </select>
              <input v-model="newClass.name" placeholder="班级名称" class="form-control" />
              <input v-model="newClass.grade" placeholder="年级" class="form-control" />
              <button @click="addClass" class="btn-save">保存</button>
              <button @click="showAddClass = false" class="btn-cancel">取消</button>
            </div>

            <div class="data-table-container">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>班级名称</th>
                    <th>所属专业</th>
                    <th>年级</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="item in classList" :key="item.id">
                    <td>{{ item.id }}</td>
                    <td>{{ item.name }}</td>
                    <td>{{ item.major_name || '-' }}</td>
                    <td>{{ item.grade || '-' }}</td>
                    <td>
                      <div class="action-btns">
                        <button @click="editDict('class', item)" class="btn-action btn-edit">✏️ 编辑</button>
                        <button @click="deleteDict('class', item.id)" class="btn-action btn-delete">🗑️ 删除</button>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>

        <!-- System Statistics -->
        <div v-if="currentTab === 'statistics'" class="tab-content animate-fade-in">
          <div class="page-header">
            <h1>
              <span class="page-icon">📊</span>
              数据统计
            </h1>
            <p>查看系统整体运行数据</p>
          </div>

          <div class="stats-grid">
            <div class="stat-card hover-lift animate-pop-in" style="animation-delay: 0.1s">
              <span class="stat-icon">👨‍🎓</span>
              <div class="stat-number">{{ stats.students }}</div>
              <div class="stat-label">学生总数</div>
            </div>
            <div class="stat-card hover-lift animate-pop-in" style="animation-delay: 0.2s">
              <span class="stat-icon">🏢</span>
              <div class="stat-number">{{ stats.companies }}</div>
              <div class="stat-label">企业总数</div>
            </div>
            <div class="stat-card hover-lift animate-pop-in" style="animation-delay: 0.3s">
              <span class="stat-icon">👨‍🏫</span>
              <div class="stat-number">{{ stats.teachers }}</div>
              <div class="stat-label">教师总数</div>
            </div>
            <div class="stat-card hover-lift animate-pop-in" style="animation-delay: 0.4s">
              <span class="stat-icon">📄</span>
              <div class="stat-number">{{ stats.jobs }}</div>
              <div class="stat-label">职位总数</div>
            </div>
          </div>

          <div class="charts-section">
            <div class="chart-card">
              <h3>就业状态分布</h3>
              <div class="chart-bars">
                <div class="chart-bar" v-for="(item, index) in employmentStats" :key="index">
                  <div class="bar-label">{{ item.label }}</div>
                  <div class="bar-container">
                    <div class="bar-fill" :style="{ width: item.percent + '%' }"></div>
                  </div>
                  <div class="bar-value">{{ item.count }}人 ({{ item.percent }}%)</div>
                </div>
              </div>
            </div>

            <div class="chart-card">
              <h3>用户角色分布</h3>
              <div class="chart-bars">
                <div class="chart-bar" v-for="(item, index) in userRoleStats" :key="index">
                  <div class="bar-label">{{ item.label }}</div>
                  <div class="bar-container">
                    <div class="bar-fill secondary" :style="{ width: item.percent + '%' }"></div>
                  </div>
                  <div class="bar-value">{{ item.count }}人 ({{ item.percent }}%)</div>
                </div>
              </div>
            </div>
          </div>

          <div class="recent-section">
            <h3>📋 最新动态</h3>
            <div class="activity-list">
              <div v-for="(activity, index) in recentActivities" :key="index" class="activity-item">
                <span class="activity-icon">{{ activity.icon }}</span>
                <span class="activity-text">{{ activity.text }}</span>
                <span class="activity-time">{{ activity.time }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- System Settings -->
        <div v-if="currentTab === 'settings'" class="tab-content animate-fade-in">
          <div class="page-header">
            <h1>
              <span class="page-icon">⚙️</span>
              系统设置
            </h1>
            <p>配置系统参数和通知规则</p>
          </div>

          <div class="settings-grid">
            <div class="settings-card">
              <h3>📧 邮件通知设置</h3>
              <div class="setting-item">
                <label>企业注册审核通知</label>
                <select v-model="settings.emailOnCompanyAudit" class="form-control">
                  <option :value="true">开启</option>
                  <option :value="false">关闭</option>
                </select>
              </div>
              <div class="setting-item">
                <label>学生投递通知</label>
                <select v-model="settings.emailOnApplication" class="form-control">
                  <option :value="true">开启</option>
                  <option :value="false">关闭</option>
                </select>
              </div>
            </div>

            <div class="settings-card">
              <h3>🔒 安全设置</h3>
              <div class="setting-item">
                <label>用户注册审核</label>
                <select v-model="settings.requireApproval" class="form-control">
                  <option :value="true">需要审核</option>
                  <option :value="false">自动通过</option>
                </select>
              </div>
              <div class="setting-item">
                <label>登录失败次数限制</label>
                <input v-model="settings.maxLoginAttempts" type="number" class="form-control" />
              </div>
            </div>

            <div class="settings-card">
              <h3>📝 内容设置</h3>
              <div class="setting-item">
                <label>职位审核要求</label>
                <select v-model="settings.jobApprovalRequired" class="form-control">
                  <option :value="true">需要审核</option>
                  <option :value="false">自动发布</option>
                </select>
              </div>
              <div class="setting-item">
                <label>简历可见性</label>
                <select v-model="settings.resumeVisibility" class="form-control">
                  <option value="public">公开</option>
                  <option value="private">私密</option>
                  <option value="verified">仅认证企业</option>
                </select>
              </div>
            </div>
          </div>

          <div class="form-actions">
            <button @click="saveSettings" class="btn-save hover-lift">
              <span class="icon">💾</span> 保存设置
            </button>
          </div>
        </div>
      </div>
    </main>

    <!-- Edit Modal -->
    <div v-if="showEditModal" class="modal-overlay" @click="showEditModal = false">
      <div class="modal-content animate-scale-in" @click.stop>
        <div class="modal-header">
          <h3>✏️ 编辑{{ editType === 'college' ? '学院' : editType === 'major' ? '专业' : '班级' }}</h3>
          <button class="modal-close" @click="showEditModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>名称</label>
            <input v-model="editItem.name" type="text" class="form-control" />
          </div>
          <div v-if="editType !== 'class'" class="form-group">
            <label>代码</label>
            <input v-model="editItem.code" type="text" class="form-control" />
          </div>
          <div v-if="editType === 'class'" class="form-group">
            <label>年级</label>
            <input v-model="editItem.grade" type="text" class="form-control" />
          </div>
        </div>
        <div class="modal-footer">
          <button @click="showEditModal = false" class="btn-cancel">取消</button>
          <button @click="saveEdit" class="btn-submit">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { adminApi, studentApi, companyApi, teacherApi, logApi } from '../api'

const router = useRouter()

const userInfo = ref({})
const currentTab = ref('statistics')
const tabs = [
  { key: 'statistics', label: '数据统计', icon: '📊' },
  { key: 'audit', label: '企业审核', icon: '✅' },
  { key: 'users', label: '用户管理', icon: '👥' },
  { key: 'dictionary', label: '数据字典', icon: '📚' },
  { key: 'settings', label: '系统设置', icon: '⚙️' }
]

const userTypes = [
  { key: 'student', label: '学生', icon: '👨‍🎓' },
  { key: 'company', label: '企业', icon: '🏢' },
  { key: 'teacher', label: '教师', icon: '👨‍🏫' },
  { key: 'admin', label: '管理员', icon: '🛡️' }
]

const dictTypes = [
  { key: 'college', label: '学院', icon: '🏛️' },
  { key: 'major', label: '专业', icon: '📖' },
  { key: 'class', label: '班级', icon: '👥' }
]

const userType = ref('student')
const dictType = ref('college')
const pendingCompanies = ref([])
const userList = ref([])
const collegeList = ref([])
const majorList = ref([])
const classList = ref([])

const showAddCollege = ref(false)
const showAddMajor = ref(false)
const showAddClass = ref(false)
const showEditModal = ref(false)
const editType = ref('')
const editItem = ref({})

const newCollege = ref({})
const newMajor = ref({})
const newClass = ref({})

const stats = ref({
  students: 0,
  companies: 0,
  teachers: 0,
  jobs: 0
})

const settings = ref({
  emailOnCompanyAudit: true,
  emailOnApplication: true,
  requireApproval: true,
  maxLoginAttempts: 5,
  jobApprovalRequired: false,
  resumeVisibility: 'public'
})

const employmentStats = ref([
  { label: '已就业', count: 0, percent: 0 },
  { label: '求职中', count: 0, percent: 0 },
  { label: '考研', count: 0, percent: 0 },
  { label: '其他', count: 0, percent: 0 }
])

const userRoleStats = ref([
  { label: '学生', count: 0, percent: 0 },
  { label: '企业', count: 0, percent: 0 },
  { label: '教师', count: 0, percent: 0 }
])

const recentActivities = ref([
  { icon: '🏢', text: '新企业"科技有限公司"注册成功', time: '5分钟前' },
  { icon: '👨‍🎓', text: '学生"张三"更新了简历', time: '10分钟前' },
  { icon: '📄', text: '企业发布了新职位"前端工程师"', time: '30分钟前' },
  { icon: '✅', text: '管理员审核通过了企业"互联网公司"', time: '1小时前' }
])

onMounted(() => {
  loadUserInfo()
  loadStats()
  loadPendingCompanies()
  loadUsers()
  loadDictionaries()
})

const loadUserInfo = () => {
  const user = localStorage.getItem('userInfo')
  if (user) {
    userInfo.value = JSON.parse(user)
  }
}

const loadStats = async () => {
  try {
    const [statRes, stuRes, logRes] = await Promise.all([
      adminApi.getStatistics(),
      studentApi.getAll(),
      logApi.getAll({ page: 0, size: 6 })
    ])
    if (statRes.success && statRes.data) {
      stats.value = statRes.data
    }
    const stuList = stuRes.data || []
    const totalStudents = stuList.length || 1
    const countStatus = (code) => stuList.filter(s => s.status === code).length
    const statusMap = [
      { label: '已就业', code: 2 },
      { label: '求职中', code: 1 },
      { label: '考研', code: 3 },
      { label: '其他', code: 4 }
    ]
    employmentStats.value = statusMap.map(item => {
      const count = countStatus(item.code)
      return {
        label: item.label,
        count,
        percent: Math.round((count / totalStudents) * 100)
      }
    })
    const totalUsers = (stats.value.students + stats.value.companies + stats.value.teachers) || 1
    userRoleStats.value = [
      { label: '学生', count: stats.value.students, percent: Math.round((stats.value.students / totalUsers) * 100) },
      { label: '企业', count: stats.value.companies, percent: Math.round((stats.value.companies / totalUsers) * 100) },
      { label: '教师', count: stats.value.teachers, percent: Math.round((stats.value.teachers / totalUsers) * 100) }
    ]
    const logs = logRes?.data || []
    if (logs.length > 0) {
      recentActivities.value = logs.slice(0, 6).map(l => ({
        icon: l.userType === 'company' ? '🏢' : l.userType === 'teacher' ? '👨‍🏫' : l.userType === 'admin' ? '✅' : '👨‍🎓',
        text: l.description || l.operation,
        time: formatTime(l.create_time || l.createTime)
      }))
    }
  } catch (err) {
    console.error('加载统计数据失败:', err)
  }
}

const loadPendingCompanies = async () => {
  try {
    const res = await companyApi.getAll()
    if (res.success && res.data) {
      pendingCompanies.value = res.data.filter(c => c.audit_status === 0)
    }
  } catch (err) {
    console.error('加载待审核企业失败:', err)
  }
}

const loadUsers = async () => {
  try {
    let res
    switch (userType.value) {
      case 'student':
        res = await studentApi.getAll()
        break
      case 'company':
        res = await companyApi.getAll()
        break
      case 'teacher':
        res = await teacherApi.getAll()
        break
      case 'admin':
        res = await adminApi.getAll()
        break
    }
    if (res.success && res.data) {
      userList.value = res.data
    }
  } catch (err) {
    console.error('加载用户列表失败:', err)
  }
}

const loadDictionaries = async () => {
  try {
    // Load colleges
    const collegeRes = await adminApi.getColleges()
    if (collegeRes.success && collegeRes.data) {
      collegeList.value = collegeRes.data
    }
    
    // Load majors
    const majorRes = await adminApi.getMajors()
    if (majorRes.success && majorRes.data) {
      majorList.value = majorRes.data
    }
    
    // Load classes
    const classRes = await adminApi.getClasses()
    if (classRes.success && classRes.data) {
      classList.value = classRes.data
    }
  } catch (err) {
    console.error('加载数据字典失败:', err)
  }
}

const switchTab = (key) => {
  currentTab.value = key
  if (key === 'audit') {
    loadPendingCompanies()
  } else if (key === 'users') {
    loadUsers()
  } else if (key === 'dictionary') {
    loadDictionaries()
  }
}

const auditCompany = async (company, status) => {
  try {
    await adminApi.auditCompany(company.id, {
      audit_status: status,
      audit_remark: company.audit_remark || ''
    })
    alert(status === 1 ? '审核通过！' : '审核拒绝！')
    loadPendingCompanies()
  } catch (err) {
    alert('审核失败：' + (err.response?.data?.message || err.message))
  }
}

const toggleUserStatus = async (user) => {
  try {
    const newStatus = user.status === 1 ? 0 : 1
    await adminApi.updateUserStatus(user.id, newStatus, userType.value)
    alert(newStatus === 1 ? '已启用用户！' : '已禁用用户！')
    loadUsers()
  } catch (err) {
    alert('操作失败：' + (err.response?.data?.message || err.message))
  }
}

const deleteUser = async (id) => {
  if (confirm('确定删除此用户吗？此操作不可恢复！')) {
    try {
      await adminApi.deleteUser(id, userType.value)
      alert('删除成功！')
      loadUsers()
    } catch (err) {
      alert('删除失败：' + (err.response?.data?.message || err.message))
    }
  }
}

const addCollege = async () => {
  try {
    await adminApi.addCollege(newCollege.value)
    alert('添加成功！')
    showAddCollege.value = false
    newCollege.value = {}
    loadDictionaries()
  } catch (err) {
    alert('添加失败：' + (err.response?.data?.message || err.message))
  }
}

const addMajor = async () => {
  try {
    await adminApi.addMajor(newMajor.value)
    alert('添加成功！')
    showAddMajor.value = false
    newMajor.value = {}
    loadDictionaries()
  } catch (err) {
    alert('添加失败：' + (err.response?.data?.message || err.message))
  }
}

const addClass = async () => {
  try {
    await adminApi.addClass(newClass.value)
    alert('添加成功！')
    showAddClass.value = false
    newClass.value = {}
    loadDictionaries()
  } catch (err) {
    alert('添加失败：' + (err.response?.data?.message || err.message))
  }
}

const editDict = (type, item) => {
  editType.value = type
  editItem.value = { ...item }
  showEditModal.value = true
}

const saveEdit = async () => {
  try {
    if (editType.value === 'college') {
      await adminApi.updateCollege(editItem.value.id, editItem.value)
    } else if (editType.value === 'major') {
      await adminApi.updateMajor(editItem.value.id, editItem.value)
    } else {
      await adminApi.updateClass(editItem.value.id, editItem.value)
    }
    alert('保存成功！')
    showEditModal.value = false
    loadDictionaries()
  } catch (err) {
    alert('保存失败：' + (err.response?.data?.message || err.message))
  }
}

const deleteDict = async (type, id) => {
  if (confirm('确定删除吗？')) {
    try {
      if (type === 'college') {
        await adminApi.deleteCollege(id)
      } else if (type === 'major') {
        await adminApi.deleteMajor(id)
      } else {
        await adminApi.deleteClass(id)
      }
      alert('删除成功！')
      loadDictionaries()
    } catch (err) {
      alert('删除失败：' + (err.response?.data?.message || err.message))
    }
  }
}

const saveSettings = () => {
  alert('设置保存成功！')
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
.admin-dashboard {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8eb 100%);
}

/* Layout styles shared with CompanyDashboard */
.header {
  background: linear-gradient(135deg, #059669 0%, #047857 100%);
  padding: 0 20px;
  height: 70px;
  display: flex;
  align-items: center;
  box-shadow: 0 4px 20px rgba(5, 150, 105, 0.3);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header .container {
  width: 100%;
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 20px;
  font-weight: 700;
  color: white;
}

.logo-icon {
  font-size: 28px;
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.btn-home {
  color: white;
  text-decoration: none;
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 20px;
  transition: all 0.3s;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.btn-home:hover {
  background: rgba(255, 255, 255, 0.3);
}

.user-avatar {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 700;
  font-size: 18px;
}

.user-details {
  display: flex;
  flex-direction: column;
}

.user-name {
  color: white;
  font-weight: 600;
  font-size: 14px;
}

.user-role {
  color: rgba(255, 255, 255, 0.8);
  font-size: 12px;
}

.btn-logout {
  background: rgba(239, 68, 68, 0.8);
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.btn-logout:hover {
  background: rgba(239, 68, 68, 1);
}

.main-content {
  display: flex;
  min-height: calc(100vh - 70px);
}

.sidebar {
  width: 220px;
  background: white;
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.05);
  padding: 20px 0;
}

.nav-menu {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 20px;
  border: none;
  background: none;
  cursor: pointer;
  transition: all 0.3s;
  color: #64748b;
  font-size: 15px;
  text-align: left;
  border-left: 3px solid transparent;
}

.nav-item:hover {
  background: linear-gradient(90deg, rgba(5, 150, 105, 0.1) 0%, transparent 100%);
  color: #059669;
}

.nav-item.active {
  background: linear-gradient(90deg, rgba(5, 150, 105, 0.15) 0%, transparent 100%);
  color: #059669;
  border-left-color: #059669;
  font-weight: 600;
}

.nav-icon {
  font-size: 20px;
}

.content-area {
  flex: 1;
  padding: 30px;
  overflow-y: auto;
}

.page-header {
  margin-bottom: 25px;
}

.page-header h1 {
  font-size: 28px;
  color: #1e293b;
  margin: 0 0 8px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-icon {
  font-size: 32px;
}

.page-header p {
  color: #64748b;
  margin: 0;
}

.section-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 25px;
  flex-wrap: wrap;
}

.section-tabs button {
  padding: 10px 20px;
  border: 2px solid #e2e8f0;
  background: white;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
}

.section-tabs button:hover {
  border-color: #059669;
  color: #059669;
}

.section-tabs button.active {
  background: linear-gradient(135deg, #059669 0%, #047857 100%);
  color: white;
  border-color: transparent;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.empty-icon {
  font-size: 60px;
  margin-bottom: 15px;
}

.empty-state h3 {
  margin: 0 0 10px;
  color: #475569;
}

.empty-state p {
  color: #94a3b8;
  margin: 0;
}

.audit-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.audit-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  display: flex;
}

.company-main {
  flex: 1;
  padding: 25px;
}

.company-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
}

.company-avatar {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #059669 0%, #047857 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 700;
  font-size: 20px;
}

.company-title h3 {
  margin: 0 0 5px;
  font-size: 18px;
  color: #1e293b;
}

.status-badge {
  padding: 5px 12px;
  border-radius: 15px;
  font-size: 12px;
  font-weight: 600;
}

.status-pending { background: #fef3c7; color: #d97706; }
.status-active { background: #d1fae5; color: #059669; }
.status-disabled { background: #fee2e2; color: #dc2626; }

.company-details {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  margin-bottom: 15px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.detail-icon {
  font-size: 16px;
}

.detail-label {
  color: #64748b;
  font-size: 14px;
}

.company-desc {
  padding-top: 15px;
  border-top: 1px solid #f1f5f9;
}

.company-desc strong {
  color: #475569;
  font-size: 14px;
}

.company-desc p {
  margin: 8px 0 0;
  color: #64748b;
  line-height: 1.6;
}

.audit-actions {
  width: 280px;
  background: #f8fafc;
  padding: 25px;
  border-left: 1px solid #f1f5f9;
}

.audit-form {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-size: 14px;
  color: #475569;
  font-weight: 500;
}

.form-control {
  padding: 10px 15px;
  border: 2px solid #e2e8f0;
  border-radius: 10px;
  font-size: 14px;
  transition: all 0.3s;
}

.form-control:focus {
  outline: none;
  border-color: #059669;
}

textarea.form-control {
  resize: vertical;
  min-height: 80px;
}

.action-btns {
  display: flex;
  gap: 10px;
}

.btn-approve, .btn-reject {
  flex: 1;
  padding: 12px;
  border: none;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.btn-approve {
  background: linear-gradient(135deg, #059669 0%, #047857 100%);
  color: white;
}

.btn-reject {
  background: #fee2e2;
  color: #dc2626;
}

.data-table-container {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  overflow: hidden;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: 15px;
  text-align: left;
  border-bottom: 1px solid #f1f5f9;
}

.data-table th {
  background: #f8fafc;
  font-weight: 600;
  color: #475569;
}

.data-table tr:hover {
  background: #f8fafc;
}

.btn-action {
  padding: 6px 12px;
  border: none;
  border-radius: 6px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.3s;
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.btn-enable { background: #d1fae5; color: #059669; }
.btn-disable { background: #fee2e2; color: #dc2626; }
.btn-edit { background: #dbeafe; color: #2563eb; }
.btn-delete { background: #fee2e2; color: #dc2626; }

.dict-section {
  background: white;
  border-radius: 16px;
  padding: 25px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h3 {
  margin: 0;
  font-size: 18px;
  color: #1e293b;
}

.btn-add {
  background: linear-gradient(135deg, #059669 0%, #047857 100%);
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.inline-form {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  padding: 20px;
  background: #f8fafc;
  border-radius: 10px;
  flex-wrap: wrap;
}

.inline-form .form-control {
  min-width: 150px;
}

.btn-save {
  background: linear-gradient(135deg, #059669 0%, #047857 100%);
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 10px;
  font-size: 14px;
  cursor: pointer;
}

.btn-cancel {
  background: #f1f5f9;
  color: #64748b;
  border: none;
  padding: 10px 20px;
  border-radius: 10px;
  font-size: 14px;
  cursor: pointer;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background: white;
  border-radius: 16px;
  padding: 25px;
  text-align: center;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.stat-icon {
  font-size: 40px;
  display: block;
  margin-bottom: 10px;
}

.stat-number {
  font-size: 36px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 5px;
}

.stat-label {
  color: #64748b;
  font-size: 14px;
}

.charts-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.chart-card {
  background: white;
  border-radius: 16px;
  padding: 25px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.chart-card h3 {
  margin: 0 0 20px;
  color: #1e293b;
}

.chart-bars {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.chart-bar {
  display: flex;
  align-items: center;
}

.bar-label {
  width: 80px;
  font-size: 14px;
  color: #64748b;
}

.bar-container {
  flex: 1;
  height: 20px;
  background: #f1f5f9;
  border-radius: 10px;
  overflow: hidden;
  margin: 0 15px;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #059669 0%, #047857 100%);
  border-radius: 10px;
  transition: width 0.5s ease;
}

.bar-fill.secondary {
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
}

.bar-value {
  width: 100px;
  font-size: 13px;
  color: #64748b;
}

.recent-section {
  background: white;
  border-radius: 16px;
  padding: 25px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.recent-section h3 {
  margin: 0 0 20px;
  color: #1e293b;
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.activity-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px;
  border-radius: 8px;
  transition: background 0.3s;
}

.activity-item:hover {
  background: #f8fafc;
}

.activity-icon {
  font-size: 20px;
}

.activity-text {
  flex: 1;
  color: #475569;
}

.activity-time {
  color: #94a3b8;
  font-size: 12px;
}

.settings-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.settings-card {
  background: white;
  border-radius: 16px;
  padding: 25px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.settings-card h3 {
  margin: 0 0 20px;
  color: #1e293b;
  font-size: 16px;
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f1f5f9;
}

.setting-item:last-child {
  border-bottom: none;
}

.setting-item label {
  color: #475569;
  font-size: 14px;
}

.setting-item .form-control {
  width: 150px;
}

.form-actions {
  margin-top: 20px;
}

.btn-save {
  background: linear-gradient(135deg, #059669 0%, #047857 100%);
  color: white;
  border: none;
  padding: 12px 30px;
  border-radius: 25px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 8px;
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
  border-radius: 16px;
  width: 90%;
  max-width: 500px;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #f1f5f9;
}

.modal-header h3 {
  margin: 0;
  font-size: 18px;
  color: #1e293b;
}

.modal-close {
  background: none;
  border: none;
  font-size: 20px;
  cursor: pointer;
  color: #94a3b8;
}

.modal-body {
  padding: 20px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 20px;
  border-top: 1px solid #f1f5f9;
}

.btn-submit {
  padding: 10px 20px;
  background: linear-gradient(135deg, #059669 0%, #047857 100%);
  color: white;
  border: none;
  border-radius: 20px;
  cursor: pointer;
}

.hover-lift {
  transition: transform 0.3s, box-shadow 0.3s;
}

.hover-lift:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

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
  font-size: 16px;
}

@media (max-width: 768px) {
  .main-content {
    flex-direction: column;
  }
  
  .sidebar {
    width: 100%;
    padding: 10px;
  }
  
  .nav-menu {
    flex-direction: row;
    flex-wrap: wrap;
  }
  
  .nav-item {
    padding: 10px 15px;
    border-left: none;
    border-bottom: 2px solid transparent;
  }
  
  .nav-item.active {
    border-left: none;
    border-bottom-color: #059669;
  }
  
  .audit-card {
    flex-direction: column;
  }
  
  .audit-actions {
    width: 100%;
    border-left: none;
    border-top: 1px solid #f1f5f9;
  }
  
  .company-details {
    grid-template-columns: 1fr;
  }
  
  .charts-section {
    grid-template-columns: 1fr;
  }
}
</style>
