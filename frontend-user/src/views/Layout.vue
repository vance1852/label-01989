<template>
  <div class="blog-layout">
    <header class="blog-header">
      <div class="header-accent"></div>
      <div class="container header-inner">
        <router-link to="/" class="logo">
          <span class="logo-icon">&#9672;</span>
          <span class="logo-text">TechBlog</span>
        </router-link>
        <nav class="nav-links">
          <router-link to="/" class="nav-item">首页</router-link>
          <template v-if="userStore.isLoggedIn">
            <router-link to="/write" class="nav-btn write-btn">✏️ 写文章</router-link>
            <router-link to="/my-articles" class="nav-item">我的文章</router-link>
            <router-link to="/my-favorites" class="nav-item">我的收藏</router-link>
            <div class="user-badge">
              <a-avatar :size="30" :src="userStore.user?.avatar" style="background: #4f46e5">
                {{ (userStore.user?.nickname || 'U')[0] }}
              </a-avatar>
              <span class="user-name">{{ userStore.user?.nickname }}</span>
            </div>
            <a class="nav-item logout" @click="handleLogout">退出</a>
          </template>
          <template v-else>
            <router-link to="/login" class="nav-item">登录</router-link>
            <router-link to="/register" class="nav-btn">注册</router-link>
          </template>
        </nav>
      </div>
    </header>
    <main class="blog-main">
      <div class="container">
        <router-view />
      </div>
    </main>
    <footer class="blog-footer">
      <div class="container footer-inner">
        &copy; 2024 TechBlog &middot; Built with Vue 3 + Spring Boot + APIJSON
      </div>
    </footer>
  </div>
</template>

<script setup>
import { useUserStore } from '../store/user'
import { useRouter } from 'vue-router'

const userStore = useUserStore()
const router = useRouter()

const handleLogout = () => {
  userStore.logout()
  router.push('/')
}
</script>

<style lang="scss" scoped>
.blog-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.blog-header {
  background: #fff;
  position: sticky;
  top: 0;
  z-index: 100;
  border-bottom: 1px solid #e2e8f0;
}

.header-accent {
  height: 3px;
  background: linear-gradient(90deg, #4f46e5, #7c3aed, #ec4899);
}

.header-inner {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
  &:hover { opacity: 0.85; }
}

.logo-icon {
  font-size: 24px;
  color: #4f46e5;
}

.logo-text {
  font-size: 20px;
  font-weight: 800;
  background: linear-gradient(135deg, #4f46e5, #7c3aed);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: -0.5px;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-item {
  padding: 6px 14px;
  border-radius: 8px;
  color: #475569;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s;
  cursor: pointer;
  &:hover { background: #f1f5f9; color: #4f46e5; }
  &.router-link-exact-active { color: #4f46e5; background: #eef2ff; }
}

.nav-btn {
  padding: 6px 18px;
  border-radius: 8px;
  background: #4f46e5;
  color: #fff !important;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s;
  &:hover { background: #4338ca; transform: translateY(-1px); }
}

.write-btn {
  background: linear-gradient(135deg, #4f46e5, #7c3aed);
  &:hover { background: linear-gradient(135deg, #4338ca, #6d28d9); }
}

.logout { color: #ef4444 !important; &:hover { background: #fef2f2; } }

.user-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 12px 4px 4px;
  border-radius: 20px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
}

.user-name {
  font-size: 13px;
  font-weight: 500;
  color: #334155;
}

.blog-main {
  flex: 1 0 auto;
  padding: 32px 0;
  min-height: calc(100vh - 63px - 48px);
}

.blog-footer {
  background: #1e293b;
  color: #64748b;
  padding: 16px 0;
}

.footer-inner {
  text-align: center;
  font-size: 13px;
}
</style>
