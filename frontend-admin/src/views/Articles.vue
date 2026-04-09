<template>
  <div class="page-container">
    <div class="card">
      <div class="page-header">
        <h2>文章管理</h2>
        <a-button type="primary" @click="$router.push('/articles/edit')">新建文章</a-button>
      </div>
      <a-table :dataSource="articles" :columns="columns" :loading="loading" :pagination="pagination"
               @change="handleTableChange" rowKey="id" :scroll="{ x: 800 }">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-tag :color="record.status === 1 ? 'green' : 'orange'">
              {{ record.status === 1 ? '已发布' : '草稿' }}
            </a-tag>
          </template>
          <template v-if="column.key === 'createdAt'">
            {{ formatDate(record.createdAt) }}
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="$router.push(`/articles/edit/${record.id}`)">编辑</a-button>
              <a-popconfirm title="确定删除？" @confirm="handleDelete(record.id)">
                <a-button type="link" danger size="small">删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getArticles, deleteArticle } from '../api'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'

const articles = ref([])
const loading = ref(false)
const pagination = ref({ current: 1, pageSize: 10, total: 0 })

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '标题', dataIndex: 'title', key: 'title', ellipsis: true },
  { title: '作者', dataIndex: 'authorName', key: 'authorName', width: 100 },
  { title: '浏览', dataIndex: 'viewCount', key: 'viewCount', width: 70 },
  { title: '收藏', dataIndex: 'favoriteCount', key: 'favoriteCount', width: 70 },
  { title: '状态', key: 'status', width: 80 },
  { title: '创建时间', key: 'createdAt', width: 160 },
  { title: '操作', key: 'action', width: 140, fixed: 'right' }
]

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getArticles({
      page: pagination.value.current,
      size: pagination.value.pageSize,
      status: null
    })
    articles.value = res.data.records
    pagination.value.total = res.data.total
  } finally {
    loading.value = false
  }
}

const handleTableChange = p => {
  pagination.value.current = p.current
  fetchData()
}

const handleDelete = async id => {
  await deleteArticle(id)
  message.success('删除成功')
  fetchData()
}

const formatDate = d => d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '-'

onMounted(fetchData)
</script>
