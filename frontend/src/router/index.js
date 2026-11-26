import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/student/dashboard',
    name: 'StudentDashboard',
    component: () => import('../views/StudentDashboard.vue')
  },
  {
    path: '/company/dashboard',
    name: 'CompanyDashboard',
    component: () => import('../views/CompanyDashboard.vue')
  },
  {
    path: '/admin/dashboard',
    name: 'AdminDashboard',
    component: () => import('../views/AdminDashboard.vue')
  },
  {
    path: '/teacher/dashboard',
    name: 'TeacherDashboard',
    component: () => import('../views/TeacherDashboard.vue')
  },
  {
    path: '/positions',
    name: 'PositionList',
    component: () => import('../views/PositionList.vue')
  },
  {
    path: '/positions/:id',
    name: 'PositionDetail',
    component: () => import('../views/PositionDetail.vue')
  },
  {
    path: '/employment-info/:id?',
    name: 'EmploymentInfo',
    component: () => import('../views/EmploymentInfo.vue')
  },
  {
    path: '/guidance/:id?',
    name: 'Guidance',
    component: () => import('../views/Guidance.vue')
  },
  {
    path: '/announcements/:id?',
    name: 'Announcements',
    component: () => import('../views/Announcements.vue')
  },
  {
    path: '/messages',
    name: 'Messages',
    component: () => import('../views/Messages.vue')
  },
  {
    path: '/job-fairs',
    name: 'JobFairs',
    component: () => import('../views/JobFairs.vue')
  },
  {
    path: '/statistics',
    name: 'Statistics',
    component: () => import('../views/Statistics.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
