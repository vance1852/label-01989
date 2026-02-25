<template>
  <div class="home-page">
    <!-- Hero Section -->
    <div class="hero-section">
      <div class="hero-bg">
        <div class="hero-orb hero-orb-1"></div>
        <div class="hero-orb hero-orb-2"></div>
        <div class="hero-orb hero-orb-3"></div>
        <div class="hero-grid"></div>
      </div>
      <div class="hero-content">
        <span class="hero-badge">&#9889; 技术博客平台</span>
        <h1>探索技术，<br/>与开发者共同成长</h1>
        <p>涵盖 Java、前端、DevOps、数据库等领域的深度原创文章</p>
        <div class="hero-search">
          <input v-model="keyword" class="search-input" placeholder="搜索文章、技术、关键词..."
                 @keyup.enter="fetchArticles" />
          <button class="search-btn" @click="fetchArticles">搜索</button>
        </div>
        <div class="hero-stats">
          <div class="hero-stat">
            <strong>{{ total }}</strong>
            <span>篇文章</span>
          </div>
          <div class="hero-stat-divider"></div>
          <div class="hero-stat">
            <strong>{{ categories.length }}</strong>
            <span>个分类</span>
          </div>
          <div class="hero-stat-divider"></div>
          <div class="hero-stat">
            <strong>{{ tags.length }}</strong>
            <span>个标签</span>
          </div>
        </div>
      </div>
    </div>

    <a-row :gutter="28" class="main-content">
      <a-col :span="17">
        <div class="section-header">
          <h2>{{ selectedCategory ? '分类筛选' : '最新文章' }}</h2>
          <span class="article-count">共 {{ total }} 篇</span>
        </div>

        <div v-for="article in articles" :key="article.id" class="article-card"
             @click="$router.push(`/article/${article.id}`)">
          <div class="article-card-inner">
            <div class="article-body">
              <div class="article-meta">
                <a-avatar :size="24" :src="article.authorAvatar" style="background: #4f46e5; font-size: 11px;">
                  {{ (article.authorName || 'U')[0] }}
                </a-avatar>
                <span class="author">{{ article.authorName }}</span>
                <span class="sep">·</span>
                <span class="date">{{ formatDate(article.createdAt) }}</span>
              </div>
              <h3 class="article-title">{{ article.title }}</h3>
              <p class="article-summary">{{ article.summary || article.content?.substring(0, 120) + '...' }}</p>
              <div class="article-footer">
                <span class="stat"><EyeOutlined /> {{ article.viewCount || 0 }} 阅读</span>
              </div>
            </div>
            <div class="article-cover" v-if="article.coverImage">
              <img :src="article.coverImage" :alt="article.title" loading="lazy" />
            </div>
          </div>
        </div>

        <div class="pagination-wrap" v-if="total > 0">
          <a-pagination v-model:current="page" :total="total" :pageSize="pageSize"
                        @change="fetchArticles" show-less-items />
        </div>
        <a-empty v-if="!loading && articles.length === 0" description="暂无文章" />
        <div v-if="loading" class="loading-wrap">
          <a-spin size="large" />
        </div>
      </a-col>

      <a-col :span="7">
        <div class="sidebar-card card">
          <h3 class="sidebar-title">
            <AppstoreOutlined /> 分类
          </h3>
          <div class="category-list">
            <a class="category-item" :class="{ active: !selectedCategory }" @click="selectCategory(null)">
              <span>全部文章</span>
              <span class="cat-count">{{ total }}</span>
            </a>
            <a v-for="c in categories" :key="c.id" class="category-item"
               :class="{ active: selectedCategory === c.id }"
               @click="selectCategory(c.id)">
              <span>{{ c.name }}</span>
            </a>
          </div>
        </div>

        <div class="sidebar-card card">
          <h3 class="sidebar-title">
            <TagsOutlined /> 热门标签
          </h3>
          <div class="tag-cloud">
            <span v-for="t in tags" :key="t.id" class="tag-pill">{{ t.name }}</span>
          </div>
        </div>

        <div class="sidebar-card card about-card">
          <h3 class="sidebar-title">
            <InfoCircleOutlined /> 关于
          </h3>
          <p class="about-text">
            TechBlog 是一个专注于技术分享的博客平台，涵盖 Java、前端、DevOps、数据库等领域的深度文章。
          </p>
        </div>
      </a-col>
    </a-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getArticles, getCategories, getTags } from '../api'
import { EyeOutlined, AppstoreOutlined, TagsOutlined, InfoCircleOutlined } from '@ant-design/icons-vue'
import dayjs from 'dayjs'

const articles = ref([])
const categories = ref([])
const tags = ref([])
const loading = ref(false)
const keyword = ref('')
const page = ref(1)
const pageSize = 10
const total = ref(0)
const selectedCategory = ref(null)

