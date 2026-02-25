import axios from 'axios'
import { message } from 'ant-design-vue'
import router from '../router'

const api = axios.create({
  baseURL: '/api',
  timeout: 15000
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  res => {
    if (res.data.code !== 200) {
      message.error(res.data.message || '请求失败')
      if (res.data.code === 401) {
        localStorage.removeItem('token')
        router.push('/login')
      }
      return Promise.reject(res.data)
    }
    return res.data
  },
  err => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token')
      router.push('/login')
    }
    message.error(err.response?.data?.message || '网络错误')
    return Promise.reject(err)
  }
)

// Auth
export const login = data => api.post('/auth/login', data)
export const getMe = () => api.get('/auth/me')

// Users (admin)
export const getUsers = params => api.get('/auth/users', { params })
export const updateUserRole = (id, role) => api.put(`/auth/users/${id}/role`, { role })
export const updateUserStatus = (id, status) => api.put(`/auth/users/${id}/status`, { status })
export const deleteUser = id => api.delete(`/auth/users/${id}`)
export const updateUser = (id, data) => api.put(`/auth/users/${id}`, data)

// Articles
export const getArticles = params => api.get('/article/list', { params })
export const getArticle = id => api.get(`/article/${id}`)
export const createArticle = data => api.post('/article', data)
export const updateArticle = (id, data) => api.put(`/article/${id}`, data)
export const deleteArticle = id => api.delete(`/article/${id}`)

// Categories
export const getCategories = () => api.get('/category/list')
export const createCategory = data => api.post('/category', data)
export const updateCategory = (id, data) => api.put(`/category/${id}`, data)
export const deleteCategory = id => api.delete(`/category/${id}`)

// Tags
export const getTags = () => api.get('/tag/list')
export const createTag = data => api.post('/tag', data)
export const deleteTag = id => api.delete(`/tag/${id}`)

// Comments
export const getComments = params => api.get('/comment/list', { params })
export const deleteComment = id => api.delete(`/comment/${id}`)

export default api
