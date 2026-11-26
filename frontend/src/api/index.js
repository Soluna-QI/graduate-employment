// Mock数据 - 当后端服务不可用时使用
import {
  mockCompanies,
  mockPositions,
  mockGuidance,
  mockAnnouncements,
  mockStudents,
  mockTeachers,
  mockStatistics
} from './mock'

// 是否直接使用mock数据（开发模式下后端不可用时）
const USE_MOCK_DIRECTLY = true

// 学生相关API
export const studentApi = {
  register: (data) => Promise.resolve({ success: true, message: '注册成功' }),
  login: (data) => Promise.resolve({ success: true, data: mockStudents[0], token: 'mock-token' }),
  getProfile: (id) => Promise.resolve({ success: true, data: mockStudents.find(s => s.id === id) }),
  updateProfile: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  search: (params) => Promise.resolve({ success: true, data: mockStudents }),
  getAll: () => Promise.resolve({ success: true, data: mockStudents })
}

// 企业相关API
export const companyApi = {
  register: (data) => Promise.resolve({ success: true, message: '注册成功' }),
  login: (data) => Promise.resolve({ success: true, data: mockCompanies[0], token: 'mock-token' }),
  getProfile: (id) => Promise.resolve({ success: true, data: mockCompanies.find(c => c.id === id) }),
  updateProfile: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  getAll: () => Promise.resolve({ success: true, data: mockCompanies })
}

// 职位相关API
export const positionApi = {
  create: (data) => Promise.resolve({ success: true, message: '创建成功' }),
  getAll: (params) => Promise.resolve({ success: true, data: mockPositions }),
  getById: (id) => Promise.resolve({ success: true, data: mockPositions.find(p => p.id === id) }),
  getByCompanyId: (companyId) => Promise.resolve({ success: true, data: mockPositions.filter(p => p.company_id === companyId) }),
  update: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  delete: (id) => Promise.resolve({ success: true, message: '删除成功' }),
  apply: (data) => Promise.resolve({ success: true, message: '投递成功' })
}

// 投递相关API
export const applicationApi = {
  apply: (data) => Promise.resolve({ success: true, message: '投递成功' }),
  getByStudentId: (studentId) => Promise.resolve({ success: true, data: [] }),
  getByCompanyId: (companyId) => Promise.resolve({ success: true, data: [] }),
  updateStatus: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  cancel: (id) => Promise.resolve({ success: true, message: '取消成功' }),
  view: (id) => Promise.resolve({ success: true, message: '查看成功' }),
  invite: (id) => Promise.resolve({ success: true, message: '邀请成功' }),
  reject: (id) => Promise.resolve({ success: true, message: '拒绝成功' }),
  accept: (id) => Promise.resolve({ success: true, message: '接受成功' }),
  hire: (id) => Promise.resolve({ success: true, message: '录用成功' })
}

// 管理员相关API
export const adminApi = {
  login: (data) => Promise.resolve({ success: true, data: { id: 1, name: '管理员', username: 'admin' }, token: 'mock-token' }),
  getAll: () => Promise.resolve({ success: true, data: [{ id: 1, name: '管理员', username: 'admin' }] }),
  create: (data) => Promise.resolve({ success: true, message: '创建成功' }),
  update: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  delete: (id) => Promise.resolve({ success: true, message: '删除成功' }),
  getStatistics: () => Promise.resolve({ success: true, data: mockStatistics }),
  auditCompany: (id, data) => Promise.resolve({ success: true, message: '审核成功' }),
  updateUserStatus: (id, status, type) => Promise.resolve({ success: true, message: '更新成功' }),
  deleteUser: (id, type) => Promise.resolve({ success: true, message: '删除成功' }),
  getColleges: () => Promise.resolve({ success: true, data: [] }),
  getMajors: () => Promise.resolve({ success: true, data: [] }),
  getClasses: () => Promise.resolve({ success: true, data: [] }),
  addCollege: (data) => Promise.resolve({ success: true, message: '添加成功' }),
  addMajor: (data) => Promise.resolve({ success: true, message: '添加成功' }),
  addClass: (data) => Promise.resolve({ success: true, message: '添加成功' }),
  updateCollege: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  updateMajor: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  updateClass: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  deleteCollege: (id) => Promise.resolve({ success: true, message: '删除成功' }),
  deleteMajor: (id) => Promise.resolve({ success: true, message: '删除成功' }),
  deleteClass: (id) => Promise.resolve({ success: true, message: '删除成功' })
}

