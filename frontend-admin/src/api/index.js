import axios from "axios";
import { message } from "ant-design-vue";
import router from "../router";

// ========== 传统 REST 客户端（Auth + 需要业务逻辑的写操作）==========
const api = axios.create({ baseURL: "/api", timeout: 15000 });

api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  (res) => {
    if (res.data.code !== 200) {
      message.error(res.data.message || "请求失败");
      if (res.data.code === 401) {
        localStorage.removeItem("token");
        router.push("/login");
      }
      return Promise.reject(res.data);
    }
    return res.data;
  },
  (err) => {
    if (err.response?.status === 401) {
      localStorage.removeItem("token");
      router.push("/login");
    }
    message.error(err.response?.data?.message || "网络错误");
    return Promise.reject(err);
  },
);

// ========== APIJSON 客户端（核心数据查询）==========
const apijson = axios.create({ baseURL: "/apijson", timeout: 15000 });

apijson.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

apijson.interceptors.response.use(
  (res) => res.data,
  (err) => {
    message.error("网络错误");
    return Promise.reject(err);
  },
);

const apijsonGet = (body) => apijson.post("/get", body);
const apijsonHead = (body) => apijson.post("/head", body);

// ========== Auth（REST）==========
export const login = (data) => api.post("/auth/login", data);
export const getMe = () => api.get("/auth/me");

// ========== Users（REST - 管理员专用业务逻辑）==========
export const getUsers = (params) => api.get("/auth/users", { params });
export const updateUserRole = (id, role) =>
  api.put(`/auth/users/${id}/role`, { role });
export const updateUserStatus = (id, status) =>
  api.put(`/auth/users/${id}/status`, { status });
export const deleteUser = (id) => api.delete(`/auth/users/${id}`);
export const updateUser = (id, data) => api.put(`/auth/users/${id}`, data);

// ========== Articles（APIJSON 查询 + REST 写入）==========
// APIJSON [] 数组查询使用 PascalCase 表名

/** 获取文章列表 - APIJSON（关联查询作者） */
export const getArticles = async (params = {}) => {
  const { page = 1, size = 10, status } = params;
  const articleQuery = { "@order": "created_at-" };
  if (status !== undefined && status !== null) articleQuery.status = status;

  const res = await apijsonGet({
    "[]": {
      count: size,
      page: page - 1,
      Blog_article: {
        ...articleQuery,
        "@column":
          "id,author_id,category_id,title,summary,cover_image,status,view_count,favorite_count,created_at,updated_at",
      },
      Sys_user: {
        "id@": "/Blog_article/author_id",
        "@column": "id,nickname,avatar",
      },
    },
  });

  const headQuery = {};
  if (status !== undefined && status !== null) headQuery.status = status;
  const headRes = await apijsonHead({ Blog_article: headQuery });
  const total = headRes?.Blog_article?.count || 0;

  const records = (res["[]"] || []).map((item) => {
    const a = item.Blog_article || {};
    const u = item.Sys_user || {};
    return {
      id: a.id,
      authorId: a.author_id,
      categoryId: a.category_id,
      title: a.title,
      summary: a.summary,
      coverImage: a.cover_image,
      status: a.status,
      viewCount: a.view_count,
      favoriteCount: a.favorite_count,
      createdAt: a.created_at,
      updatedAt: a.updated_at,
      authorName: u.nickname,
      authorAvatar: u.avatar,
    };
  });

  return { data: { records, total, page, size } };
};

