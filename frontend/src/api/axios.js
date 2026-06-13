import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('campustrace_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('campustrace_token')
      localStorage.removeItem('campustrace_user')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  },
)

export function unwrap(response) {
  return response.data.data
}

export default api
