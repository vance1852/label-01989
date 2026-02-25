import axios from 'axios'
import { message } from 'ant-design-vue'
import router from '../router'

const api = axios.create({ baseURL: '/api', timeout: 15000 })

api.interceptors.request.use(config => {
  const token = localStorage.getItem('blog_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(
  res => {
    if (res.data.code !== 200) {
      message.error(res.data.message || '请求失败')
      return Promise.reject(res.data)
    }
    return res.data
  },
  err => {
    if (err.response?.status === 401) {
      localStorage.removeItem('blog_token')
    }
    message.error(err.response?.data?.message || '网络错误')
    return Promise.reject(err)
  }
)

export const login = data => api.post('/auth/login', data)
export const register = data => api.post('/auth/register', data)
export const getMe = () => api.get('/auth/me')
export const getArticles = params => api.get('/article/list', { params })
export const getArticle = id => api.get(`/article/${id}`)
export const createArticle = data => api.post('/article', data)
export const updateArticle = (id, data) => api.put(`/article/${id}`, data)
export const deleteArticle = id => api.delete(`/article/${id}`)
export const getCategories = () => api.get('/category/list')
export const getTags = () => api.get('/tag/list')
export const getComments = params => api.get('/comment/list', { params })
export const postComment = data => api.post('/comment', data)
export const deleteComment = id => api.delete(`/comment/${id}`)

export default api
