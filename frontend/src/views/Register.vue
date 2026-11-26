<template>
  <div class="register-container">
    <!-- Animated Background Particles -->
    <div class="particles">
      <div class="particle" style="left: 5%; top: 15%; animation-delay: 0s;"></div>
      <div class="particle" style="left: 15%; top: 55%; animation-delay: 1s;"></div>
      <div class="particle" style="left: 35%; top: 5%; animation-delay: 2s;"></div>
      <div class="particle" style="left: 55%; top: 75%; animation-delay: 3s;"></div>
      <div class="particle" style="left: 75%; top: 35%; animation-delay: 4s;"></div>
      <div class="particle" style="left: 25%; top: 65%; animation-delay: 0.5s;"></div>
      <div class="particle" style="left: 65%; top: 25%; animation-delay: 1.5s;"></div>
      <div class="particle" style="left: 85%; top: 85%; animation-delay: 2.5s;"></div>
      <div class="particle" style="left: 45%; top: 45%; animation-delay: 3.5s;"></div>
    </div>

    <div class="register-box animate-scale-in">
      <h2 class="animate-slide-down">
        <span class="title-icon">📋</span>
        注册新账号
      </h2>
      
      <div class="tabs">
        <button
          :class="{ active: registerType === 'student' }"
          @click="handleTabChange('student')"
          class="animate-fade-in"
          style="animation-delay: 0.2s;"
        >
          <span class="icon">👨‍🎓</span>
          学生注册
        </button>
        <button
          :class="{ active: registerType === 'company' }"
          @click="handleTabChange('company')"
          class="animate-fade-in"
          style="animation-delay: 0.3s;"
        >
          <span class="icon">🏢</span>
          企业注册
        </button>
      </div>

      <form @submit.prevent="handleRegister" class="register-form">
        <!-- Student Registration Form -->
        <div v-if="registerType === 'student'" class="form-grid">
          <div v-for="(field, index) in studentFields" :key="field.key" 
               class="form-group animate-slide-up" 
               :style="{ animationDelay: (0.4 + index * 0.08) + 's' }"
               :class="field.required ? 'required' : ''">
            <label v-if="field.type !== 'select'">
              <span class="label-icon">{{ field.icon }}</span>
              {{ field.label }}
            </label>
            
            <input v-if="field.type === 'text' || field.type === 'password' || field.type === 'email'"
                   v-model="studentForm[field.key]"
                   :type="field.type"
                   :placeholder="field.placeholder"
                   :required="field.required"
                   @focus="handleFocus"
                   @blur="handleBlur" />
            
            <select v-if="field.type === 'select'"
                    v-model="studentForm[field.key]"
                    @focus="handleFocus"
                    @blur="handleBlur">
              <option value="">选择性别</option>
              <option value="男">男</option>
              <option value="女">女</option>
            </select>
          </div>
        </div>

        <!-- Company Registration Form -->
        <div v-else class="form-grid">
          <div v-for="(field, index) in companyFields" :key="field.key"
               class="form-group animate-slide-up"
               :style="{ animationDelay: (0.4 + index * 0.08) + 's' }"
               :class="{ required: field.required, full: field.full }">
            <label>
              <span class="label-icon">{{ field.icon }}</span>
              {{ field.label }}
            </label>
            
            <textarea v-if="field.type === 'textarea'"
                      v-model="companyForm[field.key]"
                      :placeholder="field.placeholder"
                      :rows="3"
                      @focus="handleFocus"
                      @blur="handleBlur"></textarea>
            
            <input v-else
                   v-model="companyForm[field.key]"
                   :type="field.type"
                   :placeholder="field.placeholder"
                   :required="field.required"
                   @focus="handleFocus"
                   @blur="handleBlur" />
          </div>
        </div>

        <button type="submit" :disabled="loading" class="animate-pop-in ripple-effect" style="animation-delay: 1.5s;">
          <span v-if="!loading">
            <span class="button-icon">✨</span>
            立即注册
          </span>
          <span v-else class="loading-text">
            <span class="spinner"></span>
            注册中...
          </span>
        </button>
      </form>

      <p class="login-link animate-fade-in" style="animation-delay: 1.6s;">
        已有账号？
        <router-link to="/login" class="hover-scale">
          <span class="link-icon">🔑</span>
          立即登录
        </router-link>
      </p>

      <p v-if="error" class="error animate-shake">
        <span class="error-icon">⚠️</span>
        {{ error }}
      </p>

      <p v-if="success" class="success animate-fade-in">
        <span class="success-icon">🎉</span>
        {{ success }}
      </p>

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
import { studentApi, companyApi } from '../api'

