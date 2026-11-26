import request, { isBackendUnavailable } from '../utils/request'
import {
  STATUS_NAMES,
  computeMockStatistics,
  computeTeacherReports,
  getDb,
  nextId,
  resetMockDatabase,
  updateDb
} from './mock'

/**
 * Mode selection:
 * - Set `VITE_USE_MOCK=true` in `.env` to run pure frontend demo mode immediately.
 * - By default (`VITE_USE_MOCK !== 'true'`), calls go to the Spring Boot backend first and
 *   automatically fall back to the `localStorage`-persisted Mock Store when the backend is offline.
 */
const FORCE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

const ok = (data, message = '操作成功') => ({ success: true, message, data })
const fail = (message = '操作失败') => {
  const err = new Error(message)
  err.response = { data: { success: false, message } }
  throw err
}

async function withFallback(remoteCall, mockCall) {
  if (FORCE_MOCK) {
    return mockCall()
  }
  try {
    return await remoteCall()
  } catch (error) {
    if (isBackendUnavailable(error)) {
      return mockCall()
    }
    throw error
  }
}

// ---- Normalizers bridging backend JPA casing & view expectations ----

const normalizeEnvelope = (res, itemNormalizer = x => x) => {
  if (Array.isArray(res)) {
    return ok(res.map(itemNormalizer), '获取成功')
  }
  if (res && typeof res === 'object' && 'success' in res) {
    if (Array.isArray(res.data)) {
      return { ...res, data: res.data.map(itemNormalizer) }
    }
    if (res.data && typeof res.data === 'object') {
      return { ...res, data: itemNormalizer(res.data) }
    }
    return res
  }
  if (res && typeof res === 'object') {
    return ok(itemNormalizer(res), '获取成功')
  }
  return ok(res, '获取成功')
}

export const normalizePosition = (p = {}) => ({
  ...p,
  position_name: p.position_name ?? p.positionName ?? '',
  company_name: p.company_name ?? p.companyName ?? '',
  job_type: p.job_type ?? p.jobType ?? '',
  salary_min: p.salary_min ?? p.salaryMin ?? 0,
  salary_max: p.salary_max ?? p.salaryMax ?? 0,
  recruit_num: p.recruit_num ?? p.recruitNum ?? 1,
  create_time: p.create_time ?? p.createTime ?? p.createdAt ?? '',
  update_time: p.update_time ?? p.updateTime ?? ''
})

export const normalizeApplication = (a = {}) => {
  const resumeVal = a.resume ?? a.resume_file ?? ''
  return {
    ...a,
    student_id: a.student_id ?? a.studentId,
    position_id: a.position_id ?? a.positionId,
    company_id: a.company_id ?? a.companyId,
    position_name: a.position_name ?? a.positionName ?? '',
    company_name: a.company_name ?? a.companyName ?? '',
    student_name: a.student_name ?? a.studentName ?? '',
    student_phone: a.student_phone ?? a.studentPhone ?? '',
    student_email: a.student_email ?? a.studentEmail ?? '',
    student_college: a.student_college ?? a.studentCollege ?? '',
    student_major: a.student_major ?? a.studentMajor ?? '',
    student_grade: a.student_grade ?? a.studentGrade ?? '',
    student_class: a.student_class ?? a.studentClass ?? '',
    resume: resumeVal,
    resume_file: resumeVal,
    apply_time: a.apply_time ?? a.applyTime ?? '',
    status_name: a.status_name ?? a.statusName ?? STATUS_NAMES[a.status] ?? '未知'
  }
}

export const normalizeCompany = (c = {}) => ({
  ...c,
  company_name: c.company_name ?? c.companyName ?? '',
  companyName: c.companyName ?? c.company_name ?? '',
  contact_person: c.contact_person ?? c.contactPerson ?? '',
  audit_status: c.audit_status ?? c.auditStatus ?? 0,
  audit_remark: c.audit_remark ?? c.auditRemark ?? '',
  create_time: c.create_time ?? c.createTime ?? ''
})

export const normalizeStudent = (s = {}) => ({
  ...s,
  student_id: s.student_id ?? s.studentId ?? '',
  class: s.class ?? s.className ?? '',
  create_time: s.create_time ?? s.createTime ?? ''
})

export const normalizeEmploymentInfo = (item = {}) => {
  const cover = item.coverImage ?? item.cover_image ?? ''
  const created = item.createdAt ?? item.created_at ?? item.createTime ?? item.create_time ?? ''
  const type = item.infoType ?? item.info_type ?? '行业动态'
  const author = item.authorName ?? item.author_name ?? '管理员'
  const views = item.viewCount ?? item.view_count ?? 0
  return {
    ...item,
    infoType: type,
    info_type: type,
    coverImage: cover,
    cover_image: cover,
    authorName: author,
    author_name: author,
    createdAt: created,
    created_at: created,
    create_time: created,
    viewCount: views,
    view_count: views
  }
}

export const normalizeGuidance = (g = {}) => {
  const cover = g.cover_image ?? g.coverImage ?? ''
  const created = g.created_at ?? g.createdAt ?? g.create_time ?? g.createTime ?? ''
  const teacherName = g.teacher_name ?? g.teacherName ?? g.author_name ?? '就业导师'
  const views = g.view_count ?? g.viewCount ?? 0
  const plainSummary = g.summary || (g.content ? String(g.content).replace(/<[^>]+>/g, '').slice(0, 90) : '')
  return {
    ...g,
    summary: plainSummary,
    cover_image: cover,
    coverImage: cover,
    teacher_id: g.teacher_id ?? g.teacherId,
    teacher_name: teacherName,
    author_name: g.author_name ?? teacherName,
    view_count: views,
    viewCount: views,
    created_at: created,
    createdAt: created,
    create_time: created
  }
}

export const normalizeAnnouncement = (a = {}) => {
  const cover = a.cover_image ?? a.coverImage ?? ''
  const created = a.created_at ?? a.createdAt ?? a.create_time ?? a.createTime ?? ''
  const author = a.author_name ?? a.authorName ?? '系统管理员'
  const views = a.view_count ?? a.viewCount ?? 0
  return {
    ...a,
    cover_image: cover,
    coverImage: cover,
    author_name: author,
    authorName: author,
    is_top: a.is_top ?? a.isTop ?? 0,
    view_count: views,
    viewCount: views,
    created_at: created,
    createdAt: created,
    create_time: created
  }
}

export const normalizeJobFair = (f = {}) => {
  const fairTime = f.fairTime ?? f.fair_time ?? ''
  const endTime = f.endTime ?? f.end_time ?? ''
  const maxP = f.maxParticipants ?? f.max_participants ?? 0
  const curP = f.currentParticipants ?? f.current_participants ?? 0
  const contactPhone = f.contact_phone ?? f.contactPhone ?? ''
  const created = f.createdAt ?? f.create_time ?? f.createTime ?? ''
  return {
    ...f,
    fairTime,
    fair_time: fairTime,
    endTime,
    end_time: endTime,
    maxParticipants: maxP,
    max_participants: maxP,
    currentParticipants: curP,
    current_participants: curP,
    contact_phone: contactPhone,
    contactPhone,
    createdAt: created,
    create_time: created,
    registered_keys: Array.isArray(f.registered_keys) ? f.registered_keys : []
  }
}

