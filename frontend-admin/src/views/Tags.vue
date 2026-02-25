<template>
  <div class="page-container">
    <div class="card">
      <div class="page-header">
        <h2>标签管理</h2>
        <a-button type="primary" @click="showModal()">新建标签</a-button>
      </div>
      <a-table :dataSource="list" :columns="columns" :loading="loading" rowKey="id">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-popconfirm title="确定删除？" @confirm="handleDelete(record.id)">
              <a-button type="link" danger size="small">删除</a-button>
            </a-popconfirm>
          </template>
        </template>
      </a-table>
    </div>

    <a-modal v-model:open="modalVisible" title="新建标签" @ok="handleSubmit" :confirmLoading="submitting">
      <a-form :model="form" layout="vertical">
        <a-form-item label="标签名称" :rules="[{ required: true }]">
          <a-input v-model:value="form.name" placeholder="标签名称" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getTags, createTag, deleteTag } from '../api'
import { message } from 'ant-design-vue'

const list = ref([])
const loading = ref(false)
const modalVisible = ref(false)
const submitting = ref(false)
const form = reactive({ name: '' })

const columns = [
  { title: 'ID', dataIndex: 'id', width: 60 },
  { title: '名称', dataIndex: 'name' },
  { title: '操作', key: 'action', width: 100 }
]

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getTags()
    list.value = res.data
  } finally { loading.value = false }
}

const showModal = () => {
  form.name = ''
  modalVisible.value = true
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    await createTag(form)
    message.success('创建成功')
    modalVisible.value = false
    fetchData()
  } finally { submitting.value = false }
}

const handleDelete = async id => {
  await deleteTag(id)
  message.success('删除成功')
  fetchData()
}

onMounted(fetchData)
</script>