// 就业指导老师相关API
export const teacherApi = {
  login: (data) => Promise.resolve({ success: true, data: mockTeachers[0], token: 'mock-token' }),
  getAll: () => Promise.resolve({ success: true, data: mockTeachers }),
  create: (data) => Promise.resolve({ success: true, message: '创建成功' }),
  update: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  delete: (id) => Promise.resolve({ success: true, message: '删除成功' }),
  getGuidanceNotes: () => Promise.resolve({ success: true, data: mockGuidance }),
  addGuidanceNote: (data) => Promise.resolve({ success: true, message: '添加成功' }),
  updateGuidanceNote: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  deleteGuidanceNote: (id) => Promise.resolve({ success: true, message: '删除成功' }),
  batchAddGuidance: (data) => Promise.resolve({ success: true, message: '批量添加成功' }),
  getReports: () => Promise.resolve({ success: true, data: [] }),
  updateProfile: (id, data) => Promise.resolve({ success: true, message: '更新成功' })
}

// 就业信息API
export const employmentInfoApi = {
  getAll: (params) => Promise.resolve({ success: true, data: [] }),
  getById: (id) => Promise.resolve({ success: true, data: null }),
  create: (data) => Promise.resolve({ success: true, message: '创建成功' }),
  update: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  delete: (id) => Promise.resolve({ success: true, message: '删除成功' })
}

// 招聘会API
export const jobFairApi = {
  getAll: () => Promise.resolve({ success: true, data: [] }),
  getUpcoming: () => Promise.resolve({ success: true, data: [] }),
  getById: (id) => Promise.resolve({ success: true, data: null }),
  create: (data) => Promise.resolve({ success: true, message: '创建成功' }),
  update: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  delete: (id) => Promise.resolve({ success: true, message: '删除成功' })
}

// 公告API
export const announcementApi = {
  getAll: (params) => Promise.resolve({ success: true, data: mockAnnouncements }),
  getById: (id) => Promise.resolve({ success: true, data: mockAnnouncements.find(a => a.id === id) }),
  create: (data) => Promise.resolve({ success: true, message: '创建成功' }),
  update: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  delete: (id) => Promise.resolve({ success: true, message: '删除成功' })
}

// 留言咨询API
export const messageApi = {
  getAll: () => Promise.resolve({ success: true, data: [] }),
  getMyMessages: (userId, userType) => Promise.resolve({ success: true, data: [] }),
  create: (data) => Promise.resolve({ success: true, message: '发送成功' }),
  reply: (id, data) => Promise.resolve({ success: true, message: '回复成功' }),
  delete: (id) => Promise.resolve({ success: true, message: '删除成功' })
}

// 就业指导API
export const guidanceApi = {
  getAll: (params) => Promise.resolve({ success: true, data: mockGuidance }),
  getById: (id) => Promise.resolve({ success: true, data: mockGuidance.find(g => g.id === id) }),
  getByTeacher: (teacherId) => Promise.resolve({ success: true, data: mockGuidance.filter(g => g.teacherId === teacherId) }),
  create: (data) => Promise.resolve({ success: true, message: '创建成功' }),
  update: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  delete: (id) => Promise.resolve({ success: true, message: '删除成功' })
}

// 就业记录API
export const employmentRecordApi = {
  getByStudent: (studentId) => Promise.resolve({ success: true, data: [] }),
  getByCompany: (companyId) => Promise.resolve({ success: true, data: [] }),
  getByTeacher: (teacherId) => Promise.resolve({ success: true, data: [] }),
  create: (data) => Promise.resolve({ success: true, message: '创建成功' }),
  update: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  delete: (id) => Promise.resolve({ success: true, message: '删除成功' })
}

// 发布信息API
export const postApi = {
  getAll: (params) => Promise.resolve({ success: true, data: [] }),
  getById: (id) => Promise.resolve({ success: true, data: null }),
  getByUser: (userId, userType) => Promise.resolve({ success: true, data: [] }),
  create: (data) => Promise.resolve({ success: true, message: '创建成功' }),
  update: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  delete: (id) => Promise.resolve({ success: true, message: '删除成功' })
}

// 面试反馈API
export const interviewFeedbackApi = {
  getAll: () => Promise.resolve({ success: true, data: [] }),
  getByApplication: (applicationId) => Promise.resolve({ success: true, data: [] }),
  create: (data) => Promise.resolve({ success: true, message: '创建成功' }),
  update: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  delete: (id) => Promise.resolve({ success: true, message: '删除成功' })
}

