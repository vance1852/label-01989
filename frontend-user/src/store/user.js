import { defineStore } from 'pinia'
import { login as loginApi, register as registerApi, getMe } from '../api'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('blog_token') || '',
    user: null
  }),
  getters: {
    isLoggedIn: state => !!state.token
  },
  actions: {
    async login(form) {
      const res = await loginApi(form)
      this.token = res.data.token
      this.user = res.data.user
      localStorage.setItem('blog_token', this.token)
    },
    async register(form) {
      const res = await registerApi(form)
      this.token = res.data.token
      this.user = res.data.user
      localStorage.setItem('blog_token', this.token)
    },
    async fetchUser() {
      if (!this.token) return
      try {
        const res = await getMe()
        this.user = res.data
      } catch { this.logout() }
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('blog_token')
    }
  }
})
