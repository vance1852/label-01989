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
        <div class="footer-brand">
          <span class="footer-logo">&#9672; TechBlog</span>
          <p>探索技术，分享知识</p>
        </div>
        <div class="footer-links">
          <router-link to="/">首页</router-link>
          <a href="https://github.com" target="_blank" rel="noopener">GitHub</a>
        </div>
        <div class="footer-copy">
          &copy; 2024 TechBlog. Built with Vue 3 + Spring Boot + APIJSON
        </div>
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
  flex: 1;
  padding: 32px 0;
}

.blog-footer {
  background: #1e293b;
  color: #94a3b8;
  padding: 40px 0 24px;
}

.footer-inner {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.footer-brand {
  text-align: center;
  .footer-logo {
    font-size: 18px;
    font-weight: 700;
    color: #f1f5f9;
    letter-spacing: -0.3px;
  }
  p {
    margin-top: 4px;
    font-size: 13px;
    color: #64748b;
  }
}

.footer-links {
  display: flex;
  gap: 24px;
  a {
    color: #94a3b8;
    font-size: 13px;
    transition: color 0.2s;
    &:hover { color: #e2e8f0; }
  }
}

.footer-copy {
  font-size: 12px;
  color: #475569;
  padding-top: 16px;
  border-top: 1px solid #334155;
  width: 100%;
  text-align: center;
}
</style>
