<template>
  <div class="my-articles">
    <div class="page-header">
      <h2>我的文章</h2>
      <span class="article-count">共 {{ total }} 篇</span>
    </div>

    <div class="tab-bar">
      <span class="tab-item" :class="{ active: tab === 'all' }" @click="switchTab('all')">全部</span>
      <span class="tab-item" :class="{ active: tab === 'published' }" @click="switchTab('published')">已发布</span>
      <span class="tab-item" :class="{ active: tab === 'draft' }" @click="switchTab('draft')">草稿</span>
    </div>

    <div v-for="article in articles" :key="article.id" class="article-card">
      <div class="article-card-inner">
        <div class="article-body">
          <div class="article-meta">
            <span class="status-tag" :class="article.status === 1 ? 'published' : 'draft'">
              {{ article.status === 1 ? '已发布' : '草稿' }}
            </span>
            <span class="sep">·</span>
            <span class="date">{{ formatDate(article.createdAt) }}</span>
          </div>
          <h3 class="article-title" @click="$router.push(`/article/${article.id}`)">{{ article.title }}</h3>
          <p class="article-summary">{{ article.summary || article.content?.substring(0, 120) + '...' }}</p>
          <div class="article-footer">
            <span class="stat">👁 {{ article.viewCount || 0 }} 阅读</span>
            <div class="action-btns">
              <button class="btn-edit" @click="$router.push(`/write/${article.id}`)">编辑</button>
              <a-popconfirm title="确认删除这篇文章？" @confirm="handleDelete(article.id)">
                <button class="btn-delete">删除</button>
              </a-popconfirm>
            </div>
          </div>
        </div>
        <div class="article-cover" v-if="article.coverImage">
          <img :src="article.coverImage" :alt="article.title" loading="lazy" />
        </div>
      </div>
    </div>

    <div class="pagination-wrap" v-if="total > 0">
      <a-pagination v-model:current="page" :total="total" :pageSize="10"
                    @change="fetchArticles" show-less-items />
    </div>
    <a-empty v-if="!loading && articles.length === 0" description="暂无文章" />
    <div v-if="loading" class="loading-wrap"><a-spin size="large" /></div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getArticles, deleteArticle } from '../api'
import { useUserStore } from '../store/user'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'

const userStore = useUserStore()
const articles = ref([])
const loading = ref(false)
const page = ref(1)
const total = ref(0)
const tab = ref('all')

const fetchArticles = async () => {
  loading.value = true
  try {
    const params = { page: page.value, size: 10, authorId: userStore.user?.id }
    if (tab.value === 'published') params.status = 1
    else if (tab.value === 'draft') params.status = 0
    const res = await getArticles(params)
    articles.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

const switchTab = (key) => { tab.value = key; page.value = 1; fetchArticles() }

const handleDelete = async (id) => {
  await deleteArticle(id)
  message.success('已删除')
  fetchArticles()
}

const formatDate = d => d ? dayjs(d).format('YYYY-MM-DD HH:mm') : ''

onMounted(fetchArticles)
</script>

<style lang="scss" scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  h2 { font-size: 20px; font-weight: 700; color: #1e293b; margin: 0; }
  .article-count {
    font-size: 13px;
    color: #94a3b8;
    background: #f1f5f9;
    padding: 4px 12px;
    border-radius: 20px;
  }
}

.tab-bar {
  display: flex;
  gap: 4px;
  margin-bottom: 20px;
  border-bottom: 2px solid #f1f5f9;
  padding-bottom: 0;
}
.tab-item {
  padding: 8px 20px;
  font-size: 14px;
  font-weight: 500;
  color: #64748b;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  margin-bottom: -2px;
  transition: all 0.2s;
  &:hover { color: #4f46e5; }
  &.active {
    color: #4f46e5;
    border-bottom-color: #4f46e5;
    font-weight: 600;
  }
}

.article-card {
  background: #fff;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  padding: 20px 24px;
  margin-bottom: 16px;
  transition: all 0.25s ease;
  &:hover {
    border-color: #c7d2fe;
    box-shadow: 0 4px 12px rgba(79, 70, 229, 0.08);
    transform: translateY(-2px);
    .article-title { color: #4f46e5; }
    .article-cover img { transform: scale(1.05); }
  }
}

.article-card-inner { display: flex; gap: 20px; }
.article-body { flex: 1; min-width: 0; }

.article-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
  .sep { color: #cbd5e1; }
  .date { font-size: 12px; color: #94a3b8; }
}

.status-tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  &.published { background: #ecfdf5; color: #059669; }
  &.draft { background: #fff7ed; color: #ea580c; }
}

.article-title {
  font-size: 17px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 8px;
  line-height: 1.5;
  cursor: pointer;
  transition: color 0.2s;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-summary {
  font-size: 13px;
  color: #64748b;
  line-height: 1.6;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  .stat { font-size: 12px; color: #94a3b8; }
}

.action-btns {
  display: flex;
  gap: 8px;
}

.btn-edit, .btn-delete {
  padding: 4px 14px;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid;
}
.btn-edit {
  background: #f8fafc;
  color: #475569;
  border-color: #e2e8f0;
  &:hover { background: #eef2ff; color: #4f46e5; border-color: #c7d2fe; }
}
.btn-delete {
  background: #fff;
  color: #ef4444;
  border-color: #fecaca;
  &:hover { background: #fef2f2; border-color: #f87171; }
}

.article-cover {
  flex-shrink: 0;
  width: 180px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  img {
    width: 100%; height: 100%;
    object-fit: cover;
    transition: transform 0.3s;
  }
}

.pagination-wrap { text-align: center; padding: 28px 0 8px; }
.loading-wrap { text-align: center; padding: 48px; }
</style>