export const normalizeMessage = (m = {}) => {
  const title = m.title ?? m.subject ?? '咨询留言'
  const author = m.authorName ?? m.name ?? m.student_name ?? '匿名用户'
  const type = m.type ?? '就业咨询'
  const statusVal = m.status !== undefined ? m.status : (m.is_replied ?? m.isReplied ?? 0)
  const created = m.createdAt ?? m.create_time ?? m.createTime ?? ''
  const replied = m.repliedAt ?? m.reply_time ?? m.replyTime ?? ''
  return {
    ...m,
    title,
    subject: title,
    type,
    authorName: author,
    name: author,
    student_name: m.student_name ?? author,
    user_id: m.user_id ?? m.userId,
    user_type: m.user_type ?? m.userType ?? 'student',
    is_replied: m.is_replied ?? m.isReplied ?? (m.reply ? 1 : statusVal),
    status: statusVal,
    createdAt: created,
    create_time: created,
    repliedAt: replied,
    reply_time: replied
  }
}

const normalizeStudentGuidance = (n = {}) => {
  const created = n.create_time ?? n.createTime ?? n.createdAt ?? ''
  return {
    ...n,
    student_id: n.student_id ?? n.studentId,
    student_name: n.student_name ?? n.studentName ?? '',
    teacher_id: n.teacher_id ?? n.teacherId,
    teacher_name: n.teacher_name ?? n.teacherName ?? '',
    guidance_type: n.guidance_type ?? n.guidanceType ?? '就业指导',
    follow_up_status: n.follow_up_status ?? n.followUpStatus ?? 0,
    next_follow_time: n.next_follow_time ?? n.nextFollowTime ?? '',
    create_time: created
  }
}

const enrichDictionaries = (db, type, items) => {
  const collegesById = new Map((db.colleges || []).map(c => [c.id, c.name]))
  const majorsById = new Map((db.majors || []).map(m => [m.id, m.name]))
  return items.map(item => ({
    ...item,
    create_time: item.create_time ?? item.createTime ?? '',
    college_id: item.college_id ?? item.collegeId,
    college_name: type === 'major'
      ? (item.college_name || collegesById.get(item.college_id ?? item.collegeId) || '-')
      : item.college_name,
    major_id: item.major_id ?? item.majorId,
    major_name: type === 'class'
      ? (item.major_name || majorsById.get(item.major_id ?? item.majorId) || '-')
      : item.major_name
  }))
}

const applyLimit = (list, params) => {
  if (params?.limit && Number(params.limit) > 0) {
    return list.slice(0, Number(params.limit))
  }
  return list
}

const appendLog = (db, username, userType, operation, module, description) => {
  db.logs = db.logs || []
  db.logs.unshift({
    id: nextId(db.logs),
    username,
    userType,
    operation,
    module,
    ip: '127.0.0.1',
    description,
    status: 1,
    executionTime: 10,
    create_time: new Date().toISOString()
  })
}

const buildApplicationDTO = (db, app) => {
  const student = (db.students || []).find(s => s.id === app.student_id)
  const position = (db.positions || []).find(p => p.id === app.position_id)
  const company = (db.companies || []).find(c => c.id === (app.company_id || position?.company_id))
  return normalizeApplication({
    ...app,
    position_name: app.position_name || position?.position_name || '未知职位',
    company_id: app.company_id || position?.company_id,
    company_name: app.company_name || company?.company_name || position?.company_name || '未知企业',
    student_name: app.student_name || student?.name || '未知学生',
    student_gender: app.student_gender || student?.gender || '',
    student_phone: app.student_phone || student?.phone || '',
    student_email: app.student_email || student?.email || '',
    student_college: app.student_college || student?.college || '',
    student_major: app.student_major || student?.major || '',
    student_grade: app.student_grade || student?.grade || '',
    student_class: app.student_class || student?.class || '',
    status_name: STATUS_NAMES[app.status] || '未知'
  })
}

const userApiTargets = {
  student: '/students',
  company: '/companies',
  teacher: '/teachers',
  admin: '/admins'
}

// =====================================================================
// Exported API Clients
// =====================================================================

export const studentApi = {
  login: (data) => withFallback(
    async () => normalizeEnvelope(await request.post('/students/login', data), normalizeStudent),
    () => {
      const db = getDb()
      const student = db.students.find(s => s.student_id === data.student_id)
      const expected = db.passwords.student[data.student_id]
      if (!student || !data.password || expected !== data.password) {
        return fail('学号或密码错误（演示密码：123456）')
      }
      if (student.status === 0) return fail('该账号已被禁用，请联系管理员')
      return { ...ok(normalizeStudent(student), '登录成功'), token: `mock-student-${student.id}` }
    }
  ),
  register: (data) => withFallback(
    async () => normalizeEnvelope(await request.post('/students/register', data), normalizeStudent),
    () => updateDb(db => {
      if (!data.student_id || !data.password) return fail('学号和密码不能为空')
      if (db.students.some(s => s.student_id === data.student_id)) return fail('学号已存在')
      const created = {
        id: nextId(db.students),
        student_id: data.student_id,
        name: data.name || data.student_id,
        gender: data.gender || '男',
        phone: data.phone || '',
        email: data.email || '',
        major: data.major || '计算机科学与技术',
        grade: data.grade || '2022级',
        class: data.class || '计科2201班',
        college: data.college || '计算机科学与技术学院',
        resume: '',
        status: 1,
        create_time: new Date().toISOString()
      }
      db.students.push(created)
      db.passwords.student[created.student_id] = data.password
      appendLog(db, created.student_id, 'student', '学生注册', '用户管理', `学生“${created.name}”完成注册`)
      return ok(normalizeStudent(created), '注册成功')
    })
  ),
  getProfile: (id) => withFallback(
    async () => normalizeEnvelope(await request.get(`/students/profile/${id}`), normalizeStudent),
    () => {
      const student = getDb().students.find(s => s.id === Number(id))
      return student ? ok(normalizeStudent(student)) : fail('学生不存在')
    }
  ),
  updateProfile: (id, data) => withFallback(
    async () => normalizeEnvelope(await request.put(`/students/profile/${id}`, data), normalizeStudent),
    () => updateDb(db => {
      const idx = db.students.findIndex(s => s.id === Number(id))
      if (idx === -1) return fail('学生不存在')
      db.students[idx] = { ...db.students[idx], ...data, id: Number(id) }
      return ok(normalizeStudent(db.students[idx]), '更新成功')
    })
  ),
  getAll: () => withFallback(
    async () => {
      const db = getDb()
      const res = normalizeEnvelope(await request.get('/students'), normalizeStudent)
      const apps = db.applications || []
      return {
        ...res,
        data: (res.data || []).map(s => ({
          ...s,
          application_count: s.application_count ?? apps.filter(a => a.student_id === s.id).length
        }))
      }
    },
    () => {
      const db = getDb()
      const enriched = db.students.map(s => ({
        ...normalizeStudent(s),
        application_count: db.applications.filter(a => a.student_id === s.id).length
      }))
      return ok(enriched)
    }
  ),
  search: (params = {}) => withFallback(
    async () => normalizeEnvelope(await request.get('/students/search', { params }), normalizeStudent),
    () => {
      const kw = (params.keyword || '').trim().toLowerCase()
      const major = (params.major || '').trim()
      const college = (params.college || '').trim()
      const list = getDb().students.filter(s => {
        if (s.status === 0) return false
        if (major && s.major !== major) return false
        if (college && s.college !== college) return false
        if (kw) {
          const blob = `${s.name} ${s.major} ${s.college} ${s.resume}`.toLowerCase()
          return blob.includes(kw)
        }
        return true
      })
      return ok(list.map(normalizeStudent), '搜索成功')
    }
  )
}

