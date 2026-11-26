<template>
  <div class="login-container">
    <!-- Animated Background Particles -->
    <div class="particles">
      <div class="particle" style="left: 10%; top: 20%; animation-delay: 0s;"></div>
      <div class="particle" style="left: 20%; top: 60%; animation-delay: 1s;"></div>
      <div class="particle" style="left: 40%; top: 10%; animation-delay: 2s;"></div>
      <div class="particle" style="left: 60%; top: 80%; animation-delay: 3s;"></div>
      <div class="particle" style="left: 80%; top: 40%; animation-delay: 4s;"></div>
      <div class="particle" style="left: 30%; top: 70%; animation-delay: 0.5s;"></div>
      <div class="particle" style="left: 70%; top: 30%; animation-delay: 1.5s;"></div>
      <div class="particle" style="left: 90%; top: 90%; animation-delay: 2.5s;"></div>
    </div>

    <div class="login-box animate-scale-in">
      <h2 class="animate-slide-down">
        <span class="title-icon">🎓</span>
        毕业生就业管理系统
      </h2>
      
      <div class="tabs">
        <button
          :class="{ active: loginType === 'student' }"
          @click="handleTabChange('student')"
          class="animate-fade-in"
          style="animation-delay: 0.1s;"
        >
          <span class="icon">👨‍🎓</span>
          学生
        </button>
        <button
          :class="{ active: loginType === 'teacher' }"
          @click="handleTabChange('teacher')"
          class="animate-fade-in"
          style="animation-delay: 0.2s;"
        >
          <span class="icon">👨‍🏫</span>
          教师
        </button>
        <button
          :class="{ active: loginType === 'company' }"
          @click="handleTabChange('company')"
          class="animate-fade-in"
          style="animation-delay: 0.3s;"
        >
          <span class="icon">🏢</span>
          企业
        </button>
        <button
          :class="{ active: loginType === 'admin' }"
          @click="handleTabChange('admin')"
          class="animate-fade-in"
          style="animation-delay: 0.4s;"
        >
          <span class="icon">⚙️</span>
          管理员
        </button>
      </div>

      <form @submit.prevent="handleLogin" class="login-form">
        <div v-if="loginType === 'student'" class="form-group animate-slide-up" style="animation-delay: 0.4s;">
          <label>
            <span class="label-icon">📝</span>
            学号
          </label>
          <input
            v-model="form.student_id"
            type="text"
            placeholder="请输入学号"
            required
            @focus="handleFocus"
            @blur="handleBlur"
          />
        </div>
        <div v-else class="form-group animate-slide-up" style="animation-delay: 0.4s;">
          <label>
            <span class="label-icon">👤</span>
            用户名
          </label>
          <input
            v-model="form.username"
            type="text"
            placeholder="请输入用户名"
            required
            @focus="handleFocus"
            @blur="handleBlur"
          />
        </div>
        
        <div class="form-group animate-slide-up" style="animation-delay: 0.5s;">
          <label>
            <span class="label-icon">🔐</span>
            密码
          </label>
          <input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            required
            @focus="handleFocus"
            @blur="handleBlur"
          />
        </div>

        <button type="submit" :disabled="loading" class="animate-pop-in ripple-effect" style="animation-delay: 0.6s;">
          <span v-if="!loading">
            <span class="button-icon">🚀</span>
            立即登录
          </span>
          <span v-else class="loading-text">
            <span class="spinner"></span>
            登录中...
          </span>
        </button>
      </form>

      <p v-if="loginType === 'student' || loginType === 'company'" class="register-link animate-fade-in" style="animation-delay: 0.7s;">
        还没有账号？
        <router-link to="/register" class="hover-scale">
          <span class="link-icon">✨</span>
          立即注册
        </router-link>
      </p>

      <p v-if="error" class="error animate-shake">
        <span class="error-icon">⚠️</span>
        {{ error }}
      </p>

      <!-- Demo Account Hints -->
      <div class="test-accounts">
        <p class="test-title">测试账号（点击快速填充）</p>
        <div class="test-info" v-if="loginType === 'student'" @click="fillDemo('student')" style="cursor: pointer;">
          <span>学号: 2024001</span>
          <span>密码: 123456</span>
        </div>
        <div class="test-info" v-else-if="loginType === 'teacher'" @click="fillDemo('teacher')" style="cursor: pointer;">
          <span>用户名: teacher1</span>
          <span>密码: teacher123</span>
        </div>
        <div class="test-info" v-else-if="loginType === 'company'" @click="fillDemo('company')" style="cursor: pointer;">
          <span>用户名: alibaba</span>
          <span>密码: 123456</span>
        </div>
        <div class="test-info" v-else-if="loginType === 'admin'" @click="fillDemo('admin')" style="cursor: pointer;">
          <span>用户名: admin</span>
          <span>密码: admin123</span>
        </div>
      </div>

      <!-- Decorative Elements -->
      <div class="decoration top-left"></div>
      <div class="decoration top-right"></div>
      <div class="decoration bottom-left"></div>
      <div class="decoration bottom-right"></div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { studentApi, companyApi, teacherApi, adminApi } from '../api'

