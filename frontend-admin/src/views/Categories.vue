<template>
  <div class="page-container">
    <div class="card">
      <div class="page-header">
        <h2>分类管理</h2>
        <a-button type="primary" @click="showModal()">新建分类</a-button>
      </div>
      <a-table :dataSource="list" :columns="columns" :loading="loading" rowKey="id">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="showModal(record)">编辑</a-button>
              <a-popconfirm title="确定删除？" @confirm="handleDelete(record.id)">
                <a-button type="link" danger size="small">删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>

    <a-modal v-model:open="modalVisible" :title="editItem ? '编辑分类' : '新建分类'" @ok="handleSubmit" :confirmLoading="submitting">
      <a-form :model="form" layout="vertical">
        <a-form-item label="名称" :rules="[{ required: true }]">
          <a-input v-model:value="form.name" placeholder="分类名称" />
        </a-form-item>
        <a-form-item label="描述">
          <a-input v-model:value="form.description" placeholder="分类描述" />
        </a-form-item>
        <a-form-item label="排序">
          <a-input-number v-model:value="form.sortOrder" :min="0" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getCategories, createCategory, updateCategory, deleteCategory } from '../api'
import { message } from 'ant-design-vue'

const list = ref([])
const loading = ref(false)
const modalVisible = ref(false)
const submitting = ref(false)
const editItem = ref(null)
const form = reactive({ name: '', description: '', sortOrder: 0 })

const columns = [
  { title: 'ID', dataIndex: 'id', width: 60 },
  { title: '名称', dataIndex: 'name' },
  { title: '描述', dataIndex: 'description' },
  { title: '排序', dataIndex: 'sortOrder', width: 80 },
  { title: '操作', key: 'action', width: 140 }
]

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getCategories()
    list.value = res.data
  } finally { loading.value = false }
}

const showModal = (item = null) => {
  editItem.value = item
  if (item) {
    Object.assign(form, { name: item.name, description: item.description, sortOrder: item.sortOrder })
  } else {
    Object.assign(form, { name: '', description: '', sortOrder: 0 })
  }
  modalVisible.value = true
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    if (editItem.value) {
      await updateCategory(editItem.value.id, form)
      message.success('更新成功')
    } else {
      await createCategory(form)
      message.success('创建成功')
    }
    modalVisible.value = false
    fetchData()
  } finally { submitting.value = false }
}

const handleDelete = async id => {
  await deleteCategory(id)
  message.success('删除成功')
  fetchData()
}

onMounted(fetchData)
</script>