export const companyApi = {
  login: (data) => withFallback(
    async () => normalizeEnvelope(await request.post('/companies/login', data), normalizeCompany),
    () => {
      const db = getDb()
      const company = db.companies.find(c => c.username === data.username)
      const expected = db.passwords.company[data.username]
      if (!company || !data.password || expected !== data.password) {
        return fail('用户名或密码错误（演示密码：123456）')
      }
      if (company.status === 0) return fail('该企业账号已被禁用，请联系管理员')
      return { ...ok(normalizeCompany(company), '登录成功'), token: `mock-company-${company.id}` }
    }
  ),
  register: (data) => withFallback(
    async () => normalizeEnvelope(await request.post('/companies/register', data), normalizeCompany),
    () => updateDb(db => {
      if (!data.username || !data.password) return fail('用户名和密码不能为空')
      if (db.companies.some(c => c.username === data.username)) return fail('用户名已存在')
      const created = {
        id: nextId(db.companies),
        company_name: data.company_name || data.username,
        username: data.username,
        contact_person: data.contact_person || '',
        phone: data.phone || '',
        email: data.email || '',
        address: data.address || '',
        description: data.description || '',
        audit_status: 0,
        audit_remark: '',
        status: 1,
        create_time: new Date().toISOString()
      }
      db.companies.push(created)
      db.passwords.company[created.username] = data.password
      appendLog(db, created.username, 'company', '企业注册', '企业管理', `企业“${created.company_name}”提交注册申请`)
      return ok(normalizeCompany(created), '注册成功')
    })
  ),
  getProfile: (id) => withFallback(
    async () => normalizeEnvelope(await request.get(`/companies/profile/${id}`), normalizeCompany),
    () => {
      const company = getDb().companies.find(c => c.id === Number(id))
      return company ? ok(normalizeCompany(company)) : fail('企业不存在')
    }
  ),
  updateProfile: (id, data) => withFallback(
    async () => normalizeEnvelope(await request.put(`/companies/profile/${id}`, data), normalizeCompany),
    () => updateDb(db => {
      const idx = db.companies.findIndex(c => c.id === Number(id))
      if (idx === -1) return fail('企业不存在')
      db.companies[idx] = { ...db.companies[idx], ...data, id: Number(id) }
      return ok(normalizeCompany(db.companies[idx]), '更新成功')
    })
  ),
  getAll: () => withFallback(
    async () => normalizeEnvelope(await request.get('/companies'), normalizeCompany),
    () => ok(getDb().companies.map(normalizeCompany))
  ),
  getPendingAudit: () => withFallback(
    async () => normalizeEnvelope(await request.get('/companies/pending-audit'), normalizeCompany),
    () => ok(getDb().companies.filter(c => c.audit_status === 0).map(normalizeCompany))
  )
}

export const teacherApi = {
  login: (data) => withFallback(
    async () => request.post('/teachers/login', data),
    () => {
      const db = getDb()
      const teacher = db.teachers.find(t => t.username === data.username)
      const expected = db.passwords.teacher[data.username]
      if (!teacher || !data.password || expected !== data.password) {
        return fail('用户名或密码错误（演示密码：teacher123）')
      }
      if (teacher.status === 0) return fail('该账号已被禁用，请联系管理员')
      return { ...ok({ ...teacher }, '登录成功'), token: `mock-teacher-${teacher.id}` }
    }
  ),
  getAll: () => withFallback(
    async () => normalizeEnvelope(await request.get('/teachers')),
    () => ok(getDb().teachers)
  ),
  updateProfile: (id, data) => withFallback(
    async () => request.put(`/teachers/${id}`, data),
    () => updateDb(db => {
      const idx = db.teachers.findIndex(t => t.id === Number(id))
      if (idx === -1) return fail('教师不存在')
      db.teachers[idx] = { ...db.teachers[idx], ...data, id: Number(id) }
      return ok(db.teachers[idx], '更新成功')
    })
  ),
  getGuidanceNotes: (teacherId) => withFallback(
    async () => {
      const url = teacherId ? `/student-guidance/teacher/${teacherId}` : '/student-guidance'
      return normalizeEnvelope(await request.get(url), normalizeStudentGuidance)
    },
    () => {
      const list = getDb().studentGuidance
      const filtered = teacherId ? list.filter(n => n.teacher_id === Number(teacherId)) : list
      return ok(filtered.map(normalizeStudentGuidance))
    }
  ),
  addGuidanceNote: (data) => withFallback(
    async () => normalizeEnvelope(await request.post('/student-guidance', data), normalizeStudentGuidance),
    () => updateDb(db => {
      const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
      const stu = db.students.find(s => s.id === Number(data.student_id ?? data.studentId))
      const created = normalizeStudentGuidance({
        ...data,
        id: nextId(db.studentGuidance),
        student_id: Number(data.student_id ?? data.studentId),
        student_name: data.student_name || stu?.name || '',
        teacher_id: Number(data.teacher_id ?? data.teacherId ?? userInfo.id ?? 1),
        teacher_name: data.teacher_name || userInfo.name || '李明',
        create_time: new Date().toISOString()
      })
      db.studentGuidance.unshift(created)
      return ok(created, '添加指导记录成功')
    })
  ),
  batchAddGuidance: (data) => withFallback(
    async () => {
      const payload = {
        studentIds: data.studentIds || data.student_ids || [],
        teacherId: data.teacherId || data.teacher_id || JSON.parse(localStorage.getItem('userInfo') || '{}').id || 1,
        teacherName: data.teacherName || data.teacher_name || JSON.parse(localStorage.getItem('userInfo') || '{}').name || '教师',
        guidanceType: data.guidanceType || data.guidance_type || '就业指导',
        content: data.content
      }
      return request.post('/student-guidance/batch', payload)
    },
    () => updateDb(db => {
      const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
      const ids = data.student_ids || data.studentIds || []
      const created = ids.map(sid => {
        const stu = db.students.find(s => s.id === Number(sid))
        const item = normalizeStudentGuidance({
          id: nextId(db.studentGuidance),
          student_id: Number(sid),
          student_name: stu?.name || `学生${sid}`,
          teacher_id: Number(data.teacher_id || userInfo.id || 1),
          teacher_name: data.teacher_name || userInfo.name || '李明',
          guidance_type: data.guidance_type || data.guidanceType || '就业指导',
          content: data.content,
          follow_up_status: data.follow_up_status ?? 0,
          next_follow_time: data.next_follow_time || '',
          create_time: new Date().toISOString()
        })
        db.studentGuidance.unshift(item)
        return item
      })
      return ok(created, '批量添加成功')
    })
  ),
  updateGuidanceNote: (id, data) => withFallback(
    async () => normalizeEnvelope(await request.put(`/student-guidance/${id}`, data), normalizeStudentGuidance),
    () => updateDb(db => {
      const idx = db.studentGuidance.findIndex(n => n.id === Number(id))
      if (idx === -1) return fail('记录不存在')
      db.studentGuidance[idx] = normalizeStudentGuidance({ ...db.studentGuidance[idx], ...data, id: Number(id) })
      return ok(db.studentGuidance[idx], '更新成功')
    })
  ),
  deleteGuidanceNote: (id) => withFallback(
    async () => request.delete(`/student-guidance/${id}`),
    () => updateDb(db => {
      db.studentGuidance = db.studentGuidance.filter(n => n.id !== Number(id))
      return ok(null, '删除成功')
    })
  ),
  getReports: () => withFallback(
    async () => {
      const res = await request.get('/statistics/overview')
      const d = res?.data || {}
      const total = d.studentCount || 0
      const employed = d.employedCount || 0
      return ok({
        totalStudents: total,
        employed,
        seeking: Math.max(0, total - employed),
        rate: total > 0 ? Math.round((employed / total) * 100) : 0
      })
    },
    () => ok(computeTeacherReports(getDb()))
  )
}

