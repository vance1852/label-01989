# TechBlog - 技术博客系统

基于腾讯 APIJSON + Spring Boot 3 + Vue 3 + PostgreSQL 的全栈技术博客平台。

## How to Run

### Docker 一键启动（推荐）

```bash
docker-compose up --build -d
```

等待所有服务启动完成后即可访问。

### 手动启动

1. 创建 PostgreSQL 数据库 `tech_blog`，执行 `backend/src/main/resources/schema.sql`
2. 启动后端：
```bash
cd backend
mvn spring-boot:run
```
3. 启动用户端前端：
```bash
cd frontend-user
npm install
npm run dev
```
4. 启动管理后台前端：
```bash
cd frontend-admin
npm install
npm run dev
```

## Services

| 服务 | 地址 | 说明 |
|------|------|------|
| 用户博客端 | http://localhost:8081 | 博客浏览、注册、评论 |
| 管理后台 | http://localhost:8082 | 文章/分类/标签管理 |
| 后端 API | http://localhost:8080 | REST API + APIJSON |
| PostgreSQL | localhost:5432 | 数据库 |

## 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 普通用户 | testuser | user123 |
| 普通用户 | devzhang | dev666 |

## APIJSON 通用接口

基于腾讯 APIJSON 框架（`apijson-framework 7.1.0`）作为核心数据访问层，前端直接调用 APIJSON 接口进行数据查询：

| 接口 | 说明 | 前端调用场景 |
|------|------|------|
| POST /apijson/get | 通用查询 | 文章列表、详情、分类、标签、评论（含关联查询） |
| POST /apijson/head | 通用计数 | 文章总数、评论总数（分页） |
| POST /apijson/put | 修改数据 | 文章阅读数递增 |

APIJSON `[]` 数组查询使用 PascalCase 表名（如 `Blog_article`、`Sys_user`），通过 `TABLE_KEY_MAP` 映射到实际 snake_case SQL 表名。

查询示例：
```json
// 文章列表 + 关联作者
{"[]":{"count":10,"page":0,"Blog_article":{"status":1,"@order":"created_at-"},"Sys_user":{"id@":"/Blog_article/author_id","@column":"id,nickname,avatar"}}}

// 文章详情（count=1）
{"[]":{"count":1,"Blog_article":{"id":1},"Sys_user":{"id@":"/Blog_article/author_id","@column":"id,nickname,avatar"}}}

// 文章计数
{"blog_article":{"status":1}}
```

写操作（文章创建/更新/删除、评论、分类/标签管理）通过 REST `/api/*` 接口处理（需要事务、权限校验等业务逻辑）。

## 题目内容

创建一个服务，基于腾讯APIJSON和Spring Boot进行实现，使用Maven进行构建，数据库用PostgreSQL，PostgreSQL的连接用户为postgres，密码为18675306，业务逻辑为实现一个技术博客，前端使用Vue 3。
