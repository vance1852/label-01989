<template>
  <div class="article-page" v-if="article">
    <!-- Cover Image -->
    <div class="cover-wrap" v-if="article.coverImage">
      <img :src="article.coverImage" :alt="article.title" class="cover-img" />
      <div class="cover-overlay"></div>
    </div>

    <div class="article-content card">
      <h1 class="article-title">{{ article.title }}</h1>
      <div class="article-meta">
        <a-avatar :size="36" :src="article.authorAvatar" style="background: #4f46e5">
          {{ (article.authorName || 'U')[0] }}
        </a-avatar>
        <div class="meta-info">
          <span class="author">{{ article.authorName }}</span>
          <div class="meta-sub">
            <span><CalendarOutlined /> {{ formatDate(article.createdAt) }}</span>
            <span><EyeOutlined /> {{ article.viewCount }} 阅读</span>
            <span><StarOutlined /> {{ article.favoriteCount || 0 }} 收藏</span>
          </div>
        </div>
        <div class="article-actions">
          <a-button
            v-if="userStore.isLoggedIn"
            :type="isFavorited ? 'primary' : 'default'"
            :icon="isFavorited ? h(StarFilled) : h(StarOutlined)"
            @click="toggleFavorite"
            :loading="favoriteLoading"
          >
            {{ isFavorited ? '已收藏' : '收藏' }}
          </a-button>
        </div>
        <div class="article-owner-actions" v-if="isOwner">
          <a-button type="link" @click="$router.push(`/write/${article.id}`)">
            <EditOutlined /> 编辑
          </a-button>
          <a-popconfirm title="确认删除这篇文章？" @confirm="handleDeleteArticle">
            <a-button type="link" danger>
              <DeleteOutlined /> 删除
            </a-button>
          </a-popconfirm>
        </div>
      </div>
      <a-divider style="margin: 20px 0;" />
      <div class="markdown-body" v-html="renderedContent"></div>
    </div>

    <div class="comment-section card">
      <h3 class="comment-title">
        <MessageOutlined /> 评论 <span class="comment-count">{{ commentTotal }}</span>
      </h3>

      <div v-if="userStore.isLoggedIn" class="comment-form">
        <div class="comment-input-wrap">
          <a-avatar :size="32" :src="userStore.user?.avatar" style="background: #4f46e5">
            {{ (userStore.user?.nickname || 'U')[0] }}
          </a-avatar>
          <div class="comment-input-body">
            <a-textarea v-model:value="commentText" :rows="3"
                        placeholder="分享你的想法..." :maxlength="500" />
            <div class="comment-actions">
              <span class="char-count">{{ commentText.length }} / 500</span>
              <a-button type="primary" @click="submitComment" :loading="submitting">
                发表评论
              </a-button>
            </div>
          </div>
        </div>
      </div>
      <div v-else class="login-hint">
        <router-link to="/login">登录</router-link> 后参与讨论
      </div>

      <div class="comment-list">
        <div v-for="c in comments" :key="c.id" class="comment-item">
          <a-avatar :size="32" :src="c.avatar" style="background: #4f46e5; font-size: 12px;">
            {{ (c.nickname || 'U')[0] }}
          </a-avatar>
          <div class="comment-body">
            <div class="comment-header">
              <span class="nickname">{{ c.nickname }}</span>
              <span class="time">{{ formatDate(c.createdAt) }}</span>
              <a-popconfirm v-if="userStore.user && userStore.user.id === c.userId"
                            title="删除这条评论？" @confirm="handleDeleteComment(c.id)">
                <a class="comment-delete">删除</a>
              </a-popconfirm>
            </div>
            <p class="comment-text">{{ c.content }}</p>
          </div>
        </div>
      </div>
      <a-empty v-if="comments.length === 0" description="暂无评论，来抢沙发吧" :image-style="{ height: '48px' }" />
    </div>
  </div>
  <div v-else class="loading-wrap">
    <a-spin size="large" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, h } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getArticle, getComments, postComment, deleteArticle, deleteComment, favoriteArticle, unfavoriteArticle, checkFavorite } from '../api'
