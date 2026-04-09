<template>
  <div class="favorites-page">
    <div class="page-header">
      <h1 class="page-title">
        <StarFilled class="title-icon" /> 我的收藏
      </h1>
      <p class="page-desc">共收藏 {{ total }} 篇文章</p>
    </div>

    <div v-if="loading" class="loading-wrap">
      <a-spin size="large" />
    </div>

    <div v-else-if="favorites.length === 0" class="empty-wrap">
      <a-empty description="还没有收藏任何文章">
        <template #extra>
          <a-button type="primary" @click="$router.push('/')">去浏览文章</a-button>
        </template>
      </a-empty>
    </div>

    <div v-else class="favorites-list">
      <div
        v-for="item in favorites"
        :key="item.id"
        class="favorite-card"
        @click="$router.push(`/article/${item.articleId}`)"
      >
        <div class="card-cover" v-if="item.coverImage">
          <img :src="item.coverImage" :alt="item.title" />
        </div>
        <div class="card-content">
          <h3 class="card-title">{{ item.title }}</h3>
          <p class="card-summary">{{ item.summary }}</p>
          <div class="card-meta">
            <div class="meta-left">
              <a-avatar :size="20" :src="item.authorAvatar" style="background: #4f46e5">
                {{ (item.authorName || 'U')[0] }}
              </a-avatar>
              <span class="author-name">{{ item.authorName }}</span>
              <span class="meta-divider">·</span>
              <span>{{ formatDate(item.createdAt) }}</span>
            </div>
            <div class="meta-right">
              <span><EyeOutlined /> {{ item.viewCount || 0 }}</span>
              <span><StarFilled class="favorited-icon" /> {{ item.favoriteCount || 0 }}</span>
            </div>
          </div>
        </div>
        <div class="card-actions" @click.stop>
          <a-popconfirm
            title="确定取消收藏？"
            @confirm="handleUnfavorite(item.articleId)"
          >
            <a-button type="link" danger size="small">
              <DeleteOutlined /> 取消收藏
            </a-button>
          </a-popconfirm>
        </div>
      </div>

      <div class="pagination-wrap">
        <a-pagination
          v-model:current="page"
          :total="total"
          :pageSize="size"
          @change="handlePageChange"
          showSizeChanger
          :pageSizeOptions="['10', '20', '50']"
          @showSizeChange="handleSizeChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyFavorites, unfavoriteArticle } from '../api'
import { message } from 'ant-design-vue'
import { StarFilled, EyeOutlined, DeleteOutlined } from '@ant-design/icons-vue'
import dayjs from 'dayjs'

const favorites = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)

const fetchFavorites = async () => {
  loading.value = true
  try {
    const res = await getMyFavorites(page.value, size.value)
    favorites.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleUnfavorite = async (articleId) => {
  try {
    await unfavoriteArticle(articleId)
    message.success('取消收藏成功')
    fetchFavorites()
  } catch (e) {
    // 错误已在拦截器中处理
  }
}

const handlePageChange = (newPage) => {
  page.value = newPage
  fetchFavorites()
}

const handleSizeChange = (current, newSize) => {
  size.value = newSize
  page.value = 1
  fetchFavorites()
}

const formatDate = d => d ? dayjs(d).format('YYYY-MM-DD') : '-'

onMounted(fetchFavorites)
</script>

<style lang="scss" scoped>
.favorites-page {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px 16px;
}

.page-header {
  margin-bottom: 32px;
  text-align: center;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;

  .title-icon {
    color: #f59e0b;
  }
}

.page-desc {
  color: #64748b;
  font-size: 14px;
}

.loading-wrap {
  text-align: center;
  padding: 80px;
}

.empty-wrap {
  padding: 60px 20px;
}

.favorites-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.favorite-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    transform: translateY(-2px);
  }
}

.card-cover {
  height: 160px;
  overflow: hidden;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.3s ease;
  }

  &:hover img {
    transform: scale(1.05);
  }
}

.card-content {
  padding: 20px 24px;
  flex: 1;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 8px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-summary {
  font-size: 14px;
  color: #64748b;
  line-height: 1.6;
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: #94a3b8;
}

.meta-left {
  display: flex;
  align-items: center;
  gap: 8px;

  .author-name {
    color: #475569;
    font-weight: 500;
  }

  .meta-divider {
    margin: 0 4px;
  }
}

.meta-right {
  display: flex;
  gap: 16px;

  span {
    display: inline-flex;
    align-items: center;
    gap: 4px;
  }

  .favorited-icon {
    color: #f59e0b;
  }
}

.card-actions {
  padding: 12px 24px;
  border-top: 1px solid #f1f5f9;
  display: flex;
  justify-content: flex-end;
}

.pagination-wrap {
  margin-top: 32px;
  display: flex;
  justify-content: center;
}
</style>
