<template>
  <div class="toast-container">
    <TransitionGroup name="toast">
      <div
        v-for="toast in toasts"
        :key="toast.id"
        :class="['toast', `toast-${toast.type}`]"
        @click="removeToast(toast.id)"
      >
        <div v-if="toast.type === 'success'" class="toast-icon">✓</div>
        <div v-else-if="toast.type === 'error'" class="toast-icon">✕</div>
        <div v-else-if="toast.type === 'warning'" class="toast-icon">⚠</div>
        <div v-else class="toast-icon">ℹ</div>
        <div class="toast-content">
          <div v-if="toast.title" class="toast-title">{{ toast.title }}</div>
          <div class="toast-message">{{ toast.message }}</div>
        </div>
        <button class="toast-close" @click.stop="removeToast(toast.id)">×</button>
      </div>
    </TransitionGroup>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const toasts = ref([])
let toastId = 0

const addToast = (message, type = 'info', title = null, duration = 3000) => {
  const id = toastId++
  const toast = { id, message, type, title }
  toasts.value.push(toast)
  
  if (duration > 0) {
    setTimeout(() => {
      removeToast(id)
    }, duration)
  }
  
  return id
}

const removeToast = (id) => {
  const index = toasts.value.findIndex(t => t.id === id)
  if (index > -1) {
    toasts.value.splice(index, 1)
  }
}

// Export global helper method
window.$toast = {
  success: (message, title = '成功') => addToast(message, 'success', title),
  error: (message, title = '错误') => addToast(message, 'error', title, 5000),
  warning: (message, title = '警告') => addToast(message, 'warning', title),
  info: (message, title = '提示') => addToast(message, 'info', title)
}
</script>

<style scoped>
.toast {
  display: flex;
  align-items: flex-start;
  gap: 0.75rem;
  padding: 1rem 1.25rem;
  background: var(--bg-primary);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-xl);
  cursor: pointer;
  transition: all var(--transition);
}

.toast:hover {
  transform: translateX(-4px);
  box-shadow: var(--shadow-2xl);
}

.toast-icon {
  flex-shrink: 0;
  width: 1.25rem;
  height: 1.25rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 1.125rem;
}

.toast-content {
  flex: 1;
  min-width: 0;
}

.toast-title {
  font-weight: 600;
  font-size: 0.875rem;
  margin-bottom: 0.25rem;
}

.toast-message {
  font-size: 0.875rem;
  color: var(--gray-600);
  line-height: 1.4;
}

.toast-close {
  flex-shrink: 0;
  width: 1.5rem;
  height: 1.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: none;
  font-size: 1.25rem;
  color: var(--gray-400);
  cursor: pointer;
  transition: all var(--transition);
  border-radius: var(--radius-full);
}

.toast-close:hover {
  background: var(--gray-100);
  color: var(--gray-600);
}

.toast-success .toast-icon {
  color: var(--success-color);
  background: rgba(16, 185, 129, 0.1);
  border-radius: 50%;
}

.toast-error .toast-icon {
  color: var(--danger-color);
  background: rgba(239, 68, 68, 0.1);
  border-radius: 50%;
}

.toast-warning .toast-icon {
  color: var(--warning-color);
  background: rgba(245, 158, 11, 0.1);
  border-radius: 50%;
}

.toast-info .toast-icon {
  color: var(--info-color);
  background: rgba(59, 130, 246, 0.1);
  border-radius: 50%;
}

.toast-enter-active,
.toast-leave-active {
  transition: all var(--transition);
}

.toast-enter-from {
  opacity: 0;
  transform: translateX(100%);
}

.toast-leave-to {
  opacity: 0;
  transform: translateX(100%);
}

.toast-move {
  transition: transform var(--transition);
}
</style>
