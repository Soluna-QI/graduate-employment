import axios from 'axios'

/**
 * Shared Axios instance for backend `/api` communication.
 * Attaches JWT Bearer tokens when present and unwraps `response.data`.
 */
const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 8000,
  headers: {
    'Content-Type': 'application/json'
  }
})

request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers = config.headers || {}
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

request.interceptors.response.use(
  response => response.data,
  error => Promise.reject(error)
)

/**
 * Returns true when an error indicates the Spring Boot backend is unreachable
 * or Vite dev proxy failed to connect (as opposed to an explicit 4xx business error).
 */
export const isBackendUnavailable = (error) => {
  if (!error) return false
  if (error.code === 'ECONNABORTED' || error.code === 'ERR_NETWORK') return true
  if (!error.response) return true
  const status = error.response.status
  if (status === 404 && typeof error.response.data === 'string') return true
  if (status >= 502) return true
  // Vite proxy returns HTTP 500 with empty/string body when localhost:8080 is down
  if (status === 500 && (!error.response.data || typeof error.response.data === 'string')) {
    return true
  }
  return false
}

export default request