export const adminApi = {
  login: (data) => withFallback(
    async () => request.post('/admins/login', data),
    () => {
      const db = getDb()
      const admin = db.admins.find(a => a.username === data.username)
      const expected = db.passwords.admin[data.username]
      if (!admin || !data.password || expected !== data.password) {
        return fail('用户名或密码错误（演示密码：admin123）')
      }
      return { ...ok({ ...admin }, '登录成功'), token: `mock-admin-${admin.id}` }
    }
  ),
  getAll: () => withFallback(
    async () => normalizeEnvelope(await request.get('/admins')),
    () => ok(getDb().admins)
  ),
  getStatistics: () => withFallback(
    async () => {
      const res = await request.get('/statistics/overview')
      const d = res?.data || {}
      let teachersLen = 0
      try {
        const tRes = await request.get('/teachers')
        teachersLen = (tRes?.data || []).length
      } catch {
        teachersLen = (getDb().teachers || []).length
      }
      return ok({
        students: d.studentCount ?? 0,
        companies: d.companyCount ?? 0,
        teachers: teachersLen,
        jobs: d.positionCount ?? 0
      })
    },
    () => ok(computeMockStatistics(getDb()).adminDashboardStats)
  ),
  auditCompany: (companyId, data) => withFallback(
    async () => normalizeEnvelope(await request.put(`/companies/audit/${companyId}`, data), normalizeCompany),
    () => updateDb(db => {
      const idx = db.companies.findIndex(c => c.id === Number(companyId))
      if (idx === -1) return fail('企业不存在')
      db.companies[idx] = {
        ...db.companies[idx],
        audit_status: Number(data.audit_status),
        audit_remark: data.audit_remark || ''
      }
      appendLog(db, 'admin', 'admin', '企业资质审核', '审核管理',
        `审核企业“${db.companies[idx].company_name}”状态为 ${Number(data.audit_status) === 1 ? '通过' : '拒绝'}`)
      return ok(normalizeCompany(db.companies[idx]), '审核成功')
    })
  ),
  updateUserStatus: (userId, status, userType) => withFallback(
    async () => {
      const base = userApiTargets[userType] || '/students'
      return request.put(`${base}/${userId}/status`, { status })
    },
    () => updateDb(db => {
      const collection = { student: 'students', company: 'companies', teacher: 'teachers', admin: 'admins' }[userType]
      const list = db[collection] || []
      const idx = list.findIndex(u => u.id === Number(userId))
      if (idx === -1) return fail('用户不存在')
      list[idx].status = Number(status)
      return ok(list[idx], '状态更新成功')
    })
  ),
  deleteUser: (userId, userType) => withFallback(
    async () => {
      const base = userApiTargets[userType] || '/students'
      return request.delete(`${base}/${userId}`)
    },
    () => updateDb(db => {
      const collection = { student: 'students', company: 'companies', teacher: 'teachers', admin: 'admins' }[userType]
      db[collection] = (db[collection] || []).filter(u => u.id !== Number(userId))
      return ok(null, '删除成功')
    })
  ),
  getColleges: () => withFallback(
    async () => normalizeEnvelope(await request.get('/colleges'), c => ({ ...c, create_time: c.create_time ?? c.createTime ?? '' })),
    () => ok(enrichDictionaries(getDb(), 'college', getDb().colleges))
  ),
  addCollege: (data) => withFallback(
    async () => request.post('/colleges', data),
    () => updateDb(db => {
      const created = { ...data, id: nextId(db.colleges), status: 1, create_time: new Date().toISOString() }
      db.colleges.push(created)
      return ok(created, '创建成功')
    })
  ),
  updateCollege: (id, data) => withFallback(
    async () => request.put(`/colleges/${id}`, data),
    () => updateDb(db => {
      const idx = db.colleges.findIndex(c => c.id === Number(id))
      if (idx === -1) return fail('学院不存在')
      db.colleges[idx] = { ...db.colleges[idx], ...data, id: Number(id) }
      return ok(db.colleges[idx], '更新成功')
    })
  ),
  deleteCollege: (id) => withFallback(
    async () => request.delete(`/colleges/${id}`),
    () => updateDb(db => {
      db.colleges = db.colleges.filter(c => c.id !== Number(id))
      return ok(null, '删除成功')
    })
  ),
  getMajors: () => withFallback(
    async () => {
      const res = normalizeEnvelope(await request.get('/majors'))
      return { ...res, data: enrichDictionaries(getDb(), 'major', res.data || []) }
    },
    () => ok(enrichDictionaries(getDb(), 'major', getDb().majors))
  ),
  addMajor: (data) => withFallback(
    async () => request.post('/majors', { ...data, collegeId: data.college_id ?? data.collegeId }),
    () => updateDb(db => {
      const cid = Number(data.college_id ?? data.collegeId)
      const college = db.colleges.find(c => c.id === cid)
      const created = {
        ...data,
        id: nextId(db.majors),
        college_id: cid,
        college_name: college?.name || '-',
        status: 1,
        create_time: new Date().toISOString()
      }
      db.majors.push(created)
      return ok(created, '创建成功')
    })
  ),
  updateMajor: (id, data) => withFallback(
    async () => request.put(`/majors/${id}`, { ...data, collegeId: data.college_id ?? data.collegeId }),
    () => updateDb(db => {
      const idx = db.majors.findIndex(m => m.id === Number(id))
      if (idx === -1) return fail('专业不存在')
      db.majors[idx] = { ...db.majors[idx], ...data, id: Number(id) }
      return ok(db.majors[idx], '更新成功')
    })
  ),
  deleteMajor: (id) => withFallback(
    async () => request.delete(`/majors/${id}`),
    () => updateDb(db => {
      db.majors = db.majors.filter(m => m.id !== Number(id))
      return ok(null, '删除成功')
    })
  ),
  getClasses: () => withFallback(
    async () => {
      const res = normalizeEnvelope(await request.get('/classes'))
      return { ...res, data: enrichDictionaries(getDb(), 'class', res.data || []) }
    },
    () => ok(enrichDictionaries(getDb(), 'class', getDb().classes))
  ),
  addClass: (data) => withFallback(
    async () => request.post('/classes', { ...data, majorId: data.major_id ?? data.majorId }),
    () => updateDb(db => {
      const mid = Number(data.major_id ?? data.majorId)
      const major = db.majors.find(m => m.id === mid)
      const created = {
        ...data,
        id: nextId(db.classes),
        major_id: mid,
        major_name: major?.name || '-',
        status: 1,
        create_time: new Date().toISOString()
      }
      db.classes.push(created)
      return ok(created, '创建成功')
    })
  ),
  updateClass: (id, data) => withFallback(
    async () => request.put(`/classes/${id}`, { ...data, majorId: data.major_id ?? data.majorId }),
    () => updateDb(db => {
      const idx = db.classes.findIndex(c => c.id === Number(id))
      if (idx === -1) return fail('班级不存在')
      db.classes[idx] = { ...db.classes[idx], ...data, id: Number(id) }
      return ok(db.classes[idx], '更新成功')
    })
  ),
  deleteClass: (id) => withFallback(
    async () => request.delete(`/classes/${id}`),
    () => updateDb(db => {
      db.classes = db.classes.filter(c => c.id !== Number(id))
      return ok(null, '删除成功')
    })
  )
}