import { useUserStore } from '../store/user'
import { message } from 'ant-design-vue'
import { CalendarOutlined, EyeOutlined, MessageOutlined, EditOutlined, DeleteOutlined, StarOutlined, StarFilled } from '@ant-design/icons-vue'
import dayjs from 'dayjs'
import MarkdownIt from 'markdown-it'
import hljs from 'highlight.js'

const md = new MarkdownIt({
  html: true,
  linkify: true,
  typographer: true,
  highlight(str, lang) {
    if (lang && hljs.getLanguage(lang)) {
      try {
        return `<pre class="hljs-pre"><div class="code-header"><span class="code-lang">${lang}</span></div><code class="hljs">${hljs.highlight(str, { language: lang }).value}</code></pre>`
      } catch {}
    }
    return `<pre class="hljs-pre"><code class="hljs">${md.utils.escapeHtml(str)}</code></pre>`
  }
})

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const article = ref(null)
const comments = ref([])
const commentTotal = ref(0)
const commentText = ref('')
const submitting = ref(false)
const isFavorited = ref(false)
const favoriteLoading = ref(false)

const isOwner = computed(() => {
  return userStore.user && article.value && userStore.user.id === article.value.authorId
})

const renderedContent = computed(() => {
  if (!article.value?.content) return ''
  return md.render(article.value.content)
})

const fetchArticle = async () => {
  const res = await getArticle(route.params.id)
  article.value = res.data
  // 检查收藏状态
  if (userStore.isLoggedIn) {
    checkFavoriteStatus()
  }
}

const checkFavoriteStatus = async () => {
  try {
    const res = await checkFavorite(route.params.id)
    isFavorited.value = res.data
  } catch (e) {
    // 忽略错误
  }
}

const toggleFavorite = async () => {
  if (!userStore.isLoggedIn) {
    message.warning('请先登录')
    return
  }
  favoriteLoading.value = true
  try {
    if (isFavorited.value) {
      await unfavoriteArticle(article.value.id)
      message.success('取消收藏成功')
      isFavorited.value = false
      article.value.favoriteCount = Math.max(0, (article.value.favoriteCount || 0) - 1)
    } else {
      await favoriteArticle(article.value.id)
      message.success('收藏成功')
      isFavorited.value = true
      article.value.favoriteCount = (article.value.favoriteCount || 0) + 1
    }
  } catch (e) {
    // 错误已在拦截器中处理
  } finally {
    favoriteLoading.value = false
  }
}

const fetchComments = async () => {
  const res = await getComments({ articleId: route.params.id, page: 1, size: 50 })
  comments.value = res.data.records
  commentTotal.value = res.data.total
}

const submitComment = async () => {
  if (!commentText.value.trim()) { message.warning('请输入评论内容'); return }
  submitting.value = true
  try {
    await postComment({ articleId: Number(route.params.id), content: commentText.value })
    message.success('评论成功')
    commentText.value = ''
    fetchComments()
  } finally { submitting.value = false }
}

const formatDate = d => d ? dayjs(d).format('YYYY-MM-DD HH:mm') : ''

const handleDeleteArticle = async () => {
  await deleteArticle(article.value.id)
  message.success('文章已删除')
  router.push('/')
}

const handleDeleteComment = async (id) => {
  await deleteComment(id)
  message.success('评论已删除')
  fetchComments()
}

onMounted(() => { fetchArticle(); fetchComments() })
</script>

<style lang="scss" scoped>
.cover-wrap {
  position: relative;
  height: 280px;
  border-radius: 16px;
  overflow: hidden;
  margin-bottom: 24px;
}
.cover-img { width: 100%; height: 100%; object-fit: cover; }
.cover-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to bottom, transparent 40%, rgba(0,0,0,0.3));
}

.article-content { padding: 32px 40px; }

.article-title {
  font-size: 28px;
  font-weight: 800;
  color: #1e293b;
  line-height: 1.4;
  margin-bottom: 20px;
  letter-spacing: -0.3px;
}