// 基础数据API - 学院
export const collegeApi = {
  getAll: () => Promise.resolve({ success: true, data: [] }),
  getById: (id) => Promise.resolve({ success: true, data: null }),
  create: (data) => Promise.resolve({ success: true, message: '创建成功' }),
  update: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  delete: (id) => Promise.resolve({ success: true, message: '删除成功' })
}

// 基础数据API - 专业
export const majorApi = {
  getAll: () => Promise.resolve({ success: true, data: [] }),
  getById: (id) => Promise.resolve({ success: true, data: null }),
  getByCollege: (collegeId) => Promise.resolve({ success: true, data: [] }),
  create: (data) => Promise.resolve({ success: true, message: '创建成功' }),
  update: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  delete: (id) => Promise.resolve({ success: true, message: '删除成功' })
}

// 基础数据API - 班级
export const classApi = {
  getAll: () => Promise.resolve({ success: true, data: [] }),
  getById: (id) => Promise.resolve({ success: true, data: null }),
  getByMajor: (majorId) => Promise.resolve({ success: true, data: [] }),
  create: (data) => Promise.resolve({ success: true, message: '创建成功' }),
  update: (id, data) => Promise.resolve({ success: true, message: '更新成功' }),
  delete: (id) => Promise.resolve({ success: true, message: '删除成功' })
}

// 系统日志API
export const logApi = {
  getAll: (params) => Promise.resolve({ success: true, data: [] }),
  getById: (id) => Promise.resolve({ success: true, data: null }),
  getByUser: (username) => Promise.resolve({ success: true, data: [] }),
}

// 统计数据API
export const statisticsApi = {
  getOverview: () => Promise.resolve({ 
    data: { 
      success: true, 
      data: mockStatistics 
    } 
  }),
  getEmploymentRate: () => Promise.resolve({ 
    data: { 
      success: true, 
      data: { rate: '85.5', employed: 855, unemployed: 145 } 
    } 
  }),
  getCollegeEmployment: () => Promise.resolve({ 
    data: { 
      success: true, 
      data: [
        { name: '计算机学院', employed: 120, total: 140 },
        { name: '商学院', employed: 95, total: 120 },
        { name: '工程学院', employed: 88, total: 110 },
        { name: '艺术学院', employed: 65, total: 90 },
        { name: '外语学院', employed: 50, total: 70 }
      ]
    } 
  }),
  getMajorEmployment: () => Promise.resolve({ 
    data: { 
      success: true, 
      data: [
        { name: '软件工程', employed: 45, total: 50 },
        { name: '计算机科学', employed: 42, total: 48 },
        { name: '市场营销', employed: 38, total: 45 },
        { name: '工商管理', employed: 35, total: 42 },
        { name: '机械工程', employed: 33, total: 40 },
        { name: '土木工程', employed: 30, total: 38 },
        { name: '视觉设计', employed: 28, total: 35 },
        { name: '英语', employed: 25, total: 32 },
        { name: '电子信息', employed: 40, total: 45 },
        { name: '自动化', employed: 35, total: 40 }
      ]
    } 
  }),
  getPositionDistribution: () => Promise.resolve({ 
    data: { 
      success: true, 
      data: [
        { name: '软件开发', value: 120 },
        { name: '市场营销', value: 85 },
        { name: '产品设计', value: 65 },
        { name: '人力资源', value: 45 },
        { name: '财务管理', value: 55 },
        { name: '运营管理', value: 50 }
      ]
    } 
  }),
  getSalaryDistribution: () => Promise.resolve({ 
    data: { 
      success: true, 
      data: [
        { range: '5-8K', count: 150 },
        { range: '8-12K', count: 280 },
        { range: '12-15K', count: 180 },
        { range: '15-20K', count: 95 },
        { range: '20K以上', count: 45 }
      ]
    } 
  }),
  getMonthlyTrend: () => Promise.resolve({ 
    data: { 
      success: true, 
      data: [
        { month: '9月', employed: 45 },
        { month: '10月', employed: 78 },
        { month: '11月', employed: 95 },
        { month: '12月', employed: 85 },
        { month: '1月', employed: 120 },
        { month: '2月', employed: 95 },
        { month: '3月', employed: 145 },
        { month: '4月', employed: 110 },
        { month: '5月', employed: 130 },
        { month: '6月', employed: 150 }
      ]
    } 
  })
}

// 统计数据导出
export { mockStatistics }