export const positionApi = {
  getAll: (params = {}) => withFallback(
    async () => {
      const res = normalizeEnvelope(await request.get('/positions', { params }), normalizePosition)
      return { ...res, data: applyLimit(res.data || [], params) }
    },
    () => {
      const kw = (params.keyword || '').trim().toLowerCase()
      const jobType = (params.job_type || '').trim()
      const location = (params.location || '').trim().toLowerCase()
      const list = getDb().positions.filter(p => {
        if (kw) {
          const text = `${p.position_name} ${p.company_name} ${p.description} ${p.requirements}`.toLowerCase()
          if (!text.includes(kw)) return false
        }
        if (jobType && p.job_type !== jobType) return false
        if (location && !(p.location || '').toLowerCase().includes(location)) return false
        return true
      }).map(normalizePosition)
      return ok(applyLimit(list, params), '获取成功')
    }
  ),
  getById: (id) => withFallback(
    async () => normalizeEnvelope(await request.get(`/positions/${id}`), normalizePosition),
    () => {
      const db = getDb()
      const pos = db.positions.find(p => p.id === Number(id))
      if (!pos) return fail('职位不存在')
      const company = db.companies.find(c => c.id === pos.company_id)
      return ok(normalizePosition({ ...pos, company_address: company?.address || pos.location }))
    }
  ),
  getByCompanyId: (companyId) => withFallback(
    async () => normalizeEnvelope(await request.get(`/positions/company/${companyId}`), normalizePosition),
    () => ok(getDb().positions.filter(p => p.company_id === Number(companyId)).map(normalizePosition))
  ),
  create: (data) => withFallback(
    async () => normalizeEnvelope(await request.post('/positions', data), normalizePosition),
    () => updateDb(db => {
      const company = db.companies.find(c => c.id === Number(data.company_id))
      const created = normalizePosition({
        ...data,
        id: nextId(db.positions),
        company_id: Number(data.company_id),
        company_name: data.company_name || company?.company_name || '合作企业',
        salary_min: Number(data.salary_min || 0),
        salary_max: Number(data.salary_max || 0),
        recruit_num: Number(data.recruit_num || 1),
        status: data.status ?? 1,
        create_time: new Date().toISOString()
      })
      db.positions.unshift(created)
      appendLog(db, company?.username || 'company', 'company', '发布职位', '职位管理', `发布了“${created.position_name}”`)
      return ok(created, '创建成功')
    })
  ),
  update: (id, data) => withFallback(
    async () => normalizeEnvelope(await request.put(`/positions/${id}`, data), normalizePosition),
    () => updateDb(db => {
      const idx = db.positions.findIndex(p => p.id === Number(id))
      if (idx === -1) return fail('职位不存在')
      db.positions[idx] = normalizePosition({ ...db.positions[idx], ...data, id: Number(id) })
      return ok(db.positions[idx], '更新成功')
    })
  ),
  delete: (id) => withFallback(
    async () => request.delete(`/positions/${id}`),
    () => updateDb(db => {
      db.positions = db.positions.filter(p => p.id !== Number(id))
      return ok(null, '删除成功')
    })
  )
}

