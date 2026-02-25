<template>
  <div class="login-page">
    <div class="login-left">
      <div class="left-bg">
        <div class="orb orb-1"></div>
        <div class="orb orb-2"></div>
      </div>
      <div class="left-content">
        <h1>TechBlog</h1>
        <p>管理后台</p>
        <div class="left-desc">管理文章、分类、标签、用户和评论</div>
      </div>
    </div>
    <div class="login-right">
      <div class="login-card">
        <div class="login-header">
          <h2>管理员登录</h2>
          <p>请使用管理员账号登录</p>
        </div>
        <a-form :model="form" @finish="handleLogin" layout="vertical">
          <a-form-item label="用户名" name="username" :rules="[{ required: true, message: '请输入用户名' }]">
            <a-input v-model:value="form.username" size="large" placeholder="请输入管理员用户名" />
          </a-form-item>
          <a-form-item label="密码" name="password" :rules="[{ required: true, message: '请输入密码' }]">
            <a-input-password v-model:value="form.password" size="large" placeholder="请输入密码" />
          </a-form-item>
          <a-form-item>
            <a-button type="primary" html-type="submit" :loading="loading" block size="large" class="submit-btn">
              登 录
            </a-button>
          </a-form-item>
        </a-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { message } from 'ant-design-vue'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const handleLogin = async () => {
  loading.value = true
  try {
    await userStore.login(form)
    message.success('登录成功')
    router.push('/')
  } catch (e) {
    if (e?.message) message.error(e.message)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  display: flex;
}

.login-left {
  flex: 1;
  background: #0f172a;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.left-bg {
  position: absolute;
  inset: 0;
}
.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
}
.orb-1 { width: 350px; height: 350px; background: #4f46e5; top: -80px; left: -60px; opacity: 0.5; }
.orb-2 { width: 280px; height: 280px; background: #7c3aed; bottom: -60px; right: -40px; opacity: 0.4; }

.left-content {
  position: relative;
  z-index: 1;
  text-align: center;
  h1 {
    font-size: 48px;
    font-weight: 800;
    background: linear-gradient(135deg, #a5b4fc, #818cf8, #c084fc);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    margin-bottom: 8px;
  }
  p {
    font-size: 18px;
    color: #94a3b8;
    font-weight: 500;
    margin-bottom: 16px;
  }
  .left-desc {
    font-size: 14px;
    color: #64748b;
  }
}

.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f8fafc;
}

.login-card {
  width: 400px;
  background: #fff;
  border-radius: 16px;
  padding: 40px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05), 0 10px 15px -3px rgba(0,0,0,0.05);
}

.login-header {
  margin-bottom: 32px;
  h2 { font-size: 26px; font-weight: 700; color: #1e293b; margin-bottom: 6px; }
  p { font-size: 14px; color: #94a3b8; }
}

.submit-btn {
  height: 46px;
  border-radius: 10px;
  font-weight: 600;
  font-size: 15px;
}

:deep(.ant-input-lg), :deep(.ant-input-password-large .ant-input) {
  border-radius: 10px;
}
</style>
