import axios from 'axios'
import { message } from 'ant-design-vue'
import router from '../router'

// ========== 传统 REST 客户端（仅用于 Auth 等自定义接口）==========
const api = axios.create({ baseURL: '/api', timeout: 15000 })

api.interceptors.request.use(config => {
  const token = localStorage.getItem('blog_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(
  res => {
    if (res.data.code !== 200) {
      message.error(res.data.message || '请求失败')
      return Promise.reject(res.data)
    }
    return res.data
  },
  err => {
    if (err.response?.status === 401) {
      localStorage.removeItem('blog_token')
    }
    message.error(err.response?.data?.message || '网络错误')
    return Promise.reject(err)
  }
)

// ========== APIJSON 客户端（核心数据 CRUD）==========
const apijson = axios.create({ baseURL: '/apijson', timeout: 15000 })

apijson.interceptors.request.use(config => {
  const token = localStorage.getItem('blog_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

apijson.interceptors.response.use(
  res => res.data,
  err => {
    message.error('网络错误')
    return Promise.reject(err)
  }
)

/** APIJSON 通用查询 */
const apijsonGet = body => apijson.post('/get', body)
/** APIJSON 通用计数 */
const apijsonHead = body => apijson.post('/head', body)
/** APIJSON 通用新增 */
const apijsonPost = body => apijson.post('/post', body)
/** APIJSON 通用修改 */
const apijsonPut = body => apijson.post('/put', body)
/** APIJSON 通用删除 */
const apijsonDelete = body => apijson.post('/delete', body)

// ========== Auth（保留 REST，JWT 逻辑无法用 APIJSON 替代）==========
export const login = data => api.post('/auth/login', data)
export const register = data => api.post('/auth/register', data)
export const getMe = () => api.get('/auth/me')

// ========== 文章（通过 APIJSON 查询）==========
// 注意：APIJSON 在 [] 数组查询中要求表名使用 PascalCase（首字母大写）
// 单对象查询可以使用 lowercase

/**
 * 获取文章列表 - APIJSON
 * 支持分页、分类筛选、关键词搜索、作者筛选、状态筛选
 */
export const getArticles = async (params = {}) => {
  const { page = 1, size = 10, categoryId, keyword, status, authorId } = params
  const articleQuery = { '@order': 'created_at-' }
  if (categoryId) articleQuery.category_id = categoryId
  if (authorId) articleQuery.author_id = authorId
  if (status !== undefined && status !== null) {
    articleQuery.status = status
  } else if (!authorId) {
    articleQuery.status = 1 // 默认只查已发布
  }
  if (keyword) {
    articleQuery['title$'] = '%' + keyword + '%'
    articleQuery['content$'] = '%' + keyword + '%'
    articleQuery['@combine'] = 'title$,content$'
  }

  // 使用 APIJSON 数组查询 + 关联查询作者信息（PascalCase 表名）
  const body = {
    '[]': {
      'count': size,
      'page': page - 1,
      'Blog_article': {
        ...articleQuery,
        '@column': 'id,author_id,category_id,title,summary,cover_image,status,view_count,created_at,updated_at'
      },
      'Sys_user': {
        'id@': '/Blog_article/author_id',
        '@column': 'id,nickname,avatar'
      }
    }
  }

  const res = await apijsonGet(body)

  // 同时用 head 获取总数（head 也需要 PascalCase 表名）
  const headBody = { 'Blog_article': {} }
  if (categoryId) headBody.Blog_article.category_id = categoryId
  if (authorId) headBody.Blog_article.author_id = authorId
  if (status !== undefined && status !== null) {
    headBody.Blog_article.status = status
  } else if (!authorId) {
    headBody.Blog_article.status = 1
  }
  if (keyword) {
    headBody.Blog_article['title$'] = '%' + keyword + '%'
    headBody.Blog_article['content$'] = '%' + keyword + '%'
    headBody.Blog_article['@combine'] = 'title$,content$'
  }

  const headRes = await apijsonHead(headBody)
  const total = headRes?.Blog_article?.count || 0

  // 转换 APIJSON 数组响应为前端期望的格式（响应中表名也是 PascalCase）
  const list = res['[]'] || []
  const records = list.map(item => {
    const article = item.Blog_article || {}
    const author = item.Sys_user || {}
    return {
      id: article.id,
      authorId: article.author_id,
      categoryId: article.category_id,
      title: article.title,
      summary: article.summary,
      coverImage: article.cover_image,
      status: article.status,
      viewCount: article.view_count,
      createdAt: article.created_at,
      updatedAt: article.updated_at,
      authorName: author.nickname,
      authorAvatar: author.avatar
    }
  })

  return { data: { records, total, page, size } }
}

/**
 * 获取文章详情 - APIJSON
 * 使用数组查询 count=1 模式（PascalCase 表名）
 */
export const getArticle = async (id) => {
  const res = await apijsonGet({
    '[]': {
      'count': 1,
      'Blog_article': { 'id': Number(id) },
      'Sys_user': {
        'id@': '/Blog_article/author_id',
        '@column': 'id,nickname,avatar'
      }
    }
  })

  const item = (res['[]'] || [])[0] || {}
  const article = item.Blog_article || {}
  const author = item.Sys_user || {}

  // 查询标签关联
  const tagRes = await apijsonGet({
    '[]': {
      'Blog_article_tag': { 'article_id': Number(id) },
      'count': 50
    }
  })
  const tagRelations = (tagRes['[]'] || []).map(t => t.Blog_article_tag)

  // 增加阅读数（通过 APIJSON put，单对象用 lowercase）
  try {
    await apijsonPut({
      'blog_article': {
        'id': Number(id),
        'view_count+': 1
      }
    })
  } catch (e) { /* 阅读数更新失败不影响页面 */ }

  return {
    data: {
      id: article.id,
      authorId: article.author_id,
      categoryId: article.category_id,
      title: article.title,
      summary: article.summary,
      content: article.content,
      coverImage: article.cover_image,
      status: article.status,
      viewCount: (article.view_count || 0) + 1,
      createdAt: article.created_at,
      updatedAt: article.updated_at,
      authorName: author.nickname,
      authorAvatar: author.avatar,
      tagIds: tagRelations.filter(Boolean).map(t => t.tag_id)
    }
  }
}

/** 创建文章 - REST 桥接（需要处理标签关联事务） */
export const createArticle = data => api.post('/article', data)
/** 更新文章 - REST 桥接（需要处理标签关联事务 + 权限校验） */
export const updateArticle = (id, data) => api.put(`/article/${id}`, data)
/** 删除文章 - REST 桥接（需要处理标签关联删除 + 权限校验） */
export const deleteArticle = id => api.delete(`/article/${id}`)

// ========== 分类（纯 APIJSON）==========

/** 获取分类列表 - APIJSON */
export const getCategories = async () => {
  const res = await apijsonGet({
    '[]': {
      'Blog_category': {
        '@column': 'id,name,description,sort_order,created_at',
        '@order': 'sort_order+'
      },
      'count': 100
    }
  })
  const list = (res['[]'] || []).map(item => {
    const c = item.Blog_category || {}
    return {
      id: c.id, name: c.name, description: c.description,
      sortOrder: c.sort_order, createdAt: c.created_at
    }
  })
  return { data: list }
}

// ========== 标签（纯 APIJSON）==========

/** 获取标签列表 - APIJSON */
export const getTags = async () => {
  const res = await apijsonGet({
    '[]': {
      'Blog_tag': { '@column': 'id,name', '@order': 'id+' },
      'count': 100
    }
  })
  const list = (res['[]'] || []).map(item => {
    const t = item.Blog_tag || {}
    return { id: t.id, name: t.name }
  })
  return { data: list }
}

// ========== 评论（APIJSON 查询 + REST 写入）==========

/** 获取评论列表 - APIJSON（关联查询用户信息） */
export const getComments = async (params = {}) => {
  const { articleId, page = 1, size = 20 } = params
  const commentQuery = { 'status': 1, '@order': 'created_at-' }
  if (articleId) commentQuery.article_id = Number(articleId)

  const res = await apijsonGet({
    '[]': {
      'count': size,
      'page': page - 1,
      'Blog_comment': {
        ...commentQuery,
        '@column': 'id,article_id,user_id,content,created_at'
      },
      'Sys_user': {
        'id@': '/Blog_comment/user_id',
        '@column': 'id,nickname,avatar'
      }
    }
  })

  // 计数（head 使用 lowercase）
  const headQuery = { 'status': 1 }
  if (articleId) headQuery.article_id = Number(articleId)
  const headRes = await apijsonHead({ 'Blog_comment': headQuery })
  const total = headRes?.Blog_comment?.count || 0

  const records = (res['[]'] || []).map(item => {
    const c = item.Blog_comment || {}
    const u = item.Sys_user || {}
    return {
      id: c.id, articleId: c.article_id, userId: c.user_id,
      content: c.content, createdAt: c.created_at,
      nickname: u.nickname, avatar: u.avatar
    }
  })

  return { data: { records, total } }
}

/** 发表评论 - REST 桥接（需要登录校验） */
export const postComment = data => api.post('/comment', data)
/** 删除评论 - REST 桥接（需要权限校验） */
export const deleteComment = id => api.delete(`/comment/${id}`)

// ========== 收藏（REST API）==========

/** 收藏文章 */
export const favoriteArticle = articleId => api.post(`/favorite/${articleId}`)
/** 取消收藏文章 */
export const unfavoriteArticle = articleId => api.delete(`/favorite/${articleId}`)
/** 检查是否已收藏 */
export const checkFavorite = articleId => api.get(`/favorite/${articleId}/check`)
/** 获取文章收藏数 */
export const getFavoriteCount = articleId => api.get(`/favorite/${articleId}/count`)
/** 获取我的收藏列表 */
export const getMyFavorites = (page = 1, size = 10) => api.get('/favorite/my', { params: { page, size } })

export default api