export const applicationApi = {
  apply: (data) => withFallback(
    async () => {
      const payload = { ...data, resume: data.resume || data.resume_file || '' }
      return normalizeEnvelope(await request.post('/applications', payload), normalizeApplication)
    },
    () => updateDb(db => {
      const sid = Number(data.student_id)
      const pid = Number(data.position_id)
      if (db.applications.some(a => a.student_id === sid && a.position_id === pid)) {
        return fail('您已投递该职位')
      }
      const created = buildApplicationDTO(db, {
        id: nextId(db.applications),
        student_id: sid,
        position_id: pid,
        company_id: Number(data.company_id),
        resume: data.resume || data.resume_file || '',
        status: 1,
        apply_time: new Date().toISOString()
      })
      db.applications.unshift(created)
      appendLog(db, String(sid), 'student', '投递简历', '求职管理', `投递了职位“${created.position_name}”`)
      return ok(created, '投递成功')
    })
  ),
  getByStudentId: (studentId) => withFallback(
    async () => normalizeEnvelope(await request.get(`/applications/student/${studentId}`), normalizeApplication),
    () => {
      const db = getDb()
      const list = db.applications
        .filter(a => a.student_id === Number(studentId))
        .map(a => buildApplicationDTO(db, a))
      return ok(list)
    }
  ),
  getByCompanyId: (companyId) => withFallback(
    async () => normalizeEnvelope(await request.get(`/applications/company/${companyId}`), normalizeApplication),
    () => {
      const db = getDb()
      const list = db.applications
        .filter(a => a.company_id === Number(companyId))
        .map(a => buildApplicationDTO(db, a))
      return ok(list)
    }
  ),
  updateStatus: (id, data) => withFallback(
    async () => normalizeEnvelope(await request.put(`/applications/${id}`, data), normalizeApplication),
    () => updateDb(db => {
      const idx = db.applications.findIndex(a => a.id === Number(id))
      if (idx === -1) return fail('投递记录不存在')
      const newStatus = Number(data.status)
      db.applications[idx].status = newStatus
      db.applications[idx].status_name = STATUS_NAMES[newStatus] || '未知'
      if (newStatus === 5) {
        const app = db.applications[idx]
        const stuIdx = db.students.findIndex(s => s.id === app.student_id)
        if (stuIdx !== -1) db.students[stuIdx].status = 2
        if (!db.employmentRecords.some(r => r.student_id === app.student_id && r.position_id === app.position_id)) {
          const pos = db.positions.find(p => p.id === app.position_id)
          db.employmentRecords.unshift({
            id: nextId(db.employmentRecords),
            student_id: app.student_id,
            student_name: app.student_name || db.students[stuIdx]?.name || '',
            company_id: app.company_id,
            company_name: app.company_name || '',
            position_id: app.position_id,
            position_name: app.position_name || pos?.position_name || '',
            employment_status: 1,
            sign_date: new Date().toISOString(),
            salary: pos?.salary_min || 12000,
            contract_period: '3年',
            remarks: '系统录用后自动生成',
            create_time: new Date().toISOString()
          })
        }
      }
      return ok(buildApplicationDTO(db, db.applications[idx]), '状态更新成功')
    })
  ),
  cancel: (id) => withFallback(
    async () => request.delete(`/applications/${id}`),
    () => updateDb(db => {
      db.applications = db.applications.filter(a => a.id !== Number(id))
      return ok(null, '已取消投递')
    })
  ),
  view: (id) => withFallback(
    async () => normalizeEnvelope(await request.put(`/applications/${id}/view`), normalizeApplication),
    () => applicationApi.updateStatus(id, { status: 2 })
  ),
  invite: (id) => withFallback(
    async () => normalizeEnvelope(await request.put(`/applications/${id}/invite`), normalizeApplication),
    () => applicationApi.updateStatus(id, { status: 3 })
  ),
  reject: (id) => withFallback(
    async () => normalizeEnvelope(await request.put(`/applications/${id}/reject`), normalizeApplication),
    () => applicationApi.updateStatus(id, { status: 6 })
  ),
  rejectInterview: (id) => withFallback(
    async () => normalizeEnvelope(await request.put(`/applications/${id}/reject-interview`), normalizeApplication),
    () => applicationApi.updateStatus(id, { status: 6 })
  ),
  accept: (id) => withFallback(
    async () => normalizeEnvelope(await request.put(`/applications/${id}/accept`), normalizeApplication),
    () => applicationApi.updateStatus(id, { status: 4 })
  ),
  hire: (id) => withFallback(
    async () => normalizeEnvelope(await request.put(`/applications/${id}/hire`), normalizeApplication),
    () => applicationApi.updateStatus(id, { status: 5 })
  )
}

export const guidanceApi = {
  getAll: (params = {}) => withFallback(
    async () => {
      const res = normalizeEnvelope(await request.get('/guidance', { params }), normalizeGuidance)
      const kw = (params.keyword || '').trim().toLowerCase()
      const filtered = kw
        ? (res.data || []).filter(g => `${g.title} ${g.content} ${g.summary}`.toLowerCase().includes(kw))
        : (res.data || [])
      return { ...res, data: applyLimit(filtered, params) }
    },
    () => {
      const kw = (params.keyword || '').trim().toLowerCase()
      const category = (params.category || '').trim()
      const list = getDb().guidance
        .filter(g => {
          if (category && g.category !== category) return false
          if (kw && !`${g.title} ${g.content} ${g.summary}`.toLowerCase().includes(kw)) return false
          return true
        })
        .map(normalizeGuidance)
      return ok(applyLimit(list, params))
    }
  ),
  getById: (id) => withFallback(
    async () => normalizeEnvelope(await request.get(`/guidance/${id}`), normalizeGuidance),
    () => updateDb(db => {
      const idx = db.guidance.findIndex(g => g.id === Number(id))
      if (idx === -1) return fail('指导文章不存在')
      db.guidance[idx].view_count = (db.guidance[idx].view_count || 0) + 1
      return ok(normalizeGuidance(db.guidance[idx]))
    })
  ),
  create: (data) => withFallback(
    async () => normalizeEnvelope(await request.post('/guidance', data), normalizeGuidance),
    () => updateDb(db => {
      const created = normalizeGuidance({
        ...data,
        id: nextId(db.guidance),
        author_name: data.author_name || data.teacher_name || '就业导师',
        view_count: 0,
        status: 1,
        create_time: new Date().toISOString()
      })
      db.guidance.unshift(created)
      return ok(created, '发布成功')
    })
  ),
  update: (id, data) => withFallback(
    async () => normalizeEnvelope(await request.put(`/guidance/${id}`, data), normalizeGuidance),
    () => updateDb(db => {
      const idx = db.guidance.findIndex(g => g.id === Number(id))
      if (idx === -1) return fail('指导文章不存在')
      db.guidance[idx] = normalizeGuidance({ ...db.guidance[idx], ...data, id: Number(id) })
      return ok(db.guidance[idx], '更新成功')
    })
  ),
  delete: (id) => withFallback(
    async () => request.delete(`/guidance/${id}`),
    () => updateDb(db => {
      db.guidance = db.guidance.filter(g => g.id !== Number(id))
      return ok(null, '删除成功')
    })
  )
}

export const employmentInfoApi = {
  getAll: (params = {}) => withFallback(
    async () => {
      const res = normalizeEnvelope(await request.get('/employment-info', { params }), normalizeEmploymentInfo)
      return { ...res, data: applyLimit(res.data || [], params) }
    },
    () => {
      const infoType = (params.infoType || params.info_type || '').trim()
      const kw = (params.keyword || '').trim().toLowerCase()
      const list = getDb().employmentInfos
        .filter(item => {
          if (infoType && item.info_type !== infoType) return false
          if (kw && !`${item.title} ${item.content}`.toLowerCase().includes(kw)) return false
          return true
        })
        .map(normalizeEmploymentInfo)
      return ok(applyLimit(list, params))
    }
  ),
  getById: (id) => withFallback(
    async () => normalizeEnvelope(await request.get(`/employment-info/${id}`), normalizeEmploymentInfo),
    () => updateDb(db => {
      const idx = db.employmentInfos.findIndex(i => i.id === Number(id))
      if (idx === -1) return fail('就业信息不存在')
      db.employmentInfos[idx].view_count = (db.employmentInfos[idx].view_count || 0) + 1
      return ok(normalizeEmploymentInfo(db.employmentInfos[idx]))
    })
  ),
  create: (data) => withFallback(
    async () => normalizeEnvelope(await request.post('/employment-info', data), normalizeEmploymentInfo),
    () => updateDb(db => {
      const created = normalizeEmploymentInfo({ ...data, id: nextId(db.employmentInfos), status: 1, create_time: new Date().toISOString() })
      db.employmentInfos.unshift(created)
      return ok(created, '发布成功')
    })
  ),
  update: (id, data) => withFallback(
    async () => normalizeEnvelope(await request.put(`/employment-info/${id}`, data), normalizeEmploymentInfo),
    () => updateDb(db => {
      const idx = db.employmentInfos.findIndex(i => i.id === Number(id))
      if (idx === -1) return fail('信息不存在')
      db.employmentInfos[idx] = normalizeEmploymentInfo({ ...db.employmentInfos[idx], ...data, id: Number(id) })
      return ok(db.employmentInfos[idx], '更新成功')
    })
  ),
  delete: (id) => withFallback(
    async () => request.delete(`/employment-info/${id}`),
    () => updateDb(db => {
      db.employmentInfos = db.employmentInfos.filter(i => i.id !== Number(id))
      return ok(null, '删除成功')
    })
  )
}