const router = useRouter()
const loginType = ref('student')
const loading = ref(false)
const error = ref('')

const form = ref({
  student_id: '',
  username: '',
  password: ''
})

const handleTabChange = (type) => {
  loginType.value = type
  error.value = ''
  form.value.student_id = ''
  form.value.username = ''
  form.value.password = ''
}

const fillDemo = (type) => {
  const presets = {
    student: { student_id: '2024001', username: '', password: '123456' },
    teacher: { student_id: '', username: 'teacher1', password: 'teacher123' },
    company: { student_id: '', username: 'alibaba', password: '123456' },
    admin: { student_id: '', username: 'admin', password: 'admin123' }
  }
  const preset = presets[type]
  if (preset) {
    form.value = { ...preset }
  }
}

const handleFocus = (event) => {
  event.target.parentElement.classList.add('focused')
}

const handleBlur = (event) => {
  event.target.parentElement.classList.remove('focused')
}

const handleLogin = async () => {
  loading.value = true
  error.value = ''

  try {
    let response
    const roleConfig = {
      student: {
        api: () => studentApi.login({ student_id: form.value.student_id, password: form.value.password }),
        redirect: '/student/dashboard'
      },
      teacher: {
        api: () => teacherApi.login({ username: form.value.username, password: form.value.password }),
        redirect: '/teacher/dashboard'
      },
      company: {
        api: () => companyApi.login({ username: form.value.username, password: form.value.password }),
        redirect: '/company/dashboard'
      },
      admin: {
        api: () => adminApi.login({ username: form.value.username, password: form.value.password }),
        redirect: '/admin/dashboard'
      }
    }[loginType.value]

    response = await roleConfig.api()
    if (response.success) {
      localStorage.setItem('userInfo', JSON.stringify(response.data))
      localStorage.setItem('userType', loginType.value)
      if (response.token) {
        localStorage.setItem('token', response.token)
      }
      router.push(roleConfig.redirect)
    } else {
      error.value = response.message || '登录失败'
    }
  } catch (err) {
    console.error('登录错误:', err)
    error.value = err.response?.data?.message || err.message || '登录失败，请检查用户名和密码'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  background-size: 400% 400%;
  animation: gradientFlow 15s ease infinite;
  position: relative;
  overflow: hidden;
}

.login-box {
  background: rgba(255, 255, 255, 0.95);
  padding: 40px 40px 30px;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3), 0 0 0 1px rgba(255, 255, 255, 0.1);
  width: 420px;
  position: relative;
  backdrop-filter: blur(10px);
  z-index: 10;
}

.login-box::before {
  content: '';
  position: absolute;
  top: -2px;
  left: -2px;
  right: -2px;
  bottom: -2px;
  background: linear-gradient(45deg, #667eea, #764ba2, #f093fb, #667eea);
  background-size: 400% 400%;
  animation: gradientFlow 8s ease infinite;
  border-radius: 22px;
  z-index: -1;
  opacity: 0.6;
}

h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
  font-size: 24px;
  font-weight: 700;
  position: relative;
}

