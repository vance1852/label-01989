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

基于腾讯 APIJSON 框架（`apijson-framework 7.1.0`）提供零代码万能 API：

| 接口 | 说明 | 示例 |
|------|------|------|
| POST /apijson/get | 通用查询 | `{"sys_user":{"id":1}}` |
| POST /apijson/head | 通用计数 | `{"blog_article":{"status":1}}` |
| POST /apijson/gets | 安全查询（需登录） | - |
| POST /apijson/heads | 安全计数（需登录） | - |
| POST /apijson/post | 新增数据 | - |
| POST /apijson/put | 修改数据 | - |
| POST /apijson/delete | 删除数据 | - |

## 题目内容

创建一个服务，基于腾讯APIJSON和Spring Boot进行实现，使用Maven进行构建，数据库用PostgreSQL，PostgreSQL的连接用户为postgres，密码为18675306，业务逻辑为实现一个技术博客，前端使用Vue 3。