const router = useRouter()
const registerType = ref('student')
const loading = ref(false)
const error = ref('')
const success = ref('')

const studentFields = [
  { key: 'student_id', label: '学号', type: 'text', placeholder: '请输入学号', required: true, icon: '📝' },
  { key: 'name', label: '姓名', type: 'text', placeholder: '请输入姓名', required: true, icon: '👤' },
  { key: 'password', label: '密码', type: 'password', placeholder: '请输入密码', required: true, icon: '🔐' },
  { key: 'gender', label: '性别', type: 'select', required: false, icon: '⚧️' },
  { key: 'phone', label: '手机号', type: 'text', placeholder: '请输入手机号', required: false, icon: '📱' },
  { key: 'email', label: '邮箱', type: 'email', placeholder: '请输入邮箱', required: false, icon: '📧' },
  { key: 'major', label: '专业', type: 'text', placeholder: '请输入专业', required: false, icon: '📚' },
  { key: 'grade', label: '年级', type: 'text', placeholder: '请输入年级', required: false, icon: '🎓' },
  { key: 'class', label: '班级', type: 'text', placeholder: '请输入班级', required: false, icon: '🏫' },
  { key: 'college', label: '学院', type: 'text', placeholder: '请输入学院', required: false, icon: '🏛️' }
]

const companyFields = [
  { key: 'company_name', label: '企业名称', type: 'text', placeholder: '请输入企业名称', required: true, icon: '🏢' },
  { key: 'username', label: '用户名', type: 'text', placeholder: '请输入用户名', required: true, icon: '👤' },
  { key: 'password', label: '密码', type: 'password', placeholder: '请输入密码', required: true, icon: '🔐' },
  { key: 'contact_person', label: '联系人', type: 'text', placeholder: '请输入联系人', required: false, icon: '👨‍💼' },
  { key: 'phone', label: '电话', type: 'text', placeholder: '请输入电话', required: false, icon: '📞' },
  { key: 'email', label: '邮箱', type: 'email', placeholder: '请输入邮箱', required: false, icon: '📧' },
  { key: 'address', label: '地址', type: 'text', placeholder: '请输入地址', required: false, icon: '📍' },
  { key: 'description', label: '企业简介', type: 'textarea', placeholder: '请输入企业简介', required: false, icon: '📝', full: true }
]

const studentForm = ref({
  student_id: '',
  name: '',
  password: '',
  gender: '',
  phone: '',
  email: '',
  major: '',
  grade: '',
  class: '',
  college: ''
})

const companyForm = ref({
  company_name: '',
  username: '',
  password: '',
  contact_person: '',
  phone: '',
  email: '',
  address: '',
  description: ''
})

const handleTabChange = (type) => {
  registerType.value = type
  error.value = ''
  success.value = ''
  // Reset form fields
  if (type === 'student') {
    Object.keys(studentForm.value).forEach(key => studentForm.value[key] = '')
  } else {
    Object.keys(companyForm.value).forEach(key => companyForm.value[key] = '')
  }
}

const handleFocus = (event) => {
  event.target.parentElement.classList.add('focused')
}

const handleBlur = (event) => {
  event.target.parentElement.classList.remove('focused')
}

