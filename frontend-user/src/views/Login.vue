<template>
  <div class="login-wrap">
    <div class="login-card">
      <div class="card-header">
        <span class="card-icon">👋</span>
        <h2>欢迎回来</h2>
        <p>登录你的 TechBlog 账号</p>
      </div>
      <a-form :model="form" @finish="handleLogin" layout="vertical">
        <a-form-item name="username" :rules="[{ required: true, message: '请输入用户名' }]">
          <a-input v-model:value="form.username" size="large" placeholder="用户名">
            <template #prefix><span style="color:#94a3b8">👤</span></template>
          </a-input>
        </a-form-item>
        <a-form-item name="password" :rules="[{ required: true, message: '请输入密码' }]">
          <a-input-password v-model:value="form.password" size="large" placeholder="密码">
            <template #prefix><span style="color:#94a3b8">🔒</span></template>
          </a-input-password>
        </a-form-item>
        <a-form-item>
          <a-button type="primary" html-type="submit" :loading="loading" block size="large" class="submit-btn">
            登 录
          </a-button>
        </a-form-item>
      </a-form>
      <p class="switch-link">还没有账号？<router-link to="/register">立即注册</router-link></p>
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
  } catch {} finally { loading.value = false }
}
</script>

<style lang="scss" scoped>
.login-wrap {
  display: flex;
  justify-content: center;
  padding: 60px 16px;
}

.login-card {
  width: 380px;
  background: #fff;
  border-radius: 16px;
  padding: 36px 32px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
}

.card-header {
  text-align: center;
  margin-bottom: 28px;
  .card-icon { font-size: 36px; display: block; margin-bottom: 12px; }
  h2 { font-size: 22px; font-weight: 700; color: #1e293b; margin: 0 0 4px; }
  p { font-size: 13px; color: #94a3b8; margin: 0; }
}

.submit-btn {
  height: 44px;
  border-radius: 10px;
  font-weight: 600;
  font-size: 15px;
  background: #4f46e5;
  border-color: #4f46e5;
  &:hover { background: #4338ca; border-color: #4338ca; }
}

:deep(.ant-input-lg), :deep(.ant-input-password-large .ant-input) {
  border-radius: 10px;
}

.switch-link {
  text-align: center;
  color: #94a3b8;
  font-size: 13px;
  margin-top: 12px;
  a { color: #4f46e5; font-weight: 600; &:hover { color: #4338ca; } }
}
</style>