/** 获取文章详情 - APIJSON（数组查询 count=1） */
export const getArticle = async (id) => {
  const res = await apijsonGet({
    "[]": {
      count: 1,
      Blog_article: { id: Number(id) },
      Sys_user: {
        "id@": "/Blog_article/author_id",
        "@column": "id,nickname,avatar",
      },
    },
  });
  const item = (res["[]"] || [])[0] || {};
  const a = item.Blog_article || {};
  const u = item.Sys_user || {};

  const tagRes = await apijsonGet({
    "[]": {
      Blog_article_tag: { article_id: Number(id) },
      count: 50,
    },
  });
  const tagRelations = (tagRes["[]"] || []).map((t) => t.Blog_article_tag);

  return {
    data: {
      id: a.id,
      authorId: a.author_id,
      categoryId: a.category_id,
      title: a.title,
      summary: a.summary,
      content: a.content,
      coverImage: a.cover_image,
      status: a.status,
      viewCount: a.view_count,
      createdAt: a.created_at,
      updatedAt: a.updated_at,
      authorName: u.nickname,
      authorAvatar: u.avatar,
      tagIds: tagRelations.filter(Boolean).map((t) => t.tag_id),
    },
  };
};

export const createArticle = (data) => api.post("/article", data);
export const updateArticle = (id, data) => api.put(`/article/${id}`, data);
export const deleteArticle = (id) => api.delete(`/article/${id}`);

// ========== Categories（纯 APIJSON）==========

export const getCategories = async () => {
  const res = await apijsonGet({
    "[]": {
      Blog_category: {
        "@column": "id,name,description,sort_order,created_at",
        "@order": "sort_order+",
      },
      count: 100,
    },
  });
  const list = (res["[]"] || []).map((item) => {
    const c = item.Blog_category || {};
    return {
      id: c.id,
      name: c.name,
      description: c.description,
      sortOrder: c.sort_order,
      createdAt: c.created_at,
    };
  });
  return { data: list };
};

export const createCategory = (data) => api.post("/category", data);
export const updateCategory = (id, data) => api.put(`/category/${id}`, data);
export const deleteCategory = (id) => api.delete(`/category/${id}`);

// ========== Tags（纯 APIJSON）==========

export const getTags = async () => {
  const res = await apijsonGet({
    "[]": {
      Blog_tag: { "@column": "id,name", "@order": "id+" },
      count: 100,
    },
  });
  const list = (res["[]"] || []).map((item) => {
    const t = item.Blog_tag || {};
    return { id: t.id, name: t.name };
  });
  return { data: list };
};

export const createTag = (data) => api.post("/tag", data);
export const deleteTag = (id) => api.delete(`/tag/${id}`);

// ========== Comments（APIJSON 查询 + REST 删除）==========

export const getComments = async (params = {}) => {
  const { articleId, page = 1, size = 20 } = params;
  const commentQuery = { "@order": "created_at-" };
  if (articleId) commentQuery.article_id = Number(articleId);

  const res = await apijsonGet({
    "[]": {
      count: size,
      page: page - 1,
      Blog_comment: {
        ...commentQuery,
        "@column": "id,article_id,user_id,content,status,created_at",
      },
      Sys_user: {
        "id@": "/Blog_comment/user_id",
        "@column": "id,nickname,avatar",
      },
      Blog_article: {
        "id@": "/Blog_comment/article_id",
        "@column": "id,title",
      },
    },
  });

  const headQuery = {};
  if (articleId) headQuery.article_id = Number(articleId);
  const headRes = await apijsonHead({ Blog_comment: headQuery });
  const total = headRes?.Blog_comment?.count || 0;

  const records = (res["[]"] || []).map((item) => {
    const c = item.Blog_comment || {};
    const u = item.Sys_user || {};
    const a = item.Blog_article || {};
    return {
      id: c.id,
      articleId: c.article_id,
      userId: c.user_id,
      content: c.content,
      status: c.status,
      createdAt: c.created_at,
      nickname: u.nickname,
      avatar: u.avatar,
      articleTitle: a.title,
    };
  });

  return { data: { records, total } };
};

export const deleteComment = (id) => api.delete(`/comment/${id}`);
export const updateCommentStatus = (id, status) =>
  api.put(`/comment/${id}/status`, { status });

export default api;