const handleRegister = async () => {
  loading.value = true
  error.value = ''
  success.value = ''

  try {
    if (registerType.value === 'student') {
      await studentApi.register(studentForm.value)
      success.value = '🎉 注册成功！即将跳转到登录页面...'
      setTimeout(() => {
        router.push('/login')
      }, 2000)
    } else {
      await companyApi.register(companyForm.value)
      success.value = '🎉 注册成功！即将跳转到登录页面...'
      setTimeout(() => {
        router.push('/login')
      }, 2000)
    }
  } catch (err) {
    error.value = err.response?.data?.message || '注册失败，请重试'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  background-size: 400% 400%;
  animation: gradientFlow 15s ease infinite;
  position: relative;
  overflow: hidden;
  padding: 20px;
}

.register-box {
  background: rgba(255, 255, 255, 0.95);
  padding: 45px 40px;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3), 0 0 0 1px rgba(255, 255, 255, 0.1);
  width: 100%;
  max-width: 480px;
  max-height: 90vh;
  overflow-y: auto;
  position: relative;
  backdrop-filter: blur(10px);
  z-index: 10;
}

.register-box::before {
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
  font-size: 26px;
  font-weight: 700;
}

.title-icon {
  display: inline-block;
  font-size: 32px;
  margin-right: 10px;
  animation: float 3s ease-in-out infinite;
}

.tabs {
  display: flex;
  gap: 15px;
  margin-bottom: 25px;
  position: relative;
}

.tabs button {
  flex: 1;
  padding: 14px;
  border: 2px solid transparent;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8eb 100%);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  font-size: 15px;
  font-weight: 500;
  position: relative;
  overflow: hidden;
}

.tabs button.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
  transform: scale(1.05);
}

.icon {
  font-size: 18px;
  margin-right: 8px;
}

.register-form {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.form-group {
  position: relative;
}

.form-group.full {
  grid-column: span 2;
}

.form-group label {
  display: flex;
  align-items: center;
  font-weight: 600;
  color: #555;
  font-size: 13px;
  margin-bottom: 6px;
  transition: all 0.3s;
}

.form-group label:hover {
  color: var(--primary-color);
  transform: translateX(5px);
}

.label-icon {
  margin-right: 6px;
  font-size: 14px;
}

.form-group input,
.form-group select,
.form-group textarea {
  padding: 12px 14px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 13px;
  transition: all 0.3s ease;
  background: #fafafa;
  font-family: inherit;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
  background: white;
  transform: scale(1.02);
}

.form-group textarea {
  resize: vertical;
  min-height: 80px;
}

.form-group.required label::after {
  content: ' *';
  color: #ff6b6b;
}

.register-form button {
  padding: 16px;
  font-size: 17px;
  font-weight: 600;
  border-radius: 12px;
  margin-top: 10px;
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

.login-link {
  text-align: center;
  margin-top: 20px;
  color: #666;
  font-size: 15px;
}

.login-link a {
  color: var(--primary-color);
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  padding: 5px 12px;
  border-radius: 8px;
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

.success {
  margin-top: 15px;
  padding: 12px 16px;
  background: linear-gradient(135deg, #51cf66 0%, #40c057 100%);
  color: white;
  border-radius: 10px;
  font-size: 14px;
  display: flex;
  align-items: center;
  box-shadow: 0 4px 15px rgba(81, 207, 102, 0.3);
}

.success-icon {
  margin-right: 8px;
  font-size: 16px;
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

/* Scrollbar styles */
.register-box::-webkit-scrollbar {
  width: 8px;
}

.register-box::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.05);
  border-radius: 4px;
}

.register-box::-webkit-scrollbar-thumb {
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 4px;
}

.register-box::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(135deg, #764ba2, #f093fb);
}

/* Responsive layout */
@media (max-width: 500px) {
  .register-box {
    padding: 35px 25px;
    max-height: 95vh;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }

  .form-group.full {
    grid-column: span 1;
  }

  h2 {
    font-size: 22px;
  }

  .title-icon {
    font-size: 28px;
  }
}
</style>