const fetchArticles = async () => {
  loading.value = true
  try {
    const res = await getArticles({
      page: page.value, size: pageSize,
      keyword: keyword.value || undefined,
      categoryId: selectedCategory.value || undefined
    })
    articles.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

const selectCategory = id => {
  selectedCategory.value = id
  page.value = 1
  fetchArticles()
}

const formatDate = d => d ? dayjs(d).format('YYYY-MM-DD') : ''

onMounted(async () => {
  const [catRes, tagRes] = await Promise.all([getCategories(), getTags()])
  categories.value = catRes.data
  tags.value = tagRes.data
  fetchArticles()
})
</script>

<style lang="scss" scoped>
.hero-section {
  background: #0f172a;
  border-radius: 20px;
  padding: 64px 40px 56px;
  margin-bottom: 36px;
  position: relative;
  overflow: hidden;
  text-align: center;
}

.hero-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.hero-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.5;
}
.hero-orb-1 {
  width: 400px; height: 400px;
  background: #4f46e5;
  top: -120px; left: -80px;
}
.hero-orb-2 {
  width: 350px; height: 350px;
  background: #7c3aed;
  bottom: -100px; right: -60px;
}
.hero-orb-3 {
  width: 200px; height: 200px;
  background: #06b6d4;
  top: 40%; left: 60%;
  opacity: 0.3;
}

.hero-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255,255,255,0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255,255,255,0.03) 1px, transparent 1px);
  background-size: 40px 40px;
}

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 640px;
  margin: 0 auto;
}

.hero-badge {
  display: inline-block;
  padding: 6px 16px;
  border-radius: 20px;
  background: rgba(79, 70, 229, 0.3);
  border: 1px solid rgba(79, 70, 229, 0.4);
  color: #a5b4fc;
  font-size: 13px;
  font-weight: 500;
  margin-bottom: 20px;
  letter-spacing: 0.3px;
}

.hero-content h1 {
  font-size: 36px;
  font-weight: 800;
  color: #f1f5f9;
  line-height: 1.3;
  margin-bottom: 12px;
  letter-spacing: -0.5px;
}

.hero-content p {
  font-size: 16px;
  color: #94a3b8;
  margin-bottom: 28px;
  line-height: 1.6;
}

.hero-search {
  max-width: 520px;
  margin: 0 auto 28px;
  display: flex;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 4px 24px rgba(0,0,0,0.3);
}
.search-input {
  flex: 1;
  height: 44px;
  border: none;
  outline: none;
  padding: 0 16px;
  font-size: 14px;
  color: #1e293b;
  background: #fff;
  &::placeholder { color: #94a3b8; }
}
.search-btn {
  height: 44px;
  line-height: 44px;
  padding: 0 24px;
  background: #4f46e5;
  color: #fff;
  border: none;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  white-space: nowrap;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s;
  &:hover { background: #4338ca; }
}

.hero-stats {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 24px;
}

.hero-stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  strong {
    font-size: 22px;
    font-weight: 700;
    color: #f1f5f9;
  }
  span {
    font-size: 12px;
    color: #64748b;
  }
}

.hero-stat-divider {
  width: 1px;
  height: 32px;
  background: rgba(255,255,255,0.1);
}

.main-content { margin-top: 8px; }

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  h2 {
    font-size: 20px;
    font-weight: 700;
    color: #1e293b;
  }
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
  cursor: pointer;
  transition: all 0.25s ease;
  &:hover {
    border-color: #c7d2fe;
    box-shadow: 0 4px 12px rgba(79, 70, 229, 0.08);
    transform: translateY(-2px);
    .article-title { color: #4f46e5; }
  }
}

.article-card-inner {
  display: flex;
  gap: 20px;
}

.article-body { flex: 1; min-width: 0; }

.article-cover {
  flex-shrink: 0;
  width: 180px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.3s;
  }
  .article-card:hover & img { transform: scale(1.05); }
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 10px;
  .author { font-size: 13px; color: #475569; font-weight: 500; }
  .sep { color: #cbd5e1; }
  .date { font-size: 12px; color: #94a3b8; }
}

.article-title {
  font-size: 17px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 8px;
  line-height: 1.5;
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
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-footer {
  .stat {
    font-size: 12px;
    color: #94a3b8;
    display: inline-flex;
    align-items: center;
    gap: 4px;
  }
}

.pagination-wrap { text-align: center; padding: 28px 0 8px; }
.loading-wrap { text-align: center; padding: 48px; }

// Sidebar
.sidebar-card { padding: 20px; }

.sidebar-title {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 14px;
  padding-bottom: 10px;
  border-bottom: 2px solid #eef2ff;
  display: flex;
  align-items: center;
  gap: 6px;
}

.category-list {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.category-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  border-radius: 8px;
  cursor: pointer;
  color: #475569;
  font-size: 14px;
  transition: all 0.2s;
  &:hover { background: #f8fafc; color: #4f46e5; }
  &.active {
    background: #eef2ff;
    color: #4f46e5;
    font-weight: 600;
  }
  .cat-count {
    font-size: 12px;
    background: #e2e8f0;
    padding: 1px 8px;
    border-radius: 10px;
    color: #64748b;
  }
}

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag-pill {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  background: #f1f5f9;
  color: #475569;
  border: 1px solid #e2e8f0;
  cursor: pointer;
  transition: all 0.2s;
  &:hover {
    background: #eef2ff;
    color: #4f46e5;
    border-color: #c7d2fe;
  }
}

.about-card {
  .about-text {
    font-size: 13px;
    color: #64748b;
    line-height: 1.7;
  }
}
</style>
