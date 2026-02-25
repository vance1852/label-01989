<template>
  <div>
    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;">
      <h2 style="margin: 0;">用户管理</h2>
    </div>
    <a-table :dataSource="users" :columns="columns" rowKey="id" :loading="loading"
             :pagination="{ current: page, total, pageSize: 20, onChange: p => { page = p; fetchUsers() } }">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'avatar'">
          <a-avatar :size="32" :src="record.avatar" style="background: #4f46e5;">
            {{ (record.nickname || 'U')[0] }}
          </a-avatar>
        </template>
        <template v-if="column.key === 'role'">
          <a-tag :color="record.role === 1 ? 'red' : 'blue'">{{ record.role === 1 ? '管理员' : '普通用户' }}</a-tag>
        </template>
        <template v-if="column.key === 'status'">
          <a-tag :color="record.status === 1 ? 'green' : 'default'">{{ record.status === 1 ? '正常' : '禁用' }}</a-tag>
        </template>
        <template v-if="column.key === 'createdAt'">
          {{ formatTime(record.createdAt) }}
        </template>
        <template v-if="column.key === 'action'">
          <a-space>
            <a @click="openEdit(record)">编辑</a>
            <template v-if="!isSuperAdmin(record)">
              <a-popconfirm v-if="record.role !== 1" title="确认设为管理员？" @confirm="setRole(record.id, 1)">
                <a>设为管理员</a>
              </a-popconfirm>
              <a-popconfirm v-if="record.role === 1" title="确认取消管理员？" @confirm="setRole(record.id, 0)">
                <a>取消管理员</a>
              </a-popconfirm>
              <a-popconfirm v-if="record.status === 1" title="确认禁用该用户？" @confirm="setStatus(record.id, 0)">
                <a style="color: #faad14;">禁用</a>
              </a-popconfirm>
              <a-popconfirm v-if="record.status !== 1" title="确认启用该用户？" @confirm="setStatus(record.id, 1)">
                <a style="color: #52c41a;">启用</a>
              </a-popconfirm>
              <a-popconfirm title="确认删除？" @confirm="handleDelete(record.id)">
                <a style="color: #ff4d4f;">删除</a>
              </a-popconfirm>
            </template>
            <span v-else style="color: #94a3b8; font-size: 12px;">超级管理员</span>
          </a-space>
        </template>
      </template>
    </a-table>

    <a-modal v-model:open="editVisible" title="编辑用户" @ok="handleEditOk" :confirmLoading="editLoading">
      <a-form layout="vertical">
        <a-form-item label="用户名">
          <a-input :value="editForm.username" disabled />
        </a-form-item>
        <a-form-item label="昵称">
          <a-input v-model:value="editForm.nickname" placeholder="请输入昵称" />
        </a-form-item>
        <a-form-item label="邮箱">
          <a-input v-model:value="editForm.email" placeholder="请输入邮箱" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { getUsers, updateUserRole, updateUserStatus, deleteUser, updateUser } from '../api'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'

const users = ref([])
const loading = ref(false)
const page = ref(1)
const total = ref(0)
const editVisible = ref(false)
const editLoading = ref(false)
const editForm = reactive({ id: null, username: '', nickname: '', email: '' })

const columns = [
  { title: '头像', key: 'avatar', width: 60 },
  { title: 'ID', dataIndex: 'id', width: 60 },
  { title: '用户名', dataIndex: 'username' },
  { title: '昵称', dataIndex: 'nickname' },
  { title: '邮箱', dataIndex: 'email' },
  { title: '角色', key: 'role', width: 100 },
  { title: '状态', key: 'status', width: 80 },
  { title: '注册时间', key: 'createdAt', width: 170 },
  { title: '操作', key: 'action', width: 320 }
]

const isSuperAdmin = record => record.id === 1

const formatTime = t => t ? dayjs(t).format('YYYY-MM-DD HH:mm:ss') : '-'

const fetchUsers = async () => {
  loading.value = true
  try {
    const res = await getUsers({ page: page.value, size: 20 })
    users.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

const setRole = async (id, role) => {
  await updateUserRole(id, role)
  message.success('角色已更新')
  fetchUsers()
}

const setStatus = async (id, status) => {
  await updateUserStatus(id, status)
  message.success('状态已更新')
  fetchUsers()
}

const handleDelete = async (id) => {
  await deleteUser(id)
  message.success('已删除')
  fetchUsers()
}

const openEdit = record => {
  editForm.id = record.id
  editForm.username = record.username
  editForm.nickname = record.nickname || ''
  editForm.email = record.email || ''
  editVisible.value = true
}

const handleEditOk = async () => {
  editLoading.value = true
  try {
    await updateUser(editForm.id, { nickname: editForm.nickname, email: editForm.email })
    message.success('用户信息已更新')
    editVisible.value = false
    fetchUsers()
  } finally { editLoading.value = false }
}

onMounted(fetchUsers)
</script>
