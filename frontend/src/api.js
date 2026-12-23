import axios from 'axios'

const api = axios.create({ baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api' })

export const getUser = () => JSON.parse(localStorage.getItem('user') || 'null')
export const errorText = (e) => e.response?.data?.message || 'Cannot complete the request. Is the backend running?'

api.interceptors.request.use((config) => {
  const user = getUser()
  if (user && !config.url.startsWith('/auth')) config.headers.Authorization = `Bearer ${user.token}`
  return config
})

api.interceptors.response.use(undefined, (error) => {
  if (error.response?.status === 401 && !error.config.url.startsWith('/auth')) {
    localStorage.removeItem('user')
    window.location.assign('/login')
  }
  return Promise.reject(error)
})

export default api