.article-meta { display: flex; align-items: center; gap: 12px; }
.meta-info { display: flex; flex-direction: column; gap: 2px; flex: 1; }
.article-owner-actions {
  display: flex;
  gap: 4px;
  margin-left: auto;
}
.article-actions {
  display: flex;
  gap: 8px;
  margin-right: 12px;
}
.author { font-weight: 600; font-size: 14px; color: #1e293b; }
.meta-sub {
  display: flex; gap: 16px; font-size: 12px; color: #94a3b8;
  span { display: inline-flex; align-items: center; gap: 4px; }
}

// ========================================
// Markdown Body - 完整的排版样式
// ========================================
.markdown-body {
  font-size: 16px;
  line-height: 1.8;
  color: #334155;
  word-break: break-word;

  // 标题
  :deep(h1) { font-size: 26px; font-weight: 700; margin: 32px 0 16px; color: #1e293b; padding-bottom: 8px; border-bottom: 2px solid #e2e8f0; }
  :deep(h2) { font-size: 22px; font-weight: 700; margin: 28px 0 14px; color: #1e293b; padding-bottom: 6px; border-bottom: 1px solid #e2e8f0; }
  :deep(h3) { font-size: 18px; font-weight: 600; margin: 24px 0 12px; color: #1e293b; }
  :deep(h4) { font-size: 16px; font-weight: 600; margin: 20px 0 10px; color: #334155; }

  // 段落
  :deep(p) { margin: 0 0 16px; }

  // 加粗 / 斜体
  :deep(strong) { font-weight: 700; color: #1e293b; }
  :deep(em) { font-style: italic; }

  // 链接
  :deep(a) { color: #4f46e5; text-decoration: underline; text-underline-offset: 2px; &:hover { color: #4338ca; } }

  // 行内代码
  :deep(code:not(.hljs)) {
    background: #f1f5f9;
    color: #e11d48;
    padding: 2px 7px;
    border-radius: 5px;
    font-size: 0.9em;
    font-family: 'JetBrains Mono', 'Fira Code', 'SF Mono', Menlo, Consolas, monospace;
    border: 1px solid #e2e8f0;
  }

  // 代码块
  :deep(.hljs-pre) {
    margin: 16px 0 20px;
    border-radius: 10px;
    overflow: hidden;
    background: #0f172a;
    border: 1px solid #1e293b;

    .code-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 8px 16px;
      background: #1e293b;
      border-bottom: 1px solid #334155;

      .code-lang {
        font-size: 12px;
        font-weight: 600;
        color: #94a3b8;
        text-transform: uppercase;
        letter-spacing: 0.5px;
      }
    }

    code.hljs {
      display: block;
      padding: 16px 20px;
      overflow-x: auto;
      font-size: 13.5px;
      line-height: 1.7;
      font-family: 'JetBrains Mono', 'Fira Code', 'SF Mono', Menlo, Consolas, monospace;
      color: #e2e8f0;
      background: #0f172a;
      -webkit-font-smoothing: auto;

      &::-webkit-scrollbar { height: 6px; }
      &::-webkit-scrollbar-track { background: #1e293b; }
      &::-webkit-scrollbar-thumb { background: #475569; border-radius: 3px; }
    }
  }

  // 没有语言标识的代码块
  :deep(pre:not(.hljs-pre)) {
    margin: 16px 0 20px;
    padding: 16px 20px;
    border-radius: 10px;
    background: #0f172a;
    border: 1px solid #1e293b;
    overflow-x: auto;

    code {
      font-size: 13.5px;
      line-height: 1.7;
      font-family: 'JetBrains Mono', 'Fira Code', 'SF Mono', Menlo, Consolas, monospace;
      color: #e2e8f0;
      background: none;
      border: none;
      padding: 0;
    }
  }

  // 表格
  :deep(table) {
    width: 100%;
    margin: 16px 0 20px;
    border-collapse: collapse;
    border-radius: 8px;
    overflow: hidden;
    border: 1px solid #e2e8f0;
    font-size: 14px;
  }
  :deep(thead) { background: #f8fafc; }
  :deep(th) {
    padding: 10px 16px;
    text-align: left;
    font-weight: 600;
    color: #475569;
    border-bottom: 2px solid #e2e8f0;
    white-space: nowrap;
  }
  :deep(td) {
    padding: 10px 16px;
    border-bottom: 1px solid #f1f5f9;
    color: #334155;
  }
  :deep(tr:last-child td) { border-bottom: none; }
  :deep(tr:hover td) { background: #f8fafc; }

  // 列表
  :deep(ul), :deep(ol) { padding-left: 24px; margin: 8px 0 16px; }
  :deep(li) { margin: 4px 0; }
  :deep(li > p) { margin: 0; }

  // 引用
  :deep(blockquote) {
    margin: 16px 0;
    padding: 12px 20px;
    border-left: 4px solid #4f46e5;
    background: #f8fafc;
    border-radius: 0 8px 8px 0;
    color: #475569;
    p { margin: 0; }
  }

  // 分割线
  :deep(hr) {
    margin: 24px 0;
    border: none;
    border-top: 1px solid #e2e8f0;
  }

  // 图片
  :deep(img) {
    max-width: 100%;
    border-radius: 8px;
    margin: 8px 0;
  }
}

// ========================================
// highlight.js 语法高亮主题 (One Dark Pro 风格)
// ========================================
:deep(.hljs) {
  .hljs-keyword { color: #c678dd; }
  .hljs-built_in { color: #e5c07b; }
  .hljs-type { color: #e5c07b; }
  .hljs-literal { color: #d19a66; }
  .hljs-number { color: #d19a66; }
  .hljs-string { color: #98c379; }
  .hljs-template-variable { color: #e06c75; }
  .hljs-variable { color: #e06c75; }
  .hljs-regexp { color: #98c379; }
  .hljs-title { color: #61afef; }
  .hljs-function { color: #61afef; }
  .hljs-params { color: #abb2bf; }
  .hljs-comment { color: #5c6370; font-style: italic; }
  .hljs-doctag { color: #c678dd; }
  .hljs-meta { color: #e06c75; }
  .hljs-attr { color: #d19a66; }
  .hljs-attribute { color: #98c379; }
  .hljs-selector-tag { color: #e06c75; }
  .hljs-selector-id { color: #61afef; }
  .hljs-selector-class { color: #d19a66; }
  .hljs-property { color: #e06c75; }
  .hljs-tag { color: #e06c75; }
  .hljs-name { color: #e06c75; }
  .hljs-addition { color: #98c379; background: rgba(152, 195, 121, 0.1); }
  .hljs-deletion { color: #e06c75; background: rgba(224, 108, 117, 0.1); }
  .hljs-symbol { color: #56b6c2; }
  .hljs-bullet { color: #d19a66; }
  .hljs-link { color: #56b6c2; text-decoration: underline; }
  .hljs-emphasis { font-style: italic; }
  .hljs-strong { font-weight: bold; }
}

// Comments
.comment-section { padding: 28px 40px; }

.comment-title {
  font-size: 18px; font-weight: 700; color: #1e293b; margin-bottom: 20px;
  display: flex; align-items: center; gap: 8px;
  .comment-count {
    font-size: 13px; font-weight: 500; background: #eef2ff; color: #4f46e5;
    padding: 2px 10px; border-radius: 12px;
  }
}

.comment-form { margin-bottom: 24px; }
.comment-input-wrap { display: flex; gap: 12px; align-items: flex-start; }
.comment-input-body {
  flex: 1;
  :deep(.ant-input) { border-radius: 10px; border-color: #e2e8f0; &:focus { border-color: #818cf8; } }
}
.comment-actions {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 12px;
  margin-top: 10px;
  .char-count {
    font-size: 12px;
    color: #94a3b8;
  }
}

.login-hint {
  padding: 16px 20px; background: #f8fafc; border-radius: 10px;
  color: #64748b; font-size: 14px; margin-bottom: 20px;
  a { font-weight: 600; }
}

.comment-list { margin-top: 8px; }
.comment-item {
  display: flex; gap: 12px; padding: 16px 0;
  border-bottom: 1px solid #f1f5f9;
  &:last-child { border-bottom: none; }
}
.comment-body { flex: 1; }
.comment-header {
  display: flex; align-items: center; gap: 10px; margin-bottom: 6px;
  .nickname { font-weight: 600; font-size: 13px; color: #1e293b; }
  .time { font-size: 12px; color: #94a3b8; }
  .comment-delete {
    font-size: 12px;
    color: #94a3b8;
    margin-left: auto;
    cursor: pointer;
    &:hover { color: #ef4444; }
  }
}
.comment-text { font-size: 14px; color: #475569; line-height: 1.6; }
.loading-wrap { text-align: center; padding: 80px; }
</style>
