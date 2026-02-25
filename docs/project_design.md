# 技术博客系统 - 项目设计文档

## 1. 系统架构

```mermaid
flowchart TD
    subgraph Frontend["前端 (Vue 3 + Vite + Ant Design Vue)"]
        A[用户博客端 :8081] --> |Axios HTTP| GW
        B[管理后台 :8082] --> |Axios HTTP| GW
    end

    subgraph GW["API Gateway (Nginx in Docker)"]
        direction LR
    end

    subgraph Backend["后端 (Spring Boot 3 + APIJSON)"]
        C[APIJSON Controller] --> D[自定义 Controller]
        D --> E[Service Layer]
        E --> F[APIJSON ORM]
        F --> G[(PostgreSQL 8.0)]
        E --> H[JWT Auth]
        E --> I[AOP Logging]
    end

    GW --> C
    GW --> D
```

## 2. ER 图

```mermaid
erDiagram
    sys_user {
        bigint id PK
        varchar username UK
        varchar password
        varchar nickname
        varchar avatar
        varchar email
        int role "0=user,1=admin"
        timestamp created_at
        timestamp updated_at
    }

    blog_category {
        bigint id PK
        varchar name UK
        varchar description
        int sort_order
        timestamp created_at
    }

    blog_article {
        bigint id PK
        bigint author_id FK
        bigint category_id FK
        varchar title
        text summary
        text content
        varchar cover_image
        int status "0=draft,1=published"
        int view_count
        timestamp created_at
        timestamp updated_at
    }

    blog_comment {
        bigint id PK
        bigint article_id FK
        bigint user_id FK
        text content
        int status "0=pending,1=approved"
        timestamp created_at
    }

    blog_tag {
        bigint id PK
        varchar name UK
    }

    blog_article_tag {
        bigint id PK
        bigint article_id FK
        bigint tag_id FK
    }

    operation_log {
        bigint id PK
        bigint user_id FK
        varchar action
        varchar target
        varchar ip
        timestamp created_at
    }

    sys_user ||--o{ blog_article : writes
    sys_user ||--o{ blog_comment : posts
    blog_category ||--o{ blog_article : contains
    blog_article ||--o{ blog_comment : has
    blog_article ||--o{ blog_article_tag : has
    blog_tag ||--o{ blog_article_tag : tagged
    sys_user ||--o{ operation_log : generates
```

## 3. 接口清单

### AuthController (`/api/auth`)
| Method | Path | Description |
|--------|------|-------------|
| POST | /login | 用户登录 |
| POST | /register | 用户注册 |
| GET | /me | 获取当前用户信息 |

### ArticleController (`/api/article`)
| Method | Path | Description |
|--------|------|-------------|
| GET | /list | 文章列表(分页+筛选) |
| GET | /{id} | 文章详情 |
| POST | / | 创建文章 |
| PUT | /{id} | 更新文章 |
| DELETE | /{id} | 删除文章 |

### CategoryController (`/api/category`)
| Method | Path | Description |
|--------|------|-------------|
| GET | /list | 分类列表 |
| POST | / | 创建分类 |
| PUT | /{id} | 更新分类 |
| DELETE | /{id} | 删除分类 |

### CommentController (`/api/comment`)
| Method | Path | Description |
|--------|------|-------------|
| GET | /list | 评论列表 |
| POST | / | 发表评论 |
| DELETE | /{id} | 删除评论 |

### TagController (`/api/tag`)
| Method | Path | Description |
|--------|------|-------------|
| GET | /list | 标签列表 |
| POST | / | 创建标签 |
| DELETE | /{id} | 删除标签 |

### UserController (`/api/user`)
| Method | Path | Description |
|--------|------|-------------|
| GET | /list | 用户列表(管理员) |
| PUT | /{id}/status | 更新用户状态 |

### APIJSON 通用接口 (`/apijson`)
| Method | Path | Description |
|--------|------|-------------|
| POST | /get | APIJSON 通用查询 |
| POST | /head | APIJSON 通用计数 |

## 4. UI/UX 规范

- 主色调: `#1890ff` (Ant Design Blue)
- 成功色: `#52c41a`
- 警告色: `#faad14`
- 错误色: `#f5222d`
- 背景色: `#f0f2f5`
- 卡片背景: `#ffffff`
- 字体: `-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif`
- 标题字号: 24px / 20px / 16px
- 正文字号: 14px
- 卡片圆角: 8px
- 间距基数: 8px (8/16/24/32)
- 阴影: `0 2px 8px rgba(0,0,0,0.09)`