export const announcementApi = {
  getAll: (params = {}) => withFallback(
    async () => {
      const res = normalizeEnvelope(await request.get('/announcements', { params }), normalizeAnnouncement)
      const kw = (params.keyword || '').trim().toLowerCase()
      const filtered = kw
        ? (res.data || []).filter(a => `${a.title} ${a.content}`.toLowerCase().includes(kw))
        : (res.data || [])
      return { ...res, data: applyLimit(filtered, params) }
    },
    () => {
      const kw = (params.keyword || '').trim().toLowerCase()
      const category = (params.category || '').trim()
      const list = getDb().announcements
        .filter(a => {
          if (category && a.category !== category) return false
          if (kw && !`${a.title} ${a.content}`.toLowerCase().includes(kw)) return false
          return true
        })
        .sort((a, b) => (b.is_top || 0) - (a.is_top || 0))
        .map(normalizeAnnouncement)
      return ok(applyLimit(list, params))
    }
  ),
  getById: (id) => withFallback(
    async () => normalizeEnvelope(await request.get(`/announcements/${id}`), normalizeAnnouncement),
    () => updateDb(db => {
      const idx = db.announcements.findIndex(a => a.id === Number(id))
      if (idx === -1) return fail('公告不存在')
      db.announcements[idx].view_count = (db.announcements[idx].view_count || 0) + 1
      return ok(normalizeAnnouncement(db.announcements[idx]))
    })
  ),
  create: (data) => withFallback(
    async () => normalizeEnvelope(await request.post('/announcements', data), normalizeAnnouncement),
    () => updateDb(db => {
      const created = normalizeAnnouncement({ ...data, id: nextId(db.announcements), status: 1, create_time: new Date().toISOString() })
      db.announcements.unshift(created)
      return ok(created, '发布成功')
    })
  )
}

export const jobFairApi = {
  getAll: (params = {}) => withFallback(
    async () => normalizeEnvelope(await request.get('/job-fairs', { params }), normalizeJobFair),
    () => ok(applyLimit(getDb().jobFairs.map(normalizeJobFair), params))
  ),
  getUpcoming: () => withFallback(
    async () => normalizeEnvelope(await request.get('/job-fairs/upcoming'), normalizeJobFair),
    () => {
      const now = Date.now()
      const upcoming = getDb().jobFairs
        .filter(f => !f.end_time || new Date(f.end_time).getTime() >= now)
        .map(normalizeJobFair)
      return ok(upcoming)
    }
  ),
  getById: (id) => withFallback(
    async () => normalizeEnvelope(await request.get(`/job-fairs/${id}`), normalizeJobFair),
    () => {
      const fair = getDb().jobFairs.find(f => f.id === Number(id))
      return fair ? ok(normalizeJobFair(fair)) : fail('招聘会不存在')
    }
  ),
  register: (id, userKey) => withFallback(
    async () => normalizeEnvelope(await request.post(`/job-fairs/${id}/register`, { userKey }), normalizeJobFair),
    () => updateDb(db => {
      const idx = db.jobFairs.findIndex(f => f.id === Number(id))
      if (idx === -1) return fail('招聘会不存在')
      const fair = db.jobFairs[idx]
      fair.registered_keys = Array.isArray(fair.registered_keys) ? fair.registered_keys : []
      if (userKey && fair.registered_keys.includes(userKey)) {
        fair.registered_keys = fair.registered_keys.filter(k => k !== userKey)
        fair.current_participants = Math.max(0, (fair.current_participants || 1) - 1)
        return ok(normalizeJobFair(fair), '已取消报名')
      }
      if (fair.max_participants > 0 && fair.current_participants >= fair.max_participants) {
        return fail('报名人数已满')
      }
      if (userKey) fair.registered_keys.push(userKey)
      fair.current_participants = (fair.current_participants || 0) + 1
      return ok(normalizeJobFair(fair), '报名成功')
    })
  ),
  create: (data) => withFallback(
    async () => normalizeEnvelope(await request.post('/job-fairs', data), normalizeJobFair),
    () => updateDb(db => {
      const created = normalizeJobFair({ ...data, id: nextId(db.jobFairs), current_participants: 0, status: 1, create_time: new Date().toISOString() })
      db.jobFairs.unshift(created)
      return ok(created, '创建成功')
    })
  )
}

export const messageApi = {
  getAll: () => withFallback(
    async () => normalizeEnvelope(await request.get('/messages'), normalizeMessage),
    () => ok(getDb().messages.map(normalizeMessage))
  ),
  getMyMessages: (userId, userType) => withFallback(
    async () => normalizeEnvelope(await request.get('/messages/my', { params: { userId, userType } }), normalizeMessage),
    () => {
      const list = getDb().messages
        .filter(m => m.user_id === Number(userId) && (!userType || m.user_type === userType))
        .map(normalizeMessage)
      return ok(list)
    }
  ),
  create: (data) => withFallback(
    async () => {
      const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
      const payload = {
        ...data,
        subject: data.title || data.subject,
        title: data.title || data.subject,
        name: data.authorName || data.name || userInfo.name || userInfo.company_name || '访客用户',
        email: data.email || userInfo.email || 'user@campus.local',
        phone: data.phone || userInfo.phone || '',
        user_id: data.userId ?? data.user_id ?? userInfo.id,
        user_type: data.userType ?? data.user_type ?? localStorage.getItem('userType') ?? 'visitor'
      }
      return normalizeEnvelope(await request.post('/messages', payload), normalizeMessage)
    },
    () => updateDb(db => {
      const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
      const created = normalizeMessage({
        id: nextId(db.messages),
        title: data.title || data.subject,
        subject: data.title || data.subject,
        type: data.type || '就业问题',
        content: data.content,
        name: data.authorName || userInfo.name || userInfo.company_name || '用户',
        authorName: data.authorName || userInfo.name || userInfo.company_name || '用户',
        email: userInfo.email || 'user@campus.local',
        user_id: Number(data.userId ?? userInfo.id ?? 0),
        user_type: data.userType ?? localStorage.getItem('userType') ?? 'student',
        reply: '',
        reply_by: '',
        reply_time: '',
        is_replied: 0,
        status: 0,
        create_time: new Date().toISOString()
      })
      db.messages.unshift(created)
      return ok(created, '提交成功')
    })
  ),
  reply: (id, data) => withFallback(
    async () => normalizeEnvelope(await request.put(`/messages/${id}/reply`, data), normalizeMessage),
    () => updateDb(db => {
      const idx = db.messages.findIndex(m => m.id === Number(id))
      if (idx === -1) return fail('留言不存在')
      const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
      db.messages[idx] = normalizeMessage({
        ...db.messages[idx],
        reply: data.reply,
        reply_by: data.reply_by || userInfo.name || '指导教师',
        reply_time: new Date().toISOString(),
        is_replied: 1,
        status: 1
      })
      return ok(db.messages[idx], '回复成功')
    })
  ),
  delete: (id) => withFallback(
    async () => request.delete(`/messages/${id}`),
    () => updateDb(db => {
      db.messages = db.messages.filter(m => m.id !== Number(id))
      return ok(null, '删除成功')
    })
  )
}

