<template>
  <div class="my-favorites">
    <div class="page-header">
      <h2>我的收藏</h2>
      <span class="article-count">共 {{ total }} 篇</span>
    </div>

    <div v-for="article in articles" :key="article.id" class="article-card">
      <div class="article-card-inner">
        <div class="article-body">
          <div class="article-meta">
            <a-avatar :size="20" :src="article.authorAvatar" style="background: #4f46e5">
              {{ (article.authorName || 'U')[0] }}
            </a-avatar>
            <span class="author">{{ article.authorName }}</span>
            <span class="sep">·</span>
            <span class="date">{{ formatDate(article.createdAt) }}</span>
          </div>
          <h3 class="article-title" @click="$router.push(`/article/${article.id}`)">{{ article.title }}</h3>
          <p class="article-summary">{{ article.summary || article.content?.substring(0, 120) + '...' }}</p>
          <div class="article-footer">
            <span class="stat">👁 {{ article.viewCount || 0 }} 阅读</span>
            <span class="stat">⭐ {{ article.favoriteCount || 0 }} 收藏</span>
            <button class="btn-unfavorite" @click="handleUnfavorite(article.id)">取消收藏</button>
          </div>
        </div>
        <div class="article-cover" v-if="article.coverImage">
          <img :src="article.coverImage" :alt="article.title" loading="lazy" />
        </div>
      </div>
    </div>

    <div class="pagination-wrap" v-if="total > 0">
      <a-pagination v-model:current="page" :total="total" :pageSize="10"
                    @change="fetchFavorites" show-less-items />
    </div>
    <a-empty v-if="!loading && articles.length === 0" description="暂无收藏文章" />
    <div v-if="loading" class="loading-wrap"><a-spin size="large" /></div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyFavorites, unfavoriteArticle } from '../api'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'

const articles = ref([])
const loading = ref(false)
const page = ref(1)
const total = ref(0)

const fetchFavorites = async () => {
  loading.value = true
  try {
    const res = await getMyFavorites({ page: page.value, size: 10 })
    articles.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

const handleUnfavorite = async (id) => {
  await unfavoriteArticle(id)
  message.success('已取消收藏')
  fetchFavorites()
}

const formatDate = d => d ? dayjs(d).format('YYYY-MM-DD HH:mm') : ''

onMounted(fetchFavorites)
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
  .author { font-size: 13px; color: #475569; font-weight: 500; }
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
  .stat { font-size: 12px; color: #94a3b8; margin-right: 12px; }
}

.btn-unfavorite {
  padding: 4px 14px;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid;
  background: #fff;
  color: #ef4444;
  border-color: #fecaca;
  margin-left: auto;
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