<template>
  <div>
    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;">
      <h2 style="margin: 0;">评论管理</h2>
      <a-input-search v-model:value="articleId" placeholder="输入文章ID筛选（留空显示全部）" style="width: 280px;"
                      @search="onSearch" enter-button allow-clear />
    </div>
    <a-table :dataSource="comments" :columns="columns" rowKey="id" :loading="loading"
             :pagination="{ current: page, total, pageSize: 20, onChange: p => { page = p; fetchComments() } }">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'articleInfo'">
          <a-tooltip :title="record.articleTitle">
            <span class="ellipsis-cell">
              <span style="color: #94a3b8; margin-right: 4px;">#{{ record.articleId }}</span>
              {{ record.articleTitle || '-' }}
            </span>
          </a-tooltip>
        </template>
        <template v-if="column.key === 'content'">
          <a-tooltip :title="record.content">
            <span class="ellipsis-cell">{{ record.content }}</span>
          </a-tooltip>
        </template>
        <template v-if="column.key === 'status'">
          <a-tag :color="record.status === 1 ? 'green' : 'red'">
            {{ record.status === 1 ? '正常' : '隐藏' }}
          </a-tag>
        </template>
        <template v-if="column.key === 'createdAt'">
          {{ formatTime(record.createdAt) }}
        </template>
        <template v-if="column.key === 'action'">
          <a-space>
            <a v-if="record.status === 0" @click="handleUpdateStatus(record.id, 1)" style="color: #52c41a;">显示</a>
            <a v-else @click="handleUpdateStatus(record.id, 0)" style="color: #faad14;">隐藏</a>
            <a-popconfirm title="确认删除该评论？" @confirm="handleDelete(record.id)">
              <a style="color: #ff4d4f;">删除</a>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getComments, deleteComment, updateCommentStatus } from '../api'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'

const comments = ref([])
const loading = ref(false)
const page = ref(1)
const total = ref(0)
const articleId = ref('')

const columns = [
  { title: 'ID', dataIndex: 'id', width: 60 },
  { title: '文章', key: 'articleInfo', width: 200, ellipsis: true },
  { title: '用户', dataIndex: 'nickname', width: 100 },
  { title: '内容', key: 'content', ellipsis: true },
  { title: '状态', key: 'status', width: 80 },
  { title: '时间', key: 'createdAt', width: 170 },
  { title: '操作', key: 'action', width: 130 }
]

const formatTime = t => t ? dayjs(t).format('YYYY-MM-DD HH:mm:ss') : '-'

const fetchComments = async () => {
  loading.value = true
  try {
    const params = { page: page.value, size: 20 }
    if (articleId.value) params.articleId = articleId.value
    const res = await getComments(params)
    comments.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

const onSearch = () => { page.value = 1; fetchComments() }

const handleUpdateStatus = async (id, status) => {
  await updateCommentStatus(id, status)
  message.success(status === 1 ? '已显示' : '已隐藏')
  fetchComments()
}

const handleDelete = async (id) => {
  await deleteComment(id)
  message.success('已删除')
  fetchComments()
}

onMounted(fetchComments)
</script>

<style scoped>
.ellipsis-cell {
  display: block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