.title-icon {
  display: inline-block;
  font-size: 28px;
  margin-right: 10px;
  animation: float 3s ease-in-out infinite;
}

.tabs {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
  margin-bottom: 25px;
  position: relative;
}

.tabs button {
  padding: 12px 8px;
  border: 2px solid transparent;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8eb 100%);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  font-size: 14px;
  font-weight: 500;
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.tabs button::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.4), transparent);
  transition: left 0.5s;
}

.tabs button:hover::before {
  left: 100%;
}

.tabs button.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
  transform: scale(1.05);
}

.icon {
  font-size: 20px;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  position: relative;
}

.form-group label {
  display: flex;
  align-items: center;
  font-weight: 600;
  color: #555;
  font-size: 14px;
  margin-bottom: 8px;
  transition: all 0.3s;
}

.form-group label:hover {
  color: var(--primary-color);
  transform: translateX(5px);
}

.label-icon {
  margin-right: 8px;
  font-size: 16px;
}

.form-group input {
  width: 100%;
  padding: 14px 18px;
  border: 2px solid #e0e0e0;
  border-radius: 10px;
  font-size: 14px;
  transition: all 0.3s ease;
  background: #fafafa;
  box-sizing: border-box;
}

.form-group input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
  background: white;
  transform: scale(1.02);
}

.form-group.focused input {
  border-color: #764ba2;
  box-shadow: 0 0 20px rgba(118, 75, 162, 0.3);
}

.login-form button {
  padding: 16px;
  font-size: 17px;
  font-weight: 600;
  border-radius: 12px;
  margin-top: 5px;
  width: 100%;
  border: none;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.login-form button:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
}

.login-form button:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.button-icon {
  margin-right: 8px;
  animation: bounce 1s ease-in-out infinite;
}

.loading-text {
  display: flex;
  align-items: center;
  justify-content: center;
}

.spinner {
  width: 20px;
  height: 20px;
  border: 3px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: rotate 0.8s linear infinite;
  margin-right: 10px;
}

.register-link {
  text-align: center;
  margin-top: 20px;
  color: #666;
  font-size: 14px;
}

.register-link a {
  color: var(--primary-color);
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  padding: 5px 12px;
  border-radius: 8px;
}

.register-link a:hover {
  background: rgba(102, 126, 234, 0.1);
  color: var(--secondary-color);
}

.link-icon {
  margin-right: 5px;
  font-size: 14px;
}

.error {
  margin-top: 15px;
  padding: 12px 16px;
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%);
  color: white;
  border-radius: 10px;
  font-size: 14px;
  display: flex;
  align-items: center;
  box-shadow: 0 4px 15px rgba(255, 107, 107, 0.3);
}

.error-icon {
  margin-right: 8px;
  font-size: 16px;
}

.test-accounts {
  margin-top: 20px;
  padding: 15px;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 10px;
  border: 1px dashed #667eea;
}

.test-title {
  font-size: 12px;
  color: #888;
  margin-bottom: 8px;
  text-align: center;
}

.test-info {
  display: flex;
  justify-content: space-around;
  font-size: 13px;
  color: #667eea;
  font-weight: 500;
}

.decoration {
  position: absolute;
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.2), rgba(118, 75, 162, 0.2));
  animation: float 6s ease-in-out infinite;
}

.decoration.top-left {
  top: -30px;
  left: -30px;
  animation-delay: 0s;
}

.decoration.top-right {
  top: -30px;
  right: -30px;
  animation-delay: 1s;
}

.decoration.bottom-left {
  bottom: -30px;
  left: -30px;
  animation-delay: 2s;
}

.decoration.bottom-right {
  bottom: -30px;
  right: -30px;
  animation-delay: 3s;
}

/* Animations */
@keyframes gradientFlow {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-3px); }
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* Responsive layout */
@media (max-width: 480px) {
  .login-box {
    width: 90%;
    padding: 30px 25px 25px;
  }

  h2 {
    font-size: 20px;
  }

  .title-icon {
    font-size: 24px;
  }

  .tabs {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
