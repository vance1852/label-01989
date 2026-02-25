<template>
  <div class="my-articles">
    <div class="page-header">
      <h2>我的文章</h2>
    </div>

    <a-tabs v-model:activeKey="tab" @change="onTabChange">
      <a-tab-pane key="all" tab="全部" />
      <a-tab-pane key="published" tab="已发布" />
      <a-tab-pane key="draft" tab="草稿" />
    </a-tabs>

    <div v-for="article in articles" :key="article.id" class="article-item card">
      <div class="item-body">
        <div class="item-top">
          <a-tag v-if="article.status === 0" color="orange">草稿</a-tag>
          <a-tag v-else color="green">已发布</a-tag>
          <span class="item-date">{{ formatDate(article.createdAt) }}</span>
        </div>
        <h3 class="item-title" @click="$router.push(`/article/${article.id}`)">{{ article.title }}</h3>
        <p class="item-summary">{{ article.summary || article.content?.substring(0, 100) + '...' }}</p>
        <div class="item-actions">
          <span class="item-stat">👁 {{ article.viewCount || 0 }} 阅读</span>
          <div class="item-btns">
            <a-button size="small" @click="$router.push(`/write/${article.id}`)">编辑</a-button>
            <a-popconfirm title="确认删除？" @confirm="handleDelete(article.id)">
              <a-button size="small" danger>删除</a-button>
            </a-popconfirm>
          </div>
        </div>
      </div>
      <div class="item-cover" v-if="article.coverImage">
        <img :src="article.coverImage" :alt="article.title" />
      </div>
    </div>

    <div class="pagination-wrap" v-if="total > 0">
      <a-pagination v-model:current="page" :total="total" :pageSize="10"
                    @change="fetchArticles" show-less-items />
    </div>
    <a-empty v-if="!loading && articles.length === 0" description="暂无文章" />
    <div v-if="loading" style="text-align: center; padding: 48px;">
      <a-spin size="large" />
    </div>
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

const onTabChange = () => { page.value = 1; fetchArticles() }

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
  margin-bottom: 16px;
  h2 { font-size: 22px; font-weight: 700; color: #1e293b; margin: 0; }
}
.article-item {
  display: flex;
  gap: 20px;
  padding: 20px 24px;
  margin-bottom: 12px;
  cursor: default;
}
.item-body { flex: 1; min-width: 0; }
.item-top {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  .item-date { font-size: 12px; color: #94a3b8; }
}
.item-title {
  font-size: 17px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 6px;
  cursor: pointer;
  &:hover { color: #4f46e5; }
}
.item-summary {
  font-size: 13px;
  color: #64748b;
  line-height: 1.6;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.item-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  .item-stat { font-size: 12px; color: #94a3b8; }
  .item-btns { display: flex; gap: 8px; }
}
.item-cover {
  flex-shrink: 0;
  width: 160px;
  height: 100px;
  border-radius: 8px;
  overflow: hidden;
  img { width: 100%; height: 100%; object-fit: cover; }
}
.pagination-wrap { text-align: center; padding: 24px 0; }
</style>
