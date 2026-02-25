<template>
  <a-layout class="admin-layout">
    <a-layout-sider v-model:collapsed="collapsed" :trigger="null" collapsible theme="dark">
      <div class="logo">
        <span v-if="!collapsed">TechBlog</span>
        <span v-else>TB</span>
      </div>
      <a-menu theme="dark" mode="inline" :selectedKeys="selectedKeys">
        <a-menu-item key="articles" @click="$router.push('/articles')">
          <template #icon><FileTextOutlined /></template>
          <span>文章管理</span>
        </a-menu-item>
        <a-menu-item key="categories" @click="$router.push('/categories')">
          <template #icon><AppstoreOutlined /></template>
          <span>分类管理</span>
        </a-menu-item>
        <a-menu-item key="tags" @click="$router.push('/tags')">
          <template #icon><TagsOutlined /></template>
          <span>标签管理</span>
        </a-menu-item>
        <a-menu-item key="comments" @click="$router.push('/comments')">
          <template #icon><MessageOutlined /></template>
          <span>评论管理</span>
        </a-menu-item>
        <a-menu-item key="users" @click="$router.push('/users')">
          <template #icon><TeamOutlined /></template>
          <span>用户管理</span>
        </a-menu-item>
      </a-menu>
    </a-layout-sider>
    <a-layout>
      <a-layout-header class="admin-header">
        <div class="header-left">
          <MenuFoldOutlined v-if="!collapsed" @click="collapsed = true" class="trigger" />
          <MenuUnfoldOutlined v-else @click="collapsed = false" class="trigger" />
        </div>
        <div class="header-right">
          <span class="username">{{ userStore.user?.nickname || '管理员' }}</span>
          <a-button type="link" danger @click="handleLogout">退出</a-button>
        </div>
      </a-layout-header>
      <a-layout-content class="admin-content">
        <router-view />
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import {
  FileTextOutlined, AppstoreOutlined, TagsOutlined,
  MenuFoldOutlined, MenuUnfoldOutlined, MessageOutlined, TeamOutlined
} from '@ant-design/icons-vue'

const collapsed = ref(false)
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const selectedKeys = computed(() => {
  const path = route.path
  if (path.startsWith('/articles')) return ['articles']
  if (path.startsWith('/categories')) return ['categories']
  if (path.startsWith('/tags')) return ['tags']
  if (path.startsWith('/comments')) return ['comments']
  if (path.startsWith('/users')) return ['users']
  return ['articles']
})

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style lang="scss" scoped>
.admin-layout { min-height: 100vh; }
:deep(.ant-layout-sider) {
  position: sticky;
  top: 0;
  height: 100vh;
  overflow: hidden;
}
.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 20px;
  font-weight: 700;
  background: rgba(255,255,255,0.05);
}
.admin-header {
  background: #fff;
  padding: 0 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
}
.trigger { font-size: 18px; cursor: pointer; &:hover { color: #1890ff; } }
.header-right { display: flex; align-items: center; gap: 12px; }
.username { color: #333; }
.admin-content { margin: 24px; }
</style>