// Statistics API keeps `{ data: { success, data } }` wrapper consumed by Statistics.vue
const wrapStat = (remotePath, selector) => withFallback(
  async () => {
    const res = await request.get(remotePath)
    return { data: normalizeEnvelope(res) }
  },
  () => ({ data: ok(selector(computeMockStatistics(getDb()))) })
)

export const statisticsApi = {
  getOverview: () => wrapStat('/statistics/overview', s => s.overview),
  getEmploymentRate: () => wrapStat('/statistics/employment-rate', s => s.employmentRate),
  getCollegeEmployment: () => wrapStat('/statistics/college-employment', s => s.collegeEmployment),
  getMajorEmployment: () => wrapStat('/statistics/major-employment', s => s.majorEmployment),
  getPositionDistribution: () => wrapStat('/statistics/position-distribution', s => s.positionDistribution),
  getSalaryDistribution: () => wrapStat('/statistics/salary-distribution', s => s.salaryDistribution),
  getMonthlyTrend: () => wrapStat('/statistics/monthly-trend', s => s.monthlyTrend)
}

export const interviewApi = {
  create: (data) => withFallback(
    async () => request.post('/interviews', data),
    () => updateDb(db => {
      const created = { ...data, id: nextId(db.interviews), status: data.status ?? 1, create_time: new Date().toISOString() }
      db.interviews.unshift(created)
      return ok(created, '创建成功')
    })
  ),
  getByStudentId: (studentId) => withFallback(
    async () => normalizeEnvelope(await request.get(`/interviews/student/${studentId}`)),
    () => ok(getDb().interviews.filter(i => i.student_id === Number(studentId)))
  ),
  getByCompanyId: (companyId) => withFallback(
    async () => normalizeEnvelope(await request.get(`/interviews/company/${companyId}`)),
    () => ok(getDb().interviews.filter(i => i.company_id === Number(companyId)))
  ),
  updateStatus: (id, data) => withFallback(
    async () => request.put(`/interviews/${id}`, data),
    () => updateDb(db => {
      const idx = db.interviews.findIndex(i => i.id === Number(id))
      if (idx === -1) return fail('面试记录不存在')
      db.interviews[idx].status = Number(data.status)
      return ok(db.interviews[idx], '更新成功')
    })
  )
}

export const interviewFeedbackApi = {
  getByApplication: (applicationId) => withFallback(
    async () => request.get(`/interview-feedback/application/${applicationId}`),
    () => ok(getDb().interviewFeedbacks.filter(f => f.application_id === Number(applicationId)))
  ),
  create: (data) => withFallback(
    async () => request.post('/interview-feedback', data),
    () => updateDb(db => {
      const created = { ...data, id: nextId(db.interviewFeedbacks), create_time: new Date().toISOString() }
      db.interviewFeedbacks.unshift(created)
      return ok(created, '提交成功')
    })
  )
}

export const employmentRecordApi = {
  getByStudent: (studentId) => withFallback(
    async () => request.get(`/employment-records/student/${studentId}`),
    () => ok(getDb().employmentRecords.filter(r => r.student_id === Number(studentId)))
  ),
  getByCompany: (companyId) => withFallback(
    async () => request.get(`/employment-records/company/${companyId}`),
    () => ok(getDb().employmentRecords.filter(r => r.company_id === Number(companyId)))
  ),
  getByTeacher: (teacherId) => withFallback(
    async () => request.get(`/employment-records/teacher/${teacherId}`),
    () => ok(getDb().employmentRecords.filter(r => r.teacher_id === Number(teacherId)))
  ),
  create: (data) => withFallback(
    async () => request.post('/employment-records', data),
    () => updateDb(db => {
      const created = {
        ...data,
        id: nextId(db.employmentRecords),
        employment_status: data.employment_status ?? 1,
        sign_date: data.sign_date || new Date().toISOString(),
        create_time: new Date().toISOString()
      }
      db.employmentRecords.unshift(created)
      const sIdx = db.students.findIndex(s => s.id === Number(data.student_id))
      if (sIdx !== -1) db.students[sIdx].status = 2
      return ok(created, '记录成功')
    })
  ),
  update: (id, data) => withFallback(
    async () => request.put(`/employment-records/${id}`, data),
    () => updateDb(db => {
      const idx = db.employmentRecords.findIndex(r => r.id === Number(id))
      if (idx === -1) return fail('记录不存在')
      db.employmentRecords[idx] = { ...db.employmentRecords[idx], ...data, id: Number(id) }
      return ok(db.employmentRecords[idx], '更新成功')
    })
  ),
  delete: (id) => withFallback(
    async () => request.delete(`/employment-records/${id}`),
    () => updateDb(db => {
      db.employmentRecords = db.employmentRecords.filter(r => r.id !== Number(id))
      return ok(null, '删除成功')
    })
  )
}

export const collegeApi = {
  getAll: adminApi.getColleges,
  create: adminApi.addCollege,
  update: adminApi.updateCollege,
  delete: adminApi.deleteCollege
}

export const majorApi = {
  getAll: adminApi.getMajors,
  create: adminApi.addMajor,
  update: adminApi.updateMajor,
  delete: adminApi.deleteMajor
}

export const clazzApi = {
  getAll: adminApi.getClasses,
  create: adminApi.addClass,
  update: adminApi.updateClass,
  delete: adminApi.deleteClass
}

export const logApi = {
  getAll: (params = {}) => withFallback(
    async () => request.get('/logs', { params }),
    () => {
      const logs = getDb().logs || []
      const page = Number(params.page || 0)
      const size = Number(params.size || 20)
      const slice = logs.slice(page * size, page * size + size)
      return { success: true, message: '获取日志列表成功', data: slice, total: logs.length, page, size }
    }
  ),
  clear: (days = 30) => withFallback(
    async () => request.delete('/logs', { params: { days } }),
    () => updateDb(db => {
      const cutoff = Date.now() - Number(days) * 86400000
      db.logs = (db.logs || []).filter(l => new Date(l.create_time).getTime() >= cutoff)
      return ok(null, `清除${days}天前日志成功`)
    })
  )
}

export { resetMockDatabase }
export default request
